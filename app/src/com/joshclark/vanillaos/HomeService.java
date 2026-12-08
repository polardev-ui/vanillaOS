package com.joshclark.vanillaos;
import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import java.util.Locale;
/** Takes over Home, Settings, Recents, Input and volume keys; hosts the glass overlay panels; bounces the stock Fire TV home. */
public class HomeService extends AccessibilityService {
  static volatile HomeService inst;
  static volatile long bypassUntil, passSettingsUntil, sleepAt;
  final Handler h = new Handler(Looper.getMainLooper());
  boolean longFired; int sleepIdx; Panel panel;
  final Runnable longHome = () -> { longFired = true; showPanel(Panel.SETTINGS); };
  final Runnable sleepR = () -> { sleepAt = 0; sleepIdx = 0; sleep(); };
  static void bypass(long ms) { bypassUntil = SystemClock.uptimeMillis() + ms; }
  @Override protected void onServiceConnected() { inst = this; Sfx.init(this); Voice.preload(this); startMicWatcher(); }
  @Override public boolean onUnbind(Intent i) { removePanel(); inst = null; return super.onUnbind(i); }
  @Override public void onDestroy() { logRun = false; removePanel(); inst = null; super.onDestroy(); }
  @Override public void onInterrupt() {}
  @Override public void onAccessibilityEvent(AccessibilityEvent e) {
    if (e == null || e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || e.getPackageName() == null) return;
    String pk = e.getPackageName().toString();
    // Fallback when Fire OS consumes the remote key before apps see it: replace Amazon's own popups with ours.
    int swap = pk.startsWith("com.amazon.tv.quicksettings") ? Panel.SETTINGS : pk.startsWith("com.amazon") && pk.contains("recent") ? Panel.RECENTS : 0;
    if (swap != 0) {
      if (Prefs.b(this, swap == Panel.SETTINGS ? "setcc" : "recentkey", true) && !(swap == Panel.SETTINGS && SystemClock.uptimeMillis() < passSettingsUntil)) {
        performGlobalAction(GLOBAL_ACTION_BACK); final int m = swap; h.postDelayed(() -> showPanel(m), 120); }
      return;
    }
    if (!Sys.isStock(pk)) return;
    if (!Prefs.b(this, "ovr", true) || SystemClock.uptimeMillis() < bypassUntil) return;
    String c = e.getClassName() == null ? "" : e.getClassName().toString();
    c = c.substring(c.lastIndexOf('.') + 1).toLowerCase(Locale.US);
    if (c.contains("home") || c.contains("launcher") || c.contains("starter") || c.contains("main")) open(null);
  }
  static int role(KeyEvent e) {
    int k = e.getKeyCode(), s = e.getScanCode(); String n = KeyEvent.keyCodeToString(k); boolean unknown = !n.startsWith("KEYCODE_");
    if (k == KeyEvent.KEYCODE_SETTINGS || (unknown && s == 690)) return Panel.SETTINGS;
    if (n.contains("RECENT") || k == KeyEvent.KEYCODE_APP_SWITCH || (unknown && s == 748)) return Panel.RECENTS;
    if (k == KeyEvent.KEYCODE_TV_INPUT || (unknown && s == 641)) return Panel.INPUTS;
    return 0;
  }
  static boolean nav(int k) {
    return k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN || k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT || k == KeyEvent.KEYCODE_DPAD_CENTER
      || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_MENU;
  }
  static boolean volKey(int k) { return k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN || k == KeyEvent.KEYCODE_VOLUME_MUTE; }
  @Override protected boolean onKeyEvent(KeyEvent e) { try { return handleKey(e); } catch (Throwable t) { Log.w("vanillaOS", t); return false; } }
  boolean handleKey(KeyEvent e) {
    int k = e.getKeyCode(); boolean down = e.getAction() == KeyEvent.ACTION_DOWN, first = down && e.getRepeatCount() == 0;
    if (first) Log.i("vanillaOS", "key " + k + " " + KeyEvent.keyCodeToString(k) + " scan " + e.getScanCode());
    if (micKey(e)) {
      if (Prefs.b(this, "voice", true)) { if (first) startVoice(); else if (!down) stopVoice(); return true; }
      return Prefs.b(this, "novoice", true);
    }
    int role = role(e);
    if (panel != null && panel.interactive()) {
      if (role != 0) { if (first) { if (panel.mode == role) panel.close(); else panel.show(role); } return true; }
      if (k == KeyEvent.KEYCODE_HOME) { if (!down) { panel.close(); bypassUntil = 0; open(null); } return true; }
      if (volKey(k) && vhud()) { if (down && (first || k != KeyEvent.KEYCODE_VOLUME_MUTE)) volume(k); return true; }
      if (nav(k)) { if (down) panel.key(k); return true; }
      return false;
    }
    if (role != 0) {
      String pref = role == Panel.SETTINGS ? "setcc" : role == Panel.RECENTS ? "recentkey" : "inputkey";
      if (!Prefs.b(this, pref, true) || (role == Panel.SETTINGS && SystemClock.uptimeMillis() < passSettingsUntil)) return false;
      if (first) showPanel(role);
      return true;
    }
    if (volKey(k) && vhud()) { if (down && (first || k != KeyEvent.KEYCODE_VOLUME_MUTE)) volume(k); return true; }
    if (k == KeyEvent.KEYCODE_HOME) {
      if (!Prefs.b(this, "ovr", true)) return false;
      if (down) { if (first) { longFired = false; h.removeCallbacks(longHome); if (Prefs.b(this, "lhcc", true)) h.postDelayed(longHome, 550); } return true; }
      h.removeCallbacks(longHome);
      if (!longFired) { bypassUntil = 0; open(null); }
      return true;
    }
    String n = KeyEvent.keyCodeToString(k);
    if ((k == KeyEvent.KEYCODE_SEARCH || k == KeyEvent.KEYCODE_VOICE_ASSIST || k == KeyEvent.KEYCODE_ASSIST || n.contains("ALEXA")) && Prefs.b(this, "novoice", true)) return true;
    return false;
  }
  /** Fire OS swallows the talk (Alexa) button before apps see it, but logs every press/release. With READ_LOGS
   *  (granted over ADB by the installer) vanillaOS follows those lines to get true hold-to-talk. */
  volatile boolean logRun;
  void startMicWatcher() {
    if (logRun) return;
    if (checkSelfPermission("android.permission.READ_LOGS") != android.content.pm.PackageManager.PERMISSION_GRANTED) { Log.w("vanillaOS", "mic watcher: READ_LOGS not granted"); return; }
    logRun = true;
    new Thread(() -> {
      while (logRun) {
        java.lang.Process pr = null;
        try {
          pr = Runtime.getRuntime().exec(new String[]{"logcat", "-b", "main", "-v", "brief", "-T", "1", "-e", "notify callbacks.*KEYCODE_ALEXA"});
          java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(pr.getInputStream())); String line; long t0 = SystemClock.uptimeMillis();
          Log.i("vanillaOS", "mic watcher running");
          while (logRun && (line = br.readLine()) != null) {
            if (SystemClock.uptimeMillis() - t0 < 800 || !line.contains("KEYCODE_ALEXA")) continue;
            final boolean dn = line.contains("ACTION_DOWN"), upk = line.contains("ACTION_UP");
            h.post(() -> { if (!Prefs.b(this, "voice", true)) return; if (dn && !Voice.on) { Log.i("vanillaOS", "talk button down"); startVoice(); } else if (upk) { Log.i("vanillaOS", "talk button up"); stopVoice(); } });
          }
        } catch (Exception ex) { Log.w("vanillaOS", "mic watcher", ex); } finally { if (pr != null) pr.destroy(); }
        SystemClock.sleep(3000);
      }
    }).start();
  }
  static boolean micKey(KeyEvent e) {
    int k = e.getKeyCode(); String n = KeyEvent.keyCodeToString(k);
    return k == KeyEvent.KEYCODE_SEARCH || k == KeyEvent.KEYCODE_VOICE_ASSIST || k == KeyEvent.KEYCODE_ASSIST || n.contains("ALEXA") || n.contains("VOICE") || (!n.startsWith("KEYCODE_") && e.getScanCode() == 217);
  }
  void startVoice() {
    showPanel(Panel.VOICE); if (panel == null) return;
    if (!Voice.installed(this)) { panel.voiceFail("Voice model not installed. Run ./scripts/vanilla.sh install"); return; }
    if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) { panel.voiceFail("Microphone permission missing. Run the installer"); return; }
    Voice.preload(this); Sfx.play(Sfx.OPEN, .7f);
    Voice.start(this, new Voice.L() {
      public void level(float v) { if (panel != null) panel.voiceLevel(v); }
      public void partial(String s) { if (panel != null) panel.voicePartial(s); }
      public void done(String s) { String act = s == null || s.trim().isEmpty() ? null : Voice.run(HomeService.this, s); if (panel != null) panel.voiceDone(s, act); }
      public void fail(String w) { if (panel != null) panel.voiceFail(w); }
    });
  }
  void stopVoice() { if (Voice.on) { Voice.stop(); if (panel != null) panel.voiceThinking(); } }
  /** Self-test: recognise a WAV on the TV and run it as a command. */
  void testFile(final String path) {
    Voice.preload(this);
    new Thread(() -> { String t; try { t = Voice.file(path); } catch (Exception ex) { t = "error " + ex; } final String heard = t; Log.i("vanillaOS", "voice file heard: " + heard);
      h.post(() -> { showPanel(Panel.VOICE); String act = Voice.run(HomeService.this, heard); Log.i("vanillaOS", "voice action: " + act); if (panel != null) panel.voiceDone(heard, act); }); }).start();
  }
  boolean vhud() { AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE); return Prefs.b(this, "vhud", true) && !am.isVolumeFixed(); }
  void volume(int k) {
    AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
    am.adjustStreamVolume(AudioManager.STREAM_MUSIC, k == KeyEvent.KEYCODE_VOLUME_UP ? AudioManager.ADJUST_RAISE : k == KeyEvent.KEYCODE_VOLUME_DOWN ? AudioManager.ADJUST_LOWER : AudioManager.ADJUST_TOGGLE_MUTE, 0);
    showPanel(Panel.VOLUME);
  }
  void showPanel(int mode) {
    if (panel == null) {
      panel = new Panel(this);
      WindowManager.LayoutParams lp = new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, PixelFormat.TRANSLUCENT);
      try { ((WindowManager) getSystemService(WINDOW_SERVICE)).addView(panel, lp); } catch (Exception ex) { Log.w("vanillaOS", ex); panel = null; return; }
    }
    if (mode == Panel.VOLUME) panel.volumeChanged(); else panel.show(mode);
  }
  void removePanel() { if (panel != null) { try { ((WindowManager) getSystemService(WINDOW_SERVICE)).removeView(panel); } catch (Exception ex) {} panel = null; } }
  void cycleSleep() {
    sleepIdx = (sleepIdx + 1) % Panel.SLEEP.length; int min = Panel.SLEEP[sleepIdx]; h.removeCallbacks(sleepR);
    sleepAt = min == 0 ? 0 : SystemClock.uptimeMillis() + min * 60000L; if (min > 0) h.postDelayed(sleepR, min * 60000L);
  }
  void open(String what) {
    Intent i = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("home", true);
    if (what != null) i.putExtra("open", what);
    try { startActivity(i); } catch (Exception ex) {}
  }
  boolean sleep() { return Build.VERSION.SDK_INT >= 28 && performGlobalAction(8 /* GLOBAL_ACTION_LOCK_SCREEN */); }
}
