# Jarvis — Android app (native, Java)

Ye ek **native Android app** hai (Java + Gradle project), HTML page nahi.
APK GitHub Actions se automatically banti hai — computer par Android Studio ki zaroorat nahi.

## Kya karti hai

- **Baatein** — Hinglish me, dost jaisi, filmy andaaz (Setting me band kar sakte ho)
- **Joke aur shayari**
- **Notes** — "yaad rakhna doodh lana", "notes dikhao"
- **Time, date, timer** — "5 minute ka timer"
- **Hisaab** — "18% of 2400"
- **WhatsApp** — "whatsapp 9876543210 kal milte hain" (chat khulti hai, text bhara hua)
- **Call** — "call 9876543210" (dialer khulta hai)
- **Kholna / search** — "youtube kholo", "search karo train timing"
- **Battery**
- **Awaaz** — phone ki TextToSpeech, Hindi female voice (pitch thoda high)
- **Mic** — Android ka speech recognizer (Google app se)

Offline sab chalta hai. Online AI optional hai: Setting me apni API base URL + model + key
daal do, phir app us API se jawab degi. Key sirf phone me rehti hai.

## APK kahan milegi

Har push par GitHub Actions:

1. debug APK build karta hai
2. artifact `app-debug-apk` upload karta hai
3. GitHub Release bana ke usme APK attach karta hai

Release page: `https://github.com/<user>/<repo>/releases`
Actions tab: `https://github.com/<user>/<repo>/actions`

Phone par release se `.apk` download karo → "Install unknown apps" allow karo → install.

## Build details

| Cheez | Value |
|---|---|
| AGP | 9.1.1 |
| Gradle | 9.3.1 |
| JDK | 17 (Temurin) |
| Build command | `gradle :app:assembleDebug --stacktrace --no-daemon` |
| APK path | `app/build/outputs/apk/debug/app-debug.apk` |
| Artifact name | `app-debug-apk` |
| Release tag | `debug-apk-build-<run>-<attempt>` |
| Release asset | `<repo>-debug-build-<run>.apk` |

## Files

```
app/src/main/java/com/jarvis/dost/MainActivity.java   chat screen, mic, TTS
app/src/main/java/com/jarvis/dost/Brain.java          dimaag: commands + persona + online AI
app/src/main/java/com/jarvis/dost/SettingsActivity.java
app/src/main/res/layout/                              UI
app/src/main/res/drawable/                            bubbles, buttons, icon
.github/workflows/build-apk.yml                       APK build + release
```

## Khud build karna ho (Android Studio)

1. Android Studio me `Open` → is folder ko select karo
2. Gradle sync hone do (JDK 17 set hona chahiye)
3. Run ▶ ya `Build > Build APK(s)`

## Aage jod sakte ho

- Wake word ("hello jarvis") — Android SpeechRecognizer continuous mode ya Porcupine
- Contacts book, reminders with notification
- Hindi/English switch
