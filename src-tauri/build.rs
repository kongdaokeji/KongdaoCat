fn main() {
    println!("cargo:rerun-if-env-changed=KONGDAOCAT_YY_THUNKS_OBJ");
    println!("cargo:rerun-if-env-changed=KONGDAOCAT_VC_LTL_LIB");
    println!("cargo:rerun-if-env-changed=KONGDAOCAT_WIN7_OLE32_SHIM_OBJ");
    #[cfg(feature = "win7")]
    {
        if let Ok(vc_ltl) = std::env::var("KONGDAOCAT_VC_LTL_LIB") {
            let trimmed = vc_ltl.trim();
            if !trimmed.is_empty() {
                println!("cargo:rustc-link-search=native={}", trimmed);
            }
        }
        if let Ok(shim) = std::env::var("KONGDAOCAT_WIN7_OLE32_SHIM_OBJ") {
            for part in shim.split(';') {
                let trimmed = part.trim();
                if !trimmed.is_empty() {
                    println!("cargo:rustc-link-arg-bin=KongdaoCat={}", trimmed);
                }
            }
        }
        if let Ok(obj) = std::env::var("KONGDAOCAT_YY_THUNKS_OBJ") {
            let trimmed = obj.trim();
            if !trimmed.is_empty() {
                println!("cargo:rustc-link-arg-bin=KongdaoCat={}", trimmed);
                println!("cargo:rustc-link-arg-bin=KongdaoCat=/SUBSYSTEM:WINDOWS,6.01");
            }
        }
    }
    if std::env::var("CARGO_CFG_TARGET_OS").as_deref() == Ok("macos") {
        println!("cargo:rerun-if-changed=native/trackpad.c");
        cc::Build::new()
            .file("native/trackpad.c")
            .compile("kongdaocat_trackpad");
        println!("cargo:rustc-link-lib=framework=CoreFoundation");
    }
    tauri_build::build()
}
