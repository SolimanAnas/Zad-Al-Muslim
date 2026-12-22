# Masbaha and Daily Athkar

These are Android launcher widgets. Rebuild the Capacitor wrapper to install updates.

- Tap the gold Masbaha button to add one Subhan Allah. Tap the display to open the reader. The circular arrow starts a session at zero until the local date changes. It leaves the daily total and unsynced batches intact.
- Daily Athkar shows morning from 05:00, evening from 16:00 and bedtime from 22:00, using local time at each widget refresh. Android may defer periodic refreshes.
- Use the arrows to cycle through three short morning or evening entries and two bedtime entries. The gold control counts up to the displayed target. Quick counts are shared between launcher instances, scoped by period and day, and independent of the full reader. Tap the text to open the full category. The thin bar reflects full-list progress when supplied by the app.

## Verification

Run `node tests/dhikr-widgets.test.cjs` to compare the Arabic entries and targets with the bundled sources and check the provider view IDs.

On a device, add both widgets at 2×2 and resize. Verify the transparent corners, Arabic text, English labels, touch feedback and TalkBack. Tap rapidly, reset the session, and check the original total after sync. Navigate away and back to a partially counted entry. Check that the target caps the count and that switching periods or days never transfers a tap to another entry.
