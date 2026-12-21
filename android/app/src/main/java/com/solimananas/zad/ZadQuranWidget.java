package com.solimananas.zad;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.icu.text.RelativeDateTimeFormatter;
import android.os.Bundle;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.text.TextUtils;
import android.widget.RemoteViews;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

public class ZadQuranWidget extends AppWidgetProvider {
    static final String OPEN_KEY = "zad.openQuranWidget";
    private static final String PREFS = "zad_quran_widget";
    // A small transparent bitmap keeps the hero's art, rounded corners and pill layout
    // consistent across Android launchers. It contains display text only.
    private static final int WIDTH = 592;
    private static final int HEIGHT = 224;
    private static final int GOLD = 0xFFE3B85C;

    static synchronized void save(Context context, JSONObject progress) {
        JSONObject old = read(context);
        int oldPage = old.optInt("page");
        int page = progress.optInt("page");
        long before = old.optLong("lastRead");
        long after = progress.optLong("lastRead");
        if (oldPage > 0 && (page == 0 || after < before)) return;
        try {
            if (oldPage == page && before == after && !old.optString("mode").isEmpty()) {
                progress.put("mode", old.optString("mode"));
            }
        } catch (JSONException ignored) {
            return;
        }
        String encoded = progress.toString();
        var prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (encoded.equals(prefs.getString("progress_v1", ""))) return;
        prefs.edit().putString("progress_v1", encoded).apply();
        refresh(context);
    }

    static JSONObject read(Context context) {
        try {
            return new JSONObject(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("progress_v1", "{}"));
        } catch (JSONException ignored) {
            return new JSONObject();
        }
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        refresh(context);
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        refresh(context);
    }

    private static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, ZadQuranWidget.class));
        if (ids.length == 0) return;
        JSONObject state = read(context);
        int page = state.optInt("page");
        boolean hasProgress = page >= 1 && page <= 604;
        String lang = state.optString("lang", context.getResources().getConfiguration().getLocales().get(0).getLanguage());
        boolean rtl = state.optBoolean("rtl", "ar".equals(lang) || "ckb".equals(lang) || "ur".equals(lang));
        String title = state.optString("title", rtl ? "المصحف الشريف" : "The Quran");
        String caption = state.optString("caption", rtl ? "ابدأ القراءة" : "Start reading");
        String pageLabel = hasProgress ? state.optString("pageLabel") : "";
        String juzLabel = hasProgress ? state.optString("juzLabel") : "";
        String ago = hasProgress ? readingAge(state.optLong("lastRead"), lang) : "";
        Bitmap card = render(context, rtl, title, caption, pageLabel, juzLabel, ago, hasProgress ? page : 0);

        Intent intent = new Intent(context, MainActivity.class)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(OPEN_KEY, true);
        PendingIntent launch = PendingIntent.getActivity(context, 2655, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.zad_quran_widget);
            views.setImageViewBitmap(R.id.zad_quran_widget_image, card);
            views.setContentDescription(R.id.zad_quran_widget_image, caption + " · " + title
                + (hasProgress ? " · " + pageLabel + " · " + juzLabel : ""));
            views.setOnClickPendingIntent(R.id.zad_quran_widget_image, launch);
            manager.updateAppWidget(id, views);
        }
    }

    private static Bitmap render(Context context, boolean rtl, String title, String caption,
                                 String page, String juz, String ago, int position) {
        Bitmap out = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF bounds = new RectF(1, 1, WIDTH - 1, HEIGHT - 1);
        Path mask = new Path();
        mask.addRoundRect(bounds, 27, 27, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(mask);
        canvas.drawColor(0xFF0B1A3A);
        Bitmap art = BitmapFactory.decodeResource(context.getResources(),
            rtl ? R.drawable.zad_quran_art : R.drawable.zad_quran_art_ltr);
        if (art != null) {
            float scale = Math.max(bounds.width() / art.getWidth(), bounds.height() / art.getHeight());
            float width = art.getWidth() * scale, height = art.getHeight() * scale;
            float left = rtl ? 0 : WIDTH - width;
            float top = (HEIGHT - height) * .72f;
            canvas.drawBitmap(art, null, new RectF(left, top, left + width, top + height), paint);
            art.recycle();
        }

        int start = rtl ? 246 : 26, end = rtl ? WIDTH - 26 : WIDTH - 246;
        paint.setColor(0x66E3B85C);
        canvas.drawCircle(rtl ? end - 5 : start + 5, 57, 8, paint);
        paint.setColor(GOLD);
        canvas.drawCircle(rtl ? end - 5 : start + 5, 57, 4, paint);
        text(canvas, caption, rtl ? start : start + 18, rtl ? end - 18 : end, 42, 23, rtl, 0xFFEDF0F7, true);
        text(canvas, title, start, end, 75, 39, rtl, Color.WHITE, true);

        if (position > 0) {
            int cursor = rtl ? end : start;
            for (String value : new String[] {page, juz, ago}) {
                if (value.isEmpty()) continue;
                int available = rtl ? cursor - start : end - cursor;
                if (available < 40) break;
                TextPaint tp = font(19, Color.WHITE, true);
                int width = Math.min(available, Math.min(126, (int) Math.ceil(tp.measureText(value)) + 25));
                float left = rtl ? cursor - width : cursor;
                RectF pill = new RectF(left, 142, left + width, 177);
                paint.setColor(0xCC102137);
                canvas.drawRoundRect(pill, 17, 17, paint);
                paint.setColor(0xB0E3B85C);
                paint.setStrokeWidth(1.2f);
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawRoundRect(pill, 17, 17, paint);
                paint.setStyle(Paint.Style.FILL);
                text(canvas, value, (int) left + 8, (int) left + width - 8, 148, 19, rtl, 0xFFF6E7C3, true);
                cursor = rtl ? cursor - width - 8 : cursor + width + 8;
            }
            paint.setColor(0x484F6888);
            canvas.drawRoundRect(start, 199, end, 205, 3, 3, paint);
            paint.setColor(GOLD);
            float length = Math.max(5, (end - start) * position / 604f);
            canvas.drawRoundRect(rtl ? end - length : start, 199, rtl ? end : start + length, 205, 3, 3, paint);
        }

        canvas.restore();
        paint.setColor(0x80E3B85C);
        paint.setStrokeWidth(2);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawRoundRect(bounds, 27, 27, paint);
        return out;
    }

    private static TextPaint font(float size, int color, boolean bold) {
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return paint;
    }

    private static void text(Canvas canvas, String value, int start, int end, int top,
                             float size, boolean rtl, int color, boolean bold) {
        if (end <= start) return;
        TextPaint paint = font(size, color, bold);
        paint.setShadowLayer(2, 0, 1, 0xB0000000);
        int width = end - start;
        canvas.save();
        canvas.translate(start, top);
        StaticLayout.Builder.obtain(value, 0, value.length(), paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(rtl ? TextDirectionHeuristics.RTL : TextDirectionHeuristics.LTR)
            .setMaxLines(1).setEllipsize(TextUtils.TruncateAt.END)
            .setIncludePad(false).build().draw(canvas);
        canvas.restore();
    }

    private static String readingAge(long at, String lang) {
        long minutes = (System.currentTimeMillis() - at) / 60000;
        if (at <= 0 || minutes < 1) return "";
        RelativeDateTimeFormatter formatter = RelativeDateTimeFormatter.getInstance(Locale.forLanguageTag(lang));
        long units = minutes;
        RelativeDateTimeFormatter.RelativeUnit unit = RelativeDateTimeFormatter.RelativeUnit.MINUTES;
        if (minutes >= 1440) {
            units = minutes / 1440;
            unit = RelativeDateTimeFormatter.RelativeUnit.DAYS;
        } else if (minutes >= 60) {
            units = minutes / 60;
            unit = RelativeDateTimeFormatter.RelativeUnit.HOURS;
        }
        return formatter.format(units, RelativeDateTimeFormatter.Direction.LAST, unit);
    }
}
