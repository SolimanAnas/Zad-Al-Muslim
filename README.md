# Zad Al-Muslim · زاد المسلم

![Zad Al-Muslim banner with the app icon and a preview of its Quran and daily tools](www/images/Featured.webp)

Android project for Zad Al-Muslim. Capacitor packages the web app in [`www/`](www/) into the native project in [`android/`](android/).

### Android prayer-times widget

After installing the Capacitor Android build, open Zad and set a prayer location. Add **Prayer times / مواقيت الصلاة** from the Android launcher’s widget picker. The wide 4×2 card leaves the area outside the gold frame transparent, shows the five prayers and sunrise, highlights the next prayer, and opens Zad’s prayer-times panel when tapped.

The Android widget uses two weeks of times calculated by Zad with the existing prayer method and Asr setting. Only display values and event times are copied to app-private storage; no coordinates are copied and no new permissions are requested. The widget shows the next scheduled time, not a continuously updating seconds counter. Android can delay background refreshes. Reopen Zad after a timezone change or after the stored schedule expires.

Local schedule and bridge tests: `node tests/native-prayer-widget.test.cjs`. Android release checks: install the build, pin and resize the widget on a launcher, verify transparency, compare all six times in Zad, and test taps both with Zad closed and from a different section. Confirm the no-location and offline states.

### Android Quran continue-reading widget

Add **Continue reading Quran / واصل قراءة القرآن** from the Android widget picker.
The card uses the homepage Quran hero art, with transparent corners, and shows
the last surah, page, juz, and reading progress. Tapping resumes the saved page
in the same reader. Without reading history it opens the standard Quran choice.

Build with the paired Tasbee7 Quran bridge in the bundled `www/` before syncing
Capacitor. Test both reader modes, taps while Zad is open and closed, and widget
resizing on a physical launcher. The widget never requests extra permissions.

### Small Android widgets

- **Today’s adhkar / أذكار اليوم** is a small launcher shortcut to morning,
  evening, or bedtime adhkar according to the device time. After a list has
  opened in Zad, it shows completed reminders for that day. Android can delay
  periodic refreshes.
- **Tasbih / المسبحة** increments «سبحان الله» directly from the launcher.
  The bundled reader bridge reconciles taps into Zad's existing local totals,
  including taps from prior days, without changing the selected dhikr.

### Native release preflight

- Sync the latest Tasbee7 web release into `www/`, including its `js/native-back.js` and `js/native-notifications.js`. Run `npx cap sync android` and rebuild; the repository's older bundled web files are not a substitute.
- The complete adhan is packaged at `android/app/src/main/res/raw/azan.mp3` (identical to the web asset). On a real device, enable notifications and Alarms & reminders, choose a location, then verify a scheduled adhan with the app closed. Android retains existing channel settings across updates; if an earlier build created an adhan channel without the sound, inspect the channel's sound in Android Settings and test a fresh install separately without wiping production data.
- Verify the launcher icon under circular and rounded-square masks, and microphone permission allow/deny for Tasmee and recording. The app should request microphone access only when recording is requested.
- Before a Play update, confirm the existing package ID, signing identity and greater version code; this change does not alter those values.

Run `node tests/native-release-resources.test.cjs` to check the packaged audio, permissions and icon dimensions before building.
