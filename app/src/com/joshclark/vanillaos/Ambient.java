package com.joshclark.vanillaos;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.service.dreams.DreamService;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.*;

/** vanillaOS screen saver: drifting monochrome light, a huge clock, slow burn-in-safe motion. Replaces Fire TV's ad-carrying ambient mode. */
public class Ambient extends DreamService {
  @Override public void onAttachedToWindow() { super.onAttachedToWindow(); setInteractive(false); setFullscreen(true); setContentView(new V(this)); }
  static final class V extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG), t = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    final RadialGradient g = new RadialGradient(0, 0, 1, 0x38FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP); final Matrix m = new Matrix();
    final long t0 = SystemClock.uptimeMillis(); final boolean h24; final Typeface bold = Gfx.font(800);
    V(Context c) { super(c); h24 = Prefs.b(c, "h24", true); }
    @Override protected void onDraw(Canvas c) {
      float s = getWidth() / 1920f, T = (SystemClock.uptimeMillis() - t0) / 1000f; c.drawColor(0xFF000000); c.save(); c.scale(s, s);
      float[][] bl = {{.050f, 900}, {.034f, 700}, {.027f, 560}};
      for (int i = 0; i < bl.length; i++) {
        float x = 960 + (float) Math.sin(T * bl[i][0] + i * 2.1) * 700, y = 540 + (float) Math.cos(T * bl[i][0] * .8 + i * 1.3) * 340, r = bl[i][1];
        m.setScale(r, r); m.postTranslate(x, y); g.setLocalMatrix(m); p.setShader(g); c.drawCircle(x, y, r, p);
      }
      p.setShader(null);
      float dx = (float) Math.sin(T / 53) * 300, dy = (float) Math.cos(T / 71) * 170; Date d = new Date();
      t.setTextAlign(Paint.Align.CENTER); t.setColor(0xF0FFFFFF); t.setTypeface(bold); t.setTextSize(220); t.setLetterSpacing(-.045f);
      c.drawText(new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.getDefault()).format(d), 960 + dx, 560 + dy, t);
      t.setTypeface(Typeface.MONOSPACE); t.setTextSize(22); t.setLetterSpacing(.3f); t.setColor(0x8CFFFFFF);
      c.drawText(new SimpleDateFormat("EEEE d MMMM", Locale.getDefault()).format(d).toUpperCase(Locale.getDefault()), 960 + dx, 636 + dy, t);
      Gfx.logo(c, 960 + dx, 742 + dy, 52, 0x59FFFFFF, p);
      c.restore(); postInvalidateDelayed(40);
    }
  }
}
