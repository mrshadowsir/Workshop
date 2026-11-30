D01 Stack: native Kotlin + Compose (smooth 60/120Hz, alarm APIs reliable). Flutter/RN nahi.
D02 Ringtone: YT/Google Music se auto-fetch nahi hoga (audio download ToS violation, official API nahi). Safe replacement:
  a) Default = TTS voice "Good Morning Tanvi, uth jao, subah ho gayi" (offline, Hindi) + built-in alarm tone;
  b) Tum apni mp3/voice recording `app/src/main/res/raw/tanvi_wakeup.mp3` me daalo -> wahi default;
  c) App me "Apni ringtone chuno" (phone ki file picker).
D03 Silent/Mute/Vibrate: audio STREAM_ALARM + alarm volume max force. DND "Total silence" me alarm block ho sakta hai -> one-time "DND access" permission screen.
D04 Password: build-time file `secrets/password.txt` (gitignored, tum khud likhoge) YA GitHub Secret `APP_PASSWORD`. Use = app lock + alarm emergency dismiss. App me hashed (SHA-256+salt). Placeholder: CHANGE_ME.
D05 Math: 3 questions (+, -, x); sab sahi hone par hi dismiss. Galat -> naya question. Back/home block (best effort; Android full lock nahi deta).
D06 Alarm screen: full-screen intent + showWhenLocked/turnScreenOn; foreground service; reboot par re-schedule; battery optimization exemption prompt.
D07 Build: GitHub Actions -> debug APK artifact. Release signing baad me, keystore tum khud.
D08 Offline, no login, no paid service, no ads.
D09 Storage: Room/KSP ki jagah SharedPreferences+JSON (kam dependency, kam build risk). Alarm model: data/Data.kt.
D10 User ke kehne par "all-in-one" mode: T01–T24 ek saath banaye, user ek baar me test karega. Build yahan compile nahi hua (no network).
D11 Alarm schedule: setAlarmClock (exact-alarm permission nahi chahiye, Doze me bhi chalta hai).
