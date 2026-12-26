package com.blackbearblan.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.LinearInterpolator;
import java.util.*;

/** Cabecera de Ajustes: bloques en varias capas que se deslizan, vistos de frente, con acercamientos. */
public class BlocksCard extends View {
    private static final float LOOP = 22.8f;
    private static final int CORAL = 0xFFEC8A86, GRAY = 0xFF918D95, LILAC = 0xFF7E82C8, NAVY = 0xFF211C4C,
        PURPLE = 0xFF5D2EC6, RED = 0xFFC4121F, BLUE = 0xFF10196E, GLASS = 0x99E4E2EC, CYAN = 0xFF35D6C9;
    // adonde miran los cuatro acercamientos
    private static final float[][] LOOK = {{150, 150}, {195, 105}, {140, 110}, {200, 145}};

    private static final class Block {
        float x, y, w, h, radius, travel, phase;
        int color, mark, speed, layer;
        boolean up;
    }

    private final List<Block> blocks = new ArrayList<Block>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, LOOP);

    public BlocksCard(Context c) {
        super(c);
        build();
        clock.setDuration((long) (LOOP * 1000));
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) { invalidate(); }
        });
    }

    /** Siempre las mismas piezas: capa a capa, de atras hacia delante. */
    private void build() {
        int[][] colors = {{RED, BLUE, RED, NAVY}, {LILAC, RED, PURPLE, NAVY, BLUE}, {CORAL, LILAC, NAVY, PURPLE, GRAY}, {CORAL, GRAY, LILAC, CORAL, GLASS, NAVY, PURPLE}};
        Random random = new Random(7);
        for (int layer = 0; layer < 4; layer++) {
            for (int row = 0; row < 7; row++) {
                float x = 70 + random.nextInt(26) - 6 * (layer % 2), y = 27 + row * 28 + (layer % 2) * 8;
                if (layer == 3 && row == 3) x += 18;
                while (x < 250) {
                    Block b = new Block();
                    b.layer = layer;
                    b.w = 34 + random.nextInt(layer == 3 ? 62 : 48);
                    b.h = 26;
                    b.x = x;
                    b.y = y;
                    b.radius = random.nextInt(3) == 0 ? 13 : 5;
                    b.color = colors[layer][random.nextInt(colors[layer].length)];
                    b.mark = random.nextInt(9);
                    b.speed = 2 + random.nextInt(4);
                    b.phase = random.nextFloat();
                    b.up = random.nextInt(5) == 0;
                    b.travel = 5 + random.nextInt(8 + layer * 3);
                    // la ultima capa deja huecos para ver las de detras
                    if (layer < 3 || random.nextInt(4) != 0) blocks.add(b);
                    x += b.w + 3 + (layer == 3 ? random.nextInt(14) : 0);
                }
            }
        }
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); clock.start(); }
    @Override protected void onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow(); }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) clock.resume(); else clock.pause();
    }

    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        setMeasuredDimension(width, Math.round(width * 250f / 340f));
    }

    private void fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    /** Va y viene parandose en los extremos. */
    private static float slide(float turns) {
        float x = (float) Math.sin(2 * Math.PI * turns) * 1.6f;
        return Math.max(-1, Math.min(1, x));
    }

    private void text(Canvas c, String s, float x, float y, float size, int color) {
        fill(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.create("monospace", Typeface.BOLD));
        c.drawText(s, x, y, paint);
    }

    private void mark(Canvas c, Block b, RectF r) {
        int ink = b.color == NAVY || b.color == PURPLE || b.color == BLUE ? CORAL : 0xFFEDEBF2;
        float x = r.left + 7, mid = r.centerY();
        if (b.mark == 0 && b.w > 52) {
            text(c, "MOVE IT", x, mid - 1, 8, ink);
            text(c, "MOVE IT", x, mid + 8, 8, ink);
        } else if (b.mark == 1 && b.w > 46) {
            text(c, "Square", x, mid - 1, 8, ink);
            text(c, "1:1", x, mid + 8, 8, ink);
        } else if (b.mark == 2) {
            text(c, b.speed % 2 == 0 ? "18" : b.speed == 3 ? "2022" : "8,2", x, mid + 4, 12, ink);
        } else if (b.mark == 3) {
            fill(0xE6EDEBF2);
            for (int i = 0; i < 4; i++)
                for (int j = 0; j < 4 - i; j++) c.drawCircle(x + 2 + j * 6 + i * 3, r.top + 5 + i * 5.5f, 2.3f, paint);
        } else if (b.mark == 4) {
            fill(ink);
            Path p = new Path();
            p.moveTo(x, mid + 7);
            p.lineTo(x + 8, mid - 7);
            p.lineTo(x + 16, mid + 7);
            p.close();
            c.drawPath(p, paint);
        } else if (b.mark == 5) {
            fill(b.layer < 2 ? CYAN : ink);
            c.drawCircle(r.right - 13, mid, 7, paint);
        }
    }

    @Override protected void onDraw(Canvas c) {
        float now = (Float) clock.getAnimatedValue();
        c.scale(getWidth() / 340f, getWidth() / 340f);
        Path card = new Path();
        card.addRoundRect(new RectF(0, 0, 340, 250), 30, 30, Path.Direction.CW);
        c.clipPath(card);
        fill(0xFFADB0B8);
        c.drawRect(0, 0, 340, 250, paint);

        // cada 5,7 segundos, un segundo y medio de cerca
        int turn = (int) (now / 5.7f) % 4;
        float inside = now % 5.7f - 4.2f;
        if (inside >= 0) {
            float zoom = 2.3f + inside * .12f;
            c.translate(170, 125);
            c.scale(zoom, zoom);
            c.translate(-LOOK[turn][0] - inside * 12, -LOOK[turn][1]);
        }
        float sway = (float) Math.sin(2 * Math.PI * now * 4 / LOOP);
        for (Block b : blocks) {
            float move = slide(now * b.speed / LOOP + b.phase) * b.travel;
            float grow = 1 + .035f * (b.layer - 1.5f);
            float cx = 170 + (b.x + b.w / 2 - 170) * grow + (b.up ? 0 : move) + sway * (b.layer - 1.5f) * 4;
            float cy = 125 + (b.y + b.h / 2 - 125) * grow + (b.up ? move : 0);
            RectF r = new RectF(cx - b.w * grow / 2, cy - b.h * grow / 2, cx + b.w * grow / 2, cy + b.h * grow / 2);
            // sombra y canto para dar volumen
            fill(0x33000018);
            c.drawRoundRect(new RectF(r.left + 3, r.top + 6, r.right + 3, r.bottom + 6), b.radius, b.radius, paint);
            int color = b.color;
            fill(color == GLASS ? 0x88B9B7C6 : 0xFF000000 | ((color >> 1) & 0x7F7F7F));
            c.drawRoundRect(new RectF(r.left, r.top + 3, r.right, r.bottom + 3), b.radius, b.radius, paint);
            fill(color);
            c.drawRoundRect(r, b.radius, b.radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(.8f);
            paint.setColor(color == GLASS ? 0xCCFFFFFF : 0x40FFFFFF);
            c.drawRoundRect(r, b.radius, b.radius, paint);
            if (b.layer > 0) mark(c, b, r);
        }
    }
}
