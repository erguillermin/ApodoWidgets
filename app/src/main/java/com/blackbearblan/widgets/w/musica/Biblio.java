package com.blackbearblan.widgets.w.musica;

import android.content.Context;

import com.blackbearblan.widgets.T;

import java.util.ArrayList;
import java.util.List;

/** Lo que sale en la biblioteca: lo escuchado y la musica del movil. */
final class Biblio {
    final List<Coleccion.Item> recent = new ArrayList<Coleccion.Item>();
    final List<List<Coleccion.Item>> artists = new ArrayList<List<Coleccion.Item>>();

    /** tab 2 = solo favoritas; find = texto buscado. Fuera del hilo principal. */
    static Biblio load(Context c, int tab, String find) {
        Biblio b = new Biblio();
        java.util.Set<String> liked = new java.util.HashSet<String>(c.getSharedPreferences("vinil", 0)
            .getStringSet("gustan", java.util.Collections.<String>emptySet()));
        liked.addAll(c.getSharedPreferences("vinil", 0).getStringSet("favoritas", java.util.Collections.<String>emptySet()));
        String word = Online.plain(find);
        for (List<Coleccion.Item> list : Coleccion.artists(c)) {
            List<Coleccion.Item> kept = new ArrayList<Coleccion.Item>();
            for (Coleccion.Item it : list) {
                if (tab == 2 && !liked.contains(it.artist + "|" + it.title)) continue;
                if (tab == 1 && !Online.plain(it.title + " " + it.artist + " " + it.album).contains(word)) continue;
                kept.add(it);
                if (b.recent.size() < 16) b.recent.add(it);
            }
            if (!kept.isEmpty() && b.artists.size() < 16) b.artists.add(kept);
        }
        return b;
    }

    /** Las caratulas ya cargadas, listas para dibujar. */
    void fill(Context c, BiblioArt.State s) {
        s.recent = new ArrayList<VinilArt.Song>();
        s.artists = new ArrayList<VinilArt.Song>();
        for (Coleccion.Item it : recent) s.recent.add(it.song(c));
        for (List<Coleccion.Item> list : artists) {
            VinilArt.Song one = list.get(0).song(c);
            one.album = list.size() + (list.size() == 1 ? (T.en() ? " song" : " canci\u00f3n") : (T.en() ? " songs" : " canciones"));
            s.artists.add(one);
        }
    }
}
