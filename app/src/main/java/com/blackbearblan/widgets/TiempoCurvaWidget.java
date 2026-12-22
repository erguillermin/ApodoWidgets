package com.blackbearblan.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.*;
import com.blackbearblan.widgets.R;
import org.json.JSONObject;

public class TiempoCurvaWidget extends CurveWidget {
    @Override protected int layout() { return R.layout.widget_tiempo_curva; }
    @Override protected int curveId() { return R.id.tc_curve; }
    @Override protected int rootId() { return R.id.tc_root; }
    @Override protected void texts(RemoteViews v, JSONObject d) throws Exception {
        v.setTextViewText(R.id.tc_temp, temp(d));
        v.setTextViewText(R.id.tc_sky, sky(d) + " · Madrid");
        v.setTextViewText(R.id.tc_rise, daily(d, "sunrise", 0).substring(11) + "\nAmanecer");
        v.setTextViewText(R.id.tc_set, daily(d, "sunset", 0).substring(11) + "\nAtardecer");
    }
}
