# Tasbee

A tasbih (prayer-bead) counter for Android, with tips on what to say and recite.

## Features

- **Counter**: tap the big circle to count. It vibrates on each count and pulses when you reach your target (33, 99, 100, a custom number, or no limit). There's an undo (−1) button and a reset. Today's and all-time totals are kept.
- **Tips**: the counter screen suggests a dhikr or surah to say, with its virtue and hadith reference. Tap *Count this* to start counting it, or *Next tip* for another.
- **Dhikr**: 14 phrases of remembrance in Arabic, transliteration and English, each with how often to say it, why, and its source.
- **Guided routines**: after-prayer tasbih (33/33/33 + tahlil), before sleeping (33/33/34), and the morning and evening "three Quls". The counter moves to the next step for you.
- **Surahs**: Al-Fatihah, Ayat al-Kursi, the end of Al-Baqarah, Al-Ikhlas, Al-Falaq, An-Nas, Al-Kafirun, Al-Kawthar and Al-'Asr, in Uthmani script with transliteration, translation and a tip.
- **Settings**: vibration on or off, keep the screen on, and count with the volume buttons.

## Install on your phone

Every push builds the app on GitHub (see the **Actions** tab).

- **From a release** (builds of `main`): open **Releases → latest** on your phone, download `tasbee.apk`, and open it.
- **From any build**: open **Actions → Build APK →** a run **→ Artifacts → tasbee-apk**. This downloads a zip that contains `tasbee.apk`.

Android will ask you to allow installing apps from your browser or file manager the first time. Every build is signed with the same key, so new versions install over the old one and keep your counts.

## Build locally

Requires JDK 17 and the Android SDK (or Android Studio):

```
./gradlew assembleRelease
```

## Sources

- Quran Arabic: King Fahd Complex Uthmani text, via [QuranEnc](https://quranenc.com). English: Saheeh International. Both come from the [`quran-json`](https://www.npmjs.com/package/quran-json) package; `tools/generate_quran_text.py` regenerates `QuranText.kt` from it.
- Hadith references use [sunnah.com](https://sunnah.com) numbering.
- Arabic font: [Amiri Quran](https://github.com/aliftype/amiri), SIL Open Font License (`third_party/AmiriQuran-OFL.txt`).

The signing key in `app/tasbee-sideload.jks` is for sideloading only. It is public, so don't use it for a Play Store release.
