// Generated from VanillaView.java by tools/j2js.py — do not edit; put changes in overrides.js.
// nested classes provided by runtime.js: Val, BoolVal, Opt, Cat, Row, Done
var VanillaView = (function () {
  const $S = {};
  let TABS = ["Home", "Apps", "Search", "Settings"];
  let T_SEARCH = 2, T_SET = 3, NT = 4;
  let live = null;
  let introShown = false;
  let NAP = [300000, 900000, 1800000, 3600000, 14400000, Integer.MAX_VALUE];
  let KB = [["1234567890", "qwertyuiop", "asdfghjkl@", "zxcvbnm.-_"], ["1234567890", "!#$%^&*()+", "=?/\\:;\"'~`", "<>[]{}|,€£"]];
  let KBS = ["#+=", "SHIFT", "SPACE", "SPACE", "SPACE", "SPACE", "DELETE", "DELETE", "DONE", "DONE"];
  let CATS = ["Game", "Music & audio", "Video", "Photos", "Social", "News", "Maps", "Productivity"];
  function notifyPrefs() {
      let v = live;
      if (v != null) v.post(() => { v.loadPrefs(); if (v.tab == T_SET) v.buildSettings(); v.invalidate(); });
    }
  function clamp(v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
  function ease(t) { return 1 -  Math.pow(1 - t, 3); }
  function bars(lvl) { let b = new StringBuilder(); for (let i = 0; i < 4; i++) b.append(i < lvl ? "●" : "○"); return b.toString(); }
  function bt(d, m) { try { let o = BluetoothDevice.class.getMethod(m).invoke(d); return o instanceof $JBoolean &&  o; } catch (e) { return false; } }
  function btBattery(d) { try { return  BluetoothDevice.class.getMethod("getBatteryLevel").invoke(d); } catch (e) { return -1; } }
  function napName(ms) { return ms >= Integer.MAX_VALUE ? "Never" : ms < 3600000 ? (ms / 60000) + " min" : (ms / 3600000) + " h"; }
  function VanillaView(a) {
    const self = this instanceof VanillaView ? this : Object.create(VanillaView.prototype);
    for (const k of $SK) Object.defineProperty(self, k, Object.getOwnPropertyDescriptor($S, k));
    const {invalidate, postInvalidate, postInvalidateOnAnimation, getContext, getWidth, getHeight, post, postDelayed, removeCallbacks, setFocusable, requestFocus, isShown, hasWindowFocus} = ViewBase(self);
    let act = null;
    let ui = new Handler(Looper.getMainLooper());
    let springs = [];
    let pB = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG),
        pF = new Paint(Paint.ANTI_ALIAS_FLAG),
        pT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG),
        pG = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG),
        pI = new Paint(Paint.ANTI_ALIAS_FLAG);
    let wallM = new Matrix(), snapM = new Matrix(), tm = new Matrix();
    let r1 = new RectF(), r2 = new RectF(), ovFrom = new RectF(), ovTo = new RectF(), lFrom = new RectF();
    let tBold = null, tMed = null, tReg = null, tLight = null, tMono = Typeface.MONOSPACE;
    let sheen = null, rim = null, glare = null;
    let gray = null;
    let cm = new ColorMatrix();
    let S = 1, A = 1, dt = 0;
    let last = 0;
    let anim = false, dark = false, userDark = false, mono = false, reduced = false, h24 = false, bgmOn = false, resumedActive = false;
    let style = 0;
    let wallStyle = null;
    let cBg = 0, cFg = 0, cDim = 0, cTile = 0, cTint = 0, cAccent = 0, cAccentText = 0, cCard = 0, cBorder = 0;
    let wall = null, wallBlur = null, snap = null;
    let wallSh = null, snapSh = null;
    let apps = [], shown = [], inputs = [];
    let orderedCache = [], tvDockCache = [], tvGridCache = [];
    let rows = [];
    let loading = true;
    let gen = 0;
    let gridSc = new JMap();
    let tab = 0, zone = 1, bar = 0, hRow = 0, aIdx = 0, sIdx = 0, sCatIdx = 0, sPane = 0, overlay = 0, ovIdx = 0;
    let page = "Style";
    let pages = [];
    let sCats = [];
    let sOpts = [], ovOpts = [];
    let ovItem = null, hero = null, heroOld = null, launchItem = null;
    let tabX = jarr(NT, "F"), tabW = jarr(NT, "F");
    let capL = 0, capR = 0;
    let wiiPage = 0, wiiRow = 0, wiiCol = 0, wiiZone = 0, wiiDock = 0, wiiPrevBtn = 1, xmbCat = 0;
    let tvRow = 0, tvCol = 0, tvSideIdx = 1;
    let tvSideOpen = false;
    let wiiPrev = null, wiiPrevLast = null;
    let wiiFrom = new RectF(154, 72, 530, 270);
    let wiiSc = new JMap();
    let tvSc = new JMap(), tvGridSc = new JMap();
    let wiiPageX = new Spring(0, 175, 23, .003), wiiPrevP = new Spring(0, 210, 23, .003),
        wiiHandX = new Spring(340, 250, 24, .4), wiiHandY = new Spring(180, 250, 24, .4),
        tvScrollY = new Spring(0, 200, 24, .4), tvSideP = new Spring(0, 260, 26, .003),
        tvTiltY = new Spring(0, 150, 9, .002),
        carPos = new Spring(0, 200, 23, .002), carNavA = new Spring(0, 220, 25, .003),
        xmbCatX = new Spring(0, 210, 24, .003), xmbRowY = new Spring(0, 220, 24, .003),
        sCatHi = new Spring(0, 280, 28, .2), sPaneA = new Spring(0, 240, 26, .003);
    let hY = sp(0), aY = sp(0), sHi = sp(0), sY = sp(0), wx = sp(0), wy = sp(0),
        ovHi = new Spring(0, 280, 27, .002), lensX = new Spring(0, 250, 23, .2), lensW = new Spring(0, 250, 23, .2),
        barV = new Spring(1, 210, 28, .002), fade = new Spring(1, 155, 24, .002),
        heroF = new Spring(1, 125, 22, .002), launch = new Spring(0, 175, 24, .002),
        ovP = new Spring(0, 240, 26, .002), toastA = new Spring(0, 220, 26, .002);
    let toast = "";
    let closing = false;
    let onboarding = null;
    let tick = (function $r1() { invalidate(); ui.postDelayed($r1, style == Style.WII ? 650 : (60000 - System.currentTimeMillis() % 60000 + 30)); });
    let reloadR = (function $r2() { reload(); });
    let toastOff = (function $r3() { toastA.set(0); kick(); });
    let intro = false;
    let introT = 0;
    let chimed = false;
    let rebuildS = () => { if (tab == T_SET && overlay == 0) { buildSettings(); kick(); } };
    let found = [];
    let forgetAddr = "";
    let forgetUntil = 0;
    let kbSet = 0, kbR = 0, kbC = 0;
    let kbShift = false, kbSecret = false, kbShow = false;
    let kbText = "", kbTitle = "";
    let kbDone = null;
    let used = new JMap();
    let lastFocus = null;
    let sweep = new Spring(1, 26, 10, .002), tilt = new Spring(0, 150, 9, .002);
    let cam = new Camera();
    let tm2 = new Matrix();
    let band = new LinearGradient(0, 0, 1, .6, [0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF], [.32, .5, .68], Shader.TileMode.CLAMP);
    let radBusy = new JSet();
    let query = "";
    let qIdx = 0, qZone = 0;
    let qY = sp(0);
    let results = [];
    let searchSc = new JMap();
    let kbCompact = false;
    let kbLive = null;
    function sp(v) { let s = new Spring(v, 185, 24, .3); springs.add(s); return s; }
    function ctx() { return getContext(); }
    function initCategories() {
        sCats.clear();
        let c = ctx();
        sCats.add(new Cat("palette", "Style", "Choose a complete homescreen theme, animation style, and soundscape", () => Style.name(style)));
        sCats.add(new Cat("sun", "Appearance", "Fine-tune wallpaper, dark mode, clock format, and motion", () => (userDark ? "Dark" : "Light") + " · " + wallStyle));
        sCats.add(new Cat("vol", "Display & sound", "Navigation sounds, menu music, screen saver, and TV display", () => Prefs.b(c, "sfx", true) ? "Sounds on" : "Muted"));
        sCats.add(new Cat("wifi", "Network", "Wi-Fi connection, IP diagnostics, and nearby networks", () => Sys.ip(c)));
        sCats.add(new Cat("bt", "Bluetooth", "Remotes, headphones, controllers, and nearby pairing", () => { let ba = BluetoothAdapter.getDefaultAdapter(); return ba != null && ba.isEnabled() ? "On" : "Off"; }));
        sCats.add(new Cat("shield", "Privacy & Shield", "System-wide DNS ad blocking and Fire TV telemetry status", () => Sys.dnsName(c)));
        sCats.add(new Cat("remote", "Remote & Home", "Customize Home, Settings, Recents, Input, and Voice keys", () => HomeService.inst != null ? "Active" : "Standby"));
        sCats.add(new Cat("grid", "Apps", "Manage hidden apps, favorites, recents, and tile ordering", () => shown.size() + " apps"));
        sCats.add(new Cat("gear", "System", "Direct shortcuts into Fire TV system utilities", () => "Fire TV"));
        sCats.add(new Cat("info", "About", "Device hardware, memory, storage, and vanillaOS build info", () => "v2.0"));
      }
    function loadPrefs() {
        let c = ctx();
        style = Style.current(c);
        userDark = Prefs.b(c, "dark", false);
        dark = Style.isDark(style, userDark);
        mono = Prefs.b(c, "mono", true);
        reduced = Prefs.b(c, "reduced", false);
        h24 = Prefs.b(c, "h24", true);
        bgmOn = Prefs.b(c, "bgm", true);
        wallStyle = Prefs.s(c, "wall", "soft");

        if (style == Style.APPLE_TV) {
          cBg = (0xFF0E1117|0); cFg = (0xFFF5F7FA|0); cDim = (0xFF9EA8BC|0); cTile = (0xFF1C202B|0); cTint = 0x22FFFFFF;
          cCard = 0x1EFFFFFF; cAccent = (0xFFF5F7FA|0); cAccentText = (0xFF14171F|0); cBorder = 0x2EFFFFFF;
        } else if (style == Style.WII) {
          cBg = (0xFFE8EAEE|0); cFg = (0xFF2E3642|0); cDim = (0xFF727E90|0); cTile = (0xFFFFFFFF|0); cTint = (0xCCFFFFFF|0);
          cCard = (0xF2FFFFFF|0); cAccent = (0xFF28A9F4|0); cAccentText = (0xFFFFFFFF|0); cBorder = 0x3328A9F4;
        } else if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) {
          cBg = (0xFF06070B|0); cFg = (0xFFF5F7FC|0); cDim = (0xFF969EB2|0); cTile = (0xFF141720|0); cTint = 0x1EFFFFFF;
          cCard = 0x16FFFFFF; cAccent = (0xFFF2F5FA|0); cAccentText = (0xFF0A0C12|0); cBorder = 0x2CFFFFFF;
        } else if (style == Style.NOIR) {
          cBg = (0xFF050506|0); cFg = (0xFFF4F1EA|0); cDim = (0xFF8E887E|0); cTile = (0xFF121215|0); cTint = 0x16FFFFFF;
          cCard = (0xFF121216|0); cAccent = (0xFFF5A623|0); cAccentText = (0xFF0A0804|0); cBorder = 0x38F5A623;
        } else if (style == Style.XMB) {
          cBg = (0xFF06162E|0); cFg = (0xFFF2F9FF|0); cDim = (0xFF8EC5E8|0); cTile = (0xFF0B2545|0); cTint = 0x208CD8FF;
          cCard = 0x1A8CD8FF; cAccent = (0xFF56CCF2|0); cAccentText = (0xFF041426|0); cBorder = 0x4456CCF2;
        } else if (style == Style.RETRO) {
          cBg = (0xFF050E0B|0); cFg = (0xFFD8FFE8|0); cDim = (0xFF5BB882|0); cTile = (0xFF0A1713|0); cTint = 0x1A39FF88;
          cCard = (0xFF0A1A15|0); cAccent = (0xFF39FF88|0); cAccentText = (0xFF04120B|0); cBorder = 0x4839FF88;
        } else if (style == Style.NORDIC) {
          cBg = (0xFFF5F1EA|0); cFg = (0xFF232523|0); cDim = (0xFF7B766E|0); cTile = (0xFFFCFBF8|0); cTint = (0xC8FCFBF8|0);
          cCard = (0xE6FCFBF8|0); cAccent = (0xFFD96B43|0); cAccentText = (0xFFFFFFFF|0); cBorder = 0x26D96B43;
        } else {
          cBg = dark ? (0xFF08090D|0) : (0xFFF2F3F7|0); cFg = dark ? (0xFFF6F7FA|0) : (0xFF0C0D12|0); cDim = dark ? (0xFF8E93A2|0) : (0xFF686D7C|0);
          cTile = dark ? (0xFF171920|0) : (0xFFFFFFFF|0); cTint = dark ? 0x18FFFFFF : (0x92FFFFFF|0);
          cCard = dark ? 0x14FFFFFF : (0xB8FFFFFF|0); cAccent = dark ? (0xFFF6F7FA|0) : (0xFF11131A|0); cAccentText = dark ? (0xFF0C0D12|0) : (0xFFFFFFFF|0);
          cBorder = dark ? 0x22FFFFFF : 0x14000000;
        }
        wall = null;
        Sfx.ensureStyle(style);
        let bgmOk = resumedActive && (onboarding == null || !onboarding.active || onboarding.wantsBgm());
        Sfx.syncBgm(c, bgmOk, wiiPrev != null);
        ui.removeCallbacks(tick);
        if (resumedActive) ui.post(tick);
      }
    function onSizeChanged(w, h, ow, oh) { S = w / 1920.0; }
    function makeWall() {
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
    function reloadSoon() { ui.removeCallbacks(reloadR); ui.postDelayed(reloadR, 700); }
    function reload() {
        let g = ++gen; let c = ctx().getApplicationContext();
        new Thread(() => {
          let a = Sys.apps(c), in_ = Sys.inputs(c); let u = Sys.usage(c);
          ui.post(() => { if (g != gen) return; apps = a; inputs = in_; used = u; loading = false; rebuild(); });
        }).start();
      }
    function byPkg(p) { for (let i  of  apps) if (i.pkg.equals(p)) return i; return null; }
    function wiiItems() { return orderedCache; }
    function tvosDockItems() { return tvDockCache; }
    function tvosGridItems() { return tvGridCache; }
    function rebuildOrderedCache() {
        let out = [];
        let seen = new JSet();
        for (let p  of  Prefs.list(ctx(), "fav")) {
          let i = byPkg(p);
          if (i != null && shown.contains(i) && seen.add(i.id)) out.add(i);
        }
        for (let i  of  shown) if (seen.add(i.id)) out.add(i);
        for (let i  of  inputs) if (seen.add(i.id)) out.add(i);
        orderedCache = out;
        tvDockCache = [];
        tvGridCache = [];
        for (let i = 0; i < out.size(); i++) {
          if (i < 6) tvDockCache.add(out.get(i));
          else tvGridCache.add(out.get(i));
        }
        if (tvGridCache.isEmpty() && !out.isEmpty()) tvGridCache.addAll(out);
        if (tvRow == 0) tvCol = Math.max(0, Math.min(tvCol, Math.max(0, tvDockCache.size() - 1)));
        else if (tvRow > 0) {
          let maxR = Math.max(0, (tvGridCache.size() + 5) / 6);
          if (maxR == 0) { tvRow = 0; tvCol = Math.max(0, Math.min(tvCol, Math.max(0, tvDockCache.size() - 1))); }
          else {
            tvRow = Math.min(tvRow, maxR);
            let rowStart = (tvRow - 1) * 6;
            let rowLen = Math.min(6, Math.max(1, tvGridCache.size() - rowStart));
            tvCol = Math.max(0, Math.min(tvCol, rowLen - 1));
          }
        }
      }
    function rebuild() {
        let keep = focusItem(); let keepRow = rows.isEmpty() ? "" : rows.get(Math.min(hRow, rows.size() - 1)).title;
        let c = ctx(); let order = Prefs.list(c, "order"), hidden = Prefs.list(c, "hidden");
        let o = []; for (let p  of  order) { let i = byPkg(p); if (i != null) o.add(i); }
        for (let i  of  apps) if (!o.contains(i)) o.add(i);
        shown = []; for (let i  of  o) if (!hidden.contains(i.pkg)) shown.add(i);
        if (!Prefs.b(c, "favinit", false) && !apps.isEmpty()) {
          let f = []; for (let p  of  Sys.FAVS) if (byPkg(p) != null && f.size() < 8) f.add(p);
          for (let i  of  shown) if (f.size() < 5 && !f.contains(i.pkg)) f.add(i.pkg);
          Prefs.putList(c, "fav", f); Prefs.put(c, "favinit", true);
        }
        if (!Prefs.b(c, "cp_fav_init", false) && byPkg(Sys.COMPASSPLATE_PKG) != null) {
          let f = Prefs.list(c, "fav");
          if (!f.contains(Sys.COMPASSPLATE_PKG) && !hidden.contains(Sys.COMPASSPLATE_PKG)) { f.add(0, Sys.COMPASSPLATE_PKG); Prefs.putList(c, "fav", f); }
          Prefs.put(c, "cp_fav_init", true);
        }
        let cols = new JMap(); for (let r  of  rows) cols.put(r.title, r.col);
        rows = [];
        let fv = new Row("Favorites"); for (let p  of  Prefs.list(c, "fav")) { let i = byPkg(p); if (i != null && shown.contains(i)) fv.items.add(i); } if (!fv.items.isEmpty()) rows.add(fv);
        let rc = new Row("Recent"); let byUse = []; for (let i  of  shown) if (used.containsKey(i.pkg) && !(i.sys && i.banner == null)) byUse.add(i);
        Collections.sort(byUse, (x, y) => Long.compare(used.get(y.pkg), used.get(x.pkg)));
        for (let i  of  byUse) if (rc.items.size() < 10) rc.items.add(i);
        if (rc.items.isEmpty()) for (let p  of  Prefs.list(c, "recent")) { let i = byPkg(p); if (i != null && shown.contains(i)) rc.items.add(i); }
        if (!rc.items.isEmpty()) rows.add(rc);
        if (!inputs.isEmpty()) { let r = new Row("Inputs"); r.items.addAll(inputs); rows.add(r); }
        let all = new Row("All apps"); all.items.addAll(shown); if (!all.items.isEmpty()) rows.add(all);
        for (let r  of  rows) { let cc = cols.get(r.title); r.col = cc == null ? 0 : Math.min(cc, r.items.size() - 1); }
        if (keep != null) {
          let best = -1;
          for (let i = 0; i < rows.size(); i++) {
            let j = rows.get(i).items.indexOf(keep);
            if (j >= 0 && (best < 0 || rows.get(i).title.equals(keepRow))) { best = i; rows.get(i).col = j; }
          }
          if (best >= 0) hRow = best;
          let ai = shown.indexOf(keep); if (ai >= 0) aIdx = ai;
        }
        hRow = Math.max(0, Math.min(hRow, Math.max(0, rows.size() - 1)));
        aIdx = Math.max(0, Math.min(aIdx, Math.max(0, shown.size() - 1)));
        rebuildOrderedCache();
        if (tab == T_SET) buildSettings();
        search(); syncCarousel(true); updateWiiHand(true); kick();
      }
    function listToggle(key, pkg, front) {
        let l = Prefs.list(ctx(), key); let had = l.remove(pkg);
        if (front) l.add(0, pkg); else if (!had) l.add(pkg);
        while (l.size() > 12 && "recent".equals(key)) l.remove(l.size() - 1);
        Prefs.putList(ctx(), key, l);
      }
    function resumed() {
        resumedActive = true;
        loadPrefs();
        refreshUsage(); launch.snap(0);
        ui.removeCallbacks(tick); ui.post(tick);
        if (tab == T_SET) buildSettings();
        let bgmOk = onboarding == null || !onboarding.active || onboarding.wantsBgm();
        Sfx.syncBgm(ctx(), bgmOk, wiiPrev != null);
        kick();
      }
    function paused() {
        resumedActive = false;
        ui.removeCallbacks(tick);
        Sfx.syncBgm(ctx(), false, false);
      }
    function goHome() {
        if (overlay != 0) { overlay = 0; snap = null; }
        wiiPrev = null; wiiPrevLast = null; wiiPrevP.snap(0); wiiZone = 0;
        tvRow = 0; tvCol = 0; tvSideIdx = 1; tvSideOpen = false; tvScrollY.snap(0); tvSideP.snap(0);
        setTab(0); zone = 1; hRow = 0; xmbCat = 0; xmbCatX.snap(0); xmbRowY.snap(0);
        for (let r  of  rows) r.col = 0;
        wiiPage = 0; wiiRow = 0; wiiCol = 0; wiiPageX.snap(0);
        let bgmOk = resumedActive && (onboarding == null || !onboarding.active || onboarding.wantsBgm());
        Sfx.syncBgm(ctx(), bgmOk, false);
        syncCarousel(true); updateWiiHand(true); focusChanged(); kick();
      }
    function kick() { invalidate(); }
    function say(s) { toast = s; toastA.set(1); ui.removeCallbacks(toastOff); ui.postDelayed(toastOff, 2400); kick(); }
    function focusItem() {
        if (tab == 0) {
          if (style == Style.APPLE_TV) {
            if (tvSideOpen) {
              let pi = tvSideIdx - 6;
              return pi >= 0 && pi < tvDockCache.size() ? tvDockCache.get(pi) : null;
            }
            if (tvRow < 0) return null;
            if (tvRow == 0) return tvCol >= 0 && tvCol < tvDockCache.size() ? tvDockCache.get(tvCol) : null;
            let idx = (tvRow - 1) * 6 + tvCol;
            return idx >= 0 && idx < tvGridCache.size() ? tvGridCache.get(idx) : null;
          }
          if (style == Style.WII) {
            if (wiiPrev != null) return wiiPrev;
            if (wiiZone == 1) return null;
            let list = wiiItems();
            let idx = wiiPage * 12 + wiiRow * 4 + wiiCol;
            return idx >= 0 && idx < list.size() ? list.get(idx) : null;
          }
          if (style == Style.XMB) {
            if (xmbCat < rows.size()) { let r = rows.get(xmbCat); return r.items.isEmpty() ? null : r.items.get(Math.min(r.col, r.items.size() - 1)); }
            return null;
          }
          if (!rows.isEmpty()) { let r = rows.get(hRow); return r.items.isEmpty() ? null : r.items.get(Math.min(r.col, r.items.size() - 1)); }
        }
        if (tab == 1 && !shown.isEmpty()) return shown.get(aIdx);
        if (tab == T_SEARCH && qZone == 1 && !results.isEmpty()) return results.get(Math.min(qIdx, results.size() - 1));
        return null;
      }
    function syncCarousel(snap) {
        if (rows.isEmpty()) return;
        let r = rows.get(Math.min(hRow, rows.size() - 1));
        if (snap) carPos.snap(r.col); else carPos.set(r.col);
      }
    function updateWiiHand(snap) {
        let tx, ty;
        if (wiiZone == 0) {
          tx = 152 + wiiCol * (376 + 34) + 318;
          ty = 76 + wiiRow * (196 + 26) + 144;
        } else {
          tx = wiiDock == 0 ? 205 : wiiDock == 1 ? 386 : 1735;
          ty = wiiDock == 1 ? 964 : 935;
        }
        if (snap) { wiiHandX.snap(tx); wiiHandY.snap(ty); } else { wiiHandX.set(tx); wiiHandY.set(ty); }
      }
    function focusChanged() {
        let lt = zone == 0 && bar < NT ? bar : tab;
        lensX.set(tabX[lt] + tabW[lt] / 2); lensW.set(tabW[lt] - 12);
        if (lensW.x == 0) { lensX.snap(lensX.target); lensW.snap(lensW.target); }
        let fx = 960, fy = 540;
        if (tab == 0) {
          if (style == Style.APPLE_TV) {
            tvSideP.set(tvSideOpen ? 1.0 : 0.0);
            if (tvRow <= 0) tvScrollY.set(0.0);
            else tvScrollY.set(840.0 + Math.max(0, tvRow - 2) * 240.0);
            let it = focusItem();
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
            let it = focusItem(); if (it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
            fx = 960 + (carPos.target - Math.max(0, rows.isEmpty() ? 0 : rows.get(hRow).items.size() / 2.0)) * 40.0;
            fy = 820;
          } else if (style == Style.XMB) {
            xmbCatX.set(xmbCat);
            let rowCol = xmbCat < rows.size() ? rows.get(xmbCat).col : 0;
            xmbRowY.set(rowCol);
            let it = focusItem(); if (it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
            fx = 480; fy = 560;
          } else {
            hY.set(hRow * 300);
            for (let r  of  rows) r.sx.set(Math.max(0, (r.col - 4) * 360));
            let it = focusItem(); if (it != hero) { heroOld = hero; hero = it; heroF.snap(0); heroF.set(1); loadBig(it); }
            if (!rows.isEmpty()) { let r = rows.get(hRow); fx = 240 + r.col * 360 - r.sx.target; fy = 690; }
          }
        } else if (tab == 1) {
          let row = $idiv(aIdx , 5); aY.set(row == 0 ? 0 : row * 270 - 100);
          fx = 240 + (aIdx % 5) * 360; fy = 410 + row * 270 - aY.target;
        } else if (tab == T_SEARCH) {
          let row = $idiv(qIdx , 5); qY.set(qZone == 0 || row == 0 ? 0 : row * 270 - 100);
          fx = qZone == 0 ? 500 : 240 + (qIdx % 5) * 360; fy = qZone == 0 ? 206 : 420 + row * 270 - qY.target;
        } else {
          sCatHi.set(sCatIdx * 76.0);
          sPaneA.set(sPane == 1 ? 1.0 : 0.0);
          let rowPitch = "Style".equals(page) ? 84.0 : 84.0;
          sHi.set(sIdx * rowPitch);
          let maxVisible = "Style".equals(page) ? 336.0 : 504.0;
          sY.set(Math.max(0, sIdx * rowPitch - maxVisible));
          fx = sPane == 0 ? 300 : 1280; fy = 350 + sIdx * rowPitch - sY.target;
        }
        if (zone == 0) fy = 75;
        barV.set(zone == 0 || tab == T_SET || tab == T_SEARCH || (tab == 1 && aIdx < 5) || tab == 0 ? 1 : 0);
        wx.set(-(fx - 960) * .022); wy.set(-(fy - 540) * .022);
        let fi = zone == 1 ? focusItem() : null;
        if (fi != lastFocus) { lastFocus = fi; sweep.snap(0); sweep.set(1); }
        kick();
      }
    function setTab(t) {
        if (t != tab) {
          tab = t; fade.snap(0); fade.set(1);
          if (t == T_SET) {
            pages.clear(); sPane = 0; sCatIdx = 0; page = sCats.get(0).name; sIdx = 0; buildSettings();
          }
          if (t == 0) { wiiPrev = null; wiiPrevLast = null; wiiPrevP.snap(0); Sfx.syncBgm(ctx(), resumedActive, false); }
        }
      }
    function key(k, e) {
        if (onboarding != null && onboarding.active && !onboarding.testingLive) {
          return onboarding.key(k, e);
        }
        if (onboarding != null && onboarding.active && onboarding.testingLive) {
          let ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
          let back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B;
          let menu = k == KeyEvent.KEYCODE_MENU;
          if (back || menu || (ok && !(style == Style.WII && wiiPrev == null))) {
            return onboarding.key(k, e);
          }
        }
        let before = sig(), ov = overlay;
        let hadWiiPrev = wiiPrev != null;
        let prevWiiPage = wiiPage;
        let r = key0(k, e); if (!r) return false;
        if (onboarding != null && onboarding.active && onboarding.testingLive && tab != 0) { tab = 0; zone = 1; focusChanged(); }
        let ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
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
          let moved = sig() != before;
          Sfx.play(moved ? Sfx.TICK : Sfx.BUMP, moved ? .92 : .55);
          if (moved && zone == 1 && overlay == 0 && tab < 2) {
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT)
              tilt.v += (k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1) * (style == Style.APPLE_TV ? 11.5 : 8.5);
            if (style == Style.APPLE_TV && !tvSideOpen && (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN))
              tvTiltY.v += (k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1) * 9.5;
          }
        }
        return true;
      }
    function sig() {
        return Objects.hash(qIdx, qZone, tab, zone, bar, hRow, xmbCat,
          rows.isEmpty() ? 0 : rows.get(Math.min(style == Style.XMB ? Math.min(xmbCat, rows.size() - 1) : hRow, rows.size() - 1)).col,
          aIdx, sIdx, sCatIdx, sPane, overlay, ovIdx, kbR, kbC, page,
          wiiPage, wiiRow, wiiCol, wiiZone, wiiDock, wiiPrev != null ? wiiPrev.id : "", wiiPrevBtn,
          tvRow, tvCol, tvSideIdx, tvSideOpen);
      }
    function key0(k, e) {
        let ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
        let back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B, menu = k == KeyEvent.KEYCODE_MENU;
        let dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0,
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
          let it = zone == 1 ? focusItem() : null;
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
          let r = rows.get(hRow);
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
              let n = rows.get(hRow);
              let x = 80 + r.col * 360 - r.sx.target;
              n.col = Math.max(0, Math.min(n.items.size() - 1, Math.round((x - 80 + n.sx.target) / 360.0)));
            }
            if (ok) { let n = rows.get(hRow); open(n.items.get(n.col), 80 + n.col * 360 - n.sx.x, 600); }
          }
        } else if (tab == 1) {
          let n = shown.size();
          if (style == Style.NOIR && dx < 0 && aIdx % 5 == 0) { zone = 0; bar = 1; focusChanged(); return true; }
          if (dx != 0 && n > 0) aIdx = Math.max(0, Math.min(n - 1, aIdx + dx));
          if (dy < 0) { if (aIdx < 5) { zone = 0; bar = 1; } else aIdx -= 5; }
          if (dy > 0 && aIdx + 5 < n) aIdx += 5; else if (dy > 0 && $idiv(aIdx , 5) < $idiv((n - 1) , 5)) aIdx = n - 1;
          if (ok && n > 0) open(shown.get(aIdx), 80 + (aIdx % 5) * 360, 320 + ($idiv(aIdx , 5)) * 270 - aY.x);
        } else if (tab == T_SEARCH) {
          let n = results.size();
          if (qZone == 0) {
            if (dy < 0 || (style == Style.NOIR && dx < 0)) { zone = 0; bar = T_SEARCH; }
            else if (dy > 0 && n > 0) { qZone = 1; qIdx = 0; }
            else if (ok) openSearchKb();
          } else {
            if (style == Style.NOIR && dx < 0 && qIdx % 5 == 0) { zone = 0; bar = T_SEARCH; focusChanged(); return true; }
            if (dx != 0) qIdx = Math.max(0, Math.min(n - 1, qIdx + dx));
            if (dy < 0) { if (qIdx < 5) qZone = 0; else qIdx -= 5; }
            if (dy > 0 && qIdx + 5 < n) qIdx += 5;
            if (ok && n > 0) open(results.get(qIdx), 80 + (qIdx % 5) * 360, 330 + ($idiv(qIdx , 5)) * 270 - qY.x);
          }
        }
        focusChanged(); return true;
      }
    function keyAppleTv(ok, back, menu, dx, dy) {
        if (menu) {
          let it = focusItem();
          if (it != null && it.kind == 0) openMenu(it); else openCC();
          return true;
        }

        // Floating Translucent Left Sidebar open (Image 2!)
        if (tvSideOpen) {
          let pinCount = Math.min(3, tvDockCache.size());
          let maxIdx = 6 + pinCount - 1;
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
              let pi = tvSideIdx - 6;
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
        let dockN = tvDockCache.size();
        let gridN = tvGridCache.size();
        let gridRows = $idiv((gridN + 5) , 6);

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
            let rowLen = Math.min(6, gridN - (tvRow - 1) * 6);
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
            let rowLen = Math.min(6, gridN - (tvRow - 1) * 6);
            tvCol = Math.min(tvCol, Math.max(0, rowLen - 1));
          }
        }
        if (ok) {
          let it = focusItem();
          if (it != null) {
            let x = 112 + tvCol * 286;
            let y = tvRow == 0 ? (709 - tvScrollY.x) : (948 + (tvRow - 1) * 240 - tvScrollY.x);
            open(it, x, y);
          }
        }
        focusChanged(); return true;
      }
    function keyWii(ok, back, menu, dx, dy) {
        let list = wiiItems();
        let totalPages = Math.max(1, (list.size() + 11) / 12);

        // Channel Preview Modal open (Image 2)
        if (wiiPrev != null) {
          if (back) { wiiPrev = null; wiiPrevP.set(0); Sfx.syncBgm(ctx(), resumedActive, false); kick(); return true; }
          if (dx != 0) { wiiPrevBtn = dx < 0 ? 0 : 1; kick(); return true; }
          if (dy != 0 && !list.isEmpty()) {
            let cur = list.indexOf(wiiPrev);
            let nxt = (cur + (dy > 0 ? 1 : -1) + list.size()) % list.size();
            wiiPrev = wiiPrevLast = list.get(nxt); loadBig(wiiPrev);
            wiiPage = $idiv(nxt , 12); wiiRow = $idiv((nxt % 12) , 4); wiiCol = nxt % 4; wiiPageX.set(wiiPage);
            StylesUI.wiiSlotRect(wiiCol, wiiRow, 0, wiiFrom);
            Sfx.play(Sfx.PAGE); kick(); return true;
          }
          if (ok) {
            if (wiiPrevBtn == 0) { wiiPrev = null; wiiPrevP.set(0); Sfx.syncBgm(ctx(), resumedActive, false); kick(); }
            else { let target = wiiPrev; wiiPrev = null; wiiPrevLast = null; wiiPrevP.snap(0); open(target, 760, 420); }
            return true;
          }
          if (menu && wiiPrev.kind == 0) { openMenu(wiiPrev); return true; }
          return true;
        }

        if (menu) {
          let it = focusItem();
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
          let it = focusItem();
          if (it != null) {
            StylesUI.wiiSlotRect(wiiCol, wiiRow, 0, wiiFrom);
            wiiPrev = wiiPrevLast = it; wiiPrevBtn = 1; wiiPrevP.snap(0); wiiPrevP.set(1); loadBig(it);
            Sfx.syncBgm(ctx(), resumedActive, true); // Play 06. Shop Channel Title.mp3 @ 45%
          }
        }
        focusChanged(); return true;
      }
    function keyXmb(ok, back, menu, dx, dy) {
        let nRows = rows.size(), totalCats = nRows + 3;
        if (menu) {
          let it = focusItem();
          if (it != null && it.kind == 0) openMenu(it); else openCC();
          return true;
        }
        if (dx != 0) {
          xmbCat = Math.max(0, Math.min(totalCats - 1, xmbCat + dx));
          if (xmbCat < nRows) xmbRowY.snap(rows.get(xmbCat).col);
        }
        if (dy != 0 && xmbCat < nRows) {
          let r = rows.get(xmbCat);
          if (!r.items.isEmpty()) r.col = Math.max(0, Math.min(r.items.size() - 1, r.col + dy));
        }
        if (back && xmbCat != 0) xmbCat = 0;
        if (ok) {
          if (xmbCat < nRows) {
            let r = rows.get(xmbCat);
            if (!r.items.isEmpty()) open(r.items.get(r.col), 420, 500);
          } else if (xmbCat == nRows) { setTab(T_SEARCH); zone = 1; bar = T_SEARCH; qZone = 0; }
          else if (xmbCat == nRows + 1) { openSettings(); }
          else openCC();
        }
        focusChanged(); return true;
      }
    function keySettings(ok, back, dx, dy) {
        if (sPane == 0) { // Left Category Sidebar
          if (back) {
            if (style == Style.WII || style == Style.APPLE_TV) { setTab(0); zone = 1; bar = 0; }
            else { zone = 0; bar = T_SET; }
            focusChanged(); return true;
          }
          if (dy != 0) {
            let nxt = sCatIdx + dy;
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
          let j = sIdx + dy;
          while (j >= 0 && j < sOpts.size() && sOpts.get(j).hdr) j += dy;
          if (j < 0 && style != Style.WII) { zone = 0; bar = T_SET; }
          else if (j >= 0 && j < sOpts.size()) sIdx = j;
        }
        if ((ok || dx > 0) && !sOpts.isEmpty() && sIdx < sOpts.size()) {
          let o = sOpts.get(sIdx);
          if (o.run != null && (ok || (!o.nav && o.styleIdx < 0))) o.run.run();
        }
        focusChanged(); return true;
      }
    function keyOverlay(ok, back, menu, dx, dy) {
        if (overlay == 3) { kbNav(ok, back, menu, dx, dy); return; }
        if (back || menu) { closeOverlay(); return; }
        let n = ovOpts.size(); if (n == 0) return;
        if (dy != 0) ovIdx = Math.max(0, Math.min(n - 1, ovIdx + dy));
        let o = ovOpts.get(ovIdx);
        if (overlay == 1 && "Volume".equals(o.label) && dx != 0) {
          let am =  ctx().getSystemService(Context.AUDIO_SERVICE);
          am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dx > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
        } else if (ok && o.run != null) o.run.run();
        ovHi.set(ovIdx); kick();
      }
    function open(it, x, y) {
        if (it.kind == 0) listToggle("recent", it.pkg, true);
        if (style == Style.WII) Sfx.playWiiLaunch(ctx()); // 02. Channel Intro.mp3 plays cleanly on Wii app launch!
        launchItem = it; lFrom.set(x, y, x + 320, y + 180); launch.snap(0); launch.set(1); kick();
        ui.postDelayed(() => {
          if (!Sys.launch(act, it)) {
            launch.snap(0);
            say(it.kind == 1 ? "Couldn't switch input. Opening Fire TV Home" : "Couldn't open " + it.label);
            if (it.kind == 1) Sys.stockHome(act);
          }
          ui.postDelayed(() => { launch.snap(0); kick(); }, 1500);
        }, style == Style.WII ? 420 : (reduced ? 0 : 170));
      }
    function makeSnap() {
        try {
          snap = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888); let sc = new Canvas(snap); sc.scale(.25, .25);
          let d = dt; dt = 0; let an = anim; drawScene(sc); dt = d; anim = an;
          snap = Gfx.blur(snap, 480, 270, 5, 3, false);
          snapSh = new BitmapShader(snap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP); snapM.setScale(4, 4);
        } catch (t) { snap = null; snapSh = null; }
      }
    function showOverlay(kind, from, to) {
        ovFrom.set(from); ovTo.set(to); makeSnap(); overlay = kind; ovIdx = 0; ovHi.snap(0);
        ovP.snap(0); ovP.set(1); closing = false; kick();
      }
    function closeOverlay() { closing = true; ovP.set(0); kick(); }
    function openCC() {
        if (overlay != 0) return;
        if (HomeService.inst != null) { HomeService.inst.showPanel(Panel.SETTINGS); return; }
        let c = ctx(); ovOpts.clear();
        ovOpts.add(new Opt("vol", "Volume", () => { let am =  c.getSystemService(Context.AUDIO_SERVICE); return am.isStreamMute(AudioManager.STREAM_MUSIC) ? "Muted" : (100 * am.getStreamVolume(AudioManager.STREAM_MUSIC) / Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC))) + "%"; },
          () => ( c.getSystemService(Context.AUDIO_SERVICE)).adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0)));
        ovOpts.add(new Opt("palette", "Style", () => Style.name(style), () => applyStyle((style + 1) % Style.COUNT)));
        ovOpts.add(new Opt("shield", "Ad blocker", () => Sys.dnsName(c), cycleDns));
        if (style == Style.VANILLA) ovOpts.add(new Opt(userDark ? "sun" : "moon", "Appearance", () => userDark ? "Dark" : "Light", () => setPref("dark", !userDark)));
        ovOpts.add(new Opt("moon", "Sleep", null, () => { let s = HomeService.inst; if (s == null || !s.sleep()) say("Sleep needs the vanillaOS service. Run the installer"); }));
        for (let i = 0; i < Math.min(3, inputs.size()); i++) {
          let in_ = inputs.get(i);
          ovOpts.add(new Opt("tv", in_.label, () => in_.sub, () => { closeOverlay(); open(in_, 1400, 400); }));
        }
        ovOpts.add(new Opt("wifi", "Network", () => Sys.ip(c), () => { overlay = 0; snap = null; openPage("Network"); }));
        ovOpts.add(new Opt("gear", "All Settings", null, () => { overlay = 0; snap = null; openSettings(); }));
        if (style == Style.APPLE_TV) {
          let ccH = Math.min(910.0, 224.0 + ovOpts.size() * 82.0 + 22.0);
          r1.set(1796, 40, 1868, 98); r2.set(1292, 118, 1868, 118 + ccH); showOverlay(1, r1, r2);
        } else {
          r1.set(1792, 43, 1856, 107); r2.set(1310, 32, 1886, 1048); showOverlay(1, r1, r2);
        }
      }
    function openMenu(it) {
        let c = ctx(); ovOpts.clear(); ovItem = it; let fav = Prefs.list(c, "fav").contains(it.pkg);
        ovOpts.add(new Opt("play", "Open", null, () => { overlay = 0; snap = null; wiiPrev = null; wiiPrevP.snap(0); open(it, 760, 450); }));
        ovOpts.add(new Opt("star", fav ? "Remove from Favorites" : "Add to Favorites", null, () => { listToggle("fav", it.pkg, false); closeOverlay(); rebuild(); say(fav ? "Removed from Favorites" : "Added to Favorites"); }));
        ovOpts.add(new Opt("up", "Move to front", null, () => { let o = []; for (let i  of  shown) o.add(i.pkg); o.remove(it.pkg); o.add(0, it.pkg); Prefs.putList(c, "order", o); if (fav) listToggle("fav", it.pkg, true); closeOverlay(); rebuild(); }));
        ovOpts.add(new Opt("eye", "Hide", null, () => { listToggle("hidden", it.pkg, false); closeOverlay(); rebuild(); say("Hidden. Restore in Settings → Apps"); }));
        if (it.url == null) {
          ovOpts.add(new Opt("info", "App info", null, () => { closeOverlay(); Sys.start(c, new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + it.pkg))); }));
          ovOpts.add(new Opt("trash", "Uninstall", null, () => { closeOverlay(); Sys.start(c, new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + it.pkg))); }));
        }
        let tx = 720, ty = 420;
        if (tab == 0 && style == Style.VANILLA && !rows.isEmpty()) { let rw = rows.get(hRow); tx = 80 + rw.col * 360 - rw.sx.x; ty = 600; }
        else if (tab == T_SEARCH) { tx = 80 + (qIdx % 5) * 360; ty = 330 + ($idiv(qIdx , 5)) * 270 - qY.x; }
        else if (tab == 1) { tx = 80 + (aIdx % 5) * 360; ty = 320 + ($idiv(aIdx , 5)) * 270 - aY.x; }
        let mh = 148 + ovOpts.size() * 78, mx = tx + 372 + 480 < 1890 ? tx + 372 : Math.max(40, tx - 52 - 480), my = Math.max(120, Math.min(1040 - mh, ty - 60));
        r1.set(tx, ty, tx + 320, ty + 180); r2.set(mx, my, mx + 480, my + mh); showOverlay(2, r1, r2);
      }
    function applyStyle(st) {
        Style.set(ctx(), st);
        Prefs.saveLocalState(ctx());
        loadPrefs();
        if (overlay != 0) makeSnap();
        if (tab == T_SET) buildSettings();
        Sfx.play(Sfx.SELECT);
        say("Style changed to " + Style.name(st));
        kick();
      }
    function cycleDns() {
        let c = ctx();
        let cur = Sys.canWrite(c) ? Sys.dnsHost(c) : (Prefs.b(c, "adblock_on", true) ? Prefs.s(c, "adblock_provider", Sys.DNS[1][1]) : "");
        let i = 0; for (let k = 0; k < Sys.DNS.length; k++) if (Sys.DNS[k][1].equals(cur)) i = k;
        let n = Sys.DNS[(i + 1) % Sys.DNS.length];
        let applied = Sys.setDns(c, n[1]);
        Prefs.saveLocalState(c);
        if (!applied) say("Saved " + n[0] + " · Run installer to grant system DNS access");
        else say(n[1].length == 0 ? "Ad blocker off" : "Ad blocker on via " + n[0] + " DNS");
      }
    function setPref(k, v) {
        Prefs.put(ctx(), k, v); Prefs.saveLocalState(ctx()); loadPrefs();
        if (overlay != 0) makeSnap();
        if (tab == T_SET) buildSettings();
        kick();
      }
    function add(l, v, r) { let o = new Opt(null, l, v, r); sOpts.add(o); return o; }
    function nav(p) { add(p, null, () => { pages.add(page); page = p; sIdx = 0; buildSettings(); }).nav = true; }
    function toggle(l, k, d) {
        let o = add(l, null, () => setPref(k, !Prefs.b(ctx(), k, d)));
        o.bval = () => Prefs.b(ctx(), k, d);
      }
    function fixed(s) { return () => s; }
    function buildSettings() {
        let c = ctx(); sOpts.clear();
        switch (page) {
          case "Style":
            for (let i = 0; i < Style.COUNT; i++) {
              let idx = i;
              let o = add(Style.NAMES[i], () => style == idx ? "Active" : "", () => applyStyle(idx));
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
            add("Play startup animation", null, playIntro);
            add("vanillaOS wallpaper", fixed(wallStyle.substring(0, 1).toUpperCase(Locale.US) + wallStyle.substring(1)), () => {
              let n = "soft".equals(wallStyle) ? "grid" : "grid".equals(wallStyle) ? "plain" : "soft";
              Prefs.put(c, "wall", n); loadPrefs(); buildSettings(); kick();
            });
            break;
          case "Privacy & Shield":
            add("Ad blocker (DNS)", () => Sys.dnsName(c), cycleDns);
            let adt = add("Limit ad tracking", null, () => { if (!Sys.setAdLimited(c, !Sys.adLimited(c))) say("Run the installer to grant access"); });
            adt.bval = () => Sys.adLimited(c);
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
            add("Open classic Fire TV Home", null, () => Sys.stockHome(c));
            break;
          case "Apps":
            nav("Hidden apps");
            add("Reset favorites", null, () => { Prefs.put(c, "favinit", false); Prefs.put(c, "cp_fav_init", false); rebuild(); say("Favorites reset"); });
            add("Reset app order", null, () => { Prefs.put(c, "order", ""); rebuild(); say("Order reset"); });
            add("Clear recents", null, () => { Prefs.put(c, "recent", ""); rebuild(); say("Recents cleared"); });
            break;
          case "Hidden apps":
            for (let p  of  Prefs.list(c, "hidden")) {
              let i = byPkg(p);
              add(i == null ? p : i.label, fixed("Unhide"), () => { listToggle("hidden", p, false); rebuild(); buildSettings(); });
            }
            if (sOpts.isEmpty()) add("No hidden apps", null, null);
            break;
          case "System":
            add("Fire TV settings", null, () => Sys.fireSettings(c));
            add("Android Wi-Fi settings", null, () => Sys.start(c, new Intent(Settings.ACTION_WIFI_SETTINGS)));
            add("Display & sound (TV)", null, () => { if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); });
            add("Manage applications", null, () => Sys.start(c, new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)));
            add("Developer options", null, () => Sys.start(c, new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)));
            add("Run first-time setup", null, () => { if (onboarding != null) onboarding.start(); });
            add("Restart vanillaOS", null, act.recreate);
            break;
          case "About":
            let mi = new ActivityManager.MemoryInfo();
            ( c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(mi);
            let fs = new StatFs(Environment.getDataDirectory().getPath());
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
            add("Screen saver style", () => Sys.ambientOn(c) ? "vanillaOS" : "Fire TV", () => { if (!Sys.setAmbient(c, !Sys.ambientOn(c))) say("Run the installer to grant access"); });
            let ss = add("Screen saver", null, () => {
              try { Settings.Secure.putInt(c.getContentResolver(), "screensaver_enabled", Settings.Secure.getInt(c.getContentResolver(), "screensaver_enabled", 1) == 1 ? 0 : 1); }
              catch (e) { say("Run the installer to grant access"); }
            });
            ss.bval = () => Settings.Secure.getInt(c.getContentResolver(), "screensaver_enabled", 1) == 1;
            add("Sleep after", () => napName(Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 0)), () => cycleNap(c));
            hdr("TV Hardware");
            add("Picture settings (TV)", null, () => { if (!Sys.start(c, new Intent(Settings.ACTION_DISPLAY_SETTINGS))) Sys.fireSettings(c); });
            add("Sound settings (TV)", null, () => { if (!Sys.start(c, new Intent(Settings.ACTION_SOUND_SETTINGS))) Sys.fireSettings(c); });
            break;
        }
        sIdx = Math.max(0, Math.min(sIdx, Math.max(0, sOpts.size() - 1)));
        while (sIdx < sOpts.size() - 1 && sOpts.get(sIdx).hdr) sIdx++;
        focusChanged();
      }
    function mul(c, a) { return (Math.max(0, Math.min(255, $i( ((c >>> 24) * a * A)))) << 24) | (c & 0xFFFFFF); }
    function text(c, s, x, y, size, tf, col, align, sp) {
        pT.setTypeface(tf); pT.setTextSize(size); pT.setColor(mul(col, 1)); pT.setLetterSpacing(sp);
        pT.setTextAlign(align == 0 ? Paint.Align.LEFT : align == 1 ? Paint.Align.CENTER : Paint.Align.RIGHT);
        c.drawText(s, x, y, pT); return pT.measureText(s);
      }
    function fit(s, max, size, tf, sp) {
        pT.setTypeface(tf); pT.setTextSize(size); pT.setLetterSpacing(sp);
        if (pT.measureText(s) <= max) return s;
        while (s.length > 1 && pT.measureText(s + "…") > max) s = s.substring(0, s.length - 1);
        return s.trim() + "…";
      }
    function unit(s, r) { tm.setScale(r.width(), r.height()); tm.postTranslate(r.left, r.top); s.setLocalMatrix(tm); }
    function glass$raw(c, r, rad, a, useSnap) {
        let sh = useSnap && snapSh != null ? snapSh : wallSh; let base = sh == snapSh ? snapM : wallM;
        if (!dark && Build.VERSION.SDK_INT >= 28) { pF.setColor(mul(cBg, a)); pF.setShadowLayer(36, 0, 14, mul(0x2A000000, a)); c.drawRoundRect(r, rad, rad, pF); pF.clearShadowLayer(); }
        if (sh != null) { tm.set(base); tm.postScale(1.07, 1.07, r.centerX(), r.centerY()); sh.setLocalMatrix(tm); pG.setShader(sh); pG.setAlpha($i( (255 * a * A))); c.drawRoundRect(r, rad, rad, pG); }
        pF.setColor(mul(cTint, a)); c.drawRoundRect(r, rad, rad, pF);
        unit(sheen, r); pG.setShader(sheen); pG.setAlpha($i( (255 * a * A * (dark ? .32 : .8)))); c.drawRoundRect(r, rad, rad, pG);
        unit(rim, r); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(1.8); pG.setAlpha($i( (255 * a * A * (dark ? .55 : 1)))); c.drawRoundRect(r, rad, rad, pG);
        pG.setStyle(Paint.Style.FILL); pG.setShader(null);
        if (!dark) { pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(0x14000000, a)); c.drawRoundRect(r, rad, rad, pF); pF.setStyle(Paint.Style.FILL); }
      }
    function glass(c, r, rad, a, useSnap) {
      if (a !== 1 || A < .999 || (useSnap && snapSh != null)) { glass$raw(c, r, rad, a, useSnap); return; }
      let l = r.left, t = r.top, rr = r.right, b = r.bottom;
      c.cachedDraw('gl|' + l + ',' + t + ',' + rr + ',' + b + '|' + rad + '|' + dark + '|' + cBg + '|' + cTint + '|' + wallM.m.join(',') + '|' + bmpKey(wallBlur),
        l - 82, t - 82, rr + 82, b + 100, function (cc) { let q = new RectF(l, t, rr, b); glass$raw(cc, q, rad, a, useSnap); });
    }
    function onDraw(c) {
        let now = SystemClock.uptimeMillis(); dt = last == 0 ? .016 : Math.min(.05, (now - last) / 1000.0); last = now;
        anim = false;
        for (let s  of  springs) { if (reduced) s.snap(s.target); else anim |= s.step(dt); }
        if (overlay != 0 && closing && ovP.x < .02) { overlay = 0; snap = null; snapSh = null; closing = false; }
        if (wall == null) makeWall();
        c.save(); c.scale(S, S);
        if (onboarding == null || !onboarding.active || onboarding.closing || onboarding.testSp.x > 0.01) {
          drawScene(c); drawOverlay(c);
        }
        if (onboarding != null && onboarding.active) onboarding.draw(c);
        drawToast(c); drawLaunch(c); if (intro && (onboarding == null || !onboarding.active)) drawIntro(c);
        c.restore();
        // Wii pulse animation keeps focus border gently breathing
        if (tab == 0 && style == Style.WII && !reduced) anim = true;
        if (anim) postInvalidateOnAnimation(); else last = 0;
      }
    function drawScene(c) {
        r1.set(-40 + wx.x, -40 + wy.x, 1960 + wx.x, 1120 + wy.x);
        pB.setColorFilter(null); pB.setAlpha(255); c.drawBitmap(wall, null, r1, pB);
        wallM.setScale(r1.width() / wallBlur.getWidth(), r1.height() / wallBlur.getHeight()); wallM.postTranslate(r1.left, r1.top);

        let a0 = A; A = Math.max(0, Math.min(1, fade.x));
        c.save(); c.translate(0, (1 - A) * 24);
        if (tab == 0) {
          if (style == Style.APPLE_TV) StylesUI.drawAppleTvHome(self, c);
          else if (style == Style.WII) StylesUI.drawWiiHome(self, c);
          else if (style == Style.CAROUSEL_FLAT) StylesUI.drawCarouselHome(self, c, false);
          else if (style == Style.CAROUSEL_3D) StylesUI.drawCarouselHome(self, c, true);
          else if (style == Style.NOIR) StylesUI.drawNoirHome(self, c);
          else if (style == Style.XMB) StylesUI.drawXmbHome(self, c);
          else if (style == Style.RETRO) StylesUI.drawRetroHome(self, c);
          else if (style == Style.NORDIC) StylesUI.drawNordicHome(self, c);
          else drawHome(c);
        } else if (tab == 1) drawApps(c);
        else if (tab == T_SEARCH) drawSearch(c);
        else drawSettings(c);
        c.restore(); A = a0;

        // Top bar visibility: hidden on Apple TV Home, Wii Home, Carousel Home, XMB Home, and Noir (uses left vertical rail)
        if (style == Style.NOIR) {
          if (tab != 0) StylesUI.drawNoirRail(self, c);
        } else if (!(tab == 0 && (style == Style.APPLE_TV || style == Style.WII || style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D || style == Style.XMB))) {
          drawBar(c);
        }
      }
    function drawBar(c) {
        let v = barV.x; if (v < .01) return;
        let a0 = A; A = v; c.save(); c.translate(0, -(1 - v) * 150);
        Gfx.logo(c, 100, 75, 52, mul(style == Style.WII ? cAccent : cFg, 1), pI);
        let x = text(c, "vanilla", 136, 88, 38, tBold, cFg, 0, -.03);
        text(c, "OS", 136 + x, 88, 38, tLight, cDim, 0, -.02);

        // Floating glass nav capsule
        r1.set(capL, 41, capR, 109); glass(c, r1, 34, 1, false);
        let st = Math.min(64, Math.abs(lensX.v) * .045), lw = lensW.x + st, lh = 52 - st * .1;
        let bf = zone == 0 && overlay == 0;
        r2.set(lensX.x - lw / 2, 75 - lh / 2, lensX.x + lw / 2, 75 + lh / 2);
        if (bf && bar < NT) {
          pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r2, lh / 2, lh / 2, pF);
        } else {
          pF.setColor(mul(dark ? 0x26FFFFFF : (0xEBFFFFFF|0), 1)); c.drawRoundRect(r2, lh / 2, lh / 2, pF);
          unit(rim, r2); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(1.4); pG.setAlpha($i( (255 * A)));
          c.drawRoundRect(r2, lh / 2, lh / 2, pG); pG.setStyle(Paint.Style.FILL); pG.setShader(null);
        }
        for (let i = 0; i < NT; i++) {
          let under = bf && bar < NT && Math.abs(lensX.x - tabX[i] - tabW[i] / 2) < tabW[i] / 2;
          text(c, TABS[i], tabX[i] + tabW[i] / 2, 84, 25, i == tab ? tBold : tMed, under ? cAccentText : i == tab ? cFg : cDim, 1, 0);
        }

        // Right status & Control Center button
        let cf = bf && bar == NT; r1.set(1792, 43, 1856, 107);
        if (cf) { pF.setColor(mul(cAccent, 1)); c.drawOval(r1, pF); } else glass(c, r1, 32, 1, false);
        Gfx.icon(c, "cc", 1824, 75, 28, mul(cf ? cAccentText : cFg, 1), pI);

        let d = new Date();
        text(c, new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(d), 1764, 81, 36, tBold, cFg, 2, -.02);
        let dns = Sys.dnsName(ctx());
        let sub = new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(d).toUpperCase(Locale.US);
        let sw = text(c, sub, 1764, 105, 13, tMono, cDim, 2, .16);
        if (dns != null && !dns.isEmpty() && !"Off".equals(dns)) {
          pF.setColor(mul((0xFF34D399|0), 1)); c.drawCircle(1764 - sw - 12, 100, 4, pF);
        }
        c.restore(); A = a0;
      }
    function layoutBar() {
        pT.setTypeface(tMed); pT.setTextSize(25); pT.setLetterSpacing(0);
        let t = 0; for (let i = 0; i < NT; i++) { tabW[i] = pT.measureText(TABS[i]) + 64; t += tabW[i]; }
        let x = 960 - t / 2; for (let i = 0; i < NT; i++) { tabX[i] = x; x += tabW[i]; }
        capL = tabX[0] - 8; capR = x + 8;
      }
    function drawTile$raw(c, m, it, x, y, f) {
        let s = m.get(it); if (s == null) { s = new Spring(1, 310, 20, .0005); m.put(it, s); }
        s.set(f ? 1.095 : 1.0); if (reduced) s.snap(s.target); else anim |= s.step(dt);
        let sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .095)), cx = x + 160, cy = y + 90;
        c.save(); c.scale(sc, sc, cx, cy); r1.set(x, y, x + 320, y + 180);
        if (f && Math.abs(tilt.x) > .002) { cam.save(); cam.rotateY(tilt.x * 5); cam.getMatrix(tm2); cam.restore(); tm2.preTranslate(-cx, -cy); tm2.postTranslate(cx, cy); c.concat(tm2); }
        pF.setColor(mul(cTile, 1));
        if (k > .02 && Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(38 * k, 0, 20 * k, mul(dark ? (0xB8000000|0) : 0x4C0D1420, k));
        c.drawRoundRect(r1, 22, 22, pF); pF.clearShadowLayer();
        let useMono = mono && style == Style.VANILLA;
        let cf = null;
        if (useMono && k < .999) { if (k < .001) cf = gray; else { cm.setSaturation(k); cf = new ColorMatrixColorFilter(cm); } }
        if (it.banner != null) {
          if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
          tm.setScale(320.0 / it.banner.getWidth(), 180.0 / it.banner.getHeight()); tm.postTranslate(x, y); it.shader.setLocalMatrix(tm);
          pG.setShader(it.shader); pG.setColorFilter(cf); pG.setAlpha($i( (255 * A))); c.drawRoundRect(r1, 22, 22, pG); pG.setShader(null); pG.setColorFilter(null);
        } else {
          if (it.kind == 1) {
            let on = it.inState == 0 || !it.passthrough;
            text(c, fit(it.label, 290, 44, tBold, -.03), cx, cy + 10, 44, tBold, on ? cFg : cDim, 1, -.03);
            let tw = text(c, !it.passthrough ? "LIVE TV" : it.inState == 0 ? "CONNECTED" : it.inState == 1 ? "STANDBY" : "EMPTY", cx + 9, y + 150, 13, tMono, cDim, 1, .22);
            pF.setColor(mul(on ? (style == Style.VANILLA ? (0xFF22C55E|0) : cAccent) : cDim, on ? 1 : .35));
            c.drawCircle(cx + 9 - tw / 2 - 14, y + 145, 4.5, pF);
          } else {
            if (it.anim) {
              r2.set(cx - 46, y + 24, cx + 46, y + 116);
              Gfx.drawCompass(ctx(), c, it.icon, r2, pB, cf, $i( (255 * A)), SystemClock.uptimeMillis(), reduced);
              if (!reduced) anim = true;
            } else if (it.icon != null) {
              r2.set(cx - 44, y + 26, cx + 44, y + 114); pB.setColorFilter(cf); pB.setAlpha($i( (255 * A))); c.drawBitmap(it.icon, null, r2, pB); pB.setColorFilter(null);
            } else Gfx.icon(c, "tv", cx, y + 70, 70, mul(cFg, 1), pI);
            text(c, fit(it.label, 290, 23, tMed, 0), cx, y + 154, 23, tMed, cFg, 1, 0);
          }
        }
        if (k > .01) { unit(glare, r1); pG.setShader(glare); pG.setAlpha($i( (255 * k * A * .8))); c.drawRoundRect(r1, 22, 22, pG); pG.setShader(null); }
        if (f && sweep.x < .999) { tm.setScale(320, 180); tm.postTranslate(x + (sweep.x - .5) * 700, y); band.setLocalMatrix(tm); pG.setShader(band); pG.setAlpha($i( (255 * k * A))); c.drawRoundRect(r1, 22, 22, pG); pG.setShader(null); }
        pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(k > .01 ? 2.2 : 1.3);
        pF.setColor(k > .01 ? mul(style == Style.VANILLA ? (dark ? (0xEEFFFFFF|0) : (0xCC11131A|0)) : cAccent, k) : mul(dark ? 0x22FFFFFF : 0x16000000, 1));
        c.drawRoundRect(r1, 22, 22, pF); pF.setStyle(Paint.Style.FILL);
        c.restore();
        if (k > .01 && it.banner != null) {
          let a0 = A; A *= k;
          text(c, fit(it.label, 380, 23, tMed, 0), cx, y + 180 + 10 + 34, 23, tMed, cFg, 1, 0);
          A = a0;
        }
      }
    function drawTile(c, m, it, x, y, f) {
      let s = m.get(it);
      if (f || it.anim || A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawTile$raw(c, m, it, x, y, f); return; }
      c.cachedDraw('vt|' + style + '|' + dark + '|' + mono + '|' + cTile + '|' + cFg + '|' + cDim + '|' + cAccent + '|' + itemKey(it),
        x - 4, y - 4, x + 324, y + 184, function (cc) { drawTile$raw(cc, m, it, x, y, f); });
    }
    function heroBmp(it) {
        if (it.blur == null) { let src = it.banner != null ? it.banner : it.icon; if (src == null) return null; it.blur = Gfx.blur(src, 64, 36, 3, 2, true); }
        return it.blur;
      }
    function drawHome(c) {
        let f = heroF.x;
        for (let i = 0; i < 2; i++) {
          let it = i == 0 ? heroOld : hero; let a = i == 0 ? 1 - f : f;
          if (it == null || a < .01) continue; let b = heroBmp(it); if (b == null) continue;
          r1.set(660, -120, 2020, 660); pB.setColorFilter(mono ? gray : null);
          pB.setAlpha($i( (255 * a * A * (dark ? .72 : .52)))); c.drawBitmap(b, null, r1, pB); pB.setColorFilter(null); pB.setAlpha(255);
        }
        let h = hero; let fr = rows.isEmpty() ? null : rows.get(hRow);

        // Refined counter pill
        let badge = h == null ? "WELCOME" : String.format(Locale.US, "%02d / %02d  ·  %s", fr.col + 1, fr.items.size(), fr.title.toUpperCase(Locale.US));
        pT.setTypeface(tMono); pT.setTextSize(15); pT.setLetterSpacing(.18);
        let bw = pT.measureText(badge) + 34;
        r1.set(78, 178, 78 + bw, 214);
        pF.setColor(mul(cFg, dark ? .10 : .07)); c.drawRoundRect(r1, 18, 18, pF);
        text(c, badge, r1.centerX(), r1.centerY() + 5, 15, tMono, cDim, 1, .18);

        let a0 = A; A *= .35 + .65 * f;
        text(c, fit(h == null ? (loading ? "Loading" : "vanillaOS") : h.label, 1020, 104, tBold, -.04), 74, 330 + (1 - f) * 18, 104, tBold, cFg, 0, -.04);
        // Clean pill metadata + subtitle
        if (h != null) {
          let catTag = h.url != null ? "WEB APP" : h.kind == 1 ? "INPUT" : (h.cat >= 0 && h.cat < CATS.length ? CATS[h.cat].toUpperCase(Locale.US) : "APP");
          pT.setTypeface(tMono); pT.setTextSize(14); pT.setLetterSpacing(.14);
          let cw = pT.measureText(catTag) + 26;
          r1.set(78, 366, 78 + cw, 398);
          pF.setColor(mul(h.anim ? (0xFF29DFEB|0) : cFg, h.anim ? .18 : .09)); c.drawRoundRect(r1, 16, 16, pF);
          text(c, catTag, r1.centerX(), r1.centerY() + 5, 14, tMono, h.anim ? (0xFF14B8C4|0) : cFg, 1, .14);
          let t = used.get(h.pkg);
          let sub = h.kind == 1 ? h.sub : (t != null ? "Opened " + Sys.ago(System.currentTimeMillis() - t) : "Ready to launch");
          text(c, sub, 78 + cw + 18, 390, 24, tReg, cDim, 0, 0);
        }
        A = a0;

        // Refined keycap hints
        drawKeyHint(c, 78, 456, "OK", h != null && h.kind == 1 ? "WATCH" : "OPEN");
        if (h == null || h.kind == 0) drawKeyHint(c, 224, 456, "MENU", "OPTIONS");

        drawPoster(c, heroOld, 1 - f, 1); drawPoster(c, hero, f, f);
        c.save(); c.clipRect(0, 536, 1920, 1080);
        for (let i = 0; i < rows.size(); i++) {
          let r = rows.get(i); let y = 598 + i * 300 - hY.x; if (y > 1100 || y < 200) continue;
          let a1 = A; A *= y < 598 ? Math.max(0, 1 - (598 - y) / 260.0) : 1; anim |= r.sx.step(reduced ? 1 : dt);
          text(c, r.title.toUpperCase(Locale.US), 80, y - 24, 16, tMono, i == hRow && zone == 1 ? cFg : cDim, 0, .2);
          for (let j = 0; j < r.items.size(); j++) {
            let x = 80 + j * 360 - r.sx.x; if (x > 1940 || x < -340) continue;
            drawTile(c, r.sc, r.items.get(j), x, y, zone == 1 && overlay == 0 && i == hRow && j == r.col);
          }
          A = a1;
        }
        c.restore();
      }
    function drawKeyHint(c, x, y, key, label) {
        pT.setTypeface(tMono); pT.setTextSize(13); pT.setLetterSpacing(.12);
        let kw = pT.measureText(key) + 20;
        r1.set(x, y - 15, x + kw, y + 13);
        pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1.3); pF.setColor(mul(cFg, .26));
        c.drawRoundRect(r1, 8, 8, pF); pF.setStyle(Paint.Style.FILL);
        text(c, key, r1.centerX(), y + 4, 13, tMono, cFg, 1, .12);
        text(c, label, x + kw + 10, y + 4, 14, tMono, cDim, 0, .18);
      }
    function drawApps(c) {
        let xOff = style == Style.NOIR ? 168 : 72;
        let sy = aY.x; text(c, "Apps", xOff, 244 - sy, 84, tBold, cFg, 0, -.04);
        text(c, shown.size() + " INSTALLED  ·  MENU FOR OPTIONS", 1844, 244 - sy, 16, tMono, cDim, 2, .18);
        let g0 = style == Style.NOIR ? 168 : 80;
        let spX = style == Style.NOIR ? 342 : 360;
        for (let i = 0; i < shown.size(); i++) {
          let x = g0 + (i % 5) * spX, y = 316 + ($idiv(i , 5)) * 270 - sy;
          if (y > 1100 || y < -260) continue;
          if (style == Style.NOIR) StylesUI.drawNoirTile(self, c, gridSc, shown.get(i), x, y, zone == 1 && overlay == 0 && i == aIdx, SystemClock.uptimeMillis());
          else drawTile(c, gridSc, shown.get(i), x, y, zone == 1 && overlay == 0 && i == aIdx);
        }
      }
    function drawSettings(c) {
        let lx = style == Style.NOIR ? 156 : 72;
        let lw = 460;
        let rx = lx + lw + 44;
        let rw = 1852 - rx;

        // Left Sidebar Container
        r1.set(lx, 142, lx + lw, 1036);
        glass(c, r1, style == Style.NOIR ? 18 : 32, 1, false);

        // Sidebar header
        Gfx.logo(c, lx + 42, 194, 34, mul(style == Style.VANILLA ? cFg : cAccent, 1), pI);
        text(c, "Settings", lx + 74, 206, 36, tBold, cFg, 0, -.03);
        pF.setColor(mul(cFg, .08)); c.drawRect(lx + 24, 232, lx + lw - 24, 233.5, pF);

        // Left Category List (10 categories, 76px pitch)
        let catY0 = 248;
        let catFoc = zone == 1 && sPane == 0 && overlay == 0;
        r2.set(lx + 16, catY0 + sCatHi.x, lx + lw - 16, catY0 + sCatHi.x + 68);
        pF.setColor(mul(catFoc ? cAccent : cFg, catFoc ? 1 : .09));
        c.drawRoundRect(r2, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF);

        for (let i = 0; i < sCats.size(); i++) {
          let ct = sCats.get(i);
          let y = catY0 + i * 76.0, cy = y + 34;
          let sel = i == sCatIdx;
          let inv = catFoc && Math.abs(sCatHi.x - i * 76.0) < 38;
          let col = inv ? cAccentText : sel ? cFg : cFg;
          let dimCol = inv ? cAccentText : cDim;
          Gfx.icon(c, ct.icon, lx + 48, cy, 24, mul(col, inv ? 1 : sel ? 1 : .7), pI);
          text(c, ct.name, lx + 82, cy + 2, 23, sel ? tBold : tMed, col, 0, -.01);
          if (ct.sub != null) {
            let sb = ""; try { sb = ct.sub.get(); } catch (ignored) {}
            text(c, fit(sb, 260, 14, tMono, .06), lx + 82, cy + 22, 13, tMono, dimCol, 0, .06);
          }
          if (sel) Gfx.icon(c, ">", lx + lw - 34, cy, 18, mul(inv ? cAccentText : cAccent, .9), pI);
        }

        // Right Content Pane Container
        r1.set(rx, 142, rx + rw, 1036);
        glass(c, r1, style == Style.NOIR ? 18 : 32, 1, false);

        // Header + Breadcrumb + Category Description
        let curCat = sCats.get(Math.min(sCatIdx, sCats.size() - 1));
        text(c, page, rx + 44, 212, 48, tBold, cFg, 0, -.035);
        if (!pages.isEmpty()) {
          let crumb = new StringBuilder();
          for (let p  of  pages) crumb.append(p.toUpperCase(Locale.US)).append("  /  ");
          crumb.append(page.toUpperCase(Locale.US));
          text(c, crumb.toString(), rx + rw - 44, 204, 14, tMono, cDim, 2, .16);
        }
        text(c, curCat.desc, rx + 46, 248, 21, tReg, cDim, 0, 0);
        pF.setColor(mul(cFg, .08)); c.drawRect(rx + 40, 270, rx + rw - 40, 271.5, pF);

        // Special Live Visual Style Preview Banner on the Style page!
        let listTop = 290;
        if ("Style".equals(page)) {
          let previewSt = (sPane == 1 && sIdx >= 0 && sIdx < Style.COUNT) ? sIdx : style;
          r2.set(rx + 44, 290, rx + 568, 540);
          StylesUI.drawStylePreview(self, c, r2, previewSt);
          // Right of preview: Style name, soundscape badge, full description
          let tx = rx + 602, maxW = rw - 646;
          text(c, Style.NAMES[previewSt], tx, 344, 40, tBold, cFg, 0, -.03);
          // Active / Preview chip
          let tag = previewSt == style ? "ACTIVE STYLE" : "PRESS OK TO APPLY";
          pT.setTypeface(tMono); pT.setTextSize(13); pT.setLetterSpacing(.14);
          let tw = pT.measureText(tag) + 24;
          r2.set(tx, 362, tx + tw, 392);
          pF.setColor(mul(previewSt == style ? (0xFF22C55E|0) : cAccent, .20));
          c.drawRoundRect(r2, 15, 15, pF);
          text(c, tag, r2.centerX(), r2.centerY() + 5, 13, tMono, previewSt == style ? (0xFF22C55E|0) : (style == Style.VANILLA ? cFg : cAccent), 1, .14);
          text(c, Style.SUBS[previewSt].toUpperCase(Locale.US), tx, 424, 14, tMono, cDim, 0, .12);
          drawWrapped(c, Style.DESCS[previewSt], tx, 460, maxW, 21, 30, tReg, cDim);
          listTop = 564;
        }

        // Right Options List
        let pitch = 84.0, itemH = 72.0;
        let top = listTop - sY.x;
        c.save(); c.clipRect(rx + 24, listTop - 6, rx + rw - 24, 988);
        let f = zone == 1 && sPane == 1 && overlay == 0;

        for (let i = 0; i < sOpts.size(); i++) {
          let y = top + i * pitch; if (y > 996 || y + itemH < listTop - 10 || sOpts.get(i).hdr) continue;
          r1.set(rx + 40, y, rx + rw - 40, y + itemH);
          pF.setColor(mul(cCard, 1)); c.drawRoundRect(r1, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF);
          pF.setStyle(Paint.Style.STROKE); pF.setStrokeWidth(1); pF.setColor(mul(cFg, .07));
          c.drawRoundRect(r1, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF); pF.setStyle(Paint.Style.FILL);
        }

        if (f && !sOpts.isEmpty()) {
          r1.set(rx + 40, top + sHi.x, rx + rw - 40, top + sHi.x + itemH);
          if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(22, 0, 8, mul(cAccent, style == Style.VANILLA ? .18 : .40));
          pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r1, style == Style.NOIR ? 12 : 20, style == Style.NOIR ? 12 : 20, pF);
          pF.clearShadowLayer();
        }

        for (let i = 0; i < sOpts.size(); i++) {
          let y = top + i * pitch; if (y > 996 || y + itemH < listTop - 10) continue;
          let o = sOpts.get(i);
          if (o.hdr) { text(c, o.label, rx + 52, y + 50, 14, tMono, cDim, 0, .2); continue; }
          let inv = f && Math.abs(sHi.x - i * pitch) < pitch / 2.0;
          let col = inv ? cAccentText : (o.run == null && o.val == null && o.bval == null ? cDim : cFg);
          let subCol = inv ? cAccentText : cDim;
          let cy = y + itemH / 2.0;

          if (o.sub != null) {
            text(c, o.label, rx + 68, cy - 1, 25, tBold, col, 0, -.01);
            text(c, o.sub, rx + 68, cy + 22, 15, tReg, subCol, 0, 0);
          } else {
            text(c, o.label, rx + 68, cy + 9, 25, tMed, col, 0, 0);
          }

          // Real Animated Pill Toggle Switch for boolean settings!
          if (o.bval != null) {
            let on = false; try { on = o.bval.get(); } catch (ignored) {}
            let swX = rx + rw - 122, swY = cy - 17;
            r2.set(swX, swY, swX + 60, swY + 34);
            let trackCol = on ? (inv ? (dark ? (0xFF10B981|0) : (0xFF22C55E|0)) : (style == Style.VANILLA ? (0xFF22C55E|0) : cAccent))
              : (inv ? (cAccentText & 0xFFFFFF | 0x38000000) : (cFg & 0xFFFFFF | 0x22000000));
            pF.setColor(mul(trackCol, 1)); c.drawRoundRect(r2, 17, 17, pF);
            pF.setColor(mul((0xFFFFFFFF|0), 1));
            c.drawCircle(on ? swX + 43 : swX + 17, cy, 12.5, pF);
          } else if (o.val != null) {
            let vv = ""; try { vv = o.val.get(); } catch (ignored) {}
            if (vv != null && !vv.isEmpty()) {
              let up = vv.toUpperCase(Locale.US);
              let rightEdge = o.nav ? rx + rw - 88 : rx + rw - 64;
              if (o.active) {
                pT.setTypeface(tMono); pT.setTextSize(14); pT.setLetterSpacing(.12);
                let bw = pT.measureText(up) + 26;
                r2.set(rightEdge - bw, cy - 16, rightEdge, cy + 16);
                pF.setColor(mul(inv ? cAccentText : (0xFF22C55E|0), inv ? .22 : .18));
                c.drawRoundRect(r2, 16, 16, pF);
                text(c, up, r2.centerX(), cy + 5, 14, tMono, inv ? cAccentText : (0xFF22C55E|0), 1, .12);
              } else {
                text(c, up, rightEdge, cy + 6, 17, tMono, subCol, 2, .1);
              }
            }
          }
          if (o.nav) Gfx.icon(c, ">", rx + rw - 64, cy, 22, mul(subCol, .8), pI);
        }
        c.restore();

        // Settings Footer Hint
        text(c, sPane == 0 ? "► / OK  EDIT CATEGORY      ·      BACK  RETURN" : "OK  TOGGLE / APPLY      ·      ◄ / BACK  CATEGORIES",
          rx + rw / 2.0, 1014, 14, tMono, cDim, 1, .16);
      }
    function drawWrapped(c, s, x, y, maxW, size, lh, tf, col) {
        pT.setTypeface(tf); pT.setTextSize(size); pT.setLetterSpacing(0); pT.setTextAlign(Paint.Align.LEFT); pT.setColor(mul(col, 1));
        let words = s.jsplit(" "); let line = new StringBuilder(); let cy = y;
        for (let w  of  words) {
          let test = line.length == 0 ? w : line + " " + w;
          if (pT.measureText(test) > maxW && line.length > 0) {
            c.drawText(line.toString(), x, cy, pT); cy += lh; line.setLength(0); line.append(w);
          } else line = new StringBuilder(test);
        }
        if (line.length > 0) c.drawText(line.toString(), x, cy, pT);
      }
    function openSettings() { setTab(T_SET); zone = 1; bar = T_SET; sPane = 0; focusChanged(); }
    function openSearch(q) { overlay = 0; snap = null; setTab(T_SEARCH); query = q; search(); zone = 1; bar = T_SEARCH; qZone = results.isEmpty() ? 0 : 1; qIdx = 0; focusChanged(); }
    function openApps() { overlay = 0; snap = null; setTab(1); zone = 1; bar = 1; focusChanged(); }
    function playIntro() { chimed = false; intro = true; introT = SystemClock.uptimeMillis(); kick(); }
    function drawIntro(c) {
        let t = (SystemClock.uptimeMillis() - introT) / 2800.0; if (t >= 1) { intro = false; return; }
        anim = true; if (!chimed && t > .1) { chimed = true; Sfx.play(Sfx.CHIME); }
        let e = ease(clamp((t - .8) / .2));
        pF.setColor(($i( (255 * (1 - e))) << 24) | (dark ? 0x050608 : 0xF4F5F8)); c.drawRect(0, 0, 1920, 1080, pF);
        let a0 = A; A = 1 - e; c.save(); let z = 1 + .32 * e; c.scale(z, z, 960, 520);
        Gfx.logoP(c, 960, 440, 320, mul(style == Style.VANILLA ? cFg : cAccent, 1), pI, ease(clamp(t / .55)));
        let wa = clamp((t - .42) / .3), ls = .28 * (1 - ease(wa)) - .03; let a1 = A; A = a1 * wa;
        pT.setTypeface(tBold); pT.setTextSize(76); pT.setLetterSpacing(ls); let w1 = pT.measureText("vanilla"); pT.setTypeface(tLight); let w2 = pT.measureText("OS");
        let x = 960 - (w1 + w2) / 2; text(c, "vanilla", x, 766, 76, tBold, cFg, 0, ls); text(c, "OS", x + w1, 766, 76, tLight, cFg, 0, ls);
        A = a1 * clamp((t - .62) / .2); text(c, Style.name(style).toUpperCase(Locale.US), 960, 828, 16, tMono, cDim, 1, .3);
        c.restore(); A = a0;
      }
    function openPage(p) {
        overlay = 0; snap = null; setTab(T_SET); pages.clear();
        for (let i = 0; i < sCats.size(); i++) if (sCats.get(i).name.equals(p)) { sCatIdx = i; break; }
        page = p; sPane = 1; sIdx = 0; buildSettings(); zone = 1; bar = T_SET; focusChanged();
      }
    function hdr(t) { add(t.toUpperCase(Locale.US), null, null).hdr = true; }
    function registerRx(a) { /* no broadcast receivers on Tizen */ }
    function buildNetwork(c) {
        let wm =  c.getApplicationContext().getSystemService(Context.WIFI_SERVICE); let on = wm.isWifiEnabled();
        let wi = wm.getConnectionInfo(); let conn = on && wi != null && wi.getNetworkId() != -1; let ssid = wi == null || wi.getSSID() == null ? "" : wi.getSSID().jreplace("\"", "");
        hdr("Connection");
        let wf = add("Wi-Fi", null, () => { wm.setWifiEnabled(!on); say(on ? "Turning Wi-Fi off" : "Turning Wi-Fi on"); ui.postDelayed(rebuildS, 2000); });
        wf.bval = () => on;
        add("Network", fixed(conn ? (ssid.startsWith("<") ? "Connected" : ssid) : on ? "Not connected" : "Wi-Fi is off"), null);
        if (conn) {
          add("Signal", fixed(bars(WifiManager.calculateSignalLevel(wi.getRssi(), 5)) + "  " + wi.getRssi() + " dBm"), null);
          add("Speed", fixed(wi.getLinkSpeed() + " Mbps  " + (wi.getFrequency() > 4900 ? "5 GHz" : "2.4 GHz")), null);
        }
        add("IP address", fixed(Sys.ip(c)), null); add("Gateway / DNS", fixed(Sys.gateway(c)), null);
        add("Ad blocker (DNS)", () => Sys.dnsName(c), cycleDns);
        hdr("Nearby networks");
        let sr = null; try { sr = wm.getScanResults(); } catch (ignored) {}
        let best = new JMap();
        if (sr != null) {
          Collections.sort(sr, (x, y) => y.level - x.level);
          for (let s  of  sr) if (s.SSID != null && s.SSID.length > 0 && !best.containsKey(s.SSID)) best.put(s.SSID, s);
        }
        let n = 0;
        for (let s  of  best.values()) {
          if (n++ >= 14) break;
          let sec = s.capabilities.contains("WPA") || s.capabilities.contains("WEP") || s.capabilities.contains("SAE"), cur = conn && s.SSID.equals(ssid);
          add(s.SSID, fixed((cur ? "Connected  " : sec ? "Secured  " : "Open  ") + bars(WifiManager.calculateSignalLevel(s.level, 5))), cur ? null : () => {
            if (!sec) connectWifi(s.SSID, null); else openKeyboard("Password for " + s.SSID, true, pw => connectWifi(s.SSID, pw));
          });
        }
        if (best.isEmpty()) add(on ? "Scanning for networks" : "Turn on Wi-Fi to see networks", null, null);
        add("Scan again", null, () => { wm.startScan(); say("Scanning"); });
        hdr("More"); add("Advanced (Fire TV)", null, () => Sys.start(c, new Intent(Settings.ACTION_WIFI_SETTINGS)));
        if (on && best.isEmpty()) wm.startScan();
      }
    function connectWifi(ssid, pw) {
        let wm =  ctx().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        try {
          let wc = new WifiConfiguration(); wc.SSID = "\"" + ssid + "\"";
          if (pw == null) wc.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE); else wc.preSharedKey = "\"" + pw + "\"";
          let id = wm.addNetwork(wc); if (id < 0) { say("Couldn't add " + ssid); return; }
          wm.disconnect(); wm.enableNetwork(id, true); wm.reconnect(); say("Connecting to " + ssid);
        } catch (e) { say("Couldn't connect to " + ssid); }
        ui.postDelayed(rebuildS, 6000);
      }
    function buildBluetooth(c) {
        let ba = BluetoothAdapter.getDefaultAdapter(); if (ba == null) { add("Bluetooth isn't available", null, null); return; }
        hdr("This TV"); add("Name", fixed(String.valueOf(ba.getName())), null);
        let bto = add("Bluetooth", null, ba.isEnabled() ? null : () => { ba.enable(); ui.postDelayed(rebuildS, 1500); });
        bto.bval = ba.isEnabled;
        hdr("Paired devices");
        for (let d  of  ba.getBondedDevices()) {
          let nm = d.getName() == null ? d.getAddress() : d.getName(); let lo = nm.toLowerCase(Locale.US);
          let remote = lo.contains("remote") || lo.contains("amazon"); let bat = btBattery(d);
          add(nm, fixed((bt(d, "isConnected") ? "Connected" : "Paired") + (bat >= 0 ? "  " + bat + "%" : "") + (remote ? "  Remote" : "")), () => {
            if (remote) { say("Remotes stay paired so you never lose control"); return; }
            if (!d.getAddress().equals(forgetAddr) || SystemClock.uptimeMillis() > forgetUntil) { forgetAddr = d.getAddress(); forgetUntil = SystemClock.uptimeMillis() + 4000; say("Press OK again to forget " + nm); return; }
            forgetAddr = ""; say(bt(d, "removeBond") ? "Forgot " + nm : "Couldn't forget " + nm + ". Use Advanced"); ui.postDelayed(rebuildS, 1200);
          });
        }
        hdr("Pair new device");
        add(ba.isDiscovering() ? "Searching nearby" : "Search for devices", null, () => { found.clear(); ba.cancelDiscovery(); ba.startDiscovery(); say("Searching. Put your device in pairing mode"); ui.postDelayed(rebuildS, 400); });
        for (let d  of  jlist(found)) {
          if (d.getBondState() == BluetoothDevice.BOND_BONDED) continue;
          let nm = d.getName() == null ? d.getAddress() : d.getName();
          add(nm, fixed(d.getBondState() == BluetoothDevice.BOND_BONDING ? "Pairing" : "Pair"), () => { ba.cancelDiscovery(); d.createBond(); say("Pairing with " + nm); });
        }
        hdr("More"); add("Advanced (Fire TV)", null, () => Sys.start(c, new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
      }
    function cycleNap(c) {
        if (!Settings.System.canWrite(c)) { say("Run the installer to grant access"); return; }
        let cur = Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 0), i = 0;
        for (let k = 0; k < NAP.length; k++) if (NAP[k] <= cur) i = k;
        Settings.System.putInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, NAP[(i + 1) % NAP.length]);
      }
    function openKeyboard$3(title, secret, d) { openKeyboard(title, secret, d, null); }
    function openKeyboard$4(title, secret, d, live) {
        kbCompact = live != null; kbLive = live; kbTitle = title; kbSecret = secret; kbShow = false; kbText = ""; kbDone = d; kbSet = 0; kbR = 1; kbC = 0; kbShift = false;
        r1.set(760, 420, 1160, 600); r2.set(330, kbCompact ? 566 : 200, 1590, kbCompact ? 1054 : 1010); showOverlay(3, r1, r2);
      }
    function openKeyboard() {
        switch (arguments.length) {
          case 3: return openKeyboard$3.apply(null, arguments);
          case 4: return openKeyboard$4.apply(null, arguments);
          default: throw new Error("VanillaView.openKeyboard: bad arity " + arguments.length);
        }
      }
    function kbKey(r, c) { if (r == 4) return KBS[c]; let ch = KB[kbSet][r].charAt(c); return String.valueOf(kbShift && kbSet == 0 ? Character.toUpperCase(ch) : ch); }
    function kbNav(ok, back, menu, dx, dy) {
        if (back) { closeOverlay(); return; }
        if (menu) { kbShow = !kbShow; kick(); return; }
        if (dy != 0) kbR = Math.max(0, Math.min(4, kbR + dy));
        if (dx != 0) {
          let c = kbC;
          if (kbR == 4) { let cur = KBS[c]; while (c >= 0 && c < 10 && KBS[c].equals(cur)) c += dx; if (c >= 0 && c < 10) { let nx = KBS[c]; while (dx < 0 && c > 0 && KBS[c - 1].equals(nx)) c--; kbC = c; } }
          else kbC = Math.max(0, Math.min(9, c + dx));
        }
        if (ok) {
          let k = kbKey(kbR, kbC);
          if (kbR < 4) { kbText += k; kbShift = false; }
          else if (k.equals("#+=")) kbSet = 1 - kbSet; else if (k.equals("SHIFT")) kbShift = !kbShift; else if (k.equals("SPACE")) kbText += " ";
          else if (k.equals("DELETE")) { if (kbText.length > 0) kbText = kbText.substring(0, kbText.length - 1); }
          else { let d = kbDone; closeOverlay(); if (d != null) d.run(kbText); }
        }
        if (kbLive != null && !closing) kbLive.run(kbText);
        kick();
      }
    function drawKb(c, r) {
        let kh = kbCompact ? 76 : 96, kp = kbCompact ? 88 : 108;
        if (!kbCompact) {
          text(c, fit(kbTitle, r.width() - 96, 40, tBold, -.03), r.left + 48, r.top + 84, 40, tBold, cFg, 0, -.03);
          r2.set(r.left + 44, r.top + 112, r.right - 44, r.top + 196); pF.setColor(mul(dark ? 0x1FFFFFFF : 0x12000000, 1)); c.drawRoundRect(r2, 22, 22, pF);
          let sb = new StringBuilder(); if (kbSecret && !kbShow) for (let i = 0; i < kbText.length; i++) sb.append("•"); else sb.append(kbText);
          text(c, fit(sb.toString(), r2.width() - 220, 36, tMed, 0) + "|", r2.left + 28, r2.centerY() + 13, 36, tMed, cFg, 0, 0);
          if (kbSecret) text(c, kbShow ? "MENU  HIDE" : "MENU  SHOW", r2.right - 26, r2.centerY() + 7, 15, tMono, cDim, 2, .16);
        }
        let kx = r.left + (r.width() - 1228) / 2, ky = r.top + (kbCompact ? 34 : 232);
        for (let row = 0; row < 5; row++) for (let col = 0; col < 10; col++) {
          let span = 1; let lab = kbKey(row, col);
          if (row == 4) { if (col > 0 && KBS[col].equals(KBS[col - 1])) continue; while (col + span < 10 && KBS[col + span].equals(KBS[col])) span++; }
          let x = kx + col * 124, y = ky + row * kp; let f = kbR == row && kbC >= col && kbC < col + span;
          r2.set(x, y, x + 112 + (span - 1) * 124, y + kh);
          pF.setColor(f ? mul(cAccent, 1) : mul(cCard, 1)); c.drawRoundRect(r2, 20, 20, pF);
          if (lab.equals("#+=") && kbSet == 1) lab = "ABC"; else if (lab.equals("SHIFT") && kbShift) lab = "SHIFT ON";
          text(c, lab, r2.centerX(), r2.centerY() + (row < 4 ? 12 : 7), row < 4 ? 34 : 17, row < 4 ? tMed : tMono, f ? cAccentText : cFg, 1, row < 4 ? 0 : .12);
        }
      }
    function refreshUsage() {
        let c = ctx().getApplicationContext();
        new Thread(() => {
          let u = Sys.usage(c);
          ui.post(() => { used = u; if (!apps.isEmpty()) rebuild(); });
        }).start();
      }
    function radialIconBmp(it) {
        if (it == null) return null;
        if (it.radBlur != null) return it.radBlur;
        let src = it.icon != null ? it.icon : it.banner;
        if (src == null) return null;
        if (radBusy.add(it)) {
          new Thread(() => {
            let b = Gfx.radialBlur(src);
            if (b != null) { it.radBlur = b; postInvalidate(); }
          }).start();
        }
        return null;
      }
    function loadBig(it) {
        if (it == null) return;
        if (style == Style.CAROUSEL_FLAT || style == Style.CAROUSEL_3D) radialIconBmp(it);
        if (it.kind != 0 || it.big != null || it.banner == null) return;
        let c = ctx().getApplicationContext();
        new Thread(() => { let b = Sys.bigBanner(c, it); if (b != null) { it.big = b; postInvalidate(); } }).start();
      }
    function meta(h) {
        if (h.kind == 1) return h.sub;
        let cat = h.url != null ? "Web App" : (h.cat >= 0 && h.cat < CATS.length ? CATS[h.cat] : "App");
        let t = used.get(h.pkg);
        return t != null ? "Opened " + Sys.ago(System.currentTimeMillis() - t) + "  ·  " + cat : cat;
      }
    function search() {
        let q = query.trim().toLowerCase(Locale.US); let pre = [], mid = [];
        for (let i  of  shown) { let l = i.label.toLowerCase(Locale.US); if (q.length == 0 || l.startsWith(q)) pre.add(i); else if (l.contains(" " + q) || l.contains(q) || i.pkg.contains(q)) mid.add(i); }
        pre.addAll(mid); results = pre; qIdx = Math.max(0, Math.min(qIdx, Math.max(0, results.size() - 1))); if (results.isEmpty()) qZone = 0; focusChanged();
      }
    function openSearchKb() {
        openKeyboard("Search", false, s => { query = s; search(); if (!results.isEmpty()) { qZone = 1; qIdx = 0; } focusChanged(); },
          s => { query = s; search(); });
        kbText = query;
      }
    function drawSearch(c) {
        let xL = style == Style.NOIR ? 160 : 64;
        let sy = qY.x; let qf = zone == 1 && qZone == 0 && overlay == 0;
        r1.set(xL, 150 - sy, 1856, 262 - sy);
        if (qf) { pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r1, 34, 34, pF); } else glass(c, r1, 34, 1, false);
        Gfx.icon(c, "search", xL + 60, r1.centerY(), 42, mul(qf ? cAccentText : cDim, 1), pI);
        text(c, query.length == 0 ? "Search, or hold the mic and speak" : fit(query, 1240, 56, tBold, -.03), xL + 108, r1.centerY() + 20, 56, tBold, qf ? cAccentText : query.length == 0 ? cDim : cFg, 0, -.03);
        text(c, results.size() + (query.length == 0 ? " APPS" : " RESULTS") + (qf ? "  ·  OK TO TYPE" : ""), 1816, r1.centerY() + 7, 15, tMono, qf ? cAccentText : cDim, 2, .18);
        let g0 = style == Style.NOIR ? 168 : 80, spX = style == Style.NOIR ? 342 : 360;
        for (let i = 0; i < results.size(); i++) {
          let x = g0 + (i % 5) * spX, y = 330 + ($idiv(i , 5)) * 270 - sy; if (y > 1100 || y < -260) continue;
          if (style == Style.NOIR) StylesUI.drawNoirTile(self, c, searchSc, results.get(i), x, y, zone == 1 && qZone == 1 && overlay == 0 && i == qIdx, SystemClock.uptimeMillis());
          else drawTile(c, searchSc, results.get(i), x, y, zone == 1 && qZone == 1 && overlay == 0 && i == qIdx);
        }
        if (results.isEmpty() && !loading) text(c, "No apps match \u201c" + query + "\u201d", xL + 16, 420 - sy, 40, tBold, cDim, 0, -.02);
      }
    function drawPoster(c, it, a, f) {
        if (it == null || a < .01) return;
        let w = 604 * (.93 + .07 * f), hh = w * 9 / 16, cx = 1472, cy = 318;
        let r = new RectF(cx - w / 2, cy - hh / 2, cx + w / 2, cy + hh / 2); let a0 = A; A *= a;
        pF.setColor(mul(cTile, 1)); if (Build.VERSION.SDK_INT >= 28) pF.setShadowLayer(64, 0, 30, mul(dark ? (0xCC000000|0) : 0x55000000, 1));
        c.drawRoundRect(r, 30, 30, pF); pF.clearShadowLayer();
        let b = it.big != null ? it.big : it.banner;
        if (b != null) {
          if (it.big != null && it.bigSh == null) it.bigSh = new BitmapShader(it.big, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
          if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
          let bs = it.big != null ? it.bigSh : it.shader; tm.setScale(r.width() / b.getWidth(), r.height() / b.getHeight()); tm.postTranslate(r.left, r.top); bs.setLocalMatrix(tm);
          pG.setShader(bs); pG.setAlpha($i( (255 * A))); c.drawRoundRect(r, 30, 30, pG); pG.setShader(null);
        } else if (it.kind == 1) {
          glass(c, r, 30, 1, false); let on = it.inState == 0 || !it.passthrough;
          text(c, fit(it.label, r.width() - 80, 100, tBold, -.04), cx, cy + 24, 100, tBold, on ? cFg : cDim, 1, -.04);
          text(c, it.sub.toUpperCase(Locale.US), cx, cy + 94, 16, tMono, cDim, 1, .24);
        } else {
          glass(c, r, 30, 1, false);
          if (it.anim) {
            r2.set(cx - 86, cy - 114, cx + 86, cy + 58);
            Gfx.drawCompass(ctx(), c, it.icon, r2, pB, null, $i( (255 * A)), SystemClock.uptimeMillis(), reduced);
            if (!reduced) anim = true;
          } else if (it.icon != null) {
            r2.set(cx - 80, cy - 110, cx + 80, cy + 50); pB.setAlpha($i( (255 * A))); c.drawBitmap(it.icon, null, r2, pB);
          }
          text(c, fit(it.label, r.width() - 80, 34, tBold, -.02), cx, cy + 114, 34, tBold, cFg, 1, -.02);
        }
        unit(glare, r); pG.setShader(glare); pG.setAlpha($i( (255 * A * .6))); c.drawRoundRect(r, 30, 30, pG);
        unit(rim, r); pG.setShader(rim); pG.setStyle(Paint.Style.STROKE); pG.setStrokeWidth(2); pG.setAlpha($i( (255 * A * (dark ? .5 : .9))));
        c.drawRoundRect(r, 30, 30, pG); pG.setStyle(Paint.Style.FILL); pG.setShader(null);
        A = a0;
      }
    function lerp(a, b, t) { return a + (b - a) * t; }
    function drawOverlay(c) {
        if (overlay == 0) return;
        let p = Math.max(0, Math.min(1.05, ovP.x)), ca = Math.max(0, Math.min(1, (p - .45) / .55));
        if (!(overlay == 3 && kbCompact)) { pF.setColor(mul(dark ? (0x99000000|0) : 0x70E8ECF2, Math.min(1, p))); c.drawRect(0, 0, 1920, 1080, pF); }
        r1.set(lerp(ovFrom.left, ovTo.left, p), lerp(ovFrom.top, ovTo.top, p), lerp(ovFrom.right, ovTo.right, p), lerp(ovFrom.bottom, ovTo.bottom, p));
        let r = new RectF(r1);
        let ovRad = lerp(30, style == Style.NOIR ? 22 : 40, Math.min(1, p));
        glass(c, r, ovRad, Math.min(1, p * 3), !(overlay == 3 && kbCompact));
        // Rich translucent scrim inside overlay panel guarantees crisp text contrast over bright blurred tiles
        pF.setColor(mul(dark ? (0xC8090B12|0) : (0xD4F6F8FC|0), Math.min(1, p)));
        c.drawRoundRect(r, ovRad, ovRad, pF);
        if (overlay == 3) { let ak = A; A = ca; drawKb(c, r); A = ak; return; }
        let a0 = A; A = ca;
        let y0;
        if (overlay == 1) {
          if (style == Style.APPLE_TV) {
            // Authentic Apple TV (tvOS) Bento Status Chips inside Control Center (Image 1!)
            let d = new Date();
            text(c, "Control Center", r.left + 36, r.top + 64, 34, tBold, cFg, 0, -.025);
            text(c, new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(d).toUpperCase(Locale.US), r.right - 36, r.top + 60, 14, tMono, cDim, 2, .14);
            let cL = r.left + 28, cR = r.right - 28, cY = r.top + 86, cH = 100, cW = (cR - cL - 24) / 3.0;
            let dns = Sys.dnsName(ctx());
            let chips = [["wifi", "Wi-Fi", Sys.ip(ctx())], ["shield", "Shield", dns != null ? dns : "Off"], ["palette", "Style", Style.name(style)]];
            let cols = [(0xFF0A84FF|0), (0xFF30D158|0), (0xFFBF5AF2|0)];
            for (let i = 0; i < 3; i++) {
              let cx = cL + i * (cW + 12);
              r2.set(cx, cY, cx + cW, cY + cH);
              pF.setColor(mul(0x22FFFFFF, 1)); c.drawRoundRect(r2, 24, 24, pF);
              pF.setColor(mul(cols[i], .95)); c.drawCircle(cx + 32, cY + 34, 18, pF);
              Gfx.icon(c, chips[i][0], cx + 32, cY + 34, 18, mul((0xFFFFFFFF|0), 1), pI);
              text(c, chips[i][1], cx + 58, cY + 40, 18, tBold, cFg, 0, 0);
              text(c, fit(chips[i][2], cW - 24, 13, tMono, .06), cx + 16, cY + 82, 13, tMono, cDim, 0, .06);
            }
            y0 = cY + cH + 18;
          } else {
            let d = new Date();
            text(c, new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(d), r.left + 40, r.top + 96, 68, tBold, cFg, 0, -.04);
            text(c, "CONTROL CENTER  ·  " + Style.name(style).toUpperCase(Locale.US), r.left + 44, r.top + 132, 14, tMono, cDim, 0, .18);
            pF.setColor(mul(cFg, .09)); c.drawRect(r.left + 36, r.top + 150, r.right - 36, r.top + 151.5, pF);
            y0 = r.top + 168;
          }
        } else {
          text(c, fit(ovItem.label, r.width() - 80, 38, tBold, -.03), r.left + 40, r.top + 76, 38, tBold, cFg, 0, -.03);
          text(c, meta(ovItem).toUpperCase(Locale.US), r.left + 42, r.top + 106, 13, tMono, cDim, 0, .16);
          pF.setColor(mul(cFg, .09)); c.drawRect(r.left + 36, r.top + 122, r.right - 36, r.top + 123.5, pF);
          y0 = r.top + 138;
        }
        let pitch = Math.min(82, (r.bottom - 24 - y0) / Math.max(1, ovOpts.size()));
        let rowRad = style == Style.NOIR ? 14 : 20;
        for (let i = 0; i < ovOpts.size(); i++) {
          let y = y0 + i * pitch;
          r2.set(r.left + 22, y, r.right - 22, y + pitch - 10);
          pF.setColor(mul(cCard, 1)); c.drawRoundRect(r2, rowRad, rowRad, pF);
        }
        r2.set(r.left + 22, y0 + ovHi.x * pitch, r.right - 22, y0 + ovHi.x * pitch + pitch - 10);
        pF.setColor(mul(cAccent, 1)); c.drawRoundRect(r2, rowRad, rowRad, pF);
        for (let i = 0; i < ovOpts.size(); i++) {
          let o = ovOpts.get(i); let y = y0 + i * pitch, cyy = y + (pitch - 10) / 2;
          let inv = Math.abs(ovHi.x - i) < .5; let col = inv ? cAccentText : cFg; let tx = r.left + 44;
          if (o.icon != null) { Gfx.icon(c, o.icon, r.left + 60, cyy, 26, mul(col, 1), pI); tx = r.left + 98; }
          text(c, o.label, tx, cyy + 9, 25, tMed, col, 0, 0);
          if (o.val != null) text(c, o.val.get().toUpperCase(Locale.US), r.right - 44, cyy + 6, 16, tMono, inv ? cAccentText : cDim, 2, .1);
        }
        A = a0;
      }
    function drawToast(c) {
        if (toastA.x < .01) return;
        let a0 = A; A = toastA.x; pT.setTypeface(tMed); pT.setTextSize(23); pT.setLetterSpacing(0);
        let w = pT.measureText(toast) + 84;
        if (style == Style.WII && tab == 0) {
          r1.set(960 - w / 2, 16 - (1 - A) * 40, 960 + w / 2, 68 - (1 - A) * 40);
        } else {
          r1.set(960 - w / 2, 956 + (1 - A) * 40, 960 + w / 2, 1018 + (1 - A) * 40);
        }
        glass(c, r1, 31, 1, false);
        text(c, toast, 960, r1.centerY() + 8, 23, tMed, cFg, 1, 0);
        A = a0;
      }
    function drawLaunch(c) {
        let p = launch.x; if (p < .002 || launchItem == null) return; let q = Math.min(1, p);
        if (style == Style.WII) {
          // Authentic Wii smooth fade-to-black channel launch (while 02. Channel Intro.mp3 plays!)
          pF.setColor(($i( (255 * q)) << 24));
          c.drawRect(0, 0, 1920, 1080, pF);
          return;
        }
        r1.set(lerp(lFrom.left, 0, q), lerp(lFrom.top, 0, q), lerp(lFrom.right, 1920, q), lerp(lFrom.bottom, 1080, q));
        let rad = lerp(24, 0, q);
        pF.setColor((0xFF000000|0)); c.drawRoundRect(r1, rad, rad, pF);
        let b = heroBmp(launchItem);
        if (b != null) { pB.setColorFilter(mono && style == Style.VANILLA ? gray : null); pB.setAlpha($i( (200 * (1 - q * .7)))); c.drawBitmap(b, null, r1, pB); pB.setColorFilter(null); pB.setAlpha(255); }
        Gfx.logo(c, r1.centerX(), r1.centerY(), 120 * q, $i( (255 * q * (1 - q) * 2)) << 24 | 0xFFFFFF, pI);
      }
    Object.defineProperty(self, "act", {get: () => act, set: (v$) => { act = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ui", {get: () => ui, set: (v$) => { ui = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "springs", {get: () => springs, set: (v$) => { springs = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pB", {get: () => pB, set: (v$) => { pB = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pF", {get: () => pF, set: (v$) => { pF = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pT", {get: () => pT, set: (v$) => { pT = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pG", {get: () => pG, set: (v$) => { pG = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pI", {get: () => pI, set: (v$) => { pI = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wallM", {get: () => wallM, set: (v$) => { wallM = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "snapM", {get: () => snapM, set: (v$) => { snapM = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tm", {get: () => tm, set: (v$) => { tm = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "r1", {get: () => r1, set: (v$) => { r1 = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "r2", {get: () => r2, set: (v$) => { r2 = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ovFrom", {get: () => ovFrom, set: (v$) => { ovFrom = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ovTo", {get: () => ovTo, set: (v$) => { ovTo = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "lFrom", {get: () => lFrom, set: (v$) => { lFrom = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tBold", {get: () => tBold, set: (v$) => { tBold = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tMed", {get: () => tMed, set: (v$) => { tMed = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tReg", {get: () => tReg, set: (v$) => { tReg = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tLight", {get: () => tLight, set: (v$) => { tLight = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tMono", {get: () => tMono, set: (v$) => { tMono = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sheen", {get: () => sheen, set: (v$) => { sheen = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "rim", {get: () => rim, set: (v$) => { rim = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "glare", {get: () => glare, set: (v$) => { glare = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "gray", {get: () => gray, set: (v$) => { gray = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cm", {get: () => cm, set: (v$) => { cm = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "S", {get: () => S, set: (v$) => { S = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "A", {get: () => A, set: (v$) => { A = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "dt", {get: () => dt, set: (v$) => { dt = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "last", {get: () => last, set: (v$) => { last = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "anim", {get: () => anim, set: (v$) => { anim = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "dark", {get: () => dark, set: (v$) => { dark = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "userDark", {get: () => userDark, set: (v$) => { userDark = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "mono", {get: () => mono, set: (v$) => { mono = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "reduced", {get: () => reduced, set: (v$) => { reduced = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "h24", {get: () => h24, set: (v$) => { h24 = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "bgmOn", {get: () => bgmOn, set: (v$) => { bgmOn = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "resumedActive", {get: () => resumedActive, set: (v$) => { resumedActive = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "style", {get: () => style, set: (v$) => { style = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wallStyle", {get: () => wallStyle, set: (v$) => { wallStyle = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cBg", {get: () => cBg, set: (v$) => { cBg = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cFg", {get: () => cFg, set: (v$) => { cFg = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cDim", {get: () => cDim, set: (v$) => { cDim = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cTile", {get: () => cTile, set: (v$) => { cTile = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cTint", {get: () => cTint, set: (v$) => { cTint = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cAccent", {get: () => cAccent, set: (v$) => { cAccent = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cAccentText", {get: () => cAccentText, set: (v$) => { cAccentText = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cCard", {get: () => cCard, set: (v$) => { cCard = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cBorder", {get: () => cBorder, set: (v$) => { cBorder = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wall", {get: () => wall, set: (v$) => { wall = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wallBlur", {get: () => wallBlur, set: (v$) => { wallBlur = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "snap", {get: () => snap, set: (v$) => { snap = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wallSh", {get: () => wallSh, set: (v$) => { wallSh = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "snapSh", {get: () => snapSh, set: (v$) => { snapSh = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "apps", {get: () => apps, set: (v$) => { apps = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "shown", {get: () => shown, set: (v$) => { shown = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "inputs", {get: () => inputs, set: (v$) => { inputs = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "orderedCache", {get: () => orderedCache, set: (v$) => { orderedCache = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvDockCache", {get: () => tvDockCache, set: (v$) => { tvDockCache = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvGridCache", {get: () => tvGridCache, set: (v$) => { tvGridCache = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "rows", {get: () => rows, set: (v$) => { rows = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "loading", {get: () => loading, set: (v$) => { loading = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "gen", {get: () => gen, set: (v$) => { gen = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "gridSc", {get: () => gridSc, set: (v$) => { gridSc = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tab", {get: () => tab, set: (v$) => { tab = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "zone", {get: () => zone, set: (v$) => { zone = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "bar", {get: () => bar, set: (v$) => { bar = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "hRow", {get: () => hRow, set: (v$) => { hRow = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "aIdx", {get: () => aIdx, set: (v$) => { aIdx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sIdx", {get: () => sIdx, set: (v$) => { sIdx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sCatIdx", {get: () => sCatIdx, set: (v$) => { sCatIdx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sPane", {get: () => sPane, set: (v$) => { sPane = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "overlay", {get: () => overlay, set: (v$) => { overlay = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ovIdx", {get: () => ovIdx, set: (v$) => { ovIdx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "page", {get: () => page, set: (v$) => { page = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pages", {get: () => pages, set: (v$) => { pages = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sCats", {get: () => sCats, set: (v$) => { sCats = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sOpts", {get: () => sOpts, set: (v$) => { sOpts = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ovOpts", {get: () => ovOpts, set: (v$) => { ovOpts = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ovItem", {get: () => ovItem, set: (v$) => { ovItem = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "hero", {get: () => hero, set: (v$) => { hero = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "heroOld", {get: () => heroOld, set: (v$) => { heroOld = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "launchItem", {get: () => launchItem, set: (v$) => { launchItem = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tabX", {get: () => tabX, set: (v$) => { tabX = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tabW", {get: () => tabW, set: (v$) => { tabW = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "capL", {get: () => capL, set: (v$) => { capL = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "capR", {get: () => capR, set: (v$) => { capR = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiPage", {get: () => wiiPage, set: (v$) => { wiiPage = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiRow", {get: () => wiiRow, set: (v$) => { wiiRow = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiCol", {get: () => wiiCol, set: (v$) => { wiiCol = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiZone", {get: () => wiiZone, set: (v$) => { wiiZone = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiDock", {get: () => wiiDock, set: (v$) => { wiiDock = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiPrevBtn", {get: () => wiiPrevBtn, set: (v$) => { wiiPrevBtn = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "xmbCat", {get: () => xmbCat, set: (v$) => { xmbCat = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvRow", {get: () => tvRow, set: (v$) => { tvRow = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvCol", {get: () => tvCol, set: (v$) => { tvCol = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvSideIdx", {get: () => tvSideIdx, set: (v$) => { tvSideIdx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvSideOpen", {get: () => tvSideOpen, set: (v$) => { tvSideOpen = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiPrev", {get: () => wiiPrev, set: (v$) => { wiiPrev = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiPrevLast", {get: () => wiiPrevLast, set: (v$) => { wiiPrevLast = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiFrom", {get: () => wiiFrom, set: (v$) => { wiiFrom = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiSc", {get: () => wiiSc, set: (v$) => { wiiSc = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvSc", {get: () => tvSc, set: (v$) => { tvSc = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvGridSc", {get: () => tvGridSc, set: (v$) => { tvGridSc = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiPageX", {get: () => wiiPageX, set: (v$) => { wiiPageX = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiPrevP", {get: () => wiiPrevP, set: (v$) => { wiiPrevP = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiHandX", {get: () => wiiHandX, set: (v$) => { wiiHandX = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wiiHandY", {get: () => wiiHandY, set: (v$) => { wiiHandY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvScrollY", {get: () => tvScrollY, set: (v$) => { tvScrollY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvSideP", {get: () => tvSideP, set: (v$) => { tvSideP = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tvTiltY", {get: () => tvTiltY, set: (v$) => { tvTiltY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "carPos", {get: () => carPos, set: (v$) => { carPos = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "carNavA", {get: () => carNavA, set: (v$) => { carNavA = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "xmbCatX", {get: () => xmbCatX, set: (v$) => { xmbCatX = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "xmbRowY", {get: () => xmbRowY, set: (v$) => { xmbRowY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sCatHi", {get: () => sCatHi, set: (v$) => { sCatHi = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sPaneA", {get: () => sPaneA, set: (v$) => { sPaneA = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "hY", {get: () => hY, set: (v$) => { hY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "aY", {get: () => aY, set: (v$) => { aY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sHi", {get: () => sHi, set: (v$) => { sHi = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sY", {get: () => sY, set: (v$) => { sY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wx", {get: () => wx, set: (v$) => { wx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "wy", {get: () => wy, set: (v$) => { wy = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ovHi", {get: () => ovHi, set: (v$) => { ovHi = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "lensX", {get: () => lensX, set: (v$) => { lensX = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "lensW", {get: () => lensW, set: (v$) => { lensW = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "barV", {get: () => barV, set: (v$) => { barV = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "fade", {get: () => fade, set: (v$) => { fade = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "heroF", {get: () => heroF, set: (v$) => { heroF = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "launch", {get: () => launch, set: (v$) => { launch = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "ovP", {get: () => ovP, set: (v$) => { ovP = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "toastA", {get: () => toastA, set: (v$) => { toastA = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "toast", {get: () => toast, set: (v$) => { toast = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "closing", {get: () => closing, set: (v$) => { closing = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "onboarding", {get: () => onboarding, set: (v$) => { onboarding = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tick", {get: () => tick, set: (v$) => { tick = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "reloadR", {get: () => reloadR, set: (v$) => { reloadR = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "toastOff", {get: () => toastOff, set: (v$) => { toastOff = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "intro", {get: () => intro, set: (v$) => { intro = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "introT", {get: () => introT, set: (v$) => { introT = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "chimed", {get: () => chimed, set: (v$) => { chimed = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "rebuildS", {get: () => rebuildS, set: (v$) => { rebuildS = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "found", {get: () => found, set: (v$) => { found = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "forgetAddr", {get: () => forgetAddr, set: (v$) => { forgetAddr = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "forgetUntil", {get: () => forgetUntil, set: (v$) => { forgetUntil = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbSet", {get: () => kbSet, set: (v$) => { kbSet = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbR", {get: () => kbR, set: (v$) => { kbR = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbC", {get: () => kbC, set: (v$) => { kbC = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbShift", {get: () => kbShift, set: (v$) => { kbShift = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbSecret", {get: () => kbSecret, set: (v$) => { kbSecret = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbShow", {get: () => kbShow, set: (v$) => { kbShow = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbText", {get: () => kbText, set: (v$) => { kbText = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbTitle", {get: () => kbTitle, set: (v$) => { kbTitle = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbDone", {get: () => kbDone, set: (v$) => { kbDone = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "used", {get: () => used, set: (v$) => { used = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "lastFocus", {get: () => lastFocus, set: (v$) => { lastFocus = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "sweep", {get: () => sweep, set: (v$) => { sweep = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tilt", {get: () => tilt, set: (v$) => { tilt = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "cam", {get: () => cam, set: (v$) => { cam = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "tm2", {get: () => tm2, set: (v$) => { tm2 = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "band", {get: () => band, set: (v$) => { band = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "radBusy", {get: () => radBusy, set: (v$) => { radBusy = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "query", {get: () => query, set: (v$) => { query = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "qIdx", {get: () => qIdx, set: (v$) => { qIdx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "qZone", {get: () => qZone, set: (v$) => { qZone = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "qY", {get: () => qY, set: (v$) => { qY = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "results", {get: () => results, set: (v$) => { results = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "searchSc", {get: () => searchSc, set: (v$) => { searchSc = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbCompact", {get: () => kbCompact, set: (v$) => { kbCompact = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "kbLive", {get: () => kbLive, set: (v$) => { kbLive = v$; }, enumerable: true, configurable: true});
    self.sp = sp;
    self.ctx = ctx;
    self.initCategories = initCategories;
    self.loadPrefs = loadPrefs;
    self.onSizeChanged = onSizeChanged;
    self.makeWall = makeWall;
    self.reloadSoon = reloadSoon;
    self.reload = reload;
    self.byPkg = byPkg;
    self.wiiItems = wiiItems;
    self.tvosDockItems = tvosDockItems;
    self.tvosGridItems = tvosGridItems;
    self.rebuildOrderedCache = rebuildOrderedCache;
    self.rebuild = rebuild;
    self.listToggle = listToggle;
    self.resumed = resumed;
    self.paused = paused;
    self.goHome = goHome;
    self.kick = kick;
    self.say = say;
    self.focusItem = focusItem;
    self.syncCarousel = syncCarousel;
    self.updateWiiHand = updateWiiHand;
    self.focusChanged = focusChanged;
    self.setTab = setTab;
    self.key = key;
    self.sig = sig;
    self.key0 = key0;
    self.keyAppleTv = keyAppleTv;
    self.keyWii = keyWii;
    self.keyXmb = keyXmb;
    self.keySettings = keySettings;
    self.keyOverlay = keyOverlay;
    self.open = open;
    self.makeSnap = makeSnap;
    self.showOverlay = showOverlay;
    self.closeOverlay = closeOverlay;
    self.openCC = openCC;
    self.openMenu = openMenu;
    self.applyStyle = applyStyle;
    self.cycleDns = cycleDns;
    self.setPref = setPref;
    self.add = add;
    self.nav = nav;
    self.toggle = toggle;
    self.fixed = fixed;
    self.buildSettings = buildSettings;
    self.mul = mul;
    self.text = text;
    self.fit = fit;
    self.unit = unit;
    self.glass = glass;
    self.onDraw = onDraw;
    self.drawScene = drawScene;
    self.drawBar = drawBar;
    self.layoutBar = layoutBar;
    self.drawTile = drawTile;
    self.heroBmp = heroBmp;
    self.drawHome = drawHome;
    self.drawKeyHint = drawKeyHint;
    self.drawApps = drawApps;
    self.drawSettings = drawSettings;
    self.drawWrapped = drawWrapped;
    self.openSettings = openSettings;
    self.openSearch = openSearch;
    self.openApps = openApps;
    self.playIntro = playIntro;
    self.drawIntro = drawIntro;
    self.openPage = openPage;
    self.hdr = hdr;
    self.registerRx = registerRx;
    self.buildNetwork = buildNetwork;
    self.connectWifi = connectWifi;
    self.buildBluetooth = buildBluetooth;
    self.cycleNap = cycleNap;
    self.openKeyboard = openKeyboard;
    self.kbKey = kbKey;
    self.kbNav = kbNav;
    self.drawKb = drawKb;
    self.refreshUsage = refreshUsage;
    self.radialIconBmp = radialIconBmp;
    self.loadBig = loadBig;
    self.meta = meta;
    self.search = search;
    self.openSearchKb = openSearchKb;
    self.drawSearch = drawSearch;
    self.drawPoster = drawPoster;
    self.lerp = lerp;
    self.drawOverlay = drawOverlay;
    self.drawToast = drawToast;
    self.drawLaunch = drawLaunch;
    {
     act = a;
    for (let s  of  [lensX, lensW, barV, fade, heroF, launch, ovP, toastA, ovHi, sweep, tilt,
      wiiPageX, wiiPrevP, wiiHandX, wiiHandY, tvScrollY, tvSideP, tvTiltY, carPos, carNavA, xmbCatX, xmbRowY, sCatHi, sPaneA]) springs.add(s);
    if (Build.VERSION.SDK_INT >= 28) {
      tBold = Typeface.create(Typeface.DEFAULT, 800, false); tMed = Typeface.create(Typeface.DEFAULT, 500, false);
      tReg = Typeface.create(Typeface.DEFAULT, 400, false); tLight = Typeface.create(Typeface.DEFAULT, 300, false);
    } else {
      tBold = Typeface.create("sans-serif", Typeface.BOLD); tMed = Typeface.create("sans-serif-medium", Typeface.NORMAL);
      tReg = Typeface.create("sans-serif", Typeface.NORMAL); tLight = Typeface.create("sans-serif-light", Typeface.NORMAL);
    }
    sheen = new LinearGradient(0, 0, 0, 1, [0x70FFFFFF, 0x00FFFFFF], [0, .52], Shader.TileMode.CLAMP);
    rim = new LinearGradient(0, 0, 1, 1, [(0xF2FFFFFF|0), 0x26FFFFFF, (0x99FFFFFF|0)], [0, .5, 1], Shader.TileMode.CLAMP);
    glare = new LinearGradient(0, 0, 1, 1, [(0x80FFFFFF|0), 0x00FFFFFF], [0, .55], Shader.TileMode.CLAMP);
    cm.setSaturation(0); gray = new ColorMatrixColorFilter(cm);
    initCategories();
    Prefs.restoreLocalState(a);
    Sys.applySavedPrivacy(a);
    onboarding = new Onboarding(self);
    loadPrefs(); layoutBar(); reload(); live = self; Sfx.init(a); registerRx(a);
    if (!Prefs.b(a, "ssinit", false) && Sys.canWrite(a)) { Sys.setAmbient(a, true); Prefs.put(a, "ssinit", true); }
    if (!Prefs.b(a, "onboarding_done", false)) {
      onboarding.start();
    } else if (!introShown && Prefs.b(a, "intro", true) && SystemClock.elapsedRealtime() < 600000) {
      playIntro();
    }
    introShown = true;
  }
    return self;
  }
  Object.defineProperty($S, "TABS", {get: () => TABS, set: (v$) => { TABS = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "T_SEARCH", {get: () => T_SEARCH, set: (v$) => { T_SEARCH = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "T_SET", {get: () => T_SET, set: (v$) => { T_SET = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "NT", {get: () => NT, set: (v$) => { NT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "live", {get: () => live, set: (v$) => { live = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "introShown", {get: () => introShown, set: (v$) => { introShown = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "NAP", {get: () => NAP, set: (v$) => { NAP = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "KB", {get: () => KB, set: (v$) => { KB = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "KBS", {get: () => KBS, set: (v$) => { KBS = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "CATS", {get: () => CATS, set: (v$) => { CATS = v$; }, enumerable: true, configurable: true});
  $S.notifyPrefs = notifyPrefs;
  $S.clamp = clamp;
  $S.ease = ease;
  $S.bars = bars;
  $S.bt = bt;
  $S.btBattery = btBattery;
  $S.napName = napName;
  const $SK = Object.keys($S);
  for (const k of $SK) Object.defineProperty(VanillaView, k, Object.getOwnPropertyDescriptor($S, k));
  return VanillaView;
})();
