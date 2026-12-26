PROJECT: TanuAlarm
GOAL: Tanu (GF) ke liye beautiful alarm app; silent/DND me bhi full sound+vibration; quests solve karke hi band
VERSION: 1.9.0
STACK: Kotlin + Jetpack Compose (Material3), minSdk 26, AlarmManager.setAlarmClock, Foreground Service (sirf ringing me), GitHub Actions debug APK
PHASE: v1.3 updates
DONE: T57 (ghoomne wala teddy, sirf voice; T56 card hataya), T56 (Tanu Assistant: voice help + hint), T55 (logo teal + midnight blue), T54 (Instagram ki jagah WhatsApp Good Morning + Good Girl), T52 (Sunrise theme, naya home, animations), T53 (15 min auto-stop hataya), T51 (timer screen + timer widget), T50 (agla alarm countdown widget), T49 (naya heart-clock logo), T48 (ringing me full alarm volume lock, gentle mode hataya), T47 (7 OFF sirf ek baar; 8 ke baad auto ON), T46fix2 (build error: NavigationBarItem import missing in AppRoot.kt fixed), T46dbg (workflow: fail par sirf e: errors neeche print + build-log artifact), T46fix (compile-safety: Games.kt me soft-keyword naam hataya; asli build error log chahiye), T46 sci-fi UI (ui/SciFi.kt: neon perspective grid + scan beam backdrop, HUD ring/radar, neon animated card border, header HUD, bottom neon line, boot 'SYSTEM ONLINE' screen, Cyber theme, Settings switch Sci-fi effects), T45 UI refresh (bottom nav, day chips, optional permissions: gate sirf pehli baar + Skip, Home hint dismiss) + 4 morning games (match, catch, lights, react; default quests = match+catch+add), T44 alarm rule fix (7 OFF => 7 nahi bajega, 8 backup bajega; fire-time check + stale alarm cleanup), T00-T24 (v1.0) + T43 gift finale (robo teddy + gift box + Instagram DM + Skip), T25 password hata diya, T26 permission gate pehle, T27 naya logo, T28 default 7AM roz alarm, T29 16 quests, T30 haptics+animations, T31 Sorry button skip (10/20/30 taps), T32 Play Protect fix, T33 crash fix + crash reporter, T42 1000 Morning Quests (roz 1), T41 build fix (DEFAULT_QUESTS missing), T40 7AM (delete nahi) + 8AM backup, T39 notification sticky + app khulte hi quest, T38 quests exactly-3 swap, T37 delete confirm + default 3 quests + ring retry + preview top, T36 min 3 quests ON, T35 USE_EXACT_ALARM fix, T34 logo T + app naam ST + UI effects + haptics default ON
SAFE_BASE_TASK: T53
SAFE_BASE_ZIP: TanuAlarm_v1.5.1_T53_candidate.zip
ACTIVE_TASK: T57 AWAITING_USER_VERIFICATION
NEXT: T52, T54, T55, T57 build + device test
BUILD: REQUIRED - NOT RUN (no Gradle here)
TEST: NOT RUN
DEVICE_TEST: pending (T52, T54, T55, T57)
ISSUES: Build NOT RUN here. YT/YT Music fetch not possible (D02). Android full lock/Home-button block not guaranteed.
DECISIONS: docs/DECISIONS.md
CHANGED: T57 ui/Assistant.kt, AlarmRing, AppRoot; T56 ui/Assistant.kt, AlarmRing, TonePlayer; T55 launcher icon colors; T54 Praise.kt, AlarmActivity, Teddy, MainActivity; T52 Theme, Home, AppRoot, Data, MainActivity; T53 RingService; T51 timer/, ui/Timer, RingService, AlarmActivity, TonePlayer, AppRoot, Manifest, widget res; T50 widget/NextAlarmWidget, widget res, Manifest, AlarmScheduler, Receivers, AppRoot; T49 launcher icons; T48 RingService, Screens, build.gradle; T47 AlarmScheduler, Receivers, Data, AppRoot, build.gradle; T46 ui/SciFi.kt new, Theme, Home, AppRoot, AlarmRing, Screens, Data, MainActivity, AlarmActivity; T45 ui/Games.kt new, Quests, Gate, AppRoot, Home, Data; T44 AlarmScheduler (shouldRing, rescheduleAll), Receivers, AppRoot toggle/editor; T43 ui/Teddy.kt new, AlarmRing, AlarmActivity; password/lock hataya; ui/Gate.kt, ui/Quests.kt, ui/Fx.kt new; AppRoot, AlarmRing, Home, Editor, Screens, Data, RingService, icons
WIP_ZIP: none
TRANSFER_ZIP: none
