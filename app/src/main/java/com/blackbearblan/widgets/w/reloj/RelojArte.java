package com.blackbearblan.widgets.w.reloj;

import android.content.Context;
import android.graphics.*;
import com.blackbearblan.widgets.R;

/** Los colores de neon y el dibujo de cada paso de la animacion. */
public final class RelojArte {
    public static final String[] NAMES = {"Naranja", "Turquesa", "Rosa", "Azul", "Violeta", "Verde", "Amarillo", "Rojo"};
    public static final int[] COLORS = {0xFFFF8A1E, 0xFF19F0B0, 0xFFFF2D8A, 0xFF2AA8FF, 0xFFA45CFF, 0xFF6CFF3A, 0xFFFFE03A, 0xFFFF3B3B};
    static final int[] LAYOUTS = {R.layout.reloj_naranja, R.layout.reloj_turquesa, R.layout.reloj_rosa, R.layout.reloj_azul, R.layout.reloj_violeta, R.layout.reloj_verde, R.layout.reloj_amarillo, R.layout.reloj_rojo};
    private static final int[] HOUR = {R.drawable.reloj_h_naranja, R.drawable.reloj_h_turquesa, R.drawable.reloj_h_rosa, R.drawable.reloj_h_azul, R.drawable.reloj_h_violeta, R.drawable.reloj_h_verde, R.drawable.reloj_h_amarillo, R.drawable.reloj_h_rojo};
    private static final int[] MINUTE = {R.drawable.reloj_m_naranja, R.drawable.reloj_m_turquesa, R.drawable.reloj_m_rosa, R.drawable.reloj_m_azul, R.drawable.reloj_m_violeta, R.drawable.reloj_m_verde, R.drawable.reloj_m_amarillo, R.drawable.reloj_m_rojo};

    private final Bitmap dial, hour, minute;
    private final int face, battery;
    private final int color, size;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    public RelojArte(Context c, int face, int tone, int size) {
        this.face = face;
        android.os.BatteryManager power = (android.os.BatteryManager) c.getSystemService(Context.BATTERY_SERVICE);
        battery = Math.max(0, Math.min(100, power.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)));
        this.size = size;
        color = COLORS[tone];
        // las imagenes solo hacen falta en la esfera de neon
        dial = face == 0 ? load(c, R.drawable.reloj_esfera) : null;
        hour = face == 0 ? load(c, HOUR[tone]) : null;
        minute = face == 0 ? load(c, MINUTE[tone]) : null;
    }

    private Bitmap load(Context c, int id) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        return Bitmap.createScaledBitmap(BitmapFactory.decodeResource(c.getResources(), id, o), size, size, true);
    }

    /**
     * Angulos en grados desde las 12. trail = grados que arrastra la estela del minutero.
     * label y time se ven dentro de la esfera; label null = sin texto.
     */
    public Bitmap frame(float hourAngle, float minuteAngle, float trail, String label, String time, float alpha, boolean up,
                        float minutes) {
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        float half = size / 2f, k = size / 900f;
        if (face != 0) {
            c.scale(k, k);
            Esferas.draw(c, face, hourAngle, minuteAngle, minutes, color, battery, alpha > .2f ? label : null, time);
            return out;
        }
        c.drawBitmap(dial, 0, 0, paint);
        if (trail > 1) {
            RectF ring = new RectF(half - 297 * k, half - 297 * k, half + 297 * k, half + 297 * k);
            Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
            arc.setStyle(Paint.Style.STROKE);
            float sweep = Math.min(trail, 300);
            int parts = 24;
            for (int i = 0; i < parts; i++) {
                float f = (i + 1f) / parts;
                arc.setColor(color);
                arc.setAlpha((int) (200 * f * f));
                arc.setStrokeWidth(4 * k);
                c.drawArc(ring, minuteAngle - 90 - sweep * (1 - (float) i / parts), sweep / parts + .6f, false, arc);
            }
        }
        if (label != null && alpha > 0) {
            Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setColor(color);
            text.setAlpha((int) (255 * alpha));
            text.setShadowLayer(18 * k, 0, 0, color);
            text.setTextSize(52 * k);
            text.setLetterSpacing(.18f);
            // arriba o abajo: donde las agujas estorben menos
            float top = up ? half - 200 * k : half + 140 * k;
            c.drawText(label, half, top, text);
            if (time != null) {
                text.setTextSize(46 * k);
                text.setLetterSpacing(.06f);
                c.drawText(time, half, top + 60 * k, text);
            }
        }
        turn(c, hour, hourAngle, half);
        turn(c, minute, minuteAngle, half);
        return out;
    }

    /** true si el texto cabe mejor arriba que abajo. */
    public static boolean above(float a, float b) { return room(0, a, b) > room(180, a, b); }

    /** Grados que separan ese lado de la aguja mas cercana. */
    private static float room(float side, float a, float b) {
        return Math.min(gap(side, a), gap(side, b));
    }

    private static float gap(float x, float y) {
        float d = Math.abs(x - y) % 360;
        return Math.min(d, 360 - d);
    }

    private void turn(Canvas c, Bitmap hand, float angle, float half) {
        c.save();
        c.rotate(angle, half, half);
        c.drawBitmap(hand, 0, 0, paint);
        c.restore();
    }
}
