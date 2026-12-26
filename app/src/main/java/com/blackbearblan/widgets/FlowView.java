package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Cabecera de Ajustes: cintas de luz verdes, naranjas y azules que ondean sin fondo, de lado a lado. */
public class FlowView extends View {
    private static final float LOOP = 13.1f;
    private static final int RW = 540;
    // color del halo y color del filo de cada cinta
    private static final int[][] INKS = {
        {0x1FD65F, 0xB9FFD0}, {0xFF7A12, 0xFFD9A8}, {0x1F5BFF, 0xAFD2FF}};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, LOOP);
    private final PorterDuffXfermode keep = new PorterDuffXfermode(PorterDuff.Mode.DST_IN);
    private Bitmap frame;
    private long drawn;

    public FlowView(Context c) {
        super(c);
        clock.setDuration((long) (LOOP * 1000));
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                // 30 imagenes por segundo bastan y gastan menos bateria
                long now = android.os.SystemClock.uptimeMillis();
                if (now - drawn >= 32) { drawn = now; invalidate(); }
            }
        });
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); clock.start(); }
    @Override protected void onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow(); }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) clock.resume(); else clock.pause();
    }

    /** La misma altura que las cabeceras de los otros menus, pero todo el ancho. */
    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        float side = 32 * getResources().getDisplayMetrics().density;
        setMeasuredDimension(width, Math.round((width - side) * 250f / 340f));
    }

    private static float wave(float turns) { return (float) Math.sin(2 * Math.PI * turns); }

    /** Altura de la cinta i en el punto x (0 a 1): varias ondas que se juntan y se abren. */
    private static float height(int i, float x, float time, float h) {
        float t = time / LOOP;
        int group = i % 3;
        // todo el haz sigue una misma curva amplia, que baja de izquierda a derecha
        float middle = h * (.5f + .16f * (x - .5f) + .11f * wave(x * .7f - t * 2) + .04f * wave(x * 1.2f - t * 3 + group * .12f));
        // la cintura donde se estrecha el haz va y viene
        float waist = .6f + .25f * wave(t);
        float open = .14f + .95f * (x - waist) * (x - waist) * 1.8f + .25f * Math.abs(x - waist);
        float lane = (i * .618034f) % 1 - .5f;
        return middle + h * (lane * open * .85f + .018f * wave(x * .9f + t * (2 + i % 3) + i * .137f));
    }

    private void ribbons(Canvas c, float time, float w, float h) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        int steps = 36;
        for (int i = 0; i < 21; i++) {
            int[] ink = INKS[(i + i / 3) % 3];
            float[] ys = new float[steps + 1];
            for (int s = 0; s <= steps; s++) ys[s] = height(i, s / (float) steps * 1.1f - .05f, time, h);
            Path line = new Path(), edge = new Path();
            for (int s = 0; s <= steps; s++) {
                float x = w * (s / (float) steps * 1.1f - .05f);
                if (s == 0) {
                    line.moveTo(x, ys[s]);
                    edge.moveTo(x, ys[s] - 3);
                } else {
                    line.lineTo(x, ys[s]);
                    edge.lineTo(x, ys[s] - 3);
                }
            }
            // cada cinta brilla mas en un tramo que se va moviendo
            float glow = .55f + .45f * wave(time / LOOP * (1 + i % 3) + i * .29f);
            boolean fine = i % 3 != 2;
            paint.setShader(null);
            paint.setColor(ink[0]);
            paint.setStrokeWidth(i % 3 == 2 ? 58 : 30);
            paint.setAlpha((int) (14 * glow) + 8);
            c.drawPath(line, paint);
            paint.setStrokeWidth(13);
            paint.setAlpha((int) (40 * glow) + 10);
            c.drawPath(line, paint);
            float peak = .5f + .45f * wave(time / LOOP * (1 + i % 2) + i * .41f);
            paint.setStrokeWidth(5);
            paint.setShader(shine(ink[0], (int) (210 * glow) + 30, peak, w));
            paint.setAlpha(255);
            c.drawPath(line, paint);
            if (fine) {
                paint.setStrokeWidth(2.2f);
                paint.setShader(shine(ink[1], (int) (255 * glow), peak, w));
                c.drawPath(line, paint);
                // el filo de otro color, como la luz que se descompone
                paint.setStrokeWidth(1.6f);
                paint.setShader(shine(INKS[(i + i / 3 + 1) % 3][0], (int) (200 * glow), peak, w));
                c.drawPath(edge, paint);
            }
        }
        paint.setShader(null);
    }

    private static Shader shine(int color, int alpha, float peak, float w) {
        int full = (Math.min(255, alpha) << 24) | color, faint = (Math.min(255, alpha / 6) << 24) | color;
        return new LinearGradient(w * (peak - .6f), 0, w * (peak + .6f), 0,
            new int[] {faint, full, faint}, new float[] {0f, .5f, 1f}, Shader.TileMode.CLAMP);
    }

    /** Una imagen de las cintas; arriba y abajo se desvanecen para que no se note ningun borde. */
    private void paintFrame(Canvas c, float time, float w, float h) {
        ribbons(c, time, w, h);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF000000);
        paint.setXfermode(keep);
        paint.setShader(new LinearGradient(0, 0, 0, h,
            new int[] {0x00000000, 0xFF000000, 0xFF000000, 0x00000000},
            new float[] {0f, .24f, .76f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        paint.setXfermode(null);
    }

    /** Letras oscuras si la aplicacion esta en tema claro. */
    private boolean light() {
        View root = getRootView().findViewById(R.id.rootContainer);
        Drawable back = root == null ? null : root.getBackground();
        return back instanceof ColorDrawable && Color.luminance(((ColorDrawable) back).getColor()) > .5f;
    }

    private void words(Canvas c, float w, float h, boolean light) {
        float d = getResources().getDisplayMetrics().density, left = 16 * d, unit = w / 390f;
        text.setColor(light ? 0xFF0F172A : 0xFFFFFFFF);
        text.setShadowLayer(8 * unit, 0, unit, light ? 0xCCFFFFFF : 0xB3000000);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextSize(36 * unit);
        c.drawText("Elige tu estilo,", left, h * .42f, text);
        text.setTextSize(23 * unit);
        c.drawText("tu mundo de personalizaci\u00f3n", left, h * .42f + 37 * unit, text);
        c.drawText("empieza aqu\u00ed", left, h * .42f + 67 * unit, text);
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        int rh = Math.max(1, Math.round(RW * h / w));
        if (frame == null || frame.getHeight() != rh) frame = Bitmap.createBitmap(RW, rh, Bitmap.Config.ARGB_8888);
        frame.eraseColor(0);
        paintFrame(new Canvas(frame), (Float) clock.getAnimatedValue(), RW, rh);
        text.setFilterBitmap(true);
        c.drawBitmap(frame, null, new RectF(0, 0, w, h), text);
        words(c, w, h, light());
    }
}
