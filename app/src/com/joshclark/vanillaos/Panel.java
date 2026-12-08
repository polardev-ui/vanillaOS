package com.joshclark.vanillaos;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.os.*;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.*;

/** Liquid-glass panels drawn over ANY app by HomeService: quick settings, recent apps, inputs, volume HUD, notices. */
final class Panel extends View {
  static final int SETTINGS = 1, RECENTS = 2, INPUTS = 3, VOLUME = 4, NOTICE = 5, VOICE = 6;
  static final int[] SLEEP = {0, 15, 30, 60, 90, 120};
  static final class Row { String icon, label, v = "", pkg; VanillaView.Val val; Runnable run; Bitmap thumb; BitmapShader sh; boolean slider; }
  final HomeService svc; final AudioManager am; final Handler h = new Handler(Looper.getMainLooper());
  final ArrayList<Row> rows = new ArrayList<>(); int mode, idx, gen; boolean closing, sub, dark; String notice = "";
  final Spring in = new Spring(0, 190, 21, .002f), cf = new Spring(1, 200, 26, .002f), hi = new Spring(0, 300, 30, .002f), sc = new Spring(0, 220, 28, .3f), vol = new Spring(0, 260, 26, .002f);
  final Paint pF = new Paint(Paint.ANTI_ALIAS_FLAG), pG = new Paint(Paint.ANTI_ALIAS_FLAG), pT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG), pI = new Paint(Paint.ANTI_ALIAS_FLAG);
  final RectF r = new RectF(), q = new RectF(); final Matrix m = new Matrix();
  final LinearGradient rim = new LinearGradient(0, 0, 1, 1, new int[]{0xF2FFFFFF, 0x1FFFFFFF, 0x8CFFFFFF}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP),
    sheen = new LinearGradient(0, 0, 0, 1, new int[]{0x40FFFFFF, 0x00FFFFFF}, new float[]{0, .4f}, Shader.TileMode.CLAMP);
  final BitmapShader grain; final Typeface tBold = Gfx.font(800), tMed = Gfx.font(500), tMono = Typeface.MONOSPACE;
  LinearGradient scrim; int cFg, cBg, cDim, cPanel; float S = 1, A = 1; long last;
  final Runnable autoHide = () -> close();
  // voice HUD state: 0 listening, 1 thinking, 2 done, 3 error
  int vState; String vText = "", vHint = ""; final Spring lv = new Spring(0, 320, 22, .002f); final Path wave = new Path(); final Paint pS = new Paint(Paint.ANTI_ALIAS_FLAG);
  final LinearGradient vScrim = new LinearGradient(0, 520, 0, 1080, 0x00000000, 0xEB000000, Shader.TileMode.CLAMP);
  void voiceLevel(float v) { if (mode == VOICE) { lv.set(v); invalidate(); } }
  void voicePartial(String s) { if (mode == VOICE && vState == 0) { vText = s; invalidate(); } }
  void voiceThinking() { if (mode == VOICE && vState == 0) { vState = 1; vHint = "PROCESSING ON THIS TV"; lv.set(0); invalidate(); } }
  void voiceDone(String heard, String act) { if (mode != VOICE) return; vState = 2; vText = heard == null || heard.trim().isEmpty() ? "I didn't catch that" : heard; vHint = act == null ? "TRY AGAIN" : act.toUpperCase(Locale.US);
    Sfx.play(act == null ? Sfx.BUMP : Sfx.SELECT); h.removeCallbacks(autoHide); h.postDelayed(autoHide, act == null ? 2200 : 1500); invalidate(); }
  void voiceFail(String why) { if (mode != VOICE) return; vState = 3; vText = "Voice unavailable"; vHint = why.toUpperCase(Locale.US); Sfx.play(Sfx.BUMP); h.removeCallbacks(autoHide); h.postDelayed(autoHide, 3500); invalidate(); }
  void drawVoice(Canvas c) {
    float p = in.x, a = cl(p); A = a; pF.setShader(vScrim); pF.setAlpha((int) (255 * a)); c.drawRect(0, 520, 1920, 1080, pF); pF.setShader(null);
    float cy = 968 + (1 - p) * 70, T = SystemClock.uptimeMillis() / 1000f, lvl = cl(lv.x);
    pS.setStyle(Paint.Style.STROKE); pS.setStrokeCap(Paint.Cap.ROUND); pS.setStrokeJoin(Paint.Join.ROUND);
    for (int k = 0; k < 3; k++) {
      float amp = (vState == 0 ? 5 + lvl * 86 : vState == 1 ? 9 + 7 * (float) Math.sin(T * 7) : 3) * (1 - k * .3f); wave.reset();
      for (int i = 0; i <= 96; i++) { float u = i / 96f, x = 520 + u * 880, env = (float) Math.pow(Math.sin(Math.PI * u), 1.6), y = cy + (float) Math.sin(u * 13 + T * (5 + k * 1.9f) + k * 1.7f) * amp * env;
        if (i == 0) wave.moveTo(x, y); else wave.lineTo(x, y); }
      pS.setColor(mul(0xFFFFFFFF, k == 0 ? 1 : k == 1 ? .45f : .22f)); pS.setStrokeWidth(k == 0 ? 5 : 3); c.drawPath(wave, pS);
    }
    String main = vText.length() > 0 ? vText.substring(0, 1).toUpperCase(Locale.US) + vText.substring(1) : vState == 0 ? "Listening" : "Thinking";
    text(c, fit(main, 1560, 58, tBold), 960, cy - 92, 58, tBold, vText.length() > 0 ? 0xFFFFFFFF : 0x99FFFFFF, 1, -.02f);
    text(c, vHint, 960, cy + 96, 16, tMono, 0xB3FFFFFF, 1, .26f);
    Gfx.logo(c, 960, cy - 178, 40, mul(0xFFFFFFFF, .7f), pI);
  }

  Panel(HomeService s) {
    super(s); svc = s; am = (AudioManager) s.getSystemService(Context.AUDIO_SERVICE);
    int n = 64; int[] g = new int[n * n]; Random rnd = new Random(3);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(12) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0);
    grain = new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    colors();
  }
  @Override protected void onSizeChanged(int w, int hh, int ow, int oh) { S = w / 1920f; }
  boolean interactive() { return mode != 0 && mode < VOLUME && !closing; }
  void colors() {
    dark = Prefs.b(getContext(), "dark", false);
    cFg = dark ? 0xFFF5F5F5 : 0xFF0A0A0A; cBg = dark ? 0xFF0A0A0A : 0xFFF5F5F5; cDim = dark ? 0xFF8E8E8E : 0xFF6A6A6A; cPanel = dark ? 0xE6141414 : 0xEDF6F6F6;
    scrim = new LinearGradient(700, 0, 1920, 0, 0x00000000, dark ? 0xB4000000 : 0x73FFFFFF, Shader.TileMode.CLAMP);
  }
  float frac() { return am.isStreamMute(AudioManager.STREAM_MUSIC) ? 0 : am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)); }
  void show(int md) { show(md, false); }
  void show(int md, boolean fromSettings) {
    colors(); h.removeCallbacks(autoHide);
    boolean live = mode != 0 && !closing, full = md <= INPUTS, wasFull = live && mode <= INPUTS;
    if (live && full == wasFull) { if (full) { cf.snap(0); cf.set(1); } } else { in.snap(0); cf.snap(1); }
    if (!live && full) Sfx.play(Sfx.OPEN);
    closing = false; in.set(1); mode = md; sub = fromSettings; idx = 0; hi.snap(0); sc.snap(0); vol.snap(frac());
    build(); refresh();
    if (md == VOICE) { vState = 0; vText = ""; vHint = "RELEASE TO SEND"; lv.snap(0); }
    if (!full && md != VOICE) h.postDelayed(autoHide, md == NOTICE ? 2600 : 1600);
    invalidate();
  }
  void volumeChanged() {
    if (mode == 0 || closing) { show(VOLUME); return; }
    vol.set(frac()); refresh();
    if (mode == VOLUME) { h.removeCallbacks(autoHide); h.postDelayed(autoHide, 1600); }
    invalidate();
  }
  void close() { if (mode == 0) return; closing = true; in.set(0); h.removeCallbacks(autoHide); invalidate(); }
  Row add(String icon, String label, VanillaView.Val val, Runnable run) { Row w = new Row(); w.icon = icon; w.label = label; w.val = val; w.run = run; rows.add(w); return w; }
  void refresh() { for (Row w : rows) if (w.val != null) try { w.v = w.val.get(); } catch (Exception e) { w.v = ""; } }
  void build() {
    final Context c = getContext(); rows.clear(); final int g = ++gen;
    if (mode == SETTINGS) {
      add("vol", "Volume", () -> am.isStreamMute(AudioManager.STREAM_MUSIC) ? "Muted" : Math.round(frac() * 100) + "%",
        () -> { am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0); vol.set(frac()); }).slider = true;
      add("shield", "Ad blocker", () -> Sys.canWrite(c) ? Sys.dnsName(c) : "Run installer", () -> {
        if (!Sys.canWrite(c)) return; String cur = Sys.dnsHost(c); int i = 0;
        for (int k = 0; k < Sys.DNS.length; k++) if (Sys.DNS[k][1].equals(cur)) i = k;
        Sys.setDns(c, Sys.DNS[(i + 1) % Sys.DNS.length][1]); });
      add("moon", "Sleep timer", () -> HomeService.sleepAt == 0 ? "Off" : ((HomeService.sleepAt - SystemClock.uptimeMillis()) / 60000 + 1) + " min left", () -> svc.cycleSleep());
      add("power", "Sleep now", null, () -> { close(); h.postDelayed(() -> svc.sleep(), 400); });
      add(dark ? "sun" : "moon", "Appearance", () -> dark ? "Dark" : "Light", () -> { Prefs.put(c, "dark", !dark); colors(); VanillaView.notifyPrefs(); });
      add("tv", "Inputs", null, () -> show(INPUTS, true));
      add("grid", "Recent apps", null, () -> show(RECENTS, true));
      add("wifi", "Network", () -> Sys.ip(c), () -> { close(); svc.open("page:Network"); });
      add("bt", "Bluetooth", null, () -> { close(); svc.open("page:Bluetooth"); });
      add("gear", "Picture & sound", null, () -> { close(); if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); });
      add("gear", "Fire TV menu", null, () -> { HomeService.passSettingsUntil = SystemClock.uptimeMillis() + 8000; notice = "Press Settings again for the Fire TV menu"; show(NOTICE); });
      add("home", "vanillaOS settings", null, () -> { close(); svc.open("settings"); });
    } else if (mode == INPUTS) {
      for (final Item it : Sys.inputs(c)) add("tv", it.label, () -> it.sub, () -> { close(); if (!Sys.launch(c, it)) Sys.stockHome(c); });
      add("home", "vanillaOS Home", null, () -> { close(); svc.open(null); });
    } else if (mode == RECENTS) {
      for (final String[] e : Sys.recents(c)) { Row w = add(null, e[1], () -> e[2], () -> { close(); Sys.openPkg(c, e[0]); }); w.pkg = e[0]; }
      if (rows.isEmpty()) add(null, "No recent apps yet", null, null);
      final Row fm = add("gear", "Free up memory", null, null);
      fm.run = () -> { fm.v = "Working"; invalidate(); new Thread(() -> { final long mb = Sys.freeMemory(c); post(() -> { fm.v = mb + " MB freed"; invalidate(); }); }).start(); };
      new Thread(() -> { for (Row w : new ArrayList<>(rows)) if (w.pkg != null) w.thumb = Sys.thumb(c, w.pkg); post(() -> { if (g == gen) invalidate(); }); }).start();
    }
  }
  void key(int k) {
    int n = rows.size();
    if (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_MENU) Sfx.play(Sfx.CLOSE);
    else if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) Sfx.play((k == KeyEvent.KEYCODE_DPAD_UP ? idx > 0 : idx < n - 1) ? Sfx.TICK : Sfx.BUMP, .8f);
    else if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) Sfx.play(Sfx.TICK, .6f);
    else Sfx.play(Sfx.SELECT);
    switch (k) {
      case KeyEvent.KEYCODE_DPAD_UP: if (idx > 0) idx--; break;
      case KeyEvent.KEYCODE_DPAD_DOWN: if (idx < n - 1) idx++; break;
      case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_DPAD_RIGHT:
        if (n > 0 && rows.get(idx).slider) { am.adjustStreamVolume(AudioManager.STREAM_MUSIC, k == KeyEvent.KEYCODE_DPAD_RIGHT ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0); vol.set(frac()); }
        else if (k == KeyEvent.KEYCODE_DPAD_LEFT && sub) { show(SETTINGS); return; }
        break;
      case KeyEvent.KEYCODE_BACK: case KeyEvent.KEYCODE_ESCAPE: if (sub) show(SETTINGS); else close(); return;
      case KeyEvent.KEYCODE_MENU: close(); return;
      default: if (n > 0 && rows.get(idx).run != null) rows.get(idx).run.run();
    }
    if (mode == 0 || closing) return;
    hi.set(idx); sc.set(Math.max(0, Math.min(rows.size() - 8, idx - 6)) * 92f); refresh(); invalidate();
  }
  // ---------- drawing ----------
  int mul(int col, float a) { return (Math.max(0, Math.min(255, (int) ((col >>> 24) * a * A))) << 24) | (col & 0xFFFFFF); }
  static float cl(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
  void unit(Shader s, RectF b) { m.setScale(b.width(), b.height()); m.postTranslate(b.left, b.top); s.setLocalMatrix(m); }
  float text(Canvas c, String s, float x, float y, float size, Typeface tf, int col, int align, float sp) {
    pT.setTypeface(tf); pT.setTextSize(size); pT.setColor(mul(col, 1)); pT.setLetterSpacing(sp);
    pT.setTextAlign(align == 0 ? Paint.Align.LEFT : align == 1 ? Paint.Align.CENTER : Paint.Align.RIGHT); c.drawText(s, x, y, pT); return pT.measureText(s);
  }
  String fit(String s, float max, float size, Typeface tf) {
    pT.setTypeface(tf); pT.setTextSize(size); pT.setLetterSpacing(0); if (pT.measureText(s) <= max) return s;
    while (s.length() > 1 && pT.measureText(s + "…") > max) s = s.substring(0, s.length() - 1); return s.trim() + "…";
  }
  void glass(Canvas c, RectF b, float rad, float a) {
    if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(50, 0, 18, mul(dark ? 0x99000000 : 0x40000000, a));
    pF.setColor(mul(cPanel, a)); c.drawRoundRect(b, rad, rad, pF); pF.clearShadowLayer();
    pG.setShader(grain); pG.setAlpha((int) (255 * a)); c.drawRoundRect(b, rad, rad, pG);
    unit(sheen, b); pG.setShader(sheen); pG.setAlpha((int) (255 * a * (dark ? .5f : 1))); c.drawRoundRect(b, rad, rad, pG);
    unit(rim, b); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(2); pG.setAlpha((int) (255 * a * (dark ? .55f : 1))); c.drawRoundRect(b, rad, rad, pG);
    pG.setStyle(Paint.Style.FILL); pG.setShader(null);
    if (!dark) { pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(0x16000000, a)); c.drawRoundRect(b, rad, rad, pF); pF.setStyle(Paint.Style.FILL); }
  }
  @Override protected void onDraw(Canvas c) {
    long now = SystemClock.uptimeMillis(); float dt = last == 0 ? .016f : Math.min(.05f, (now - last) / 1000f); last = now;
    boolean an = in.step(dt) | cf.step(dt) | hi.step(dt) | sc.step(dt) | vol.step(dt) | lv.step(dt) | (mode == VOICE && vState < 2);
    if (closing && in.x < .015f) { mode = 0; closing = false; last = 0; post(() -> { if (mode == 0) svc.removePanel(); }); return; }
    if (mode == 0) return;
    c.save(); c.scale(S, S); A = 1;
    if (mode >= VOLUME) drawPill(c); else drawPanel(c);
    c.restore(); A = 1;
    if (an) postInvalidateOnAnimation(); else last = 0;
  }
  void drawPanel(Canvas c) {
    float p = in.x, a = cl(p);
    pF.setShader(scrim); pF.setAlpha((int) (255 * a)); c.drawRect(0, 0, 1920, 1080, pF); pF.setShader(null);
    float w = 560 * (.9f + .1f * p), hh = 1016 * (.84f + .16f * p), cx = 1608 + (1 - p) * 160;
    r.set(cx - w / 2, 540 - hh / 2, cx + w / 2, 540 + hh / 2); float rad = 46 + (1 - a) * 70;
    glass(c, r, rad, a);
    A = cl((p - .35f) / .65f) * cl(cf.x); float L = r.left + 44, ox = (1 - cl(cf.x)) * 28;
    text(c, mode == SETTINGS ? "Quick settings" : mode == RECENTS ? "Recent apps" : "Inputs", L + ox, r.top + 92, 50, tBold, cFg, 0, -.035f);
    Date d = new Date();
    text(c, new SimpleDateFormat(Prefs.b(getContext(), "h24", true) ? "HH:mm" : "h:mm", Locale.getDefault()).format(d) + "  ·  " + new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(d).toUpperCase(Locale.getDefault()), L + 2 + ox, r.top + 130, 16, tMono, cDim, 0, .16f);
    float top = r.top + 156, bot = r.bottom - 64, y0 = r.top + 166 - sc.x;
    c.save(); c.clipRect(r.left, top, r.right, bot);
    if (!rows.isEmpty()) { q.set(r.left + 18, y0 + hi.x * 92, r.right - 18, y0 + hi.x * 92 + 80); pF.setColor(mul(cFg, 1)); c.drawRoundRect(q, 24, 24, pF); }
    for (int i = 0; i < rows.size(); i++) {
      float y = y0 + i * 92; if (y > bot || y + 80 < top) continue; Row rw = rows.get(i);
      boolean inv = Math.abs(hi.x - i) < .5f; int col = inv ? cBg : cFg; float tx = L + 10 + ox, cy = y + 40;
      if (rw.thumb != null) {
        if (rw.sh == null) rw.sh = new BitmapShader(rw.thumb, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        q.set(L - 8 + ox, y + 12, L - 8 + ox + 100, y + 68); m.setScale(q.width() / rw.thumb.getWidth(), q.height() / rw.thumb.getHeight()); m.postTranslate(q.left, q.top); rw.sh.setLocalMatrix(m);
        pG.setShader(rw.sh); pG.setAlpha((int) (255 * A)); c.drawRoundRect(q, 10, 10, pG); pG.setShader(null); tx = L + 112 + ox;
      } else if (rw.icon != null) { Gfx.icon(c, rw.icon, L + 22 + ox, cy, 30, mul(col, 1), pI); tx = L + 62 + ox; }
      text(c, fit(rw.label, rw.v.length() > 0 ? 250 : r.right - 60 - tx, 27, tMed), tx, cy + (rw.slider ? 0 : 9), 27, tMed, col, 0, 0);
      if (rw.v.length() > 0) text(c, rw.v.toUpperCase(Locale.US), r.right - 46, cy + (rw.slider ? -2 : 7), 18, tMono, inv ? cBg : cDim, 2, .1f);
      if (rw.slider) { float x1 = tx, x2 = r.right - 46, yy = cy + 22; pF.setStrokeCap(Paint.Cap.ROUND); pF.setStrokeWidth(6);
        pF.setColor(mul(col, .25f)); c.drawLine(x1, yy, x2, yy, pF); pF.setColor(mul(col, 1)); c.drawLine(x1, yy, x1 + (x2 - x1) * cl(vol.x), yy, pF); }
    }
    c.restore();
    text(c, "OK  SELECT   ·   BACK  CLOSE" + (mode == SETTINGS ? "   ·   LEFT/RIGHT  VOLUME" : ""), L + 2, r.bottom - 30, 14, tMono, cDim, 0, .14f);
  }
  void drawPill(Canvas c) {
    if (mode == VOICE) { drawVoice(c); return; }
    float p = in.x, a = cl(p);
    if (mode == VOLUME) {
      r.set(1452, 36 - (1 - p) * 60, 1884, 120 - (1 - p) * 60); glass(c, r, 42, a); A = a;
      boolean mu = am.isStreamMute(AudioManager.STREAM_MUSIC); float yy = r.centerY();
      Gfx.icon(c, mu ? "mute" : "vol", r.left + 52, yy, 34, mul(cFg, 1), pI);
      float x1 = r.left + 100, x2 = r.right - 112; pF.setStrokeCap(Paint.Cap.ROUND); pF.setStrokeWidth(8);
      pF.setColor(mul(cFg, .22f)); c.drawLine(x1, yy, x2, yy, pF); pF.setColor(mul(cFg, 1)); c.drawLine(x1, yy, x1 + (x2 - x1) * cl(vol.x), yy, pF);
      text(c, mu ? "MUTE" : String.valueOf(Math.round(frac() * 100)), r.right - 40, yy + 9, 26, tBold, cFg, 2, 0);
    } else {
      pT.setTypeface(tMed); pT.setTextSize(26); pT.setLetterSpacing(0); float w = pT.measureText(notice) + 90;
      r.set(960 - w / 2, 950 + (1 - p) * 50, 960 + w / 2, 1030 + (1 - p) * 50); glass(c, r, 40, a); A = a;
      text(c, notice, 960, r.centerY() + 9, 26, tMed, cFg, 1, 0);
    }
  }
}
