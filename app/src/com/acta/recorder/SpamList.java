package com.acta.recorder;

import android.content.Context;
import android.text.TextUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Bloqueo automático: prefijos (p. ej. 400…) y lista pública de números marcados como spam.
 * La lista solo se DESCARGA (un GET sin enviar nada tuyo) y se compara en el propio móvil:
 * ningún número de tus llamadas sale del teléfono.
 */
final class SpamList {

    private SpamList() { }

    static final String DEFAULT_URL =
            "https://raw.githubusercontent.com/mv12star/lista-telefonos-spam/main/numeros_spam_dialer.txt";
    private static final int MAX_BYTES = 8 * 1024 * 1024, MAX_ENTRIES = 300_000;

    private static volatile Set<String> online;

    // ------------------------------------------------------------------ Ajustes

    static boolean onlineEnabled(Context c) { return Util.prefs(c).getBoolean("spam_online", true); }

    static void setOnlineEnabled(Context c, boolean on) { Util.prefs(c).edit().putBoolean("spam_online", on).apply(); }

    /** Dirección propia de la lista (vacía = usar las predeterminadas). */
    static String customUrl(Context c) { return Util.prefs(c).getString("spam_online_url", "").trim(); }

    static void setCustomUrl(Context c, String u) { Util.prefs(c).edit().putString("spam_online_url", u == null ? "" : u.trim()).apply(); }

    /** Direcciones que se prueban por orden hasta que una responde. */
    static String[] urls(Context c) {
        String u = customUrl(c);
        if (!u.isEmpty()) return new String[]{u};
        String d = "https://raw.githubusercontent.com/Darkvus/lista-telefonos-spam/main/";
        String m = "https://raw.githubusercontent.com/mv12star/lista-telefonos-spam/main/";
        return new String[]{
                d + "numeros_spam_dialer.txt", d + "numeros_spam_blocker.txt", d + "lista_numeros_spam.txt",
                m + "numeros_spam_dialer.txt", m + "numeros_spam_blocker.txt", m + "lista_numeros_spam.txt",
                d + "contactos_spam.vcf"};
    }

    /** Prefijos bloqueados, separados por comas. Por defecto «400». */
    static String prefixes(Context c) { return Util.prefs(c).getString("spam_prefixes", "400"); }

    static void setPrefixes(Context c, String csv) {
        StringBuilder sb = new StringBuilder();
        for (String p : csv.split("[,;\\s]+")) {
            String d = p.replaceAll("[^0-9]", "");
            if (d.length() < 2 || d.length() > 9) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(d);
        }
        Util.prefs(c).edit().putString("spam_prefixes", sb.toString()).apply();
    }

    static int onlineCount(Context c) { return Util.prefs(c).getInt("spam_count", 0); }

    static long lastUpdate(Context c) { return Util.prefs(c).getLong("spam_last", 0); }

    static String lastError(Context c) { return Util.prefs(c).getString("spam_err", ""); }

    // ------------------------------------------------------------------ Normalización

    /**
     * Clave de un número: los españoles (con o sin +34/0034) quedan como sus 9 dígitos;
     * los de otro país como «i» + dígitos con prefijo internacional. null si no es un número.
     */
    static String key(String raw) {
        if (raw == null) return null;
        String t = raw.trim();
        boolean intl = t.startsWith("+") || t.startsWith("00");
        String d = t.replaceAll("[^0-9]", "");
        if (d.length() < 3 || d.length() > 15) return null;
        if (t.startsWith("00")) d = d.substring(2);
        if (intl) {
            if (d.startsWith("34") && d.length() == 11) return d.substring(2);
            return "i" + d;
        }
        if (d.startsWith("34") && d.length() == 11) return d.substring(2);
        return d;
    }

    // ------------------------------------------------------------------ Consulta

    static boolean matchesPrefix(Context c, String raw) {
        String k = key(raw);
        if (k == null || k.startsWith("i")) return false;
        for (String p : prefixes(c).split(",")) if (!p.isEmpty() && k.startsWith(p)) return true;
        return false;
    }

    static boolean inOnlineList(Context c, String raw) {
        if (!onlineEnabled(c)) return false;
        String k = key(raw);
        if (k == null) return false;
        Set<String> s = online;
        if (s == null) s = load(c);
        return s.contains(k);
    }

    private static synchronized Set<String> load(Context c) {
        if (online != null) return online;
        Set<String> s = new HashSet<>();
        File f = new File(c.getFilesDir(), "spam_online.txt");
        if (f.exists()) {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) {
                String line;
                while ((line = r.readLine()) != null) if (!line.isEmpty()) s.add(line);
            } catch (Throwable ignored) { }
        }
        online = s;
        return s;
    }

    // ------------------------------------------------------------------ Descarga

    /** Descarga y sustituye la lista. Devuelve cuántos números hay, o -1 si falló (se conserva la anterior). */
    private static int fetch(Context c, String u) throws Exception {
        HttpURLConnection h = null;
        try {
            if (!u.toLowerCase(Locale.ROOT).startsWith("https://")) throw new Exception("La dirección debe ser https");
            h = (HttpURLConnection) new URL(u).openConnection();
            h.setConnectTimeout(20000);
            h.setReadTimeout(30000);
            h.setRequestProperty("User-Agent", "Acta");
            h.setInstanceFollowRedirects(true);
            if (h.getResponseCode() != 200) throw new Exception("Respuesta " + h.getResponseCode());
            Set<String> s = new HashSet<>();
            long total = 0;
            try (InputStream in = h.getInputStream();
                 BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
                String line;
                while ((line = r.readLine()) != null) {
                    total += line.length() + 1;
                    if (total > MAX_BYTES) throw new Exception("Lista demasiado grande");
                    // Admite un número por línea, con o sin separadores, y líneas de VCF/CSV con «TEL:».
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\+?[0-9][0-9 .()\\-]{6,}[0-9]").matcher(line);
                    if (!m.find()) continue;
                    String k = key(m.group());
                    if (k != null && k.length() >= 7) s.add(k);
                    if (s.size() > MAX_ENTRIES) throw new Exception("Demasiados números");
                }
            }
            int old = onlineCount(c);
            if (s.isEmpty()) throw new Exception("La lista vino vacía");
            if (old > 100 && s.size() < old / 5) throw new Exception("La lista nueva es sospechosamente pequeña");
            File tmp = new File(c.getFilesDir(), "spam_online.tmp");
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(tmp), "UTF-8")) {
                for (String k : s) w.write(k + "\n");
            }
            File f = new File(c.getFilesDir(), "spam_online.txt");
            if (!tmp.renameTo(f)) throw new Exception("No se pudo guardar");
            online = s;
            Util.prefs(c).edit().putInt("spam_count", s.size()).putLong("spam_last", System.currentTimeMillis())
                    .putString("spam_err", "").apply();
            return s.size();
        } finally {
            if (h != null) h.disconnect();
        }
    }

    /** Descarga y sustituye la lista. Devuelve cuántos números hay, o -1 si falló (se conserva la anterior). */
    static int update(Context c) {
        String err = "";
        for (String u : urls(c)) {
            try {
                return fetch(c, u);
            } catch (Throwable t) {
                err = TextUtils.isEmpty(t.getMessage()) ? t.getClass().getSimpleName() : t.getMessage();
            }
        }
        Util.prefs(c).edit().putString("spam_err", err.startsWith("Respuesta 404")
                ? "Respuesta 404: la lista ya no está en esa dirección. Puedes poner otra en Ajustes." : err).apply();
        return -1;
    }

    static boolean due(Context c) { return System.currentTimeMillis() - lastUpdate(c) > 23L * 3600_000L; }
}
