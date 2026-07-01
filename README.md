# English App

An offline English pronunciation and speaking coach for Mandarin native speakers.
Android · American accent baseline · daily practice fully offline (voice never leaves your phone).

> Target device: **Samsung Galaxy Z Fold 4**. Accent baseline: **General American**.

## What it will do (product vision)

You say an English sentence, and the app:
1. Corrects your pronunciation **word by word, phoneme by phoneme** (offline).
2. **Polishes** your English into a more natural, correct version.
3. Tracks every attempt locally and, over time, **summarizes the sounds you keep getting wrong, the words you mispronounce, and the grammar mistakes you repeat**.
4. Gives you a **10-minute daily practice** targeting your weak spots.

Full design docs (Chinese) live in the parent folder `English app/`.

## Build status / roadmap

This repository is built in phases. GitHub Actions compiles a debug APK on every push
(download it from the **Actions** tab → latest run → Artifacts → `EnglishApp-debug-apk`).

- [x] **Phase 1:** App shell (4 tabs), offline rule-based Polish engine + unit tests.
- [x] **Phase 2 (current):** Voice-first home. Tap the mic, speak English → offline on-device recognition → Polish + a preliminary "clarity" score.
- [ ] **Phase 2.5:** CMUdict target phonemes + word-by-word coloring.
- [ ] **Phase 3:** Neural pronunciation scoring (wav2vec2 phoneme model + GOP), "you said X instead of Y" diagnosis.
- [ ] **Phase 4:** Offline grammar engine (LanguageTool), local database, long-term summaries.
- [ ] **Phase 5:** Adaptive 10-minute daily plan (spaced repetition), content library.
- [ ] **Phase 6 (optional):** On-device small model for higher-quality rewriting (Fold 4 can run it).

## Tech stack

- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose
- Gradle (Kotlin DSL), AGP 8.5, Kotlin 2.0, compileSdk 34, minSdk 26

## How to get an installable APK (no dev setup needed)

1. Push lands on GitHub → the **Android CI** workflow runs automatically.
2. Open the repo **Actions** tab, click the latest successful run.
3. Download the `EnglishApp-debug-apk` artifact, unzip, and copy the `.apk` to your phone.
4. On the Fold 4, allow "install unknown apps" for your file manager, then tap the APK.

## License

TBD.
