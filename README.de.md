# The Oregon Trail — Android-Port (`arm64-v8a`)

Clean-Room Win64 Static/Lazy-Recompilation-Runtime für **The Oregon Trail** (Gameloft, Unreal Engine 4.27.2 Win64, Direct3D 11) auf Android `arm64-v8a`.

> **Rechtlicher Hinweis (Clean-Room):** Dieses Repository und die vorgefertigte Lazy-JIT-APK enthalten **keine** urheberrechtlich geschützten Spieldateien, keinen gelifteten Spielcode, keine Assets und keine Schlüssel. Du benötigst deine eigene legal erworbene PC-Kopie von *The Oregon Trail* (Steam oder DRM-frei).

![Galaxy Tab S8 Ultra 3D-Gameplay](docs/shot_tabs8_gameplay.jpg)
![Galaxy Tab S8 Ultra Hauptmenü](docs/shot_tabs8_menu.jpg)
![Galaxy Tab S8 Ultra Launcher](docs/shot_tabs8_launcher.jpg)

---

## Zwei Wege auf Android (Dual-Mode)

### 1. Vorgefertigte Clean-Room Lazy-JIT-APK (Sofort auf dem Gerät)
Lade `TheOregonTrail-Android-Lazy-0.1.1.apk` aus den Releases herunter (oder baue mit `./build.sh --lazy`).
- Enthält **0** geliftete Spielsymbole und **0** Spiel-Assets.
- Kompiliert x86-64-`.pdata`-Funktionen direkt auf dem Gerät per Cranelift in nativen ARM64-Maschinencode inkl. persistentem Disk-Cache (`user/jit_cache/otjit-v1-aarch64-<sha16>.bin`) für schnelle Folgestarts.
- Importiere deine eigene PC-Kopie (~1,0 GB) direkt auf dem Android-Gerät per:
  - **Ordner wählen** (Android-SAF-Ordnerauswahl),
  - **Datenpaket (ZIP) wählen** (flaches oder verschachteltes ZIP / ZIP64, oder automatisches Entpacken aus `Android/obb/ch.plum.oregontrail/`), oder
  - **USB / SD-Karten-Kopie** nach `Android/data/ch.plum.oregontrail/files/game` (interner Speicher oder SD-Karte).

### 2. Reproduzierbarer Self-Build AOT-Pfad (Maximale CPU-Leistung)
Kompiliere dir auf Linux, macOS oder Windows (WSL2 / Docker Desktop) eine native ARM64-AOT-APK aus deiner eigenen PC-Installation (inkl. automatischem Lazy-JIT-Fallback):

```sh
# Clean-Room Lazy-JIT-APK (keine PC-Spieldateien nötig):
./build.sh --lazy

# Self-Build ARM64-AOT-APK aus deiner eigenen PC-Kopie (mit Lazy-JIT-Fallback):
./build.sh "/pfad/zu/The Oregon Trail"
```

Ausgaben landen in `out/` zusammen mit `out/SHA256SUMS.txt`:
- `out/TheOregonTrail-Android-Lazy-0.1.1.apk`
- `out/TheOregonTrail-Android-AOT-0.1.1.apk`

---

## Funktionen & Architektur

- **CPU (`jit/`):** Clean-Room Rust `iced-x86` + Cranelift ARM64/x86-64 JIT & AOT Cross-Compiler (`libotjit.a`, `ot-aot`) mit Demand-Chunking (`MAX_INSNS = 4096`), Multi-Modul-PE-Relokation (`TheOregonTrail_Win64_Shipping.exe` + alle 9 PhysX3-DLLs) und persistentem Code-Cache.
- **Grafik (`gfx/`):** Direct3D 11 + DXGI → **DXVK Native 1.9.2b** → Vulkan mit `d3d11.floatControls = False`, `DXVK_STATE_CACHE_PATH` und **Custom-Vulkan-Treiber-Import** (`.zip` Adrenotools / `.so` per SAF, neben `Auto | Turnip | System | Benutzerdefiniert`).
- **Audio (`runtime/src/xaudio2.c`, `runtime/src/vorbis.c`):** Nativer XAudio2.9-Stereo-Float-Mixer + `stb_vorbis` über SDL3-AAudio.
- **Win64- / UE-4.27-Runtime:** Vollständiges MSVC-x64-RTTI (`__RTDynamicCast` & `__RTtypeid`), MSVC-Mutex-/Condvar-Semantik, CPUID-Cacheline-Erkennung (`0x80000006`), atomare Spielstandspeicherung (`_wrename`, `_wremove`) und Offline-Steam-Shim.
- **Zweisprachiger Android-Launcher (DE/EN):** Automatisch nach Android-Systemsprache, Auflösungsbegrenzung (`1280px` Standard + Volle native Auflösung), JIT-Cache leeren, automatisches Ausblenden des Touch-Overlays bei Hardware-Gamepads (inkl. Phantom-Sensor-Filter für Xiaomi/POCO), **Protokoll kopieren** und **Log für GitHub exportieren** via SAF.

## Lizenz

MIT — siehe [LICENSE](LICENSE) und [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
