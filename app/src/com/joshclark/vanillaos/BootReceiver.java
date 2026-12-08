package com.joshclark.vanillaos;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    if (!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || !Prefs.b(c, "ovr", true)) return;
    Sys.enableSvc(c);
    try { c.startActivity(new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("home", true)); } catch (Exception e) {}
  }
}
