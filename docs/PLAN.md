# TanuAlarm PLAN
## Requirements (acceptance)
R01 Alarm add/edit/delete/on-off, repeat days, label -> list me dikhe, restart ke baad bhi rahe
R02 Time par alarm ring: locked/silent/vibrate/mute me bhi full volume + vibration
R03 Alarm par screen auto-open (lock screen ke upar)
R04 3 math questions (+, -, x); sab solve hone tak alarm band nahi
R05 Password (app lock + emergency dismiss) `secrets/password.txt` se
R06 Default tone: "Good Morning Tanvi uth jao, subah ho gayi" (TTS + raw file option); custom tone picker
R07 Menu button: Alarms, Tone, Theme, Love Notes, Settings, About
R08 Home: greeting "Good Morning Tanvi", next alarm countdown, alarm cards, "+" button
R09 Beautiful girly UI: rose/lavender pastel, rounded cards, soft gradients, cute animations
R10 Smooth 60/120Hz, no jank, lightweight
R11 Original logo + launcher icons, app name "Tanu"
R12 Tanu-special features (neeche)
R13 GitHub Actions se APK build
## Tanu-special features
- Daily romantic good-morning message (50+ lines, roz alag)
- Dismiss ke baad sweet message + falling hearts animation
- "Hum saath hain" days counter (date tum set karo)
- Theme: Rose / Lavender / Peach + dark mode
- Love Notes: tumhare likhe notes, alarm ke baad random dikhen
- Wake-up streak counter + cute badges
- Gentle-rise option (default full volume)
## Phases
P1 Foundation: skeleton, CI, theme, logo, menu, password lock
P2 Alarm core: Room, schedule, service, ring, permissions
P3 Math dismiss + emergency password
P4 Tone: TTS default, raw file, picker
P5 Tanu features + polish + perf
P6 Final regression
## Later
Widget, weather, release signing
| T25 | Password hatao | build.gradle, ui | Koi password nahi maanga | CODED |
| T26 | Permission gate pehle | ui/Gate.kt | Khulte hi settings screen | CODED |
| T27 | Naya logo | res/drawable | Naya icon | CODED |
| T28 | Default 7AM roz alarm | data/Data.kt | Pehli baar alarm list me | CODED |
| T29 | 16 quests | ui/Quests.kt | Alarm par quests | CODED |
| T30 | Haptics + animations | ui/Fx.kt | Tap par feel, smooth anim | CODED |
