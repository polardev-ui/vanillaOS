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

/** Style-aware Control Center, Recents, Inputs, Volume HUD, Notice & Voice overlays drawn over any app. */
final class Panel extends View {
  static final int SETTINGS = 1, RECENTS = 2, INPUTS = 3, VOLUME = 4, NOTICE = 5, VOICE = 6;
  static final int[] SLEEP = {0, 15, 30, 60, 90, 120};
  static final class Row {
    String icon, label, sub, v = "", pkg;
    VanillaView.Val val; Runnable run; Bitmap thumb; BitmapShader sh;
    boolean slider, nav, badge;
  }

  final HomeService svc; final AudioManager am; final Handler h = new Handler(Looper.getMainLooper());
  final ArrayList<Row> rows = new ArrayList<>();
  int mode, idx, gen, style; boolean closing, sub, dark; String notice = "";
  final Spring in = new Spring(0, 210, 23, .002f), cf = new Spring(1, 220, 26, .002f),
    hi = new Spring(0, 320, 30, .002f), sc = new Spring(0, 240, 28, .3f), vol = new Spring(0, 280, 26, .002f);
  final Paint pF = new Paint(Paint.ANTI_ALIAS_FLAG), pG = new Paint(Paint.ANTI_ALIAS_FLAG),
    pT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG), pI = new Paint(Paint.ANTI_ALIAS_FLAG);
  final RectF r = new RectF(), q = new RectF(); final Matrix m = new Matrix();
  final LinearGradient rim = new LinearGradient(0, 0, 1, 1, new int[]{0xF2FFFFFF, 0x1FFFFFFF, 0x8CFFFFFF}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP),
    sheen = new LinearGradient(0, 0, 0, 1, new int[]{0x42FFFFFF, 0x00FFFFFF}, new float[]{0, .38f}, Shader.TileMode.CLAMP);
  final BitmapShader grain;
  final Typeface tBold = Gfx.font(800), tMed = Gfx.font(500), tReg = Gfx.font(400), tMono = Typeface.MONOSPACE;
  LinearGradient scrim;
  int cFg, cBg, cDim, cPanel, cCard, cAccent, cAccentText, cBorder;
  float S = 1, A = 1; long last;
  final Runnable autoHide = () -> close();

  // Voice HUD state: 0 listening, 1 thinking, 2 done, 3 error
  int vState; String vText = "", vHint = "";
  final Spring lv = new Spring(0, 320, 22, .002f);
  final Path wave = new Path(); final Paint pS = new Paint(Paint.ANTI_ALIAS_FLAG);
  final LinearGradient vScrim = new LinearGradient(0, 520, 0, 1080, 0x00000000, 0xEB000000, Shader.TileMode.CLAMP);

  void voiceLevel(float v) { if (mode == VOICE) { lv.set(v); invalidate(); } }
  void voicePartial(String s) { if (mode == VOICE && vState == 0) { vText = s; invalidate(); } }
  void voiceThinking() { if (mode == VOICE && vState == 0) { vState = 1; vHint = "PROCESSING ON THIS TV"; lv.set(0); invalidate(); } }
  void voiceDone(String heard, String act) {
    if (mode != VOICE) return;
    vState = 2; vText = heard == null || heard.trim().isEmpty() ? "I didn't catch that" : heard;
    vHint = act == null ? "TRY AGAIN" : act.toUpperCase(Locale.US);
    Sfx.play(act == null ? Sfx.BUMP : Sfx.SELECT); h.removeCallbacks(autoHide); h.postDelayed(autoHide, act == null ? 2200 : 1500); invalidate();
  }
  void voiceFail(String why) {
    if (mode != VOICE) return;
    vState = 3; vText = "Voice unavailable"; vHint = why.toUpperCase(Locale.US);
    Sfx.play(Sfx.BUMP); h.removeCallbacks(autoHide); h.postDelayed(autoHide, 3500); invalidate();
  }
  void drawVoice(Canvas c) {
    float p = in.x, a = cl(p); A = a; pF.setShader(vScrim); pF.setAlpha((int) (255 * a)); c.drawRect(0, 520, 1920, 1080, pF); pF.setShader(null);
    float cy = 968 + (1 - p) * 70, T = SystemClock.uptimeMillis() / 1000f, lvl = cl(lv.x);
    pS.setStyle(Paint.Style.STROKE); pS.setStrokeCap(Paint.Cap.ROUND); pS.setStrokeJoin(Paint.Join.ROUND);
    int waveCol = (style == Style.VANILLA) ? 0xFFFFFFFF : cAccent;
    for (int k = 0; k < 3; k++) {
      float amp = (vState == 0 ? 5 + lvl * 86 : vState == 1 ? 9 + 7 * (float) Math.sin(T * 7) : 3) * (1 - k * .3f); wave.reset();
      for (int i = 0; i <= 96; i++) {
        float u = i / 96f, x = 520 + u * 880, env = (float) Math.pow(Math.sin(Math.PI * u), 1.6),
          y = cy + (float) Math.sin(u * 13 + T * (5 + k * 1.9f) + k * 1.7f) * amp * env;
        if (i == 0) wave.moveTo(x, y); else wave.lineTo(x, y);
      }
      pS.setColor(mul(waveCol, k == 0 ? 1 : k == 1 ? .48f : .22f)); pS.setStrokeWidth(k == 0 ? 5 : 3); c.drawPath(wave, pS);
    }
    String main = vText.length() > 0 ? vText.substring(0, 1).toUpperCase(Locale.US) + vText.substring(1) : vState == 0 ? "Listening" : "Thinking";
    text(c, fit(main, 1560, 58, tBold), 960, cy - 92, 58, tBold, vText.length() > 0 ? 0xFFFFFFFF : 0x99FFFFFF, 1, -.02f);
    text(c, vHint, 960, cy + 96, 16, tMono, 0xB3FFFFFF, 1, .26f);
    Gfx.logo(c, 960, cy - 178, 40, mul(0xFFFFFFFF, .7f), pI);
  }

  Panel(HomeService s) {
    super(s); svc = s; am = (AudioManager) s.getSystemService(Context.AUDIO_SERVICE);
    int n = 64; int[] g = new int[n * n]; Random rnd = new Random(3);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(10) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0);
    grain = new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    colors();
  }

  @Override protected void onSizeChanged(int w, int hh, int ow, int oh) { S = w / 1920f; }
  boolean interactive() { return mode != 0 && mode < VOLUME && !closing; }

  void colors() {
    Context c = getContext();
    style = Style.current(c);
    boolean userDark = Prefs.b(c, "dark", false);
    dark = Style.isDark(style, userDark);
    if (style == Style.APPLE_TV) {
      cPanel = 0xEA1D212A; cCard = 0x24FFFFFF; cFg = 0xFFF5F7FA; cBg = 0xFF0E1016; cDim = 0xFF9EA8BC;
      cAccent = 0xFFF6F8FC; cAccentText = 0xFF14171F; cBorder = 0x30FFFFFF;
      scrim = new LinearGradient(620, 0, 1920, 0, 0x00000000, 0xA806080E, Shader.TileMode.CLAMP);
    } else if (style == Style.WII) {
      cPanel = 0xF4F2F5FA; cCard = 0xFFFEFFFF; cFg = 0xFF333B46; cBg = 0xFFFFFFFF; cDim = 0xFF788496;
      cAccent = 0xFF28A9F4; cAccentText = 0xFFFFFFFF; cBorder = 0x4428A9F4;
      scrim = new LinearGradient(680, 0, 1920, 0, 0x00000000, 0x550D2238, Shader.TileMode.CLAMP);
    } else if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) {
      cPanel = 0xEE0B0D14; cCard = 0x16FFFFFF; cFg = 0xFFF5F7FC; cBg = 0xFF06070B; cDim = 0xFF969EB2;
      cAccent = 0xFFF2F5FA; cAccentText = 0xFF0A0C12; cBorder = 0x2EFFFFFF;
      scrim = new LinearGradient(620, 0, 1920, 0, 0x00000000, 0xCC040509, Shader.TileMode.CLAMP);
    } else if (style == Style.NOIR) {
      cPanel = 0xF509090B; cCard = 0xFF131317; cFg = 0xFFF4F1EA; cBg = 0xFF070709; cDim = 0xFF8C877E;
      cAccent = 0xFFF5A623; cAccentText = 0xFF0A0805; cBorder = 0x44F5A623;
      scrim = new LinearGradient(620, 0, 1920, 0, 0x00000000, 0xD8000000, Shader.TileMode.CLAMP);
    } else if (style == Style.XMB) {
      cPanel = 0xEC071D38; cCard = 0x1A8CD8FF; cFg = 0xFFF2F9FF; cBg = 0xFF041122; cDim = 0xFF8EC5E8;
      cAccent = 0xFF56CCF2; cAccentText = 0xFF041426; cBorder = 0x4856CCF2;
      scrim = new LinearGradient(620, 0, 1920, 0, 0x00000000, 0xCC030C1A, Shader.TileMode.CLAMP);
    } else if (style == Style.RETRO) {
      cPanel = 0xF406120E; cCard = 0xFF0B1E18; cFg = 0xFFD8FFE8; cBg = 0xFF040B08; cDim = 0xFF5BB882;
      cAccent = 0xFF39FF88; cAccentText = 0xFF04120B; cBorder = 0x5539FF88;
      scrim = new LinearGradient(620, 0, 1920, 0, 0x00000000, 0xD4020806, Shader.TileMode.CLAMP);
    } else if (style == Style.NORDIC) {
      cPanel = 0xF5F6F2EB; cCard = 0xFFFCFBF8; cFg = 0xFF242624; cBg = 0xFFF5F1EA; cDim = 0xFF7B766E;
      cAccent = 0xFFD96B43; cAccentText = 0xFFFFFFFF; cBorder = 0x26D96B43;
      scrim = new LinearGradient(660, 0, 1920, 0, 0x00000000, 0x4A2E251A, Shader.TileMode.CLAMP);
    } else {
      cPanel = dark ? 0xEA121318 : 0xF0F6F7FA; cCard = dark ? 0x16FFFFFF : 0xCCFFFFFF;
      cFg = dark ? 0xFFF6F7FA : 0xFF0D0E12; cBg = dark ? 0xFF0D0E12 : 0xFFF6F7FA;
      cDim = dark ? 0xFF9498A6 : 0xFF6B7080;
      cAccent = dark ? 0xFFF6F7FA : 0xFF111318; cAccentText = dark ? 0xFF0D0E12 : 0xFFFFFFFF;
      cBorder = dark ? 0x26FFFFFF : 0x18000000;
      scrim = new LinearGradient(640, 0, 1920, 0, 0x00000000, dark ? 0xC0000000 : 0x7A101420, Shader.TileMode.CLAMP);
    }
  }

  float frac() {
    return am.isStreamMute(AudioManager.STREAM_MUSIC) ? 0
      : am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
  }

  void show(int md) { show(md, false); }
  void show(int md, boolean fromSettings) {
    colors(); h.removeCallbacks(autoHide);
    boolean live = mode != 0 && !closing, full = md <= INPUTS, wasFull = live && mode <= INPUTS;
    if (live && full == wasFull) { if (full) { cf.snap(0); cf.set(1); } } else { in.snap(0); cf.snap(1); }
    if (!live && full) Sfx.play(Sfx.OPEN);
    closing = false; in.set(1); mode = md; sub = fromSettings; idx = 0; hi.snap(0); sc.snap(0); vol.snap(frac());
    build(); refresh();
    if (md == VOICE) { vState = 0; vText = ""; vHint = "RELEASE TO SEND"; lv.snap(0); }
    if (!full && md != VOICE) h.postDelayed(autoHide, md == NOTICE ? 2600 : 1700);
    invalidate();
  }

  void volumeChanged() {
    colors();
    if (mode == 0 || closing) { show(VOLUME); return; }
    vol.set(frac()); refresh();
    if (mode == VOLUME) { h.removeCallbacks(autoHide); h.postDelayed(autoHide, 1700); }
    invalidate();
  }

  void close() { if (mode == 0) return; closing = true; in.set(0); h.removeCallbacks(autoHide); invalidate(); }

  Row add(String icon, String label, VanillaView.Val val, Runnable run) {
    Row w = new Row(); w.icon = icon; w.label = label; w.val = val; w.run = run; rows.add(w); return w;
  }
  void refresh() { for (Row w : rows) if (w.val != null) try { w.v = w.val.get(); } catch (Exception e) { w.v = ""; } }

  void build() {
    final Context c = getContext(); rows.clear(); final int g = ++gen;
    if (mode == SETTINGS) {
      Row vr = add("vol", "Volume", () -> am.isStreamMute(AudioManager.STREAM_MUSIC) ? "Muted" : Math.round(frac() * 100) + "%",
        () -> { am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0); vol.set(frac()); });
      vr.slider = true;

      Row st = add("palette", "Style", () -> Style.name(Style.current(c)), () -> {
        int next = (Style.current(c) + 1) % Style.COUNT;
        Style.set(c, next); colors(); VanillaView.notifyPrefs(); Sfx.play(Sfx.SELECT);
      });
      st.badge = true;

      Row ad = add("shield", "Ad blocker", () -> Sys.canWrite(c) ? Sys.dnsName(c) : "Run installer", () -> {
        if (!Sys.canWrite(c)) return;
        String cur = Sys.dnsHost(c); int i = 0;
        for (int k = 0; k < Sys.DNS.length; k++) if (Sys.DNS[k][1].equals(cur)) i = k;
        Sys.setDns(c, Sys.DNS[(i + 1) % Sys.DNS.length][1]);
      });
      ad.badge = true;

      if (style == Style.VANILLA) {
        Row ap = add(dark ? "sun" : "moon", "Appearance", () -> Prefs.b(c, "dark", false) ? "Dark" : "Light", () -> {
          Prefs.put(c, "dark", !Prefs.b(c, "dark", false)); colors(); VanillaView.notifyPrefs();
        });
        ap.badge = true;
      }

      Row sl = add("moon", "Sleep timer", () -> HomeService.sleepAt == 0 ? "Off" : ((HomeService.sleepAt - SystemClock.uptimeMillis()) / 60000 + 1) + " min", () -> svc.cycleSleep());
      sl.badge = true;

      add("power", "Sleep now", null, () -> { close(); h.postDelayed(() -> svc.sleep(), 400); });
      add("tv", "Inputs", null, () -> show(INPUTS, true)).nav = true;
      add("grid", "Recent apps", null, () -> show(RECENTS, true)).nav = true;
      add("wifi", "Network", () -> Sys.ip(c), () -> { close(); svc.open("page:Network"); }).nav = true;
      add("bt", "Bluetooth", null, () -> { close(); svc.open("page:Bluetooth"); }).nav = true;
      add("gear", "Picture & sound", null, () -> { close(); if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); }).nav = true;
      add("gear", "Fire TV menu", null, () -> { HomeService.passSettingsUntil = SystemClock.uptimeMillis() + 8000; notice = "Press Settings again for the Fire TV menu"; show(NOTICE); });
      add("home", "All Settings", null, () -> { close(); svc.open("settings"); }).nav = true;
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
    else if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) Sfx.play((k == KeyEvent.KEYCODE_DPAD_UP ? idx > 0 : idx < n - 1) ? Sfx.TICK : Sfx.BUMP, .85f);
    else if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) Sfx.play(Sfx.TICK, .65f);
    else Sfx.play(Sfx.SELECT);
    switch (k) {
      case KeyEvent.KEYCODE_DPAD_UP: if (idx > 0) idx--; break;
      case KeyEvent.KEYCODE_DPAD_DOWN: if (idx < n - 1) idx++; break;
      case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_DPAD_RIGHT:
        if (n > 0 && rows.get(idx).slider) {
          am.adjustStreamVolume(AudioManager.STREAM_MUSIC, k == KeyEvent.KEYCODE_DPAD_RIGHT ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
          vol.set(frac());
        } else if (k == KeyEvent.KEYCODE_DPAD_LEFT && sub) { show(SETTINGS); return; }
        break;
      case KeyEvent.KEYCODE_BACK: case KeyEvent.KEYCODE_ESCAPE: if (sub) show(SETTINGS); else close(); return;
      case KeyEvent.KEYCODE_MENU: close(); return;
      default: if (n > 0 && rows.get(idx).run != null) rows.get(idx).run.run();
    }
    if (mode == 0 || closing) return;
    hi.set(idx);
    boolean bento = style == Style.APPLE_TV && mode == SETTINGS;
    sc.set(Math.max(0, Math.min(Math.max(0, rows.size() - (bento ? 7 : 8)), idx - (bento ? 4 : 5))) * (bento ? 84f : 88f));
    refresh(); invalidate();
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

  void surface(Canvas c, RectF b, float rad, float a) {
    if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(56, 0, 22, mul(dark ? 0xAA000000 : 0x440D1B2A, a));
    pF.setColor(mul(cPanel, a)); c.drawRoundRect(b, rad, rad, pF); pF.clearShadowLayer();
    if (style == Style.WII) {
      // Subtle Wii horizontal pinstripe inside the drawer
      c.save(); Path clip = new Path(); clip.addRoundRect(b, rad, rad, Path.Direction.CW); c.clipPath(clip);
      pF.setColor(mul(0x127890A8, a));
      for (float y = b.top; y < b.bottom; y += 8) c.drawRect(b.left, y, b.right, y + 3, pF);
      c.restore();
    } else if (style != Style.NOIR) {
      pG.setShader(grain); pG.setAlpha((int) (255 * a)); c.drawRoundRect(b, rad, rad, pG);
      unit(sheen, b); pG.setShader(sheen); pG.setAlpha((int) (255 * a * (dark ? .42f : .95f))); c.drawRoundRect(b, rad, rad, pG);
    }
    if (style == Style.WII || style == Style.NOIR || style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) {
      pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(style == Style.WII ? 3f : 1.8f);
      pF.setColor(mul(cBorder, a)); c.drawRoundRect(b, rad, rad, pF); pF.setStyle(Paint.Style.FILL);
    } else {
      unit(rim, b); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(2);
      pG.setAlpha((int) (255 * a * (dark ? .55f : 1))); c.drawRoundRect(b, rad, rad, pG);
      pG.setStyle(Paint.Style.FILL); pG.setShader(null);
    }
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
    if (style == Style.APPLE_TV && mode == SETTINGS) { drawAppleTvBento(c); return; }
    float p = in.x, a = cl(p);
    pF.setShader(scrim); pF.setAlpha((int) (255 * a)); c.drawRect(0, 0, 1920, 1080, pF); pF.setShader(null);
    float w = 600 * (.92f + .08f * p), hh = 1020 * (.88f + .12f * p), cx = 1588 + (1 - p) * 180;
    r.set(cx - w / 2, 540 - hh / 2, cx + w / 2, 540 + hh / 2);
    float rad = (style == Style.NOIR ? 20 : style == Style.WII ? 38 : 42) + (1 - a) * 40;
    surface(c, r, rad, a);

    A = cl((p - .3f) / .7f) * cl(cf.x);
    float L = r.left + 40, R = r.right - 40, ox = (1 - cl(cf.x)) * 28;
    String title = mode == SETTINGS ? "Control Center" : mode == RECENTS ? "Recent Apps" : "Inputs";
    text(c, title, L + ox, r.top + 84, 44, tBold, cFg, 0, -.03f);

    // Style badge chip top-right of drawer header
    String stLab = Style.name(style).toUpperCase(Locale.US);
    pT.setTypeface(tMono); pT.setTextSize(13); pT.setLetterSpacing(.14f);
    float sw = pT.measureText(stLab) + 28;
    q.set(R - sw, r.top + 52, R, r.top + 84);
    pF.setColor(mul(cAccent, style == Style.VANILLA ? .12f : .20f));
    c.drawRoundRect(q, 16, 16, pF);
    text(c, stLab, q.centerX(), q.centerY() + 5, 13, tMono, style == Style.VANILLA ? cDim : cAccent, 1, .14f);

    // Subheader status strip (clock + date + DNS status dot)
    Date d = new Date();
    String clk = new SimpleDateFormat(Prefs.b(getContext(), "h24", true) ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
    String dtStr = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(d).toUpperCase(Locale.US);
    text(c, clk + "   ·   " + dtStr, L + 2 + ox, r.top + 124, 15, tMono, cDim, 0, .14f);
    String dns = Sys.dnsName(getContext());
    if (dns != null && !dns.isEmpty() && !"Off".equals(dns)) {
      float dw = text(c, dns.toUpperCase(Locale.US), R, r.top + 124, 14, tMono, cDim, 2, .12f);
      pF.setColor(mul(style == Style.NOIR ? 0xFFF5A623 : 0xFF34D399, 1));
      c.drawCircle(R - dw - 14, r.top + 119, 4.5f, pF);
    }

    // Crisp hairline divider
    pF.setColor(mul(cFg, .09f));
    c.drawRect(L, r.top + 144, R, r.top + 145.5f, pF);

    float top = r.top + 162, bot = r.bottom - 76, y0 = r.top + 166 - sc.x;
    float pitch = 88, rowH = 76, cardRad = style == Style.NOIR ? 14 : style == Style.WII ? 28 : 22;
    c.save(); c.clipRect(r.left, top, r.right, bot);

    // Subtle resting cards
    for (int i = 0; i < rows.size(); i++) {
      float y = y0 + i * pitch; if (y > bot || y + rowH < top) continue;
      q.set(L - 12, y, R + 12, y + rowH);
      pF.setColor(mul(cCard, 1)); c.drawRoundRect(q, cardRad, cardRad, pF);
      pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(cFg, .06f));
      c.drawRoundRect(q, cardRad, cardRad, pF); pF.setStyle(Paint.Style.FILL);
    }

    // Active focus pill with spring glide
    if (!rows.isEmpty()) {
      float fy = y0 + hi.x * pitch;
      q.set(L - 12, fy, R + 12, fy + rowH);
      if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(26, 0, 8, mul(cAccent, style == Style.VANILLA ? .22f : .45f));
      pF.setColor(mul(cAccent, 1)); c.drawRoundRect(q, cardRad, cardRad, pF);
      pF.clearShadowLayer();
    }

    // Row content
    for (int i = 0; i < rows.size(); i++) {
      float y = y0 + i * pitch; if (y > bot || y + rowH < top) continue;
      Row rw = rows.get(i);
      boolean inv = Math.abs(hi.x - i) < .48f;
      int col = inv ? cAccentText : cFg;
      int subCol = inv ? cAccentText : cDim;
      float cy = y + rowH / 2f, tx = L + 14 + ox + (inv ? 4 : 0);

      if (rw.thumb != null) {
        if (rw.sh == null) rw.sh = new BitmapShader(rw.thumb, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        q.set(L + 4 + ox, y + 10, L + 104 + ox, y + 66);
        m.setScale(q.width() / rw.thumb.getWidth(), q.height() / rw.thumb.getHeight()); m.postTranslate(q.left, q.top);
        rw.sh.setLocalMatrix(m); pG.setShader(rw.sh); pG.setAlpha((int) (255 * A));
        c.drawRoundRect(q, 10, 10, pG); pG.setShader(null);
        tx = L + 120 + ox;
      } else if (rw.icon != null) {
        // Subtle icon medallion
        pF.setColor(mul(col, inv ? .16f : .08f));
        c.drawCircle(L + 28 + ox, cy, 21, pF);
        Gfx.icon(c, rw.icon, L + 28 + ox, cy, 24, mul(col, 1), pI);
        tx = L + 66 + ox;
      }

      if (rw.slider) {
        text(c, rw.label, tx, y + 32, 24, tMed, col, 0, 0);
        text(c, rw.v.toUpperCase(Locale.US), R - 8, y + 30, 17, tMono, subCol, 2, .1f);
        float x1 = tx, x2 = R - 8, yy = y + 54, fx = x1 + (x2 - x1) * cl(vol.x);
        pF.setStrokeCap(Paint.Cap.ROUND); pF.setStrokeWidth(7);
        pF.setColor(mul(col, .24f)); c.drawLine(x1, yy, x2, yy, pF);
        pF.setColor(mul(col, 1)); c.drawLine(x1, yy, fx, yy, pF);
        c.drawCircle(fx, yy, 8.5f, pF);
      } else {
        float maxW = rw.v.length() > 0 ? 250 : (R - 36 - tx);
        text(c, fit(rw.label, maxW, 25, tMed), tx, cy + 9, 25, tMed, col, 0, 0);
        float rx = rw.nav ? R - 34 : R - 8;
        if (rw.v.length() > 0) {
          String vv = rw.v.toUpperCase(Locale.US);
          if (rw.badge) {
            pT.setTypeface(tMono); pT.setTextSize(15); pT.setLetterSpacing(.1f);
            float bw = pT.measureText(vv) + 26;
            q.set(rx - bw, cy - 17, rx, cy + 17);
            pF.setColor(mul(col, inv ? .18f : .09f));
            c.drawRoundRect(q, 17, 17, pF);
            text(c, vv, q.centerX(), cy + 5, 15, tMono, inv ? cAccentText : cFg, 1, .1f);
          } else {
            text(c, vv, rx, cy + 6, 16, tMono, subCol, 2, .1f);
          }
        }
        if (rw.nav) Gfx.icon(c, ">", R - 14, cy, 20, mul(subCol, inv ? .9f : .65f), pI);
      }
    }
    c.restore();

    // Footer keycap legend
    pF.setColor(mul(cFg, .09f));
    c.drawRect(L, r.bottom - 62, R, r.bottom - 60.5f, pF);
    text(c, mode == SETTINGS ? "OK  SELECT    ·    ◄►  VOLUME    ·    BACK  CLOSE" : "OK  SELECT    ·    BACK  RETURN",
      r.centerX(), r.bottom - 26, 13, tMono, cDim, 1, .14f);
  }

  /** Authentic Apple TV (tvOS) Bento Control Center card + top-right status pill (Image 1!). */
  void drawAppleTvBento(Canvas c) {
    float p = in.x, a = cl(p);
    pF.setShader(scrim); pF.setAlpha((int) (255 * a)); c.drawRect(0, 0, 1920, 1080, pF); pF.setShader(null);
    float ox = (1 - p) * 140;

    // 1. Top-right tvOS Status Pill (9:41 AM · Wi-Fi · Shield · CC)
    r.set(1450 + ox, 36, 1868 + ox, 98);
    surface(c, r, 31, a);
    A = cl((p - .25f) / .75f);
    Date d = new Date();
    String clk = new SimpleDateFormat(Prefs.b(getContext(), "h24", true) ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
    text(c, clk, r.left + 26, r.centerY() + 8, 24, tMed, cFg, 0, -.01f);
    Gfx.icon(c, "wifi", r.right - 148, r.centerY(), 22, mul(0xFF38B6FF, 1), pI);
    String dns = Sys.dnsName(getContext());
    Gfx.icon(c, "shield", r.right - 102, r.centerY(), 21, mul((dns != null && !"Off".equals(dns)) ? 0xFF34D399 : cDim, 1), pI);
    pF.setColor(mul(0xFFFFFFFF, .92f)); c.drawCircle(r.right - 46, r.centerY(), 20, pF);
    Gfx.icon(c, "cc", r.right - 46, r.centerY(), 19, mul(0xFF14171F, 1), pI);

    // 2. Main Frosted Bento Control Center Container
    r.set(1292 + ox, 118, 1868 + ox, 1028);
    surface(c, r, 38, a);

    // Header sub-strip inside Bento
    float L = r.left + 32, Rr = r.right - 32;
    text(c, "Control Center", L + 6, r.top + 64, 34, tBold, cFg, 0, -.025f);
    text(c, new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(d).toUpperCase(Locale.US), Rr - 6, r.top + 60, 14, tMono, cDim, 2, .14f);

    // Bento Top Quick-Status Strip (3 visual status chips: Wi-Fi, Ad Blocker, Sleep)
    float chipY = r.top + 88, chipH = 104, chipW = (Rr - L - 24) / 3f;
    String[][] chips = {
      {"wifi", "Wi-Fi", Sys.ip(getContext()), "0xFF0A84FF"},
      {"shield", "Shield", dns != null ? dns : "Off", "0xFF30D158"},
      {"palette", "Style", Style.name(style), "0xFFBF5AF2"}
    };
    int[] chipCols = {0xFF0A84FF, 0xFF30D158, 0xFFBF5AF2};
    for (int i = 0; i < 3; i++) {
      float cx = L + i * (chipW + 12);
      q.set(cx, chipY, cx + chipW, chipY + chipH);
      pF.setColor(mul(0x22FFFFFF, 1)); c.drawRoundRect(q, 24, 24, pF);
      pF.setColor(mul(chipCols[i], .95f)); c.drawCircle(cx + 34, chipY + 34, 18, pF);
      Gfx.icon(c, chips[i][0], cx + 34, chipY + 34, 18, mul(0xFFFFFFFF, 1), pI);
      text(c, chips[i][1], cx + 62, chipY + 41, 18, tBold, cFg, 0, 0);
      text(c, fit(chips[i][2], chipW - 28, 14, tMono), cx + 18, chipY + 84, 14, tMono, cDim, 0, .06f);
    }

    // Interactive tvOS Bento rows below status strip
    float top = chipY + chipH + 18, bot = r.bottom - 62, y0 = top - sc.x;
    float pitch = 84, rowH = 72;
    c.save(); c.clipRect(r.left, top, r.right, bot);
    for (int i = 0; i < rows.size(); i++) {
      float y = y0 + i * pitch; if (y > bot || y + rowH < top) continue;
      q.set(L, y, Rr, y + rowH);
      pF.setColor(mul(0x1EFFFFFF, 1)); c.drawRoundRect(q, 22, 22, pF);
    }
    if (!rows.isEmpty()) {
      float fy = y0 + hi.x * pitch;
      q.set(L, fy, Rr, fy + rowH);
      if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(24, 0, 10, mul(0x66000000, 1));
      pF.setColor(mul(0xFFF6F8FC, 1)); c.drawRoundRect(q, 22, 22, pF); pF.clearShadowLayer();
    }
    for (int i = 0; i < rows.size(); i++) {
      float y = y0 + i * pitch; if (y > bot || y + rowH < top) continue;
      Row rw = rows.get(i);
      boolean inv = Math.abs(hi.x - i) < .48f;
      int col = inv ? 0xFF14171F : cFg;
      int subCol = inv ? 0xFF475062 : cDim;
      float cy = y + rowH / 2f, tx = L + 64;
      if (rw.icon != null) {
        pF.setColor(mul(inv ? 0xFF0A84FF : 0xFFFFFFFF, inv ? .16f : .12f));
        c.drawCircle(L + 34, cy, 20, pF);
        Gfx.icon(c, rw.icon, L + 34, cy, 21, mul(inv ? 0xFF0A84FF : 0xFFFFFFFF, 1), pI);
      }
      if (rw.slider) {
        text(c, rw.label, tx, y + 30, 23, tMed, col, 0, 0);
        text(c, rw.v.toUpperCase(Locale.US), Rr - 18, y + 28, 16, tMono, subCol, 2, .1f);
        float x1 = tx, x2 = Rr - 18, yy = y + 52, fx = x1 + (x2 - x1) * cl(vol.x);
        pF.setStrokeCap(Paint.Cap.ROUND); pF.setStrokeWidth(7);
        pF.setColor(mul(col, .20f)); c.drawLine(x1, yy, x2, yy, pF);
        pF.setColor(mul(inv ? 0xFF0A84FF : 0xFFFFFFFF, 1)); c.drawLine(x1, yy, fx, yy, pF);
        c.drawCircle(fx, yy, 8, pF);
      } else {
        text(c, fit(rw.label, rw.v.length() > 0 ? 250 : Rr - 44 - tx, 23, tMed), tx, cy + 8, 23, tMed, col, 0, 0);
        if (rw.v.length() > 0) text(c, rw.v.toUpperCase(Locale.US), rw.nav ? Rr - 40 : Rr - 18, cy + 6, 15, tMono, subCol, 2, .08f);
        if (rw.nav) Gfx.icon(c, ">", Rr - 22, cy, 18, mul(subCol, .8f), pI);
      }
    }
    c.restore();
    text(c, "OK  SELECT    ·    ◄►  VOLUME    ·    BACK  CLOSE", r.centerX(), r.bottom - 24, 13, tMono, cDim, 1, .14f);
  }

  void drawPill(Canvas c) {
    if (mode == VOICE) { drawVoice(c); return; }
    float p = in.x, a = cl(p);
    if (mode == VOLUME) {
      r.set(1420, 38 - (1 - p) * 64, 1882, 122 - (1 - p) * 64);
      surface(c, r, 42, a); A = a;
      boolean mu = am.isStreamMute(AudioManager.STREAM_MUSIC); float yy = r.centerY();
      pF.setColor(mul(cAccent, style == Style.VANILLA ? .12f : .22f));
      c.drawCircle(r.left + 46, yy, 24, pF);
      Gfx.icon(c, mu ? "mute" : "vol", r.left + 46, yy, 26, mul(style == Style.VANILLA ? cFg : cAccent, 1), pI);
      float x1 = r.left + 92, x2 = r.right - 108, fx = x1 + (x2 - x1) * cl(vol.x);
      pF.setStrokeCap(Paint.Cap.ROUND); pF.setStrokeWidth(8);
      pF.setColor(mul(cFg, .18f)); c.drawLine(x1, yy, x2, yy, pF);
      pF.setColor(mul(style == Style.VANILLA ? cFg : cAccent, 1)); c.drawLine(x1, yy, fx, yy, pF);
      c.drawCircle(fx, yy, 9.5f, pF);
      text(c, mu ? "MUTE" : String.valueOf(Math.round(frac() * 100)), r.right - 34, yy + 9, 25, tBold, cFg, 2, 0);
    } else {
      pT.setTypeface(tMed); pT.setTextSize(25); pT.setLetterSpacing(0); float w = pT.measureText(notice) + 96;
      r.set(960 - w / 2, 948 + (1 - p) * 54, 960 + w / 2, 1028 + (1 - p) * 54);
      surface(c, r, 40, a); A = a;
      text(c, notice, 960, r.centerY() + 9, 25, tMed, cFg, 1, 0);
    }
  }
}
