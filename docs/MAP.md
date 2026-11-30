# MAP (package com.tanu.alarm)
- MainActivity (seed default 7AM alarm + reschedule) -> ui/AppRoot (PermGate pehle -> drawer/menu -> screens: home, editor, quests, tone, notes, theme, settings, about)
- data/Data.kt: Alarm, AlarmStore (JSON prefs), SettingsStore (theme, dark, gentle, voice, toneUri, together, streak, notes)
- alarm/AlarmScheduler: nextTrigger, schedule (setAlarmClock), cancel, rescheduleAll
- alarm/Receivers: AlarmReceiver (fire -> RingService), BootReceiver (reschedule)
- alarm/RingService: foreground, full-screen notif, STREAM_ALARM max, vibration, DND temp-allow, TonePlayer
- alarm/AlarmActivity + ui/AlarmRing: lock-screen par quests (ui/Quests.kt, 16 types), sweet message + hearts
- tone/TonePlayer: custom uri > res/raw/tanvi_wakeup > default tune + TTS "Good Morning Tanvi"
- ui/Gate.kt: PermGate (first screen), QuestsScreen. ui/Fx.kt: Hx haptics, Backdrop, TanuLogo, BouncyButton
- Perms.kt: notif, fullscreen, battery, DND, overlay checks + settings intents
