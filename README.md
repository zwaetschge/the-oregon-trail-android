# The Oregon Trail — Android Port (`arm64-v8a`)

Clean-room Win64 static/lazy recompilation runtime for **The Oregon Trail** (Gameloft, Unreal Engine 4.27.2 Win64, Direct3D 11) on Android `arm64-v8a`.

> **Legal / Clean-Room Notice:** This repository and its prebuilt Lazy-JIT APK contain **zero** copyrighted game files, zero lifted game code, zero assets, and zero keys. You must provide your own legally owned PC copy of *The Oregon Trail* (Steam or DRM-free).

![Galaxy Tab S8 Ultra 3D Gameplay](docs/shot_tabs8_gameplay.jpg)
![Galaxy Tab S8 Ultra Main Menu](docs/shot_tabs8_menu.jpg)
![Galaxy Tab S8 Ultra Launcher](docs/shot_tabs8_launcher.jpg)

---

## Two Ways to Run on Android (Dual-Mode)

### 1. Prebuilt Clean-Room Lazy-JIT APK (Instant On-Device Setup)
Download `TheOregonTrail-Android-Lazy-0.1.1.apk` from Releases (or build with `./build.sh --lazy`).
- Contains **0** lifted game symbols and **0** game assets.
- Compiles x86-64 `.pdata` functions on-device via Cranelift directly to native ARM64 machine code with a persistent relocatable disk cache (`user/jit_cache/otjit-v1-aarch64-<sha16>.bin`) so subsequent launches start in seconds.
- Import your own PC copy of *The Oregon Trail* directly on your Android device (~1.0 GB) via:
  - **Choose Folder** (Android SAF folder picker),
  - **Choose Data Pack (ZIP)** (flat or nested ZIP / ZIP64 archive, or auto-unpacked from `Android/obb/ch.plum.oregontrail/`), or
  - **USB / SD Card copy** into `Android/data/ch.plum.oregontrail/files/game` (primary storage or SD card).

### 2. Reproducible Self-Build AOT APK (Maximum CPU Performance)
Build a native ARM64 AOT APK directly from your own PC installation on Linux, macOS, or Windows (WSL2 / Docker Desktop), with automatic Lazy-JIT fallback for any unharvested functions:

```sh
# Clean-Room Lazy-JIT APK (no PC game files needed):
./build.sh --lazy

# Self-Build ARM64 AOT APK from your own PC copy (with Lazy-JIT fallback):
./build.sh "/path/to/The Oregon Trail"
```

Outputs are written to `out/` alongside `out/SHA256SUMS.txt`:
- `out/TheOregonTrail-Android-Lazy-0.1.1.apk`
- `out/TheOregonTrail-Android-AOT-0.1.1.apk`

---

## Architecture & Highlights

- **CPU (`jit/`):** Clean-room Rust `iced-x86` + Cranelift ARM64/x86-64 JIT & AOT cross-compiler (`libotjit.a`, `ot-aot`) with demand-chunked decoding (`MAX_INSNS = 4096`) for large UE 4.27 functions, Win64 SEH/C++ EH support, multi-module PE relocation (`TheOregonTrail_Win64_Shipping.exe` + all 9 PhysX3 DLLs), and persistent disk code cache.
- **Graphics (`gfx/`):** Direct3D 11 + DXGI → **DXVK Native 1.9.2b** → Vulkan (`ANativeWindow` on Android, X11 on Linux host), with Qualcomm `d3d11.floatControls = False`, `DXVK_STATE_CACHE_PATH`, opaque present alpha, and **Custom Vulkan Driver import** (`.zip` Adrenotools / `.so` via SAF, plus `Auto | Turnip | System | Custom`).
- **Audio (`runtime/src/xaudio2.c`, `runtime/src/vorbis.c`):** Native XAudio2.9 stereo float mixer (`WAVEFORMATEXTENSIBLE`) + `stb_vorbis` `libvorbisfile_64.dll` implementation over SDL3 AAudio low-latency playback.
- **Win64 / UE 4.27 Runtime (`runtime/src/`):** Full MSVC x64 RTTI (`__RTDynamicCast` & `__RTtypeid`), MSVC mutex/condvar ownership (`_Mtx_current_owns`, `_Cnd_timedwait`, `_Thrd_sleep`, `_Query_perf_frequency`, `_Xtime_get_ticks`), CPUID `0x80000006` 64-byte cache line reporting, atomic save support (`_wrename`, `_wremove`), and offline Steam shim.
- **Bilingual Android Launcher (EN/DE):** Automatic English and German localization following system language, resolution cap (`1280px` default + Full Native toggle), Clear JIT Cache button, hardware gamepad auto-hide (with Xiaomi/POCO phantom-sensor filtering), **1-Tap Copy Log**, and **Export Log for GitHub** via Android SAF.

---

## Linux Host Debug Build

```sh
sh tools/build_host_lazy.sh
DISPLAY=:0 W64_ARGS="-d3d11 -nosplash -windowed -ResX=1280 -ResY=720" \
  ./build/host-lazy/oregontrail-lazy "/path/to/The Oregon Trail" ./work/user
```

## Clean-Tree Audit

Before committing or releasing:
```sh
python3 scripts/audit-clean-tree.py
```

## License

MIT — see [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
