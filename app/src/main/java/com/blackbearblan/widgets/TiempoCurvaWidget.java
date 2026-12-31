package com.blackbearblan.widgets;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;
import java.util.*;
import org.json.*;

/** Temperatura de mayor a menor; el punto recorre la curva hasta la hora elegida. */
public class TiempoCurvaWidget extends AppWidgetProvider {
    private static final String TAP = "tc.TAP", PREV = "tc.PREV", NEXT = "tc.NEXT";

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (!TAP.equals(a) && !PREV.equals(a) && !NEXT.equals(a)) return;
        SharedPreferences p = c.getSharedPreferences("curve", 0);
        int sel = p.getInt("sel", 0);
        if (NEXT.equals(a)) sel = (sel + 1) % 8;
        if (PREV.equals(a)) sel = (sel + 7) % 8;
        if (TAP.equals(a)) sel = 0;
        p.edit().putInt("sel", sel).apply();
        run(c);
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { run(c); }

    private PendingIntent click(Context c, String action, int code) {
        return PendingIntent.getBroadcast(c, code, new Intent(c, TiempoCurvaWidget.class).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void run(final Context c) {
        final AppWidgetManager m = AppWidgetManager.getInstance(c);
        final int[] ids = m.getAppWidgetIds(new ComponentName(c, TiempoCurvaWidget.class));
        final PendingResult pending = goAsync();
        new Thread(new Runnable() { public void run() {
            try {
                SharedPreferences p = c.getSharedPreferences("curve", 0);
                String json = p.getString("json2", null);
                if (json == null || System.currentTimeMillis() - p.getLong("at", 0) > 1800000) {
                    try {
                        json = CurveWidget.download();
                        p.edit().putString("json2", json).putLong("at", System.currentTimeMillis()).apply();
                    } catch (Exception e) { /* sin red */ }
                }
                RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_tiempo_curva);
                v.setOnClickPendingIntent(R.id.tc_root, click(c, TAP, 31));
                v.setOnClickPendingIntent(R.id.tc_prev, click(c, PREV, 32));
                v.setOnClickPendingIntent(R.id.tc_next, click(c, NEXT, 33));
                if (json == null) { com.blackbearblan.widgets.Style.u(m, ids, v); return; }

                JSONArray all = new JSONObject(json).getJSONObject("hourly").getJSONArray("temperature_2m");
                int now = Calendar.getInstance(TimeZone.getDefault()).get(Calendar.HOUR_OF_DAY);
                final float[] temp = new float[8];
                int[] hour = new int[8];
                Integer[] order = new Integer[8];
                for (int k = 0; k < 8; k++) {
                    temp[k] = (float) all.getDouble(24 + now + 3 * k);
                    hour[k] = (now + 3 * k) % 24;
                    order[k] = k;
                }
                Arrays.sort(order, new Comparator<Integer>() {
                    public int compare(Integer a, Integer b) { return Float.compare(temp[b], temp[a]); }
                });
                int sel = p.getInt("sel", 0), target = 0;
                for (int i = 0; i < 8; i++) if (order[i] == sel) target = i;

                v.setImageViewBitmap(R.id.tc_image, com.blackbearblan.widgets.Tinta.b(c, TiempoCurvaWidget.class, draw(temp, hour, order, sel, 0)));
                com.blackbearblan.widgets.Style.u(m, ids, v);
                for (int f = 1; f <= 14; f++) {
                    float t = f / 14f;
                    RemoteViews frame = new RemoteViews(c.getPackageName(), R.layout.widget_tiempo_curva);
                    float pos = target * (1 - (1 - t) * (1 - t) * (1 - t));
                    frame.setImageViewBitmap(R.id.tc_image, com.blackbearblan.widgets.Tinta.b(c, TiempoCurvaWidget.class, draw(temp, hour, order, sel, pos)));
                    m.partiallyUpdateAppWidget(ids, frame);
                    Thread.sleep(20);
                }
            } catch (Exception e) {
                android.util.Log.w("TiempoCurva", e);
            } finally {
                pending.finish();
            }
        }}).start();
    }

    private static void text(Canvas c, Paint p, String s, float x, float y, float size, int color, Paint.Align align) {
        p.setShader(null);
        p.setPathEffect(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(align);
        c.drawText(s, x, y, p);
    }

    /** Medidas tomadas sobre un lienzo de 956 x 678. */
    static Bitmap draw(float[] temp, int[] hour, Integer[] order, int sel, float pos) {
        Bitmap b = Bitmap.createBitmap(640, 454, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(640 / 956f, 454 / 678f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        RectF box = new RectF(1, 1, 955, 677);
        p.setShader(new LinearGradient(0, 0, 956, 678, new int[] {0xB32A2220, 0xB318191D, 0xB32C1D18}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(box, 50, 50, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(0x33FFFFFF);
        c.drawRoundRect(box, 50, 50, p);

        float max = temp[order[0]], min = temp[order[7]];
        p.setFakeBoldText(true);
        text(c, p, com.blackbearblan.widgets.T.t("Temperatura"), 44, 80, 48, Color.WHITE, Paint.Align.LEFT);
        p.setFakeBoldText(false);
        text(c, p, com.blackbearblan.widgets.T.t("Mayor a menor · Max ") + Math.round(max) + "° / Min " + Math.round(min) + "°", 44, 130, 29, 0xFFB8C4D6, Paint.Align.LEFT);

        DashPathEffect dash = new DashPathEffect(new float[] {9, 11}, 0);
        for (int i = 0; i < 4; i++) {
            float y = 191 + i * 115.7f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2);
            p.setColor(0x2EFFFFFF);
            p.setPathEffect(dash);
            Path grid = new Path();
            grid.moveTo(46, y);
            grid.lineTo(855, y);
            c.drawPath(grid, p);
            text(c, p, Math.round(max - (max - min) * i / 3) + "°", 872, y + 9, 27, 0xFF8A93A6, Paint.Align.LEFT);
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(0x2EFFFFFF);
        p.setPathEffect(dash);
        Path side = new Path();
        side.moveTo(46, 191);
        side.lineTo(46, 538);
        c.drawPath(side, p);
        p.setPathEffect(null);

        float[] x = new float[8], y = new float[8];
        for (int i = 0; i < 8; i++) {
            x[i] = 46 + i * 116;
            y[i] = 191 + (max - temp[order[i]]) / Math.max(0.1f, max - min) * 347;
        }
        Path line = new Path();
        line.moveTo(x[0], y[0]);
        for (int i = 0; i < 7; i++) {
            int a = Math.max(0, i - 1), d = Math.min(7, i + 2);
            float c1 = Math.max(y[i], Math.min(y[i + 1], y[i] + (y[i + 1] - y[a]) / 6));
            float c2 = Math.max(y[i], Math.min(y[i + 1], y[i + 1] - (y[d] - y[i]) / 6));
            line.cubicTo(x[i] + 39, c1, x[i + 1] - 39, c2, x[i + 1], y[i + 1]);
        }
        Path area = new Path(line);
        area.lineTo(x[7], 575);
        area.lineTo(x[0], 575);
        area.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.BLACK);
        p.setShader(new LinearGradient(0, 191, 0, 575, 0xAAFF7A3D, 0x00FF7A3D, Shader.TileMode.CLAMP));
        c.drawPath(area, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(7);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setShader(new LinearGradient(46, 0, 858, 0, 0xFFFFA870, 0xFFF5834A, Shader.TileMode.CLAMP));
        c.drawPath(line, p);
        p.setShader(null);

        PathMeasure measure = new PathMeasure(line, false);
        float wanted = 46 + pos * 116;
        float lo = 0, hi = measure.getLength();
        float[] at = new float[2];
        for (int i = 0; i < 24; i++) {
            float mid = (lo + hi) / 2;
            measure.getPosTan(mid, at, null);
            if (at[0] < wanted) lo = mid; else hi = mid;
        }
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x44FF8A4C);
        c.drawCircle(at[0], at[1], 36, p);
        p.setColor(0x99FFA070);
        c.drawCircle(at[0], at[1], 18, p);
        p.setColor(Color.WHITE);
        c.drawCircle(at[0], at[1], 10, p);

        for (int i = 0; i < 8; i++) {
            boolean chosen = order[i] == sel;
            if (chosen) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.WHITE);
                c.drawCircle(x[i], 617, 34, p);
            }
            text(c, p, String.format("%02d:00", hour[order[i]]), x[i], 626, 25, chosen ? 0xFF111111 : 0xFFE5E7EB, Paint.Align.CENTER);
        }
        text(c, p, String.format(Locale.US, "<   %02d:00 · %.1f°C   >", hour[sel], temp[sel]), 478, 668, 29, Color.WHITE, Paint.Align.CENTER);
        return b;
    }
}
