package com.solimananas.zad;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public final class ZadAdhkarWidget extends AppWidgetProvider {
    private static final String PREFS = "zad_adhkar_widget";
    private static final String EXTRA = "zad.adhkarWidgetCategory";
    private static final int CLICK_ID = 2656;

    static boolean isCategory(String type) {
        return "morning".equals(type) || "night".equals(type) || "sleeping".equals(type);
    }

    static String currentCategory(int hour) {
        return hour < 5 || hour >= 22 ? "sleeping" : hour < 16 ? "morning" : "night";
    }

    static String takeRoute(Intent intent) {
        if (intent == null) return null;
        String type = intent.getStringExtra(EXTRA);
        if (!isCategory(type)) return null;
        intent.removeExtra(EXTRA);
        return "/pages/azkar.html?type=" + type;
    }

    static void save(Context context, String type, String day, int completed, int total) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(type + "_day", day).putInt(type + "_done", completed)
            .putInt(type + "_total", total).apply();
        repaint(context);
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) { repaint(context); }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) repaint(context);
    }

    private static void repaint(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ZadAdhkarWidget.class));
        if (ids.length == 0) return;
        Calendar now = Calendar.getInstance();
        String type = currentCategory(now.get(Calendar.HOUR_OF_DAY));
        String day = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now.getTime());
        var prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int total = day.equals(prefs.getString(type + "_day", "")) ? prefs.getInt(type + "_total", 0) : 0;
        int done = total > 0 ? Math.max(0, Math.min(total, prefs.getInt(type + "_done", 0))) : 0;
        int label = "morning".equals(type) ? R.string.zad_adhkar_morning : "night".equals(type)
            ? R.string.zad_adhkar_evening : R.string.zad_adhkar_bedtime;
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.zad_adhkar_widget);
        views.setTextViewText(R.id.zad_adhkar_period, context.getText(label));
        views.setTextViewText(R.id.zad_adhkar_status, total > 0
            ? context.getString(R.string.zad_adhkar_completed, done, total)
            : context.getString(R.string.zad_adhkar_start));
        views.setViewVisibility(R.id.zad_adhkar_progress, total > 0 ? View.VISIBLE : View.GONE);
        if (total > 0) views.setProgressBar(R.id.zad_adhkar_progress, total, done, false);
        Intent open = new Intent(context, MainActivity.class)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA, type);
        views.setOnClickPendingIntent(R.id.zad_adhkar_root, PendingIntent.getActivity(context, CLICK_ID, open,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        manager.updateAppWidget(ids, views);
    }
}
