package com.blackbearblan.widgets.w.musica;

import android.content.Context;

import com.blackbearblan.widgets.T;

import java.util.ArrayList;
import java.util.List;

/** Lo que sale en la biblioteca: lo escuchado y la musica del movil. */
final class Biblio {
    final List<Coleccion.Item> recent = new ArrayList<Coleccion.Item>();
    final List<List<Coleccion.Item>> artists = new ArrayList<List<Coleccion.Item>>();

    final List<Coleccion.Item> queue = new ArrayList<Coleccion.Item>();
    String player = "";

    /** tab 2 = solo favoritas; find = texto buscado. Fuera del hilo principal. */
    static Biblio load(Context c, int tab, String find) {
        Biblio b = new Biblio();
        java.util.Set<String> liked = new java.util.HashSet<String>(c.getSharedPreferences("vinil", 0)
            .getStringSet("gustan", java.util.Collections.<String>emptySet()));
        liked.addAll(c.getSharedPreferences("vinil", 0).getStringSet("favoritas", java.util.Collections.<String>emptySet()));
        String word = Online.plain(find);
        if (tab == 0) {
            b.queue.addAll(Lista.songs(c));
            if (!b.queue.isEmpty()) b.player = Lista.label(c.getPackageManager(), b.queue.get(0).app);
        }
        if (tab == 2) {
            // las favoritas salen todas, esten o no en la coleccion
            java.util.Map<String, Coleccion.Item> known = new java.util.HashMap<String, Coleccion.Item>();
            for (List<Coleccion.Item> list : Coleccion.artists(c))
                for (Coleccion.Item it : list) known.put(it.artist + "|" + it.title, it);
            for (String key : new java.util.TreeSet<String>(liked)) {
                int bar = key.indexOf('|');
                if (bar < 0) continue;
                Coleccion.Item it = known.get(key);
                if (it == null) {
                    it = new Coleccion.Item();
                    it.artist = key.substring(0, bar);
                    it.title = key.substring(bar + 1);
                    it.app = Lista.chosen(c);
                    it.remote = true;
                }
                b.recent.add(it);
            }
            return b;
        }
        for (List<Coleccion.Item> list : Coleccion.artists(c)) {
            List<Coleccion.Item> kept = new ArrayList<Coleccion.Item>();
            for (Coleccion.Item it : list) {
                if (tab == 1 && !Online.plain(it.title + " " + it.artist + " " + it.album).contains(word)) continue;
                kept.add(it);
                if (b.recent.size() < 16) b.recent.add(it);
            }
            if (!kept.isEmpty() && b.artists.size() < 16) b.artists.add(kept);
        }
        return b;
    }

    /** Las caratulas ya cargadas, listas para dibujar. */
    void fill(Context c, BiblioArt.State s) { fill(c, s, 300); }

    /** most: cuantas canciones de la lista hacen falta (el widget solo ensena unas pocas). */
    void fill(Context c, BiblioArt.State s, int most) {
        s.recent = new ArrayList<VinilArt.Song>();
        s.artists = new ArrayList<VinilArt.Song>();
        for (Coleccion.Item it : recent) s.recent.add(it.song(c));
        s.listName = queue.isEmpty() ? "" : (T.en() ? player + " list" : "Lista de " + player);
        if (!queue.isEmpty()) {
            // la lista del reproductor ocupa el sitio de los artistas
            for (Coleccion.Item it : queue.subList(0, Math.min(most, queue.size()))) {
                VinilArt.Song one = it.song(c);
                one.album = one.artist;
                one.artist = one.title;
                s.artists.add(one);
            }
            return;
        }
        for (List<Coleccion.Item> list : artists) {
            VinilArt.Song one = list.get(0).song(c);
            one.album = list.size() + (list.size() == 1 ? (T.en() ? " song" : " canci\u00f3n") : (T.en() ? " songs" : " canciones"));
            s.artists.add(one);
        }
    }
}
