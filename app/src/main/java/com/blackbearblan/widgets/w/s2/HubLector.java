package com.blackbearblan.widgets.w.s2;

import android.content.*;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import com.blackbearblan.widgets.*;
import java.util.*;
import java.util.regex.*;

/** Los parrafos de la noticia abierta, para leerla dentro del widget. */
public class HubLector extends RemoteViewsService {
    @Override public RemoteViewsFactory onGetViewFactory(Intent intent) {
        final Context c = getApplicationContext();
        return new RemoteViewsFactory() {
            private List<String> lines = new ArrayList<String>();
            private String loaded = "";

            public void onCreate() {}
            public void onDestroy() {}

            public void onDataSetChanged() {
                SharedPreferences p = c.getSharedPreferences("news_Spinoff2HubWidget", 0);
                String link = p.getString("link", "");
                if (!link.isEmpty() && link.equals(loaded)) return;
                List<String> found = new ArrayList<String>();
                try {
                    if (!link.isEmpty()) found = paragraphs(Medios.text(link));
                } catch (Exception e) {
                    android.util.Log.w("Lector", e);
                }
                if (found.isEmpty()) {
                    String summary = p.getString("summary", "");
                    found.add(summary.isEmpty() ? com.blackbearblan.widgets.T.t("No se pudo leer el texto. Pulsa \u00abAbrir web\u00bb.") : summary);
                } else loaded = link;
                lines = found;
            }

            public int getCount() { return lines.size(); }

            public RemoteViews getViewAt(int i) {
                RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.s2_hub_parrafo);
                if (i < lines.size()) v.setTextViewText(R.id.hb_parrafo, lines.get(i));
                return v;
            }

            public RemoteViews getLoadingView() { return null; }
            public int getViewTypeCount() { return 1; }
            public long getItemId(int i) { return i; }
            public boolean hasStableIds() { return false; }
        };
    }

    /** Los parrafos largos de la pagina, que son el cuerpo de la noticia. */
    static List<String> paragraphs(String page) {
        String body = page.replaceAll("(?is)<(script|style|noscript|nav|header|footer|aside)\\b.*?</\\1>", " ");
        int start = body.indexOf("<article");
        if (start > 0) body = body.substring(start);
        List<String> out = new ArrayList<String>();
        Matcher m = Pattern.compile("(?is)<p(?:\\s[^>]*)?>(.*?)</p>").matcher(body);
        int total = 0;
        while (m.find() && total < 6000) {
            String t = android.text.Html.fromHtml(m.group(1)).toString().replace('\ufffc', ' ').trim();
            if (t.length() < 60) continue;
            out.add(t);
            total += t.length();
        }
        return out;
    }
}
