package com.joshclark.vanillaos;
import android.content.*;
import android.content.pm.*;
import android.media.*;
import android.os.*;
import android.util.Log;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;

/** Hold-to-talk voice control. Recognition runs fully on the TV (Vosk); audio never leaves the device. */
final class Voice {
  interface L { void level(float v); void partial(String s); void done(String s); void fail(String why); }
  static volatile Model model; static volatile boolean loading, on;
  static File dir(Context c) { File a = new File(c.getExternalFilesDir(null), "vosk-model"); if (new File(a, "am/final.mdl").exists()) return a; return new File(Environment.getExternalStorageDirectory(), "vanillaOS/vosk-model"); }
  static boolean installed(Context c) { return new File(dir(c), "am/final.mdl").exists(); }
  static void preload(final Context c) {
    if (model != null || loading || !installed(c)) return; loading = true;
    new Thread(() -> { try { model = new Model(dir(c).getPath()); Log.i("vanillaOS", "voice model loaded"); } catch (Throwable t) { Log.w("vanillaOS", "voice model failed", t); } loading = false; }).start();
  }
  static void start(final Context c, final L l) {
    if (on) return; on = true; final Handler ui = new Handler(Looper.getMainLooper());
    new Thread(() -> {
      AudioRecord rec = null; Recognizer r = null; ByteArrayOutputStream pending = new ByteArrayOutputStream(); int sr = 16000;
      try {
        int min = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        rec = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, 6400) * 2);
        AudioDeviceInfo pref = null; AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        for (AudioDeviceInfo d : am.getDevices(AudioManager.GET_DEVICES_INPUTS)) { int t = d.getType(); String n = String.valueOf(d.getProductName()).toLowerCase(Locale.US);
          Log.i("vanillaOS", "voice input type=" + t + " name=" + n); if (t == 26 || t == 0 || n.contains("remote") || n.contains("ble")) pref = d; }
        if (pref != null) rec.setPreferredDevice(pref);
        rec.startRecording(); Log.i("vanillaOS", "voice recording via " + (pref == null ? "default" : pref.getType() + ""));
        byte[] buf = new byte[3200]; long t0 = SystemClock.uptimeMillis(); float peak = 0;
        while (on && SystemClock.uptimeMillis() - t0 < 15000) {
          int n = rec.read(buf, 0, buf.length); if (n <= 0) continue;
          double s = 0; for (int i = 0; i + 1 < n; i += 2) { short v = (short) ((buf[i] & 255) | (buf[i + 1] << 8)); s += v * (double) v; }
          final float lvl = (float) Math.min(1, Math.sqrt(s / Math.max(1, n / 2)) / 5000.0); peak = Math.max(peak, lvl); ui.post(() -> l.level(lvl));
          if (r == null && model != null) { r = new Recognizer(model, sr); byte[] p = pending.toByteArray(); if (p.length > 0) r.acceptWaveForm(p, p.length); pending.reset(); }
          if (r != null) { r.acceptWaveForm(buf, n); final String part = new JSONObject(r.getPartialResult()).optString("partial"); if (part.length() > 0) ui.post(() -> l.partial(part)); }
          else pending.write(buf, 0, n);
        }
        rec.stop(); Log.i("vanillaOS", "voice stopped, peak level " + peak);
        long w = SystemClock.uptimeMillis(); while (model == null && loading && SystemClock.uptimeMillis() - w < 9000) Thread.sleep(50);
        if (r == null) { if (model == null) throw new IllegalStateException("Voice model isn't installed. Run the installer"); r = new Recognizer(model, sr); byte[] p = pending.toByteArray(); r.acceptWaveForm(p, p.length); }
        final String text = new JSONObject(r.getFinalResult()).optString("text"); Log.i("vanillaOS", "voice heard: " + text);
        if (text.isEmpty() && peak < .004f) { ui.post(() -> l.fail("No sound came from the remote's mic")); return; }
        ui.post(() -> l.done(text));
      } catch (final Throwable t) { Log.w("vanillaOS", "voice", t); ui.post(() -> l.fail(String.valueOf(t.getMessage()))); }
      finally { on = false; try { if (rec != null) rec.release(); } catch (Throwable t) {} if (r != null) r.close(); }
    }).start();
  }
  static void stop() { on = false; }
  /** Debug/self-test: recognise a 16 kHz mono 16-bit WAV. */
  static String file(String path) throws Exception {
    long w = SystemClock.uptimeMillis(); while (model == null && SystemClock.uptimeMillis() - w < 15000) Thread.sleep(50);
    Recognizer r = new Recognizer(model, 16000f); FileInputStream in = new FileInputStream(path); in.skip(44); byte[] b = new byte[4096]; int n;
    while ((n = in.read(b)) > 0) r.acceptWaveForm(b, n); in.close(); String t = new JSONObject(r.getFinalResult()).optString("text"); r.close(); return t;
  }
  // ---------- commands ----------
  static final String[] NUM = {"zero", "one", "two", "three", "four", "five"};
  static String norm(String s) { return s.toLowerCase(Locale.US).replace("+", " plus").replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim(); }
  static ArrayList<Item> apps(Context c) {
    PackageManager pm = c.getPackageManager(); LinkedHashMap<String, Item> m = new LinkedHashMap<>();
    for (Item w : Sys.webApps(c)) m.put(w.pkg, w);
    for (int pass = 0; pass < 2; pass++) for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(pass == 0 ? Intent.CATEGORY_LEANBACK_LAUNCHER : Intent.CATEGORY_LAUNCHER), 0)) {
      String p = ri.activityInfo.packageName; if (m.containsKey(p) || p.equals(c.getPackageName())) continue;
      Item it = new Item(); it.pkg = it.id = p; it.cn = new ComponentName(p, ri.activityInfo.name); it.tv = pass == 0; it.label = String.valueOf(ri.loadLabel(pm)); m.put(p, it); }
    return new ArrayList<>(m.values());
  }
  static int lev(String a, String b) {
    int[] d = new int[b.length() + 1]; for (int j = 0; j <= b.length(); j++) d[j] = j;
    for (int i = 1; i <= a.length(); i++) { int prev = d[0]; d[0] = i; for (int j = 1; j <= b.length(); j++) { int t = d[j]; d[j] = Math.min(Math.min(d[j] + 1, d[j - 1] + 1), prev + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1)); prev = t; } }
    return d[b.length()];
  }
  static Item matchApp(Context c, String q) {
    String qq = q.replace(" ", ""); Item best = null; double bs = 0; if (qq.length() < 3) return null;
    for (Item it : apps(c)) { String l = norm(it.label), ll = l.replace(" ", ""); if (ll.isEmpty()) continue;
      double sc = 1.0 - lev(qq, ll) / (double) Math.max(qq.length(), ll.length()); if (ll.startsWith(qq) && qq.length() >= 4) sc = Math.max(sc, .9); if (qq.startsWith(ll) && ll.length() >= 4) sc = Math.max(sc, .86);
      if (sc > bs) { bs = sc; best = it; } }
    return bs >= .72 ? best : null;
  }
  static int hdNum(String x) {
    switch (x) { case "1": case "one": case "won": case "juan": return 1; case "2": case "two": case "to": case "too": return 2;
      case "3": case "three": case "tree": case "free": return 3; case "4": case "four": case "for": case "fore": return 4; default: return -1; }
  }
  static Item input(Context c, String want) { for (Item it : Sys.inputs(c)) if (norm(it.label).replace(" ", "").contains(want)) return it; return null; }
  /** Runs a spoken command; returns what was done, for the voice HUD. */
  static String run(HomeService s, String raw) {
    String t = norm(raw); if (t.isEmpty()) return null;
    String q = t.replaceFirst("^(please |hey |ok |okay )*(open|launch|start|go to|goto|switch to|switch|show me|show|play|watch|put on|change to|change) (the |to )?", "").trim();
    String[] w = q.split(" "); int num = w.length > 1 ? hdNum(w[w.length - 1]) : -1; String joined = q.replace(" ", "");
    if (num > 0 && (joined.matches(".*(hdmi|hdami|hdemi|hdmy|hdme|hdm|hdam|hdim|agedm|edgedm|aitchdm|hd|input|port).*"))) {
      Item it = input(s, "hdmi" + num); if (it == null) return "HDMI " + num + " isn't available"; Sys.launch(s, it); return "Switching to HDMI " + num; }
    String raw2 = norm(raw); AudioManager am = (AudioManager) s.getSystemService(Context.AUDIO_SERVICE);
    if (q.matches(".*\\b(composite|a v|av)\\b.*")) { Item it = input(s, "composite"); if (it == null) it = input(s, "av"); if (it != null) { Sys.launch(s, it); return "Switching to Composite"; } }
    if (q.matches(".*\\b(antenna|live tv|over the air|broadcast)\\b.*")) { Item it = input(s, "antenna"); if (it == null) it = input(s, "analog"); if (it != null) { Sys.launch(s, it); return "Opening Live TV"; } }
    if (q.matches("(quick settings|control center|control centre)")) { s.showPanel(Panel.SETTINGS); return "Quick settings"; }
    if (q.matches("(the )?(settings|setting|vanilla settings|system settings|preferences)")) { s.open("settings"); return "Opening Settings"; }
    if (q.matches("(wi ?fi|wifi|network|internet)( settings)?")) { s.open("page:Network"); return "Opening Network"; }
    if (q.matches("blue ?tooth( settings)?")) { s.open("page:Bluetooth"); return "Opening Bluetooth"; }
    if (q.matches("(display|sound|display and sound|screen saver)( settings)?")) { s.open("page:Display & sound"); return "Opening Display & sound"; }
    if (q.matches("(home|home screen|go home|main menu)")) { s.open(null); return "Going home"; }
    if (q.matches("(apps|all apps|my apps|app list|applications)")) { s.open("tab:apps"); return "Opening Apps"; }
    if (q.matches("(recent|recents|recent apps|recently used)")) { s.showPanel(Panel.RECENTS); return "Recent apps"; }
    if (q.matches("(inputs|input|sources|source)")) { s.showPanel(Panel.INPUTS); return "Inputs"; }
    if (raw2.matches(".*\\b(sleep|turn off|power off|good night|goodnight|shut down)\\b.*")) { s.sleep(); return "Going to sleep"; }
    if (raw2.matches(".*\\bunmute\\b.*")) { am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0); return "Unmuted"; }
    if (raw2.matches(".*\\bmute\\b.*")) { am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0); return "Muted"; }
    if (raw2.matches(".*\\b(volume up|louder|turn it up|turn up)\\b.*")) { for (int i = 0; i < 3; i++) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0); s.showPanel(Panel.VOLUME); return "Volume up"; }
    if (raw2.matches(".*\\b(volume down|quieter|lower|turn it down|turn down)\\b.*")) { for (int i = 0; i < 3; i++) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0); s.showPanel(Panel.VOLUME); return "Volume down"; }
    if (raw2.matches("(dark|dark mode|night mode)")) { Prefs.put(s, "dark", true); VanillaView.notifyPrefs(); return "Dark mode"; }
    if (raw2.matches("(light|light mode|day mode)")) { Prefs.put(s, "dark", false); VanillaView.notifyPrefs(); return "Light mode"; }
    Matcher m = Pattern.compile("^(search for|search|find|look for|look up) (.+)$").matcher(raw2);
    if (m.find()) { s.open("search:" + m.group(2)); return "Searching " + m.group(2); }
    Item app = matchApp(s, q); if (app != null) { Sys.launch(s, app); return "Opening " + app.label; }
    s.open("search:" + raw2); return "Searching";
  }
}
