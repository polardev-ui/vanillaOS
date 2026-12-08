package com.joshclark.vanillaos;
import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.media.tv.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.widget.FrameLayout;
import java.util.Locale;

/** vanillaOS input player: HDMI / AV full-screen via the TV Input Framework, with a liquid-glass input badge. */
public class InputActivity extends Activity {
  TvView tv; Hud hud; String id;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    FrameLayout root = new FrameLayout(this); root.setBackgroundColor(Color.BLACK);
    tv = new TvView(this); root.addView(tv, new FrameLayout.LayoutParams(-1, -1));
    hud = new Hud(); root.addView(hud, new FrameLayout.LayoutParams(-1, -1)); setContentView(root);
    tv.setCallback(new TvView.TvInputCallback() {
      @Override public void onConnectionFailed(String i) { Log.w("vanillaOS", "input connection failed " + i); hud.signal(2); }
      @Override public void onVideoAvailable(String i) { Log.i("vanillaOS", "input video available " + i); hud.signal(1); }
      @Override public void onVideoUnavailable(String i, int reason) { Log.i("vanillaOS", "input video unavailable " + i + " reason " + reason); hud.signal(reason == TvInputManager.VIDEO_UNAVAILABLE_REASON_TUNING || reason == TvInputManager.VIDEO_UNAVAILABLE_REASON_BUFFERING ? 0 : 2); }
    });
    tune(getIntent());
  }
  @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); tune(i); }
  void tune(Intent i) {
    id = i.getStringExtra("input"); if (id == null) { finish(); return; }
    if (i.getBooleanExtra("preview", false)) { hud.show(i.getStringExtra("label"), i.getStringExtra("sub")); hud.signal(i.getIntExtra("sig", 1)); return; }
    Uri u = i.getBooleanExtra("passthrough", true) ? TvContract.buildChannelUriForPassthroughInput(id) : TvContract.buildChannelsUriForInput(id);
    Log.i("vanillaOS", "tuning " + id + " -> " + u); tv.tune(id, u);
    String l = i.getStringExtra("label"), s = i.getStringExtra("sub"); hud.show(l == null ? "Input" : l, s == null ? "" : s); hud.signal(0); Sfx.play(Sfx.SELECT, .6f);
  }
  @Override protected void onStop() { super.onStop(); tv.reset(); finish(); }
  @Override public boolean dispatchKeyEvent(KeyEvent e) {
    int k = e.getKeyCode(); boolean up = e.getAction() == KeyEvent.ACTION_UP;
    if (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE) { if (up) finish(); return true; }
    if (k == KeyEvent.KEYCODE_MENU) { if (up) { HomeService s = HomeService.inst; if (s != null) s.showPanel(Panel.INPUTS); else hud.reshow(); } return true; }
    if (k == KeyEvent.KEYCODE_INFO) { if (up) hud.reshow(); return true; }
    return tv.dispatchKeyEvent(e) || super.dispatchKeyEvent(e);
  }

  /** Liquid-glass input badge: morphs out of a droplet at the top of the screen; a centred card explains "No signal". */
  final class Hud extends View {
    String title = "", sub = ""; int sig; long last; final Spring a = new Spring(0, 190, 17, .002f), ns = new Spring(0, 120, 20, .002f);
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG); final RectF r = new RectF(); final Path port = new Path(); final Matrix m = new Matrix();
    final LinearGradient sheen = new LinearGradient(0, 0, 0, 1, new int[]{0x38FFFFFF, 0x00FFFFFF}, new float[]{0, .6f}, Shader.TileMode.CLAMP),
      rim = new LinearGradient(0, 0, 1, 1, new int[]{0xE6FFFFFF, 0x14FFFFFF, 0x73FFFFFF}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP);
    final Typeface bold = Gfx.font(800), med = Gfx.font(500);
    final Runnable off = new Runnable() { public void run() { if (sig != 2) { a.set(0); invalidate(); } } };
    Hud() { super(InputActivity.this); }
    void show(String ttl, String s) { title = ttl; sub = s; a.set(1); removeCallbacks(off); postDelayed(off, 3400); invalidate(); }
    void reshow() { a.set(1); removeCallbacks(off); postDelayed(off, 3400); invalidate(); }
    void signal(int s) { sig = s; ns.set(s == 2 ? 1 : 0); removeCallbacks(off); if (s == 2) a.set(1); else postDelayed(off, s == 1 ? 2600 : 6000); invalidate(); }
    String status() { return sig == 2 ? "NO SIGNAL" : sig == 0 ? "CONNECTING" : sub.isEmpty() || sub.startsWith("Nothing") || sub.startsWith("Standby") ? "LIVE" : sub.toUpperCase(Locale.US); }
    int w(int al, int rgb) { return (Math.max(0, Math.min(255, al)) << 24) | rgb; }
    void unit(Shader sh) { m.setScale(r.width(), r.height()); m.postTranslate(r.left, r.top); sh.setLocalMatrix(m); }
    @Override protected void onDraw(Canvas c) {
      long now = SystemClock.uptimeMillis(); float dt = last == 0 ? .016f : Math.min(.05f, (now - last) / 1000f); last = now;
      boolean an = a.step(dt) | ns.step(dt); float v = Math.max(0, Math.min(1.1f, a.x)), al = Math.min(1, v), sc = getWidth() / 1920f;
      c.save(); c.scale(sc, sc);
      float nv = Math.max(0, Math.min(1, ns.x));
      if (nv > .01f) { // centred "No signal" card
        t.setTextAlign(Paint.Align.CENTER); t.setTypeface(bold); t.setTextSize(132); t.setLetterSpacing(-.04f); t.setColor(w((int) (235 * nv), 0xFFFFFF)); c.drawText(title, 960, 560 + (1 - nv) * 24, t);
        t.setTypeface(Typeface.MONOSPACE); t.setTextSize(20); t.setLetterSpacing(.4f); t.setColor(w((int) (160 * nv), 0xFFFFFF)); c.drawText("NO SIGNAL", 960, 626, t);
        t.setTypeface(med); t.setTextSize(24); t.setLetterSpacing(0); t.setColor(w((int) (110 * nv), 0xFFFFFF)); c.drawText("Turn on the device connected to this port   ·   Back for Home   ·   Menu for inputs", 960, 700, t);
      }
      if (al > .01f) {
        t.setTextAlign(Paint.Align.LEFT); t.setTypeface(bold); t.setTextSize(36); t.setLetterSpacing(-.02f); float tw = t.measureText(title);
        t.setTypeface(Typeface.MONOSPACE); t.setTextSize(15); t.setLetterSpacing(.22f); float sw = t.measureText(status());
        float full = Math.max(tw, sw) + 208, e = 1 - (float) Math.pow(1 - Math.min(1, v), 3), wdt = 100 + (full - 100) * e, top = 42 - (1 - al) * 70;
        r.set(960 - wdt / 2, top, 960 + wdt / 2, top + 100); float rad = 50;
        if (Build.VERSION.SDK_INT >= 28) p.setShadowLayer(44, 0, 18, w((int) (140 * al), 0)); p.setColor(w((int) (228 * al), 0x121212)); c.drawRoundRect(r, rad, rad, p); p.clearShadowLayer();
        unit(sheen); p.setShader(sheen); p.setAlpha((int) (255 * al)); c.drawRoundRect(r, rad, rad, p);
        unit(rim); p.setShader(rim); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setAlpha((int) (170 * al)); c.drawRoundRect(r, rad, rad, p); p.setStyle(Paint.Style.FILL); p.setShader(null);
        float bx = r.left + 50, by = r.centerY(); p.setColor(w((int) (250 * al), 0xF4F4F4)); c.drawCircle(bx, by, 33, p);
        port.reset(); port.moveTo(bx - 17, by - 8); port.lineTo(bx + 17, by - 8); port.lineTo(bx + 17, by + 1); port.lineTo(bx + 10, by + 8); port.lineTo(bx - 10, by + 8); port.lineTo(bx - 17, by + 1); port.close();
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.5f); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(w((int) (255 * al), 0x0A0A0A)); c.drawPath(port, p);
        p.setStrokeWidth(2.5f); c.drawLine(bx - 9, by - 1, bx + 9, by - 1, p); p.setStyle(Paint.Style.FILL);
        float ta = Math.max(0, Math.min(1, (v - .55f) / .45f));
        c.save(); c.clipRect(r);
        t.setTypeface(bold); t.setTextSize(36); t.setLetterSpacing(-.02f); t.setColor(w((int) (255 * ta), 0xFFFFFF)); c.drawText(title, bx + 54, by + 4, t);
        t.setTypeface(Typeface.MONOSPACE); t.setTextSize(15); t.setLetterSpacing(.22f); t.setColor(w((int) (150 * ta), 0xFFFFFF)); c.drawText(status(), bx + 56, by + 29, t);
        float dx = r.right - 44; float pulse = sig == 0 ? .5f + .5f * (float) Math.sin(now / 160.0) : 1;
        if (sig == 2) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5f); p.setColor(w((int) (200 * ta), 0xFFFFFF)); c.drawCircle(dx, by, 7, p); p.setStyle(Paint.Style.FILL); }
        else { p.setColor(w((int) (255 * ta * pulse), 0xFFFFFF)); c.drawCircle(dx, by, sig == 1 ? 7 : 6, p); }
        c.restore();
      }
      c.restore();
      if (an || (sig == 0 && al > .01f)) postInvalidateOnAnimation(); else last = 0;
    }
  }
}
