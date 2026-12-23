package com.blackbearblan.widgets.w.cg;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.*;
import com.blackbearblan.widgets.R;
import org.json.JSONObject;
import com.blackbearblan.widgets.CurveWidget;

public class ClimaPilaWidget extends CurveWidget {
    @Override protected int layout() { return R.layout.cg_widget_clima_pila; }
    @Override protected int curveId() { return R.id.img_pila_curva; }
    @Override protected int rootId() { return R.id.pila_root; }
    @Override protected void texts(RemoteViews v, JSONObject d) throws Exception {
        v.setTextViewText(R.id.txt_pila_cabecera, ("" + com.blackbearblan.widgets.Lugar.city() + ""));
        v.setTextViewText(R.id.txt_pila_fecha, "Hoy");
        v.setTextViewText(R.id.txt_pila_contador, "Toca");
        v.setTextViewText(R.id.txt_pila_titulo, temp(d) + " · " + sky(d));
        v.setTextViewText(R.id.txt_pila_subtitulo, "Máx " + daily(d, "temperature_2m_max", 0) + "°  ·  Mín " + daily(d, "temperature_2m_min", 0) + "°");
    }
}
