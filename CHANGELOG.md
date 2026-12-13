# Changelog

## 0.1.0 (2026-12-13) — Initial Dual-Mode Android Port (Clean-Room Lazy JIT + Self-Build AOT)

- **Clean-Room Dual-Mode Build (`./build.sh --lazy` & `./build.sh "/path/to/The Oregon Trail"`):**
  - Prebuilt Clean-Room Lazy-JIT APK (`ch.plum.oregontrail`, `arm64-v8a`, `0` lifted game symbols, `0` game assets).
  - Reproducible Self-Build ARM64 AOT path (`ot-aot` Cranelift cross-compiler + automatic Lazy-JIT fallback).
- **UE 4.27.2 Win64 Runtime & Multi-Module PhysX3 Support:**
  - Relocates and JIT-compiles `TheOregonTrail_Win64_Shipping.exe` plus all 9 UE4 PhysX3/APEX/NvCloth Win64 DLLs.
  - Added demand-chunked decoding (`MAX_INSNS = 4096`), CPUID `0x80000006` 64-byte cache line reporting, real MSVC x64 RTTI (`__RTDynamicCast` / `__RTtypeid`), MSVC mutex/condvar ownership tracking, atomic save file rename/remove, and offline Steam shim (`AppID 2013360`).
- **Graphics & Audio:**
  - Direct3D 11 + DXGI via DXVK Native 1.9.2b (`d3d11.floatControls = False`, `dxvk.numCompilerThreads = 2`, `DXVK_STATE_CACHE_PATH`).
  - Native XAudio2.9 stereo float mixer + `stb_vorbis` over SDL3 AAudio.
- **Bilingual Android Launcher (EN + DE):**
  - On-device SAF folder, flat/nested ZIP/ZIP64, OBB, and SD-card (`getExternalFilesDirs`) import.
  - Custom Vulkan Driver import (`.zip` Adrenotools / `.so`) alongside `Auto | System | Custom`.
  - 1-Tap Copy Log + Export Log for GitHub via SAF, Clear JIT Cache button, and phantom-gamepad-safe touch overlay.
- **Verification:**
  - Verified on Linux x86-64 host (Xvfb + Vulkan Lavapipe) from cold boot through EULA acceptance, Main Menu / Prologue select (up to 41.1 FPS), and live 3D Prologue gameplay (`GREENHORNS · Mar 6, 1849`) with 0 missing imports and 0 crashes.
  - Physical ARM64 Android hardware gameplay verification pending on target device.
