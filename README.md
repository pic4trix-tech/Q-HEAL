# 🎧 Q-HEAL — Paisajes Sonoros y Acompañamiento en Frecuencia (Android)

**Q-HEAL** es una aplicación nativa para Android (Kotlin + Jetpack Compose + Web Audio API) creada para **acompañarte con sonidos, tonos y paisajes de frecuencia** en momentos de calma, lectura, enfoque, descanso o meditación.

> **Aviso importante:** Q-HEAL es una herramienta de acompañamiento y bienestar sonoro. **No es un dispositivo médico ni diagnostica, trata ni cura enfermedades.**

---

## 💛 Support the project / Apoya el proyecto

Q-HEAL is **free, ad-free, and tracker-free**. If it accompanies your day and helps you relax, you can support development with any amount:

[![Donate](https://img.shields.io/badge/Donate-Support%20Q--HEAL-635BFF?style=for-the-badge&logo=stripe&logoColor=white)](https://buy.stripe.com/aFa3cu4JGggk2ENfuibbG01)

*(Stripe automatically shows **MXN** in Mexico and **USD** elsewhere. Direct MXN link: [donate in MXN](https://buy.stripe.com/cNi8wO5NK9RWenv4PEbbG02). Voluntary donations grant no exclusive features or priority.)*

---

## ✨ Key Features

- **100 Ambient Soundscape Presets:** Curated tones for calm, focus, reading, rest, and meditation (no medical claims).
- **Real-Time Web Audio Synthesis:** Dual-frequency sine oscillator engine with smooth gain fade-in and live `AnalyserNode` waveform visualization.
- **Offline WAV Export:** Renders 16-bit stereo PCM `.wav` files directly to `Downloads/Q-HEAL/` via native Android `MediaStore` bridge.
- **Instant Search & Filters:** Filter by preset category, frequency (`432 Hz`, `528 Hz`, `7.83 Hz`, `963 Hz`), or favorites (`localStorage`).
- **100% Offline:** All assets, UI, and audio synthesis run locally on the device.

---

## 📄 License

Published under **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE).
