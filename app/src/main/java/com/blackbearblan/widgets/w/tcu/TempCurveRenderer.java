package com.blackbearblan.widgets.w.tcu;
import com.blackbearblan.widgets.R;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Environment;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class TempCurveRenderer {
    public static List<TempPoint> loadPoints() {
        List<TempPoint> loadFromDownloadTxt = loadFromDownloadTxt();
        if (!loadFromDownloadTxt.isEmpty()) {
            return sortDescending(loadFromDownloadTxt);
        }
        List<TempPoint> fetchMadridHourlyTemps = fetchMadridHourlyTemps();
        if (!fetchMadridHourlyTemps.isEmpty()) {
            return sortDescending(fetchMadridHourlyTemps);
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add(new TempPoint("14h", 15.0f));
        arrayList.add(new TempPoint("16h", 14.0f));
        arrayList.add(new TempPoint("12h", 12.0f));
        arrayList.add(new TempPoint("18h", 11.0f));
        arrayList.add(new TempPoint("21h", 9.0f));
        arrayList.add(new TempPoint("06h", 6.0f));
        arrayList.add(new TempPoint("02h", 5.0f));
        return sortDescending(arrayList);
    }

    private static List<TempPoint> sortDescending(List<TempPoint> list) {
        ArrayList arrayList = new ArrayList(list);
        Collections.sort(arrayList, new Comparator<TempPoint>() { // from class: com.blackbearblan.widgets.w.tcu.TempCurveRenderer.1
            @Override // java.util.Comparator
            public int compare(TempPoint tempPoint, TempPoint tempPoint2) {
                return Float.compare(tempPoint2.tempC, tempPoint.tempC);
            }
        });
        return arrayList.size() > 8 ? new ArrayList(arrayList.subList(0, 8)) : arrayList;
    }

    private static List<TempPoint> loadFromDownloadTxt() {
        ArrayList arrayList = new ArrayList();
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "tiempo.txt");
        if (file.exists() && file.length() != 0) {
            try {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null || arrayList.size() >= 12) {
                        break;
                    }
                    String trim = readLine.trim();
                    if (!trim.isEmpty() && !trim.startsWith("#")) {
                        String[] split = trim.split("\\|");
                        if (split.length >= 2) {
                            String trim2 = split[0].trim();
                            float parseFloat = Float.parseFloat(split[1].trim().replace("°", "").replace("C", "").replace(",", "."));
                            if (!trim2.isEmpty()) {
                                arrayList.add(new TempPoint(trim2, parseFloat));
                            }
                        }
                    }
                }
                bufferedReader.close();
            } catch (Throwable th) {
            }
        }
        return arrayList;
    }

    private static List<TempPoint> fetchMadridHourlyTemps() {
        ArrayList arrayList = new ArrayList();
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(com.blackbearblan.widgets.Lugar.url("https://api.open-meteo.com/v1/forecast?latitude=40.388&longitude=-3.746&hourly=temperature_2m&timezone=Europe%2FMadrid&forecast_days=1")).openConnection();
            httpURLConnection.setConnectTimeout(7000);
            httpURLConnection.setReadTimeout(8000);
            httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (httpURLConnection.getResponseCode() == 200) {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        break;
                    }
                    sb.append(readLine);
                }
                bufferedReader.close();
                String sb2 = sb.toString();
                int indexOf = sb2.indexOf("\"time\":[");
                int indexOf2 = sb2.indexOf("\"temperature_2m\":[");
                if (indexOf != -1 && indexOf2 != -1) {
                    String substring = sb2.substring(sb2.indexOf("[", indexOf) + 1, sb2.indexOf("]", indexOf));
                    String substring2 = sb2.substring(sb2.indexOf("[", indexOf2) + 1, sb2.indexOf("]", indexOf2));
                    String[] split = substring.split(",");
                    String[] split2 = substring2.split(",");
                    int min = Math.min(split.length, split2.length);
                    for (int i = 0; i < min; i += 3) {
                        String trim = split[i].replace("\"", "").trim();
                        if (trim.length() >= 16) {
                            trim = trim.substring(11, 16);
                        }
                        arrayList.add(new TempPoint(trim, Float.parseFloat(split2[i].trim())));
                    }
                }
            }
            httpURLConnection.disconnect();
        } catch (Throwable th) {
        }
        return arrayList;
    }

    public static Bitmap render(List<TempPoint> list, int i) {
        return renderInternal(list, i, 0);
    }

    public static Bitmap renderTransparent(List<TempPoint> list, int i) {
        return renderInternal(list, i, 1);
    }

    public static Bitmap renderSemiTransparent(List<TempPoint> list, int i) {
        return renderInternal(list, i, 2);
    }

    private static Bitmap renderInternal(List<TempPoint> list, int i, int i2) {
        String str;
        String str2;
        String str3;
        boolean z = i2 == 1;
        boolean z2 = i2 == 2;
        Bitmap createBitmap = Bitmap.createBitmap(720, 500, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        RectF rectF = new RectF(10.0f, 10.0f, 720 - 10.0f, 500 - 10.0f);
        canvas.save();
        Path path = new Path();
        path.addRoundRect(rectF, 36.0f, 36.0f, Path.Direction.CW);
        canvas.clipPath(path);
        Paint paint = new Paint(1);
        if (z) {
            paint.setShader(new LinearGradient(0.0f, 0.0f, 720, 500, new int[]{Color.parseColor("#381E1B18"), Color.parseColor("#2414161A"), Color.parseColor("#38241914")}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        } else if (z2) {
            paint.setShader(new LinearGradient(0.0f, 0.0f, 720, 500, new int[]{Color.parseColor("#9C241E1B"), Color.parseColor("#8A15171C"), Color.parseColor("#9C261B15")}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        } else {
            paint.setShader(new LinearGradient(0.0f, 0.0f, 720, 500, new int[]{Color.parseColor("#2A221E"), Color.parseColor("#18191E"), Color.parseColor("#2B1E17")}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        }
        // fondo quitado: lo pone el widget
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.STROKE);
        paint2.setStrokeWidth(z ? 1.5f : 2.0f);
        if (z) {
            str = "#24FFFFFF";
        } else {
            str = z2 ? "#32FFFFFF" : "#38FFFFFF";
        }
        paint2.setColor(Color.parseColor(str));
        // fondo quitado: lo pone el widget
        float f = list.get(0).tempC;
        float f2 = list.get(list.size() - 1).tempC;
        float max = Math.max(1.0f, f - f2);
        Paint paint3 = new Paint(1);
        paint3.setColor(Color.parseColor("#FFFFFF"));
        paint3.setTextSize(34.0f);
        paint3.setFakeBoldText(true);
        if (z || z2) {
            paint3.setShadowLayer(6.0f, 0.0f, 2.0f, Color.parseColor("#AA000000"));
        }
        canvas.drawText(com.blackbearblan.widgets.T.t("Temperatura"), 42.0f, 68.0f, paint3);
        Paint paint4 = new Paint(1);
        paint4.setColor(Color.parseColor((z || z2) ? "#E2E8F0" : "#CBD5E1"));
        paint4.setTextSize(21.0f);
        if (z || z2) {
            paint4.setShadowLayer(5.0f, 0.0f, 1.0f, Color.parseColor("#AA000000"));
        }
        canvas.drawText(com.blackbearblan.widgets.T.t("Mayor a menor · Max ") + Math.round(f) + "° / Min " + Math.round(f2) + "°", 42.0f, 102.0f, paint4);
        float f3 = 720 - 82.0f;
        float f4 = 500 - 110.0f;
        float f5 = f3 - 44.0f;
        float f6 = f4 - 145.0f;
        Paint paint5 = new Paint(1);
        paint5.setColor(Color.parseColor((z || z2) ? "#28FFFFFF" : "#24FFFFFF"));
        paint5.setStrokeWidth(1.3f);
        paint5.setPathEffect(new DashPathEffect(new float[]{6.0f, 8.0f}, 0.0f));
        Paint paint6 = new Paint(1);
        paint6.setColor(Color.parseColor((z || z2) ? "#E2E8F0" : "#94A3B8"));
        paint6.setTextSize(18.0f);
        paint6.setTextAlign(Paint.Align.LEFT);
        if (z || z2) {
            paint6.setShadowLayer(4.0f, 0.0f, 1.0f, Color.parseColor("#AA000000"));
        }
        int i3 = 0;
        while (true) {
            int i4 = i3;
            if (i4 > 3) {
                break;
            }
            float f7 = i4 / 3.0f;
            float f8 = 145.0f + (f7 * f6);
            canvas.drawLine(44.0f, f8, f3, f8, paint5);
            canvas.drawText(String.valueOf(Math.round(f - (f7 * max))) + "°", 10.0f + f3, f8 + 6.0f, paint6);
            i3 = i4 + 1;
        }
        int size = list.size();
        PointF[] pointFArr = new PointF[size];
        int i5 = 0;
        while (true) {
            int i6 = i5;
            if (i6 >= size) {
                break;
            }
            pointFArr[i6] = new PointF((size == 1 ? f5 / 2.0f : (i6 * f5) / (size - 1)) + 44.0f, f4 - (((list.get(i6).tempC - f2) / max) * f6));
            i5 = i6 + 1;
        }
        Path path2 = new Path();
        path2.moveTo(pointFArr[0].x, pointFArr[0].y);
        for (int i7 = 0; i7 < size - 1; i7++) {
            PointF pointF = pointFArr[Math.max(0, i7 - 1)];
            PointF pointF2 = pointFArr[i7];
            PointF pointF3 = pointFArr[i7 + 1];
            PointF pointF4 = pointFArr[Math.min(size - 1, i7 + 2)];
            path2.cubicTo(pointF2.x + ((pointF3.x - pointF.x) / 6.0f), pointF2.y + ((pointF3.y - pointF.y) / 6.0f), pointF3.x - ((pointF4.x - pointF2.x) / 6.0f), pointF3.y - ((pointF4.y - pointF2.y) / 6.0f), pointF3.x, pointF3.y);
        }
        Path path3 = new Path(path2);
        path3.lineTo(pointFArr[size - 1].x, f4);
        path3.lineTo(pointFArr[0].x, f4);
        path3.close();
        Paint paint7 = new Paint(1);
        int[] iArr = new int[3];
        if (z) {
            str2 = "#66FF7A3D";
        } else {
            str2 = z2 ? "#78FF7A3D" : "#88FF7A3D";
        }
        iArr[0] = Color.parseColor(str2);
        if (z) {
            str3 = "#1EE2580C";
        } else {
            str3 = z2 ? "#2BE2580C" : "#33EA580C";
        }
        iArr[1] = Color.parseColor(str3);
        iArr[2] = Color.parseColor("#00000000");
        paint7.setShader(new LinearGradient(0.0f, 145.0f, 0.0f, f4, iArr, (float[]) null, Shader.TileMode.CLAMP));
        canvas.drawPath(path3, paint7);
        Paint paint8 = new Paint(1);
        paint8.setStyle(Paint.Style.STROKE);
        paint8.setStrokeWidth(5.0f);
        paint8.setStrokeCap(Paint.Cap.ROUND);
        paint8.setShader(new LinearGradient(44.0f, 0.0f, f3, 0.0f, new int[]{Color.parseColor("#FFB07A"), Color.parseColor("#FF7A3D"), Color.parseColor("#E28A5B")}, (float[]) null, Shader.TileMode.CLAMP));
        canvas.drawPath(path2, paint8);
        int i8 = ((i % size) + size) % size;
        PointF pointF5 = pointFArr[i8];
        canvas.drawLine(pointF5.x, pointF5.y, pointF5.x, f4, paint5);
        Paint paint9 = new Paint(1);
        paint9.setColor(Color.parseColor("#44FF7A3D"));
        canvas.drawCircle(pointF5.x, pointF5.y, 26.0f, paint9);
        Paint paint10 = new Paint(1);
        paint10.setColor(Color.parseColor("#99FF9E6D"));
        canvas.drawCircle(pointF5.x, pointF5.y, 13.0f, paint10);
        Paint paint11 = new Paint(1);
        paint11.setColor(Color.parseColor("#FFFFFF"));
        canvas.drawCircle(pointF5.x, pointF5.y, 6.5f, paint11);
        Paint paint12 = new Paint(1);
        paint12.setColor(Color.parseColor("#FFFFFF"));
        Paint paint13 = new Paint(1);
        paint13.setColor(Color.parseColor("#18191E"));
        paint13.setTextSize(17.0f);
        paint13.setFakeBoldText(true);
        paint13.setTextAlign(Paint.Align.CENTER);
        Paint paint14 = new Paint(1);
        paint14.setColor(Color.parseColor("#F1F5F9"));
        paint14.setTextSize(16.0f);
        paint14.setTextAlign(Paint.Align.CENTER);
        if (z || z2) {
            paint14.setShadowLayer(4.0f, 0.0f, 1.0f, Color.parseColor("#BB000000"));
        }
        float f9 = 500 - 54.0f;
        int i9 = 0;
        while (true) {
            int i10 = i9;
            if (i10 >= size) {
                break;
            }
            float f10 = pointFArr[i10].x;
            if (i10 == i8) {
                canvas.drawCircle(f10, f9, 21.0f, paint12);
                canvas.drawText(list.get(i10).label, f10, 6.0f + f9, paint13);
            } else {
                canvas.drawText(list.get(i10).label, f10, 6.0f + f9, paint14);
            }
            i9 = i10 + 1;
        }
        Paint paint15 = new Paint(1);
        paint15.setColor(Color.parseColor("#F8FAFC"));
        paint15.setTextSize(19.0f);
        paint15.setTextAlign(Paint.Align.CENTER);
        if (z || z2) {
            paint15.setShadowLayer(5.0f, 0.0f, 1.0f, Color.parseColor("#BB000000"));
        }
        TempPoint tempPoint = list.get(i8);
        canvas.drawText("<  " + tempPoint.label + " · " + String.format(Locale.US, "%.1f°C", Float.valueOf(tempPoint.tempC)) + "  >", 720 / 2.0f, 500 - 18.0f, paint15);
        canvas.restore();
        return createBitmap;
    }
}
