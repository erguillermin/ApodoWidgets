package com.blackbearblan.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.*;
import com.blackbearblan.widgets.R;

/** Perfil con foto, nombre y texto que elige quien usa la app. */
public abstract class ProfileBase extends AppWidgetProvider {
    protected abstract int layout();

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        SharedPreferences p = c.getSharedPreferences("perfil", 0);
        RemoteViews v = new RemoteViews(c.getPackageName(), layout());
        v.setTextViewText(R.id.pf_name, p.getString("name", com.blackbearblan.widgets.T.t("Tu nombre")));
        v.setTextViewText(R.id.pf_text, p.getString("text", com.blackbearblan.widgets.T.t("Toca para editar")));
        Bitmap photo = BitmapFactory.decodeFile(new java.io.File(c.getFilesDir(), "avatar.png").getPath());
        if (photo != null) v.setImageViewBitmap(R.id.pf_avatar, photo);
        v.setOnClickPendingIntent(R.id.pf_root, PendingIntent.getActivity(c, 0, new Intent(c, EditProfileActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        v.setInt(R.id.pf_bg, "setImageAlpha", p.getInt("bg", 55) * 255 / 100);
        v.setInt(R.id.pf_border, "setImageAlpha", p.getInt("line", 15) * 255 / 100);
        com.blackbearblan.widgets.Pro.update(m, ids, v);
    }

    static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        ProfileBase[] all = {new ProfileStatusWidget(), new ProfileHeaderWidget()};
        for (ProfileBase w : all) w.onUpdate(c, m, m.getAppWidgetIds(new ComponentName(c, w.getClass())));
        com.blackbearblan.widgets.w.rw.Rail.draw(c);
    }
}
