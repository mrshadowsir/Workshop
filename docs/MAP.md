# MAP (package com.tanu.alarm)
- MainActivity -> ui/AppRoot (lock -> drawer/menu -> screens: home, editor, tone, notes, theme, settings, about)
- data/Data.kt: Alarm, AlarmStore (JSON prefs), SettingsStore (theme, dark, gentle, voice, toneUri, together, streak, notes)
- alarm/AlarmScheduler: nextTrigger, schedule (setAlarmClock), cancel, rescheduleAll
- alarm/Receivers: AlarmReceiver (fire -> RingService), BootReceiver (reschedule)
- alarm/RingService: foreground, full-screen notif, STREAM_ALARM max, vibration, DND temp-allow, TonePlayer
- alarm/AlarmActivity + ui/AlarmRing: lock-screen par 3 math (+,-,x), emergency password, sweet message + hearts
- tone/TonePlayer: custom uri > res/raw/tanvi_wakeup > default tune + TTS "Good Morning Tanvi"
- security/PasswordStore: SHA-256(salt+pw) vs BuildConfig.PW_HASH (app/build.gradle.kts: env APP_PASSWORD / secrets/password.txt)
- Perms.kt: notif, fullscreen, battery, DND, overlay checks + settings intents
