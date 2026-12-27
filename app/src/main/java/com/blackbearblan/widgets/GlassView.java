package com.blackbearblan.widgets;

import android.content.Context;
import android.graphics.Color;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;

/** Cabecera de Ajustes: el video de las dos capsulas de cristal, en bucle y sin sonido. */
public class GlassView extends FrameLayout implements TextureView.SurfaceTextureListener {
    private final TextureView screen;
    private MediaPlayer player;

    public GlassView(Context c) {
        super(c);
        setBackgroundColor(Color.BLACK);
        screen = new TextureView(c);
        screen.setSurfaceTextureListener(this);
        addView(screen, new LayoutParams(-1, -1));
        // al tocar, empieza de nuevo
        setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (player != null) player.seekTo(0); }
        });
    }

    @Override protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        // la misma proporcion que el video
        int height = Math.round(width * 570f / 1080f);
        super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
    }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture texture, int w, int h) {
        try {
            player = new MediaPlayer();
            player.setDataSource(getContext(),
                Uri.parse("android.resource://" + getContext().getPackageName() + "/" + R.raw.pildoras));
            player.setSurface(new Surface(texture));
            player.setLooping(true);
            player.setVolume(0, 0);
            player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                public void onPrepared(MediaPlayer m) { if (isShown()) m.start(); }
            });
            player.prepareAsync();
        } catch (Exception e) {
            android.util.Log.w("Pildoras", e);
            release();
        }
    }

    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture s, int w, int h) {}
    @Override public void onSurfaceTextureUpdated(SurfaceTexture s) {}

    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture s) {
        release();
        return true;
    }

    private void release() {
        if (player != null) player.release();
        player = null;
    }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (player == null) return;
        try {
            if (visible) {
                player.seekTo(0);
                player.start();
            } else if (player.isPlaying()) player.pause();
        } catch (IllegalStateException ignored) {
            // todavia se esta preparando: arranca solo al terminar
        }
    }
}
