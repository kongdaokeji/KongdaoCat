//! Pet physics: drag-release velocity estimation + ballistic throw (Windows).
//!
//! Ported from the DSH pet physics baseline (gravity / restitution / ground friction)
//! so a dragged pet can be thrown, bounce off screen edges, skid and settle.
//! The ballistic loop drives `SetWindowPos` directly at ~8ms ticks, matching the
//! native drag loop; the frontend listens to `kongdao-pet-physics` events to swap
//! the pet pose between flying / bounced / landed.

use std::sync::atomic::{AtomicBool, Ordering};
use std::sync::Arc;
use std::time::{Duration, Instant};

use tauri::{AppHandle, Emitter, Manager};

pub const GRAVITY: f64 = 1400.0;
pub const RESTITUTION: f64 = 0.78;
pub const GROUND_FRICTION: f64 = 2.5;
pub const REST_VY: f64 = 40.0;
pub const REST_VX: f64 = 15.0;
pub const MAX_STEP_DT: f64 = 0.05;
/// Release window for velocity estimation (matches DSH `RELEASE_WINDOW_MS`).
pub const RELEASE_WINDOW_MS: u128 = 150;
/// Minimum release speed (px/s) for a throw; anything slower is a normal drop.
pub const THROW_SPEED_MIN: f64 = 500.0;
/// Hard cap for one ballistic run so a bug can never bounce forever.
pub const BALLISTICS_MAX_MS: u128 = 8000;
/// Tick of the ballistic integration loop.
pub const BALLISTICS_TICK_MS: u64 = 8;

static PET_BALLISTICS_ACTIVE: AtomicBool = AtomicBool::new(false);

#[derive(Debug, Clone, Copy, PartialEq)]
pub enum PhysicsEvent {
    Flying,
    Bounced,
    Landed,
}

impl PhysicsEvent {
    pub fn as_str(self) -> &'static str {
        match self {
            PhysicsEvent::Flying => "flying",
            PhysicsEvent::Bounced => "bounced",
            PhysicsEvent::Landed => "landed",
        }
    }
}

fn emit_physics(app: &AppHandle, ev: PhysicsEvent) {
    let _ = app.emit("kongdao-pet-physics", ev.as_str());
}

/// Average release velocity (px/s) from a `(Instant, x, y)` trail sampled during
/// the native drag loop. Returns `None` when the trail is too short or stale.
pub fn compute_release_velocity(trail: &[(Instant, i32, i32)]) -> Option<(f64, f64)> {
    let now = Instant::now();
    // Newest sample must be fresh, otherwise the drag ended still long ago.
    let (last_t, last_x, last_y) = *trail.last()?;
    let dt_ms = now.duration_since(last_t).as_millis();
    if dt_ms > RELEASE_WINDOW_MS {
        return None;
    }
    let cutoff = now - Duration::from_millis(RELEASE_WINDOW_MS as u64);
    let first = trail.iter().rev().find(|(t, _, _)| *t <= cutoff);
    let (first_t, first_x, first_y) = match first {
        Some(s) => *s,
        None => *trail.first()?,
    };
    let dt = last_t.duration_since(first_t).as_secs_f64();
    if dt < 0.016 {
        return None;
    }
    Some((
        (last_x - first_x) as f64 / dt,
        (last_y - first_y) as f64 / dt,
    ))
}

pub fn speed_exceeds_throw(velocity: (f64, f64)) -> bool {
    let (vx, vy) = velocity;
    (vx * vx + vy * vy).sqrt() >= THROW_SPEED_MIN
}

struct BallisticBounds {
    left: i32,
    top: i32,
    right: i32,
    bottom: i32,
}

/// Spawn the ballistic throw on a background thread. Returns `false` when another
/// ballistic run is already active; the caller keeps its own position handling.
pub fn spawn_ballistics(
    app: AppHandle,
    hwnd_raw: isize,
    start_x: i32,
    start_y: i32,
    velocity: (f64, f64),
    bounds: (i32, i32, i32, i32),
    paused_guard: Arc<AtomicBool>,
    dragging_flag: Arc<AtomicBool>,
) -> bool {
    if PET_BALLISTICS_ACTIVE
        .compare_exchange(false, true, Ordering::AcqRel, Ordering::Acquire)
        .is_err()
    {
        return false;
    }

    let (mut vx, mut vy) = velocity;
    // Clamp absurd flings so the pet never teleports through monitors.
    let speed = (vx * vx + vy * vy).sqrt();
    const MAX_SPEED: f64 = 4000.0;
    if speed > MAX_SPEED {
        vx = vx / speed * MAX_SPEED;
        vy = vy / speed * MAX_SPEED;
    }

    let bounds = BallisticBounds {
        left: bounds.0,
        top: bounds.1,
        right: bounds.0 + bounds.2,
        bottom: bounds.1 + bounds.3,
    };

    std::thread::Builder::new()
        .name("pet-ballistics".into())
        .spawn(move || {
            run_ballistics(
                &app,
                hwnd_raw,
                start_x,
                start_y,
                vx,
                vy,
                bounds,
                paused_guard,
                dragging_flag,
            );
            PET_BALLISTICS_ACTIVE.store(false, Ordering::Release);
        })
        .is_ok()
}

#[cfg(windows)]
fn run_ballistics(
    app: &AppHandle,
    hwnd_raw: isize,
    start_x: i32,
    start_y: i32,
    mut vx: f64,
    mut vy: f64,
    bounds: BallisticBounds,
    paused_guard: Arc<AtomicBool>,
    dragging_flag: Arc<AtomicBool>,
) {
    use windows_sys::Win32::UI::WindowsAndMessaging::{
        SetWindowPos, SWP_NOACTIVATE, SWP_NOSIZE, SWP_NOZORDER,
    };

    let hwnd = hwnd_raw as windows_sys::Win32::Foundation::HWND;
    let mut x = start_x as f64;
    let mut y = start_y as f64;
    let started = Instant::now();
    emit_physics(app, PhysicsEvent::Flying);

    loop {
        if started.elapsed().as_millis() > BALLISTICS_MAX_MS
            || paused_guard.load(Ordering::Relaxed)
            || dragging_flag.load(Ordering::Relaxed)
        {
            break;
        }

        let dt = (BALLISTICS_TICK_MS as f64 / 1000.0).min(MAX_STEP_DT);
        vy += GRAVITY * dt;
        x += vx * dt;
        y += vy * dt;

        let mut bounced = false;
        let win_w = pet_window_size(app).0 as f64;
        let win_h = pet_window_size(app).1 as f64;

        if x < bounds.left as f64 {
            x = bounds.left as f64;
            vx = vx.abs() * RESTITUTION;
            bounced = true;
        } else if x + win_w > bounds.right as f64 {
            x = bounds.right as f64 - win_w;
            vx = -vx.abs() * RESTITUTION;
            bounced = true;
        }
        if y < bounds.top as f64 {
            y = bounds.top as f64;
            vy = vy.abs() * RESTITUTION;
            bounced = true;
        } else if y + win_h > bounds.bottom as f64 {
            y = bounds.bottom as f64 - win_h;
            // Ground contact: friction skid + damped bounce.
            vx *= (1.0 - GROUND_FRICTION * dt).max(0.0);
            if vy.abs() < REST_VY {
                vy = 0.0;
            } else {
                vy = -vy.abs() * RESTITUTION;
            }
            bounced = true;
        }

        let rest =
            vy == 0.0 && vx.abs() < REST_VX && (y + win_h) >= bounds.bottom as f64 - 1.0;

        unsafe {
            let _ = SetWindowPos(
                hwnd,
                std::ptr::null_mut(),
                x as i32,
                y as i32,
                0,
                0,
                SWP_NOSIZE | SWP_NOZORDER | SWP_NOACTIVATE,
            );
        }

        if bounced {
            emit_physics(app, PhysicsEvent::Bounced);
        }
        if rest {
            break;
        }
        std::thread::sleep(Duration::from_millis(BALLISTICS_TICK_MS));
    }

    let _ = app.emit("kongdao-pet-physics", PhysicsEvent::Landed.as_str());
    save_window_pos(app);
}

#[cfg(windows)]
fn pet_window_size(app: &AppHandle) -> (i32, i32) {
    if let Some(win) = app.get_webview_window("main") {
        if let Ok(sz) = win.outer_size() {
            return (sz.width as i32, sz.height as i32);
        }
    }
    (420, 440)
}

#[cfg(windows)]
fn save_window_pos(app: &AppHandle) {
    // Reuse the crate-level saver so the landing spot persists across restarts.
    crate::save_window_pos_inner(app.clone());
}

#[cfg(not(windows))]
fn save_window_pos(_app: &AppHandle) {}

#[cfg(test)]
mod tests {
    use super::*;
    use std::time::Instant;

    fn trail(samples: &[(i128, i32, i32)]) -> Vec<(Instant, i32, i32)> {
        let now = Instant::now();
        samples
            .iter()
            .map(|(offset_ms, x, y)| {
                let t = now - Duration::from_millis(*offset_ms as u64);
                (t, *x, *y)
            })
            .collect()
    }

    #[test]
    fn release_velocity_estimates_px_per_second() {
        // 150 px travelled right in 100 ms -> ~1500 px/s.
        let t = trail(&[(150, 0, 0), (50, 150, 0)]);
        let (vx, vy) = compute_release_velocity(&t).expect("velocity");
        assert!((vx - 1500.0).abs() < 80.0, "vx={vx}");
        assert!(vy.abs() < 5.0);
    }

    #[test]
    fn stale_or_short_trails_do_not_throw() {
        // Newest sample too old: drag ended, hand was still.
        let t = trail(&[(600, 0, 0), (450, 150, 0)]);
        assert!(compute_release_velocity(&t).is_none());
        // Too few usable samples within the window.
        let t = trail(&[(10, 0, 0), (8, 1, 0)]);
        assert!(compute_release_velocity(&t).is_none());
    }

    #[test]
    fn speed_threshold_separates_drop_from_throw() {
        assert!(speed_exceeds_throw((1400.0, 0.0)));
        assert!(!speed_exceeds_throw((120.0, 30.0)));
    }
}
