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

/** The whole vanillaOS shell: hardware-accelerated Canvas, spring physics, 5 unique visual/audio styles,
 *  revamped split-pane Settings, and liquid-glass / Wii / Aurora / Cinema Noir rendering. */
public class VanillaView extends View {
  interface Val { String get(); }
  interface BoolVal { boolean get(); }
  static final class Opt {
    String icon, label, sub; Val val; BoolVal bval; Runnable run;
    boolean nav, hdr, active; int styleIdx = -1;
    Opt(String i, String l, Val v, Runnable r) { icon = i; label = l; val = v; run = r; }
  }
  static final class Cat {
    String icon, name, desc; Val sub;
    Cat(String i, String n, String d, Val s) { icon = i; name = n; desc = d; sub = s; }
  }
  static final class Row {
    String title; ArrayList<Item> items = new ArrayList<>(); int col;
    Spring sx = new Spring(0, 185, 25, .3f); HashMap<Item, Spring> sc = new HashMap<>();
    Row(String t) { title = t; }
  }

  static final String[] TABS = {"Home", "Apps", "Search", "Settings"};
  static final int T_SEARCH = 2, T_SET = 3, NT = 4;

  final MainActivity act; final Handler ui = new Handler(Looper.getMainLooper());
  final ArrayList<Spring> springs = new ArrayList<>();
  final Paint pB = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG),
    pF = new Paint(Paint.ANTI_ALIAS_FLAG),
    pT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG),
    pG = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG),
    pI = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Matrix wallM = new Matrix(), snapM = new Matrix(), tm = new Matrix();
  final RectF r1 = new RectF(), r2 = new RectF(), ovFrom = new RectF(), ovTo = new RectF(), lFrom = new RectF();
  final Typeface tBold, tMed, tReg, tLight, tMono = Typeface.MONOSPACE;
  final LinearGradient sheen, rim, glare; final ColorMatrixColorFilter gray; final ColorMatrix cm = new ColorMatrix();

  float S = 1, A = 1, dt; long last;
  boolean anim, dark, userDark, mono, reduced, h24, bgmOn, resumedActive;
  int style; String wallStyle;
  int cBg, cFg, cDim, cTile, cTint, cAccent, cAccentText, cCard, cBorder;
  Bitmap wall, wallBlur, snap; BitmapShader wallSh, snapSh;

  ArrayList<Item> apps = new ArrayList<>(), shown = new ArrayList<>(), inputs = new ArrayList<>();
  ArrayList<Item> orderedCache = new ArrayList<>(), tvDockCache = new ArrayList<>(), tvGridCache = new ArrayList<>();
  ArrayList<Row> rows = new ArrayList<>(); boolean loading = true; int gen;
  final HashMap<Item, Spring> gridSc = new HashMap<>();

  // Navigation state
  int tab, zone = 1, bar, hRow, aIdx, sIdx, sCatIdx, sPane, overlay, ovIdx;
  String page = "Style"; final ArrayList<String> pages = new ArrayList<>();
  final ArrayList<Cat> sCats = new ArrayList<>();
  final ArrayList<Opt> sOpts = new ArrayList<>(), ovOpts = new ArrayList<>();
  Item ovItem, hero, heroOld, launchItem;
  final float[] tabX = new float[NT], tabW = new float[NT]; float capL, capR;

  // Wii Menu, Apple TV, Carousel & XMB specific state
  int wiiPage, wiiRow, wiiCol, wiiZone, wiiDock, wiiPrevBtn = 1, xmbCat;
  int tvRow, tvCol, tvSideIdx = 1; boolean tvSideOpen;
  Item wiiPrev, wiiPrevLast;
  final RectF wiiFrom = new RectF(154, 72, 530, 270);
  final HashMap<Integer, Spring> wiiSc = new HashMap<>();
  final HashMap<Item, Spring> tvSc = new HashMap<>(), tvGridSc = new HashMap<>();
  final Spring wiiPageX = new Spring(0, 175, 23, .003f), wiiPrevP = new Spring(0, 210, 23, .003f),
    wiiHandX = new Spring(340, 250, 24, .4f), wiiHandY = new Spring(180, 250, 24, .4f),
    tvScrollY = new Spring(0, 200, 24, .4f), tvSideP = new Spring(0, 260, 26, .003f),
    tvTiltY = new Spring(0, 150, 9, .002f),
    carPos = new Spring(0, 200, 23, .002f), carNavA = new Spring(0, 220, 25, .003f),
    xmbCatX = new Spring(0, 210, 24, .003f), xmbRowY = new Spring(0, 220, 24, .003f),
    sCatHi = new Spring(0, 280, 28, .2f), sPaneA = new Spring(0, 240, 26, .003f);

  // Core springs
  final Spring hY = sp(0), aY = sp(0), sHi = sp(0), sY = sp(0), wx = sp(0), wy = sp(0),
    ovHi = new Spring(0, 280, 27, .002f), lensX = new Spring(0, 250, 23, .2f), lensW = new Spring(0, 250, 23, .2f),
    barV = new Spring(1, 210, 28, .002f), fade = new Spring(1, 155, 24, .002f),
    heroF = new Spring(1, 125, 22, .002f), launch = new Spring(0, 175, 24, .002f),
    ovP = new Spring(0, 240, 26, .002f), toastA = new Spring(0, 220, 26, .002f);

  String toast = ""; boolean closing;
  Onboarding onboarding;
  final Runnable tick = new Runnable() { public void run() { invalidate(); ui.postDelayed(this, style == Style.WII ? 650 : (60000 - System.currentTimeMillis() % 60000 + 30)); } };
  final Runnable reloadR = new Runnable() { public void run() { reload(); } };
  final Runnable toastOff = new Runnable() { public void run() { toastA.set(0); kick(); } };

  Spring sp(float v) { Spring s = new Spring(v, 185, 24, .3f); springs.add(s); return s; }

  public VanillaView(MainActivity a) {
    super(a); act = a;
    for (Spring s : new Spring[]{lensX, lensW, barV, fade, heroF, launch, ovP, toastA, ovHi, sweep, tilt,
      wiiPageX, wiiPrevP, wiiHandX, wiiHandY, tvScrollY, tvSideP, tvTiltY, carPos, carNavA, xmbCatX, xmbRowY, sCatHi, sPaneA}) springs.add(s);
    if (Build.VERSION.SDK_INT >= 28) {
      tBold = Typeface.create(Typeface.DEFAULT, 800, false); tMed = Typeface.create(Typeface.DEFAULT, 500, false);
      tReg = Typeface.create(Typeface.DEFAULT, 400, false); tLight = Typeface.create(Typeface.DEFAULT, 300, false);
    } else {
      tBold = Typeface.create("sans-serif", Typeface.BOLD); tMed = Typeface.create("sans-serif-medium", Typeface.NORMAL);
      tReg = Typeface.create("sans-serif", Typeface.NORMAL); tLight = Typeface.create("sans-serif-light", Typeface.NORMAL);
    }
    sheen = new LinearGradient(0, 0, 0, 1, new int[]{0x70FFFFFF, 0x00FFFFFF}, new float[]{0, .52f}, Shader.TileMode.CLAMP);
    rim = new LinearGradient(0, 0, 1, 1, new int[]{0xF2FFFFFF, 0x26FFFFFF, 0x99FFFFFF}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP);
    glare = new LinearGradient(0, 0, 1, 1, new int[]{0x80FFFFFF, 0x00FFFFFF}, new float[]{0, .55f}, Shader.TileMode.CLAMP);
    cm.setSaturation(0); gray = new ColorMatrixColorFilter(cm);
    initCategories();
    Prefs.restoreLocalState(a);
    Sys.applySavedPrivacy(a);
    onboarding = new Onboarding(this);
    loadPrefs(); layoutBar(); reload(); live = this; Sfx.init(a); registerRx(a);
    if (!Prefs.b(a, "ssinit", false) && Sys.canWrite(a)) { Sys.setAmbient(a, true); Prefs.put(a, "ssinit", true); }
    if (!Prefs.b(a, "onboarding_done", false)) {
      onboarding.start();
    } else if (!introShown && Prefs.b(a, "intro", true) && SystemClock.elapsedRealtime() < 600000) {
      playIntro();
    }
    introShown = true;
  }

  Context ctx() { return getContext(); }

  void initCategories() {
    sCats.clear();
    final Context c = ctx();
    sCats.add(new Cat("palette", "Style", "Choose a complete homescreen theme, animation style, and soundscape", () -> Style.name(style)));
    sCats.add(new Cat("sun", "Appearance", "Fine-tune wallpaper, dark mode, clock format, and motion", () -> (userDark ? "Dark" : "Light") + " · " + wallStyle));
    sCats.add(new Cat("vol", "Display & sound", "Navigation sounds, menu music, screen saver, and TV display", () -> Prefs.b(c, "sfx", true) ? "Sounds on" : "Muted"));
    sCats.add(new Cat("wifi", "Network", "Wi-Fi connection, IP diagnostics, and nearby networks", () -> Sys.ip(c)));
    sCats.add(new Cat("bt", "Bluetooth", "Remotes, headphones, controllers, and nearby pairing", () -> { BluetoothAdapter ba = BluetoothAdapter.getDefaultAdapter(); return ba != null && ba.isEnabled() ? "On" : "Off"; }));
    sCats.add(new Cat("shield", "Privacy & Shield", "System-wide DNS ad blocking and Fire TV telemetry status", () -> Sys.dnsName(c)));
    sCats.add(new Cat("remote", "Remote & Home", "Customize Home, Settings, Recents, Input, and Voice keys", () -> HomeService.inst != null ? "Active" : "Standby"));
    sCats.add(new Cat("grid", "Apps", "Manage hidden apps, favorites, recents, and tile ordering", () -> shown.size() + " apps"));
    sCats.add(new Cat("gear", "System", "Direct shortcuts into Fire TV system utilities", () -> "Fire TV"));
    sCats.add(new Cat("info", "About", "Device hardware, memory, storage, and vanillaOS build info", () -> "v2.0"));
  }

  void loadPrefs() {
    Context c = ctx();
    style = Style.current(c);
    userDark = Prefs.b(c, "dark", false);
    dark = Style.isDark(style, userDark);
    mono = Prefs.b(c, "mono", true);
    reduced = Prefs.b(c, "reduced", false);
    h24 = Prefs.b(c, "h24", true);
    bgmOn = Prefs.b(c, "bgm", true);
    wallStyle = Prefs.s(c, "wall", "soft");

    if (style == Style.APPLE_TV) {
      cBg = 0xFF0E1117; cFg = 0xFFF5F7FA; cDim = 0xFF9EA8BC; cTile = 0xFF1C202B; cTint = 0x22FFFFFF;
      cCard = 0x1EFFFFFF; cAccent = 0xFFF5F7FA; cAccentText = 0xFF14171F; cBorder = 0x2EFFFFFF;
    } else if (style == Style.WII) {
      cBg = 0xFFE8EAEE; cFg = 0xFF2E3642; cDim = 0xFF727E90; cTile = 0xFFFFFFFF; cTint = 0xCCFFFFFF;
      cCard = 0xF2FFFFFF; cAccent = 0xFF28A9F4; cAccentText = 0xFFFFFFFF; cBorder = 0x3328A9F4;
    } else if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) {
      cBg = 0xFF06070B; cFg = 0xFFF5F7FC; cDim = 0xFF969EB2; cTile = 0xFF141720; cTint = 0x1EFFFFFF;
      cCard = 0x16FFFFFF; cAccent = 0xFFF2F5FA; cAccentText = 0xFF0A0C12; cBorder = 0x2CFFFFFF;
    } else if (style == Style.NOIR) {
      cBg = 0xFF050506; cFg = 0xFFF4F1EA; cDim = 0xFF8E887E; cTile = 0xFF121215; cTint = 0x16FFFFFF;
      cCard = 0xFF121216; cAccent = 0xFFF5A623; cAccentText = 0xFF0A0804; cBorder = 0x38F5A623;
    } else if (style == Style.XMB) {
      cBg = 0xFF06162E; cFg = 0xFFF2F9FF; cDim = 0xFF8EC5E8; cTile = 0xFF0B2545; cTint = 0x208CD8FF;
      cCard = 0x1A8CD8FF; cAccent = 0xFF56CCF2; cAccentText = 0xFF041426; cBorder = 0x4456CCF2;
    } else if (style == Style.RETRO) {
      cBg = 0xFF050E0B; cFg = 0xFFD8FFE8; cDim = 0xFF5BB882; cTile = 0xFF0A1713; cTint = 0x1A39FF88;
      cCard = 0xFF0A1A15; cAccent = 0xFF39FF88; cAccentText = 0xFF04120B; cBorder = 0x4839FF88;
    } else if (style == Style.NORDIC) {
      cBg = 0xFFF5F1EA; cFg = 0xFF232523; cDim = 0xFF7B766E; cTile = 0xFFFCFBF8; cTint = 0xC8FCFBF8;
      cCard = 0xE6FCFBF8; cAccent = 0xFFD96B43; cAccentText = 0xFFFFFFFF; cBorder = 0x26D96B43;
    } else {
      cBg = dark ? 0xFF08090D : 0xFFF2F3F7; cFg = dark ? 0xFFF6F7FA : 0xFF0C0D12; cDim = dark ? 0xFF8E93A2 : 0xFF686D7C;
      cTile = dark ? 0xFF171920 : 0xFFFFFFFF; cTint = dark ? 0x18FFFFFF : 0x92FFFFFF;
      cCard = dark ? 0x14FFFFFF : 0xB8FFFFFF; cAccent = dark ? 0xFFF6F7FA : 0xFF11131A; cAccentText = dark ? 0xFF0C0D12 : 0xFFFFFFFF;
      cBorder = dark ? 0x22FFFFFF : 0x14000000;
    }
    wall = null;
    Sfx.ensureStyle(style);
    boolean bgmOk = resumedActive && (onboarding == null || !onboarding.active || onboarding.wantsBgm());
    Sfx.syncBgm(c, bgmOk, wiiPrev != null);
    ui.removeCallbacks(tick);
    if (resumedActive) ui.post(tick);
  }

  @Override protected void onSizeChanged(int w, int h, int ow, int oh) { S = w / 1920f; }

  void makeWall() {
    if (style == Style.APPLE_TV) wall = Gfx.appleTvWallpaper(1000, 562);
    else if (style == Style.WII) wall = Gfx.wiiWallpaper(1000, 562);
    else if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) wall = Gfx.carouselDarkWallpaper(1000, 562);
    else if (style == Style.NOIR) wall = Gfx.noirWallpaper(1000, 562);
    else if (style == Style.XMB) wall = Gfx.xmbWallpaper(1000, 562);
    else if (style == Style.RETRO) wall = Gfx.retroWallpaper(1000, 562);
    else if (style == Style.NORDIC) wall = Gfx.nordicWallpaper(1000, 562);
    else wall = Gfx.wallpaper(1000, 580, dark, wallStyle);
    wallBlur = Gfx.blur(wall, 125, 72, 3, 3, false);
    wallSh = new BitmapShader(wallBlur, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
  }

  // ---------- data ----------
  void reloadSoon() { ui.removeCallbacks(reloadR); ui.postDelayed(reloadR, 700); }
  void reload() {
    final int g = ++gen; final Context c = ctx().getApplicationContext();
    new Thread(() -> {
      final ArrayList<Item> a = Sys.apps(c), in = Sys.inputs(c); final HashMap<String, Long> u = Sys.usage(c);
      ui.post(() -> { if (g != gen) return; apps = a; inputs = in; used = u; loading = false; rebuild(); });
    }).start();
  }
  Item byPkg(String p) { for (Item i : apps) if (i.pkg.equals(p)) return i; return null; }

  /** Pre-built ordered items cache for Wii Menu & Apple TV (ZERO per-frame allocations -> 60fps!). */
  ArrayList<Item> wiiItems() { return orderedCache; }
  ArrayList<Item> tvosDockItems() { return tvDockCache; }
  ArrayList<Item> tvosGridItems() { return tvGridCache; }

  void rebuildOrderedCache() {
    ArrayList<Item> out = new ArrayList<>();
    HashSet<String> seen = new HashSet<>();
    for (String p : Prefs.list(ctx(), "fav")) {
      Item i = byPkg(p);
      if (i != null && shown.contains(i) && seen.add(i.id)) out.add(i);
    }
    for (Item i : shown) if (seen.add(i.id)) out.add(i);
    for (Item i : inputs) if (seen.add(i.id)) out.add(i);
    orderedCache = out;
    tvDockCache = new ArrayList<>();
    tvGridCache = new ArrayList<>();
    for (int i = 0; i < out.size(); i++) {
      if (i < 6) tvDockCache.add(out.get(i));
      else tvGridCache.add(out.get(i));
    }
    if (tvGridCache.isEmpty() && !out.isEmpty()) tvGridCache.addAll(out);
    if (tvRow == 0) tvCol = Math.max(0, Math.min(tvCol, Math.max(0, tvDockCache.size() - 1)));
    else if (tvRow > 0) {
      int maxR = Math.max(0, (tvGridCache.size() + 5) / 6);
      if (maxR == 0) { tvRow = 0; tvCol = Math.max(0, Math.min(tvCol, Math.max(0, tvDockCache.size() - 1))); }
      else {
        tvRow = Math.min(tvRow, maxR);
        int rowStart = (tvRow - 1) * 6;
        int rowLen = Math.min(6, Math.max(1, tvGridCache.size() - rowStart));
        tvCol = Math.max(0, Math.min(tvCol, rowLen - 1));
      }
    }
  }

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
    if (!Prefs.b(c, "cp_fav_init", false) && byPkg(Sys.COMPASSPLATE_PKG) != null) {
      ArrayList<String> f = Prefs.list(c, "fav");
      if (!f.contains(Sys.COMPASSPLATE_PKG) && !hidden.contains(Sys.COMPASSPLATE_PKG)) { f.add(0, Sys.COMPASSPLATE_PKG); Prefs.putList(c, "fav", f); }
      Prefs.put(c, "cp_fav_init", true);
    }
    HashMap<String, Integer> cols = new HashMap<>(); for (Row r : rows) cols.put(r.title, r.col);
    rows = new ArrayList<>();
    Row fv = new Row("Favorites"); for (String p : Prefs.list(c, "fav")) { Item i = byPkg(p); if (i != null && shown.contains(i)) fv.items.add(i); } if (!fv.items.isEmpty()) rows.add(fv);
    Row rc = new Row("Recent"); ArrayList<Item> byUse = new ArrayList<>(); for (Item i : shown) if (used.containsKey(i.pkg) && !(i.sys && i.banner == null)) byUse.add(i);
    Collections.sort(byUse, (x, y) -> Long.compare(used.get(y.pkg), used.get(x.pkg)));
    for (Item i : byUse) if (rc.items.size() < 10) rc.items.add(i);
    if (rc.items.isEmpty()) for (String p : Prefs.list(c, "recent")) { Item i = byPkg(p); if (i != null && shown.contains(i)) rc.items.add(i); }
    if (!rc.items.isEmpty()) rows.add(rc);
    if (!inputs.isEmpty()) { Row r = new Row("Inputs"); r.items.addAll(inputs); rows.add(r); }
    Row all = new Row("All apps"); all.items.addAll(shown); if (!all.items.isEmpty()) rows.add(all);
    for (Row r : rows) { Integer cc = cols.get(r.title); r.col = cc == null ? 0 : Math.min(cc, r.items.size() - 1); }
    if (keep != null) {
      int best = -1;
      for (int i = 0; i < rows.size(); i++) {
        int j = rows.get(i).items.indexOf(keep);
        if (j >= 0 && (best < 0 || rows.get(i).title.equals(keepRow))) { best = i; rows.get(i).col = j; }
      }
      if (best >= 0) hRow = best;
      int ai = shown.indexOf(keep); if (ai >= 0) aIdx = ai;
    }
    hRow = Math.max(0, Math.min(hRow, Math.max(0, rows.size() - 1)));
    aIdx = Math.max(0, Math.min(aIdx, Math.max(0, shown.size() - 1)));
    rebuildOrderedCache();
    if (tab == T_SET) buildSettings();
    search(); syncCarousel(true); updateWiiHand(true); kick();
  }

  void listToggle(String key, String pkg, boolean front) {
    ArrayList<String> l = Prefs.list(ctx(), key); boolean had = l.remove(pkg);
    if (front) l.add(0, pkg); else if (!had) l.add(pkg);
    while (l.size() > 12 && "recent".equals(key)) l.remove(l.size() - 1);
    Prefs.putList(ctx(), key, l);
  }

  // ---------- lifecycle ----------
  void resumed() {
    resumedActive = true;
    loadPrefs();
    refreshUsage(); launch.snap(0);
    ui.removeCallbacks(tick); ui.post(tick);
    if (tab == T_SET) buildSettings();
    boolean bgmOk = onboarding == null || !onboarding.active || onboarding.wantsBgm();
    Sfx.syncBgm(ctx(), bgmOk, wiiPrev != null);
    kick();
  }
  void paused() {
    resumedActive = false;
    ui.removeCallbacks(tick);
    Sfx.syncBgm(ctx(), false, false);
  }
  void goHome() {
    if (overlay != 0) { overlay = 0; snap = null; }
    wiiPrev = null; wiiPrevLast = null; wiiPrevP.snap(0); wiiZone = 0;
    tvRow = 0; tvCol = 0; tvSideIdx = 1; tvSideOpen = false; tvScrollY.snap(0); tvSideP.snap(0);
    setTab(0); zone = 1; hRow = 0; xmbCat = 0; xmbCatX.snap(0); xmbRowY.snap(0);
    for (Row r : rows) r.col = 0;
    wiiPage = 0; wiiRow = 0; wiiCol = 0; wiiPageX.snap(0);
    boolean bgmOk = resumedActive && (onboarding == null || !onboarding.active || onboarding.wantsBgm());
    Sfx.syncBgm(ctx(), bgmOk, false);
    syncCarousel(true); updateWiiHand(true); focusChanged(); kick();
  }
  void kick() { invalidate(); }
  void say(String s) { toast = s; toastA.set(1); ui.removeCallbacks(toastOff); ui.postDelayed(toastOff, 2400); kick(); }

  // ---------- focus ----------
  Item focusItem() {
    if (tab == 0) {
      if (style == Style.APPLE_TV) {
        if (tvSideOpen) {
          int pi = tvSideIdx - 6;
          return pi >= 0 && pi < tvDockCache.size() ? tvDockCache.get(pi) : null;
        }
        if (tvRow < 0) return null;
        if (tvRow == 0) return tvCol >= 0 && tvCol < tvDockCache.size() ? tvDockCache.get(tvCol) : null;
        int idx = (tvRow - 1) * 6 + tvCol;
        return idx >= 0 && idx < tvGridCache.size() ? tvGridCache.get(idx) : null;
      }
      if (style == Style.WII) {
        if (wiiPrev != null) return wiiPrev;
        if (wiiZone == 1) return null;
        ArrayList<Item> list = wiiItems();
        int idx = wiiPage * 12 + wiiRow * 4 + wiiCol;
        return idx >= 0 && idx < list.size() ? list.get(idx) : null;
      }
      if (style == Style.XMB) {
        if (xmbCat < rows.size()) { Row r = rows.get(xmbCat); return r.items.isEmpty() ? null : r.items.get(Math.min(r.col, r.items.size() - 1)); }
        return null;
      }
      if (!rows.isEmpty()) { Row r = rows.get(hRow); return r.items.isEmpty() ? null : r.items.get(Math.min(r.col, r.items.size() - 1)); }
    }
    if (tab == 1 && !shown.isEmpty()) return shown.get(aIdx);
    if (tab == T_SEARCH && qZone == 1 && !results.isEmpty()) return results.get(Math.min(qIdx, results.size() - 1));
    return null;
  }

  void syncCarousel(boolean snap) {
    if (rows.isEmpty()) return;
    Row r = rows.get(Math.min(hRow, rows.size() - 1));
    if (snap) carPos.snap(r.col); else carPos.set(r.col);
  }

  void updateWiiHand(boolean snap) {
    float tx, ty;
    if (wiiZone == 0) {
      tx = 152 + wiiCol * (376 + 34) + 318;
      ty = 76 + wiiRow * (196 + 26) + 144;
    } else {
      tx = wiiDock == 0 ? 205 : wiiDock == 1 ? 386 : 1735;
      ty = wiiDock == 1 ? 964 : 935;
    }
    if (snap) { wiiHandX.snap(tx); wiiHandY.snap(ty); } else { wiiHandX.set(tx); wiiHandY.set(ty); }
  }

  void focusChanged() {
    int lt = zone == 0 && bar < NT ? bar : tab;
    lensX.set(tabX[lt] + tabW[lt] / 2); lensW.set(tabW[lt] - 12);
    if (lensW.x == 0) { lensX.snap(lensX.target); lensW.snap(lensW.target); }
    float fx = 960, fy = 540;
    if (tab == 0) {
      if (style == Style.APPLE_TV) {
        tvSideP.set(tvSideOpen ? 1f : 0f);
        if (tvRow <= 0) tvScrollY.set(0f);
        else tvScrollY.set(840f + Math.max(0, tvRow - 2) * 240f);
        Item it = focusItem();
        if (it != null && it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
        fx = tvSideOpen ? 240 : (tvRow < 0 ? 1732 : 240 + tvCol * 286);
        fy = tvRow < 0 ? 70 : tvRow == 0 ? 786 : 420;
      } else if (style == Style.WII) {
        wiiPageX.set(wiiPage);
        updateWiiHand(false);
        fx = wiiHandX.target; fy = wiiHandY.target;
      } else if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) {
        syncCarousel(false);
        carNavA.set(zone == 0 ? 1 : 0);
        Item it = focusItem(); if (it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
        fx = 960 + (carPos.target - Math.max(0, rows.isEmpty() ? 0 : rows.get(hRow).items.size() / 2f)) * 40f;
        fy = 820;
      } else if (style == Style.XMB) {
        xmbCatX.set(xmbCat);
        int rowCol = xmbCat < rows.size() ? rows.get(xmbCat).col : 0;
        xmbRowY.set(rowCol);
        Item it = focusItem(); if (it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
        fx = 480; fy = 560;
      } else {
        hY.set(hRow * 300);
        for (Row r : rows) r.sx.set(Math.max(0, (r.col - 4) * 360));
        Item it = focusItem(); if (it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
        if (!rows.isEmpty()) { Row r = rows.get(hRow); fx = 240 + r.col * 360 - r.sx.target; fy = 690; }
      }
    } else if (tab == 1) {
      int row = aIdx / 5; aY.set(row == 0 ? 0 : row * 270 - 100);
      fx = 240 + (aIdx % 5) * 360; fy = 410 + row * 270 - aY.target;
    } else if (tab == T_SEARCH) {
      int row = qIdx / 5; qY.set(qZone == 0 || row == 0 ? 0 : row * 270 - 100);
      fx = qZone == 0 ? 500 : 240 + (qIdx % 5) * 360; fy = qZone == 0 ? 206 : 420 + row * 270 - qY.target;
    } else {
      sCatHi.set(sCatIdx * 76f);
      sPaneA.set(sPane == 1 ? 1f : 0f);
      float rowPitch = "Style".equals(page) ? 84f : 84f;
      sHi.set(sIdx * rowPitch);
      float maxVisible = "Style".equals(page) ? 336f : 504f;
      sY.set(Math.max(0, sIdx * rowPitch - maxVisible));
      fx = sPane == 0 ? 300 : 1280; fy = 350 + sIdx * rowPitch - sY.target;
    }
    if (zone == 0) fy = 75;
    barV.set(zone == 0 || tab == T_SET || tab == T_SEARCH || (tab == 1 && aIdx < 5) || tab == 0 ? 1 : 0);
    wx.set(-(fx - 960) * .022f); wy.set(-(fy - 540) * .022f);
    Item fi = zone == 1 ? focusItem() : null;
    if (fi != lastFocus) { lastFocus = fi; sweep.snap(0); sweep.set(1); }
    kick();
  }

  void setTab(int t) {
    if (t != tab) {
      tab = t; fade.snap(0); fade.set(1);
      if (t == T_SET) {
        pages.clear(); sPane = 0; sCatIdx = 0; page = sCats.get(0).name; sIdx = 0; buildSettings();
      }
      if (t == 0) { wiiPrev = null; wiiPrevLast = null; wiiPrevP.snap(0); Sfx.syncBgm(ctx(), resumedActive, false); }
    }
  }

  // ---------- keys ----------
  boolean key(int k, KeyEvent e) {
    if (onboarding != null && onboarding.active && !onboarding.testingLive) {
      return onboarding.key(k, e);
    }
    if (onboarding != null && onboarding.active && onboarding.testingLive) {
      boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
      boolean back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B;
      boolean menu = k == KeyEvent.KEYCODE_MENU;
      if (back || menu || (ok && !(style == Style.WII && wiiPrev == null))) {
        return onboarding.key(k, e);
      }
    }
    int before = sig(), ov = overlay;
    boolean hadWiiPrev = wiiPrev != null;
    int prevWiiPage = wiiPage;
    boolean r = key0(k, e); if (!r) return false;
    if (onboarding != null && onboarding.active && onboarding.testingLive && tab != 0) { tab = 0; zone = 1; focusChanged(); }
    boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
    if (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B) {
      Sfx.play((ov != 0 || hadWiiPrev) ? Sfx.CLOSE : Sfx.BACK);
    } else if (ok) {
      if (style == Style.WII && !hadWiiPrev && wiiPrev != null) Sfx.play(Sfx.OPEN);
      else if (style == Style.WII && hadWiiPrev && wiiPrev == null && launch.target > 0) { /* 02. Channel Intro.mp3 plays inside open() */ }
      else Sfx.play(Sfx.SELECT);
    } else if (k == KeyEvent.KEYCODE_MENU) {
      Sfx.play(overlay != 0 ? Sfx.OPEN : Sfx.CLOSE);
    } else if (style == Style.WII && wiiPage != prevWiiPage) {
      Sfx.play(Sfx.PAGE);
    } else {
      boolean moved = sig() != before;
      Sfx.play(moved ? Sfx.TICK : Sfx.BUMP, moved ? .92f : .55f);
      if (moved && zone == 1 && overlay == 0 && tab < 2) {
        if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT)
          tilt.v += (k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1) * (style == Style.APPLE_TV ? 11.5f : 8.5f);
        if (style == Style.APPLE_TV && !tvSideOpen && (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN))
          tvTiltY.v += (k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1) * 9.5f;
      }
    }
    return true;
  }

  int sig() {
    return Objects.hash(qIdx, qZone, tab, zone, bar, hRow, xmbCat,
      rows.isEmpty() ? 0 : rows.get(Math.min(style == Style.XMB ? Math.min(xmbCat, rows.size() - 1) : hRow, rows.size() - 1)).col,
      aIdx, sIdx, sCatIdx, sPane, overlay, ovIdx, kbR, kbC, page,
      wiiPage, wiiRow, wiiCol, wiiZone, wiiDock, wiiPrev != null ? wiiPrev.id : "", wiiPrevBtn,
      tvRow, tvCol, tvSideIdx, tvSideOpen);
  }

  boolean key0(int k, KeyEvent e) {
    boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
    boolean back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B, menu = k == KeyEvent.KEYCODE_MENU;
    int dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0,
      dy = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
    if (!(ok || back || menu || dx != 0 || dy != 0)) return false;
    if (intro) { intro = false; kick(); return true; }
    if (launch.target > 0) return true;
    if (overlay != 0) { keyOverlay(ok, back, menu, dx, dy); return true; }

    // --- Apple TV (tvOS) Home Interaction ---
    if (tab == 0 && style == Style.APPLE_TV) {
      return keyAppleTv(ok, back, menu, dx, dy);
    }

    // --- Wii Menu Home Interaction ---
    if (tab == 0 && style == Style.WII) {
      return keyWii(ok, back, menu, dx, dy);
    }

    // --- PS XMB CrossMediaBar Home Interaction ---
    if (tab == 0 && style == Style.XMB) {
      return keyXmb(ok, back, menu, dx, dy);
    }

    if (menu) {
      Item it = zone == 1 ? focusItem() : null;
      if (it != null && it.kind == 0) openMenu(it); else openCC();
      return true;
    }

    // --- Cinema Noir Vertical Left Rail (zone == 0) ---
    if (style == Style.NOIR && zone == 0) {
      if (dy != 0) { bar = Math.max(0, Math.min(NT, bar + dy)); if (bar < NT) setTab(bar); }
      else if (dx > 0 || (ok && bar < NT)) zone = 1;
      else if (ok) openCC();
      else if (back && tab != 0) { setTab(0); bar = 0; }
      focusChanged(); return true;
    }

    // --- Standard Horizontal Top Bar (zone == 0) ---
    if (zone == 0) {
      if (dx != 0) { bar = Math.max(0, Math.min(NT, bar + dx)); if (bar < NT) setTab(bar); }
      else if (dy > 0 || (ok && bar < NT)) zone = 1;
      else if (ok) openCC();
      else if (back) { if (tab != 0) { setTab(0); bar = 0; } else zone = 1; }
      focusChanged(); return true;
    }

    // --- Settings Split-Pane Navigation ---
    if (tab == T_SET) {
      return keySettings(ok, back, dx, dy);
    }

    if (back) {
      if (style == Style.WII || style == Style.APPLE_TV) { setTab(0); zone = 1; bar = 0; }
      else { zone = 0; bar = tab; }
      focusChanged(); return true;
    }

    if (tab == 0) {
      if (rows.isEmpty()) { if (dy < 0 || (style == Style.NOIR && dx < 0)) { zone = 0; bar = 0; } focusChanged(); return true; }
      Row r = rows.get(hRow);
      if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) {
        if (dx != 0) r.col = Math.max(0, Math.min(r.items.size() - 1, r.col + dx));
        if (dy < 0) { zone = 0; bar = 0; }
        if (dy > 0 && rows.size() > 1) { hRow = (hRow + 1) % rows.size(); syncCarousel(false); }
        if (ok && !r.items.isEmpty()) open(r.items.get(r.col), 800, 700);
      } else {
        if (style == Style.NOIR && dx < 0 && r.col == 0) { zone = 0; bar = 0; focusChanged(); return true; }
        if (dx != 0) r.col = Math.max(0, Math.min(r.items.size() - 1, r.col + dx));
        if (dy < 0) { if (hRow == 0) { zone = 0; bar = 0; } else hRow--; }
        if (dy > 0 && hRow < rows.size() - 1) hRow++;
        if (dy != 0 && zone == 1) {
          Row n = rows.get(hRow);
          float x = 80 + r.col * 360 - r.sx.target;
          n.col = Math.max(0, Math.min(n.items.size() - 1, Math.round((x - 80 + n.sx.target) / 360f)));
        }
        if (ok) { Row n = rows.get(hRow); open(n.items.get(n.col), 80 + n.col * 360 - n.sx.x, 600); }
      }
    } else if (tab == 1) {
      int n = shown.size();
      if (style == Style.NOIR && dx < 0 && aIdx % 5 == 0) { zone = 0; bar = 1; focusChanged(); return true; }
      if (dx != 0 && n > 0) aIdx = Math.max(0, Math.min(n - 1, aIdx + dx));
      if (dy < 0) { if (aIdx < 5) { zone = 0; bar = 1; } else aIdx -= 5; }
      if (dy > 0 && aIdx + 5 < n) aIdx += 5; else if (dy > 0 && aIdx / 5 < (n - 1) / 5) aIdx = n - 1;
      if (ok && n > 0) open(shown.get(aIdx), 80 + (aIdx % 5) * 360, 320 + (aIdx / 5) * 270 - aY.x);
    } else if (tab == T_SEARCH) {
      int n = results.size();
      if (qZone == 0) {
        if (dy < 0 || (style == Style.NOIR && dx < 0)) { zone = 0; bar = T_SEARCH; }
        else if (dy > 0 && n > 0) { qZone = 1; qIdx = 0; }
        else if (ok) openSearchKb();
      } else {
        if (style == Style.NOIR && dx < 0 && qIdx % 5 == 0) { zone = 0; bar = T_SEARCH; focusChanged(); return true; }
        if (dx != 0) qIdx = Math.max(0, Math.min(n - 1, qIdx + dx));
        if (dy < 0) { if (qIdx < 5) qZone = 0; else qIdx -= 5; }
        if (dy > 0 && qIdx + 5 < n) qIdx += 5;
        if (ok && n > 0) open(results.get(qIdx), 80 + (qIdx % 5) * 360, 330 + (qIdx / 5) * 270 - qY.x);
      }
    }
    focusChanged(); return true;
  }

  boolean keyAppleTv(boolean ok, boolean back, boolean menu, int dx, int dy) {
    if (menu) {
      Item it = focusItem();
      if (it != null && it.kind == 0) openMenu(it); else openCC();
      return true;
    }

    // Floating Translucent Left Sidebar open (Image 2!)
    if (tvSideOpen) {
      int pinCount = Math.min(3, tvDockCache.size());
      int maxIdx = 6 + pinCount - 1;
      if (back || dx > 0) {
        tvSideOpen = false; tvSideP.set(0); Sfx.play(Sfx.CLOSE); focusChanged(); return true;
      }
      if (dy != 0) tvSideIdx = Math.max(0, Math.min(maxIdx, tvSideIdx + dy));
      if (ok) {
        tvSideOpen = false; tvSideP.set(0);
        if (tvSideIdx == 0) { setTab(T_SEARCH); zone = 1; bar = T_SEARCH; qZone = 0; }
        else if (tvSideIdx == 1) { tvRow = 0; tvCol = 0; }
        else if (tvSideIdx == 2) {
          if (!tvGridCache.isEmpty()) { tvRow = 1; tvCol = 0; }
          else { setTab(1); zone = 1; bar = 1; }
        } else if (tvSideIdx == 3) {
          if (HomeService.inst != null) HomeService.inst.showPanel(Panel.INPUTS); else openCC();
        } else if (tvSideIdx == 4) { openCC(); }
        else if (tvSideIdx == 5) { openSettings(); }
        else {
          int pi = tvSideIdx - 6;
          if (pi >= 0 && pi < tvDockCache.size()) open(tvDockCache.get(pi), 180, 520);
        }
      }
      focusChanged(); return true;
    }

    // Top-right Status Pill focused (tvRow == -1)
    if (tvRow < 0) {
      if (dy > 0 || back) { tvRow = 0; tvCol = Math.min(tvCol, Math.max(0, tvDockCache.size() - 1)); }
      else if (dx < 0) { tvSideOpen = true; tvSideIdx = 1; tvSideP.set(1); Sfx.play(Sfx.OPEN); }
      else if (ok) { openCC(); return true; }
      focusChanged(); return true;
    }

    // Main Dock (tvRow == 0) & Full-Screen 6-Column Grid (tvRow >= 1)
    int dockN = tvDockCache.size();
    int gridN = tvGridCache.size();
    int gridRows = (gridN + 5) / 6;

    if (back) {
      if (tvRow > 0 || tvCol > 0) { tvRow = 0; tvCol = 0; focusChanged(); return true; }
      return true;
    }
    if (dx < 0) {
      if (tvCol > 0) tvCol--;
      else { tvSideOpen = true; tvSideIdx = tvRow == 0 ? 1 : 2; tvSideP.set(1); Sfx.play(Sfx.OPEN); }
    } else if (dx > 0) {
      if (tvRow == 0) { if (tvCol < dockN - 1) tvCol++; }
      else {
        int rowLen = Math.min(6, gridN - (tvRow - 1) * 6);
        if (tvCol < rowLen - 1) tvCol++;
      }
    }
    if (dy < 0) {
      if (tvRow == 0) tvRow = -1; // Focus top-right status pill / Control Center!
      else if (tvRow == 1) { tvRow = 0; tvCol = Math.min(tvCol, Math.max(0, dockN - 1)); }
      else { tvRow--; }
    } else if (dy > 0) {
      if (tvRow == 0 && gridN > 0) {
        tvRow = 1; tvCol = Math.min(tvCol, Math.min(6, gridN) - 1);
      } else if (tvRow > 0 && tvRow < gridRows) {
        tvRow++;
        int rowLen = Math.min(6, gridN - (tvRow - 1) * 6);
        tvCol = Math.min(tvCol, Math.max(0, rowLen - 1));
      }
    }
    if (ok) {
      Item it = focusItem();
      if (it != null) {
        float x = 112 + tvCol * 286;
        float y = tvRow == 0 ? (709 - tvScrollY.x) : (948 + (tvRow - 1) * 240 - tvScrollY.x);
        open(it, x, y);
      }
    }
    focusChanged(); return true;
  }

  boolean keyWii(boolean ok, boolean back, boolean menu, int dx, int dy) {
    ArrayList<Item> list = wiiItems();
    int totalPages = Math.max(1, (list.size() + 11) / 12);

    // Channel Preview Modal open (Image 2)
    if (wiiPrev != null) {
      if (back) { wiiPrev = null; wiiPrevP.set(0); Sfx.syncBgm(ctx(), resumedActive, false); kick(); return true; }
      if (dx != 0) { wiiPrevBtn = dx < 0 ? 0 : 1; kick(); return true; }
      if (dy != 0 && !list.isEmpty()) {
        int cur = list.indexOf(wiiPrev);
        int nxt = (cur + (dy > 0 ? 1 : -1) + list.size()) % list.size();
        wiiPrev = wiiPrevLast = list.get(nxt); loadBig(wiiPrev);
        wiiPage = nxt / 12; wiiRow = (nxt % 12) / 4; wiiCol = nxt % 4; wiiPageX.set(wiiPage);
        StylesUI.wiiSlotRect(wiiCol, wiiRow, 0, wiiFrom);
        Sfx.play(Sfx.PAGE); kick(); return true;
      }
      if (ok) {
        if (wiiPrevBtn == 0) { wiiPrev = null; wiiPrevP.set(0); Sfx.syncBgm(ctx(), resumedActive, false); kick(); }
        else { Item target = wiiPrev; wiiPrev = null; wiiPrevLast = null; wiiPrevP.snap(0); open(target, 760, 420); }
        return true;
      }
      if (menu && wiiPrev.kind == 0) { openMenu(wiiPrev); return true; }
      return true;
    }

    if (menu) {
      Item it = focusItem();
      if (it != null && it.kind == 0) openMenu(it); else openCC();
      return true;
    }

    if (wiiZone == 1) { // Wavy Bottom Dock (0 = Wii Settings, 1 = SD Search, 2 = Control Center)
      if (dx != 0) wiiDock = Math.max(0, Math.min(2, wiiDock + dx));
      if (dy < 0 || back) { wiiZone = 0; wiiRow = 2; }
      if (ok) {
        if (wiiDock == 0) { setTab(T_SET); zone = 1; bar = T_SET; }
        else if (wiiDock == 1) { setTab(T_SEARCH); zone = 1; bar = T_SEARCH; qZone = 0; }
        else openCC();
      }
      focusChanged(); return true;
    }

    // Channel Grid (4x3)
    if (dx > 0) {
      if (wiiCol < 3) wiiCol++;
      else if (wiiPage < totalPages - 1) { wiiPage++; wiiCol = 0; }
    } else if (dx < 0) {
      if (wiiCol > 0) wiiCol--;
      else if (wiiPage > 0) { wiiPage--; wiiCol = 3; }
    }
    if (dy < 0 && wiiRow > 0) wiiRow--;
    else if (dy > 0) {
      if (wiiRow < 2) wiiRow++;
      else { wiiZone = 1; wiiDock = wiiCol == 0 ? 0 : wiiCol == 1 ? 1 : 2; }
    }
    if (ok) {
      Item it = focusItem();
      if (it != null) {
        StylesUI.wiiSlotRect(wiiCol, wiiRow, 0, wiiFrom);
        wiiPrev = wiiPrevLast = it; wiiPrevBtn = 1; wiiPrevP.snap(0); wiiPrevP.set(1); loadBig(it);
        Sfx.syncBgm(ctx(), resumedActive, true); // Play 06. Shop Channel Title.mp3 @ 45%
      }
    }
    focusChanged(); return true;
  }

  boolean keyXmb(boolean ok, boolean back, boolean menu, int dx, int dy) {
    int nRows = rows.size(), totalCats = nRows + 3;
    if (menu) {
      Item it = focusItem();
      if (it != null && it.kind == 0) openMenu(it); else openCC();
      return true;
    }
    if (dx != 0) {
      xmbCat = Math.max(0, Math.min(totalCats - 1, xmbCat + dx));
      if (xmbCat < nRows) xmbRowY.snap(rows.get(xmbCat).col);
    }
    if (dy != 0 && xmbCat < nRows) {
      Row r = rows.get(xmbCat);
      if (!r.items.isEmpty()) r.col = Math.max(0, Math.min(r.items.size() - 1, r.col + dy));
    }
    if (back && xmbCat != 0) xmbCat = 0;
    if (ok) {
      if (xmbCat < nRows) {
        Row r = rows.get(xmbCat);
        if (!r.items.isEmpty()) open(r.items.get(r.col), 420, 500);
      } else if (xmbCat == nRows) { setTab(T_SEARCH); zone = 1; bar = T_SEARCH; qZone = 0; }
      else if (xmbCat == nRows + 1) { openSettings(); }
      else openCC();
    }
    focusChanged(); return true;
  }

  boolean keySettings(boolean ok, boolean back, int dx, int dy) {
    if (sPane == 0) { // Left Category Sidebar
      if (back) {
        if (style == Style.WII || style == Style.APPLE_TV) { setTab(0); zone = 1; bar = 0; }
        else { zone = 0; bar = T_SET; }
        focusChanged(); return true;
      }
      if (dy != 0) {
        int nxt = sCatIdx + dy;
        if (nxt < 0) {
          if (style == Style.WII) sCatIdx = 0;
          else { zone = 0; bar = T_SET; }
        } else if (nxt < sCats.size()) {
          sCatIdx = nxt; pages.clear(); page = sCats.get(sCatIdx).name; sIdx = 0; buildSettings();
        }
      } else if (dx < 0 && style == Style.NOIR) {
        zone = 0; bar = T_SET;
      } else if (dx > 0 || ok) {
        if (!sOpts.isEmpty()) { sPane = 1; sIdx = 0; while (sIdx < sOpts.size() - 1 && sOpts.get(sIdx).hdr) sIdx++; }
      }
      focusChanged(); return true;
    }

    // Right Options Pane
    if (back) {
      if (!pages.isEmpty()) { page = pages.remove(pages.size() - 1); sIdx = 0; buildSettings(); }
      else sPane = 0;
      focusChanged(); return true;
    }
    if (dx < 0) {
      if (!pages.isEmpty()) { page = pages.remove(pages.size() - 1); sIdx = 0; buildSettings(); }
      else sPane = 0;
      focusChanged(); return true;
    }
    if (dy != 0) {
      int j = sIdx + dy;
      while (j >= 0 && j < sOpts.size() && sOpts.get(j).hdr) j += dy;
      if (j < 0 && style != Style.WII) { zone = 0; bar = T_SET; }
      else if (j >= 0 && j < sOpts.size()) sIdx = j;
    }
    if ((ok || dx > 0) && !sOpts.isEmpty() && sIdx < sOpts.size()) {
      Opt o = sOpts.get(sIdx);
      if (o.run != null && (ok || (!o.nav && o.styleIdx < 0))) o.run.run();
    }
    focusChanged(); return true;
  }

  void keyOverlay(boolean ok, boolean back, boolean menu, int dx, int dy) {
    if (overlay == 3) { kbNav(ok, back, menu, dx, dy); return; }
    if (back || menu) { closeOverlay(); return; }
    int n = ovOpts.size(); if (n == 0) return;
    if (dy != 0) ovIdx = Math.max(0, Math.min(n - 1, ovIdx + dy));
    Opt o = ovOpts.get(ovIdx);
    if (overlay == 1 && "Volume".equals(o.label) && dx != 0) {
      AudioManager am = (AudioManager) ctx().getSystemService(Context.AUDIO_SERVICE);
      am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dx > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
    } else if (ok && o.run != null) o.run.run();
    ovHi.set(ovIdx); kick();
  }

  // ---------- actions ----------
  void open(final Item it, float x, float y) {
    if (it.kind == 0) listToggle("recent", it.pkg, true);
    if (style == Style.WII) Sfx.playWiiLaunch(ctx()); // 02. Channel Intro.mp3 plays cleanly on Wii app launch!
    launchItem = it; lFrom.set(x, y, x + 320, y + 180); launch.snap(0); launch.set(1); kick();
    ui.postDelayed(() -> {
      if (!Sys.launch(act, it)) {
        launch.snap(0);
        say(it.kind == 1 ? "Couldn't switch input. Opening Fire TV Home" : "Couldn't open " + it.label);
        if (it.kind == 1) Sys.stockHome(act);
      }
      ui.postDelayed(() -> { launch.snap(0); kick(); }, 1500);
    }, style == Style.WII ? 420 : (reduced ? 0 : 170));
  }

  void makeSnap() {
    try {
      snap = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888); Canvas sc = new Canvas(snap); sc.scale(.25f, .25f);
      float d = dt; dt = 0; boolean an = anim; drawScene(sc); dt = d; anim = an;
      snap = Gfx.blur(snap, 480, 270, 5, 3, false);
      snapSh = new BitmapShader(snap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP); snapM.setScale(4, 4);
    } catch (Throwable t) { snap = null; snapSh = null; }
  }

  void showOverlay(int kind, RectF from, RectF to) {
    ovFrom.set(from); ovTo.set(to); makeSnap(); overlay = kind; ovIdx = 0; ovHi.snap(0);
    ovP.snap(0); ovP.set(1); closing = false; kick();
  }
  void closeOverlay() { closing = true; ovP.set(0); kick(); }

  void openCC() {
    if (overlay != 0) return;
    if (HomeService.inst != null) { HomeService.inst.showPanel(Panel.SETTINGS); return; }
    final Context c = ctx(); ovOpts.clear();
    ovOpts.add(new Opt("vol", "Volume", () -> { AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); return am.isStreamMute(AudioManager.STREAM_MUSIC) ? "Muted" : (100 * am.getStreamVolume(AudioManager.STREAM_MUSIC) / Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC))) + "%"; },
      () -> ((AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0)));
    ovOpts.add(new Opt("palette", "Style", () -> Style.name(style), () -> applyStyle((style + 1) % Style.COUNT)));
    ovOpts.add(new Opt("shield", "Ad blocker", () -> Sys.dnsName(c), this::cycleDns));
    if (style == Style.VANILLA) ovOpts.add(new Opt(userDark ? "sun" : "moon", "Appearance", () -> userDark ? "Dark" : "Light", () -> setPref("dark", !userDark)));
    ovOpts.add(new Opt("moon", "Sleep", null, () -> { HomeService s = HomeService.inst; if (s == null || !s.sleep()) say("Sleep needs the vanillaOS service. Run the installer"); }));
    for (int i = 0; i < Math.min(3, inputs.size()); i++) {
      final Item in = inputs.get(i);
      ovOpts.add(new Opt("tv", in.label, () -> in.sub, () -> { closeOverlay(); open(in, 1400, 400); }));
    }
    ovOpts.add(new Opt("wifi", "Network", () -> Sys.ip(c), () -> { overlay = 0; snap = null; openPage("Network"); }));
    ovOpts.add(new Opt("gear", "All Settings", null, () -> { overlay = 0; snap = null; openSettings(); }));
    if (style == Style.APPLE_TV) {
      float ccH = Math.min(910f, 224f + ovOpts.size() * 82f + 22f);
      r1.set(1796, 40, 1868, 98); r2.set(1292, 118, 1868, 118 + ccH); showOverlay(1, r1, r2);
    } else {
      r1.set(1792, 43, 1856, 107); r2.set(1310, 32, 1886, 1048); showOverlay(1, r1, r2);
    }
  }

  void openMenu(final Item it) {
    final Context c = ctx(); ovOpts.clear(); ovItem = it; final boolean fav = Prefs.list(c, "fav").contains(it.pkg);
    ovOpts.add(new Opt("play", "Open", null, () -> { overlay = 0; snap = null; wiiPrev = null; wiiPrevP.snap(0); open(it, 760, 450); }));
    ovOpts.add(new Opt("star", fav ? "Remove from Favorites" : "Add to Favorites", null, () -> { listToggle("fav", it.pkg, false); closeOverlay(); rebuild(); say(fav ? "Removed from Favorites" : "Added to Favorites"); }));
    ovOpts.add(new Opt("up", "Move to front", null, () -> { ArrayList<String> o = new ArrayList<>(); for (Item i : shown) o.add(i.pkg); o.remove(it.pkg); o.add(0, it.pkg); Prefs.putList(c, "order", o); if (fav) listToggle("fav", it.pkg, true); closeOverlay(); rebuild(); }));
    ovOpts.add(new Opt("eye", "Hide", null, () -> { listToggle("hidden", it.pkg, false); closeOverlay(); rebuild(); say("Hidden. Restore in Settings → Apps"); }));
    if (it.url == null) {
      ovOpts.add(new Opt("info", "App info", null, () -> { closeOverlay(); Sys.start(c, new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + it.pkg))); }));
      ovOpts.add(new Opt("trash", "Uninstall", null, () -> { closeOverlay(); Sys.start(c, new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + it.pkg))); }));
    }
    float tx = 720, ty = 420;
    if (tab == 0 && style == Style.VANILLA && !rows.isEmpty()) { Row rw = rows.get(hRow); tx = 80 + rw.col * 360 - rw.sx.x; ty = 600; }
    else if (tab == T_SEARCH) { tx = 80 + (qIdx % 5) * 360; ty = 330 + (qIdx / 5) * 270 - qY.x; }
    else if (tab == 1) { tx = 80 + (aIdx % 5) * 360; ty = 320 + (aIdx / 5) * 270 - aY.x; }
    float mh = 148 + ovOpts.size() * 78, mx = tx + 372 + 480 < 1890 ? tx + 372 : Math.max(40, tx - 52 - 480), my = Math.max(120, Math.min(1040 - mh, ty - 60));
    r1.set(tx, ty, tx + 320, ty + 180); r2.set(mx, my, mx + 480, my + mh); showOverlay(2, r1, r2);
  }

  void applyStyle(int st) {
    Style.set(ctx(), st);
    Prefs.saveLocalState(ctx());
    loadPrefs();
    if (overlay != 0) makeSnap();
    if (tab == T_SET) buildSettings();
    Sfx.play(Sfx.SELECT);
    say("Style changed to " + Style.name(st));
    kick();
  }

  void cycleDns() {
    Context c = ctx();
    String cur = Sys.canWrite(c) ? Sys.dnsHost(c) : (Prefs.b(c, "adblock_on", true) ? Prefs.s(c, "adblock_provider", Sys.DNS[1][1]) : "");
    int i = 0; for (int k = 0; k < Sys.DNS.length; k++) if (Sys.DNS[k][1].equals(cur)) i = k;
    String[] n = Sys.DNS[(i + 1) % Sys.DNS.length];
    boolean applied = Sys.setDns(c, n[1]);
    Prefs.saveLocalState(c);
    if (!applied) say("Saved " + n[0] + " · Run installer to grant system DNS access");
    else say(n[1].length() == 0 ? "Ad blocker off" : "Ad blocker on via " + n[0] + " DNS");
  }

  void setPref(String k, boolean v) {
    Prefs.put(ctx(), k, v); Prefs.saveLocalState(ctx()); loadPrefs();
    if (overlay != 0) makeSnap();
    if (tab == T_SET) buildSettings();
    kick();
  }

  // ---------- settings ----------
  Opt add(String l, Val v, Runnable r) { Opt o = new Opt(null, l, v, r); sOpts.add(o); return o; }
  void nav(final String p) { add(p, null, () -> { pages.add(page); page = p; sIdx = 0; buildSettings(); }).nav = true; }
  void toggle(String l, final String k, final boolean d) {
    Opt o = add(l, null, () -> setPref(k, !Prefs.b(ctx(), k, d)));
    o.bval = () -> Prefs.b(ctx(), k, d);
  }
  Val fixed(final String s) { return () -> s; }

  void buildSettings() {
    final Context c = ctx(); sOpts.clear();
    switch (page) {
      case "Style":
        for (int i = 0; i < Style.COUNT; i++) {
          final int idx = i;
          Opt o = add(Style.NAMES[i], () -> style == idx ? "Active" : "", () -> applyStyle(idx));
          o.sub = Style.SUBS[i];
          o.styleIdx = i;
          o.active = (style == i);
        }
        break;
      case "Appearance":
        toggle("Dark appearance (vanillaOS)", "dark", false);
        toggle("Monochrome unfocused tiles", "mono", true);
        toggle("24-hour clock", "h24", true);
        toggle("Reduce motion", "reduced", false);
        toggle("Startup animation", "intro", true);
        add("Play startup animation", null, this::playIntro);
        add("vanillaOS wallpaper", fixed(wallStyle.substring(0, 1).toUpperCase(Locale.US) + wallStyle.substring(1)), () -> {
          String n = "soft".equals(wallStyle) ? "grid" : "grid".equals(wallStyle) ? "plain" : "soft";
          Prefs.put(c, "wall", n); loadPrefs(); buildSettings(); kick();
        });
        break;
      case "Privacy & Shield":
        add("Ad blocker (DNS)", () -> Sys.dnsName(c), this::cycleDns);
        Opt adt = add("Limit ad tracking", null, () -> { if (!Sys.setAdLimited(c, !Sys.adLimited(c))) say("Run the installer to grant access"); });
        adt.bval = () -> Sys.adLimited(c);
        toggle("Block voice / Alexa button", "novoice", true);
        hdr("System shields");
        add("Automatic updates", fixed(Sys.group(c, Sys.OTA)), null);
        add("Alexa voice services", fixed(Sys.group(c, Sys.ALEXA)), null);
        add("Amazon telemetry", fixed(Sys.group(c, Sys.METRICS)), null);
        add("Secure settings access", fixed(Sys.canWrite(c) ? "Granted" : "Run installer"), null);
        break;
      case "Remote & Home":
        toggle("Home button opens vanillaOS", "ovr", true);
        toggle("Hold Home for Control Center", "lhcc", true);
        toggle("Settings key: quick settings", "setcc", true);
        toggle("Recents key: recent apps", "recentkey", true);
        toggle("Input key: inputs panel", "inputkey", true);
        toggle("Voice control (hold mic)", "voice", true);
        toggle("Custom volume overlay", "vhud", true);
        hdr("Service");
        add("vanillaOS service", fixed(HomeService.inst != null ? "Running" : Sys.svcEnabled(c) ? "Enabled" : "Off"), null);
        add("Open classic Fire TV Home", null, () -> Sys.stockHome(c));
        break;
      case "Apps":
        nav("Hidden apps");
        add("Reset favorites", null, () -> { Prefs.put(c, "favinit", false); Prefs.put(c, "cp_fav_init", false); rebuild(); say("Favorites reset"); });
        add("Reset app order", null, () -> { Prefs.put(c, "order", ""); rebuild(); say("Order reset"); });
        add("Clear recents", null, () -> { Prefs.put(c, "recent", ""); rebuild(); say("Recents cleared"); });
        break;
      case "Hidden apps":
        for (final String p : Prefs.list(c, "hidden")) {
          Item i = byPkg(p);
          add(i == null ? p : i.label, fixed("Unhide"), () -> { listToggle("hidden", p, false); rebuild(); buildSettings(); });
        }
        if (sOpts.isEmpty()) add("No hidden apps", null, null);
        break;
      case "System":
        add("Fire TV settings", null, () -> Sys.fireSettings(c));
        add("Android Wi-Fi settings", null, () -> Sys.start(c, new Intent(Settings.ACTION_WIFI_SETTINGS)));
        add("Display & sound (TV)", null, () -> { if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); });
        add("Manage applications", null, () -> Sys.start(c, new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)));
        add("Developer options", null, () -> Sys.start(c, new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)));
        add("Run first-time setup", null, () -> { if (onboarding != null) onboarding.start(); });
        add("Restart vanillaOS", null, act::recreate);
        break;
      case "About":
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(mi);
        StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
        add("vanillaOS", fixed("2.0  ·  Multi-Style Edition"), null);
        add("Active style", fixed(Style.name(style)), null);
        add("Device", fixed(Build.MANUFACTURER + " " + Build.MODEL), null);
        add("OS build", fixed("Android " + Build.VERSION.RELEASE + " / " + Build.DISPLAY), null);
        add("Memory free", fixed((mi.availMem >> 20) + " / " + (mi.totalMem >> 20) + " MB"), null);
        add("Storage free", fixed((fs.getAvailableBytes() >> 20) + " MB"), null);
        add("IP address", fixed(Sys.ip(c)), null);
        add("Uptime", fixed((SystemClock.elapsedRealtime() / 3600000) + " h " + (SystemClock.elapsedRealtime() / 60000 % 60) + " min"), null);
        break;
      case "Network": buildNetwork(c); break;
      case "Bluetooth": buildBluetooth(c); break;
      case "Display & sound":
        toggle("Navigation sounds", "sfx", true);
        toggle("Wii Menu ambient music", "bgm", true);
        hdr("Screen saver & sleep");
        add("Screen saver style", () -> Sys.ambientOn(c) ? "vanillaOS" : "Fire TV", () -> { if (!Sys.setAmbient(c, !Sys.ambientOn(c))) say("Run the installer to grant access"); });
        Opt ss = add("Screen saver", null, () -> {
          try { Settings.Secure.putInt(c.getContentResolver(), "screensaver_enabled", Settings.Secure.getInt(c.getContentResolver(), "screensaver_enabled", 1) == 1 ? 0 : 1); }
          catch (Exception e) { say("Run the installer to grant access"); }
        });
        ss.bval = () -> Settings.Secure.getInt(c.getContentResolver(), "screensaver_enabled", 1) == 1;
        add("Sleep after", () -> napName(Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 0)), () -> cycleNap(c));
        hdr("TV Hardware");
        add("Picture settings (TV)", null, () -> { if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); });
        add("Sound settings (TV)", null, () -> { if (!Sys.start(c, new Intent(Settings.ACTION_SOUND_SETTINGS))) Sys.fireSettings(c); });
        break;
    }
    sIdx = Math.max(0, Math.min(sIdx, Math.max(0, sOpts.size() - 1)));
    while (sIdx < sOpts.size() - 1 && sOpts.get(sIdx).hdr) sIdx++;
    focusChanged();
  }

  // ---------- drawing helpers ----------
  int mul(int c, float a) { return (Math.max(0, Math.min(255, (int) ((c >>> 24) * a * A))) << 24) | (c & 0xFFFFFF); }
  float text(Canvas c, String s, float x, float y, float size, Typeface tf, int col, int align, float sp) {
    pT.setTypeface(tf); pT.setTextSize(size); pT.setColor(mul(col, 1)); pT.setLetterSpacing(sp);
    pT.setTextAlign(align == 0 ? Paint.Align.LEFT : align == 1 ? Paint.Align.CENTER : Paint.Align.RIGHT);
    c.drawText(s, x, y, pT); return pT.measureText(s);
  }
  String fit(String s, float max, float size, Typeface tf, float sp) {
    pT.setTypeface(tf); pT.setTextSize(size); pT.setLetterSpacing(sp);
    if (pT.measureText(s) <= max) return s;
    while (s.length() > 1 && pT.measureText(s + "…") > max) s = s.substring(0, s.length() - 1);
    return s.trim() + "…";
  }
  void unit(Shader s, RectF r) { tm.setScale(r.width(), r.height()); tm.postTranslate(r.left, r.top); s.setLocalMatrix(tm); }

  /** Liquid glass: refracted blurred backdrop, tint, sheen, specular rim. */
  void glass(Canvas c, RectF r, float rad, float a, boolean useSnap) {
    BitmapShader sh = useSnap && snapSh != null ? snapSh : wallSh; Matrix base = sh == snapSh ? snapM : wallM;
    if (!dark && Build.VERSION.SDK_INT >= 28) { pF.setColor(mul(cBg, a)); pF.setShadowLayer(36, 0, 14, mul(0x2A000000, a)); c.drawRoundRect(r, rad, rad, pF); pF.clearShadowLayer(); }
    if (sh != null) { tm.set(base); tm.postScale(1.07f, 1.07f, r.centerX(), r.centerY()); sh.setLocalMatrix(tm); pG.setShader(sh); pG.setAlpha((int) (255 * a * A)); c.drawRoundRect(r, rad, rad, pG); }
    pF.setColor(mul(cTint, a)); c.drawRoundRect(r, rad, rad, pF);
    unit(sheen, r); pG.setShader(sheen); pG.setAlpha((int) (255 * a * A * (dark ? .32f : .8f))); c.drawRoundRect(r, rad, rad, pG);
    unit(rim, r); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(1.8f); pG.setAlpha((int) (255 * a * A * (dark ? .55f : 1))); c.drawRoundRect(r, rad, rad, pG);
    pG.setStyle(Paint.Style.FILL); pG.setShader(null);
    if (!dark) { pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(0x14000000, a)); c.drawRoundRect(r, rad, rad, pF); pF.setStyle(Paint.Style.FILL); }
  }

  @Override protected void onDraw(Canvas c) {
    long now = SystemClock.uptimeMillis(); dt = last == 0 ? .016f : Math.min(.05f, (now - last) / 1000f); last = now;
    anim = false;
    for (Spring s : springs) { if (reduced) s.snap(s.target); else anim |= s.step(dt); }
    if (overlay != 0 && closing && ovP.x < .02f) { overlay = 0; snap = null; snapSh = null; closing = false; }
    if (wall == null) makeWall();
    c.save(); c.scale(S, S);
    if (onboarding == null || !onboarding.active || onboarding.closing || onboarding.testSp.x > 0.01f) {
      drawScene(c); drawOverlay(c);
    }
    if (onboarding != null && onboarding.active) onboarding.draw(c);
    drawToast(c); drawLaunch(c); if (intro && (onboarding == null || !onboarding.active)) drawIntro(c);
    c.restore();
    // Wii pulse animation keeps focus border gently breathing
    if (tab == 0 && style == Style.WII && !reduced) anim = true;
    if (anim) postInvalidateOnAnimation(); else last = 0;
  }

  void drawScene(Canvas c) {
    r1.set(-40 + wx.x, -40 + wy.x, 1960 + wx.x, 1120 + wy.x);
    pB.setColorFilter(null); pB.setAlpha(255); c.drawBitmap(wall, null, r1, pB);
    wallM.setScale(r1.width() / wallBlur.getWidth(), r1.height() / wallBlur.getHeight()); wallM.postTranslate(r1.left, r1.top);

    float a0 = A; A = Math.max(0, Math.min(1, fade.x));
    c.save(); c.translate(0, (1 - A) * 24);
    if (tab == 0) {
      if (style == Style.APPLE_TV) StylesUI.drawAppleTvHome(this, c);
      else if (style == Style.WII) StylesUI.drawWiiHome(this, c);
      else if (style == Style.CAROUSEL_FLAT) StylesUI.drawCarouselHome(this, c, false);
      else if (style == Style.CAROUSEL_3D) StylesUI.drawCarouselHome(this, c, true);
      else if (style == Style.NOIR) StylesUI.drawNoirHome(this, c);
      else if (style == Style.XMB) StylesUI.drawXmbHome(this, c);
      else if (style == Style.RETRO) StylesUI.drawRetroHome(this, c);
      else if (style == Style.NORDIC) StylesUI.drawNordicHome(this, c);
      else drawHome(c);
    } else if (tab == 1) drawApps(c);
    else if (tab == T_SEARCH) drawSearch(c);
    else drawSettings(c);
    c.restore(); A = a0;

    // Top bar visibility: hidden on Apple TV Home, Wii Home, Carousel Home, XMB Home, and Noir (uses left vertical rail)
    if (style == Style.NOIR) {
      if (tab != 0) StylesUI.drawNoirRail(this, c);
    } else if (!(tab == 0 && (style == Style.APPLE_TV || style == Style.WII || style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D || style == Style.XMB))) {
      drawBar(c);
    }
  }

  void drawBar(Canvas c) {
    float v = barV.x; if (v < .01f) return;
    float a0 = A; A = v; c.save(); c.translate(0, -(1 - v) * 150);
    Gfx.logo(c, 100, 75, 52, mul(style == Style.WII ? cAccent : cFg, 1), pI);
    float x = text(c, "vanilla", 136, 88, 38, tBold, cFg, 0, -.03f);
    text(c, "OS", 136 + x, 88, 38, tLight, cDim, 0, -.02f);

    // Floating glass nav capsule
    r1.set(capL, 41, capR, 109); glass(c, r1, 34, 1, false);
    float st = Math.min(64, Math.abs(lensX.v) * .045f), lw = lensW.x + st, lh = 52 - st * .1f;
    boolean bf = zone == 0 && overlay == 0;
    r2.set(lensX.x - lw / 2, 75 - lh / 2, lensX.x + lw / 2, 75 + lh / 2);
    if (bf && bar < NT) {
      pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r2, lh / 2, lh / 2, pF);
    } else {
      pF.setColor(mul(dark ? 0x26FFFFFF : 0xEBFFFFFF, 1)); c.drawRoundRect(r2, lh / 2, lh / 2, pF);
      unit(rim, r2); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(1.4f); pG.setAlpha((int) (255 * A));
      c.drawRoundRect(r2, lh / 2, lh / 2, pG); pG.setStyle(Paint.Style.FILL); pG.setShader(null);
    }
    for (int i = 0; i < NT; i++) {
      boolean under = bf && bar < NT && Math.abs(lensX.x - tabX[i] - tabW[i] / 2) < tabW[i] / 2;
      text(c, TABS[i], tabX[i] + tabW[i] / 2, 84, 25, i == tab ? tBold : tMed, under ? cAccentText : i == tab ? cFg : cDim, 1, 0);
    }

    // Right status & Control Center button
    boolean cf = bf && bar == NT; r1.set(1792, 43, 1856, 107);
    if (cf) { pF.setColor(mul(cAccent, 1)); c.drawOval(r1, pF); } else glass(c, r1, 32, 1, false);
    Gfx.icon(c, "cc", 1824, 75, 28, mul(cf ? cAccentText : cFg, 1), pI);

    Date d = new Date();
    text(c, new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(d), 1764, 81, 36, tBold, cFg, 2, -.02f);
    String dns = Sys.dnsName(ctx());
    String sub = new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(d).toUpperCase(Locale.US);
    float sw = text(c, sub, 1764, 105, 13, tMono, cDim, 2, .16f);
    if (dns != null && !dns.isEmpty() && !"Off".equals(dns)) {
      pF.setColor(mul(0xFF34D399, 1)); c.drawCircle(1764 - sw - 12, 100, 4, pF);
    }
    c.restore(); A = a0;
  }

  void layoutBar() {
    pT.setTypeface(tMed); pT.setTextSize(25); pT.setLetterSpacing(0);
    float t = 0; for (int i = 0; i < NT; i++) { tabW[i] = pT.measureText(TABS[i]) + 64; t += tabW[i]; }
    float x = 960 - t / 2; for (int i = 0; i < NT; i++) { tabX[i] = x; x += tabW[i]; }
    capL = tabX[0] - 8; capR = x + 8;
  }

  void drawTile(Canvas c, HashMap<Item, Spring> m, Item it, float x, float y, boolean f) {
    Spring s = m.get(it); if (s == null) { s = new Spring(1, 310, 20, .0005f); m.put(it, s); }
    s.set(f ? 1.095f : 1f); if (reduced) s.snap(s.target); else anim |= s.step(dt);
    float sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .095f)), cx = x + 160, cy = y + 90;
    c.save(); c.scale(sc, sc, cx, cy); r1.set(x, y, x + 320, y + 180);
    if (f && Math.abs(tilt.x) > .002f) { cam.save(); cam.rotateY(tilt.x * 5); cam.getMatrix(tm2); cam.restore(); tm2.preTranslate(-cx, -cy); tm2.postTranslate(cx, cy); c.concat(tm2); }
    pF.setColor(mul(cTile, 1));
    if (k > .02f && Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(38 * k, 0, 20 * k, mul(dark ? 0xB8000000 : 0x4C0D1420, k));
    c.drawRoundRect(r1, 22, 22, pF); pF.clearShadowLayer();
    boolean useMono = mono && style == Style.VANILLA;
    ColorFilter cf = null;
    if (useMono && k < .999f) { if (k < .001f) cf = gray; else { cm.setSaturation(k); cf = new ColorMatrixColorFilter(cm); } }
    if (it.banner != null) {
      if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      tm.setScale(320f / it.banner.getWidth(), 180f / it.banner.getHeight()); tm.postTranslate(x, y); it.shader.setLocalMatrix(tm);
      pG.setShader(it.shader); pG.setColorFilter(cf); pG.setAlpha((int) (255 * A)); c.drawRoundRect(r1, 22, 22, pG); pG.setShader(null); pG.setColorFilter(null);
    } else {
      if (it.kind == 1) {
        boolean on = it.inState == 0 || !it.passthrough;
        text(c, fit(it.label, 290, 44, tBold, -.03f), cx, cy + 10, 44, tBold, on ? cFg : cDim, 1, -.03f);
        float tw = text(c, !it.passthrough ? "LIVE TV" : it.inState == 0 ? "CONNECTED" : it.inState == 1 ? "STANDBY" : "EMPTY", cx + 9, y + 150, 13, tMono, cDim, 1, .22f);
        pF.setColor(mul(on ? (style == Style.VANILLA ? 0xFF22C55E : cAccent) : cDim, on ? 1 : .35f));
        c.drawCircle(cx + 9 - tw / 2 - 14, y + 145, 4.5f, pF);
      } else {
        if (it.anim) {
          r2.set(cx - 46, y + 24, cx + 46, y + 116);
          Gfx.drawCompass(ctx(), c, it.icon, r2, pB, cf, (int) (255 * A), SystemClock.uptimeMillis(), reduced);
          if (!reduced) anim = true;
        } else if (it.icon != null) {
          r2.set(cx - 44, y + 26, cx + 44, y + 114); pB.setColorFilter(cf); pB.setAlpha((int) (255 * A)); c.drawBitmap(it.icon, null, r2, pB); pB.setColorFilter(null);
        } else Gfx.icon(c, "tv", cx, y + 70, 70, mul(cFg, 1), pI);
        text(c, fit(it.label, 290, 23, tMed, 0), cx, y + 154, 23, tMed, cFg, 1, 0);
      }
    }
    if (k > .01f) { unit(glare, r1); pG.setShader(glare); pG.setAlpha((int) (255 * k * A * .8f)); c.drawRoundRect(r1, 22, 22, pG); pG.setShader(null); }
    if (f && sweep.x < .999f) { tm.setScale(320, 180); tm.postTranslate(x + (sweep.x - .5f) * 700, y); band.setLocalMatrix(tm); pG.setShader(band); pG.setAlpha((int) (255 * k * A)); c.drawRoundRect(r1, 22, 22, pG); pG.setShader(null); }
    pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(k > .01f ? 2.2f : 1.3f);
    pF.setColor(k > .01f ? mul(style == Style.VANILLA ? (dark ? 0xEEFFFFFF : 0xCC11131A) : cAccent, k) : mul(dark ? 0x22FFFFFF : 0x16000000, 1));
    c.drawRoundRect(r1, 22, 22, pF); pF.setStyle(Paint.Style.FILL);
    c.restore();
    if (k > .01f && it.banner != null) {
      float a0 = A; A *= k;
      text(c, fit(it.label, 380, 23, tMed, 0), cx, y + 180 + 10 + 34, 23, tMed, cFg, 1, 0);
      A = a0;
    }
  }

  Bitmap heroBmp(Item it) {
    if (it.blur == null) { Bitmap src = it.banner != null ? it.banner : it.icon; if (src == null) return null; it.blur = Gfx.blur(src, 64, 36, 3, 2, true); }
    return it.blur;
  }

  /** Revamped Default vanillaOS Homescreen: refined editorial liquid-glass with pill metadata & crisp depth. */
  void drawHome(Canvas c) {
    float f = heroF.x;
    for (int i = 0; i < 2; i++) {
      Item it = i == 0 ? heroOld : hero; float a = i == 0 ? 1 - f : f;
      if (it == null || a < .01f) continue; Bitmap b = heroBmp(it); if (b == null) continue;
      r1.set(660, -120, 2020, 660); pB.setColorFilter(mono ? gray : null);
      pB.setAlpha((int) (255 * a * A * (dark ? .72f : .52f))); c.drawBitmap(b, null, r1, pB); pB.setColorFilter(null); pB.setAlpha(255);
    }
    Item h = hero; Row fr = rows.isEmpty() ? null : rows.get(hRow);

    // Refined counter pill
    String badge = h == null ? "WELCOME" : String.format(Locale.US, "%02d / %02d  ·  %s", fr.col + 1, fr.items.size(), fr.title.toUpperCase(Locale.US));
    pT.setTypeface(tMono); pT.setTextSize(15); pT.setLetterSpacing(.18f);
    float bw = pT.measureText(badge) + 34;
    r1.set(78, 178, 78 + bw, 214);
    pF.setColor(mul(cFg, dark ? .10f : .07f)); c.drawRoundRect(r1, 18, 18, pF);
    text(c, badge, r1.centerX(), r1.centerY() + 5, 15, tMono, cDim, 1, .18f);

    float a0 = A; A *= .35f + .65f * f;
    text(c, fit(h == null ? (loading ? "Loading" : "vanillaOS") : h.label, 1020, 104, tBold, -.04f), 74, 330 + (1 - f) * 18, 104, tBold, cFg, 0, -.04f);
    // Clean pill metadata + subtitle
    if (h != null) {
      String catTag = h.url != null ? "WEB APP" : h.kind == 1 ? "INPUT" : (h.cat >= 0 && h.cat < CATS.length ? CATS[h.cat].toUpperCase(Locale.US) : "APP");
      pT.setTypeface(tMono); pT.setTextSize(14); pT.setLetterSpacing(.14f);
      float cw = pT.measureText(catTag) + 26;
      r1.set(78, 366, 78 + cw, 398);
      pF.setColor(mul(h.anim ? 0xFF29DFEB : cFg, h.anim ? .18f : .09f)); c.drawRoundRect(r1, 16, 16, pF);
      text(c, catTag, r1.centerX(), r1.centerY() + 5, 14, tMono, h.anim ? 0xFF14B8C4 : cFg, 1, .14f);
      Long t = used.get(h.pkg);
      String sub = h.kind == 1 ? h.sub : (t != null ? "Opened " + Sys.ago(System.currentTimeMillis() - t) : "Ready to launch");
      text(c, sub, 78 + cw + 18, 390, 24, tReg, cDim, 0, 0);
    }
    A = a0;

    // Refined keycap hints
    drawKeyHint(c, 78, 456, "OK", h != null && h.kind == 1 ? "WATCH" : "OPEN");
    if (h == null || h.kind == 0) drawKeyHint(c, 224, 456, "MENU", "OPTIONS");

    drawPoster(c, heroOld, 1 - f, 1); drawPoster(c, hero, f, f);
    c.save(); c.clipRect(0, 536, 1920, 1080);
    for (int i = 0; i < rows.size(); i++) {
      Row r = rows.get(i); float y = 598 + i * 300 - hY.x; if (y > 1100 || y < 200) continue;
      float a1 = A; A *= y < 598 ? Math.max(0, 1 - (598 - y) / 260f) : 1; anim |= r.sx.step(reduced ? 1 : dt);
      text(c, r.title.toUpperCase(Locale.US), 80, y - 24, 16, tMono, i == hRow && zone == 1 ? cFg : cDim, 0, .2f);
      for (int j = 0; j < r.items.size(); j++) {
        float x = 80 + j * 360 - r.sx.x; if (x > 1940 || x < -340) continue;
        drawTile(c, r.sc, r.items.get(j), x, y, zone == 1 && overlay == 0 && i == hRow && j == r.col);
      }
      A = a1;
    }
    c.restore();
  }

  void drawKeyHint(Canvas c, float x, float y, String key, String label) {
    pT.setTypeface(tMono); pT.setTextSize(13); pT.setLetterSpacing(.12f);
    float kw = pT.measureText(key) + 20;
    r1.set(x, y - 15, x + kw, y + 13);
    pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1.3f); pF.setColor(mul(cFg, .26f));
    c.drawRoundRect(r1, 8, 8, pF); pF.setStyle(Paint.Style.FILL);
    text(c, key, r1.centerX(), y + 4, 13, tMono, cFg, 1, .12f);
    text(c, label, x + kw + 10, y + 4, 14, tMono, cDim, 0, .18f);
  }

  void drawApps(Canvas c) {
    float xOff = style == Style.NOIR ? 168 : 72;
    float sy = aY.x; text(c, "Apps", xOff, 244 - sy, 84, tBold, cFg, 0, -.04f);
    text(c, shown.size() + " INSTALLED  ·  MENU FOR OPTIONS", 1844, 244 - sy, 16, tMono, cDim, 2, .18f);
    float g0 = style == Style.NOIR ? 168 : 80;
    float spX = style == Style.NOIR ? 342 : 360;
    for (int i = 0; i < shown.size(); i++) {
      float x = g0 + (i % 5) * spX, y = 316 + (i / 5) * 270 - sy;
      if (y > 1100 || y < -260) continue;
      if (style == Style.NOIR) StylesUI.drawNoirTile(this, c, gridSc, shown.get(i), x, y, zone == 1 && overlay == 0 && i == aIdx, SystemClock.uptimeMillis());
      else drawTile(c, gridSc, shown.get(i), x, y, zone == 1 && overlay == 0 && i == aIdx);
    }
  }

  /** Revamped Professional Two-Column Settings Screen with Live Style Preview & Animated Toggle Switches. */
  void drawSettings(Canvas c) {
    float lx = style == Style.NOIR ? 156 : 72;
    float lw = 460;
    float rx = lx + lw + 44;
    float rw = 1852 - rx;

    // Left Sidebar Container
    r1.set(lx, 142, lx + lw, 1036);
    glass(c, r1, style == Style.NOIR ? 18 : 32, 1, false);

    // Sidebar header
    Gfx.logo(c, lx + 42, 194, 34, mul(style == Style.VANILLA ? cFg : cAccent, 1), pI);
    text(c, "Settings", lx + 74, 206, 36, tBold, cFg, 0, -.03f);
    pF.setColor(mul(cFg, .08f)); c.drawRect(lx + 24, 232, lx + lw - 24, 233.5f, pF);

    // Left Category List (10 categories, 76px pitch)
    float catY0 = 248;
    boolean catFoc = zone == 1 && sPane == 0 && overlay == 0;
    r2.set(lx + 16, catY0 + sCatHi.x, lx + lw - 16, catY0 + sCatHi.x + 68);
    pF.setColor(mul(catFoc ? cAccent : cFg, catFoc ? 1 : .09f));
    c.drawRoundRect(r2, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF);

    for (int i = 0; i < sCats.size(); i++) {
      Cat ct = sCats.get(i);
      float y = catY0 + i * 76f, cy = y + 34;
      boolean sel = i == sCatIdx;
      boolean inv = catFoc && Math.abs(sCatHi.x - i * 76f) < 38;
      int col = inv ? cAccentText : sel ? cFg : cFg;
      int dimCol = inv ? cAccentText : cDim;
      Gfx.icon(c, ct.icon, lx + 48, cy, 24, mul(col, inv ? 1 : sel ? 1 : .7f), pI);
      text(c, ct.name, lx + 82, cy + 2, 23, sel ? tBold : tMed, col, 0, -.01f);
      if (ct.sub != null) {
        String sb = ""; try { sb = ct.sub.get(); } catch (Exception ignored) {}
        text(c, fit(sb, 260, 14, tMono, .06f), lx + 82, cy + 22, 13, tMono, dimCol, 0, .06f);
      }
      if (sel) Gfx.icon(c, ">", lx + lw - 34, cy, 18, mul(inv ? cAccentText : cAccent, .9f), pI);
    }

    // Right Content Pane Container
    r1.set(rx, 142, rx + rw, 1036);
    glass(c, r1, style == Style.NOIR ? 18 : 32, 1, false);

    // Header + Breadcrumb + Category Description
    Cat curCat = sCats.get(Math.min(sCatIdx, sCats.size() - 1));
    text(c, page, rx + 44, 212, 48, tBold, cFg, 0, -.035f);
    if (!pages.isEmpty()) {
      StringBuilder crumb = new StringBuilder();
      for (String p : pages) crumb.append(p.toUpperCase(Locale.US)).append("  /  ");
      crumb.append(page.toUpperCase(Locale.US));
      text(c, crumb.toString(), rx + rw - 44, 204, 14, tMono, cDim, 2, .16f);
    }
    text(c, curCat.desc, rx + 46, 248, 21, tReg, cDim, 0, 0);
    pF.setColor(mul(cFg, .08f)); c.drawRect(rx + 40, 270, rx + rw - 40, 271.5f, pF);

    // Special Live Visual Style Preview Banner on the Style page!
    float listTop = 290;
    if ("Style".equals(page)) {
      int previewSt = (sPane == 1 && sIdx >= 0 && sIdx < Style.COUNT) ? sIdx : style;
      r2.set(rx + 44, 290, rx + 568, 540);
      StylesUI.drawStylePreview(this, c, r2, previewSt);
      // Right of preview: Style name, soundscape badge, full description
      float tx = rx + 602, maxW = rw - 646;
      text(c, Style.NAMES[previewSt], tx, 344, 40, tBold, cFg, 0, -.03f);
      // Active / Preview chip
      String tag = previewSt == style ? "ACTIVE STYLE" : "PRESS OK TO APPLY";
      pT.setTypeface(tMono); pT.setTextSize(13); pT.setLetterSpacing(.14f);
      float tw = pT.measureText(tag) + 24;
      r2.set(tx, 362, tx + tw, 392);
      pF.setColor(mul(previewSt == style ? 0xFF22C55E : cAccent, .20f));
      c.drawRoundRect(r2, 15, 15, pF);
      text(c, tag, r2.centerX(), r2.centerY() + 5, 13, tMono, previewSt == style ? 0xFF22C55E : (style == Style.VANILLA ? cFg : cAccent), 1, .14f);
      text(c, Style.SUBS[previewSt].toUpperCase(Locale.US), tx, 424, 14, tMono, cDim, 0, .12f);
      drawWrapped(c, Style.DESCS[previewSt], tx, 460, maxW, 21, 30, tReg, cDim);
      listTop = 564;
    }

    // Right Options List
    float pitch = 84f, itemH = 72f;
    float top = listTop - sY.x;
    c.save(); c.clipRect(rx + 24, listTop - 6, rx + rw - 24, 988);
    boolean f = zone == 1 && sPane == 1 && overlay == 0;

    for (int i = 0; i < sOpts.size(); i++) {
      float y = top + i * pitch; if (y > 996 || y + itemH < listTop - 10 || sOpts.get(i).hdr) continue;
      r1.set(rx + 40, y, rx + rw - 40, y + itemH);
      pF.setColor(mul(cCard, 1)); c.drawRoundRect(r1, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF);
      pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(cFg, .07f));
      c.drawRoundRect(r1, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF); pF.setStyle(Paint.Style.FILL);
    }

    if (f && !sOpts.isEmpty()) {
      r1.set(rx + 40, top + sHi.x, rx + rw - 40, top + sHi.x + itemH);
      if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(22, 0, 8, mul(cAccent, style == Style.VANILLA ? .18f : .40f));
      pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r1, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF);
      pF.clearShadowLayer();
    }

    for (int i = 0; i < sOpts.size(); i++) {
      float y = top + i * pitch; if (y > 996 || y + itemH < listTop - 10) continue;
      Opt o = sOpts.get(i);
      if (o.hdr) { text(c, o.label, rx + 52, y + 50, 14, tMono, cDim, 0, .2f); continue; }
      boolean inv = f && Math.abs(sHi.x - i * pitch) < pitch / 2f;
      int col = inv ? cAccentText : (o.run == null && o.val == null && o.bval == null ? cDim : cFg);
      int subCol = inv ? cAccentText : cDim;
      float cy = y + itemH / 2f;

      if (o.sub != null) {
        text(c, o.label, rx + 68, cy - 1, 25, tBold, col, 0, -.01f);
        text(c, o.sub, rx + 68, cy + 22, 15, tReg, subCol, 0, 0);
      } else {
        text(c, o.label, rx + 68, cy + 9, 25, tMed, col, 0, 0);
      }

      // Real Animated Pill Toggle Switch for boolean settings!
      if (o.bval != null) {
        boolean on = false; try { on = o.bval.get(); } catch (Exception ignored) {}
        float swX = rx + rw - 122, swY = cy - 17;
        r2.set(swX, swY, swX + 60, swY + 34);
        int trackCol = on ? (inv ? (dark ? 0xFF10B981 : 0xFF22C55E) : (style == Style.VANILLA ? 0xFF22C55E : cAccent))
          : (inv ? (cAccentText & 0xFFFFFF | 0x38000000) : (cFg & 0xFFFFFF | 0x22000000));
        pF.setColor(mul(trackCol, 1)); c.drawRoundRect(r2, 17, 17, pF);
        pF.setColor(mul(0xFFFFFFFF, 1));
        c.drawCircle(on ? swX + 43 : swX + 17, cy, 12.5f, pF);
      } else if (o.val != null) {
        String vv = ""; try { vv = o.val.get(); } catch (Exception ignored) {}
        if (vv != null && !vv.isEmpty()) {
          String up = vv.toUpperCase(Locale.US);
          float rightEdge = o.nav ? rx + rw - 88 : rx + rw - 64;
          if (o.active) {
            pT.setTypeface(tMono); pT.setTextSize(14); pT.setLetterSpacing(.12f);
            float bw = pT.measureText(up) + 26;
            r2.set(rightEdge - bw, cy - 16, rightEdge, cy + 16);
            pF.setColor(mul(inv ? cAccentText : 0xFF22C55E, inv ? .22f : .18f));
            c.drawRoundRect(r2, 16, 16, pF);
            text(c, up, r2.centerX(), cy + 5, 14, tMono, inv ? cAccentText : 0xFF22C55E, 1, .12f);
          } else {
            text(c, up, rightEdge, cy + 6, 17, tMono, subCol, 2, .1f);
          }
        }
      }
      if (o.nav) Gfx.icon(c, ">", rx + rw - 64, cy, 22, mul(subCol, .8f), pI);
    }
    c.restore();

    // Settings Footer Hint
    text(c, sPane == 0 ? "► / OK  EDIT CATEGORY      ·      BACK  RETURN" : "OK  TOGGLE / APPLY      ·      ◄ / BACK  CATEGORIES",
      rx + rw / 2f, 1014, 14, tMono, cDim, 1, .16f);
  }

  void drawWrapped(Canvas c, String s, float x, float y, float maxW, float size, float lh, Typeface tf, int col) {
    pT.setTypeface(tf); pT.setTextSize(size); pT.setLetterSpacing(0); pT.setTextAlign(Paint.Align.LEFT); pT.setColor(mul(col, 1));
    String[] words = s.split(" "); StringBuilder line = new StringBuilder(); float cy = y;
    for (String w : words) {
      String test = line.length() == 0 ? w : line + " " + w;
      if (pT.measureText(test) > maxW && line.length() > 0) {
        c.drawText(line.toString(), x, cy, pT); cy += lh; line.setLength(0); line.append(w);
      } else line = new StringBuilder(test);
    }
    if (line.length() > 0) c.drawText(line.toString(), x, cy, pT);
  }

  static VanillaView live; static boolean introShown; boolean intro; long introT;
  static void notifyPrefs() {
    final VanillaView v = live;
    if (v != null) v.post(() -> { v.loadPrefs(); if (v.tab == T_SET) v.buildSettings(); v.invalidate(); });
  }
  void openSettings() { setTab(T_SET); zone = 1; bar = T_SET; sPane = 0; focusChanged(); }
  void openSearch(String q) { overlay = 0; snap = null; setTab(T_SEARCH); query = q; search(); zone = 1; bar = T_SEARCH; qZone = results.isEmpty() ? 0 : 1; qIdx = 0; focusChanged(); }
  void openApps() { overlay = 0; snap = null; setTab(1); zone = 1; bar = 1; focusChanged(); }
  void playIntro() { chimed = false; intro = true; introT = SystemClock.uptimeMillis(); kick(); }
  static float clamp(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
  static float ease(float t) { return 1 - (float) Math.pow(1 - t, 3); }

  void drawIntro(Canvas c) {
    float t = (SystemClock.uptimeMillis() - introT) / 2800f; if (t >= 1) { intro = false; return; }
    anim = true; if (!chimed && t > .1f) { chimed = true; Sfx.play(Sfx.CHIME); }
    float e = ease(clamp((t - .8f) / .2f));
    pF.setColor(((int) (255 * (1 - e)) << 24) | (dark ? 0x050608 : 0xF4F5F8)); c.drawRect(0, 0, 1920, 1080, pF);
    float a0 = A; A = 1 - e; c.save(); float z = 1 + .32f * e; c.scale(z, z, 960, 520);
    Gfx.logoP(c, 960, 440, 320, mul(style == Style.VANILLA ? cFg : cAccent, 1), pI, ease(clamp(t / .55f)));
    float wa = clamp((t - .42f) / .3f), ls = .28f * (1 - ease(wa)) - .03f; float a1 = A; A = a1 * wa;
    pT.setTypeface(tBold); pT.setTextSize(76); pT.setLetterSpacing(ls); float w1 = pT.measureText("vanilla"); pT.setTypeface(tLight); float w2 = pT.measureText("OS");
    float x = 960 - (w1 + w2) / 2; text(c, "vanilla", x, 766, 76, tBold, cFg, 0, ls); text(c, "OS", x + w1, 766, 76, tLight, cFg, 0, ls);
    A = a1 * clamp((t - .62f) / .2f); text(c, Style.name(style).toUpperCase(Locale.US), 960, 828, 16, tMono, cDim, 1, .3f);
    c.restore(); A = a0;
  }
  boolean chimed;

  void openPage(String p) {
    overlay = 0; snap = null; setTab(T_SET); pages.clear();
    for (int i = 0; i < sCats.size(); i++) if (sCats.get(i).name.equals(p)) { sCatIdx = i; break; }
    page = p; sPane = 1; sIdx = 0; buildSettings(); zone = 1; bar = T_SET; focusChanged();
  }
  void hdr(String t) { add(t.toUpperCase(Locale.US), null, null).hdr = true; }
  static String bars(int lvl) { StringBuilder b = new StringBuilder(); for (int i = 0; i < 4; i++) b.append(i < lvl ? '●' : '○'); return b.toString(); }
  final Runnable rebuildS = () -> { if (tab == T_SET && overlay == 0) { buildSettings(); kick(); } };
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
    Opt wf = add("Wi-Fi", null, () -> { wm.setWifiEnabled(!on); say(on ? "Turning Wi-Fi off" : "Turning Wi-Fi on"); ui.postDelayed(rebuildS, 2000); });
    wf.bval = () -> on;
    add("Network", fixed(conn ? (ssid.startsWith("<") ? "Connected" : ssid) : on ? "Not connected" : "Wi-Fi is off"), null);
    if (conn) {
      add("Signal", fixed(bars(WifiManager.calculateSignalLevel(wi.getRssi(), 5)) + "  " + wi.getRssi() + " dBm"), null);
      add("Speed", fixed(wi.getLinkSpeed() + " Mbps  " + (wi.getFrequency() > 4900 ? "5 GHz" : "2.4 GHz")), null);
    }
    add("IP address", fixed(Sys.ip(c)), null); add("Gateway / DNS", fixed(Sys.gateway(c)), null);
    add("Ad blocker (DNS)", () -> Sys.dnsName(c), this::cycleDns);
    hdr("Nearby networks");
    List<ScanResult> sr = null; try { sr = wm.getScanResults(); } catch (Exception ignored) {}
    LinkedHashMap<String, ScanResult> best = new LinkedHashMap<>();
    if (sr != null) {
      Collections.sort(sr, (x, y) -> y.level - x.level);
      for (ScanResult s : sr) if (s.SSID != null && s.SSID.length() > 0 && !best.containsKey(s.SSID)) best.put(s.SSID, s);
    }
    int n = 0;
    for (final ScanResult s : best.values()) {
      if (n++ >= 14) break;
      final boolean sec = s.capabilities.contains("WPA") || s.capabilities.contains("WEP") || s.capabilities.contains("SAE"), cur = conn && s.SSID.equals(ssid);
      add(s.SSID, fixed((cur ? "Connected  " : sec ? "Secured  " : "Open  ") + bars(WifiManager.calculateSignalLevel(s.level, 5))), cur ? null : () -> {
        if (!sec) connectWifi(s.SSID, null); else openKeyboard("Password for " + s.SSID, true, pw -> connectWifi(s.SSID, pw));
      });
    }
    if (best.isEmpty()) add(on ? "Scanning for networks" : "Turn on Wi-Fi to see networks", null, null);
    add("Scan again", null, () -> { wm.startScan(); say("Scanning"); });
    hdr("More"); add("Advanced (Fire TV)", null, () -> Sys.start(c, new Intent(Settings.ACTION_WIFI_SETTINGS)));
    if (on && best.isEmpty()) wm.startScan();
  }

  void connectWifi(String ssid, String pw) {
    WifiManager wm = (WifiManager) ctx().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    try {
      WifiConfiguration wc = new WifiConfiguration(); wc.SSID = "\"" + ssid + "\"";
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
    Opt bto = add("Bluetooth", null, ba.isEnabled() ? null : () -> { ba.enable(); ui.postDelayed(rebuildS, 1500); });
    bto.bval = ba::isEnabled;
    hdr("Paired devices");
    for (final BluetoothDevice d : ba.getBondedDevices()) {
      final String nm = d.getName() == null ? d.getAddress() : d.getName(); final String lo = nm.toLowerCase(Locale.US);
      final boolean remote = lo.contains("remote") || lo.contains("amazon"); int bat = btBattery(d);
      add(nm, fixed((bt(d, "isConnected") ? "Connected" : "Paired") + (bat >= 0 ? "  " + bat + "%" : "") + (remote ? "  Remote" : "")), () -> {
        if (remote) { say("Remotes stay paired so you never lose control"); return; }
        if (!d.getAddress().equals(forgetAddr) || SystemClock.uptimeMillis() > forgetUntil) { forgetAddr = d.getAddress(); forgetUntil = SystemClock.uptimeMillis() + 4000; say("Press OK again to forget " + nm); return; }
        forgetAddr = ""; say(bt(d, "removeBond") ? "Forgot " + nm : "Couldn't forget " + nm + ". Use Advanced"); ui.postDelayed(rebuildS, 1200);
      });
    }
    hdr("Pair new device");
    add(ba.isDiscovering() ? "Searching nearby" : "Search for devices", null, () -> { found.clear(); ba.cancelDiscovery(); ba.startDiscovery(); say("Searching. Put your device in pairing mode"); ui.postDelayed(rebuildS, 400); });
    for (final BluetoothDevice d : new ArrayList<>(found)) {
      if (d.getBondState() == BluetoothDevice.BOND_BONDED) continue;
      final String nm = d.getName() == null ? d.getAddress() : d.getName();
      add(nm, fixed(d.getBondState() == BluetoothDevice.BOND_BONDING ? "Pairing" : "Pair"), () -> { ba.cancelDiscovery(); d.createBond(); say("Pairing with " + nm); });
    }
    hdr("More"); add("Advanced (Fire TV)", null, () -> Sys.start(c, new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
  }

  static final int[] NAP = {300000, 900000, 1800000, 3600000, 14400000, Integer.MAX_VALUE};
  static String napName(int ms) { return ms >= Integer.MAX_VALUE ? "Never" : ms < 3600000 ? (ms / 60000) + " min" : (ms / 3600000) + " h"; }
  void cycleNap(Context c) {
    if (!Settings.System.canWrite(c)) { say("Run the installer to grant access"); return; }
    int cur = Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 0), i = 0;
    for (int k = 0; k < NAP.length; k++) if (NAP[k] <= cur) i = k;
    Settings.System.putInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, NAP[(i + 1) % NAP.length]);
  }

  // ---------- on-screen keyboard (overlay 3) ----------
  interface Done { void run(String s); }
  static final String[][] KB = {{"1234567890", "qwertyuiop", "asdfghjkl@", "zxcvbnm.-_"}, {"1234567890", "!#$%^&*()+", "=?/\\:;\"'~`", "<>[]{}|,€£"}};
  static final String[] KBS = {"#+=", "SHIFT", "SPACE", "SPACE", "SPACE", "SPACE", "DELETE", "DELETE", "DONE", "DONE"};
  int kbSet, kbR, kbC; boolean kbShift, kbSecret, kbShow; String kbText = "", kbTitle = ""; Done kbDone;
  void openKeyboard(String title, boolean secret, Done d) { openKeyboard(title, secret, d, null); }
  void openKeyboard(String title, boolean secret, Done d, Done live) {
    kbCompact = live != null; kbLive = live; kbTitle = title; kbSecret = secret; kbShow = false; kbText = ""; kbDone = d; kbSet = 0; kbR = 1; kbC = 0; kbShift = false;
    r1.set(760, 420, 1160, 600); r2.set(330, kbCompact ? 566 : 200, 1590, kbCompact ? 1054 : 1010); showOverlay(3, r1, r2);
  }
  String kbKey(int r, int c) { if (r == 4) return KBS[c]; char ch = KB[kbSet][r].charAt(c); return String.valueOf(kbShift && kbSet == 0 ? Character.toUpperCase(ch) : ch); }
  void kbNav(boolean ok, boolean back, boolean menu, int dx, int dy) {
    if (back) { closeOverlay(); return; }
    if (menu) { kbShow = !kbShow; kick(); return; }
    if (dy != 0) kbR = Math.max(0, Math.min(4, kbR + dy));
    if (dx != 0) {
      int c = kbC;
      if (kbR == 4) { String cur = KBS[c]; while (c >= 0 && c < 10 && KBS[c].equals(cur)) c += dx; if (c >= 0 && c < 10) { String nx = KBS[c]; while (dx < 0 && c > 0 && KBS[c - 1].equals(nx)) c--; kbC = c; } }
      else kbC = Math.max(0, Math.min(9, c + dx));
    }
    if (ok) {
      String k = kbKey(kbR, kbC);
      if (kbR < 4) { kbText += k; kbShift = false; }
      else if (k.equals("#+=")) kbSet = 1 - kbSet; else if (k.equals("SHIFT")) kbShift = !kbShift; else if (k.equals("SPACE")) kbText += " ";
      else if (k.equals("DELETE")) { if (kbText.length() > 0) kbText = kbText.substring(0, kbText.length() - 1); }
      else { Done d = kbDone; closeOverlay(); if (d != null) d.run(kbText); }
    }
    if (kbLive != null && !closing) kbLive.run(kbText);
    kick();
  }
  void drawKb(Canvas c, RectF r) {
    float kh = kbCompact ? 76 : 96, kp = kbCompact ? 88 : 108;
    if (!kbCompact) {
      text(c, fit(kbTitle, r.width() - 96, 40, tBold, -.03f), r.left + 48, r.top + 84, 40, tBold, cFg, 0, -.03f);
      r2.set(r.left + 44, r.top + 112, r.right - 44, r.top + 196); pF.setColor(mul(dark ? 0x1FFFFFFF : 0x12000000, 1)); c.drawRoundRect(r2, 22, 22, pF);
      StringBuilder sb = new StringBuilder(); if (kbSecret && !kbShow) for (int i = 0; i < kbText.length(); i++) sb.append('•'); else sb.append(kbText);
      text(c, fit(sb.toString(), r2.width() - 220, 36, tMed, 0) + "|", r2.left + 28, r2.centerY() + 13, 36, tMed, cFg, 0, 0);
      if (kbSecret) text(c, kbShow ? "MENU  HIDE" : "MENU  SHOW", r2.right - 26, r2.centerY() + 7, 15, tMono, cDim, 2, .16f);
    }
    float kx = r.left + (r.width() - 1228) / 2, ky = r.top + (kbCompact ? 34 : 232);
    for (int row = 0; row < 5; row++) for (int col = 0; col < 10; col++) {
      int span = 1; String lab = kbKey(row, col);
      if (row == 4) { if (col > 0 && KBS[col].equals(KBS[col - 1])) continue; while (col + span < 10 && KBS[col + span].equals(KBS[col])) span++; }
      float x = kx + col * 124, y = ky + row * kp; boolean f = kbR == row && kbC >= col && kbC < col + span;
      r2.set(x, y, x + 112 + (span - 1) * 124, y + kh);
      pF.setColor(f ? mul(cAccent, 1) : mul(cCard, 1)); c.drawRoundRect(r2, 20, 20, pF);
      if (lab.equals("#+=") && kbSet == 1) lab = "ABC"; else if (lab.equals("SHIFT") && kbShift) lab = "SHIFT ON";
      text(c, lab, r2.centerX(), r2.centerY() + (row < 4 ? 12 : 7), row < 4 ? 34 : 17, row < 4 ? tMed : tMono, f ? cAccentText : cFg, 1, row < 4 ? 0 : .12f);
    }
  }

  HashMap<String, Long> used = new HashMap<>(); Item lastFocus;
  final Spring sweep = new Spring(1, 26, 10, .002f), tilt = new Spring(0, 150, 9, .002f);
  final Camera cam = new Camera(); final Matrix tm2 = new Matrix();
  final LinearGradient band = new LinearGradient(0, 0, 1, .6f, new int[]{0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF}, new float[]{.32f, .5f, .68f}, Shader.TileMode.CLAMP);

  void refreshUsage() {
    final Context c = ctx().getApplicationContext();
    new Thread(() -> {
      final HashMap<String, Long> u = Sys.usage(c);
      ui.post(() -> { used = u; if (!apps.isEmpty()) rebuild(); });
    }).start();
  }
  final HashSet<Item> radBusy = new HashSet<>();
  Bitmap radialIconBmp(final Item it) {
    if (it == null) return null;
    if (it.radBlur != null) return it.radBlur;
    final Bitmap src = it.icon != null ? it.icon : it.banner;
    if (src == null) return null;
    if (radBusy.add(it)) {
      new Thread(() -> {
        Bitmap b = Gfx.radialBlur(src);
        if (b != null) { it.radBlur = b; postInvalidate(); }
      }).start();
    }
    return null;
  }

  void loadBig(final Item it) {
    if (it == null) return;
    if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) radialIconBmp(it);
    if (it.kind != 0 || it.big != null || it.banner == null) return;
    final Context c = ctx().getApplicationContext();
    new Thread(() -> { Bitmap b = Sys.bigBanner(c, it); if (b != null) { it.big = b; postInvalidate(); } }).start();
  }
  static final String[] CATS = {"Game", "Music & audio", "Video", "Photos", "Social", "News", "Maps", "Productivity"};
  String meta(Item h) {
    if (h.kind == 1) return h.sub;
    String cat = h.url != null ? "Web App" : (h.cat >= 0 && h.cat < CATS.length ? CATS[h.cat] : "App");
    Long t = used.get(h.pkg);
    return t != null ? "Opened " + Sys.ago(System.currentTimeMillis() - t) + "  ·  " + cat : cat;
  }

  String query = ""; int qIdx, qZone; final Spring qY = sp(0);
  ArrayList<Item> results = new ArrayList<>(); final HashMap<Item, Spring> searchSc = new HashMap<>();
  boolean kbCompact; Done kbLive;

  void search() {
    String q = query.trim().toLowerCase(Locale.US); ArrayList<Item> pre = new ArrayList<>(), mid = new ArrayList<>();
    for (Item i : shown) { String l = i.label.toLowerCase(Locale.US); if (q.length() == 0 || l.startsWith(q)) pre.add(i); else if (l.contains(" " + q) || l.contains(q) || i.pkg.contains(q)) mid.add(i); }
    pre.addAll(mid); results = pre; qIdx = Math.max(0, Math.min(qIdx, Math.max(0, results.size() - 1))); if (results.isEmpty()) qZone = 0; focusChanged();
  }
  void openSearchKb() {
    openKeyboard("Search", false, s -> { query = s; search(); if (!results.isEmpty()) { qZone = 1; qIdx = 0; } focusChanged(); },
      s -> { query = s; search(); });
    kbText = query;
  }
  void drawSearch(Canvas c) {
    float xL = style == Style.NOIR ? 160 : 64;
    float sy = qY.x; boolean qf = zone == 1 && qZone == 0 && overlay == 0;
    r1.set(xL, 150 - sy, 1856, 262 - sy);
    if (qf) { pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r1, 34, 34, pF); } else glass(c, r1, 34, 1, false);
    Gfx.icon(c, "search", xL + 60, r1.centerY(), 42, mul(qf ? cAccentText : cDim, 1), pI);
    text(c, query.length() == 0 ? "Search, or hold the mic and speak" : fit(query, 1240, 56, tBold, -.03f), xL + 108, r1.centerY() + 20, 56, tBold, qf ? cAccentText : query.length() == 0 ? cDim : cFg, 0, -.03f);
    text(c, results.size() + (query.length() == 0 ? " APPS" : " RESULTS") + (qf ? "  ·  OK TO TYPE" : ""), 1816, r1.centerY() + 7, 15, tMono, qf ? cAccentText : cDim, 2, .18f);
    float g0 = style == Style.NOIR ? 168 : 80, spX = style == Style.NOIR ? 342 : 360;
    for (int i = 0; i < results.size(); i++) {
      float x = g0 + (i % 5) * spX, y = 330 + (i / 5) * 270 - sy; if (y > 1100 || y < -260) continue;
      if (style == Style.NOIR) StylesUI.drawNoirTile(this, c, searchSc, results.get(i), x, y, zone == 1 && qZone == 1 && overlay == 0 && i == qIdx, SystemClock.uptimeMillis());
      else drawTile(c, searchSc, results.get(i), x, y, zone == 1 && qZone == 1 && overlay == 0 && i == qIdx);
    }
    if (results.isEmpty() && !loading) text(c, "No apps match \u201c" + query + "\u201d", xL + 16, 420 - sy, 40, tBold, cDim, 0, -.02f);
  }

  void drawPoster(Canvas c, Item it, float a, float f) {
    if (it == null || a < .01f) return;
    float w = 604 * (.93f + .07f * f), hh = w * 9 / 16, cx = 1472, cy = 318;
    RectF r = new RectF(cx - w / 2, cy - hh / 2, cx + w / 2, cy + hh / 2); float a0 = A; A *= a;
    pF.setColor(mul(cTile, 1)); if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(64, 0, 30, mul(dark ? 0xCC000000 : 0x55000000, 1));
    c.drawRoundRect(r, 30, 30, pF); pF.clearShadowLayer();
    Bitmap b = it.big != null ? it.big : it.banner;
    if (b != null) {
      if (it.big != null && it.bigSh == null) it.bigSh = new BitmapShader(it.big, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      BitmapShader bs = it.big != null ? it.bigSh : it.shader; tm.setScale(r.width() / b.getWidth(), r.height() / b.getHeight()); tm.postTranslate(r.left, r.top); bs.setLocalMatrix(tm);
      pG.setShader(bs); pG.setAlpha((int) (255 * A)); c.drawRoundRect(r, 30, 30, pG); pG.setShader(null);
    } else if (it.kind == 1) {
      glass(c, r, 30, 1, false); boolean on = it.inState == 0 || !it.passthrough;
      text(c, fit(it.label, r.width() - 80, 100, tBold, -.04f), cx, cy + 24, 100, tBold, on ? cFg : cDim, 1, -.04f);
      text(c, it.sub.toUpperCase(Locale.US), cx, cy + 94, 16, tMono, cDim, 1, .24f);
    } else {
      glass(c, r, 30, 1, false);
      if (it.anim) {
        r2.set(cx - 86, cy - 114, cx + 86, cy + 58);
        Gfx.drawCompass(ctx(), c, it.icon, r2, pB, null, (int) (255 * A), SystemClock.uptimeMillis(), reduced);
        if (!reduced) anim = true;
      } else if (it.icon != null) {
        r2.set(cx - 80, cy - 110, cx + 80, cy + 50); pB.setAlpha((int) (255 * A)); c.drawBitmap(it.icon, null, r2, pB);
      }
      text(c, fit(it.label, r.width() - 80, 34, tBold, -.02f), cx, cy + 114, 34, tBold, cFg, 1, -.02f);
    }
    unit(glare, r); pG.setShader(glare); pG.setAlpha((int) (255 * A * .6f)); c.drawRoundRect(r, 30, 30, pG);
    unit(rim, r); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(2); pG.setAlpha((int) (255 * A * (dark ? .5f : .9f)));
    c.drawRoundRect(r, 30, 30, pG); pG.setStyle(Paint.Style.FILL); pG.setShader(null);
    A = a0;
  }

  float lerp(float a, float b, float t) { return a + (b - a) * t; }

  void drawOverlay(Canvas c) {
    if (overlay == 0) return;
    float p = Math.max(0, Math.min(1.05f, ovP.x)), ca = Math.max(0, Math.min(1, (p - .45f) / .55f));
    if (!(overlay == 3 && kbCompact)) { pF.setColor(mul(dark ? 0x99000000 : 0x70E8ECF2, Math.min(1, p))); c.drawRect(0, 0, 1920, 1080, pF); }
    r1.set(lerp(ovFrom.left, ovTo.left, p), lerp(ovFrom.top, ovTo.top, p), lerp(ovFrom.right, ovTo.right, p), lerp(ovFrom.bottom, ovTo.bottom, p));
    RectF r = new RectF(r1);
    float ovRad = lerp(30, style == Style.NOIR ? 22 : 40, Math.min(1, p));
    glass(c, r, ovRad, Math.min(1, p * 3), !(overlay == 3 && kbCompact));
    // Rich translucent scrim inside overlay panel guarantees crisp text contrast over bright blurred tiles
    pF.setColor(mul(dark ? 0xC8090B12 : 0xD4F6F8FC, Math.min(1, p)));
    c.drawRoundRect(r, ovRad, ovRad, pF);
    if (overlay == 3) { float ak = A; A = ca; drawKb(c, r); A = ak; return; }
    float a0 = A; A = ca;
    float y0;
    if (overlay == 1) {
      if (style == Style.APPLE_TV) {
        // Authentic Apple TV (tvOS) Bento Status Chips inside Control Center (Image 1!)
        Date d = new Date();
        text(c, "Control Center", r.left + 36, r.top + 64, 34, tBold, cFg, 0, -.025f);
        text(c, new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(d).toUpperCase(Locale.US), r.right - 36, r.top + 60, 14, tMono, cDim, 2, .14f);
        float cL = r.left + 28, cR = r.right - 28, cY = r.top + 86, cH = 100, cW = (cR - cL - 24) / 3f;
        String dns = Sys.dnsName(ctx());
        String[][] chips = {{"wifi", "Wi-Fi", Sys.ip(ctx())}, {"shield", "Shield", dns != null ? dns : "Off"}, {"palette", "Style", Style.name(style)}};
        int[] cols = {0xFF0A84FF, 0xFF30D158, 0xFFBF5AF2};
        for (int i = 0; i < 3; i++) {
          float cx = cL + i * (cW + 12);
          r2.set(cx, cY, cx + cW, cY + cH);
          pF.setColor(mul(0x22FFFFFF, 1)); c.drawRoundRect(r2, 24, 24, pF);
          pF.setColor(mul(cols[i], .95f)); c.drawCircle(cx + 32, cY + 34, 18, pF);
          Gfx.icon(c, chips[i][0], cx + 32, cY + 34, 18, mul(0xFFFFFFFF, 1), pI);
          text(c, chips[i][1], cx + 58, cY + 40, 18, tBold, cFg, 0, 0);
          text(c, fit(chips[i][2], cW - 24, 13, tMono, .06f), cx + 16, cY + 82, 13, tMono, cDim, 0, .06f);
        }
        y0 = cY + cH + 18;
      } else {
        Date d = new Date();
        text(c, new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(d), r.left + 40, r.top + 96, 68, tBold, cFg, 0, -.04f);
        text(c, "CONTROL CENTER  ·  " + Style.name(style).toUpperCase(Locale.US), r.left + 44, r.top + 132, 14, tMono, cDim, 0, .18f);
        pF.setColor(mul(cFg, .09f)); c.drawRect(r.left + 36, r.top + 150, r.right - 36, r.top + 151.5f, pF);
        y0 = r.top + 168;
      }
    } else {
      text(c, fit(ovItem.label, r.width() - 80, 38, tBold, -.03f), r.left + 40, r.top + 76, 38, tBold, cFg, 0, -.03f);
      text(c, meta(ovItem).toUpperCase(Locale.US), r.left + 42, r.top + 106, 13, tMono, cDim, 0, .16f);
      pF.setColor(mul(cFg, .09f)); c.drawRect(r.left + 36, r.top + 122, r.right - 36, r.top + 123.5f, pF);
      y0 = r.top + 138;
    }
    float pitch = Math.min(82, (r.bottom - 24 - y0) / Math.max(1, ovOpts.size()));
    float rowRad = style == Style.NOIR ? 14 : 20;
    for (int i = 0; i < ovOpts.size(); i++) {
      float y = y0 + i * pitch;
      r2.set(r.left + 22, y, r.right - 22, y + pitch - 10);
      pF.setColor(mul(cCard, 1)); c.drawRoundRect(r2, rowRad, rowRad, pF);
    }
    r2.set(r.left + 22, y0 + ovHi.x * pitch, r.right - 22, y0 + ovHi.x * pitch + pitch - 10);
    pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r2, rowRad, rowRad, pF);
    for (int i = 0; i < ovOpts.size(); i++) {
      Opt o = ovOpts.get(i); float y = y0 + i * pitch, cyy = y + (pitch - 10) / 2;
      boolean inv = Math.abs(ovHi.x - i) < .5f; int col = inv ? cAccentText : cFg; float tx = r.left + 44;
      if (o.icon != null) { Gfx.icon(c, o.icon, r.left + 60, cyy, 26, mul(col, 1), pI); tx = r.left + 98; }
      text(c, o.label, tx, cyy + 9, 25, tMed, col, 0, 0);
      if (o.val != null) text(c, o.val.get().toUpperCase(Locale.US), r.right - 44, cyy + 6, 16, tMono, inv ? cAccentText : cDim, 2, .1f);
    }
    A = a0;
  }

  void drawToast(Canvas c) {
    if (toastA.x < .01f) return;
    float a0 = A; A = toastA.x; pT.setTypeface(tMed); pT.setTextSize(23); pT.setLetterSpacing(0);
    float w = pT.measureText(toast) + 84;
    if (style == Style.WII && tab == 0) {
      r1.set(960 - w / 2, 16 - (1 - A) * 40, 960 + w / 2, 68 - (1 - A) * 40);
    } else {
      r1.set(960 - w / 2, 956 + (1 - A) * 40, 960 + w / 2, 1018 + (1 - A) * 40);
    }
    glass(c, r1, 31, 1, false);
    text(c, toast, 960, r1.centerY() + 8, 23, tMed, cFg, 1, 0);
    A = a0;
  }

  void drawLaunch(Canvas c) {
    float p = launch.x; if (p < .002f || launchItem == null) return; float q = Math.min(1, p);
    if (style == Style.WII) {
      // Authentic Wii smooth fade-to-black channel launch (while 02. Channel Intro.mp3 plays!)
      pF.setColor(((int) (255 * q) << 24));
      c.drawRect(0, 0, 1920, 1080, pF);
      return;
    }
    r1.set(lerp(lFrom.left, 0, q), lerp(lFrom.top, 0, q), lerp(lFrom.right, 1920, q), lerp(lFrom.bottom, 1080, q));
    float rad = lerp(24, 0, q);
    pF.setColor(0xFF000000); c.drawRoundRect(r1, rad, rad, pF);
    Bitmap b = heroBmp(launchItem);
    if (b != null) { pB.setColorFilter(mono && style == Style.VANILLA ? gray : null); pB.setAlpha((int) (200 * (1 - q * .7f))); c.drawBitmap(b, null, r1, pB); pB.setColorFilter(null); pB.setAlpha(255); }
    Gfx.logo(c, r1.centerX(), r1.centerY(), 120 * q, (int) (255 * q * (1 - q) * 2) << 24 | 0xFFFFFF, pI);
  }
}
