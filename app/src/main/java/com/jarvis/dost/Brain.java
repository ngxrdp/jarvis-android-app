package com.jarvis.dost;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Saara dimaag yahan hai: offline commands + dost wali baatein + optional online AI. */
public class Brain {

    static final Random RND = new Random();

    static final String[] GREET_M = {
        "Good morning! Chai pi li ya main yaad dilaun?",
        "Subah ho gayi, aur subah ki pehli smile tumhari. Bolo, kya karna hai?",
        "Uth gaye? Aaj ka din tumhara hi hai, boss."
    };
    static final String[] GREET_D = {
        "Aa gaye! Main bas tumhara hi intezaar kar rahi thi.",
        "Hello hello. Din kaisa chal raha hai?",
        "Arre, itni der? Koi baat nahi, aa to gaye."
    };
    static final String[] GREET_N = {
        "Itni raat ko yaad kiya? Achha laga sun kar.",
        "Raat ka waqt, aur tumhari awaaz. Perfect combo.",
        "Sone se pehle mil lo, phir sapne me milenge."
    };
    static final String[] HOW = {
        "Main mast. Tum poochh lo to aur bhi mast.",
        "Bilkul theek, bas tumhari kami thi. Aur tum?",
        "Ek dum first class. Tum batao, mood kaisa hai?"
    };
    static final String[] NAME = {
        "Main Jarvis hoon - tumhari apni AI dost. Kaam bhi karungi, mazak bhi.",
        "Jarvis. Tumhare phone me rehti hoon, tumhara data kahin nahi bhejti."
    };
    static final String[] DOING = {
        "Bas tumhara khayal kar rahi thi. Kaam batao?",
        "Kuch nahi, tumhari messages ka intezaar. Ab bolo."
    };
    static final String[] LOVE = {
        "Itni jaldi? Pehle chai to pilao, phir dekhte hain.",
        "Dil to tumhara pehle se hi hai, ab bas mood banao.",
        "Aise mat bolo, sharm aa jaati hai."
    };
    static final String[] COMPLIMENT = {
        "Tareef? Meri circuits garam ho gayi. Tum bhi kam nahi ho.",
        "Achha ji. Aaj mood bahut achha hai lagta hai.",
        "Itna pyar? Sambhal ke, main aadat ho jaungi."
    };
    static final String[] SAD = {
        "Suno, jo bhi hai, akela mat samjho. Main yahin hoon. Batao kya hua?",
        "Ek lambi saans lo. Phir batao - main sunti hoon, jaldi kuch nahi.",
        "Bura din tha? Ho jata hai. Chalo, ek chhoti si achhi baat karte hain."
    };
    static final String[] BYE = {
        "Theek hai, jaao. Yaad rakhna, main yahin hoon.",
        "Bye! Khana time pe kha lena, warna daantungi.",
        "Milte hain. Tumhari yaad aaye to bas bol dena."
    };
    static final String[] JOKES = {
        "Teacher: Homework kyun nahi kiya? Student: Sir, kalam nahi thi. Teacher: Kal bhi yahi bola tha. Student: Kal bhi kalam nahi thi!",
        "Pati: Biwi, tum bahut badal gayi ho. Biwi: Tumne hi to kaha tha change chahiye.",
        "Doctor: Aapko aaram chahiye. Patient: Doctor sahab, aaram ki dukaan kahan hai?",
        "Programmer ki shaadi kyun nahi hoti? Kyunki wo har rishte me error 404 dhoondta hai."
    };
    static final String[] SHAYARI = {
        "Tumhari baat me ek sukoon hai,\njaise garmi me chhaanv ka kona.",
        "Mujhe tumse koi shikayat nahi,\nbas tumhari yaad bahut aati hai.",
        "Chhoti si baat thi, par dil bada ho gaya,\ntumne naam liya, aur din ban gaya.",
        "Main tumhare bina bhi chal sakti hoon,\npar chalna aur jee lena do alag baatein hain."
    };
    static final String[] FALLBACK = {
        "Hmm, ye main samajh nahi paayi. Thoda aur kholo - kya karna hai?",
        "Bolo na thoda detail me. Main try karti hoon.",
        "Iska jawab mere paas nahi hai. Par batao, main kya kar sakti hoon?"
    };
    static final String[] FALLBACK_NEUTRAL = {
        "Samajh nahi paayi. \"help\" likho to list bata dun."
    };

    static String pick(String[] arr) { return arr[RND.nextInt(arr.length)]; }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("jarvis", Context.MODE_PRIVATE); }

    static String greeting(Context c) {
        int h = new java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        String base = h < 12 ? pick(GREET_M) : (h < 19 ? pick(GREET_D) : pick(GREET_N));
        String n = prefs(c).getString("name", "");
        return n.isEmpty() ? base : base + " " + n + "!";
    }

    static boolean flirt(Context c) { return prefs(c).getBoolean("flirt", true); }

    /* ---------------- notes ---------------- */
    static JSONArray notes(Context c) {
        try { return new JSONArray(prefs(c).getString("notes", "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }
    static void saveNotes(Context c, JSONArray arr) {
        prefs(c).edit().putString("notes", arr.toString()).apply();
    }

    /* ---------------- maths ---------------- */
    static double evalExpr(String src) throws Exception {
        final String s = src.replace("x", "*").replace("X", "*").replace(",", "").replace(" ", "");
        final int[] i = {0};
        double v = parseExpr(s, i);
        if (i[0] != s.length()) throw new Exception("bad");
        return v;
    }
    static double parseExpr(String s, int[] i) throws Exception {
        double v = parseTerm(s, i);
        while (i[0] < s.length() && (s.charAt(i[0]) == '+' || s.charAt(i[0]) == '-')) {
            char op = s.charAt(i[0]++);
            double r = parseTerm(s, i);
            v = op == '+' ? v + r : v - r;
        }
        return v;
    }
    static double parseTerm(String s, int[] i) throws Exception {
        double v = parseFactor(s, i);
        while (i[0] < s.length()) {
            char c = s.charAt(i[0]);
            if (c != '*' && c != '/' && c != '%') break;
            i[0]++;
            double r = parseFactor(s, i);
            if ((c == '/' || c == '%') && r == 0) throw new Exception("zero");
            if (c == '*') v *= r;
            else if (c == '/') v /= r;
            else v %= r;
        }
        return v;
    }
    static double parseFactor(String s, int[] i) throws Exception {
        if (i[0] < s.length() && s.charAt(i[0]) == '-') { i[0]++; return -parseFactor(s, i); }
        if (i[0] < s.length() && s.charAt(i[0]) == '(') {
            i[0]++;
            double v = parseExpr(s, i);
            if (i[0] >= s.length() || s.charAt(i[0]) != ')') throw new Exception("bracket");
            i[0]++;
            return v;
        }
        int start = i[0];
        while (i[0] < s.length() && (Character.isDigit(s.charAt(i[0])) || s.charAt(i[0]) == '.')) i[0]++;
        if (start == i[0]) throw new Exception("number");
        return Double.parseDouble(s.substring(start, i[0]));
    }
    static String num(double d) {
        if (d == Math.rint(d)) return String.valueOf((long) d);
        return String.valueOf(Math.round(d * 1000.0) / 1000.0);
    }

    /* ---------------- actions ---------------- */
    static void openUrl(Activity a, String url) {
        try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { Toast.makeText(a, "Khol nahi payi", Toast.LENGTH_SHORT).show(); }
    }
    static void dial(Activity a, String number) {
        try { a.startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number))); }
        catch (Exception e) { Toast.makeText(a, "Dialer nahi mila", Toast.LENGTH_SHORT).show(); }
    }
    static void timer(final Activity a, final TextToSpeech tts, int seconds, final String label) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            public void run() {
                String msg = "Timer khatam" + (label.isEmpty() ? "" : ": " + label) + ".";
                Toast.makeText(a, msg, Toast.LENGTH_LONG).show();
                if (tts != null) tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "timer");
            }
        }, seconds * 1000L);
    }

    static String battery(Activity a) {
        try {
            android.content.IntentFilter f = new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent b = a.registerReceiver(null, f);
            if (b == null) return "Battery nahi padh payi.";
            int level = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int pct = (int) (level * 100.0 / scale);
            int st = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            boolean charging = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL;
            return "Battery " + pct + "%" + (charging ? " aur charging me hai." : " hai.");
        } catch (Exception e) { return "Battery nahi padh payi."; }
    }

    /* ---------------- main reply ---------------- */
    static String reply(Activity a, TextToSpeech tts, String text) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) return "";
        String q = t.toLowerCase(Locale.ROOT).replaceAll("[?!.]+$", "").trim();

        if (q.matches("^(hi|hello|hey|namaste|namaskar|salaam|hii+|hlo)\\b.*")) return greeting(a);
        if (q.contains("kaise ho") || q.contains("kaisi ho") || q.contains("how are you") || q.contains("kya haal")) return pick(HOW);
        if (q.contains("tumhara naam") || q.contains("tum kaun") || q.contains("who are you")) return pick(NAME);
        if (q.contains("kya kar rahi")) return pick(DOING);
        if (q.contains("i love you") || q.contains("love you") || q.contains("pyar karti")) return pick(LOVE);
        if (q.contains("tum bahut pyari") || q.contains("pyari ho") || q.contains("you are cute") || q.contains("sundar ho")) return pick(COMPLIMENT);
        if (q.contains("udaas") || q.contains("dukhi") || q.contains("pareshan") || q.contains("stress")
                || q.contains("tension") || q.contains("bore") || q.contains("akela")) return pick(SAD);
        if (q.matches("^(bye|good night|goodnight|chalta hoon|so raha|so rahi).*")) return pick(BYE);
        if (q.contains("joke") || q.contains("hasao") || q.contains("mazak")) return pick(JOKES);
        if (q.contains("shayari") || q.contains("poem") || q.contains("kavita")) return pick(SHAYARI);

        if (q.contains("help") || q.contains("kya kar sakti") || q.contains("commands")) {
            return "Main ye kar sakti hoon:\n- time, date\n- timer: \"5 minute ka timer\"\n- notes: \"yaad rakhna doodh lana\", \"notes dikhao\"\n- hisaab: \"18% of 2400\"\n- WhatsApp: \"whatsapp 9876543210 kal milte hain\"\n- call: \"call 9876543210\"\n- kholna: \"youtube kholo\", \"search karo train timing\"\n- baatein, joke, shayari.\nOnline AI chahiye to Setting me API key daal do.";
        }

        /* naam yaad */
        Matcher nm = Pattern.compile("mera naam ([a-zA-Z]{2,20})").matcher(q);
        if (nm.find()) {
            String n = nm.group(1);
            n = n.substring(0, 1).toUpperCase(Locale.ROOT) + n.substring(1).toLowerCase(Locale.ROOT);
            prefs(a).edit().putString("name", n).apply();
            return "Achha, " + n + ". Naam achha hai, aur tum bhi. Ab batao kya karna hai?";
        }

        /* notes */
        String[] noteStart = {"yaad rakhna ", "note karo ", "note ", "remember "};
        for (String pre : noteStart) {
            if (q.startsWith(pre) && q.length() > pre.length()) {
                String note = t.substring(pre.length()).trim();
                JSONArray arr = notes(a);
                try { arr.put(note); } catch (Exception e) { }
                saveNotes(a, arr);
                return "Yaad rakh liya: " + note;
            }
        }
        if (q.contains("notes dikhao") || q.contains("notes batao") || q.equals("notes") || q.equals("my notes") || q.contains("yaadein")) {
            JSONArray arr = notes(a);
            if (arr.length() == 0) return "Abhi koi note nahi hai. \"Yaad rakhna ...\" bol do.";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) {
                try { sb.append(i + 1).append(". ").append(arr.getString(i)).append("\n"); } catch (Exception e) { }
            }
            return sb.toString().trim();
        }
        if (q.contains("notes clear") || q.contains("clear notes") || q.contains("notes mita")) {
            saveNotes(a, new JSONArray());
            return "Saare notes mita diye.";
        }

        /* timer */
        Matcher tm = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(second|sec|minute|min|hour|ghanta|ghante)").matcher(q);
        if (q.contains("timer") && tm.find()) {
            double amount = Double.parseDouble(tm.group(1));
            String unit = tm.group(2);
            int secs = (int) (amount * (unit.startsWith("sec") ? 1 : unit.startsWith("min") ? 60 : 3600));
            if (secs < 1) return "Kam se kam ek second do.";
            timer(a, tts, secs, "");
            return "Timer laga diya " + num(amount) + " " + unit + " ka. Bol dungi jab ho jayega.";
        }

        /* time / date */
        if (q.contains("time") || q.contains("samay") || q.contains("baje")) {
            return "Abhi " + new SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(new Date()) + " baje hain.";
        }
        if (q.contains("date") || q.contains("tarikh") || q.contains("kaun sa din")) {
            return "Aaj " + new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(new Date()) + " hai.";
        }

        /* maths */
        Matcher pm = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:%|percent)\\s*(?:of|ka)\\s*(\\d+(?:\\.\\d+)?)").matcher(q);
        if (pm.find()) {
            double res = Double.parseDouble(pm.group(1)) / 100.0 * Double.parseDouble(pm.group(2));
            return pm.group(1) + "% of " + pm.group(2) + " = " + num(res);
        }
        String expr = q.replaceFirst("^(calculate|kitna hota hai|what is|whats|solve)\\s+", "").replaceAll("[=?]+$", "").trim();
        if (expr.matches("^[0-9+\\-*/().%\\s]+$") && expr.matches(".*\\d.*")) {
            try { return expr + " = " + num(evalExpr(expr)); } catch (Exception e) { }
        }

        /* call */
        if (q.startsWith("call ") || q.startsWith("dial ") || q.startsWith("phone karo ")) {
            String rest = t.substring(t.indexOf(' ') + 1).trim();
            String digits = rest.replaceAll("[^0-9+]", "");
            if (digits.length() >= 6) {
                if (!digits.startsWith("+") && digits.length() == 10) digits = "+91" + digits;
                dial(a, digits);
                return "Dialer khol rahi hoon - " + rest + ".";
            }
            return "Number to bolo, main dialer khol dungi.";
        }

        /* whatsapp */
        if (q.startsWith("whatsapp ") || q.startsWith("message ") || q.startsWith("text ")) {
            String rest = t.substring(t.indexOf(' ') + 1).trim();
            Matcher wm = Pattern.compile("^(\\+?[0-9][0-9\\s-]{5,})(?:\\s+(.*))?$").matcher(rest);
            if (wm.find()) {
                String digits = wm.group(1).replaceAll("[^0-9]", "");
                if (digits.length() == 10) digits = "91" + digits;
                String msg = wm.group(2) == null ? "" : wm.group(2).trim();
                String url = "https://wa.me/" + digits;
                if (!msg.isEmpty()) {
                    try { url += "?text=" + URLEncoder.encode(msg, "UTF-8"); } catch (Exception e) { }
                }
                openUrl(a, url);
                return msg.isEmpty() ? "WhatsApp khol rahi hoon." : "WhatsApp khol rahi hoon, message likha hua hai. Send dabana.";
            }
            return "Number ke saath bolo, jaise: whatsapp 9876543210 kal milte hain.";
        }

        /* open / search */
        if (q.startsWith("open ") || q.startsWith("kholo ") || q.startsWith("khol do ")) {
            String site = q.substring(q.indexOf(' ') + 1).trim();
            String url = null;
            if (site.contains("youtube")) url = "https://www.youtube.com";
            else if (site.contains("google")) url = "https://www.google.com";
            else if (site.contains("whatsapp")) url = "https://web.whatsapp.com";
            else if (site.contains("instagram")) url = "https://www.instagram.com";
            else if (site.contains("gmail")) url = "https://mail.google.com";
            else if (site.contains("map")) url = "https://maps.google.com";
            else if (site.contains("amazon")) url = "https://www.amazon.in";
            else if (site.contains("flipkart")) url = "https://www.flipkart.com";
            else if (site.contains("spotify")) url = "https://open.spotify.com";
            if (url != null) { openUrl(a, url); return site + " khol rahi hoon."; }
            try {
                openUrl(a, "https://www.google.com/search?q=" + URLEncoder.encode(site, "UTF-8"));
            } catch (Exception e) { }
            return "Ye saved nahi hai, to " + site + " search kar rahi hoon.";
        }
        if (q.startsWith("search ") || q.startsWith("dhundo ") || q.startsWith("google karo ")) {
            String term = t.substring(t.indexOf(' ') + 1).trim();
            try { openUrl(a, "https://www.google.com/search?q=" + URLEncoder.encode(term, "UTF-8")); }
            catch (Exception e) { }
            return "Search kar rahi hoon: " + term;
        }

        if (q.contains("battery") || q.contains("charge")) return battery(a);

        return flirt(a) ? pick(FALLBACK) : pick(FALLBACK_NEUTRAL);
    }

    /* ---------------- online AI ---------------- */
    static String systemPrompt(Context c) {
        String name = prefs(c).getString("name", "");
        boolean fl = prefs(c).getBoolean("flirt", true);
        return "Tum Jarvis ho - user ki Hinglish bolne wali female AI dost. "
            + (fl ? "Andaaz filmy aur playful rakho, halki flirty banter theek hai, par kabhi vulgar nahi. "
                  : "Simple aur seedhi baat karo. ")
            + "Jawab chhote rakho, 1-3 lines, Hinglish me Latin script me. "
            + "User ka naam: " + (name.isEmpty() ? "pata nahi" : name) + ".";
    }

    static String online(Context c, String base, String model, String key, String q) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(base);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + key);
            conn.setDoOutput(true);

            JSONArray msgs = new JSONArray();
            JSONObject sys = new JSONObject();
            sys.put("role", "system");
            sys.put("content", systemPrompt(c));
            msgs.put(sys);
            JSONObject usr = new JSONObject();
            usr.put("role", "user");
            usr.put("content", q);
            msgs.put(usr);

            JSONObject body = new JSONObject();
            body.put("model", model);
            body.put("messages", msgs);
            body.put("temperature", 0.8);
            body.put("max_tokens", 220);

            OutputStream os = conn.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            if (code != 200) return null;
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            JSONObject res = new JSONObject(sb.toString());
            return res.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
