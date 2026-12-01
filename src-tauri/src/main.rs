#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

fn main() {
    let args: Vec<String> = std::env::args().collect();
    if args.iter().any(|a| a == "--mcp") {
        kongdao_cat_pet_lib::run_mcp_stdio();
        return;
    }
    if args.iter().any(|a| a == "--hook") {
        kongdao_cat_pet_lib::run_hook_cli(&args);
        return;
    }
    if let Some(action) = kongdao_cat_pet_lib::parse_admin_autostart_cli_action(&args) {
        let code = kongdao_cat_pet_lib::run_admin_autostart_cli(action);
        std::process::exit(code);
    }
    kongdao_cat_pet_lib::run();
}
