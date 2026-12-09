package com.joshclark.vanillaos;
import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.view.*;
public class MainActivity extends Activity {
  VanillaView v;
  final BroadcastReceiver pkgRx = new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) { v.reloadSoon(); } };
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
    v = new VanillaView(this);
    setContentView(v);
    v.setFocusable(true); v.setFocusableInTouchMode(true); v.requestFocus();
    IntentFilter f = new IntentFilter();
    f.addAction(Intent.ACTION_PACKAGE_ADDED); f.addAction(Intent.ACTION_PACKAGE_REMOVED);
    f.addAction(Intent.ACTION_PACKAGE_CHANGED); f.addAction(Intent.ACTION_PACKAGE_REPLACED);
    f.addDataScheme("package");
    registerReceiver(pkgRx, f);
    Sys.enableSvc(this);
    handle(getIntent());
  }
  @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); handle(i); }
  void handle(Intent i) {
    if (i == null) return;
    String o = i.getStringExtra("open");
    if ("onboarding".equals(o)) { if (v.onboarding != null) v.onboarding.start(); return; }
    v.goHome();
    if ("cc".equals(o)) v.openCC(); else if ("settings".equals(o)) v.openSettings(); else if (o != null && o.startsWith("page:")) v.openPage(o.substring(5));
    else if (o != null && o.startsWith("search:")) v.openSearch(o.substring(7));
    else if ("tab:apps".equals(o)) v.openApps();
    else if (o != null && o.startsWith("inputpreview:")) startActivity(new Intent(this, InputActivity.class).putExtra("input", "preview").putExtra("label", "HDMI 1").putExtra("sub", "Connected · Apple TV").putExtra("preview", true).putExtra("sig", Integer.parseInt(o.substring(13))));
    else if (o != null && o.startsWith("voicefile:") && HomeService.inst != null) HomeService.inst.testFile(o.substring(10));
  }
  @Override protected void onResume() { super.onResume(); v.resumed(); }
  @Override protected void onPause() { v.paused(); super.onPause(); }
  @Override protected void onDestroy() { Sfx.syncBgm(this, false); try { unregisterReceiver(pkgRx); } catch (Exception e) {} super.onDestroy(); }
  @Override public boolean onKeyDown(int k, KeyEvent e) { return v.key(k, e) || super.onKeyDown(k, e); }
  @Override public void onBackPressed() { v.key(KeyEvent.KEYCODE_BACK, null); }
}
