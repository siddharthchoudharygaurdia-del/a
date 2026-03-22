# Schedule Alarm App

A personal Android alarm app that follows a **3-days ON / 1-day OFF** cycle,
rings for exactly **10 seconds**, then stops automatically. No snooze. No repeat.

---

## Your Daily Alarm Schedule (49 alarms)

| Time     | Alarm Name                  |
|----------|-----------------------------|
| 6:00 AM  | Walk & Green Tea            |
| 6:30 AM  | Fresh                       |
| 6:50 AM  | Walk                        |
| 7:00 AM  | Surya Namaskar & Exercise   |
| 7:30 AM  | Shower                      |
| 7:50 AM  | Dress                       |
| 8:00 AM  | Slot 1                      |
| 8:30 AM  | Jot Down                    |
| 8:50 AM  | Rest & Music                |
| 9:00 AM  | Slot 2                      |
| 9:30 AM  | Jot Down                    |
| 9:50 AM  | Home                        |
| 10:00 AM | Food                        |
| 10:30 AM | Walk                        |
| 10:50 AM | Get Ready                   |
| 11:00 AM | Slot 3                      |
| 11:30 AM | Jot Down                    |
| 11:50 AM | Rest & Music                |
| 12:00 PM | Slot 4                      |
| 12:30 PM | Jot Down                    |
| 12:50 PM | Nap                         |
| 1:00 PM  | Nap                         |
| 1:30 PM  | Nap                         |
| 1:50 PM  | Green Tea                   |
| 2:00 PM  | Slot 5                      |
| 2:30 PM  | Jot Down                    |
| 2:50 PM  | Rest & Music                |
| 3:00 PM  | Slot 6                      |
| 3:30 PM  | Jot Down                    |
| 3:50 PM  | Rest & Music                |
| 4:00 PM  | Slot 7                      |
| 4:30 PM  | Jot Down                    |
| 4:50 PM  | Rest & Music                |
| 5:00 PM  | Slot 8                      |
| 5:30 PM  | Jot Down                    |
| 5:50 PM  | Home                        |
| 6:00 PM  | Home                        |
| 6:30 PM  | Home                        |
| 6:50 PM  | Get Ready                   |
| 7:00 PM  | Slot 9                      |
| 7:30 PM  | Jot Down                    |
| 7:50 PM  | Rest & Music                |
| 8:00 PM  | Slot 10                     |
| 8:30 PM  | Jot Down                    |
| 8:50 PM  | Rest & Music                |
| 9:00 PM  | Food                        |
| 9:30 PM  | Talk                        |
| 9:50 PM  | Walk                        |
| 10:00 PM | Sleep                       |

---

## How to Build & Install (Step-by-Step)

### STEP 1 — Install Android Studio (Free)
- Download from: https://developer.android.com/studio
- Install it (Windows, Mac, or Linux all supported)
- First launch will auto-download Android SDK — let it finish

### STEP 2 — Open the Project
1. Extract this ZIP somewhere on your computer
2. Open Android Studio
3. Click **File → Open**
4. Navigate to the `ScheduleAlarm` folder and click **OK**
5. Wait for "Gradle sync" to finish (bottom status bar — can take 2–5 min first time)
6. If prompted about missing Gradle wrapper jar, click **"Use Gradle wrapper"**

### STEP 3 — Enable Developer Mode on Your Phone
1. Go to **Settings → About Phone**
2. Find **"Build Number"** and tap it **7 times rapidly**
3. You'll see "You are now a developer!"
4. Go back to **Settings → Developer Options**
5. Turn ON **"USB Debugging"**

### STEP 4 — Connect Your Phone & Install
1. Connect phone to PC with a USB cable
2. On the phone: tap **"Allow USB Debugging"** when the popup appears
3. In Android Studio, your phone name appears in the toolbar dropdown
4. Click the **▶ Run** (green play) button
5. The app installs and opens automatically on your phone!

### Alternative — Build a standalone APK file
1. **Build → Generate Signed Bundle / APK**
2. Choose **APK → Debug → Next → Finish**
3. Find the APK at `app/build/outputs/apk/debug/app-debug.apk`
4. Copy it to your phone (WhatsApp to yourself, Google Drive, USB)
5. On phone: tap the file → **Install** (allow "unknown sources" if asked)

---

## First-Time Setup on Your Phone

1. Open the **Schedule Alarm** app
2. Grant **"Schedule Exact Alarms"** permission when asked (Settings page opens)
3. Tap **"▶ Activate / Reschedule Alarms"**
4. The app schedules all 49 alarms for the next 28 days!
5. Today is automatically Day 1 of the 3-on/1-off cycle

### If you want to change which day the cycle starts from:
- Tap **"🔄 Reset — Make Today Day 1"**

---

## App Behaviour

| Feature          | Detail                                              |
|------------------|-----------------------------------------------------|
| Ring duration    | Exactly **10 seconds**, then silent automatically   |
| Snooze           | ❌ None                                              |
| Repeat           | ❌ None                                              |
| Pattern          | ✅ ON Mon-Wed, ❌ OFF Thu, ✅ ON Fri-Sun, ❌ OFF Mon… |
| Survives reboot  | ✅ Yes — rescheduled automatically on boot           |
| Lock screen      | ✅ Wakes screen and shows alarm name                 |
| Notification     | ✅ Shown in status bar with alarm name               |
| Schedule window  | 28 days ahead (7 complete 4-day cycles)             |

---

## Permissions Required

| Permission               | Why                                        |
|--------------------------|--------------------------------------------|
| SCHEDULE_EXACT_ALARM     | Fire alarms at the precise time            |
| WAKE_LOCK                | Keep CPU awake for 10-second ring          |
| FOREGROUND_SERVICE       | Play sound in background                   |
| RECEIVE_BOOT_COMPLETED   | Reschedule after phone reboot              |
| POST_NOTIFICATIONS       | Show alarm notification                    |
| DISABLE_KEYGUARD         | Show on lock screen                        |

---

## Troubleshooting

**Alarms not firing?**
- Settings → Apps → Schedule Alarm → Battery → set to "Unrestricted"
- Settings → Apps → Schedule Alarm → Permissions → check "Alarms & Reminders" = ON
- Reopen the app and tap "Activate" again

**Phone manufacturer restrictions (Xiaomi / Realme / Samsung etc.)**
- Xiaomi: Settings → Battery & Performance → App Battery Saver → Schedule Alarm → No Restrictions
- Samsung: Settings → Apps → Schedule Alarm → Battery → Unrestricted
- Realme/OPPO: Settings → Battery → App Quick Freeze → exclude Schedule Alarm

**After 28 days:**
- Open app and tap "▶ Activate" again to schedule the next 28 days

---

*Built with Kotlin · minSdk 26 (Android 8.0+) · No internet required*
