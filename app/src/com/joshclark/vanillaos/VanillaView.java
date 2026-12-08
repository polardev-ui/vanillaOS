package com.joshclark.vanillaos;
import android.app.ActivityManager;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.bluetooth.*;
import android.net.wifi.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** The whole vanillaOS shell: one hardware-accelerated view, spring physics, liquid-glass rendering. */
public class VanillaView extends View {
  interface Val { String get(); }
  static final class Opt { String icon, label; Val val; Runnable run; boolean nav, hdr; Opt(String i, String l, Val v, Runnable r) { icon = i; label = l; val = v; run = r; } }
  static final class Row { String title; ArrayList<Item> items = new ArrayList<>(); int col; Spring sx = new Spring(0, 170, 24, .3f); HashMap<Item, Spring> sc = new HashMap<>(); Row(String t) { title = t; } }
  static final String[] TABS = {"Home", "Apps", "Search", "Settings"}; static final int T_SEARCH = 2, T_SET = 3, NT = 4;
  final MainActivity act; final Handler ui = new Handler(Looper.getMainLooper());
  final ArrayList<Spring> springs = new ArrayList<>();
  final Paint pB = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG), pF = new Paint(Paint.ANTI_ALIAS_FLAG), pT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG), pG = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG), pI = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Matrix wallM = new Matrix(), snapM = new Matrix(), tm = new Matrix(); final RectF r1 = new RectF(), r2 = new RectF(), ovFrom = new RectF(), ovTo = new RectF(), lFrom = new RectF();
  final Typeface tBold, tMed, tReg, tLight, tMono = Typeface.MONOSPACE;
  final LinearGradient sheen, rim, glare; final ColorMatrixColorFilter gray; final ColorMatrix cm = new ColorMatrix();
  float S = 1, A = 1, dt; long last; boolean anim, dark, mono, reduced, h24; String wallStyle;
  int cBg, cFg, cDim, cTile, cTint;
  Bitmap wall, wallBlur, snap; BitmapShader wallSh, snapSh;
  ArrayList<Item> apps = new ArrayList<>(), shown = new ArrayList<>(), inputs = new ArrayList<>();
  ArrayList<Row> rows = new ArrayList<>(); boolean loading = true; int gen;
  final HashMap<Item, Spring> gridSc = new HashMap<>();
  int tab, zone = 1, bar, hRow, aIdx, sIdx, overlay, ovIdx; String page = "Settings"; final ArrayList<String> pages = new ArrayList<>();
  final ArrayList<Opt> sOpts = new ArrayList<>(), ovOpts = new ArrayList<>(); Item ovItem, hero, heroOld, launchItem;
  final float[] tabX = new float[NT], tabW = new float[NT]; float capL, capR;
  final Spring hY = sp(0), aY = sp(0), sHi = sp(0), sY = sp(0), wx = sp(0), wy = sp(0), ovHi = new Spring(0, 260, 26, .002f),
    lensX = new Spring(0, 240, 22, .2f), lensW = new Spring(0, 240, 22, .2f), barV = new Spring(1, 200, 28, .002f), fade = new Spring(1, 140, 24, .002f),
    heroF = new Spring(1, 110, 22, .002f), launch = new Spring(0, 160, 24, .002f), ovP = new Spring(0, 230, 26, .002f), toastA = new Spring(0, 200, 26, .002f);
  String toast = ""; boolean closing;
  final Runnable tick = new Runnable() { public void run() { invalidate(); ui.postDelayed(this, 60000 - System.currentTimeMillis() % 60000 + 30); } };
  final Runnable reloadR = new Runnable() { public void run() { reload(); } };
  final Runnable toastOff = new Runnable() { public void run() { toastA.set(0); kick(); } };

  Spring sp(float v) { Spring s = new Spring(v, 170, 23, .3f); springs.add(s); return s; }
  public VanillaView(MainActivity a) {
    super(a); act = a;
    for (Spring s : new Spring[]{lensX, lensW, barV, fade, heroF, launch, ovP, toastA, ovHi, sweep, tilt}) springs.add(s);
    if (Build.VERSION.SDK_INT >= 28) { tBold = Typeface.create(Typeface.DEFAULT, 800, false); tMed = Typeface.create(Typeface.DEFAULT, 500, false); tReg = Typeface.create(Typeface.DEFAULT, 400, false); tLight = Typeface.create(Typeface.DEFAULT, 300, false); }
    else { tBold = Typeface.create("sans-serif", Typeface.BOLD); tMed = Typeface.create("sans-serif-medium", Typeface.NORMAL); tReg = Typeface.create("sans-serif", Typeface.NORMAL); tLight = Typeface.create("sans-serif-light", Typeface.NORMAL); }
    sheen = new LinearGradient(0, 0, 0, 1, new int[]{0x73FFFFFF, 0x00FFFFFF}, new float[]{0, .55f}, Shader.TileMode.CLAMP);
    rim = new LinearGradient(0, 0, 1, 1, new int[]{0xF2FFFFFF, 0x26FFFFFF, 0x99FFFFFF}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP);
    glare = new LinearGradient(0, 0, 1, 1, new int[]{0x80FFFFFF, 0x00FFFFFF}, new float[]{0, .55f}, Shader.TileMode.CLAMP);
    cm.setSaturation(0); gray = new ColorMatrixColorFilter(cm);
    loadPrefs(); layoutBar(); reload(); live = this; Sfx.init(a); registerRx(a);
    if (!Prefs.b(a, "ssinit", false) && Sys.canWrite(a)) { Sys.setAmbient(a, true); Prefs.put(a, "ssinit", true); }
    if (!introShown && Prefs.b(a, "intro", true) && SystemClock.elapsedRealtime() < 600000) playIntro(); introShown = true;
  }
  Context ctx() { return getContext(); }
  void loadPrefs() {
    Context c = ctx(); dark = Prefs.b(c, "dark", false); mono = Prefs.b(c, "mono", true); reduced = Prefs.b(c, "reduced", false); h24 = Prefs.b(c, "h24", true); wallStyle = Prefs.s(c, "wall", "soft");
    cBg = dark ? 0xFF070707 : 0xFFF2F2F2; cFg = dark ? 0xFFF5F5F5 : 0xFF0A0A0A; cDim = dark ? 0xFF8C8C8C : 0xFF6E6E6E; cTile = dark ? 0xFF171717 : 0xFFFFFFFF; cTint = dark ? 0x17FFFFFF : 0x8CFFFFFF;
    wall = null;
  }
  @Override protected void onSizeChanged(int w, int h, int ow, int oh) { S = w / 1920f; }
  void makeWall() {
    wall = Gfx.wallpaper(1000, 580, dark, wallStyle); wallBlur = Gfx.blur(wall, 125, 72, 3, 3, false);
    wallSh = new BitmapShader(wallBlur, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
  }
  // ---------- data ----------
  void reloadSoon() { ui.removeCallbacks(reloadR); ui.postDelayed(reloadR, 700); }
  void reload() {
    final int g = ++gen; final Context c = ctx().getApplicationContext();
    new Thread(new Runnable() { public void run() {
      final ArrayList<Item> a = Sys.apps(c), in = Sys.inputs(c); final HashMap<String, Long> u = Sys.usage(c);
      ui.post(new Runnable() { public void run() { if (g != gen) return; apps = a; inputs = in; used = u; loading = false; rebuild(); } });
    } }).start();
  }
  Item byPkg(String p) { for (Item i : apps) if (i.pkg.equals(p)) return i; return null; }
  void rebuild() {
    Item keep = focusItem(); String keepRow = rows.isEmpty() ? "" : rows.get(Math.min(hRow, rows.size() - 1)).title;
    Context c = ctx(); ArrayList<String> order = Prefs.list(c, "order"), hidden = Prefs.list(c, "hidden");
    ArrayList<Item> o = new ArrayList<>(); for (String p : order) { Item i = byPkg(p); if (i != null) o.add(i); }
    for (Item i : apps) if (!o.contains(i)) o.add(i);
    shown = new ArrayList<>(); for (Item i : o) if (!hidden.contains(i.pkg)) shown.add(i);
    if (!Prefs.b(c, "favinit", false) && !apps.isEmpty()) {
      ArrayList<String> f = new ArrayList<>(); for (String p : Sys.FAVS) if (byPkg(p) != null && f.size() < 8) f.add(p);
      for (Item i : shown) if (f.size() < 5 && !f.contains(i.pkg)) f.add(i.pkg);
      Prefs.putList(c, "fav", f); Prefs.put(c, "favinit", true);
    }
    HashMap<String, Integer> cols = new HashMap<>(); for (Row r : rows) cols.put(r.title, r.col);
    rows = new ArrayList<>();
    Row fv = new Row("Favorites"); for (String p : Prefs.list(c, "fav")) { Item i = byPkg(p); if (i != null && shown.contains(i)) fv.items.add(i); } if (!fv.items.isEmpty()) rows.add(fv);
    Row rc = new Row("Recent"); ArrayList<Item> byUse = new ArrayList<>(); for (Item i : shown) if (used.containsKey(i.pkg) && !(i.sys && i.banner == null)) byUse.add(i);
    Collections.sort(byUse, new Comparator<Item>() { public int compare(Item x, Item y) { return Long.compare(used.get(y.pkg), used.get(x.pkg)); } });
    for (Item i : byUse) if (rc.items.size() < 10) rc.items.add(i);
    if (rc.items.isEmpty()) for (String p : Prefs.list(c, "recent")) { Item i = byPkg(p); if (i != null && shown.contains(i)) rc.items.add(i); }
    if (!rc.items.isEmpty()) rows.add(rc);
    if (!inputs.isEmpty()) { Row r = new Row("Inputs"); r.items.addAll(inputs); rows.add(r); }
    Row all = new Row("All apps"); all.items.addAll(shown); if (!all.items.isEmpty()) rows.add(all);
    for (Row r : rows) { Integer cc = cols.get(r.title); r.col = cc == null ? 0 : Math.min(cc, r.items.size() - 1); }
    if (keep != null) { int best = -1; for (int i = 0; i < rows.size(); i++) { int j = rows.get(i).items.indexOf(keep); if (j >= 0 && (best < 0 || rows.get(i).title.equals(keepRow))) { best = i; rows.get(i).col = j; } } if (best >= 0) hRow = best; int ai = shown.indexOf(keep); if (ai >= 0) aIdx = ai; }
    hRow = Math.max(0, Math.min(hRow, rows.size() - 1)); aIdx = Math.max(0, Math.min(aIdx, shown.size() - 1));
    if (tab == T_SET) buildSettings();
    search(); kick();
  }
  void listToggle(String key, String pkg, boolean front) {
    ArrayList<String> l = Prefs.list(ctx(), key); boolean had = l.remove(pkg);
    if (front) l.add(0, pkg); else if (!had) l.add(pkg);
    while (l.size() > 12 && "recent".equals(key)) l.remove(l.size() - 1);
    Prefs.putList(ctx(), key, l);
  }
  // ---------- lifecycle ----------
  void resumed() { refreshUsage(); launch.snap(0); ui.removeCallbacks(tick); ui.post(tick); if (tab == T_SET) buildSettings(); kick(); }
  void paused() { ui.removeCallbacks(tick); }
  void goHome() { if (overlay != 0) { overlay = 0; snap = null; } setTab(0); zone = 1; hRow = 0; for (Row r : rows) r.col = 0; focusChanged(); kick(); }
  void kick() { invalidate(); }
  void say(String s) { toast = s; toastA.set(1); ui.removeCallbacks(toastOff); ui.postDelayed(toastOff, 2400); kick(); }
  // ---------- focus ----------
  Item focusItem() {
    if (tab == 0 && !rows.isEmpty()) { Row r = rows.get(hRow); return r.items.isEmpty() ? null : r.items.get(Math.min(r.col, r.items.size() - 1)); }
    if (tab == 1 && !shown.isEmpty()) return shown.get(aIdx);
    if (tab == T_SEARCH && qZone == 1 && !results.isEmpty()) return results.get(Math.min(qIdx, results.size() - 1));
    return null;
  }
  void focusChanged() {
    int lt = zone == 0 && bar < NT ? bar : tab; lensX.set(tabX[lt] + tabW[lt] / 2); lensW.set(tabW[lt] - 12);
    if (lensW.x == 0) { lensX.snap(lensX.target); lensW.snap(lensW.target); }
    float fx = 960, fy = 540;
    if (tab == 0) {
      hY.set(hRow * 300);
      for (Row r : rows) r.sx.set(Math.max(0, (r.col - 4) * 360));
      Item it = focusItem(); if (it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
      if (!rows.isEmpty()) { Row r = rows.get(hRow); fx = 240 + r.col * 360 - r.sx.target; fy = 690; }
    } else if (tab == 1) { int row = aIdx / 5; aY.set(row == 0 ? 0 : row * 270 - 100); fx = 240 + (aIdx % 5) * 360; fy = 410 + row * 270 - aY.target; }
    else if (tab == T_SEARCH) { int row = qIdx / 5; qY.set(qZone == 0 || row == 0 ? 0 : row * 270 - 100); fx = qZone == 0 ? 500 : 240 + (qIdx % 5) * 360; fy = qZone == 0 ? 206 : 420 + row * 270 - qY.target; }
    else { sHi.set(sIdx * 88); sY.set(Math.max(0, sIdx * 88 - 528)); fx = 1350; fy = 350 + sIdx * 88 - sY.target; }
    if (zone == 0) fy = 75;
    barV.set(zone == 0 || tab == T_SET || tab == T_SEARCH || (tab == 1 && aIdx < 5) || tab == 0 ? 1 : 0);
    wx.set(-(fx - 960) * .025f); wy.set(-(fy - 540) * .025f);
    Item fi = zone == 1 ? focusItem() : null; if (fi != lastFocus) { lastFocus = fi; sweep.snap(0); sweep.set(1); }
    kick();
  }
  void setTab(int t) { if (t != tab) { tab = t; fade.snap(0); fade.set(1); if (t == T_SET) { pages.clear(); page = "Settings"; sIdx = 0; buildSettings(); } } }
  // ---------- keys ----------
  /** Wraps navigation with sound: tick on move, bump at an edge, tap on select, sweep on open/close. */
  boolean key(int k, KeyEvent e) {
    int before = sig(), ov = overlay; boolean r = key0(k, e); if (!r) return false;
    boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
    if (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B) Sfx.play(ov != 0 ? Sfx.CLOSE : Sfx.BACK);
    else if (ok) Sfx.play(Sfx.SELECT);
    else if (k == KeyEvent.KEYCODE_MENU) Sfx.play(overlay != 0 ? Sfx.OPEN : Sfx.CLOSE);
    else { boolean moved = sig() != before; Sfx.play(moved ? Sfx.TICK : Sfx.BUMP, moved ? .9f : .5f);
      if (moved && zone == 1 && overlay == 0 && tab < 2 && (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT)) tilt.v += (k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1) * 9f; }
    return true;
  }
  int sig() { return Objects.hash(qIdx, qZone, tab, zone, bar, hRow, rows.isEmpty() ? 0 : rows.get(Math.min(hRow, rows.size() - 1)).col, aIdx, sIdx, overlay, ovIdx, kbR, kbC, page); }
  boolean key0(int k, KeyEvent e) {
    boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
    boolean back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B, menu = k == KeyEvent.KEYCODE_MENU;
    int dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0, dy = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
    if (!(ok || back || menu || dx != 0 || dy != 0)) return false;
    if (intro) { intro = false; kick(); return true; }
    if (launch.target > 0) return true;
    if (overlay != 0) { keyOverlay(ok, back, menu, dx, dy); return true; }
    if (menu) { Item it = zone == 1 ? focusItem() : null; if (it != null && it.kind == 0) openMenu(it); else openCC(); return true; }
    if (zone == 0) {
      if (dx != 0) { bar = Math.max(0, Math.min(NT, bar + dx)); if (bar < NT) setTab(bar); }
      else if (dy > 0 || (ok && bar < NT)) zone = 1;
      else if (ok) openCC();
      else if (back && tab != 0) { setTab(0); bar = 0; }
      focusChanged(); return true;
    }
    if (back) { if (tab == T_SET && !pages.isEmpty()) { page = pages.remove(pages.size() - 1); sIdx = 0; buildSettings(); } else { zone = 0; bar = tab; } focusChanged(); return true; }
    if (tab == 0) {
      if (rows.isEmpty()) { if (dy < 0) { zone = 0; bar = 0; } focusChanged(); return true; }
      Row r = rows.get(hRow);
      if (dx != 0) r.col = Math.max(0, Math.min(r.items.size() - 1, r.col + dx));
      if (dy < 0) { if (hRow == 0) { zone = 0; bar = 0; } else hRow--; }
      if (dy > 0 && hRow < rows.size() - 1) hRow++;
      if (dy != 0 && zone == 1) { Row n = rows.get(hRow); float x = 80 + r.col * 360 - r.sx.target; n.col = Math.max(0, Math.min(n.items.size() - 1, Math.round((x - 80 + n.sx.target) / 360f))); }
      if (ok) { Row n = rows.get(hRow); open(n.items.get(n.col), 80 + n.col * 360 - n.sx.x, 600); }
    } else if (tab == 1) {
      int n = shown.size();
      if (dx != 0 && n > 0) aIdx = Math.max(0, Math.min(n - 1, aIdx + dx));
      if (dy < 0) { if (aIdx < 5) { zone = 0; bar = 1; } else aIdx -= 5; }
      if (dy > 0 && aIdx + 5 < n) aIdx += 5; else if (dy > 0 && aIdx / 5 < (n - 1) / 5) aIdx = n - 1;
      if (ok && n > 0) open(shown.get(aIdx), 80 + (aIdx % 5) * 360, 320 + (aIdx / 5) * 270 - aY.x);
    } else if (tab == T_SEARCH) {
      int n = results.size();
      if (qZone == 0) { if (dy < 0) { zone = 0; bar = T_SEARCH; } else if (dy > 0 && n > 0) { qZone = 1; qIdx = 0; } else if (ok) openSearchKb(); }
      else { if (dx != 0) qIdx = Math.max(0, Math.min(n - 1, qIdx + dx));
        if (dy < 0) { if (qIdx < 5) qZone = 0; else qIdx -= 5; }
        if (dy > 0 && qIdx + 5 < n) qIdx += 5;
        if (ok && n > 0) open(results.get(qIdx), 80 + (qIdx % 5) * 360, 330 + (qIdx / 5) * 270 - qY.x); }
    } else {
      if (dy != 0) { int j = sIdx + dy; while (j >= 0 && j < sOpts.size() && sOpts.get(j).hdr) j += dy; if (j < 0) { zone = 0; bar = T_SET; } else if (j < sOpts.size()) sIdx = j; }
      if ((ok || dx != 0) && !sOpts.isEmpty()) { Opt o = sOpts.get(sIdx); if (o.run != null && (ok || !o.nav)) o.run.run(); }
    }
    focusChanged(); return true;
  }
  void keyOverlay(boolean ok, boolean back, boolean menu, int dx, int dy) {
    if (overlay == 3) { kbNav(ok, back, menu, dx, dy); return; }
    if (back || menu) { closeOverlay(); return; }
    int n = ovOpts.size(); if (n == 0) return;
    if (dy != 0) ovIdx = Math.max(0, Math.min(n - 1, ovIdx + dy));
    Opt o = ovOpts.get(ovIdx);
    if (overlay == 1 && "Volume".equals(o.label) && dx != 0) { AudioManager am = (AudioManager) ctx().getSystemService(Context.AUDIO_SERVICE); am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dx > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0); }
    else if (ok && o.run != null) o.run.run();
    ovHi.set(ovIdx); kick();
  }
  // ---------- actions ----------
  void open(final Item it, float x, float y) {
    if (it.kind == 0) listToggle("recent", it.pkg, true);
    launchItem = it; lFrom.set(x, y, x + 320, y + 180); launch.snap(0); launch.set(1); kick();
    ui.postDelayed(new Runnable() { public void run() {
      if (!Sys.launch(act, it)) { launch.snap(0); say(it.kind == 1 ? "Couldn't switch input. Opening Fire TV Home" : "Couldn't open " + it.label); if (it.kind == 1) Sys.stockHome(act); }
      ui.postDelayed(new Runnable() { public void run() { launch.snap(0); kick(); } }, 1500);
    } }, reduced ? 0 : 170);
  }
  void makeSnap() {
    try { snap = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888); Canvas sc = new Canvas(snap); sc.scale(.25f, .25f);
      float d = dt; dt = 0; boolean an = anim; drawScene(sc); dt = d; anim = an;
      snap = Gfx.blur(snap, 480, 270, 5, 3, false); snapSh = new BitmapShader(snap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP); snapM.setScale(4, 4);
    } catch (Throwable t) { snap = null; snapSh = null; }
  }
  void showOverlay(int kind, RectF from, RectF to) { ovFrom.set(from); ovTo.set(to); makeSnap(); overlay = kind; ovIdx = 0; ovHi.snap(0); ovP.snap(0); ovP.set(1); closing = false; kick(); }
  void closeOverlay() { closing = true; ovP.set(0); kick(); }
  void openCC() {
    if (overlay != 0) return; if (HomeService.inst != null) { HomeService.inst.showPanel(Panel.SETTINGS); return; } final Context c = ctx(); ovOpts.clear();
    ovOpts.add(new Opt("moon", "Sleep", null, new Runnable() { public void run() { HomeService s = HomeService.inst; if (s == null || !s.sleep()) say("Sleep needs the vanillaOS service. Run the installer"); } }));
    ovOpts.add(new Opt("vol", "Volume", new Val() { public String get() { AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); return am.isStreamMute(AudioManager.STREAM_MUSIC) ? "Muted" : (100 * am.getStreamVolume(AudioManager.STREAM_MUSIC) / Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC))) + "%"; } },
      new Runnable() { public void run() { ((AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0); } }));
    ovOpts.add(new Opt("shield", "Ad blocker", new Val() { public String get() { return Sys.dnsName(c); } }, new Runnable() { public void run() { cycleDns(); } }));
    ovOpts.add(new Opt(dark ? "sun" : "moon", "Appearance", new Val() { public String get() { return dark ? "Dark" : "Light"; } }, new Runnable() { public void run() { setPref("dark", !dark); } }));
    for (int i = 0; i < Math.min(4, inputs.size()); i++) { final Item in = inputs.get(i); ovOpts.add(new Opt("tv", in.label, new Val() { public String get() { return in.sub; } }, new Runnable() { public void run() { closeOverlay(); open(in, 1400, 400); } })); }
    ovOpts.add(new Opt("wifi", "Network", new Val() { public String get() { return Sys.ip(c); } }, new Runnable() { public void run() { Sys.start(c, new Intent(Settings.ACTION_WIFI_SETTINGS)); } }));
    ovOpts.add(new Opt("gear", "Picture & sound", null, new Runnable() { public void run() { if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); } }));
    if (Prefs.b(c, "setcc", true)) ovOpts.add(new Opt("gear", "Fire TV quick menu", null, new Runnable() { public void run() { HomeService.passSettingsUntil = SystemClock.uptimeMillis() + 8000; closeOverlay(); say("Press the Settings button again within 8 s"); } }));
    ovOpts.add(new Opt("home", "vanillaOS settings", null, new Runnable() { public void run() { overlay = 0; snap = null; setTab(T_SET); zone = 1; bar = T_SET; focusChanged(); } }));
    r1.set(1792, 43, 1856, 107); r2.set(1356, 36, 1884, 1044); showOverlay(1, r1, r2);
  }
  void openMenu(final Item it) {
    final Context c = ctx(); ovOpts.clear(); ovItem = it; final boolean fav = Prefs.list(c, "fav").contains(it.pkg);
    ovOpts.add(new Opt(null, "Open", null, new Runnable() { public void run() { overlay = 0; snap = null; open(it, 760, 450); } }));
    ovOpts.add(new Opt(null, fav ? "Remove from Favorites" : "Add to Favorites", null, new Runnable() { public void run() { listToggle("fav", it.pkg, false); closeOverlay(); rebuild(); say(fav ? "Removed from Favorites" : "Added to Favorites"); } }));
    ovOpts.add(new Opt(null, "Move to front", null, new Runnable() { public void run() { ArrayList<String> o = new ArrayList<>(); for (Item i : shown) o.add(i.pkg); o.remove(it.pkg); o.add(0, it.pkg); Prefs.putList(c, "order", o); if (fav) { listToggle("fav", it.pkg, true); } closeOverlay(); rebuild(); } }));
    ovOpts.add(new Opt(null, "Hide", null, new Runnable() { public void run() { listToggle("hidden", it.pkg, false); closeOverlay(); rebuild(); say("Hidden. Restore it in Settings, then Apps"); } }));
    ovOpts.add(new Opt(null, "App info", null, new Runnable() { public void run() { closeOverlay(); Sys.start(c, new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + it.pkg))); } }));
    ovOpts.add(new Opt(null, "Uninstall", null, new Runnable() { public void run() { closeOverlay(); Sys.start(c, new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + it.pkg))); } }));
    float tx, ty; if (tab == 0) { Row rw = rows.get(hRow); tx = 80 + rw.col * 360 - rw.sx.x; ty = 600; } else if (tab == T_SEARCH) { tx = 80 + (qIdx % 5) * 360; ty = 330 + (qIdx / 5) * 270 - qY.x; } else { tx = 80 + (aIdx % 5) * 360; ty = 320 + (aIdx / 5) * 270 - aY.x; }
    float mh = 134 + ovOpts.size() * 80, mx = tx + 372 + 460 < 1890 ? tx + 372 : tx - 52 - 460, my = Math.max(130, Math.min(1050 - mh, ty - 60));
    r1.set(tx, ty, tx + 320, ty + 180); r2.set(mx, my, mx + 460, my + mh); showOverlay(2, r1, r2);
  }
  void cycleDns() {
    Context c = ctx(); if (!Sys.canWrite(c)) { say("Run ./scripts/vanilla.sh install to grant access"); return; }
    String cur = Sys.dnsHost(c); int i = 0; for (int k = 0; k < Sys.DNS.length; k++) if (Sys.DNS[k][1].equals(cur)) i = k;
    String[] n = Sys.DNS[(i + 1) % Sys.DNS.length]; Sys.setDns(c, n[1]); say(n[1].length() == 0 ? "Ad blocker off" : "Ad blocker on via " + n[0] + " DNS");
  }
  void setPref(String k, boolean v) { Prefs.put(ctx(), k, v); loadPrefs(); if (overlay != 0) makeSnap(); if (tab == T_SET) buildSettings(); kick(); }
  // ---------- settings ----------
  Opt add(String l, Val v, Runnable r) { Opt o = new Opt(null, l, v, r); sOpts.add(o); return o; }
  void nav(final String p) { add(p, null, new Runnable() { public void run() { pages.add(page); page = p; sIdx = 0; buildSettings(); } }).nav = true; }
  Val onoff(final String k, final boolean d) { return new Val() { public String get() { return Prefs.b(ctx(), k, d) ? "On" : "Off"; } }; }
  void toggle(String l, final String k, final boolean d) { add(l, onoff(k, d), new Runnable() { public void run() { setPref(k, !Prefs.b(ctx(), k, d)); } }); }
  Val fixed(final String s) { return new Val() { public String get() { return s; } }; }
  void buildSettings() {
    final Context c = ctx(); sOpts.clear();
    switch (page) {
      case "Appearance":
        toggle("Dark appearance", "dark", false); toggle("Monochrome tiles", "mono", true); toggle("24-hour clock", "h24", true); toggle("Reduce motion", "reduced", false); toggle("Startup animation", "intro", true);
        add("Play startup animation", null, new Runnable() { public void run() { playIntro(); } });
        add("Wallpaper", fixed(wallStyle.substring(0, 1).toUpperCase() + wallStyle.substring(1)), new Runnable() { public void run() { String n = "soft".equals(wallStyle) ? "grid" : "grid".equals(wallStyle) ? "plain" : "soft"; Prefs.put(c, "wall", n); loadPrefs(); buildSettings(); kick(); } });
        break;
      case "Privacy & Shield":
        add("Ad blocker (DNS)", new Val() { public String get() { return Sys.dnsName(c); } }, new Runnable() { public void run() { cycleDns(); } });
        add("Limit ad tracking", new Val() { public String get() { return Sys.adLimited(c) ? "On" : "Off"; } }, new Runnable() { public void run() { if (!Sys.setAdLimited(c, !Sys.adLimited(c))) say("Run the installer to grant access"); } });
        toggle("Block voice / Alexa button", "novoice", true);
        add("Automatic updates", fixed(Sys.group(c, Sys.OTA)), null); add("Alexa voice services", fixed(Sys.group(c, Sys.ALEXA)), null);
        add("Amazon telemetry", fixed(Sys.group(c, Sys.METRICS)), null); add("Secure settings access", fixed(Sys.canWrite(c) ? "Granted" : "Run installer"), null);
        break;
      case "Remote & Home":
        toggle("Home button opens vanillaOS", "ovr", true); toggle("Hold Home for Control Center", "lhcc", true); toggle("Settings key: quick settings", "setcc", true); toggle("Recents key: recent apps", "recentkey", true);
        toggle("Input key: inputs panel", "inputkey", true); toggle("Voice control (hold mic)", "voice", true); toggle("Custom volume overlay", "vhud", true);
        add("vanillaOS service", fixed(HomeService.inst != null ? "Running" : Sys.svcEnabled(c) ? "Enabled" : "Off"), null);
        add("Open classic Fire TV Home", null, new Runnable() { public void run() { Sys.stockHome(c); } });
        break;
      case "Apps":
        nav("Hidden apps");
        add("Reset favorites", null, new Runnable() { public void run() { Prefs.put(c, "favinit", false); rebuild(); say("Favorites reset"); } });
        add("Reset app order", null, new Runnable() { public void run() { Prefs.put(c, "order", ""); rebuild(); say("Order reset"); } });
        add("Clear recents", null, new Runnable() { public void run() { Prefs.put(c, "recent", ""); rebuild(); say("Recents cleared"); } });
        break;
      case "Hidden apps":
        for (final String p : Prefs.list(c, "hidden")) { Item i = byPkg(p); add(i == null ? p : i.label, fixed("Unhide"), new Runnable() { public void run() { listToggle("hidden", p, false); rebuild(); buildSettings(); } }); }
        if (sOpts.isEmpty()) add("No hidden apps", null, null);
        break;
      case "System":
        add("Fire TV settings", null, new Runnable() { public void run() { Sys.fireSettings(c); } });
        add("Network", null, new Runnable() { public void run() { Sys.start(c, new Intent(Settings.ACTION_WIFI_SETTINGS)); } });
        add("Display & sound", null, new Runnable() { public void run() { if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); } });
        add("Manage applications", null, new Runnable() { public void run() { Sys.start(c, new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)); } });
        add("Developer options", null, new Runnable() { public void run() { Sys.start(c, new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); } });
        add("Restart vanillaOS", null, new Runnable() { public void run() { act.recreate(); } });
        break;
      case "About":
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo(); ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(mi);
        StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
        add("vanillaOS", fixed("1.0 by Josh Clark"), null); add("Device", fixed(Build.MANUFACTURER + " " + Build.MODEL), null);
        add("Fire OS build", fixed("Android " + Build.VERSION.RELEASE + " / " + Build.DISPLAY), null);
        add("Memory free", fixed((mi.availMem >> 20) + " / " + (mi.totalMem >> 20) + " MB"), null);
        add("Storage free", fixed((fs.getAvailableBytes() >> 20) + " MB"), null); add("IP address", fixed(Sys.ip(c)), null);
        add("Uptime", fixed((SystemClock.elapsedRealtime() / 3600000) + " h " + (SystemClock.elapsedRealtime() / 60000 % 60) + " min"), null);
        break;
      case "Network": buildNetwork(c); break;
      case "Bluetooth": buildBluetooth(c); break;
      case "Display & sound":
        toggle("Navigation sounds", "sfx", true);
        add("Screen saver style", new Val() { public String get() { return Sys.ambientOn(c) ? "vanillaOS" : "Fire TV"; } }, new Runnable() { public void run() { if (!Sys.setAmbient(c, !Sys.ambientOn(c))) say("Run the installer to grant access"); } });
        add("Screen saver", new Val() { public String get() { return Settings.Secure.getInt(c.getContentResolver(), "screensaver_enabled", 1) == 1 ? "On" : "Off"; } }, new Runnable() { public void run() {
          try { Settings.Secure.putInt(c.getContentResolver(), "screensaver_enabled", Settings.Secure.getInt(c.getContentResolver(), "screensaver_enabled", 1) == 1 ? 0 : 1); } catch (Exception e) { say("Run the installer to grant access"); } } });
        add("Sleep after", new Val() { public String get() { return napName(Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 0)); } }, new Runnable() { public void run() { cycleNap(c); } });
        add("Picture settings (TV)", null, new Runnable() { public void run() { if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); } });
        add("Sound settings (TV)", null, new Runnable() { public void run() { if (!Sys.start(c, new Intent(Settings.ACTION_SOUND_SETTINGS))) Sys.fireSettings(c); } });
        break;
      default: for (String p : new String[]{"Network", "Bluetooth", "Display & sound", "Appearance", "Privacy & Shield", "Remote & Home", "Apps", "System", "About"}) nav(p);
    }
    sIdx = Math.max(0, Math.min(sIdx, sOpts.size() - 1)); while (sIdx < sOpts.size() - 1 && sOpts.get(sIdx).hdr) sIdx++; focusChanged();
  }
  // ---------- drawing ----------
  int mul(int c, float a) { return (Math.max(0, Math.min(255, (int) ((c >>> 24) * a * A))) << 24) | (c & 0xFFFFFF); }
  float text(Canvas c, String s, float x, float y, float size, Typeface tf, int col, int align, float sp) {
    pT.setTypeface(tf); pT.setTextSize(size); pT.setColor(mul(col, 1)); pT.setLetterSpacing(sp);
    pT.setTextAlign(align == 0 ? Paint.Align.LEFT : align == 1 ? Paint.Align.CENTER : Paint.Align.RIGHT); c.drawText(s, x, y, pT); return pT.measureText(s);
  }
  String fit(String s, float max, float size, Typeface tf, float sp) {
    pT.setTypeface(tf); pT.setTextSize(size); pT.setLetterSpacing(sp); if (pT.measureText(s) <= max) return s;
    while (s.length() > 1 && pT.measureText(s + "…") > max) s = s.substring(0, s.length() - 1); return s.trim() + "…";
  }
  void unit(Shader s, RectF r) { tm.setScale(r.width(), r.height()); tm.postTranslate(r.left, r.top); s.setLocalMatrix(tm); }
  /** Liquid glass: refracted blurred backdrop, tint, sheen, specular rim. */
  void glass(Canvas c, RectF r, float rad, float a, boolean useSnap) {
    BitmapShader sh = useSnap && snapSh != null ? snapSh : wallSh; Matrix base = sh == snapSh ? snapM : wallM;
    if (!dark && Build.VERSION.SDK_INT >= 28) { pF.setColor(mul(cBg, a)); pF.setShadowLayer(36, 0, 14, mul(0x2A000000, a)); c.drawRoundRect(r, rad, rad, pF); pF.clearShadowLayer(); }
    if (sh != null) { tm.set(base); tm.postScale(1.07f, 1.07f, r.centerX(), r.centerY()); sh.setLocalMatrix(tm); pG.setShader(sh); pG.setAlpha((int) (255 * a * A)); c.drawRoundRect(r, rad, rad, pG); }
    pF.setColor(mul(cTint, a)); c.drawRoundRect(r, rad, rad, pF);
    unit(sheen, r); pG.setShader(sheen); pG.setAlpha((int) (255 * a * A * (dark ? .3f : .8f))); c.drawRoundRect(r, rad, rad, pG);
    unit(rim, r); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(1.8f); pG.setAlpha((int) (255 * a * A * (dark ? .55f : 1))); c.drawRoundRect(r, rad, rad, pG);
    pG.setStyle(Paint.Style.FILL); pG.setShader(null);
    if (!dark) { pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(0x12000000, a)); c.drawRoundRect(r, rad, rad, pF); pF.setStyle(Paint.Style.FILL); }
  }
  @Override protected void onDraw(Canvas c) {
    long now = SystemClock.uptimeMillis(); dt = last == 0 ? .016f : Math.min(.05f, (now - last) / 1000f); last = now;
    anim = false; for (Spring s : springs) { if (reduced) s.snap(s.target); else anim |= s.step(dt); }
    if (overlay != 0 && closing && ovP.x < .02f) { overlay = 0; snap = null; snapSh = null; closing = false; }
    if (wall == null) makeWall();
    c.save(); c.scale(S, S); drawScene(c); drawOverlay(c); drawToast(c); drawLaunch(c); if (intro) drawIntro(c); c.restore();
    if (anim) postInvalidateOnAnimation(); else last = 0;
  }
  void drawScene(Canvas c) {
    r1.set(-40 + wx.x, -40 + wy.x, 1960 + wx.x, 1120 + wy.x); pB.setColorFilter(null); pB.setAlpha(255); c.drawBitmap(wall, null, r1, pB);
    wallM.setScale(r1.width() / wallBlur.getWidth(), r1.height() / wallBlur.getHeight()); wallM.postTranslate(r1.left, r1.top);
    float a0 = A; A = Math.max(0, Math.min(1, fade.x)); c.save(); c.translate(0, (1 - A) * 28);
    if (tab == 0) drawHome(c); else if (tab == 1) drawApps(c); else if (tab == T_SEARCH) drawSearch(c); else drawSettings(c);
    c.restore(); A = a0; drawBar(c);
  }
  void drawBar(Canvas c) {
    float v = barV.x; if (v < .01f) return; float a0 = A; A = v; c.save(); c.translate(0, -(1 - v) * 150);
    Gfx.logo(c, 104, 75, 56, mul(cFg, 1), pI);
    float x = text(c, "vanilla", 140, 89, 40, tBold, cFg, 0, -.03f); text(c, "OS", 140 + x, 89, 40, tLight, cFg, 0, -.02f);
    r1.set(capL, 41, capR, 109); glass(c, r1, 34, 1, false);
    float st = Math.min(70, Math.abs(lensX.v) * .05f), lw = lensW.x + st, lh = 52 - st * .12f; boolean bf = zone == 0 && overlay == 0;
    r2.set(lensX.x - lw / 2, 75 - lh / 2, lensX.x + lw / 2, 75 + lh / 2);
    if (bf && bar < NT) { pF.setColor(mul(cFg, 1)); c.drawRoundRect(r2, lh / 2, lh / 2, pF); }
    else { pF.setColor(mul(dark ? 0x30FFFFFF : 0xF2FFFFFF, 1)); c.drawRoundRect(r2, lh / 2, lh / 2, pF); unit(rim, r2); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(1.5f); pG.setAlpha((int) (255 * A)); c.drawRoundRect(r2, lh / 2, lh / 2, pG); pG.setStyle(Paint.Style.FILL); pG.setShader(null); }
    for (int i = 0; i < NT; i++) { boolean under = bf && bar < NT && Math.abs(lensX.x - tabX[i] - tabW[i] / 2) < tabW[i] / 2; text(c, TABS[i], tabX[i] + tabW[i] / 2, 84, 26, i == tab ? tBold : tMed, under ? cBg : i == tab ? cFg : cDim, 1, 0); }
    boolean cf = bf && bar == NT; r1.set(1792, 43, 1856, 107);
    if (cf) { pF.setColor(mul(cFg, 1)); c.drawOval(r1, pF); } else glass(c, r1, 32, 1, false);
    Gfx.icon(c, "cc", 1824, 75, 30, mul(cf ? cBg : cFg, 1), pI);
    Date d = new Date(); text(c, new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(d), 1764, 82, 36, tBold, cFg, 2, -.02f);
    text(c, new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(d).toUpperCase(Locale.getDefault()), 1764, 106, 14, tMono, cDim, 2, .16f);
    c.restore(); A = a0;
  }
  void layoutBar() { pT.setTypeface(tMed); pT.setTextSize(26); pT.setLetterSpacing(0); float t = 0; for (int i = 0; i < NT; i++) { tabW[i] = pT.measureText(TABS[i]) + 64; t += tabW[i]; } float x = 960 - t / 2; for (int i = 0; i < NT; i++) { tabX[i] = x; x += tabW[i]; } capL = tabX[0] - 8; capR = x + 8; }
  void drawTile(Canvas c, HashMap<Item, Spring> m, Item it, float x, float y, boolean f) {
    Spring s = m.get(it); if (s == null) { s = new Spring(1, 320, 19, .0005f); m.put(it, s); }
    s.set(f ? 1.1f : 1f); if (reduced) s.snap(s.target); else anim |= s.step(dt);
    float sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .1f)), cx = x + 160, cy = y + 90;
    c.save(); c.scale(sc, sc, cx, cy); r1.set(x, y, x + 320, y + 180);
    if (f && Math.abs(tilt.x) > .002f) { cam.save(); cam.rotateY(tilt.x * 5); cam.getMatrix(tm2); cam.restore(); tm2.preTranslate(-cx, -cy); tm2.postTranslate(cx, cy); c.concat(tm2); }
    pF.setColor(mul(cTile, 1)); if (k > .02f && Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(34 * k, 0, 20 * k, mul(dark ? 0xAA000000 : 0x50000000, k)); c.drawRoundRect(r1, 20, 20, pF); pF.clearShadowLayer();
    ColorFilter cf = null; if (mono && k < .999f) { if (k < .001f) cf = gray; else { cm.setSaturation(k); cf = new ColorMatrixColorFilter(cm); } }
    if (it.banner != null) {
      if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      tm.setScale(320f / it.banner.getWidth(), 180f / it.banner.getHeight()); tm.postTranslate(x, y); it.shader.setLocalMatrix(tm);
      pG.setShader(it.shader); pG.setColorFilter(cf); pG.setAlpha((int) (255 * A)); c.drawRoundRect(r1, 20, 20, pG); pG.setShader(null); pG.setColorFilter(null);
    } else {
      if (it.kind == 1) { boolean on = it.inState == 0 || !it.passthrough;
        text(c, fit(it.label, 290, 46, tBold, -.03f), cx, cy + 10, 46, tBold, on ? cFg : cDim, 1, -.03f);
        float tw = text(c, !it.passthrough ? "LIVE TV" : it.inState == 0 ? "CONNECTED" : it.inState == 1 ? "STANDBY" : "EMPTY", cx + 9, y + 152, 14, tMono, cDim, 1, .24f);
        pF.setColor(mul(cFg, on ? 1 : .3f)); c.drawCircle(cx + 9 - tw / 2 - 14, y + 147, 4.5f, pF);
      } else {
        if (it.icon != null) { r2.set(cx - 44, y + 26, cx + 44, y + 114); pB.setColorFilter(cf); pB.setAlpha((int) (255 * A)); c.drawBitmap(it.icon, null, r2, pB); pB.setColorFilter(null); }
        else Gfx.icon(c, "tv", cx, y + 70, 70, mul(cFg, 1), pI);
        text(c, fit(it.label, 290, 24, tMed, 0), cx, y + 154, 24, tMed, cFg, 1, 0);
      }
    }
    if (k > .01f) { unit(glare, r1); pG.setShader(glare); pG.setAlpha((int) (255 * k * A * .85f)); c.drawRoundRect(r1, 20, 20, pG); pG.setShader(null); }
    if (f && sweep.x < .999f) { tm.setScale(320, 180); tm.postTranslate(x + (sweep.x - .5f) * 700, y); band.setLocalMatrix(tm); pG.setShader(band); pG.setAlpha((int) (255 * k * A)); c.drawRoundRect(r1, 20, 20, pG); pG.setShader(null); }
    pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1.5f); pF.setColor(k > .01f ? mul(0xE6FFFFFF, k) : mul(dark ? 0x22FFFFFF : 0x16000000, 1)); c.drawRoundRect(r1, 20, 20, pF); pF.setStyle(Paint.Style.FILL);
    c.restore();
    if (k > .01f && it.banner != null) { float a0 = A; A *= k; text(c, fit(it.label, 380, 24, tMed, 0), cx, y + 180 + 9 + 36, 24, tMed, cFg, 1, 0); A = a0; }
  }
  Bitmap heroBmp(Item it) {
    if (it.blur == null) { Bitmap src = it.banner != null ? it.banner : it.icon; if (src == null) return null; it.blur = Gfx.blur(src, 64, 36, 3, 2, true); }
    return it.blur;
  }
  void drawHome(Canvas c) {
    float f = heroF.x;
    for (int i = 0; i < 2; i++) { Item it = i == 0 ? heroOld : hero; float a = i == 0 ? 1 - f : f; if (it == null || a < .01f) continue; Bitmap b = heroBmp(it); if (b == null) continue;
      r1.set(700, -120, 2000, 640); pB.setColorFilter(mono ? gray : null); pB.setAlpha((int) (255 * a * A * (dark ? .7f : .55f))); c.drawBitmap(b, null, r1, pB); pB.setColorFilter(null); pB.setAlpha(255); }
    Item h = hero; Row fr = rows.isEmpty() ? null : rows.get(hRow);
    text(c, h == null ? "WELCOME" : String.format(Locale.US, "%02d / %02d  ·  %s", fr.col + 1, fr.items.size(), fr.title.toUpperCase(Locale.US)), 80, 214, 18, tMono, cDim, 0, .2f);
    float a0 = A; A *= .35f + .65f * f;
    text(c, fit(h == null ? (loading ? "Loading" : "vanillaOS") : h.label, 1030, 108, tBold, -.04f), 72, 334 + (1 - f) * 18, 108, tBold, cFg, 0, -.04f);
    text(c, h == null ? "" : meta(h), 80, 392, 26, tReg, cDim, 0, 0); A = a0;
    text(c, h != null && h.kind == 1 ? "OK  WATCH" : "OK  OPEN       MENU  OPTIONS", 80, 470, 15, tMono, cDim, 0, .2f);
    drawPoster(c, heroOld, 1 - f, 1); drawPoster(c, hero, f, f);
    c.save(); c.clipRect(0, 540, 1920, 1080);
    for (int i = 0; i < rows.size(); i++) {
      Row r = rows.get(i); float y = 600 + i * 300 - hY.x; if (y > 1100 || y < 200) continue;
      float a1 = A; A *= y < 600 ? Math.max(0, 1 - (600 - y) / 260f) : 1; anim |= r.sx.step(reduced ? 1 : dt);
      text(c, r.title.toUpperCase(Locale.US), 80, y - 24, 17, tMono, i == hRow && zone == 1 ? cFg : cDim, 0, .2f);
      for (int j = 0; j < r.items.size(); j++) { float x = 80 + j * 360 - r.sx.x; if (x > 1940 || x < -340) continue; drawTile(c, r.sc, r.items.get(j), x, y, zone == 1 && overlay == 0 && i == hRow && j == r.col); }
      A = a1;
    }
    c.restore();
  }
  void drawApps(Canvas c) {
    float sy = aY.x; text(c, "Apps", 72, 250 - sy, 88, tBold, cFg, 0, -.04f);
    text(c, shown.size() + " INSTALLED  ·  MENU FOR OPTIONS", 1840, 250 - sy, 17, tMono, cDim, 2, .18f);
    for (int i = 0; i < shown.size(); i++) { float x = 80 + (i % 5) * 360, y = 320 + (i / 5) * 270 - sy; if (y > 1100 || y < -260) continue; drawTile(c, gridSc, shown.get(i), x, y, zone == 1 && overlay == 0 && i == aIdx); }
  }
  void drawSettings(Canvas c) {
    Gfx.logo(c, 420, 450, 360, mul(cFg, 1), pI);
    pT.setTypeface(tBold); pT.setTextSize(64); pT.setLetterSpacing(-.03f); float w1 = pT.measureText("vanilla"); pT.setTypeface(tLight); float w2 = pT.measureText("OS");
    float x = 420 - (w1 + w2) / 2; text(c, "vanilla", x, 790, 64, tBold, cFg, 0, -.03f); text(c, "OS", x + w1, 790, 64, tLight, cFg, 0, -.03f);
    text(c, "VERSION 1.0  ·  BY JOSH CLARK", 420, 840, 16, tMono, cDim, 1, .2f);
    text(c, page, 856, 236, 58, tBold, cFg, 0, -.035f);
    StringBuilder crumb = new StringBuilder(); for (String p : pages) crumb.append(p.toUpperCase(Locale.US)).append("  /  "); crumb.append(page.toUpperCase(Locale.US));
    text(c, crumb.toString(), 860, 276, 15, tMono, cDim, 0, .18f);
    float top = 312 - sY.x; c.save(); c.clipRect(820, 296, 1900, 1070);
    boolean f = zone == 1 && overlay == 0;
    for (int i = 0; i < sOpts.size(); i++) { float y = top + i * 88; if (y > 1080 || y < 200 || sOpts.get(i).hdr) continue; r1.set(860, y, 1840, y + 76);
      pF.setColor(mul(dark ? 0x12FFFFFF : 0x99FFFFFF, 1)); c.drawRoundRect(r1, 22, 22, pF); pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(dark ? 0x1CFFFFFF : 0x12000000, 1)); c.drawRoundRect(r1, 22, 22, pF); pF.setStyle(Paint.Style.FILL); }
    if (f && !sOpts.isEmpty()) { r1.set(860, top + sHi.x, 1840, top + sHi.x + 76); pF.setColor(mul(cFg, 1)); c.drawRoundRect(r1, 22, 22, pF); }
    for (int i = 0; i < sOpts.size(); i++) { float y = top + i * 88; if (y > 1080 || y < 200) continue; Opt o = sOpts.get(i); if (o.hdr) { text(c, o.label, 892, y + 58, 15, tMono, cDim, 0, .2f); continue; } boolean inv = f && Math.abs(sHi.x - i * 88) < 44;
      text(c, o.label, 892, y + 48, 27, tMed, inv ? cBg : o.run == null && o.val == null ? cDim : cFg, 0, 0);
      if (o.val != null) text(c, o.val.get().toUpperCase(Locale.US), o.nav ? 1770 : 1808, y + 46, 19, tMono, inv ? cBg : cDim, 2, .1f);
      if (o.nav) Gfx.icon(c, ">", 1800, y + 38, 26, mul(inv ? cBg : cDim, 1), pI); }
    c.restore();
  }
  static VanillaView live; static boolean introShown; boolean intro; long introT;
  static void notifyPrefs() { final VanillaView v = live; if (v != null) v.post(new Runnable() { public void run() { v.loadPrefs(); if (v.tab == T_SET) v.buildSettings(); v.invalidate(); } }); }
  void openSettings() { setTab(T_SET); zone = 1; bar = T_SET; focusChanged(); }
  void openSearch(String q) { overlay = 0; snap = null; setTab(T_SEARCH); query = q; search(); zone = 1; bar = T_SEARCH; qZone = results.isEmpty() ? 0 : 1; qIdx = 0; focusChanged(); }
  void openApps() { overlay = 0; snap = null; setTab(1); zone = 1; bar = 1; focusChanged(); }
  void playIntro() { chimed = false; intro = true; introT = SystemClock.uptimeMillis(); kick(); }
  static float clamp(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
  static float ease(float t) { return 1 - (float) Math.pow(1 - t, 3); }
  /** Startup animation: the cone mark draws itself, the wordmark settles in, then everything zooms through to Home. */
  void drawIntro(Canvas c) {
    float t = (SystemClock.uptimeMillis() - introT) / 3000f; if (t >= 1) { intro = false; return; } anim = true; if (!chimed && t > .1f) { chimed = true; Sfx.play(Sfx.CHIME); }
    float e = ease(clamp((t - .8f) / .2f));
    pF.setColor(((int) (255 * (1 - e)) << 24) | (dark ? 0x050505 : 0xF4F4F4)); c.drawRect(0, 0, 1920, 1080, pF);
    float a0 = A; A = 1 - e; c.save(); float z = 1 + .35f * e; c.scale(z, z, 960, 520);
    Gfx.logoP(c, 960, 440, 330, mul(cFg, 1), pI, ease(clamp(t / .55f)));
    float wa = clamp((t - .42f) / .3f), ls = .3f * (1 - ease(wa)) - .03f; float a1 = A; A = a1 * wa;
    pT.setTypeface(tBold); pT.setTextSize(76); pT.setLetterSpacing(ls); float w1 = pT.measureText("vanilla"); pT.setTypeface(tLight); float w2 = pT.measureText("OS");
    float x = 960 - (w1 + w2) / 2; text(c, "vanilla", x, 770, 76, tBold, cFg, 0, ls); text(c, "OS", x + w1, 770, 76, tLight, cFg, 0, ls);
    A = a1 * clamp((t - .62f) / .2f); text(c, "BY JOSH CLARK", 960, 830, 16, tMono, cDim, 1, .3f);
    c.restore(); A = a0;
  }
  boolean chimed;
  void openPage(String p) { overlay = 0; snap = null; setTab(T_SET); pages.clear(); pages.add("Settings"); page = p; sIdx = 0; buildSettings(); zone = 1; bar = T_SET; focusChanged(); }
  void hdr(String t) { add(t.toUpperCase(Locale.US), null, null).hdr = true; }
  static String bars(int lvl) { StringBuilder b = new StringBuilder(); for (int i = 0; i < 4; i++) b.append(i < lvl ? '●' : '○'); return b.toString(); }
  final Runnable rebuildS = new Runnable() { public void run() { if (tab == T_SET && overlay == 0) { buildSettings(); kick(); } } };
  final ArrayList<BluetoothDevice> found = new ArrayList<>(); String forgetAddr = ""; long forgetUntil;
  void registerRx(Context a) {
    IntentFilter f = new IntentFilter();
    for (String s : new String[]{WifiManager.SCAN_RESULTS_AVAILABLE_ACTION, WifiManager.NETWORK_STATE_CHANGED_ACTION, WifiManager.WIFI_STATE_CHANGED_ACTION, BluetoothDevice.ACTION_FOUND,
      BluetoothDevice.ACTION_BOND_STATE_CHANGED, BluetoothDevice.ACTION_ACL_CONNECTED, BluetoothDevice.ACTION_ACL_DISCONNECTED, BluetoothAdapter.ACTION_DISCOVERY_FINISHED}) f.addAction(s);
    a.getApplicationContext().registerReceiver(new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) {
      if (BluetoothDevice.ACTION_FOUND.equals(i.getAction())) { BluetoothDevice d = i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE); if (d != null && !found.contains(d)) found.add(d); }
      if ("Network".equals(page) || "Bluetooth".equals(page)) { ui.removeCallbacks(rebuildS); ui.postDelayed(rebuildS, 500); }
    } }, f);
  }
  void buildNetwork(final Context c) {
    final WifiManager wm = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE); final boolean on = wm.isWifiEnabled();
    final WifiInfo wi = wm.getConnectionInfo(); final boolean conn = on && wi != null && wi.getNetworkId() != -1; final String ssid = wi == null || wi.getSSID() == null ? "" : wi.getSSID().replace("\"", "");
    hdr("Connection");
    add("Wi-Fi", fixed(on ? "On" : "Off"), new Runnable() { public void run() { wm.setWifiEnabled(!on); say(on ? "Turning Wi-Fi off" : "Turning Wi-Fi on"); ui.postDelayed(rebuildS, 2000); } });
    add("Network", fixed(conn ? (ssid.startsWith("<") ? "Connected" : ssid) : on ? "Not connected" : "Wi-Fi is off"), null);
    if (conn) { add("Signal", fixed(bars(WifiManager.calculateSignalLevel(wi.getRssi(), 5)) + "  " + wi.getRssi() + " dBm"), null);
      add("Speed", fixed(wi.getLinkSpeed() + " Mbps  " + (wi.getFrequency() > 4900 ? "5 GHz" : "2.4 GHz")), null); }
    add("IP address", fixed(Sys.ip(c)), null); add("Gateway / DNS", fixed(Sys.gateway(c)), null);
    add("Ad blocker (DNS)", new Val() { public String get() { return Sys.dnsName(c); } }, new Runnable() { public void run() { cycleDns(); } });
    hdr("Nearby networks");
    List<ScanResult> sr = null; try { sr = wm.getScanResults(); } catch (Exception e) {}
    LinkedHashMap<String, ScanResult> best = new LinkedHashMap<>();
    if (sr != null) { Collections.sort(sr, new Comparator<ScanResult>() { public int compare(ScanResult x, ScanResult y) { return y.level - x.level; } });
      for (ScanResult s : sr) if (s.SSID != null && s.SSID.length() > 0 && !best.containsKey(s.SSID)) best.put(s.SSID, s); }
    int n = 0;
    for (final ScanResult s : best.values()) { if (n++ >= 14) break;
      final boolean sec = s.capabilities.contains("WPA") || s.capabilities.contains("WEP") || s.capabilities.contains("SAE"), cur = conn && s.SSID.equals(ssid);
      add(s.SSID, fixed((cur ? "Connected  " : sec ? "Secured  " : "Open  ") + bars(WifiManager.calculateSignalLevel(s.level, 5))), cur ? null : new Runnable() { public void run() {
        if (!sec) connectWifi(s.SSID, null); else openKeyboard("Password for " + s.SSID, true, new Done() { public void run(String pw) { connectWifi(s.SSID, pw); } }); } }); }
    if (best.isEmpty()) add(on ? "Scanning for networks" : "Turn on Wi-Fi to see networks", null, null);
    add("Scan again", null, new Runnable() { public void run() { wm.startScan(); say("Scanning"); } });
    hdr("More"); add("Advanced (Fire TV)", null, new Runnable() { public void run() { Sys.start(c, new Intent(Settings.ACTION_WIFI_SETTINGS)); } });
    if (on && best.isEmpty()) wm.startScan();
  }
  void connectWifi(String ssid, String pw) {
    WifiManager wm = (WifiManager) ctx().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    try { WifiConfiguration wc = new WifiConfiguration(); wc.SSID = "\"" + ssid + "\"";
      if (pw == null) wc.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE); else wc.preSharedKey = "\"" + pw + "\"";
      int id = wm.addNetwork(wc); if (id < 0) { say("Couldn't add " + ssid); return; }
      wm.disconnect(); wm.enableNetwork(id, true); wm.reconnect(); say("Connecting to " + ssid);
    } catch (Exception e) { say("Couldn't connect to " + ssid); }
    ui.postDelayed(rebuildS, 6000);
  }
  static boolean bt(BluetoothDevice d, String m) { try { Object o = BluetoothDevice.class.getMethod(m).invoke(d); return o instanceof Boolean && (Boolean) o; } catch (Exception e) { return false; } }
  static int btBattery(BluetoothDevice d) { try { return (Integer) BluetoothDevice.class.getMethod("getBatteryLevel").invoke(d); } catch (Exception e) { return -1; } }
  void buildBluetooth(final Context c) {
    final BluetoothAdapter ba = BluetoothAdapter.getDefaultAdapter(); if (ba == null) { add("Bluetooth isn't available", null, null); return; }
    hdr("This TV"); add("Name", fixed(String.valueOf(ba.getName())), null);
    add("Bluetooth", fixed(ba.isEnabled() ? "On" : "Off"), ba.isEnabled() ? null : new Runnable() { public void run() { ba.enable(); ui.postDelayed(rebuildS, 1500); } });
    hdr("Paired devices");
    for (final BluetoothDevice d : ba.getBondedDevices()) {
      final String nm = d.getName() == null ? d.getAddress() : d.getName(); final String lo = nm.toLowerCase(Locale.US);
      final boolean remote = lo.contains("remote") || lo.contains("amazon"); int bat = btBattery(d);
      add(nm, fixed((bt(d, "isConnected") ? "Connected" : "Paired") + (bat >= 0 ? "  " + bat + "%" : "") + (remote ? "  Remote" : "")), new Runnable() { public void run() {
        if (remote) { say("Remotes stay paired so you never lose control"); return; }
        if (!d.getAddress().equals(forgetAddr) || SystemClock.uptimeMillis() > forgetUntil) { forgetAddr = d.getAddress(); forgetUntil = SystemClock.uptimeMillis() + 4000; say("Press OK again to forget " + nm); return; }
        forgetAddr = ""; say(bt(d, "removeBond") ? "Forgot " + nm : "Couldn't forget " + nm + ". Use Advanced"); ui.postDelayed(rebuildS, 1200); } });
    }
    hdr("Pair new device");
    add(ba.isDiscovering() ? "Searching nearby" : "Search for devices", null, new Runnable() { public void run() { found.clear(); ba.cancelDiscovery(); ba.startDiscovery(); say("Searching. Put your device in pairing mode"); ui.postDelayed(rebuildS, 400); } });
    for (final BluetoothDevice d : new ArrayList<>(found)) { if (d.getBondState() == BluetoothDevice.BOND_BONDED) continue; final String nm = d.getName() == null ? d.getAddress() : d.getName();
      add(nm, fixed(d.getBondState() == BluetoothDevice.BOND_BONDING ? "Pairing" : "Pair"), new Runnable() { public void run() { ba.cancelDiscovery(); d.createBond(); say("Pairing with " + nm); } }); }
    hdr("More"); add("Advanced (Fire TV)", null, new Runnable() { public void run() { Sys.start(c, new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)); } });
  }
  static final int[] NAP = {300000, 900000, 1800000, 3600000, 14400000, Integer.MAX_VALUE};
  static String napName(int ms) { return ms >= Integer.MAX_VALUE ? "Never" : ms < 3600000 ? (ms / 60000) + " min" : (ms / 3600000) + " h"; }
  void cycleNap(Context c) {
    if (!Settings.System.canWrite(c)) { say("Run the installer to grant access"); return; }
    int cur = Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 0), i = 0; for (int k = 0; k < NAP.length; k++) if (NAP[k] <= cur) i = k;
    Settings.System.putInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, NAP[(i + 1) % NAP.length]);
  }
  // ---------- on-screen keyboard (overlay 3) ----------
  interface Done { void run(String s); }
  static final String[][] KB = {{"1234567890", "qwertyuiop", "asdfghjkl@", "zxcvbnm.-_"}, {"1234567890", "!#$%^&*()+", "=?/\\:;\"'~`", "<>[]{}|,€£"}};
  static final String[] KBS = {"#+=", "SHIFT", "SPACE", "SPACE", "SPACE", "SPACE", "DELETE", "DELETE", "DONE", "DONE"};
  int kbSet, kbR, kbC; boolean kbShift, kbSecret, kbShow; String kbText = "", kbTitle = ""; Done kbDone;
  void openKeyboard(String title, boolean secret, Done d) { openKeyboard(title, secret, d, null); }
  void openKeyboard(String title, boolean secret, Done d, Done live) { kbCompact = live != null; kbLive = live; kbTitle = title; kbSecret = secret; kbShow = false; kbText = ""; kbDone = d; kbSet = 0; kbR = 1; kbC = 0; kbShift = false; r1.set(760, 420, 1160, 600); r2.set(330, kbCompact ? 566 : 200, 1590, kbCompact ? 1054 : 1010); showOverlay(3, r1, r2); }
  String kbKey(int r, int c) { if (r == 4) return KBS[c]; char ch = KB[kbSet][r].charAt(c); return String.valueOf(kbShift && kbSet == 0 ? Character.toUpperCase(ch) : ch); }
  void kbNav(boolean ok, boolean back, boolean menu, int dx, int dy) {
    if (back) { closeOverlay(); return; }
    if (menu) { kbShow = !kbShow; kick(); return; }
    if (dy != 0) kbR = Math.max(0, Math.min(4, kbR + dy));
    if (dx != 0) { int c = kbC; if (kbR == 4) { String cur = KBS[c]; while (c >= 0 && c < 10 && KBS[c].equals(cur)) c += dx; if (c >= 0 && c < 10) { String nx = KBS[c]; while (dx < 0 && c > 0 && KBS[c - 1].equals(nx)) c--; kbC = c; } } else kbC = Math.max(0, Math.min(9, c + dx)); }
    if (ok) { String k = kbKey(kbR, kbC);
      if (kbR < 4) { kbText += k; kbShift = false; }
      else if (k.equals("#+=")) kbSet = 1 - kbSet; else if (k.equals("SHIFT")) kbShift = !kbShift; else if (k.equals("SPACE")) kbText += " ";
      else if (k.equals("DELETE")) { if (kbText.length() > 0) kbText = kbText.substring(0, kbText.length() - 1); }
      else { Done d = kbDone; closeOverlay(); if (d != null) d.run(kbText); } }
    if (kbLive != null && !closing) kbLive.run(kbText);
    kick();
  }
  void drawKb(Canvas c, RectF r) {
    float kh = kbCompact ? 76 : 96, kp = kbCompact ? 88 : 108;
    if (!kbCompact) { text(c, fit(kbTitle, r.width() - 96, 40, tBold, -.03f), r.left + 48, r.top + 84, 40, tBold, cFg, 0, -.03f);
    r2.set(r.left + 44, r.top + 112, r.right - 44, r.top + 196); pF.setColor(mul(dark ? 0x1FFFFFFF : 0x12000000, 1)); c.drawRoundRect(r2, 22, 22, pF);
    StringBuilder sb = new StringBuilder(); if (kbSecret && !kbShow) for (int i = 0; i < kbText.length(); i++) sb.append('•'); else sb.append(kbText);
    text(c, fit(sb.toString(), r2.width() - 220, 36, tMed, 0) + "|", r2.left + 28, r2.centerY() + 13, 36, tMed, cFg, 0, 0);
    if (kbSecret) text(c, kbShow ? "MENU  HIDE" : "MENU  SHOW", r2.right - 26, r2.centerY() + 7, 15, tMono, cDim, 2, .16f); }
    float kx = r.left + (r.width() - 1228) / 2, ky = r.top + (kbCompact ? 34 : 232);
    for (int row = 0; row < 5; row++) for (int col = 0; col < 10; col++) {
      int span = 1; String lab = kbKey(row, col);
      if (row == 4) { if (col > 0 && KBS[col].equals(KBS[col - 1])) continue; while (col + span < 10 && KBS[col + span].equals(KBS[col])) span++; }
      float x = kx + col * 124, y = ky + row * kp; boolean f = kbR == row && kbC >= col && kbC < col + span;
      r2.set(x, y, x + 112 + (span - 1) * 124, y + kh); pF.setColor(f ? mul(cFg, 1) : mul(dark ? 0x1AFFFFFF : 0x99FFFFFF, 1)); c.drawRoundRect(r2, 20, 20, pF);
      if (lab.equals("#+=") && kbSet == 1) lab = "ABC"; else if (lab.equals("SHIFT") && kbShift) lab = "SHIFT ON";
      text(c, lab, r2.centerX(), r2.centerY() + (row < 4 ? 12 : 7), row < 4 ? 34 : 17, row < 4 ? tMed : tMono, f ? cBg : cFg, 1, row < 4 ? 0 : .12f);
    }
  }
  HashMap<String, Long> used = new HashMap<>(); Item lastFocus;
  final Spring sweep = new Spring(1, 26, 10, .002f), tilt = new Spring(0, 150, 9, .002f);
  final Camera cam = new Camera(); final Matrix tm2 = new Matrix();
  final LinearGradient band = new LinearGradient(0, 0, 1, .6f, new int[]{0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF}, new float[]{.32f, .5f, .68f}, Shader.TileMode.CLAMP);
  void refreshUsage() { final Context c = ctx().getApplicationContext(); new Thread(new Runnable() { public void run() { final HashMap<String, Long> u = Sys.usage(c);
    ui.post(new Runnable() { public void run() { used = u; if (!apps.isEmpty()) rebuild(); } }); } }).start(); }
  void loadBig(final Item it) {
    if (it == null || it.kind != 0 || it.big != null || it.banner == null) return; final Context c = ctx().getApplicationContext();
    new Thread(new Runnable() { public void run() { Bitmap b = Sys.bigBanner(c, it); if (b != null) { it.big = b; postInvalidate(); } } }).start();
  }
  static final String[] CATS = {"Game", "Music & audio", "Video", "Photos", "Social", "News", "Maps", "Productivity"};
  String meta(Item h) { if (h.kind == 1) return h.sub; String cat = h.cat >= 0 && h.cat < CATS.length ? CATS[h.cat] : "App"; Long t = used.get(h.pkg);
    return t != null ? "Opened " + Sys.ago(System.currentTimeMillis() - t) + "  ·  " + cat : cat; }
  String query = ""; int qIdx, qZone; final Spring qY = sp(0); ArrayList<Item> results = new ArrayList<>(); final HashMap<Item, Spring> searchSc = new HashMap<>(); boolean kbCompact; Done kbLive;
  void search() {
    String q = query.trim().toLowerCase(Locale.US); ArrayList<Item> pre = new ArrayList<>(), mid = new ArrayList<>();
    for (Item i : shown) { String l = i.label.toLowerCase(Locale.US); if (q.length() == 0 || l.startsWith(q)) pre.add(i); else if (l.contains(" " + q) || l.contains(q) || i.pkg.contains(q)) mid.add(i); }
    pre.addAll(mid); results = pre; qIdx = Math.max(0, Math.min(qIdx, results.size() - 1)); if (results.isEmpty()) qZone = 0; focusChanged();
  }
  void openSearchKb() {
    openKeyboard("Search", false, new Done() { public void run(String s) { query = s; search(); if (!results.isEmpty()) { qZone = 1; qIdx = 0; } focusChanged(); } },
      new Done() { public void run(String s) { query = s; search(); } });
    kbText = query;
  }
  void drawSearch(Canvas c) {
    float sy = qY.x; boolean qf = zone == 1 && qZone == 0 && overlay == 0; r1.set(64, 150 - sy, 1856, 262 - sy);
    if (qf) { pF.setColor(mul(cFg, 1)); c.drawRoundRect(r1, 34, 34, pF); } else glass(c, r1, 34, 1, false);
    Gfx.icon(c, "search", 128, r1.centerY(), 46, mul(qf ? cBg : cDim, 1), pI);
    text(c, query.length() == 0 ? "Search, or hold the mic and speak" : fit(query, 1300, 60, tBold, -.03f), 176, r1.centerY() + 21, 60, tBold, qf ? cBg : query.length() == 0 ? cDim : cFg, 0, -.03f);
    text(c, results.size() + (query.length() == 0 ? " APPS" : " RESULTS") + (qf ? "  ·  OK TO TYPE" : ""), 1816, r1.centerY() + 7, 16, tMono, qf ? cBg : cDim, 2, .18f);
    for (int i = 0; i < results.size(); i++) { float x = 80 + (i % 5) * 360, y = 330 + (i / 5) * 270 - sy; if (y > 1100 || y < -260) continue;
      drawTile(c, searchSc, results.get(i), x, y, zone == 1 && qZone == 1 && overlay == 0 && i == qIdx); }
    if (results.isEmpty() && !loading) text(c, "No apps match \u201c" + query + "\u201d", 80, 420 - sy, 40, tBold, cDim, 0, -.02f);
  }
  /** Top-shelf preview card: crisp 2x banner (or a typographic card for inputs) on liquid glass, morphing in with the hero. */
  void drawPoster(Canvas c, Item it, float a, float f) {
    if (it == null || a < .01f) return; float w = 600 * (.93f + .07f * f), hh = w * 9 / 16, cx = 1470, cy = 318;
    RectF r = new RectF(cx - w / 2, cy - hh / 2, cx + w / 2, cy + hh / 2); float a0 = A; A *= a;
    pF.setColor(mul(cTile, 1)); if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(64, 0, 30, mul(dark ? 0xCC000000 : 0x55000000, 1)); c.drawRoundRect(r, 30, 30, pF); pF.clearShadowLayer();
    Bitmap b = it.big != null ? it.big : it.banner;
    if (b != null) { if (it.big != null && it.bigSh == null) it.bigSh = new BitmapShader(it.big, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      BitmapShader bs = it.big != null ? it.bigSh : it.shader; tm.setScale(r.width() / b.getWidth(), r.height() / b.getHeight()); tm.postTranslate(r.left, r.top); bs.setLocalMatrix(tm);
      pG.setShader(bs); pG.setAlpha((int) (255 * A)); c.drawRoundRect(r, 30, 30, pG); pG.setShader(null); }
    else if (it.kind == 1) { glass(c, r, 30, 1, false); boolean on = it.inState == 0 || !it.passthrough;
      text(c, fit(it.label, r.width() - 80, 104, tBold, -.04f), cx, cy + 26, 104, tBold, on ? cFg : cDim, 1, -.04f);
      text(c, it.sub.toUpperCase(Locale.US), cx, cy + 96, 17, tMono, cDim, 1, .24f); }
    else { glass(c, r, 30, 1, false); if (it.icon != null) { r2.set(cx - 80, cy - 110, cx + 80, cy + 50); pB.setAlpha((int) (255 * A)); c.drawBitmap(it.icon, null, r2, pB); }
      text(c, fit(it.label, r.width() - 80, 34, tBold, -.02f), cx, cy + 112, 34, tBold, cFg, 1, -.02f); }
    unit(glare, r); pG.setShader(glare); pG.setAlpha((int) (255 * A * .6f)); c.drawRoundRect(r, 30, 30, pG);
    unit(rim, r); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(2); pG.setAlpha((int) (255 * A * (dark ? .5f : .9f))); c.drawRoundRect(r, 30, 30, pG); pG.setStyle(Paint.Style.FILL); pG.setShader(null);
    A = a0;
  }
  float lerp(float a, float b, float t) { return a + (b - a) * t; }
  void drawOverlay(Canvas c) {
    if (overlay == 0) return; float p = Math.max(0, Math.min(1.06f, ovP.x)), ca = Math.max(0, Math.min(1, (p - .5f) / .5f));
    if (!(overlay == 3 && kbCompact)) { pF.setColor(mul(dark ? 0x8C000000 : 0x66F2F2F2, Math.min(1, p))); c.drawRect(0, 0, 1920, 1080, pF); }
    r1.set(lerp(ovFrom.left, ovTo.left, p), lerp(ovFrom.top, ovTo.top, p), lerp(ovFrom.right, ovTo.right, p), lerp(ovFrom.bottom, ovTo.bottom, p));
    RectF r = new RectF(r1); glass(c, r, lerp(32, 44, Math.min(1, p)), Math.min(1, p * 3), !(overlay == 3 && kbCompact));
    if (overlay == 3) { float ak = A; A = ca; drawKb(c, r); A = ak; return; }
    float a0 = A; A = ca;
    float y0; if (overlay == 1) { Date d = new Date(); text(c, new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(d), r.left + 40, r.top + 104, 76, tBold, cFg, 0, -.04f);
      text(c, "CONTROL CENTER", r.left + 44, r.top + 142, 15, tMono, cDim, 0, .2f); y0 = r.top + 172; }
    else { text(c, fit(ovItem.label, r.width() - 80, 40, tBold, -.03f), r.left + 40, r.top + 80, 40, tBold, cFg, 0, -.03f); y0 = r.top + 110; }
    float pitch = Math.min(88, (r.bottom - 24 - y0) / Math.max(1, ovOpts.size()));
    r2.set(r.left + 22, y0 + ovHi.x * pitch, r.right - 22, y0 + ovHi.x * pitch + pitch - 10); pF.setColor(mul(cFg, 1)); c.drawRoundRect(r2, 20, 20, pF);
    for (int i = 0; i < ovOpts.size(); i++) { Opt o = ovOpts.get(i); float y = y0 + i * pitch, cyy = y + (pitch - 10) / 2; boolean inv = Math.abs(ovHi.x - i) < .5f; int col = inv ? cBg : cFg; float tx = r.left + 46;
      if (o.icon != null) { Gfx.icon(c, o.icon, r.left + 64, cyy, 30, mul(col, 1), pI); tx = r.left + 104; }
      text(c, o.label, tx, cyy + 9, 26, tMed, col, 0, 0);
      if (o.val != null) text(c, o.val.get().toUpperCase(Locale.US), r.right - 46, cyy + 7, 18, tMono, inv ? cBg : cDim, 2, .1f); }
    A = a0;
  }
  void drawToast(Canvas c) {
    if (toastA.x < .01f) return; float a0 = A; A = toastA.x; pT.setTypeface(tMed); pT.setTextSize(24); pT.setLetterSpacing(0); float w = pT.measureText(toast) + 80;
    r1.set(960 - w / 2, 960 + (1 - A) * 40, 960 + w / 2, 1024 + (1 - A) * 40); glass(c, r1, 32, 1, false); text(c, toast, 960, r1.centerY() + 9, 24, tMed, cFg, 1, 0); A = a0;
  }
  void drawLaunch(Canvas c) {
    float p = launch.x; if (p < .002f || launchItem == null) return; float q = Math.min(1, p);
    r1.set(lerp(lFrom.left, 0, q), lerp(lFrom.top, 0, q), lerp(lFrom.right, 1920, q), lerp(lFrom.bottom, 1080, q)); float rad = lerp(20, 0, q);
    pF.setColor(0xFF000000); c.drawRoundRect(r1, rad, rad, pF); Bitmap b = heroBmp(launchItem);
    if (b != null) { pB.setColorFilter(mono ? gray : null); pB.setAlpha((int) (200 * (1 - q * .7f))); c.drawBitmap(b, null, r1, pB); pB.setColorFilter(null); pB.setAlpha(255); }
    Gfx.logo(c, r1.centerX(), r1.centerY(), 120 * q, (int) (255 * q * (1 - q) * 2) << 24 | 0xFFFFFF, pI);
  }
}
