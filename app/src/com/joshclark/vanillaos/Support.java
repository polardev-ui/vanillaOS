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
  int kind; String id, label, sub = "", pkg, inputId; ComponentName cn; boolean tv, passthrough;
  Bitmap banner, icon, blur, big; BitmapShader shader, bigSh; int inState = -1, cat = -1; boolean sys;
}

final class Prefs {
  static SharedPreferences p(Context c) { return c.getSharedPreferences("vanilla", Context.MODE_PRIVATE); }
  static boolean b(Context c, String k, boolean d) { return p(c).getBoolean(k, d); }
  static void put(Context c, String k, boolean v) { p(c).edit().putBoolean(k, v).apply(); }
  static String s(Context c, String k, String d) { return p(c).getString(k, d); }
  static void put(Context c, String k, String v) { p(c).edit().putString(k, v).apply(); }
  static ArrayList<String> list(Context c, String k) { ArrayList<String> r = new ArrayList<>(); for (String x : s(c, k, "").split(",")) if (x.length() > 0) r.add(x); return r; }
  static void putList(Context c, String k, List<String> l) { put(c, k, TextUtils.join(",", l)); }
}

final class Sys {
  static final String[] STOCK = {"com.amazon.tv.launcher", "com.amazon.firehomestarter"};
  static final String SVC = "com.joshclark.vanillaos/com.joshclark.vanillaos.HomeService";
  static final String[] OTA = {"com.amazon.device.software.ota", "com.amazon.device.software.ota.override", "com.amazon.tv.forcedotaupdater.v2"};
  static final String[] ALEXA = {"com.amazon.vizzini", "com.amazon.alexa.externalmediaplayer.fireos", "com.amazon.tv.alexanotifications", "com.amazon.hedwig", "com.amazon.tcomm"};
  static final String[] METRICS = {"com.amazon.client.metrics", "com.amazon.client.metrics.api", "com.amazon.device.crashmanager", "com.amazon.dp.logger", "com.amazon.logan", "com.amazon.wirelessmetrics.service"};
  static final String[][] DNS = {{"Off", ""}, {"AdGuard", "dns.adguard-dns.com"}, {"Mullvad", "adblock.dns.mullvad.net"}};
  static final String[] FAVS = {"com.netflix.ninja", "com.amazon.firetv.youtube", "com.google.android.youtube.tv", "com.amazon.amazonvideo.livingroom", "com.disney.disneyplus", "com.wbd.stream", "com.hulu.plus", "com.apple.atve.amazon.appletv", "com.plexapp.android", "com.spotify.tv.android", "org.xbmc.kodi"};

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
  static String dnsName(Context c) { String h = dnsHost(c); for (String[] d : DNS) if (d[1].equals(h)) return d[0]; return h; }
  static boolean setDns(Context c, String host) {
    try { ContentResolver r = c.getContentResolver();
      if (host.length() == 0) Settings.Global.putString(r, "private_dns_mode", "off");
      else { Settings.Global.putString(r, "private_dns_specifier", host); Settings.Global.putString(r, "private_dns_mode", "hostname"); }
      return true; } catch (Exception e) { return false; }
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
    PackageManager pm = c.getPackageManager(); Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
    if (i == null) i = pm.getLaunchIntentForPackage(pkg);
    return i != null && start(c, i);
  }
  static boolean stockHome(Context c) {
    HomeService.bypass(45000);
    for (String p : STOCK) { Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(p); if (start(c, i)) return true; }
    return openPkg(c, STOCK[0]);
  }
  static String label(PackageManager pm, String p) { try { return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(p, 0))); } catch (Exception e) { return p; } }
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
  static ArrayList<Item> apps(Context ctx) {
    PackageManager pm = ctx.getPackageManager(); LinkedHashMap<String, Item> m = new LinkedHashMap<>();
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
          else it.icon = bmp(ri.loadIcon(pm), 144, 144);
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
