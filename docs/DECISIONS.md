D01 Stack: native Kotlin + Compose (smooth 60/120Hz, alarm APIs reliable). Flutter/RN nahi.
D02 Ringtone: YT/Google Music se auto-fetch nahi hoga (audio download ToS violation, official API nahi). Safe replacement:
  a) Default = TTS voice "Good Morning Tanvi, uth jao, subah ho gayi" (offline, Hindi) + built-in alarm tone;
  b) Tum apni mp3/voice recording `app/src/main/res/raw/tanvi_wakeup.mp3` me daalo -> wahi default;
  c) App me "Apni ringtone chuno" (phone ki file picker).
D03 Silent/Mute/Vibrate: audio STREAM_ALARM + alarm volume max force. DND "Total silence" me alarm block ho sakta hai -> one-time "DND access" permission screen.
D04 (REMOVED in v1.1) Password: app lock aur emergency unlock dono hata diye. Ab koi password/secret nahi.
D05 (v1.1) Quests: 16 types (math, pattern, typing, unscramble, count, odd-one, stroop, equation, riddle, tap-order, memory, shake, hold). Default 3 random per alarm (Menu>Quests: 1-5, har quest ON/OFF, Try). Sab solve => dismiss. Galat => naya sawaal. 2 baar "Dusra quest" swap. Back block best effort.
D06 Alarm screen: full-screen intent + showWhenLocked/turnScreenOn; foreground service; reboot par re-schedule; battery optimization exemption prompt.
D07 Build: GitHub Actions -> debug APK artifact. Release signing baad me, keystore tum khud.
D08 Offline, no login, no paid service, no ads.
D09 Storage: Room/KSP ki jagah SharedPreferences+JSON (kam dependency, kam build risk). Alarm model: data/Data.kt.
D10 User ke kehne par "all-in-one" mode: T01–T24 ek saath banaye, user ek baar me test karega. Build yahan compile nahi hua (no network).
D11 Alarm schedule: setAlarmClock (exact-alarm permission nahi chahiye, Doze me bhi chalta hai).
D12 Permission gate: app khulte hi pehle Settings screen (notif, full-screen, battery, DND, overlay). Sab ho to app khulti hai. Critical 3 ke baad hi "Baad me" (DND/overlay skip) milta hai, taaki kisi phone par intent na khule to atak na jaye.
D13 Default alarm: pehli baar 7:00 AM, roz (1..7). Agar pehle se wahi alarm ho to duplicate nahi. Naye alarm ka default repeat bhi roz.
D14 Battery: koi background service/worker nahi. Sirf AlarmManager.setAlarmClock (system-level, zero drain). RingService sirf alarm bajte waqt (max 15 min, wakelock 15 min). UI animations sirf foreground me.
D15 Haptics: View.performHapticFeedback (permission nahi, ring vibration cancel nahi karta). Settings me ON/OFF. Ring vibration = heartbeat pattern.
D16 Logo: alarm clock + bells + heart (vector), pink-violet gradient, monochrome layer bhi.
D17 Sorry button: quest na aaye to "Sorry" button (quest 1: 10, quest 2: 20, quest 3: 30, ... 10*(step+1) baar) dabane par wo quest skip. Sab quests ho jaye to alarm band.
D18 Play Protect "Harmful app blocked" fix: SYSTEM_ALERT_WINDOW (overlay, use nahi hota tha) aur REQUEST_IGNORE_BATTERY_OPTIMIZATIONS hataye. Battery ke liye system list screen khulti hai. ACCESS_NOTIFICATION_POLICY add (DND access list me app dikhne ke liye). Gate ab 4 permissions.
D19 Crash fix v1.1.2: logo painterResource hata ke Canvas se draw; TanuApp crash logger + MainActivity crash screen (error copy/ bhejo). Startup seed/reschedule try-catch.
D20 (v1.2.0) App naam ab "ST" (launcher label, header, drawer, about, notification channel). Package com.tanu.alarm same.
D21 Logo: gradient tile par bada "T" + dil + sitare; app ke andar glow halo, shine sweep, ghoomte dots, tap par pop+haptic. Launcher icon bhi T.
D22 UI effects: twinkle sitare (Backdrop), shimmer header, staggered alarm cards, pulse "+" button, home par 6 falling hearts. Sab sirf foreground me.
D23 Haptics default ON (SettingsStore default true + is update par ek baar force ON; Settings me band kar sakte ho).
D24 Android 14+/16: setAlarmClock ko USE_EXACT_ALARM/SCHEDULE_EXACT_ALARM chahiye (SecurityException crash). Manifest me dono add + schedule() try/catch fallback.
D25 Quests: kam se kam 3 ON compulsory (UI block + toast). Agar saved state me <3 ON ho (jaise sab OFF) to auto sab ON.
D26 Quests ab "qOn" (enabled set) me; default sirf 3 ON (add, pattern, riddle), kam se kam 3 ON. Purani off-set state ignore.
D27 Delete alarm: confirm dialog (ek click me delete nahi).
D28 Ring: notification me "Quest solve karo" action; jab tak solve nahi, har 8s screen par wapas lane ki best-effort koshish (Android background-start limits ke karan guaranteed nahi). Sirf quest solve ya Sorry skip se band.
D29 Tone: Preview button sabse upar, file chunte hi auto-preview, 20s me auto stop.
D30 Quests: hamesha exactly 3 ON (qOn3). Default Jod, Ghatao, Guna. Ek OFF => list ka agla OFF quest ON; ek ON => sabse purana ON wala OFF.
D31 Ring: notification delete hone par deleteIntent + 2s check se wapas; app (launcher) kholne par ringing ho to seedha AlarmActivity (quest) khulti hai, MainActivity finish.
D32 Do default alarms: 7:00 main (lock=1: delete nahi, pause ho sakta hai) + 8:00 backup (lock=2: delete/pause nahi; main pause hote hi apne aap ON, main ON hote hi backup OFF). ensureDefaults() har start par; syncBackup() toggle/reschedule par.
D33 Morning Quest: 1000 alag quests (ui/Daily.kt, 8 type x 125, deterministic). Roz ek: index = epochDay % 1000. Din ke pehle alarm par quest list ke shuru me 'daily' judta hai; solve/sorry ke baad us din dobara nahi (dailyDone). Dusra-quest swap isme off. Settings ke 3-quest list me nahi ginta.
D34 (v1.2.1) Quests ke baad finale: robotic teddy (emotions) + gift box. Gift dabao -> Instagram DM button (ig.me/m/ms__trader__9, app>browser>profile). Song/vibration tab tak chalta hai jab tak Instagram ya Skip na dabe. Instagram: song off -> teddy 'Thank you Tanvi' (TTS) -> teddy off -> Instagram. Skip: song off -> 'Bewakoof ladki' -> off -> band. TTS fail ho to 6s timer. Back button finale me bhi band.

D33 (T44) Ring rule alarm bajte waqt check: main 7 tabhi bajega jab ON; backup 8 tabhi jab main 7 OFF (flag nahi, live check). Toggle/save par rescheduleAll + purane/stale system alarms cancel. Editor save se main/backup ka ON/OFF nahi badalta.
D34 (T45) Permissions ab OPTIONAL: gate sirf pehli baar (Skip hamesha), Home hint 'Baad me' se chhup jata hai, Settings me hamesha. Bottom nav: Alarms/Games/Notes/Settings (baaki menu drawer me). 4 games quests ki tarah: match, catch, lights, react. Default 3 quests = match+catch+add (key qOn4, naya default sab par).
D35 (T46) Sci-fi layer: sab animations draw-phase only + foreground only (battery safe). SciFx.on switch (Settings, default ON). Cyber theme (index 3). Boot overlay ~1.6s sirf cold start.

- T47: main 7:00 ka switch OFF = sirf agli baar skip; backup 8:00 bajne ke baad auto ON. Editor se time badalna permanent hi hai.

- T48: ringing ke dauran STREAM_ALARM max lock; Gentle rise switch hataya (user: hamesha full).

- T53: ringing tab tak chalega jab tak user band na kare (battery drain accepted).

- T54: app message send verify nahi kar sakta; WhatsApp se wapas aane par "Good Girl" bolta hai.

- T56: assistant offline hai; samjhata aur hint deta hai, jawab nahi batata. Bolte waqt tune dheemi.
