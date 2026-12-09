package com.joshclark.vanillaos;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.media.tv.*;
import android.net.*;
import android.app.ActivityManager;
import android.app.usage.*;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import java.net.Inet4Address;
import java.util.*;

final class Spring {
  float x, v, target, k, c, eps;
  Spring(float init, float k, float c, float eps) { x = target = init; this.k = k; this.c = c; this.eps = eps; }
  void set(float t) { target = t; }
  void snap(float t) { x = target = t; v = 0; }
  boolean step(float dt) {
    if (x == target && v == 0) return false;
    int n = Math.max(1, (int) Math.ceil(dt / 0.006f)); float h = dt / n;
    for (int i = 0; i < n; i++) { float a = k * (target - x) - c * v; v += a * h; x += v * h; }
    if (Math.abs(target - x) < eps && Math.abs(v) < eps * 8) { x = target; v = 0; return false; }
    return true;
  }
}

final class Item {
  int kind; String id, label, sub = "", pkg, inputId, url; ComponentName cn; boolean tv, passthrough, anim;
  Bitmap banner, icon, blur, big, radBlur, wiiCard; BitmapShader shader, bigSh, iconSh; int inState = -1, cat = -1, accent = 0xFF6366F1; boolean sys;
}

final class Style {
  static final int VANILLA = 0, APPLE_TV = 1, WII = 2, CAROUSEL_FLAT = 3, CAROUSEL_3D = 4, NOIR = 5, XMB = 6, RETRO = 7, NORDIC = 8, COUNT = 9;
  static final String[] KEYS = {"vanilla", "apple_tv", "wii", "carousel_flat", "carousel_3d", "noir", "xmb", "retro", "nordic"};
  static final String[] NAMES = {"vanillaOS", "Apple TV", "Wii Menu", "Carousel Flat", "Carousel 3D", "Cinema Noir", "PS XMB", "Retro CRT", "Nordic Mist"};
  static final String[] SUBS = {
    "Liquid Glass  ·  Creamy Keyboard",
    "tvOS Top Shelf  ·  3D Parallax & Bento CC",
    "1:1 Classic Channels  ·  60fps & Wii Music",
    "Radial Icon Backdrop  ·  Flat Dock",
    "Radial Icon Backdrop  ·  3D Curved Wheel",
    "OLED Home Theater  ·  Warm Amber",
    "CrossMediaBar  ·  Flowing Silk Waves",
    "Phosphor CRT Monitor  ·  16-Bit Bloops",
    "Warm Alabaster Gallery  ·  Soft Marimba"
  };
  static final String[] DESCS = {
    "Refined editorial liquid-glass launcher with ambient hero artwork and muffled creamy keycap sounds.",
    "Authentic tvOS experience with full-bleed Top Shelf, frosted 6-app dock, 3D parallax icon tilt, floating left sidebar, Bento Control Center, and tvOS SFX.",
    "1:1 60fps-optimized Wii Channels 4x3 grid with peeking pages, wavy blue dock, 7-segment clock, channel preview music, and intro chimes.",
    "Clean dark ambient stage showing a subtly radially-blurred focused app icon behind a borderless glowing flat squircle dock.",
    "Subtly radially-blurred focused app backdrop behind a smooth panoramic 3D curved perspective carousel and magnetic dial haptics.",
    "Pitch-black OLED theater canvas with a vertical left rail, amber architectural hairlines, and analog hi-fi relay sounds.",
    "Classic horizontal-and-vertical CrossMediaBar intersecting over flowing translucent silk waves with crisp glassy clicks.",
    "Retro 90s broadcast CRT phosphor monitor with fine scanlines, emerald-cyan telemetry, and warm muffled 16-bit synth sounds.",
    "Calm Scandinavian daylight editorial gallery in warm alabaster linen and terracotta accents with soft acoustic woodblock sounds."
  };
  static int current(Context c) {
    String k = Prefs.s(c, "style", "vanilla");
    for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(k)) return i;
    return VANILLA;
  }
  static void set(Context c, int st) {
    int clamped = Math.max(0, Math.min(COUNT - 1, st));
    Prefs.put(c, "style", KEYS[clamped]);
    Sfx.ensureStyle(clamped);
  }
  static String name(int st) { return NAMES[Math.max(0, Math.min(COUNT - 1, st))]; }
  static boolean isDark(int st, boolean userDark) {
    if (st == WII || st == NORDIC) return false;
    if (st == APPLE_TV || st == CAROUSEL_FLAT || st == CAROUSEL_3D || st == NOIR || st == XMB || st == RETRO) return true;
    return userDark;
  }
  static int accent(int st, boolean userDark) {
    switch (st) {
      case APPLE_TV: return 0xFFFFFFFF;
      case WII: return 0xFF28A9F4;
      case CAROUSEL_FLAT: return 0xFFE5ECFF;
      case CAROUSEL_3D: return 0xFFD8D0FF;
      case NOIR: return 0xFFF5A623;
      case XMB: return 0xFF56CCF2;
      case RETRO: return 0xFF39FF88;
      case NORDIC: return 0xFFD96B43;
      default: return userDark ? 0xFFF5F5F5 : 0xFF111111;
    }
  }
}

final class Prefs {
  static final String STATE_FILE = "vanilla_state.json";
  static SharedPreferences p(Context c) { return c.getSharedPreferences("vanilla", Context.MODE_PRIVATE); }
  static boolean b(Context c, String k, boolean d) { return p(c).getBoolean(k, d); }
  static void put(Context c, String k, boolean v) { p(c).edit().putBoolean(k, v).apply(); }
  static String s(Context c, String k, String d) { return p(c).getString(k, d); }
  static void put(Context c, String k, String v) { p(c).edit().putString(k, v).apply(); }
  static boolean has(Context c, String k) { return p(c).contains(k); }
  static ArrayList<String> list(Context c, String k) { ArrayList<String> r = new ArrayList<>(); for (String x : s(c, k, "").split(",")) if (x.length() > 0) r.add(x); return r; }
  static void putList(Context c, String k, List<String> l) { put(c, k, TextUtils.join(",", l)); }

  /** Synchronously commits SharedPreferences and mirrors all settings + onboarding status to local storage. */
  static void saveLocalState(Context c) {
    try {
      SharedPreferences sp = p(c);
      sp.edit().putLong("saved_at", System.currentTimeMillis()).commit();
      org.json.JSONObject j = new org.json.JSONObject();
      for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
        if (e.getValue() != null) j.put(e.getKey(), e.getValue());
      }
      java.io.File f = new java.io.File(c.getFilesDir(), STATE_FILE);
      java.io.File tmp = new java.io.File(c.getFilesDir(), STATE_FILE + ".tmp");
      try (java.io.FileOutputStream out = new java.io.FileOutputStream(tmp)) {
        out.write(j.toString(2).getBytes("UTF-8"));
        out.getFD().sync();
      }
      tmp.renameTo(f);
    } catch (Throwable ignored) {}
  }

  /** Restores saved preferences from local vanilla_state.json if SharedPreferences was cleared. */
  static void restoreLocalState(Context c) {
    try {
      SharedPreferences sp = p(c);
      if (sp.contains("onboarding_done")) return;
      java.io.File f = new java.io.File(c.getFilesDir(), STATE_FILE);
      if (!f.exists() || f.length() <= 2) return;
      byte[] buf = new byte[(int) f.length()];
      try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
        int off = 0, n;
        while (off < buf.length && (n = in.read(buf, off, buf.length - off)) > 0) off += n;
      }
      org.json.JSONObject j = new org.json.JSONObject(new String(buf, "UTF-8"));
      SharedPreferences.Editor ed = sp.edit();
      Iterator<String> it = j.keys();
      while (it.hasNext()) {
        String k = it.next();
        if (sp.contains(k)) continue; // Preserve existing settings already set on this TV
        Object v = j.opt(k);
        if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
        else if (v instanceof Number) ed.putLong(k, ((Number) v).longValue());
        else if (v instanceof String) ed.putString(k, (String) v);
      }
      ed.commit();
    } catch (Throwable ignored) {}
  }
}

final class Sys {
  static final String[] STOCK = {"com.amazon.tv.launcher", "com.amazon.firehomestarter"};
  static final String SVC = "com.joshclark.vanillaos/com.joshclark.vanillaos.HomeService";
  static final String[] OTA = {"com.amazon.device.software.ota", "com.amazon.device.software.ota.override", "com.amazon.tv.forcedotaupdater.v2"};
  static final String[] ALEXA = {"com.amazon.vizzini", "com.amazon.alexa.externalmediaplayer.fireos", "com.amazon.tv.alexanotifications", "com.amazon.hedwig", "com.amazon.tcomm"};
  static final String[] METRICS = {"com.amazon.client.metrics", "com.amazon.client.metrics.api", "com.amazon.device.crashmanager", "com.amazon.dp.logger", "com.amazon.logan", "com.amazon.wirelessmetrics.service"};
  static final String[][] DNS = {{"Off", ""}, {"AdGuard", "dns.adguard-dns.com"}, {"Mullvad", "adblock.dns.mullvad.net"}, {"Control D", "x-oisd.freedns.controld.com"}};
  static final String COMPASSPLATE_PKG = "web:compassplate";
  static final String COMPASSPLATE_URL = "https://play.wsgpolar.tech/beta/tv";
  static final String[] FAVS = {COMPASSPLATE_PKG, "com.netflix.ninja", "com.amazon.firetv.youtube", "com.google.android.youtube.tv", "com.amazon.amazonvideo.livingroom", "com.disney.disneyplus", "com.wbd.stream", "com.hulu.plus", "com.apple.atve.amazon.appletv", "com.plexapp.android", "com.spotify.tv.android", "org.xbmc.kodi"};

  static boolean isStock(String p) { for (String s : STOCK) if (s.equals(p)) return true; return false; }
  static int state(Context c, String pkg) { // 0 active, 1 blocked, -1 absent
    try {
      ApplicationInfo ai = c.getPackageManager().getApplicationInfo(pkg, PackageManager.MATCH_UNINSTALLED_PACKAGES | PackageManager.MATCH_DISABLED_COMPONENTS);
      return ((ai.flags & ApplicationInfo.FLAG_INSTALLED) == 0 || !ai.enabled) ? 1 : 0;
    } catch (Exception e) { return -1; }
  }
  static String group(Context c, String[] pk) {
    int act = 0, blk = 0;
    for (String p : pk) { int s = state(c, p); if (s == 0) act++; else if (s == 1) blk++; }
    return act + blk == 0 ? "Not present" : act == 0 ? "Blocked" : blk == 0 ? "Active" : "Partly blocked";
  }
  static boolean canWrite(Context c) { return c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") == PackageManager.PERMISSION_GRANTED; }
  static String dnsHost(Context c) {
    try { ContentResolver r = c.getContentResolver(); if (!"hostname".equals(Settings.Global.getString(r, "private_dns_mode"))) return "";
      String h = Settings.Global.getString(r, "private_dns_specifier"); return h == null ? "" : h; } catch (Exception e) { return ""; }
  }
  static String dnsName(Context c) {
    String h = canWrite(c) ? dnsHost(c) : (Prefs.b(c, "adblock_on", true) ? Prefs.s(c, "adblock_provider", DNS[1][1]) : "");
    for (String[] d : DNS) if (d[1].equals(h)) return d[0];
    return h.length() == 0 ? "Off" : h;
  }
  static String dnsProviderName(String host) {
    for (String[] d : DNS) if (d[1].equals(host)) return d[0];
    return host == null || host.length() == 0 ? "Off" : host;
  }
  static boolean setDns(Context c, String host) {
    Prefs.put(c, "adblock_on", host != null && host.length() > 0);
    if (host != null && host.length() > 0) Prefs.put(c, "adblock_provider", host);
    try { ContentResolver r = c.getContentResolver();
      if (host == null || host.length() == 0) Settings.Global.putString(r, "private_dns_mode", "off");
      else { Settings.Global.putString(r, "private_dns_specifier", host); Settings.Global.putString(r, "private_dns_mode", "hostname"); }
      return true; } catch (Exception e) { return false; }
  }
  static void applySavedPrivacy(Context c) {
    boolean adOn = Prefs.b(c, "adblock_on", true);
    String prov = Prefs.s(c, "adblock_provider", DNS[1][1]);
    if (canWrite(c)) {
      setDns(c, adOn ? prov : "");
      setAdLimited(c, Prefs.b(c, "limit_ad_tracking", true));
    }
  }
  static boolean adLimited(Context c) { return Settings.Secure.getInt(c.getContentResolver(), "limit_ad_tracking", 0) == 1; }
  static boolean setAdLimited(Context c, boolean on) { try { return Settings.Secure.putInt(c.getContentResolver(), "limit_ad_tracking", on ? 1 : 0); } catch (Exception e) { return false; } }
  static boolean svcEnabled(Context c) { String s = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES); return s != null && s.contains(SVC); }
  static void enableSvc(Context c) {
    if (!canWrite(c) || svcEnabled(c) || !Prefs.b(c, "ovr", true)) return;
    try { ContentResolver r = c.getContentResolver(); String s = Settings.Secure.getString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
      Settings.Secure.putString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, (s == null || s.length() == 0 || "null".equals(s)) ? SVC : s + ":" + SVC);
      Settings.Secure.putInt(r, Settings.Secure.ACCESSIBILITY_ENABLED, 1); } catch (Exception e) {}
  }
  static String ip(Context c) {
    try { ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
      Network n = cm.getActiveNetwork(); if (n == null) return "Offline";
      LinkProperties lp = cm.getLinkProperties(n);
      if (lp != null) for (LinkAddress la : lp.getLinkAddresses()) if (la.getAddress() instanceof Inet4Address) return la.getAddress().getHostAddress();
      return "Connected"; } catch (Exception e) { return "Unknown"; }
  }
  static String gateway(Context c) {
    try { ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE); LinkProperties lp = cm.getLinkProperties(cm.getActiveNetwork());
      String g = "?"; for (RouteInfo ri : lp.getRoutes()) if (ri.isDefaultRoute() && ri.getGateway() instanceof Inet4Address) { g = ri.getGateway().getHostAddress(); break; }
      return g + " / " + (lp.getDnsServers().isEmpty() ? "?" : lp.getDnsServers().get(0).getHostAddress()); } catch (Exception e) { return "Unknown"; }
  }
  static HashMap<String, Long> usage(Context c) {
    HashMap<String, Long> m = new HashMap<>();
    try { UsageStatsManager um = (UsageStatsManager) c.getSystemService(Context.USAGE_STATS_SERVICE); long now = System.currentTimeMillis();
      List<UsageStats> l = um.queryUsageStats(UsageStatsManager.INTERVAL_BEST, now - 14 * 86400000L, now);
      if (l != null) for (UsageStats u : l) if (u.getLastTimeUsed() > 0 && u.getTotalTimeInForeground() > 0) { Long o = m.get(u.getPackageName()); if (o == null || u.getLastTimeUsed() > o) m.put(u.getPackageName(), u.getLastTimeUsed()); }
    } catch (Exception e) {}
    return m;
  }
  static Bitmap bigBanner(Context c, Item it) {
    try { PackageManager pm = c.getPackageManager(); Drawable d = null; try { d = pm.getActivityBanner(it.cn); } catch (Exception e) {}
      if (d == null) d = pm.getApplicationBanner(it.pkg); return d == null ? null : bmp(d, 640, 360); } catch (Exception e) { return null; }
  }
  static final String AMB = "com.joshclark.vanillaos/com.joshclark.vanillaos.Ambient";
  static boolean ambientOn(Context c) { String s = Settings.Secure.getString(c.getContentResolver(), "screensaver_components"); return s != null && s.contains(AMB); }
  static boolean setAmbient(Context c, boolean on) {
    try { ContentResolver r = c.getContentResolver(); String cur = Settings.Secure.getString(r, "screensaver_components");
      if (on) { if (cur != null && !cur.contains(AMB)) Prefs.put(c, "ss_orig", cur); Settings.Secure.putString(r, "screensaver_components", AMB); Settings.Secure.putInt(r, "screensaver_enabled", 1); }
      else { String o = Prefs.s(c, "ss_orig", ""); Settings.Secure.putString(r, "screensaver_components", o.length() > 0 ? o : null); }
      return true; } catch (Exception e) { return false; }
  }
  static boolean start(Context c, Intent i) { try { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); c.startActivity(i); return true; } catch (Exception e) { return false; } }
  static boolean launch(Context c, Item it) {
    if (it.url != null) {
      return start(c, new Intent(c, WebAppActivity.class).putExtra("url", it.url).putExtra("label", it.label));
    }
    if (it.kind == 1) { // HDMI / AV: vanillaOS's own TIF player. Antenna: Fire TV Live TV.
      if (it.passthrough) return start(c, new Intent(c, InputActivity.class).putExtra("input", it.inputId).putExtra("label", it.label).putExtra("sub", it.sub));
      return start(c, new Intent(Intent.ACTION_VIEW, TvContract.buildChannelsUriForInput(it.inputId)));
    }
    Intent i = new Intent(Intent.ACTION_MAIN).addCategory(it.tv ? Intent.CATEGORY_LEANBACK_LAUNCHER : Intent.CATEGORY_LAUNCHER).setComponent(it.cn).addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
    if (start(c, i)) return true;
    PackageManager pm = c.getPackageManager(); Intent j = pm.getLeanbackLaunchIntentForPackage(it.pkg);
    if (j == null) j = pm.getLaunchIntentForPackage(it.pkg);
    return j != null && start(c, j);
  }
  static boolean openPkg(Context c, String pkg) {
    if (COMPASSPLATE_PKG.equals(pkg)) return start(c, new Intent(c, WebAppActivity.class).putExtra("url", COMPASSPLATE_URL).putExtra("label", "compassplate"));
    PackageManager pm = c.getPackageManager(); Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
    if (i == null) i = pm.getLaunchIntentForPackage(pkg);
    return i != null && start(c, i);
  }
  static boolean stockHome(Context c) {
    HomeService.bypass(45000);
    for (String p : STOCK) { Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(p); if (start(c, i)) return true; }
    return openPkg(c, STOCK[0]);
  }
  static String label(PackageManager pm, String p) { if (COMPASSPLATE_PKG.equals(p)) return "compassplate"; try { return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(p, 0))); } catch (Exception e) { return p; } }
  static String ago(long ms) { long m = ms / 60000; return m < 1 ? "now" : m < 60 ? m + " min ago" : m < 1440 ? (m / 60) + " h ago" : (m / 1440) + " d ago"; }
  /** Recently used apps, system-wide via usage stats (falls back to vanillaOS launches). {pkg, label, ago} */
  static ArrayList<String[]> recents(Context c) {
    ArrayList<String[]> r = new ArrayList<>(); PackageManager pm = c.getPackageManager(); long now = System.currentTimeMillis();
    try {
      UsageStatsManager um = (UsageStatsManager) c.getSystemService(Context.USAGE_STATS_SERVICE);
      List<UsageStats> l = um.queryUsageStats(UsageStatsManager.INTERVAL_BEST, now - 14 * 86400000L, now);
      final HashMap<String, Long> last = new HashMap<>();
      if (l != null) for (UsageStats u : l) { Long o = last.get(u.getPackageName()); if (u.getLastTimeUsed() > 0 && (o == null || u.getLastTimeUsed() > o)) last.put(u.getPackageName(), u.getLastTimeUsed()); }
      ArrayList<String> ps = new ArrayList<>(last.keySet());
      Collections.sort(ps, new Comparator<String>() { public int compare(String a, String b) { return Long.compare(last.get(b), last.get(a)); } });
      for (String p : ps) {
        if (p.equals(c.getPackageName()) || isStock(p) || p.startsWith("com.amazon.tv.settings") || (pm.getLeanbackLaunchIntentForPackage(p) == null && pm.getLaunchIntentForPackage(p) == null)) continue;
        r.add(new String[]{p, label(pm, p), ago(now - last.get(p))}); if (r.size() >= 9) break;
      }
    } catch (Exception e) {}
    if (r.isEmpty()) for (String p : Prefs.list(c, "recent")) { r.add(new String[]{p, label(pm, p), ""}); if (r.size() >= 9) break; }
    return r;
  }
  static Bitmap thumb(Context c, String p) {
    if (COMPASSPLATE_PKG.equals(p)) {
      Bitmap b = Bitmap.createBitmap(192, 108, Bitmap.Config.ARGB_8888); Canvas cv = new Canvas(b); cv.drawColor(0xFF0B1612);
      Bitmap ic = Gfx.compassIcon(c); if (ic != null) { Paint pt = new Paint(); pt.setFilterBitmap(false); cv.drawBitmap(ic, null, new Rect(64, 22, 128, 86), pt); }
      return b;
    }
    PackageManager pm = c.getPackageManager();
    try { Intent i = pm.getLeanbackLaunchIntentForPackage(p); Drawable d = i != null ? pm.getActivityBanner(i) : null;
      if (d == null) d = pm.getApplicationBanner(p); if (d != null) return bmp(d, 192, 108);
      Bitmap b = Bitmap.createBitmap(192, 108, Bitmap.Config.ARGB_8888); Canvas cv = new Canvas(b); cv.drawColor(0xFF1C1C1C);
      Drawable ic = pm.getApplicationIcon(p); ic.setBounds(66, 24, 126, 84); ic.draw(cv); return b; } catch (Exception e) { return null; }
  }
  /** Kills cached background processes of every launchable app; returns MB of RAM recovered. */
  static long freeMemory(Context c) {
    ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE); ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
    am.getMemoryInfo(mi); long before = mi.availMem; PackageManager pm = c.getPackageManager(); HashSet<String> seen = new HashSet<>();
    for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER})
      for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(cat), 0)) { String p = ri.activityInfo.packageName; if (!p.equals(c.getPackageName()) && seen.add(p)) am.killBackgroundProcesses(p); }
    try { Thread.sleep(900); } catch (InterruptedException e) {}
    am.getMemoryInfo(mi); return Math.max(0, (mi.availMem - before) >> 20);
  }
  static boolean fireSettings(Context c) { return openPkg(c, "com.amazon.tv.settings.v2") || start(c, new Intent(Settings.ACTION_SETTINGS)); }

  static Bitmap bmp(Drawable d, int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b); d.setBounds(0, 0, w, h); d.draw(c); return b;
  }
  static ArrayList<Item> webApps(Context ctx) {
    ArrayList<Item> r = new ArrayList<>();
    Item cp = new Item();
    cp.kind = 0; cp.id = cp.pkg = COMPASSPLATE_PKG; cp.label = "compassplate"; cp.url = COMPASSPLATE_URL;
    cp.tv = true; cp.anim = true; cp.accent = 0xFF29DFEB;
    cp.icon = Gfx.compassIcon(ctx);
    r.add(cp);
    return r;
  }
  static ArrayList<Item> apps(Context ctx) {
    PackageManager pm = ctx.getPackageManager(); LinkedHashMap<String, Item> m = new LinkedHashMap<>();
    for (Item w : webApps(ctx)) m.put(w.pkg, w);
    for (int pass = 0; pass < 2; pass++) {
      Intent q = new Intent(Intent.ACTION_MAIN).addCategory(pass == 0 ? Intent.CATEGORY_LEANBACK_LAUNCHER : Intent.CATEGORY_LAUNCHER);
      for (ResolveInfo ri : pm.queryIntentActivities(q, 0)) {
        ActivityInfo ai = ri.activityInfo; String p = ai.packageName;
        if (m.containsKey(p) || p.equals(ctx.getPackageName()) || isStock(p)) continue;
        Item it = new Item(); it.id = it.pkg = p; it.cn = new ComponentName(p, ai.name); it.tv = pass == 0;
        it.sys = (ai.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0; if (Build.VERSION.SDK_INT >= 26) it.cat = ai.applicationInfo.category;
        try {
          it.label = String.valueOf(ri.loadLabel(pm));
          Drawable b = ai.loadBanner(pm); if (b == null) b = ai.applicationInfo.loadBanner(pm);
          if (b != null) it.banner = bmp(b, 320, 180);
          Drawable ic = ri.loadIcon(pm);
          if (ic != null) it.icon = bmp(ic, 192, 192);
          it.accent = Gfx.dominantColor(it.icon != null ? it.icon : it.banner);
        } catch (Throwable t) { if (it.label == null) it.label = p; }
        m.put(p, it);
      }
    }
    ArrayList<Item> r = new ArrayList<>(m.values());
    Collections.sort(r, new Comparator<Item>() { public int compare(Item a, Item b) { return a.label.compareToIgnoreCase(b.label); } });
    return r;
  }
  static ArrayList<Item> inputs(Context ctx) {
    ArrayList<Item> r = new ArrayList<>();
    try { TvInputManager tim = (TvInputManager) ctx.getSystemService(Context.TV_INPUT_SERVICE);
      if (tim != null) for (TvInputInfo ti : tim.getTvInputList()) {
        if (ti.getParentId() != null || !(ti.isPassthroughInput() || ti.getServiceInfo().packageName.startsWith("com.mediatek"))) continue;
        Item it = new Item(); it.kind = 1; it.id = "in:" + ti.getId(); it.inputId = ti.getId(); it.passthrough = ti.isPassthroughInput();
        CharSequence l = ti.loadCustomLabel(ctx); if (l == null || l.length() == 0) l = ti.loadLabel(ctx);
        it.label = it.passthrough ? String.valueOf(l) : ti.getId().contains("Atsc") ? "Antenna TV" : "Analog TV"; int st = 0; try { st = tim.getInputState(ti.getId()); } catch (Throwable t) {} it.inState = it.passthrough ? st : 0;
        String cec = null; for (TvInputInfo ch : tim.getTvInputList()) if (ti.getId().equals(ch.getParentId())) { CharSequence cl = ch.loadLabel(ctx); if (cl != null) cec = cl.toString(); }
        it.sub = !it.passthrough ? "Live TV" : st == 0 ? (cec != null ? "Connected · " + cec : "Connected") : st == 1 ? "Standby" : "Nothing connected"; r.add(it);
      } } catch (Throwable t) {}
    Collections.sort(r, new Comparator<Item>() { public int compare(Item a, Item b) {
      int pa = a.passthrough ? (a.inState == 0 ? 0 : 1) : 2, pb = b.passthrough ? (b.inState == 0 ? 0 : 1) : 2;
      return pa != pb ? pa - pb : a.inputId.compareTo(b.inputId); } });
    return r;
  }
}

final class Gfx {
  static final RectF R = new RectF(); static final Path P = new Path(), Q = new Path();
  /** The vanillaOS cone mark, traced from the supplied logo (1254px artboard). */
  static void logo(Canvas c, float cx, float cy, float h, int color, Paint p) {
    float s = h / 887f; c.save(); c.translate(cx - 606f * s, cy - 621.5f * s); c.scale(s, s);
    p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(62); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(color);
    c.drawCircle(503, 468, 266, p);
    P.reset(); P.moveTo(493, 769); P.lineTo(887.3f, 1025.1f); R.set(861, 920, 975, 1034); P.arcTo(R, 122.5f, -147.9f, false); P.lineTo(786, 560);
    c.drawPath(P, p); c.restore(); p.setStyle(Paint.Style.FILL);
  }
  static void icon(Canvas c, String n, float x, float y, float s, int color, Paint p) {
    float u = s / 2; p.setShader(null); p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.09f);
    p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); P.reset();
    switch (n) {
      case "moon": P.addCircle(x, y, u * .8f, Path.Direction.CW); Q.reset(); Q.addCircle(x + u * .45f, y - u * .35f, u * .68f, Path.Direction.CW); P.op(Q, Path.Op.DIFFERENCE); p.setStyle(Paint.Style.FILL); c.drawPath(P, p); break;
      case "sun": c.drawCircle(x, y, u * .36f, p); for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; c.drawLine(x + (float) Math.cos(a) * u * .62f, y + (float) Math.sin(a) * u * .62f, x + (float) Math.cos(a) * u * .9f, y + (float) Math.sin(a) * u * .9f, p); } break;
      case "shield": P.moveTo(x, y - u * .9f); P.lineTo(x + u * .75f, y - u * .6f); P.lineTo(x + u * .7f, y + u * .1f); P.quadTo(x + u * .55f, y + u * .7f, x, y + u * .95f); P.quadTo(x - u * .55f, y + u * .7f, x - u * .7f, y + u * .1f); P.lineTo(x - u * .75f, y - u * .6f); P.close(); c.drawPath(P, p); break;
      case "vol": P.moveTo(x - u * .85f, y - u * .3f); P.lineTo(x - u * .45f, y - u * .3f); P.lineTo(x, y - u * .75f); P.lineTo(x, y + u * .75f); P.lineTo(x - u * .45f, y + u * .3f); P.lineTo(x - u * .85f, y + u * .3f); P.close(); c.drawPath(P, p);
        R.set(x - u * .2f, y - u * .5f, x + u * .6f, y + u * .5f); c.drawArc(R, -50, 100, false, p); R.set(x - u * .25f, y - u * .9f, x + u * .95f, y + u * .9f); c.drawArc(R, -50, 100, false, p); break;
      case "wifi": for (int i = 1; i <= 3; i++) { float r = u * .33f * i; R.set(x - r, y + u * .55f - r, x + r, y + u * .55f + r); c.drawArc(R, 225, 90, false, p); } p.setStyle(Paint.Style.FILL); c.drawCircle(x, y + u * .55f, u * .1f, p); break;
      case "gear": c.drawCircle(x, y, u * .32f, p); for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; c.drawLine(x + (float) Math.cos(a) * u * .55f, y + (float) Math.sin(a) * u * .55f, x + (float) Math.cos(a) * u * .85f, y + (float) Math.sin(a) * u * .85f, p); } R.set(x - u * .6f, y - u * .6f, x + u * .6f, y + u * .6f); c.drawOval(R, p); break;
      case "tv": R.set(x - u * .9f, y - u * .6f, x + u * .9f, y + u * .45f); c.drawRoundRect(R, u * .12f, u * .12f, p); c.drawLine(x - u * .4f, y + u * .8f, x + u * .4f, y + u * .8f, p); break;
      case "cc": c.drawLine(x - u * .8f, y - u * .35f, x + u * .8f, y - u * .35f, p); c.drawLine(x - u * .8f, y + u * .35f, x + u * .8f, y + u * .35f, p); p.setStyle(Paint.Style.FILL); c.drawCircle(x + u * .35f, y - u * .35f, u * .22f, p); c.drawCircle(x - u * .35f, y + u * .35f, u * .22f, p); break;
      case "home": P.moveTo(x - u * .8f, y - u * .05f); P.lineTo(x, y - u * .8f); P.lineTo(x + u * .8f, y - u * .05f); P.moveTo(x - u * .55f, y - u * .25f); P.lineTo(x - u * .55f, y + u * .8f); P.lineTo(x + u * .55f, y + u * .8f); P.lineTo(x + u * .55f, y - u * .25f); c.drawPath(P, p); break;
      case "bt": P.moveTo(x - u * .45f, y - u * .42f); P.lineTo(x + u * .42f, y + u * .4f); P.lineTo(x, y + u * .85f); P.lineTo(x, y - u * .85f); P.lineTo(x + u * .42f, y - u * .4f); P.lineTo(x - u * .45f, y + u * .42f); c.drawPath(P, p); break;
      case "search": c.drawCircle(x - u * .15f, y - u * .15f, u * .55f, p); c.drawLine(x + u * .26f, y + u * .26f, x + u * .8f, y + u * .8f, p); break;
      case "mute": P.moveTo(x - u * .85f, y - u * .3f); P.lineTo(x - u * .45f, y - u * .3f); P.lineTo(x, y - u * .75f); P.lineTo(x, y + u * .75f); P.lineTo(x - u * .45f, y + u * .3f); P.lineTo(x - u * .85f, y + u * .3f); P.close(); c.drawPath(P, p);
        c.drawLine(x + u * .3f, y - u * .3f, x + u * .85f, y + u * .3f, p); c.drawLine(x + u * .85f, y - u * .3f, x + u * .3f, y + u * .3f, p); break;
      case "power": R.set(x - u * .72f, y - u * .66f, x + u * .72f, y + u * .78f); c.drawArc(R, -55, 290, false, p); c.drawLine(x, y - u * .9f, x, y - u * .05f, p); break;
      case "grid": for (int i = 0; i < 4; i++) { float gx = x + (i % 2 == 0 ? -u * .8f : u * .1f), gy = y + (i < 2 ? -u * .8f : u * .1f); R.set(gx, gy, gx + u * .7f, gy + u * .7f); c.drawRoundRect(R, u * .14f, u * .14f, p); } break;
      case "palette": c.drawCircle(x, y, u * .78f, p); p.setStyle(Paint.Style.FILL);
        c.drawCircle(x - u * .32f, y - u * .24f, u * .14f, p); c.drawCircle(x + u * .28f, y - u * .26f, u * .14f, p);
        c.drawCircle(x - u * .26f, y + u * .28f, u * .14f, p); c.drawCircle(x + u * .32f, y + u * .24f, u * .16f, p); break;
      case "star": for (int i = 0; i < 10; i++) { double a = -Math.PI / 2 + i * Math.PI / 5; float rr = (i % 2 == 0) ? u * .85f : u * .38f;
        float px = x + (float) Math.cos(a) * rr, py = y + (float) Math.sin(a) * rr; if (i == 0) P.moveTo(px, py); else P.lineTo(px, py); } P.close(); c.drawPath(P, p); break;
      case "info": c.drawCircle(x, y, u * .82f, p); c.drawLine(x, y - u * .08f, x, y + u * .44f, p); p.setStyle(Paint.Style.FILL); c.drawCircle(x, y - u * .36f, u * .11f, p); break;
      case "play": P.moveTo(x - u * .42f, y - u * .68f); P.lineTo(x + u * .66f, y); P.lineTo(x - u * .42f, y + u * .68f); P.close(); c.drawPath(P, p); break;
      case "music": c.drawLine(x - u * .22f, y + u * .48f, x - u * .22f, y - u * .55f, p); c.drawLine(x - u * .22f, y - u * .55f, x + u * .58f, y - u * .72f, p);
        c.drawLine(x + u * .58f, y - u * .72f, x + u * .58f, y + u * .30f, p); p.setStyle(Paint.Style.FILL);
        c.drawCircle(x - u * .42f, y + u * .50f, u * .24f, p); c.drawCircle(x + u * .38f, y + u * .32f, u * .24f, p); break;
      case "mail": R.set(x - u * .82f, y - u * .56f, x + u * .82f, y + u * .56f); c.drawRoundRect(R, u * .14f, u * .14f, p);
        P.moveTo(x - u * .76f, y - u * .48f); P.lineTo(x, y + u * .12f); P.lineTo(x + u * .76f, y - u * .48f); c.drawPath(P, p); break;
      case "sd": P.moveTo(x - u * .58f, y - u * .78f); P.lineTo(x + u * .24f, y - u * .78f); P.lineTo(x + u * .58f, y - u * .44f);
        P.lineTo(x + u * .58f, y + u * .78f); P.lineTo(x - u * .58f, y + u * .78f); P.close(); c.drawPath(P, p);
        c.drawLine(x - u * .26f, y - u * .52f, x - u * .26f, y - u * .22f, p); c.drawLine(x + u * .04f, y - u * .52f, x + u * .04f, y - u * .22f, p); break;
      case "eye": R.set(x - u * .86f, y - u * .46f, x + u * .86f, y + u * .46f); c.drawOval(R, p); c.drawCircle(x, y, u * .24f, p); break;
      case "up": c.drawLine(x, y + u * .68f, x, y - u * .62f, p); P.moveTo(x - u * .45f, y - u * .18f); P.lineTo(x, y - u * .66f); P.lineTo(x + u * .45f, y - u * .18f); c.drawPath(P, p); break;
      case "trash": c.drawLine(x - u * .68f, y - u * .46f, x + u * .68f, y - u * .46f, p); c.drawLine(x - u * .28f, y - u * .74f, x + u * .28f, y - u * .74f, p);
        P.moveTo(x - u * .52f, y - u * .46f); P.lineTo(x - u * .42f, y + u * .74f); P.lineTo(x + u * .42f, y + u * .74f); P.lineTo(x + u * .52f, y - u * .46f); c.drawPath(P, p); break;
      case "remote": R.set(x - u * .44f, y - u * .86f, x + u * .44f, y + u * .86f); c.drawRoundRect(R, u * .26f, u * .26f, p);
        c.drawCircle(x, y - u * .28f, u * .22f, p); p.setStyle(Paint.Style.FILL); c.drawCircle(x, y + u * .36f, u * .10f, p); break;
      default: P.moveTo(x - u * .25f, y - u * .5f); P.lineTo(x + u * .25f, y); P.lineTo(x - u * .25f, y + u * .5f); c.drawPath(P, p);
    }
    p.setStyle(Paint.Style.FILL);
  }
  static Typeface font(int w) {
    if (Build.VERSION.SDK_INT >= 28) return Typeface.create(Typeface.DEFAULT, w, false);
    return Typeface.create(w >= 700 ? "sans-serif" : w >= 500 ? "sans-serif-medium" : w <= 300 ? "sans-serif-light" : "sans-serif", w >= 700 ? Typeface.BOLD : Typeface.NORMAL);
  }
  static final PathMeasure PM = new PathMeasure(); static final Path D = new Path();
  /** Logo drawn progressively (t: 0..1): the scoop ring sweeps in, then the cone strokes out of it. */
  static void logoP(Canvas c, float cx, float cy, float h, int color, Paint p, float t) {
    float s = h / 887f; c.save(); c.translate(cx - 606f * s, cy - 621.5f * s); c.scale(s, s);
    p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(62); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(color);
    float a = Math.min(1, t / .62f); R.set(237, 202, 769, 734); if (a > 0) c.drawArc(R, 128, 360 * a, false, p);
    float b = Math.max(0, Math.min(1, (t - .5f) / .5f));
    if (b > 0) { P.reset(); P.moveTo(493, 769); P.lineTo(887.3f, 1025.1f); R.set(861, 920, 975, 1034); P.arcTo(R, 122.5f, -147.9f, false); P.lineTo(786, 560);
      PM.setPath(P, false); D.reset(); PM.getSegment(0, PM.getLength() * b, D, true); c.drawPath(D, p); }
    c.restore(); p.setStyle(Paint.Style.FILL);
  }
  static int cl(int v, int lo, int hi) { return v < lo ? lo : v > hi ? hi : v; }
  static void pass(int[] in, int[] out, int w, int h, int r, boolean hz) {
    int len = hz ? w : h, lines = hz ? h : w; float d = 1f / (2 * r + 1);
    for (int l = 0; l < lines; l++) {
      int sa = 0, sr = 0, sg = 0, sb = 0;
      for (int k = -r; k <= r; k++) { int q = cl(k, 0, len - 1), px = in[hz ? l * w + q : q * w + l]; sa += px >>> 24; sr += (px >> 16) & 255; sg += (px >> 8) & 255; sb += px & 255; }
      for (int i = 0; i < len; i++) {
        out[hz ? l * w + i : i * w + l] = ((int) (sa * d) << 24) | ((int) (sr * d) << 16) | ((int) (sg * d) << 8) | (int) (sb * d);
        int qo = cl(i - r, 0, len - 1), qi = cl(i + r + 1, 0, len - 1);
        int po = in[hz ? l * w + qo : qo * w + l], pi = in[hz ? l * w + qi : qi * w + l];
        sa += (pi >>> 24) - (po >>> 24); sr += ((pi >> 16) & 255) - ((po >> 16) & 255); sg += ((pi >> 8) & 255) - ((po >> 8) & 255); sb += (pi & 255) - (po & 255);
      }
    }
  }
  static Bitmap blur(Bitmap src, int w, int h, int r, int passes, boolean vignette) {
    Bitmap b = Bitmap.createScaledBitmap(src, w, h, true).copy(Bitmap.Config.ARGB_8888, true);
    int[] a = new int[w * h], t = new int[w * h]; b.getPixels(a, 0, w, 0, 0, w, h);
    for (int i = 0; i < passes; i++) { pass(a, t, w, h, r, true); pass(t, a, w, h, r, false); }
    if (vignette) for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
      float dx = (x - w / 2f) / (w / 2f), dy = (y - h / 2f) / (h / 2f), v = Math.max(0, Math.min(1, 1.1f - (float) Math.sqrt(dx * dx + dy * dy)));
      int px = a[y * w + x]; a[y * w + x] = ((int) ((px >>> 24) * v * v) << 24) | (px & 0xFFFFFF);
    }
    b.setPixels(a, 0, w, 0, 0, w, h); return b;
  }
  static Movie compassMovie; static Bitmap compassFrame; static Canvas compassCanvas; static int compassDur = 1450, lastMovieMs = -1;
  static Bitmap compassIcon(Context c) {
    try {
      BitmapFactory.Options o = new BitmapFactory.Options(); o.inScaled = false;
      return BitmapFactory.decodeResource(c.getResources(), com.joshclark.vanillaos.R.drawable.compassplate, o);
    } catch (Throwable t) { return null; }
  }
  static void ensureCompassGif(Context c) {
    if (compassMovie != null || c == null) return;
    try (java.io.InputStream in = c.getResources().openRawResource(com.joshclark.vanillaos.R.raw.compassplate)) {
      Movie m = Movie.decodeStream(in);
      if (m != null && m.width() > 0 && m.height() > 0) {
        compassMovie = m;
        compassDur = m.duration() > 0 ? m.duration() : 1450;
        compassFrame = Bitmap.createBitmap(m.width(), m.height(), Bitmap.Config.ARGB_8888);
        compassCanvas = new Canvas(compassFrame);
        lastMovieMs = -1;
      }
    } catch (Throwable t) {}
  }
  /** Renders the real animated compassplate.gif onto the canvas with crisp pixel-art scaling. */
  static void drawCompass(Context c, Canvas cv, Bitmap fallback, RectF dst, Paint pB, ColorFilter cf, int alpha, long nowMs, boolean reduced) {
    if (alpha <= 0) return;
    ensureCompassGif(c);
    Bitmap src = fallback;
    if (compassMovie != null && compassFrame != null) {
      int t = reduced ? 0 : (int) (nowMs % compassDur);
      if (t != lastMovieMs) {
        lastMovieMs = t;
        compassCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        compassMovie.setTime(t);
        compassMovie.draw(compassCanvas, 0, 0);
      }
      src = compassFrame;
    }
    if (src == null) return;
    boolean prevFilter = pB.isFilterBitmap();
    pB.setFilterBitmap(false); pB.setColorFilter(cf); pB.setAlpha(alpha);
    cv.drawBitmap(src, null, dst, pB);
    pB.setColorFilter(null); pB.setFilterBitmap(prevFilter);
  }
  static int dominantColor(Bitmap b) {
    if (b == null) return 0xFF6366F1;
    try {
      int w = b.getWidth(), h = b.getHeight();
      long sr = 0, sg = 0, sb = 0, cnt = 0;
      float[] hsv = new float[3];
      for (int y = h / 6; y < h * 5 / 6; y += Math.max(1, h / 12)) {
        for (int x = w / 6; x < w * 5 / 6; x += Math.max(1, w / 12)) {
          int px = b.getPixel(x, y);
          if ((px >>> 24) < 160) continue;
          Color.colorToHSV(px, hsv);
          if (hsv[1] > 0.25f && hsv[2] > 0.2f) {
            sr += (px >> 16) & 255; sg += (px >> 8) & 255; sb += px & 255; cnt++;
          }
        }
      }
      if (cnt > 0) return 0xFF000000 | ((int) (sr / cnt) << 16) | ((int) (sg / cnt) << 8) | (int) (sb / cnt);
    } catch (Throwable ignored) {}
    return 0xFF6E8BFF;
  }

  /** Renders 7-segment LCD digits (for the authentic Wii Menu dock clock). */
  static void drawSevenSeg(Canvas c, String s, float cx, float cy, float h, int col, Paint p) {
    final int[] MASK = {0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F};
    float dw = h * 0.54f, gap = h * 0.18f, th = Math.max(3f, h * 0.12f), cw = h * 0.26f;
    float total = 0;
    for (int i = 0; i < s.length(); i++) {
      char ch = s.charAt(i);
      total += (ch == ':' || ch == ' ') ? cw : dw;
      if (i < s.length() - 1) total += gap;
    }
    float x = cx - total / 2f, top = cy - h / 2f, mid = cy, bot = cy + h / 2f, rad = th * 0.45f;
    p.setStyle(Paint.Style.FILL); p.setShader(null); p.setColor(col);
    for (int i = 0; i < s.length(); i++) {
      char ch = s.charAt(i);
      if (ch == ':') {
        c.drawRoundRect(x + cw * .3f, cy - h * .24f, x + cw * .3f + th, cy - h * .24f + th, rad, rad, p);
        c.drawRoundRect(x + cw * .3f, cy + h * .14f, x + cw * .3f + th, cy + h * .14f + th, rad, rad, p);
        x += cw + gap; continue;
      }
      if (ch == ' ') { x += cw + gap; continue; }
      if (ch >= '0' && ch <= '9') {
        int m = MASK[ch - '0'];
        float pad = th * 0.55f;
        if ((m & 1) != 0) c.drawRoundRect(x + pad, top, x + dw - pad, top + th, rad, rad, p); // top
        if ((m & 2) != 0) c.drawRoundRect(x + dw - th, top + pad, x + dw, mid - pad * .4f, rad, rad, p); // TR
        if ((m & 4) != 0) c.drawRoundRect(x + dw - th, mid + pad * .4f, x + dw, bot - pad, rad, rad, p); // BR
        if ((m & 8) != 0) c.drawRoundRect(x + pad, bot - th, x + dw - pad, bot, rad, rad, p); // bottom
        if ((m & 16) != 0) c.drawRoundRect(x, mid + pad * .4f, x + th, bot - pad, rad, rad, p); // BL
        if ((m & 32) != 0) c.drawRoundRect(x, top + pad, x + th, mid - pad * .4f, rad, rad, p); // TL
        if ((m & 64) != 0) c.drawRoundRect(x + pad, mid - th / 2f, x + dw - pad, mid + th / 2f, rad, rad, p); // mid
      }
      x += dw + gap;
    }
  }

  /** Classic Wii Remote pointing hand cursor ("1" badge) for the Wii Menu style. */
  static void drawWiiHand(Canvas c, float tipX, float tipY, float scale, Paint p, Paint pT, Typeface tBold) {
    c.save(); c.translate(tipX, tipY); c.scale(scale, scale); c.rotate(-10f);
    P.reset();
    // Pointing index finger + curled fingers + palm silhouette
    P.moveTo(0, 0);
    P.lineTo(8, 2); P.lineTo(10, 26);
    P.lineTo(18, 24); P.lineTo(22, 30); P.lineTo(29, 27); P.lineTo(34, 34); P.lineTo(39, 32);
    P.lineTo(42, 48); P.quadTo(41, 66, 22, 68); P.lineTo(4, 68); P.quadTo(-10, 66, -12, 50);
    P.lineTo(-18, 38); P.quadTo(-20, 31, -13, 30); P.lineTo(-7, 36); P.lineTo(-7, 6);
    P.quadTo(-6, 0, 0, 0); P.close();
    // Soft drop shadow
    p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(0x40000000);
    c.save(); c.translate(3, 5); c.drawPath(P, p); c.restore();
    // White glove fill + sky-blue subtle shading + crisp black outline
    p.setColor(0xFFFDFEFF); c.drawPath(P, p);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.2f); p.setStrokeJoin(Paint.Join.ROUND);
    p.setColor(0xFF1F2A38); c.drawPath(P, p);
    // Iconic blue "1" indicator on palm
    pT.setTypeface(tBold); pT.setTextSize(26); pT.setTextAlign(Paint.Align.CENTER); pT.setLetterSpacing(0);
    pT.setColor(0xFF28A9F4); c.drawText("1", 14, 57, pT);
    p.setStyle(Paint.Style.FILL);
    c.restore();
  }

  /** Procedural radial zoom-blur + Gaussian soften + smooth circular fade for Carousel icon backdrops. */
  static Bitmap radialBlur(Bitmap src) {
    if (src == null) return null;
    int sz = 160;
    Bitmap pad = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
    Canvas cv = new Canvas(pad);
    Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    // Draw source centered with generous margin so radial rays fade cleanly without hitting edges
    int inner = 84, off = (sz - inner) / 2;
    cv.drawBitmap(src, null, new Rect(off, off, off + inner, off + inner), pt);
    int[] in = new int[sz * sz], out = new int[sz * sz], tmp = new int[sz * sz];
    pad.getPixels(in, 0, sz, 0, 0, sz, sz);
    // 14-tap outward radial zoom blur centered at (sz/2, sz/2)
    float half = sz * 0.5f;
    int taps = 14;
    for (int y = 0; y < sz; y++) {
      for (int x = 0; x < sz; x++) {
        float dx = x - half, dy = y - half;
        float sa = 0, sr = 0, sg = 0, sb = 0, sw = 0;
        for (int k = 0; k < taps; k++) {
          float frac = k / (float) (taps - 1);
          float sc = 1f - frac * 0.42f; // sample inward along radial vector for outward bloom
          int sx = cl(Math.round(half + dx * sc), 0, sz - 1);
          int sy = cl(Math.round(half + dy * sc), 0, sz - 1);
          int px = in[sy * sz + sx];
          float w = 1f - frac * 0.55f;
          float a = (px >>> 24) * w;
          sa += a;
          sr += ((px >> 16) & 255) * a;
          sg += ((px >> 8) & 255) * a;
          sb += (px & 255) * a;
          sw += w;
        }
        int fa = cl(Math.round(sa / sw), 0, 255);
        int fr = sa > 1 ? cl(Math.round(sr / sa), 0, 255) : 0;
        int fg = sa > 1 ? cl(Math.round(sg / sa), 0, 255) : 0;
        int fb = sa > 1 ? cl(Math.round(sb / sa), 0, 255) : 0;
        out[y * sz + x] = (fa << 24) | (fr << 16) | (fg << 8) | fb;
      }
    }
    // 3 gentle softening passes so the radial blur is silky and understated (not noisy or harsh)
    for (int i = 0; i < 3; i++) { pass(out, tmp, sz, sz, 6, true); pass(tmp, out, sz, sz, 6, false); }
    // Smooth circular fade-to-transparent vignette
    for (int y = 0; y < sz; y++) {
      for (int x = 0; x < sz; x++) {
        float nx = (x - half) / half, ny = (y - half) / half;
        float d = (float) Math.sqrt(nx * nx + ny * ny);
        float v = Math.max(0f, Math.min(1f, 1f - d));
        v = v * v * (3f - 2f * v); // smoothstep falloff
        int px = out[y * sz + x];
        out[y * sz + x] = ((int) ((px >>> 24) * v) << 24) | (px & 0xFFFFFF);
      }
    }
    pad.setPixels(out, 0, sz, 0, 0, sz, sz);
    return pad;
  }

  /** Rich tvOS dark atmospheric slate wallpaper (base beneath full-bleed Top Shelf art). */
  static Bitmap tvosWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    p.setShader(new LinearGradient(0, 0, w, h, new int[]{0xFF171C24, 0xFF0E1218, 0xFF0A0D12}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    p.setShader(new RadialGradient(w * .55f, h * .28f, w * .68f, 0x2A3B6FA8, 0x00000000, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    p.setShader(new RadialGradient(w * .20f, h * .82f, w * .52f, 0x1E6A5299, 0x00000000, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  /** Clean deep obsidian dark canvas for Carousel Flat & Carousel 3D (radial icon sits on top). */
  static Bitmap carouselDarkWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFF0A0C12, 0xFF06080D, 0xFF040508}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    p.setShader(new RadialGradient(w * .5f, h * .42f, w * .58f, 0x1EFFFFFF, 0x00000000, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    int n = 96; int[] g = new int[n * n]; Random rnd = new Random(11);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(9) << 24) | 0xFFFFFF;
    p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  /** Classic deep sapphire-teal CrossMediaBar gradient backdrop (animated silk waves draw on top). */
  static Bitmap xmbWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    p.setShader(new LinearGradient(0, 0, w, h, new int[]{0xFF06162E, 0xFF0D3358, 0xFF082240, 0xFF030C1A}, new float[]{0, .38f, .72f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    p.setShader(new RadialGradient(w * .36f, h * .44f, w * .52f, 0x3656CCF2, 0x00000000, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  /** Retro CRT dark emerald-phosphor monitor glass backdrop with subtle scanlines and curved tube vignette. */
  static Bitmap retroWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setShader(new RadialGradient(w * .5f, h * .45f, w * .68f, new int[]{0xFF0C1D18, 0xFF07110E, 0xFF020605}, new float[]{0, .62f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p); p.setShader(null);
    p.setColor(0x1639FF88);
    int step = Math.max(3, Math.round(h / 180f));
    for (int y = 0; y < h; y += step * 2) c.drawRect(0, y, w, y + 1, p);
    p.setColor(0x2A000000);
    for (int y = step; y < h; y += step * 2) c.drawRect(0, y, w, y + 1.5f, p);
    return b;
  }

  /** Nordic Mist warm alabaster-linen daylight backdrop. */
  static Bitmap nordicWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFFF7F4EE, 0xFFEFEAE0, 0xFFE6DFD2}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    p.setShader(new RadialGradient(w * .78f, h * .20f, w * .52f, 0x26D96B43, 0x00D96B43, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    int n = 96; int[] g = new int[n * n]; Random rnd = new Random(29);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(7) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0x5A4A3A);
    p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  /** Deep flowing royal-blue to electric-violet 3D aurora ribbons (matches Carousel Flat & 3D). */
  static Bitmap auroraWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    float sx = w / 1920f, sy = h / 1080f; c.save(); c.scale(sx, sy);
    // Deep midnight base
    p.setShader(new LinearGradient(0, 0, 1920, 1080, new int[]{0xFF040718, 0xFF080E2E, 0xFF0B0A2B, 0xFF030512}, new float[]{0, .42f, .76f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, 1920, 1080, p);
    // Atmospheric blue & violet glows
    p.setShader(new RadialGradient(1540, 180, 920, 0xAA6A2BFF, 0x006A2BFF, Shader.TileMode.CLAMP)); c.drawCircle(1540, 180, 920, p);
    p.setShader(new RadialGradient(680, 420, 860, 0x881A56FF, 0x001A56FF, Shader.TileMode.CLAMP)); c.drawCircle(680, 420, 860, p);
    p.setShader(new RadialGradient(1900, 320, 760, 0xBB8C38FF, 0x008C38FF, Shader.TileMode.CLAMP)); c.drawCircle(1900, 320, 760, p);
    // Sculptural Ribbon 1 (upper sweeping diagonal wave)
    Path w1 = new Path();
    w1.moveTo(-100, 360); w1.cubicTo(420, 180, 980, 620, 1540, -60);
    w1.lineTo(2050, -60); w1.lineTo(2050, 420);
    w1.cubicTo(1480, 320, 920, 860, -100, 620); w1.close();
    p.setShader(new LinearGradient(120, 520, 1780, 120, new int[]{0x20061547, 0xD82155F7, 0xEB5E43FF, 0xFF9F4BFF}, new float[]{0, .35f, .72f, 1}, Shader.TileMode.CLAMP));
    c.drawPath(w1, p);
    // Sculptural Ribbon 2 (hero mid-screen blue silk fold)
    Path w2 = new Path();
    w2.moveTo(-120, 290); w2.cubicTo(360, 220, 760, 580, 1280, 640);
    w2.cubicTo(1560, 670, 1780, 490, 2040, 310); w2.lineTo(2040, 1120); w2.lineTo(-120, 1120); w2.close();
    p.setShader(new LinearGradient(0, 280, 1650, 960, new int[]{0xCC1E4DE8, 0xF02B66FF, 0xB80E2068, 0xEE040614}, new float[]{0, .34f, .64f, 1}, Shader.TileMode.CLAMP));
    c.drawPath(w2, p);
    // Luminous silk rim highlights along fold crests
    Path crest = new Path();
    crest.moveTo(-80, 300); crest.cubicTo(360, 232, 760, 584, 1280, 642); crest.cubicTo(1560, 672, 1780, 494, 2020, 316);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7);
    p.setShader(new LinearGradient(0, 300, 1920, 320, new int[]{0x444B8BFF, 0xBB7FB2FF, 0xEEB78CFF, 0x668A3FFC}, new float[]{0, .38f, .75f, 1}, Shader.TileMode.CLAMP));
    c.drawPath(crest, p);
    p.setStyle(Paint.Style.FILL);
    // Sculptural Ribbon 3 (lower foreground dark fold framing the carousel)
    Path w3 = new Path();
    w3.moveTo(-120, 680); w3.cubicTo(480, 460, 1040, 790, 2040, 540);
    w3.lineTo(2040, 1140); w3.lineTo(-120, 1140); w3.close();
    p.setShader(new LinearGradient(960, 520, 960, 1080, new int[]{0xAA10225E, 0xE6070B22, 0xFF030510}, new float[]{0, .42f, 1}, Shader.TileMode.CLAMP));
    c.drawPath(w3, p);
    // Subtle dark vignette at bottom for carousel legibility
    p.setShader(new LinearGradient(0, 720, 0, 1080, 0x00030510, 0xE802030A, Shader.TileMode.CLAMP));
    c.drawRect(0, 720, 1920, 1080, p);
    c.restore();
    // Fine grain eliminates banding
    int n = 96; int[] g = new int[n * n]; Random rnd = new Random(19);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(10) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0);
    p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  /** Classic Wii Menu off-white horizontal scanline pinstripe backdrop. */
  static Bitmap wiiWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFFEDEDEF, 0xFFE5E6EA, 0xFFDCDDE2}, new float[]{0, .65f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p); p.setShader(null);
    // Subtle horizontal Wii scanlines
    p.setColor(0x28FFFFFF);
    int step = Math.max(2, Math.round(h / 180f));
    for (int y = 0; y < h; y += step * 2) c.drawRect(0, y, w, y + step, p);
    p.setColor(0x149AA2B0);
    for (int y = step; y < h; y += step * 2) c.drawRect(0, y, w, y + step, p);
    // Soft radial brightness bloom in center
    p.setShader(new RadialGradient(w * .5f, h * .38f, w * .58f, 0x45FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  /** OLED Cinema Noir backdrop: obsidian black with warm amber architectural vignette & subtle film grain. */
  static Bitmap noirWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    c.drawColor(0xFF050506);
    p.setShader(new RadialGradient(w * .82f, h * .18f, w * .58f, 0x26F5A623, 0x00F5A623, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    p.setShader(new RadialGradient(w * .16f, h * .88f, w * .45f, 0x18D97706, 0x00D97706, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    int n = 96; int[] g = new int[n * n]; Random rnd = new Random(23);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(12) << 24) | 0xFFFFFF;
    p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  /** Apple TV (tvOS) subtle atmospheric slate-obsidian backdrop behind full-bleed Top Shelf art. */
  static Bitmap appleTvWallpaper(int w, int h) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFF171A22, 0xFF11131A, 0xFF0A0B0F}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    p.setShader(new RadialGradient(w * .5f, h * .28f, w * .65f, 0x22FFFFFF, 0x00000000, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h, p);
    int n = 96; int[] g = new int[n * n]; Random rnd = new Random(37);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(8) << 24) | 0xFFFFFF;
    p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    c.drawRect(0, 0, w, h, p);
    return b;
  }

  // ---------- 60fps Pre-Baked Wii GPU Bitmaps (zero per-frame clipPath/gradient/scanline overhead!) ----------
  static Bitmap wiiDockBmp, wiiEmptyBmp, wiiOrbBmp, wiiPrevBgBmp, wiiPillBmp, wiiSdBmp, wiiArrL, wiiArrR;

  static Bitmap getWiiDockBmp() {
    if (wiiDockBmp != null) return wiiDockBmp;
    int w = 1920, h = 320; // Covers y = 760..1080
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    Path wp = new Path();
    wp.moveTo(0, 10); wp.lineTo(292, 10);
    wp.cubicTo(458, 10, 526, 118, 704, 118); wp.lineTo(1216, 118);
    wp.cubicTo(1394, 118, 1462, 10, 1628, 10); wp.lineTo(1920, 10);
    wp.lineTo(1920, h); wp.lineTo(0, h); wp.close();
    p.setShader(new LinearGradient(0, 10, 0, h, new int[]{0xFFD0D4DB, 0xFFE3E6EC, 0xFFD2D6DD}, new float[]{0, .38f, 1}, Shader.TileMode.CLAMP));
    c.drawPath(wp, p); p.setShader(null);
    c.save(); c.clipPath(wp);
    p.setColor(0x16FFFFFF);
    for (int y = 10; y < h; y += 6) c.drawRect(0, y, w, y + 2, p);
    c.restore();
    Path wave = new Path();
    wave.moveTo(0, 12); wave.lineTo(292, 12);
    wave.cubicTo(458, 12, 526, 120, 704, 120); wave.lineTo(1216, 120);
    wave.cubicTo(1394, 120, 1462, 12, 1628, 12); wave.lineTo(1920, 12);
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(11); p.setColor(0x3C35B8FF); c.drawPath(wave, p);
    p.setStrokeWidth(4.5f); p.setColor(0xFF4AC0FA); c.drawPath(wave, p);
    p.setStyle(Paint.Style.FILL);
    for (float cx : new float[]{190f, 1730f}) {
      p.setColor(0xFFC4C8D0); c.drawCircle(cx, 164, 100, p);
      p.setColor(0xFFE7EAEE); c.drawCircle(cx, 164, 95, p);
    }
    wiiDockBmp = b; return b;
  }

  static Bitmap getWiiOrbBmp() {
    if (wiiOrbBmp != null) return wiiOrbBmp;
    int sz = 180; float cx = sz / 2f, cy = sz / 2f, rad = 84f;
    Bitmap b = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setShader(new LinearGradient(cx, cy - rad, cx, cy + rad, new int[]{0xFFFFFFFF, 0xFFECEFF4, 0xFFD4D9E2, 0xFFF5F8FC}, new float[]{0, .48f, .82f, 1}, Shader.TileMode.CLAMP));
    c.drawCircle(cx, cy, rad, p); p.setShader(null);
    RectF r = new RectF(cx - rad * .66f, cy - rad * .82f, cx + rad * .66f, cy - rad * .08f);
    p.setShader(new LinearGradient(cx, r.top, cx, r.bottom, 0xBBFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    c.drawOval(r, p); p.setShader(null);
    wiiOrbBmp = b; return b;
  }

  static Bitmap getWiiSdBmp() {
    if (wiiSdBmp != null) return wiiSdBmp;
    int w = 84, h = 104;
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    Path sd = new Path();
    float l = 6, t = 6, r = w - 6, bt = h - 6;
    sd.moveTo(l + 18, t); sd.lineTo(r - 6, t); sd.quadTo(r, t, r, t + 6);
    sd.lineTo(r, bt - 6); sd.quadTo(r, bt, r - 6, bt); sd.lineTo(l + 6, bt); sd.quadTo(l, bt, l, bt - 6);
    sd.lineTo(l, t + 18); sd.close();
    p.setColor(0xFF47B9F4); c.drawPath(sd, p);
    p.setColor(0xFFF6FBFF); c.drawRoundRect(new RectF(w / 2f - 24, h / 2f - 16, w / 2f + 24, h / 2f + 32), 6, 6, p);
    icon(c, "search", w / 2f, h / 2f + 8, 28, 0xFF289DE0, p);
    wiiSdBmp = b; return b;
  }

  static Bitmap getWiiArrowBmp(int dir) {
    if (dir < 0 && wiiArrL != null) return wiiArrL;
    if (dir > 0 && wiiArrR != null) return wiiArrR;
    int w = 64, h = 84; float cx = w / 2f, cy = h / 2f;
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    Path ap = new Path();
    ap.moveTo(cx + dir * 24, cy); ap.lineTo(cx - dir * 18, cy - 34);
    ap.lineTo(cx - dir * 8, cy); ap.lineTo(cx - dir * 18, cy + 34); ap.close();
    p.setShader(new LinearGradient(cx, cy - 34, cx, cy + 34, 0xFFC2EFFF, 0xFF28B5FF, Shader.TileMode.CLAMP));
    c.drawPath(ap, p); p.setShader(null);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5f); p.setColor(0xFF147CC2);
    c.drawPath(ap, p);
    if (dir < 0) wiiArrL = b; else wiiArrR = b;
    return b;
  }

  static Bitmap getWiiEmptyBmp(Typeface tBold) {
    if (wiiEmptyBmp != null) return wiiEmptyBmp;
    int w = 376, h = 198; float rad = 24f;
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    RectF r = new RectF(2, 2, w - 2, h - 2);
    Path clip = new Path(); clip.addRoundRect(r, rad, rad, Path.Direction.CW);
    c.save(); c.clipPath(clip);
    p.setColor(0xFFDADCE2); c.drawRect(r, p);
    p.setColor(0x1EFFFFFF);
    for (int y = 0; y < h; y += 6) c.drawRect(0, y, w, y + 2.5f, p);
    p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0x42FFFFFF, 0x08FFFFFF, 0x26929AA8}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(r, p); p.setShader(null);
    Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
    pt.setTypeface(tBold); pt.setTextSize(34); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0x267C8594);
    c.drawText("vanilla", w / 2f, h / 2f + 12, pt);
    c.restore();
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f); p.setColor(0xFFB3BAC5);
    c.drawRoundRect(r, rad, rad, p);
    wiiEmptyBmp = b; return b;
  }

  /** Pre-renders an occupied Wii channel card once so 60fps Fire TV drawing is 1 single drawBitmap call! */
  static Bitmap getWiiChannelCard(Item it, Typeface tBold, Typeface tMed, Typeface tMono) {
    if (it.wiiCard != null) return it.wiiCard;
    int w = 376, h = 198; float rad = 24f;
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    RectF r = new RectF(2, 2, w - 2, h - 2);
    Path clip = new Path(); clip.addRoundRect(r, rad, rad, Path.Direction.CW);
    c.save(); c.clipPath(clip);
    if (it.anim) {
      p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFF0E2023, 0xFF091416, 0xFF103138}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
      c.drawRect(r, p); p.setShader(null);
      pt.setTypeface(tBold); pt.setTextSize(25); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0xFFE6FAFC);
      c.drawText("compassplate", w / 2f, 168, pt);
    } else if (it.banner != null) {
      c.drawBitmap(it.banner, null, r, p);
    } else if (it.kind == 1) {
      p.setShader(new LinearGradient(0, 0, 0, h, 0xFF2B78CC, 0xFF0E3774, Shader.TileMode.CLAMP));
      c.drawRect(r, p); p.setShader(null);
      pt.setTypeface(tBold); pt.setTextSize(40); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0xFFFFFFFF);
      c.drawText(it.label, w / 2f, h / 2f + 4, pt);
      pt.setTypeface(tMono); pt.setTextSize(15); pt.setColor(0xCCBEE4FF);
      c.drawText(it.sub.toUpperCase(Locale.US), w / 2f, h / 2f + 44, pt);
    } else {
      p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFFFFFFFF, 0xFFF5F9FD, 0xFFE0F1FA}, new float[]{0, .64f, 1}, Shader.TileMode.CLAMP));
      c.drawRect(r, p); p.setShader(null);
      if (it.icon != null) c.drawBitmap(it.icon, null, new RectF(w / 2f - 48, 20, w / 2f + 48, 116), p);
      pt.setTypeface(tMed); pt.setTextSize(24); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0xFF344154);
      String lb = it.label;
      while (lb.length() > 1 && pt.measureText(lb) > w - 40) lb = lb.substring(0, lb.length() - 1);
      if (!lb.equals(it.label)) lb = lb.trim() + "…";
      c.drawText(lb, w / 2f, 162, pt);
    }
    p.setShader(new LinearGradient(0, 0, 0, h * .44f, 0x48FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h * .44f, p); p.setShader(null);
    c.restore();
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f); p.setColor(0xFFB3BAC5);
    c.drawRoundRect(r, rad, rad, p);
    it.wiiCard = b; return b;
  }

  static Bitmap getWiiPreviewBgBmp() {
    if (wiiPrevBgBmp != null) return wiiPrevBgBmp;
    int w = 916, h = 506; // Half-res crisp pinstripe bg scaled 2x -> tiny RAM, instant GPU blit!
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setShader(new LinearGradient(0, 0, 0, 373, new int[]{0xFFC5C9D0, 0xFFF2F3F5, 0xFFFFFFFF, 0xFFFFFFFF}, new float[]{0, .34f, .58f, 1}, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, 373, p); p.setShader(null);
    p.setColor(0x18FFFFFF);
    for (int y = 0; y < 204; y += 4) c.drawRect(0, y, w, y + 1.5f, p);
    p.setShader(new LinearGradient(0, 373, 0, h, 0xFFDDDFE3, 0xFFC7CBD2, Shader.TileMode.CLAMP));
    c.drawRect(0, 373, w, h, p); p.setShader(null);
    p.setColor(0x1CFFFFFF);
    for (int y = 373; y < h; y += 4) c.drawRect(0, y, w, y + 1.5f, p);
    p.setColor(0xFF4D535D); c.drawRect(0, 372.5f, w, 374f, p);
    wiiPrevBgBmp = b; return b;
  }

  static Bitmap getWiiPillBmp() {
    if (wiiPillBmp != null) return wiiPillBmp;
    int w = 470, h = 128; float rad = h / 2f;
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(b); Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    RectF r = new RectF(2, 2, w - 2, h - 2);
    p.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFFFFFFFF, 0xFFF3F6FA, 0xFFD9E1EA, 0xFFEEF5FB}, new float[]{0, .45f, .86f, 1}, Shader.TileMode.CLAMP));
    c.drawRoundRect(r, rad, rad, p); p.setShader(null);
    RectF r2 = new RectF(26, 8, w - 26, h / 2f + 4);
    p.setShader(new LinearGradient(0, r2.top, 0, r2.bottom, 0xCCFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    c.drawRoundRect(r2, rad * .6f, rad * .6f, p); p.setShader(null);
    wiiPillBmp = b; return b;
  }

  /** Monochrome wallpaper covering design rect (-40,-40)-(1960,1120). */
  static Bitmap wallpaper(int w, int h, boolean dark, String style) {
    Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG); float k = w / 2000f; c.save(); c.scale(k, k);
    p.setShader(new LinearGradient(0, 0, 0, 1160, dark ? 0xFF0C0C0C : 0xFFF8F8F8, dark ? 0xFF020202 : 0xFFE2E2E2, Shader.TileMode.CLAMP)); c.drawRect(0, 0, 2000, 1160, p);
    if (!"plain".equals(style)) {
      float[][] bl = {{1550, 160, 760, 1}, {260, 1060, 700, 1}, {980, 620, 520, -1}, {1850, 980, 520, -1}};
      for (float[] q : bl) {
        int col = q[3] > 0 ? (dark ? 0x2EFFFFFF : 0xFFFFFFFF) : (dark ? 0x14FFFFFF : 0x16000000);
        p.setShader(new RadialGradient(q[0], q[1], q[2], col, col & 0xFFFFFF, Shader.TileMode.CLAMP)); c.drawCircle(q[0], q[1], q[2], p);
      }
    }
    p.setShader(null);
    if ("grid".equals(style)) { p.setColor(dark ? 0x10FFFFFF : 0x0F000000); p.setStrokeWidth(2); for (int x = 40; x < 2000; x += 120) c.drawLine(x, 0, x, 1160, p); for (int y = 40; y < 1160; y += 120) c.drawLine(0, y, 2000, y, p); }
    logo(c, 1580, 800, 980, dark ? 0x0CFFFFFF : 0x09000000, p);
    c.restore();
    int n = 96; int[] g = new int[n * n]; Random rnd = new Random(7);
    for (int i = 0; i < g.length; i++) g[i] = (rnd.nextInt(dark ? 14 : 10) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0);
    Bitmap nb = Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888);
    p.setShader(new BitmapShader(nb, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)); c.drawRect(0, 0, w, h, p);
    return b;
  }
}
