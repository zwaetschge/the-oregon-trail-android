# Changelog

## 0.1.2 (2026-12-14) — First-Class 4:3 / 16:10 / 31:27 / Ultrawide Aspect Ratio & Readable Plum Branding

- **Aspect Ratio & Resolution Selectors (EN + DE):** Added `Resolution` (`720p | 900p | 1080p | Native | 540p`) and `Aspect Ratio` (`Auto (Device) | 4:3 | 16:10 | 16:9 | Stretch`) with dynamic aspect-aware width computation (no hardcoded 16:9).
- **Centered Letterbox/Pillarbox & 1:1 Touch:** Centered `SDLSurface` (`CENTER_IN_PARENT`) on a black background synced to `OnLayoutChangeListener`, and mapped `PadView` taps 1:1 relative to `mSurface` bounds.
- **Full DXGI / `EnumDisplaySettings` Mode List:** Exposed dynamic `renderW×renderH` first plus standard 4:3, 16:10, 3:2, and 16:9 modes in `runtime/src/user32.c` (`w64_user32_mode`, shared with DXVK `hp_wsi.cpp`).
- **Plum Productions Branding:** Updated to the trimmed transparent `1086×933` PNG rendered at `180 dp` centered banner height so `https://github.com/zwaetschge` is clearly legible.

## 0.1.1 (2026-12-13) — Galaxy Tab S8 Ultra Hardware Verification & Adreno 730 Fixes

- **Real ARM64 Android Hardware Verified (Samsung Galaxy Tab S8 Ultra `SM-X900`, Adreno 730, Android 16):**
  - **59.0–59.5 FPS** across EULA, Title Screen, Intro, Prologue Select, and Main Menu (`~700 MB RSS`).
  - **56.1–59.3 FPS** in live 3D Prologue gameplay (`GREENHORNS` → `HOLY MOSES · Mar 6, 1849`, `1280x800`, `~770 MB RSS`, 50th percentile GPU `2 ms`).
  - Verified touch pass-through, `Pad` overlay toggle, SD-card game data detection, and clean background/resume Vulkan surface re-attachment.
- **Adreno 730 DXVK Native `BGRA8_TYPELESS` + UAV Fix (`gfx/dxvk/prepare.py`):**
  - Added `VK_FORMAT_R8G8B8A8_UNORM` to the BGRA8 typeless format family with `VK_IMAGE_CREATE_EXTENDED_USAGE_BIT`, updated `CheckViewCompatibility`, and remapped unsupported `BGRA8_UNORM` UAV views to `R8G8B8A8_UNORM`, fixing `CreateTexture2D` / `CreateUnorderedAccessView` `E_INVALIDARG` on stock Adreno Vulkan drivers.
- **Android FUSE/exFAT Boot-Speed Fix (`runtime/src/k32_file.c`):**
  - Skipped redundant `ci_resolve()` directory walks under Android `/storage/` and `/sdcard/`, fixing a 3+ minute startup stall on SD-card FUSE storage.
- **Shared XAudio2.9 + WASAPI Master Mixer & `MSVCP140` Stream Read Support (`runtime/src/xaudio2.c`, `runtime/src/wasapi.c`, `runtime/src/ue5_compat.c`):**
  - Merged WASAPI (`VoxSoundSystem`) and XAudio2.9 into a single 48 kHz AAudio master mixer (`0` underruns, `0` starved) and implemented virtual `basic_istream` / `basic_streambuf` read/seek dispatch.
  - *Known issue:* Gameloft `VoxSoundSystem` currently writes `0.000` peak buffers (silent) despite active 48.0 kHz streaming; tracked for v0.1.2.
- **Launcher Polish (`android/`):**
  - Added official clickable transparent **Plum Productions** logo (`res/drawable-nodpi/plum_productions_logo.png`) and accurate `SD Card` / `SD-Karte` source indicator.
  - Bumped `versionCode` to `2` (`out/TheOregonTrail-Android-Lazy-0.1.1.apk`, 5.2 MiB, same release keystore for in-place upgrades).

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
