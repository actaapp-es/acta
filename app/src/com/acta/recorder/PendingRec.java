package com.acta.recorder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Grabaciones que quedaron en el dispositivo ADB sin traer al colgar, y avisos de llamadas no grabadas. */
final class PendingRec {

    private PendingRec() { }

    static final class Item {
        String id, number, source, marks, sim;
        long connect, recStart, end;
        boolean incoming;
    }

    private static final String KEY = "pending_recs";
    private static final String CH = "acta_rec_lost";

    static synchronized void add(Context c, String id, long connect, long recStart, String number,
                                 boolean incoming, String source, String marks, String sim, long endMs) {
        try {
            JSONArray a = new JSONArray(Util.prefs(c).getString(KEY, "[]"));
            JSONObject o = new JSONObject().put("id", id).put("connect", connect).put("recStart", recStart)
                    .put("number", number == null ? "" : number).put("incoming", incoming).put("end", endMs)
                    .put("source", source == null ? "" : source).put("marks", marks == null ? "" : marks)
                    .put("sim", sim == null ? "" : sim);
            a.put(o);
            Util.prefs(c).edit().putString(KEY, a.toString()).apply();
        } catch (Throwable ignored) { }
    }

    static synchronized List<Item> list(Context c) {
        List<Item> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(Util.prefs(c).getString(KEY, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Item it = new Item();
                it.id = o.getString("id");
                it.connect = o.optLong("connect");
                it.recStart = o.optLong("recStart");
                it.end = o.optLong("end", it.recStart);
                it.number = o.optString("number");
                it.incoming = o.optBoolean("incoming");
                it.source = o.optString("source", null);
                it.marks = o.optString("marks", "").isEmpty() ? null : o.optString("marks");
                it.sim = o.optString("sim", "").isEmpty() ? null : o.optString("sim");
                out.add(it);
            }
        } catch (Throwable ignored) { }
        return out;
    }

    static synchronized void remove(Context c, String id) {
        try {
            JSONArray a = new JSONArray(Util.prefs(c).getString(KEY, "[]")), n = new JSONArray();
            for (int i = 0; i < a.length(); i++) if (!id.equals(a.getJSONObject(i).optString("id"))) n.put(a.get(i));
            Util.prefs(c).edit().putString(KEY, n.toString()).apply();
        } catch (Throwable ignored) { }
    }

    private static String who(Context c, String number) {
        String name = Util.contactName(c, number);
        return name != null && !name.isEmpty() ? name : (number == null || number.isEmpty() ? "número oculto" : Util.number(c, number));
    }

    private static void post(Context c, String title, String text, int id) {
        try {
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            if (nm == null) return;
            nm.createNotificationChannel(new NotificationChannel(CH, "Llamadas sin grabar", NotificationManager.IMPORTANCE_DEFAULT));
            nm.notify(id, new Notification.Builder(c, CH).setSmallIcon(R.drawable.ic_call)
                    .setContentTitle(title).setContentText(text)
                    .setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true).build());
        } catch (Throwable ignored) { }
    }

    static void notifyLost(Context c, String number, String why) {
        post(c, "Llamada no grabada: " + who(c, number), why, 7100 + (int) (System.currentTimeMillis() % 1000));
    }

    static void notifyRecovered(Context c, String number) {
        post(c, "Grabación recuperada", "Se ha guardado la llamada con " + who(c, number) + ".", 7200 + (int) (System.currentTimeMillis() % 1000));
    }
}
