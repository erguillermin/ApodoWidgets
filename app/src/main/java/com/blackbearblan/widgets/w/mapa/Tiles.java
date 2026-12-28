package com.blackbearblan.widgets.w.mapa;

import java.util.*;

/** Lee las teselas vectoriales (formato MVT) con las calles, sus nombres y las gasolineras. */
final class Tiles {
    static final int ZOOM = 14;

    static final class Data {
        final List<Geo.Road> roads = new ArrayList<Geo.Road>();
        final List<Geo.Road> names = new ArrayList<Geo.Road>();
        final List<Geo.Station> fuel = new ArrayList<Geo.Station>();
    }

    static int tileX(double lon) { return (int) Math.floor((lon + 180) / 360 * (1 << ZOOM)); }

    static int tileY(double lat) {
        double r = Math.toRadians(lat);
        return (int) Math.floor((1 - Math.log(Math.tan(r) + 1 / Math.cos(r)) / Math.PI) / 2 * (1 << ZOOM));
    }

    /** Las teselas que hacen falta para pintar alrededor de un punto. */
    static List<int[]> around(double lat, double lon) {
        double east = 700 / (111320 * Math.cos(Math.toRadians(lat)));
        List<int[]> out = new ArrayList<int[]>();
        for (int x = tileX(lon - east); x <= tileX(lon + east); x++)
            for (int y = tileY(lat + 900 / 110540.0); y <= tileY(lat - 600 / 110540.0); y++) out.add(new int[] {x, y});
        return out;
    }

    /** Lector minimo de protobuf. */
    private static final class Pb {
        final byte[] b;
        int i;
        final int end;
        int field, wire;
        Pb(byte[] b, int from, int to) { this.b = b; i = from; end = to; }
        boolean next() {
            if (i >= end) return false;
            long key = varint();
            field = (int) (key >>> 3);
            wire = (int) (key & 7);
            return true;
        }
        long varint() {
            long v = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                byte c = b[i++];
                v |= (long) (c & 127) << shift;
                if (c >= 0) break;
            }
            return v;
        }
        Pb sub() {
            int n = (int) varint();
            if (n < 0 || n > end - i) throw new IndexOutOfBoundsException();
            Pb p = new Pb(b, i, i + n);
            i += n;
            return p;
        }
        String text() {
            Pb p = sub();
            try {
                return new String(b, p.i, p.end - p.i, "UTF-8");
            } catch (java.io.UnsupportedEncodingException e) {
                return "";
            }
        }
        void skip() {
            if (wire == 0) varint();
            else if (wire == 2) sub();
            else i += wire == 1 ? 8 : 4;
        }
    }

    static void read(byte[] tile, int x, int y, Data out) {
        Pb root = new Pb(tile, 0, tile.length);
        while (root.next()) {
            if (root.field == 3 && root.wire == 2) layer(root.sub(), x, y, out);
            else root.skip();
        }
    }

    private static void layer(Pb layer, int x, int y, Data out) {
        String name = "";
        int extent = 4096;
        List<String> keys = new ArrayList<String>(), values = new ArrayList<String>();
        List<Pb> features = new ArrayList<Pb>();
        while (layer.next()) {
            if (layer.field == 1) name = layer.text();
            else if (layer.field == 2) features.add(layer.sub());
            else if (layer.field == 3) keys.add(layer.text());
            else if (layer.field == 4) {
                Pb value = layer.sub();
                String text = "";
                while (value.next()) {
                    if (value.field == 1) text = value.text();
                    else value.skip();
                }
                values.add(text);
            } else if (layer.field == 5) extent = (int) layer.varint();
            else layer.skip();
        }
        boolean roads = name.equals("transportation"), names = name.equals("transportation_name"), poi = name.equals("poi");
        if (!roads && !names && !poi) return;
        for (Pb f : features) {
            String kind = "", title = "", brand = "";
            int type = 0;
            Pb geometry = null;
            while (f.next()) {
                if (f.field == 2) {
                    Pb tags = f.sub();
                    while (tags.i < tags.end) {
                        int k = (int) tags.varint(), v = (int) tags.varint();
                        if (keys.get(k).equals("class")) kind = values.get(v);
                        else if (keys.get(k).equals("name")) title = values.get(v);
                        else if (keys.get(k).equals("brand")) brand = values.get(v);
                    }
                } else if (f.field == 3) type = (int) f.varint();
                else if (f.field == 4) geometry = f.sub();
                else f.skip();
            }
            if (geometry == null) continue;
            if (poi) {
                if (type != 1 || !kind.equals("fuel")) continue;
                for (double[] p : lines(geometry, x, y, extent))
                    out.fuel.add(new Geo.Station(p[0], p[1], !brand.isEmpty() ? brand : !title.isEmpty() ? title : com.blackbearblan.widgets.T.t("Gasolinera")));
            } else if (type == 2) {
                boolean main = kind.startsWith("motorway") || kind.startsWith("trunk")
                    || kind.startsWith("primary") || kind.startsWith("secondary");
                boolean street = main || kind.startsWith("tertiary") || kind.startsWith("minor") || kind.startsWith("service")
                    || kind.startsWith("busway");
                if (!street || (names && title.isEmpty())) continue;
                for (double[] p : lines(geometry, x, y, extent))
                    if (p.length >= 4) (roads ? out.roads : out.names).add(new Geo.Road(p, main, title));
            }
        }
    }

    /** Cada trazo de la geometria, como lat, lon, lat, lon... */
    private static List<double[]> lines(Pb g, int tx, int ty, int extent) {
        List<double[]> out = new ArrayList<double[]>();
        double[] line = new double[32];
        int n = 0, px = 0, py = 0;
        double world = 1 << ZOOM;
        while (g.i < g.end) {
            int command = (int) g.varint(), id = command & 7, count = command >>> 3;
            if (id != 1 && id != 2) continue;
            for (int k = 0; k < count; k++) {
                if (id == 1 && n > 0) {
                    out.add(Arrays.copyOf(line, n));
                    n = 0;
                }
                long a = g.varint(), b = g.varint();
                px += (int) ((a >>> 1) ^ -(a & 1));
                py += (int) ((b >>> 1) ^ -(b & 1));
                if (n + 2 > line.length) line = Arrays.copyOf(line, line.length * 2);
                double yy = (ty + py / (double) extent) / world;
                line[n++] = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * yy))));
                line[n++] = (tx + px / (double) extent) / world * 360 - 180;
            }
        }
        if (n > 0) out.add(Arrays.copyOf(line, n));
        return out;
    }
}
