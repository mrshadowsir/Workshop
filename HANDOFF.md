PROJECT: TanuAlarm
GOAL: Tanu (GF) ke liye beautiful alarm app; silent/DND me bhi full sound+vibration; quests solve karke hi band
VERSION: 1.2.1
STACK: Kotlin + Jetpack Compose (Material3), minSdk 26, AlarmManager.setAlarmClock, Foreground Service (sirf ringing me), GitHub Actions debug APK
PHASE: v1.1 changes coded (T25-T30), awaiting user test
DONE: T00-T24 (v1.0) + T43 gift finale (robo teddy + gift box + Instagram DM + Skip), T25 password hata diya, T26 permission gate pehle, T27 naya logo, T28 default 7AM roz alarm, T29 16 quests, T30 haptics+animations, T31 Sorry button skip (10/20/30 taps), T32 Play Protect fix, T33 crash fix + crash reporter, T42 1000 Morning Quests (roz 1), T41 build fix (DEFAULT_QUESTS missing), T40 7AM (delete nahi) + 8AM backup, T39 notification sticky + app khulte hi quest, T38 quests exactly-3 swap, T37 delete confirm + default 3 quests + ring retry + preview top, T36 min 3 quests ON, T35 USE_EXACT_ALARM fix, T34 logo T + app naam ST + UI effects + haptics default ON
SAFE_BASE_TASK: none
SAFE_BASE_ZIP: none
ACTIVE_TASK: none
NEXT: T43 test (quests ke baad teddy+gift, Instagram/Skip, song off); errors -> `error:`
BUILD: REQUIRED - NOT RUN (no network/Gradle here)
TEST: NOT RUN
DEVICE_TEST: pending
ISSUES: Build NOT RUN here. YT/YT Music fetch not possible (D02). Android full lock/Home-button block not guaranteed.
DECISIONS: docs/DECISIONS.md
CHANGED: T43 ui/Teddy.kt new, AlarmRing, AlarmActivity; password/lock hataya; ui/Gate.kt, ui/Quests.kt, ui/Fx.kt new; AppRoot, AlarmRing, Home, Editor, Screens, Data, RingService, icons
WIP_ZIP: none
TRANSFER_ZIP: none
