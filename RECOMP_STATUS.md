# The Oregon Trail — Recompilation Status (`RECOMP_STATUS.md`)

## Target Frozen Inventory
- **Game:** *The Oregon Trail* (Gameloft, Unreal Engine 4.27.2 `++UE4+Release-4.27-CL-17155196`)
- **Main Binary:** `TheOregonTrail/Binaries/Win64/TheOregonTrail_Win64_Shipping.exe` (PE32+ x86-64, 88,505,856 bytes, SHA-256 `3a460bc65c0dae03...`, base `0x140000000`, `SizeOfImage = 0x5727000`, 265,284 `.pdata` entries, unencrypted / no SteamStub)
- **Additional Guest Modules Loaded & Relocated:** 9 PhysX3 Win64 DLLs (`PxFoundation_x64.dll`, `PxPvdSDK_x64.dll`, `PhysX3Common_x64.dll`, `PhysX3_x64.dll`, `PhysX3Cooking_x64.dll`, `ApexFramework_x64.dll`, `APEX_Clothing_x64.dll`, `APEX_Legacy_x64.dll`, `NvCloth_x64.dll`) at `0x180000000`–`0x188000000`
- **Graphics API:** Direct3D 11 (`d3d11.dll`, `dxgi.dll`, feature level `0xb000`) → DXVK Native 1.9.2b → Vulkan
- **Audio API:** Shared 48 kHz master mixer combining XAudio2.9 (`XAudio2_9Redist.dll`) + WASAPI (Gameloft `VoxSoundSystem`) + `libvorbisfile_64.dll` (natively bridged via `stb_vorbis`) over SDL3 AAudio
- **Total Game Data Size:** ~975 MiB (`pakchunk0-WindowsNoEditor.pak` + `pakchunk100-WindowsNoEditor.pak` + PhysX3 DLLs)
- **Inventory File:** `port/target-inventory.json`

## Milestones
- **M0 Target inventoried:** Verified (`probe_game.py`, 24 modules, 29 files)
- **M1 Lifting / JIT route verified:** Verified (`iced-x86` + Cranelift JIT & AOT, demand-chunked `MAX_INSNS = 4096`, 125,787+ functions compiled on Linux x86-64 host with 0 decode/compile errors)
- **M2 Initialization & desktop host trace:** Verified (all 10 PE modules loaded & relocated, PhysX3 initialized, D3D11 + DXVK swapchain created, XAudio2.9 + WASAPI streaming active, 0 missing imports)
- **M3 Interactive menus & 3D gameplay (Linux host):** Verified via Xvfb + Vulkan Lavapipe screenshots:
  - EULA screen (`Welcome to The Oregon Trail` + `CONFIRM`)
  - Intro screen & `Prologue / Accessibility / Main Menu` (`docs/shot_menu.png`, up to 41.1 FPS on CPU Lavapipe)
  - Live 3D Prologue gameplay (`GREENHORNS · Mar 6, 1849`, rain particles, 3D prairie/wagon/ox/characters, `docs/shot_gameplay.png`), save & `WindowsNoEditor` config files written
- **M4 Android `arm64-v8a` Clean-Room Lazy-JIT APK + Self-Build AOT sweep:**
  - Clean-Room Lazy-JIT APK (`v0.1.1`, `versionCode = 2`): `out/TheOregonTrail-Android-Lazy-0.1.1.apk` (5.2 MiB, SHA-256 `467463e349fbb4521806c6043bdf1b3c5ddfedc1845907c4e578c0ba69c6717f`), verified `0` lifted game symbols, `PT_LOAD` 16-KiB aligned (`0x4000`), `0` unconditional ARMv8.1 LSE instructions (`-march=armv8-a -moutline-atomics`), v3 signed (`enableV4Signing = false`), `scripts/audit-clean-tree.py` PASS (`111` files, `0` findings).
  - Full-binary ARM64 AOT `.pdata` sweep (`ot-aot --target aarch64`): **`276,289 / 276,291`** functions compiled (`99.9993%`, `eh=15,907`, `decode_skip=2`, **`compile_skip=0`**, **`panics=0`**) in `73.8 s` (`328.2 MiB` ARM64 bundle).
- **M5 Physical ARM64 Android hardware gameplay QA (Verified on Samsung Galaxy Tab S8 Ultra):**
  - **Device:** Samsung Galaxy Tab S8 Ultra (`SM-X900`, Snapdragon 8 Gen 1 / Adreno 730, Android 16, SD-card game data via `getExternalFilesDirs`).
  - **Vulkan / Display:** `1280x800` (16:10 aspect-preserved), `Adreno (TM) 730` via System Vulkan (`auto`, `libvulkan.so`), 50th percentile GPU frame time `2 ms`, `0` D3D11/DXVK errors.
  - **Measured FPS & Memory:**
    - EULA (`Welcome to The Oregon Trail`), Title Screen, Intro, Prologue Select, Main Menu Hub & Chisholm Trail Showcase: **59.0–59.5 FPS** (`~700 MB RSS`, `docs/shot_tabs8_menu.jpg`).
    - Live 3D Prologue gameplay (`GREENHORNS` → `HOLY MOSES · Mar 6, 1849`, rain particles, 3D prairie/wagon/ox/emigrants/Moses, interactive `Examine Julia` / `Examine David` choices): **56.1–59.3 FPS** (`~770 MB RSS`, `docs/shot_tabs8_gameplay.jpg`).
  - **Launcher, Input & Lifecycle:** Verified German localization, clickable Plum Productions logo, automatic SD-card status (`Spieldaten gefunden (SD-Karte).`, `docs/shot_tabs8_launcher.jpg`), short-tap pass-through across all menus & choices, `Pad` overlay toggle, and clean background (`KEYCODE_HOME`) → resume Vulkan surface re-attachment with 0 crashes.
  - **Audio / Known Issue:** Shared 48.0 kHz low-latency AAudio master mixer (`dev_frames=768`, `q=3328..4096`, `0` underruns) cleanly mixes both XAudio2.9 (`1875 cbs/10s`) and Gameloft `VoxSoundSystem` WASAPI (`480,000 frames/10s`, `0` starved); `VoxSoundSystem` currently outputs `0.000` peak buffers (silent) on both host and Android and is tracked for v0.1.2.

## Key Technical Fixes Made During Bring-Up
1. **UE 4.27 Mega-Function Chunking (`jit/src/decoder.rs`):** Capped per-unit decode budget to `MAX_INSNS = 4096` with tail-dispatch chunk splitting so generated UE4 functions compile on demand without exceeding instruction budget.
2. **CPUID Cache Line Size (`runtime/src/w64_jit.c`):** Implemented CPUID leaves `0x80000002`–`0x80000006` reporting a 64-byte L2 cache line (`ECX[7:0] = 64`), resolving `FWindowsPlatformMisc::GetCacheLineSize()` returning `0` and dividing by zero (`SE_TRAP`).
3. **MSVC x64 RTTI (`runtime/src/ue5_compat.c`):** Implemented real `RTTICompleteObjectLocator` + `RTTIClassHierarchyDescriptor` traversal for `__RTDynamicCast` and `__RTtypeid`, resolving a `SIGSEGV` during Prologue level load.
4. **MSVC Concurrency, Streams & CRT (`runtime/src/ue5_compat.c`, `k32_sync.c`, `k32_file.c`, `win_extra.c`):** Added thread-owner tracking for `_Mtx_current_owns`/`_Mtx_trylock` across `_Cnd_wait`/`_Cnd_timedwait`, `_Thrd_sleep`, `_Query_perf_frequency`/`_Query_perf_counter`, Unix-epoch `_Xtime_get_ticks`, full `basic_istream`/`basic_streambuf` virtual read/seek dispatch, `_beginthreadex`/`_endthreadex`, `CreateFileMappingA`, `_wrename`, `_wremove`, `_fpclass`, `UuidToStringA`/`RpcStringFreeA`, `_difftime64`, and `_Random_device`.
5. **Adreno 730 `DXGI_FORMAT_B8G8R8A8_TYPELESS` + UAV Fix (`gfx/dxvk/prepare.py`):** Added `VK_FORMAT_R8G8B8A8_UNORM` to the BGRA8 typeless format family, enabled `VK_IMAGE_CREATE_EXTENDED_USAGE_BIT`, updated `CheckViewCompatibility`, and remapped unsupported BGRA8 UAV views to `R8G8B8A8_UNORM` on stock Adreno Vulkan drivers lacking `VK_FORMAT_FEATURE_STORAGE_IMAGE_BIT` for `BGRA8_UNORM`.
6. **Android FUSE/exFAT Startup Optimization (`runtime/src/k32_file.c`):** Skipped redundant `ci_resolve()` directory walks under `/storage/` and `/sdcard/` (already case-insensitive FUSE/exFAT), reducing Tab S8 Ultra warm startup from 3+ minutes to ~20–30 s.
7. **Shared XAudio2.9 + WASAPI Master Mixer (`runtime/src/xaudio2.c`, `runtime/src/wasapi.c`):** Unified multi-client XAudio2 + WASAPI output into a single 48 kHz SDL3/AAudio mixer thread so WASAPI clients never deadlock on the shared audio stream queue.
8. **Offline Steam Default (`runtime/src/steam.c`):** Enabled offline Steam shim by default (`AppID 2013360`) so clicking **CONFIRM** on the EULA enters the game cleanly without requiring a running Steam client.
9. **Android Port Standards (`android/`):** Official clickable Plum Productions logo (`res/drawable-nodpi/plum_productions_logo.png`), bilingual EN+DE launcher, SAF folder + flat/nested ZIP/ZIP64 + SD-card (`getExternalFilesDirs`, accurately labeled `SD Card` / `SD-Karte`) import, Custom Vulkan Driver `.zip`/`.so` SAF import via `libadrenotools`, 1-Tap Copy Log + SAF Export Log for GitHub, Xiaomi/POCO phantom-gamepad filtering in `PadView.java`, clean exit on finish, and `d3d11.floatControls = False` + `dxvk.numCompilerThreads = 2` in `dxvk.conf`.
