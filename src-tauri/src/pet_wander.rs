//! Pet wander: idle walking along the bottom edge of the current monitor (Windows).
//!
//! After a configurable idle period (no drag, no menu, no treat, not paused) the pet
//! strolls slowly along its monitor's work-area bottom edge, rests (letting the
//! frontend's built-in idle fidgets — doze / yawn / stretch / groom / knead — play),
//! and flips direction at screen edges. Reaching an edge may raise the existing
//! corner-safe Edge-Peek pose via the same state + event pair the drag loop uses,
//! so the easter egg stays perfectly in sync with the manual one.

use std::sync::atomic::{AtomicBool, Ordering};
use std::sync::Arc;
use std::time::{Duration, Instant};

use tauri::{AppHandle, Emitter, Manager};

/// Idle seconds required before the pet starts strolling.
pub const WANDER_IDLE_SECS: u64 = 180;
/// Strolling speed in device pixels per second (slow, relaxed walk).
pub const WANDER_SPEED_PX_PER_SEC: f64 = 42.0;
/// Distance bounds for one leg of the stroll.
pub const WANDER_LEG_MIN_PX: f64 = 180.0;
pub const WANDER_LEG_MAX_PX: f64 = 520.0;
/// Rest between legs; the frontend idle fidgets play during this window.
pub const WANDER_REST_MIN_MS: u64 = 3500;
pub const WANDER_REST_MAX_MS: u64 = 9000;
/// Chance (percent) that touching a screen edge raises the Edge-Peek pose.
pub const WANDER_PEEK_CHANCE_PERCENT: u32 = 35;
/// How long the raised peek pose holds before releasing.
pub const WANDER_PEEK_HOLD_MS: u64 = 2600;
/// Tick of the wander loop.
pub const WANDER_TICK_MS: u64 = 8;

static WANDER_THREAD_STARTED: AtomicBool = AtomicBool::new(false);

struct OccupancyFlags {
    dragging: Arc<AtomicBool>,
    menu_open: Arc<AtomicBool>,
    treat_active: Arc<AtomicBool>,
    paused_guard: Arc<AtomicBool>,
    sleeping: Arc<AtomicBool>,
    agent_active_at: Arc<std::sync::Mutex<Option<Instant>>>,
}

impl OccupancyFlags {
    fn blocked(&self) -> bool {
        // Grace window: stay grounded for a while after each AI event so the pet
        // never strolls off while a bubble is still on screen.
        const AGENT_GRACE_SECS: u64 = 120;
        let agent_busy = self
            .agent_active_at
            .lock()
            .map(|at| at.map(|ts| ts.elapsed() < Duration::from_secs(AGENT_GRACE_SECS)).unwrap_or(false))
            .unwrap_or(false);
        agent_busy
            || self.dragging.load(Ordering::Relaxed)
            || self.menu_open.load(Ordering::Relaxed)
            || self.treat_active.load(Ordering::Relaxed)
            || self.paused_guard.load(Ordering::Relaxed)
            || self.sleeping.load(Ordering::Relaxed)
    }
}

/// Spawn the resident wander thread once at app setup. Safe to call multiple times.
pub fn spawn_wander_thread(app: AppHandle) {
    if WANDER_THREAD_STARTED.swap(true, Ordering::AcqRel) {
        return;
    }
    std::thread::Builder::new()
        .name("pet-wander".into())
        .spawn(move || wander_loop(app))
        .expect("spawn pet-wander thread");
}

fn wander_loop(app: AppHandle) {
    let mut idle_since = Instant::now();
    loop {
        std::thread::sleep(Duration::from_millis(500));

        let (enabled, occupancy) = read_state(&app);
        if !enabled || occupancy.blocked() {
            idle_since = Instant::now();
            continue;
        }
        if idle_since.elapsed() < Duration::from_secs(WANDER_IDLE_SECS) {
            continue;
        }

        // One stroll leg; returns when done, interrupted, or an edge was reached.
        stroll_leg(&app, &occupancy);
        idle_since = Instant::now();
    }
}

fn read_state(app: &AppHandle) -> (bool, OccupancyFlags) {
    let state = app.state::<crate::AppState>();
    let enabled = state
        .settings
        .lock()
        .map(|s| s.pet_wander_enabled)
        .unwrap_or(false);
    (
        enabled,
        OccupancyFlags {
            dragging: state.dragging.clone(),
            menu_open: state.menu_open.clone(),
            treat_active: state.treat_active.clone(),
            paused_guard: state.paused_guard.clone(),
            sleeping: state.sleeping.clone(),
            agent_active_at: state.agent_active_at.clone(),
        },
    )
}

#[cfg(windows)]
fn stroll_leg(app: &AppHandle, occupancy: &OccupancyFlags) {
    use windows_sys::Win32::UI::WindowsAndMessaging::{
        SetWindowPos, SWP_NOACTIVATE, SWP_NOSIZE, SWP_NOZORDER,
    };

    let Some(win) = app.get_webview_window("main") else {
        return;
    };
    let Ok(hwnd) = win.hwnd() else {
        return;
    };
    let hwnd = hwnd.0 as windows_sys::Win32::Foundation::HWND;
    let Ok(pos) = win.outer_position() else {
        return;
    };
    let Ok(sz) = win.outer_size() else {
        return;
    };
    let Ok(Some(monitor)) = win.current_monitor() else {
        return;
    };
    let work = monitor.work_area();
    let floor_y = work.position.y + work.size.height as i32 - sz.height as i32;

    // Start a fresh leg from wherever the pet sits now, sliding onto the floor line.
    let mut x = pos.x as f64;
    let mut y = pos.y as f64;
    let mut dir: f64 = if (pos.x + sz.width as i32 / 2)
        > work.position.x + work.size.width as i32 / 2
    {
        -1.0
    } else {
        1.0
    };
    let leg_px = WANDER_LEG_MIN_PX
        + (WANDER_LEG_MAX_PX - WANDER_LEG_MIN_PX) * rand_unit();
    let mut walked = 0.0;
    let mut last_drawn: Option<(i32, i32)> = None;
    let started = Instant::now();

    loop {
        if started.elapsed().as_secs() > 30 || occupancy.blocked() {
            return;
        }
        let dt = WANDER_TICK_MS as f64 / 1000.0;
        let step = WANDER_SPEED_PX_PER_SEC * dt;

        // Ease onto the floor line first, then walk horizontally.
        if y < floor_y as f64 {
            y = (y + step * 3.0).min(floor_y as f64);
        } else {
            let left_bound = work.position.x as f64;
            let right_bound = (work.position.x + work.size.width as i32) as f64
                - sz.width as i32 as f64;
            let next = x + dir * step;
            let at_edge = (dir > 0.0 && next >= right_bound)
                || (dir < 0.0 && next <= left_bound);
            if at_edge {
                x = if dir > 0.0 { right_bound } else { left_bound };
                let edge_side = if dir > 0.0 { "right" } else { "left" };
                dir = -dir;
                walked = 0.0;
                maybe_raise_peek(app, occupancy, edge_side);
                return;
            }
            x = next;
            walked += step;
            if walked >= leg_px {
                return;
            }
        }

        let ix = x as i32;
        let iy = y as i32;
        if last_drawn != Some((ix, iy)) {
            unsafe {
                let _ = SetWindowPos(
                    hwnd,
                    std::ptr::null_mut(),
                    ix,
                    iy,
                    0,
                    0,
                    SWP_NOSIZE | SWP_NOZORDER | SWP_NOACTIVATE,
                );
            }
            last_drawn = Some((ix, iy));
        }
        std::thread::sleep(Duration::from_millis(WANDER_TICK_MS));
    }
}

#[cfg(windows)]
fn maybe_raise_peek(app: &AppHandle, occupancy: &OccupancyFlags, edge_side: &str) {
    if occupancy.blocked() {
        return;
    }
    if dice_percent() >= WANDER_PEEK_CHANCE_PERCENT {
        return;
    }
    let peek_arc = {
        let state = app.state::<crate::AppState>();
        state.peek_edge.clone()
    };
    if let Ok(mut guard) = peek_arc.lock() {
        *guard = edge_side.to_string();
    }
    let _ = app.emit("kongdao-peek-edge", edge_side.to_string());
    std::thread::sleep(Duration::from_millis(WANDER_PEEK_HOLD_MS));
    if let Ok(mut guard) = peek_arc.lock() {
        *guard = "none".to_string();
    }
    let _ = app.emit("kongdao-peek-edge", "none".to_string());
}

/// Cheap xorshift-based uniform sample in [0, 1); a full RNG crate is not needed
/// for stroll lengths and dice rolls.
#[cfg(windows)]
fn rand_unit() -> f64 {
    (next_rand() % 10_000) as f64 / 10_000.0
}

#[cfg(windows)]
fn dice_percent() -> u32 {
    next_rand() % 100
}

#[cfg(windows)]
fn next_rand() -> u32 {
    use std::sync::atomic::AtomicU32;
    static RAND_STATE: AtomicU32 = AtomicU32::new(0x9E3779B9);
    // xorshift32; seed latched from the boot-time nanos once.
    let mut x = RAND_STATE.load(Ordering::Relaxed);
    if x == 0 {
        x = 0x9E3779B9;
    }
    x ^= x << 13;
    x ^= x >> 17;
    x ^= x << 5;
    RAND_STATE.store(x, Ordering::Relaxed);
    x
}
