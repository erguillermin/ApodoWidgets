package com.blackbearblan.widgets.w.clima;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;

/** La ventana que se abre desde el widget, sobre la pantalla de inicio desenfocada. */
public class ClimaVentana extends Activity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (Build.VERSION.SDK_INT >= 31) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            WindowManager.LayoutParams p = getWindow().getAttributes();
            p.setBlurBehindRadius(70);
            getWindow().setAttributes(p);
        }
        final VentanaVista view = new VentanaVista(this, Datos.door(this));
        setContentView(view);
        new Thread(new Runnable() {
            public void run() {
                final Datos now = Datos.load(getApplicationContext(), true);
                view.post(new Runnable() {
                    public void run() { view.show(now); }
                });
            }
        }).start();
    }
}
