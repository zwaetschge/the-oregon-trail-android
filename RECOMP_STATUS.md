# The Oregon Trail — Recompilation Status (`RECOMP_STATUS.md`)

## Target Frozen Inventory
- **Game:** *The Oregon Trail* (Gameloft, Unreal Engine 4.27.2 `++UE4+Release-4.27-CL-17155196`)
- **Main Binary:** `TheOregonTrail/Binaries/Win64/TheOregonTrail_Win64_Shipping.exe` (PE32+ x86-64, 88,505,856 bytes, SHA-256 `3a460bc65c0dae03...`, base `0x140000000`, `SizeOfImage = 0x5727000`, 265,284 `.pdata` entries, unencrypted / no SteamStub)
- **Additional Guest Modules Loaded & Relocated:** 9 PhysX3 Win64 DLLs (`PxFoundation_x64.dll`, `PxPvdSDK_x64.dll`, `PhysX3Common_x64.dll`, `PhysX3_x64.dll`, `PhysX3Cooking_x64.dll`, `ApexFramework_x64.dll`, `APEX_Clothing_x64.dll`, `APEX_Legacy_x64.dll`, `NvCloth_x64.dll`) at `0x180000000`–`0x188000000`
- **Graphics API:** Direct3D 11 (`d3d11.dll`, `dxgi.dll`, feature level `0xb000`) → DXVK Native 1.9.2b → Vulkan
- **Audio API:** XAudio2.9 (`XAudio2_9Redist.dll`) + `libvorbisfile_64.dll` (natively bridged via `stb_vorbis`)
- **Total Game Data Size:** ~975 MiB (`pakchunk0-WindowsNoEditor.pak` + `pakchunk100-WindowsNoEditor.pak` + PhysX3 DLLs)
- **Inventory File:** `port/target-inventory.json`

## Milestones
- **M0 Target inventoried:** Verified (`probe_game.py`, 24 modules, 29 files)
- **M1 Lifting / JIT route verified:** Verified (`iced-x86` + Cranelift JIT & AOT, demand-chunked `MAX_INSNS = 4096`, 125,787+ functions compiled on Linux x86-64 host with 0 decode/compile errors)
- **M2 Initialization & desktop host trace:** Verified (all 10 PE modules loaded & relocated, PhysX3 initialized, D3D11 + DXVK swapchain created, XAudio2.9 streaming active, 0 missing imports)
- **M3 Interactive menus & 3D gameplay (Linux host):** Verified via Xvfb + Vulkan Lavapipe screenshots:
  - EULA screen (`Welcome to The Oregon Trail` + `CONFIRM`)
  - Intro screen & `Prologue / Accessibility / Main Menu` (`docs/shot_menu.png`, up to 41.1 FPS on CPU Lavapipe)
  - Live 3D Prologue gameplay (`GREENHORNS · Mar 6, 1849`, rain particles, 3D prairie/wagon/ox/characters, `docs/shot_gameplay.png`), save & `WindowsNoEditor` config files written
- **M4 Android `arm64-v8a` Clean-Room Lazy-JIT APK + Self-Build AOT sweep:**
  - Clean-Room Lazy-JIT APK: `out/TheOregonTrail-Android-Lazy-0.1.0.apk` (4.6 MiB, SHA-256 `dd16fda4c2d219877c793f576fd366d05a6bf43ffcea2b90135682933df9b426`), verified `0` lifted game symbols, `PT_LOAD` 16-KiB aligned (`0x4000`), `0` unconditional ARMv8.1 LSE instructions (`-march=armv8-a -moutline-atomics`), v2+v3 signed (`enableV4Signing = false`), `scripts/audit-clean-tree.py` PASS (`107` files, `0` findings).
  - Full-binary ARM64 AOT `.pdata` sweep (`ot-aot --target aarch64`): **`276,289 / 276,291`** functions compiled (`99.9993%`, `eh=15,907`, `decode_skip=2`, **`compile_skip=0`**, **`panics=0`**) in `73.8 s` (`328.2 MiB` ARM64 bundle).
- **M5 Physical ARM64 Android hardware gameplay QA:** **Not yet verified** — no physical ARM64 Android device was attached to this build host during this session; requires sideloading `out/TheOregonTrail-Android-Lazy-0.1.0.apk` on target Android hardware (Adreno / Mali) to confirm live GPU rendering, AAudio output, touch/gamepad input, and displayed FPS.

## Key Technical Fixes Made During Bring-Up
1. **UE 4.27 Mega-Function Chunking (`jit/src/decoder.rs`):** Capped per-unit decode budget to `MAX_INSNS = 4096` with tail-dispatch chunk splitting so generated UE4 functions compile on demand without exceeding instruction budget.
2. **CPUID Cache Line Size (`runtime/src/w64_jit.c`):** Implemented CPUID leaves `0x80000002`–`0x80000006` reporting a 64-byte L2 cache line (`ECX[7:0] = 64`), resolving `FWindowsPlatformMisc::GetCacheLineSize()` returning `0` and dividing by zero (`SE_TRAP`).
3. **MSVC x64 RTTI (`runtime/src/ue5_compat.c`):** Implemented real `RTTICompleteObjectLocator` + `RTTIClassHierarchyDescriptor` traversal for `__RTDynamicCast` and `__RTtypeid`, resolving a `SIGSEGV` during Prologue level load.
4. **MSVC Concurrency & CRT (`runtime/src/ue5_compat.c`, `k32_sync.c`, `k32_file.c`, `win_extra.c`):** Added thread-owner tracking for `_Mtx_current_owns`/`_Mtx_trylock` across `_Cnd_wait`/`_Cnd_timedwait`, `_Thrd_sleep`, `_Query_perf_frequency`/`_Query_perf_counter`, Unix-epoch `_Xtime_get_ticks`, `_beginthreadex`/`_endthreadex`, `CreateFileMappingA`, `_wrename`, `_wremove`, `_fpclass`, `UuidToStringA`/`RpcStringFreeA`, `_difftime64`, and `_Random_device`.
5. **Offline Steam Default (`runtime/src/steam.c`):** Enabled offline Steam shim by default (`AppID 2013360`) so clicking **CONFIRM** on the EULA enters the game cleanly without requiring a running Steam client.
6. **Android Port Standards (`android/`):** Bilingual EN+DE launcher, SAF folder + flat/nested ZIP/ZIP64 + SD-card (`getExternalFilesDirs`) import, Custom Vulkan Driver `.zip`/`.so` SAF import via `libadrenotools`, 1-Tap Copy Log + SAF Export Log for GitHub, Xiaomi/POCO phantom-gamepad filtering in `PadView.java`, `onTaskRemoved` clean exit, and `d3d11.floatControls = False` + `dxvk.numCompilerThreads = 2` in `dxvk.conf`.
