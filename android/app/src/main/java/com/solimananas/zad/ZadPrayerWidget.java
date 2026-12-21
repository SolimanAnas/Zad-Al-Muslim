package com.solimananas.zad;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.icu.util.TimeZone;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ZadPrayerWidget extends AppWidgetProvider {
    static final String OPEN_KEY = "zad.openPrayerWidget";
    private static final String REFRESH = "com.solimananas.zad.REFRESH_PRAYER_WIDGET";
    private static final String PREFS = "zad_prayer_widget";
    private static final String DATA = "schedule_v1";
    private static final int[] TILES = {R.id.zad_widget_fajr, R.id.zad_widget_sunrise,
        R.id.zad_widget_dhuhr, R.id.zad_widget_asr, R.id.zad_widget_maghrib, R.id.zad_widget_isha};
    private static final int[] NAMES = {R.id.zad_widget_fajr_name, R.id.zad_widget_sunrise_name,
        R.id.zad_widget_dhuhr_name, R.id.zad_widget_asr_name, R.id.zad_widget_maghrib_name, R.id.zad_widget_isha_name};
    private static final int[] TIMES = {R.id.zad_widget_fajr_time, R.id.zad_widget_sunrise_time,
        R.id.zad_widget_dhuhr_time, R.id.zad_widget_asr_time, R.id.zad_widget_maghrib_time, R.id.zad_widget_isha_time};
    private static final String[] DEFAULT_NAMES = {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"};

    static void save(Context context, JSONObject schedule) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(DATA, schedule.toString()).apply();
        refresh(context);
    }

    private static PendingIntent refreshIntent(Context context) {
        return PendingIntent.getBroadcast(context, 2653,
            new Intent(context, ZadPrayerWidget.class).setAction(REFRESH),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (REFRESH.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)
            || Intent.ACTION_TIMEZONE_CHANGED.equals(action) || Intent.ACTION_DATE_CHANGED.equals(action)) {
            refresh(context);
        }
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] widgetIds) {
        refresh(context);
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        refresh(context);
    }

    @Override public void onDisabled(Context context) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        if (alarms != null) alarms.cancel(refreshIntent(context));
    }

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ZadPrayerWidget.class));
        if (ids.length == 0) return;
        JSONObject schedule = null;
        try {
            String raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(DATA, "");
            if (!raw.isEmpty()) schedule = new JSONObject(raw);
        } catch (JSONException ignored) {
            // Show the setup state rather than stale or malformed times.
        }
        long now = System.currentTimeMillis();
        Display display = new Display(schedule, now);
        for (int id : ids) manager.updateAppWidget(id, render(context, manager.getAppWidgetOptions(id), display));
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        if (alarms != null) {
            PendingIntent alarm = refreshIntent(context);
            if (display.transition > now) {
                // Best-effort update only. No new permission or exact alarm required.
                alarms.set(AlarmManager.RTC, display.transition, alarm);
            } else alarms.cancel(alarm);
        }
    }

    private static RemoteViews render(Context context, Bundle options, Display d) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.zad_prayer_widget);
        views.setTextViewText(R.id.zad_widget_next_time, d.nextTime);
        views.setTextViewText(R.id.zad_widget_next_name, d.nextLabel);
        views.setTextViewText(R.id.zad_widget_city, d.city);
        views.setTextViewText(R.id.zad_widget_date, d.date);
        for (int i = 0; i < TILES.length; i++) {
            int prayer = d.rtl ? TILES.length - 1 - i : i;
            views.setTextViewText(NAMES[i], d.names[prayer]);
            views.setTextViewText(TIMES[i], d.times[prayer]);
            views.setImageViewResource(TILES[i], prayer == d.highlight ? R.drawable.zad_widget_next : R.drawable.zad_widget_tile);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            int width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 300);
            int height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 135);
            int cardHeight = Math.min(Math.max(120, height), Math.max(120, Math.round(width * 0.447f)));
            views.setViewLayoutHeight(R.id.zad_widget_card, cardHeight, TypedValue.COMPLEX_UNIT_DIP);
            int top = Math.round(cardHeight * 0.325f);
            float density = context.getResources().getDisplayMetrics().density;
            int side = Math.round(Math.max(20, width * 0.075f) * density);
            views.setViewPadding(R.id.zad_widget_header, side, Math.round(top * density), side, 0);
        }
        Intent launch = new Intent(context, MainActivity.class)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(OPEN_KEY, true);
        views.setOnClickPendingIntent(R.id.zad_widget_root, PendingIntent.getActivity(context, 2654, launch,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return views;
    }

    static final class Display {
        final String[] names = DEFAULT_NAMES.clone();
        final String[] times = {"--:--", "--:--", "--:--", "--:--", "--:--", "--:--"};
        String city = "", date = "", nextTime = "--:--", nextLabel = "افتح زاد لضبط الموقع";
        boolean rtl = true;
        int highlight = -1;
        long transition = 0;

        Display(JSONObject snapshot, long now) {
            if (snapshot == null) return;
            rtl = snapshot.optBoolean("rtl", true);
            nextLabel = snapshot.optString("setup", nextLabel);
            JSONArray labels = snapshot.optJSONArray("labels");
            if (labels != null) for (int i = 0; i < names.length; i++) names[i] = labels.optString(i, names[i]);
            String zone = TimeZone.getCanonicalID(snapshot.optString("zone"));
            if (zone == null || !zone.equals(TimeZone.getCanonicalID(TimeZone.getDefault().getID()))) return;
            JSONArray days = snapshot.optJSONArray("days");
            if (days == null) return;
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(now));
            for (int i = 0; i < days.length(); i++) {
                JSONObject day = days.optJSONObject(i);
                if (day == null || !today.equals(day.optString("day"))) continue;
                JSONArray values = day.optJSONArray("times"), epochs = day.optJSONArray("epochs");
                if (values == null || epochs == null || values.length() != 6 || epochs.length() != 6) return;
                city = snapshot.optString("city");
                date = day.optString("hijri");
                for (int k = 0; k < times.length; k++) times[k] = values.optString(k, times[k]);
                for (int k = 0; k < times.length; k++) {
                    long event = epochs.optLong(k, 0);
                    if (event > now) {
                        setNext(snapshot, k, times[k], event, now);
                        return;
                    }
                }
                JSONObject tomorrow = days.optJSONObject(i + 1);
                if (tomorrow != null) {
                    JSONArray futureTimes = tomorrow.optJSONArray("times");
                    JSONArray futureEpochs = tomorrow.optJSONArray("epochs");
                    if (futureTimes != null && futureEpochs != null && futureEpochs.optLong(0, 0) > now) {
                        times[0] = futureTimes.optString(0, times[0]);
                        setNext(snapshot, 0, times[0], futureEpochs.optLong(0), now);
                    }
                }
                return;
            }
        }

        void setNext(JSONObject snapshot, int next, String time, long at, long now) {
            highlight = next == 1 ? 2 : next; // Sunrise is not a prayer, as in Zad.
            nextTime = time;
            JSONArray captions = snapshot.optJSONArray("upcoming");
            nextLabel = captions == null ? names[next] : captions.optString(next, names[next]);
            java.util.Calendar midnight = java.util.Calendar.getInstance();
            midnight.setTimeInMillis(now);
            midnight.add(java.util.Calendar.DATE, 1);
            midnight.set(java.util.Calendar.HOUR_OF_DAY, 0);
            midnight.set(java.util.Calendar.MINUTE, 0);
            midnight.set(java.util.Calendar.SECOND, 0);
            midnight.set(java.util.Calendar.MILLISECOND, 0);
            transition = Math.min(at + 1000, midnight.getTimeInMillis() + 1000);
        }
    }
}
