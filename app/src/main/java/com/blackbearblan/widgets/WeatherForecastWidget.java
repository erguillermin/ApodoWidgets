package com.blackbearblan.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.*;
import com.blackbearblan.widgets.R;
import org.json.JSONObject;

public class WeatherForecastWidget extends CurveWidget {
    @Override protected int layout() { return R.layout.widget_forecast; }
    @Override protected int curveId() { return R.id.wf_curve; }
    @Override protected int rootId() { return R.id.wf_root; }
    @Override protected void texts(RemoteViews v, JSONObject d) throws Exception {
        v.setTextViewText(R.id.wf_temp, temp(d));
        v.setTextViewText(R.id.wf_sky, sky(d) + ("\n" + com.blackbearblan.widgets.Lugar.city() + ""));
        int[] ids = {R.id.wf_d1, R.id.wf_d2, R.id.wf_d3};
        for (int i = 0; i < 3; i++) {
            String day = new java.text.SimpleDateFormat("EEE", com.blackbearblan.widgets.T.locale())
                .format(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(daily(d, "time", i + 1)));
            v.setTextViewText(ids[i], day + "\n" + Math.round(Double.parseDouble(daily(d, "temperature_2m_max", i + 1)))
                + "° / " + Math.round(Double.parseDouble(daily(d, "temperature_2m_min", i + 1))) + "°");
        }
    }
}
