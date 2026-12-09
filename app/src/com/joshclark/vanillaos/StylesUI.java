package com.joshclark.vanillaos;

import android.graphics.*;
import android.os.Build;
import android.os.SystemClock;
import java.text.SimpleDateFormat;
import java.util.*;

/** High-craft renderers for all specialized styles:
 *  Wii Menu (1:1 remake), Carousel Flat, Carousel 3D, Cinema Noir, PS XMB, Retro CRT, Nordic Mist,
 *  plus live miniature preview cards inside Settings -> Style. */
final class StylesUI {
  static final RectF R = new RectF(), R2 = new RectF();
  static final Path P = new Path();
  static final Matrix M = new Matrix();
  static final Camera CAM = new Camera();

  // =========================================================================
  // 1. WII MENU — 60 FPS FIRE TV OPTIMIZED 1:1 REMAKE (Pre-baked GPU Caches!)
  // =========================================================================

  static final float WII_GX0 = 154f, WII_GY0 = 72f, WII_CW = 376f, WII_CH = 198f, WII_GAPX = 34f, WII_GAPY = 26f;
  static final float WII_PAGE_STRIDE = 1666f;
  static Bitmap wiiDockBmp, wiiEmptyBmp, wiiOrbBmp, wiiSdBmp, wiiPillBmp, wiiPrevBgBmp;
  static long lastClkTick = -1;
  static boolean lastClk24;
  static String cachedWiiTime = "12:00", cachedWiiAmPm = "", cachedWiiDate = "Mon 1/1", cachedTvTime = "12:00";

  static void refreshClockCache(long now, boolean h24) {
    long t = now / 650L;
    if (t == lastClkTick && h24 == lastClk24) return;
    lastClkTick = t; lastClk24 = h24;
    Date d = new Date();
    boolean blink = (t % 2L) == 0L;
    cachedWiiTime = new SimpleDateFormat(h24 ? (blink ? "HH:mm" : "HH mm") : (blink ? "h:mm" : "h mm"), Locale.getDefault()).format(d);
    cachedWiiAmPm = h24 ? "" : new SimpleDateFormat("a", Locale.US).format(d).toUpperCase(Locale.US);
    cachedWiiDate = new SimpleDateFormat("EEE M/d", Locale.getDefault()).format(d);
    cachedTvTime = new SimpleDateFormat(h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
  }

  static void wiiSlotRect(int col, int row, float pageOffsetX, RectF out) {
    float x = WII_GX0 + col * (WII_CW + WII_GAPX) + pageOffsetX;
    float y = WII_GY0 + row * (WII_CH + WII_GAPY);
    out.set(x, y, x + WII_CW, y + WII_CH);
  }

  /** Pre-bakes all static Wii gradients, pinstripes, bezels, and waves ONCE -> 1-drawBitmap 60fps on Fire TV! */
  static void ensureWiiCaches(VanillaView v) {
    if (wiiDockBmp != null) return;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);

    // 1. Wavy bottom dock (1920 x 320, drawn at y = 760)
    wiiDockBmp = Bitmap.createBitmap(1920, 320, Bitmap.Config.ARGB_8888);
    Canvas dc = new Canvas(wiiDockBmp);
    Path dp = new Path();
    dp.moveTo(0, 10); dp.lineTo(292, 10);
    dp.cubicTo(458, 10, 526, 118, 704, 118);
    dp.lineTo(1216, 118);
    dp.cubicTo(1394, 118, 1462, 10, 1628, 10);
    dp.lineTo(1920, 10); dp.lineTo(1920, 320); dp.lineTo(0, 320); dp.close();
    p.setShader(new LinearGradient(0, 10, 0, 320, new int[]{0xFFD1D5DC, 0xFFE3E6EC, 0xFFD2D6DD}, new float[]{0, .38f, 1}, Shader.TileMode.CLAMP));
    dc.drawPath(dp, p); p.setShader(null);
    dc.save(); dc.clipPath(dp);
    p.setColor(0x16FFFFFF);
    for (int y = 10; y < 320; y += 6) dc.drawRect(0, y, 1920, y + 2, p);
    dc.restore();
    // Recessed circular orb grooves baked into dock
    for (float ox : new float[]{190f, 1730f}) {
      p.setColor(0xFFC4C8D0); dc.drawCircle(ox, 164, 100, p);
      p.setColor(0xFFE7EAEE); dc.drawCircle(ox, 164, 95, p);
    }
    Path wv = new Path();
    wv.moveTo(0, 12); wv.lineTo(292, 12);
    wv.cubicTo(458, 12, 526, 120, 704, 120);
    wv.lineTo(1216, 120);
    wv.cubicTo(1394, 120, 1462, 12, 1628, 12); wv.lineTo(1920, 12);
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(11); p.setColor(0x3C35B8FF); dc.drawPath(wv, p);
    p.setStrokeWidth(4.5f); p.setColor(0xFF4AC0FA); dc.drawPath(wv, p);
    p.setStyle(Paint.Style.FILL);

    // 2. Empty Wii channel slot (376 x 198)
    wiiEmptyBmp = Bitmap.createBitmap(376, 198, Bitmap.Config.ARGB_8888);
    Canvas ec = new Canvas(wiiEmptyBmp);
    RectF er = new RectF(1.5f, 1.5f, 374.5f, 196.5f);
    p.setColor(0xFFDADCE2); ec.drawRoundRect(er, 24, 24, p);
    Path ep = new Path(); ep.addRoundRect(er, 24, 24, Path.Direction.CW);
    ec.save(); ec.clipPath(ep);
    p.setColor(0x1CFFFFFF); for (int y = 0; y < 198; y += 6) ec.drawRect(0, y, 376, y + 2.5f, p);
    p.setAlpha(255);
    p.setShader(new LinearGradient(0, 0, 0, 198, new int[]{0x42FFFFFF, 0x08FFFFFF, 0x26929AA8}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP));
    ec.drawRect(er, p); p.setShader(null);
    pt.setTypeface(v.tBold); pt.setTextSize(34); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0x287C8594);
    ec.drawText("vanilla", 188, 111, pt);
    ec.restore();
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f); p.setColor(0xFFB3BAC5); ec.drawRoundRect(er, 24, 24, p); p.setStyle(Paint.Style.FILL);

    // 3. Glossy Wii orb sphere (184 x 184)
    wiiOrbBmp = Bitmap.createBitmap(184, 184, Bitmap.Config.ARGB_8888);
    Canvas oc = new Canvas(wiiOrbBmp);
    p.setShader(new LinearGradient(92, 8, 92, 176, new int[]{0xFFFFFFFF, 0xFFECEFF4, 0xFFD4D9E2, 0xFFF5F8FC}, new float[]{0, .48f, .82f, 1}, Shader.TileMode.CLAMP));
    oc.drawCircle(92, 92, 84, p); p.setShader(null);
    p.setShader(new LinearGradient(92, 22, 92, 86, 0xBBFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    oc.drawOval(new RectF(36, 22, 148, 86), p); p.setShader(null);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.5f); p.setColor(0xFF66C7F7); oc.drawCircle(92, 92, 84, p); p.setStyle(Paint.Style.FILL);

    // 4. Clipped-corner blue Wii SD Card button (84 x 102)
    wiiSdBmp = Bitmap.createBitmap(84, 102, Bitmap.Config.ARGB_8888);
    Canvas sc = new Canvas(wiiSdBmp);
    Path sd = new Path();
    sd.moveTo(24, 5); sd.lineTo(73, 5); sd.quadTo(79, 5, 79, 11); sd.lineTo(79, 91); sd.quadTo(79, 97, 73, 97);
    sd.lineTo(11, 97); sd.quadTo(5, 97, 5, 91); sd.lineTo(5, 24); sd.close();
    p.setColor(0xFF47B9F4); sc.drawPath(sd, p);
    p.setColor(0xFFF6FBFF); sc.drawRoundRect(new RectF(18, 35, 66, 83), 6, 6, p);
    Gfx.icon(sc, "search", 42, 59, 28, 0xFF289DE0, p);

    // 5. Glossy Wii preview pill button (470 x 128)
    wiiPillBmp = Bitmap.createBitmap(470, 128, Bitmap.Config.ARGB_8888);
    Canvas pc = new Canvas(wiiPillBmp);
    RectF pr = new RectF(4, 4, 466, 124);
    p.setShader(new LinearGradient(235, 4, 235, 124, new int[]{0xFFFFFFFF, 0xFFF3F6FA, 0xFFD9E1EA, 0xFFEEF5FB}, new float[]{0, .45f, .86f, 1}, Shader.TileMode.CLAMP));
    pc.drawRoundRect(pr, 60, 60, p); p.setShader(null);
    p.setShader(new LinearGradient(235, 12, 235, 68, 0xCCFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    pc.drawRoundRect(new RectF(30, 12, 440, 68), 36, 36, p); p.setShader(null);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.2f); p.setColor(0xFF69C6F5); pc.drawRoundRect(pr, 60, 60, p); p.setStyle(Paint.Style.FILL);

    // 6. Preview modal backdrop (916 x 506 = half-res 2x scaled cleanly in 1 drawBitmap!)
    wiiPrevBgBmp = Bitmap.createBitmap(916, 506, Bitmap.Config.ARGB_8888);
    Canvas bc = new Canvas(wiiPrevBgBmp);
    p.setShader(new LinearGradient(0, 0, 0, 373, new int[]{0xFFC5C9D0, 0xFFF2F3F5, 0xFFFFFFFF, 0xFFFFFFFF}, new float[]{0, .34f, .58f, 1}, Shader.TileMode.CLAMP));
    bc.drawRect(0, 0, 916, 373, p); p.setShader(null);
    p.setColor(0x18FFFFFF); for (int y = 0; y < 205; y += 4) bc.drawRect(0, y, 916, y + 1.5f, p);
    p.setAlpha(255);
    p.setShader(new LinearGradient(0, 373, 0, 506, 0xFFDDDFE3, 0xFFC7CBD2, Shader.TileMode.CLAMP));
    bc.drawRect(0, 373, 916, 506, p); p.setShader(null);
    p.setColor(0x1CFFFFFF); for (int y = 373; y < 506; y += 4) bc.drawRect(0, y, 916, y + 1.5f, p);
    p.setColor(0xFF4D535D); bc.drawRect(0, 372, 916, 374, p);
  }

  /** Pre-bakes an individual app's rounded glossy Wii channel card ONCE -> 1-drawBitmap 60fps! */
  static Bitmap getWiiCard(VanillaView v, Item it) {
    if (it.wiiCard != null) return it.wiiCard;
    Bitmap b = Bitmap.createBitmap(376, 198, Bitmap.Config.ARGB_8888);
    Canvas cc = new Canvas(b);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    RectF r = new RectF(1.5f, 1.5f, 374.5f, 196.5f);
    Path clip = new Path(); clip.addRoundRect(r, 24, 24, Path.Direction.CW);
    cc.save(); cc.clipPath(clip);
    if (it.anim) {
      p.setShader(new LinearGradient(0, 0, 0, 198, new int[]{0xFF0E2023, 0xFF091416, 0xFF103138}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
      cc.drawRect(r, p); p.setShader(null);
      pt.setTypeface(v.tBold); pt.setTextSize(25); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0xFFE6FAFC);
      cc.drawText("compassplate", 188, 168, pt);
    } else if (it.banner != null) {
      cc.drawBitmap(it.banner, null, r, p);
    } else if (it.kind == 1) {
      p.setShader(new LinearGradient(0, 0, 0, 198, 0xFF2B78CC, 0xFF0E3774, Shader.TileMode.CLAMP));
      cc.drawRect(r, p); p.setShader(null);
      pt.setTypeface(v.tBold); pt.setTextSize(40); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0xFFFFFFFF);
      cc.drawText(v.fit(it.label, 336, 40, v.tBold, -.02f), 188, 103, pt);
      pt.setTypeface(v.tMono); pt.setTextSize(15); pt.setColor(0xCCBEE4FF);
      cc.drawText(it.sub.toUpperCase(Locale.US), 188, 143, pt);
    } else {
      p.setShader(new LinearGradient(0, 0, 0, 198, new int[]{0xFFFFFFFF, 0xFFF5F9FD, 0xFFE0F1FA}, new float[]{0, .64f, 1}, Shader.TileMode.CLAMP));
      cc.drawRect(r, p); p.setShader(null);
      if (it.icon != null) cc.drawBitmap(it.icon, null, new RectF(140, 20, 236, 116), p);
      pt.setTypeface(v.tMed); pt.setTextSize(24); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0xFF344154);
      cc.drawText(v.fit(it.label, 340, 24, v.tMed, 0), 188, 162, pt);
    }
    // Glossy Frutiger Aero top highlight baked into card
    p.setShader(new LinearGradient(0, 0, 0, 88, 0x48FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    cc.drawRect(0, 0, 376, 88, p); p.setShader(null);
    cc.restore();
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f); p.setColor(0xFFB3BAC5);
    cc.drawRoundRect(r, 24, 24, p);
    it.wiiCard = b;
    return b;
  }

  static void drawWiiHome(VanillaView v, Canvas c) {
    ensureWiiCaches(v);
    ArrayList<Item> list = v.wiiItems();
    int totalPages = Math.max(1, (list.size() + 11) / 12);
    long now = SystemClock.uptimeMillis();
    float pulse = 0.52f + 0.48f * (float) Math.sin(now / 260.0);

    // 4x3 Channel Grid — ZERO per-frame allocations, ZERO clipPath! Runs at locked 60fps on Fire TV!
    int minPg = Math.max(0, (int) Math.floor(v.wiiPageX.x) - 1);
    int maxPg = Math.min(totalPages, (int) Math.ceil(v.wiiPageX.x) + 1);
    for (int pg = minPg; pg <= maxPg; pg++) {
      float ox = (pg - v.wiiPageX.x) * WII_PAGE_STRIDE;
      if (ox > 1860f || ox < -1860f) continue;
      for (int row = 0; row < 3; row++) {
        for (int col = 0; col < 4; col++) {
          float x = WII_GX0 + col * (WII_CW + WII_GAPX) + ox;
          if (x > 1930f || x + WII_CW < -10f) continue;
          int slot = pg * 12 + row * 4 + col;
          Item it = slot < list.size() ? list.get(slot) : null;
          boolean foc = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 0 && pg == v.wiiPage && row == v.wiiRow && col == v.wiiCol;
          float y = WII_GY0 + row * (WII_CH + WII_GAPY);
          drawWiiChannelFast(v, c, slot, it, x, y, foc, pulse, now);
        }
      }
    }

    if (v.wiiPage > 0) drawWiiArrow(c, 64, 384, -1, 0xFF28B5FF, v.pF);
    if (v.wiiPage < totalPages - 1) drawWiiArrow(c, 1856, 384, 1, 0xFF28B5FF, v.pF);

    // Floating crisp white channel label bubble
    if (v.wiiZone == 0 && v.wiiPrev == null && v.overlay == 0) {
      int idx = v.wiiPage * 12 + v.wiiRow * 4 + v.wiiCol;
      if (idx < list.size()) {
        Item fi = list.get(idx);
        float fx = WII_GX0 + v.wiiCol * (WII_CW + WII_GAPX) + WII_CW / 2f;
        float fy = WII_GY0 + v.wiiRow * (WII_CH + WII_GAPY) + (v.wiiRow == 2 ? -24 : WII_CH + 14);
        String lab = v.fit(fi.label, 380, 25, v.tMed, 0);
        v.pT.setTypeface(v.tMed); v.pT.setTextSize(25); v.pT.setLetterSpacing(0);
        float tw = v.pT.measureText(lab) + 46;
        float bx = Math.max(120, Math.min(1800 - tw, fx - tw / 2f));
        R.set(bx, fy - 23, bx + tw, fy + 23);
        v.pF.setColor(0x28000000); R2.set(R.left, R.top + 4, R.right, R.bottom + 4); c.drawRoundRect(R2, 23, 23, v.pF);
        v.pF.setColor(0xFCFFFFFF); c.drawRoundRect(R, 23, 23, v.pF);
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.2f); v.pF.setColor(0xFF7FD1FA);
        c.drawRoundRect(R, 23, 23, v.pF); v.pF.setStyle(Paint.Style.FILL);
        v.text(c, lab, R.centerX(), R.centerY() + 8, 25, v.tMed, 0xFF39414D, 1, 0);
      }
    }

    // 1-drawBitmap Pre-baked Wavy Bottom Wii Dock!
    drawWiiDockFast(v, c, now, pulse);

    // Wii Hand Pointer ("1") with natural velocity wrist tilt
    if (v.overlay == 0 && v.wiiPrev == null && v.wiiPrevP.x < .02f) {
      float tiltDeg = Math.max(-14f, Math.min(14f, v.wiiHandX.v * 0.012f));
      c.save(); c.rotate(tiltDeg, v.wiiHandX.x, v.wiiHandY.x);
      Gfx.drawWiiHand(c, v.wiiHandX.x, v.wiiHandY.x, 0.90f, v.pF, v.pT, v.tBold);
      c.restore();
    }

    if (v.wiiPrev != null || v.wiiPrevP.x > .01f) drawWiiPreview(v, c, now, pulse);
  }

  static void drawWiiChannelFast(VanillaView v, Canvas c, int slot, Item it, float x, float y, boolean foc, float pulse, long now) {
    Spring sp = v.wiiSc.get(slot);
    if (sp == null) { sp = new Spring(1f, 320, 22, .001f); v.wiiSc.put(slot, sp); }
    sp.set(foc ? 1.045f : 1f);
    if (v.reduced) sp.snap(sp.target); else v.anim |= sp.step(v.dt);
    float sc = sp.x, k = Math.max(0f, Math.min(1f, (sc - 1f) / .045f));
    float cx = x + WII_CW / 2f, cy = y + WII_CH / 2f;

    boolean needScale = sc > 1.001f;
    if (needScale) { c.save(); c.scale(sc, sc, cx, cy); }
    v.pB.setColorFilter(null); v.pB.setAlpha(255);
    if (it == null) {
      c.drawBitmap(wiiEmptyBmp, x, y, v.pB);
    } else {
      c.drawBitmap(getWiiCard(v, it), x, y, v.pB);
      if (it.anim) {
        R2.set(cx - 56, y + 18, cx + 56, y + 130);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, 255, now, v.reduced);
        if (!v.reduced) v.anim = true;
      }
    }
    if (k > .02f) {
      R.set(x + 1.5f, y + 1.5f, x + WII_CW - 1.5f, y + WII_CH - 1.5f);
      v.pF.setStyle(Paint.Style.STROKE);
      v.pF.setStrokeWidth(9.5f * k); v.pF.setColor(((int) ((95 + 85 * pulse) * k) << 24) | 0x35BEFF);
      c.drawRoundRect(R, 24, 24, v.pF);
      v.pF.setStrokeWidth(4.4f); v.pF.setColor(((int) (255 * k) << 24) | 0x1AA8F8);
      c.drawRoundRect(R, 24, 24, v.pF);
      v.pF.setStyle(Paint.Style.FILL);
    }
    if (needScale) c.restore();
  }

  static void drawWiiArrow(Canvas c, float cx, float cy, int dir, int col, Paint p) {
    P.reset();
    P.moveTo(cx + dir * 24, cy); P.lineTo(cx - dir * 18, cy - 34); P.lineTo(cx - dir * 8, cy); P.lineTo(cx - dir * 18, cy + 34); P.close();
    p.setStyle(Paint.Style.FILL); p.setAlpha(255); p.setColor(col); c.drawPath(P, p);
    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4f); p.setColor(0xFF147CC2); c.drawPath(P, p); p.setStyle(Paint.Style.FILL);
  }

  static void drawWiiDockFast(VanillaView v, Canvas c, long now, float pulse) {
    v.pB.setColorFilter(null); v.pB.setAlpha(255);
    c.drawBitmap(wiiDockBmp, 0, 760, v.pB);

    refreshClockCache(now, v.h24);
    Gfx.drawSevenSeg(c, cachedWiiTime, v.h24 ? 960 : 936, 816, 62, 0xFF838A95, v.pF);
    if (!v.h24) v.text(c, cachedWiiAmPm, 1084, 842, 27, v.tBold, 0xFF8C929C, 0, .04f);
    v.text(c, cachedWiiDate, 960, 962, 48, v.tBold, 0xFF69707C, 1, .01f);

    boolean f0 = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 1 && v.wiiDock == 0;
    boolean f1 = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 1 && v.wiiDock == 1;
    boolean f2 = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 1 && v.wiiDock == 2;

    drawWiiOrbFast(v, c, 190, 924, "Wii", null, null, f0, pulse);
    c.save(); if (f1) c.scale(1.12f, 1.12f, 378, 954);
    c.drawBitmap(wiiSdBmp, 378 - 42, 954 - 51, v.pB);
    if (f1) { v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(5); v.pF.setColor(((int) (170 + 80 * pulse) << 24) | 0x20ACFA); R.set(336, 904, 420, 1004); c.drawRoundRect(R, 14, 14, v.pF); v.pF.setStyle(Paint.Style.FILL); }
    c.restore();
    drawWiiOrbFast(v, c, 1730, 924, null, "mail", "1", f2, pulse);

    if (v.wiiZone == 1 && v.overlay == 0 && v.wiiPrev == null) {
      String h = v.wiiDock == 0 ? "Wii Options & Settings" : v.wiiDock == 1 ? "Search Channels" : "Control Center & Inputs";
      v.text(c, h.toUpperCase(Locale.US), 960, 1034, 15, v.tMono, 0xFF3E89B5, 1, .16f);
    }
  }

  static void drawWiiOrbFast(VanillaView v, Canvas c, float cx, float cy, String label, String icon, String badge, boolean foc, float pulse) {
    c.save(); if (foc) c.scale(1.07f, 1.07f, cx, cy);
    c.drawBitmap(wiiOrbBmp, cx - 92, cy - 92, v.pB);
    if (foc) {
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(7); v.pF.setColor(((int) (180 + 75 * pulse) << 24) | 0x1FA9FA);
      c.drawCircle(cx, cy, 84, v.pF); v.pF.setStyle(Paint.Style.FILL);
    }
    if (label != null) v.text(c, label, cx, cy + 16, 48, v.tBold, foc ? 0xFF1D89D4 : 0xFF838A94, 1, -.02f);
    else if (icon != null) {
      Gfx.icon(c, icon, cx, cy - 6, 56, foc ? 0xFF1D89D4 : 0xFF838A94, v.pI);
      if (badge != null) v.text(c, badge, cx, cy + 52, 24, v.tBold, foc ? 0xFF1D89D4 : 0xFF838A94, 1, 0);
    }
    c.restore();
  }

  /** 1:1 Wii Channel Banner Preview Screen zooming directly from the selected channel card (60fps pre-baked!). */
  static void drawWiiPreview(VanillaView v, Canvas c, long now, float pulse) {
    float p = Math.max(0f, Math.min(1f, v.wiiPrevP.x));
    Item it = v.wiiPrev != null ? v.wiiPrev : v.wiiPrevLast;
    if (p < .01f || it == null) return;
    float a0 = v.A; v.A = p;

    v.pF.setColor(((int) (248 * p) << 24)); c.drawRect(0, 0, 1920, 1080, v.pF);
    float L = v.lerp(v.wiiFrom.left, 44f, p), T = v.lerp(v.wiiFrom.top, 34f, p);
    float Rr = v.lerp(v.wiiFrom.right, 1876f, p), B = v.lerp(v.wiiFrom.bottom, 1046f, p);
    float rad = v.lerp(24f, 66f, p);
    float sx = (Rr - L) / 1832f, sy = (B - T) / 1012f;

    c.save();
    R.set(L, T, Rr, B); P.reset(); P.addRoundRect(R, rad, rad, Path.Direction.CW); c.clipPath(P);
    c.translate(L - 44f * sx, T - 34f * sy); c.scale(sx, sy);

    // 1-drawBitmap pre-baked pinstriped preview stage!
    R.set(44, 34, 1876, 1046); v.pB.setColorFilter(null); v.pB.setAlpha(255);
    c.drawBitmap(wiiPrevBgBmp, null, R, v.pB);

    if (it.anim) {
      R2.set(960 - 94, 168, 960 + 94, 356);
      Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, (int) (255 * p), now, v.reduced);
      if (!v.reduced) v.anim = true;
    } else if (it.big != null || it.banner != null) {
      Bitmap b = it.big != null ? it.big : it.banner;
      R2.set(960 - 256, 122, 960 + 256, 410);
      v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * p)); c.drawBitmap(b, null, R2, v.pB);
    } else if (it.icon != null) {
      R2.set(960 - 90, 170, 960 + 90, 350);
      v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * p)); c.drawBitmap(it.icon, null, R2, v.pB);
    }

    String title = v.fit(it.label, 1300, 74, v.tReg, -.01f);
    float ty = 524;
    v.text(c, title, 960, ty, 74, v.tReg, 0xFF4A4E55, 1, -.01f);
    c.save(); c.translate(0, ty + 14); c.scale(1f, -0.78f, 960, 0);
    v.text(c, title, 960, 0, 74, v.tReg, 0x3A4A4E55, 1, -.01f);
    c.restore();

    v.text(c, v.meta(it).toUpperCase(Locale.US), 960, 686, 17, v.tMono, 0xFF8C94A0, 1, .2f);
    drawWiiArrow(c, 108, 412, -1, 0xFF28B5FF, v.pF);
    drawWiiArrow(c, 1812, 412, 1, 0xFF28B5FF, v.pF);

    drawWiiPillFast(v, c, 668, 912, "Wii Menu", v.wiiPrevBtn == 0, pulse);
    drawWiiPillFast(v, c, 1252, 912, "Start", v.wiiPrevBtn == 1, pulse);

    c.restore(); v.A = a0;
  }

  static void drawWiiPillFast(VanillaView v, Canvas c, float cx, float cy, String label, boolean foc, float pulse) {
    c.save(); if (foc) c.scale(1.055f, 1.055f, cx, cy);
    v.pB.setColorFilter(null); v.pB.setAlpha(255);
    c.drawBitmap(wiiPillBmp, cx - 235, cy - 64, v.pB);
    if (foc) {
      R.set(cx - 231, cy - 60, cx + 231, cy + 60);
      v.pF.setStyle(Paint.Style.STROKE);
      v.pF.setStrokeWidth(9.5f); v.pF.setColor(((int) (95 + 90 * pulse) << 24) | 0x2AB8FF); c.drawRoundRect(R, 60, 60, v.pF);
      v.pF.setStrokeWidth(4.5f); v.pF.setColor(0xFF1AA7F5); c.drawRoundRect(R, 60, 60, v.pF);
      v.pF.setStyle(Paint.Style.FILL);
    }
    v.text(c, label, cx, cy + 17, 46, v.tReg, foc ? 0xFF142438 : 0xFF333942, 1, 0);
    c.restore();
  }

  // =========================================================================
  // 1B. APPLE TV (tvOS 17/18/26) — Top Shelf + 6-App Dock + 3D Parallax + Sidebar
  // =========================================================================

  static final RadialGradient TVOS_SPECULAR = new RadialGradient(0, 0, 1, new int[]{0x58FFFFFF, 0x16FFFFFF, 0x00FFFFFF}, new float[]{0f, .48f, 1f}, Shader.TileMode.CLAMP);
  static final LinearGradient TVOS_VIG_L = new LinearGradient(0, 0, 960, 0, 0xB8090B0F, 0x00090B0F, Shader.TileMode.CLAMP);
  static final LinearGradient TVOS_VIG_B = new LinearGradient(0, 420, 0, 1080, 0x00090B10, 0xF20B0E14, Shader.TileMode.CLAMP);

  static void drawAppleTvHome(VanillaView v, Canvas c) {
    long now = SystemClock.uptimeMillis();
    refreshClockCache(now, v.h24);
    ArrayList<Item> dockApps = v.tvosDockItems();
    ArrayList<Item> gridApps = v.tvosGridItems();
    float scroll = v.tvScrollY.x; // 0 = Top Shelf + Dock view, >0 = full 6-col grid view
    float topVis = Math.max(0f, Math.min(1f, 1f - scroll / 460f));
    Item h = v.hero;

    // 1. Full-bleed cinematic Top Shelf backdrop (smoothly cross-fading + subtle dim as user scrolls into grid)
    float hf = v.heroF.x;
    for (int i = 0; i < 2; i++) {
      Item it = i == 0 ? v.heroOld : v.hero;
      float a = i == 0 ? 1f - hf : hf;
      if (it == null || a < .01f) continue;
      Bitmap bg = (topVis > .1f && (it.big != null || it.banner != null)) ? (it.big != null ? it.big : it.banner) : v.heroBmp(it);
      if (bg != null) {
        // Full-bleed aspect fill across top 820px with subtle ambient Ken Burns drift
        float drift = v.reduced ? 0 : (float) Math.sin(now / 6500.0) * 18f;
        R.set(-40 + drift, -20 - scroll * 0.25f, 1960 + drift, 860 - scroll * 0.25f);
        v.pB.setColorFilter(null);
        v.pB.setAlpha((int) ((165 * topVis + 65 * (1f - topVis)) * a * v.A));
        c.drawBitmap(bg, null, R, v.pB);
      }
      // Subtle ambient accent tint for icon-only apps like compassplate
      if (it.anim || it.banner == null) {
        v.pF.setAlpha(255);
        v.pF.setShader(new RadialGradient(1120, 320 - scroll * .3f, 760,
          ((int) (85 * a * topVis) << 24) | (it.accent & 0xFFFFFF), it.accent & 0xFFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(1120, 320 - scroll * .3f, 760, v.pF); v.pF.setShader(null);
        if (it.anim && topVis > .05f) {
          R2.set(1120 - 150, 290 - 150 - scroll * .4f, 1120 + 150, 290 + 150 - scroll * .4f);
          Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, (int) (225 * a * topVis), now, v.reduced);
          if (!v.reduced) v.anim = true;
        }
      }
    }
    // Cinematic readability vignettes (cached shaders for locked 60fps!)
    v.pF.setAlpha(255);
    v.pF.setShader(TVOS_VIG_L);
    c.drawRect(0, 0, 960, 1080, v.pF);
    v.pF.setShader(TVOS_VIG_B);
    c.drawRect(0, 360, 1920, 1080, v.pF); v.pF.setShader(null);

    // 2. Top Shelf Cinematic Hero Title Lockup (upper-left, Image 1 aesthetic!)
    if (topVis > .02f && h != null) {
      float a0 = v.A; v.A *= topVis * (.4f + .6f * hf);
      c.save(); c.translate(0, -scroll * 0.45f);
      String kLabel = h.url != null ? "FEATURED WEB APP" : h.kind == 1 ? "TV INPUT" : "TOP SHELF";
      v.text(c, kLabel, 96, 134, 16, v.tMono, 0xB8E2E8F5, 0, .24f);
      v.text(c, v.fit(h.label, 960, 88, v.tBold, -.035f), 92, 232 + (1 - hf) * 14, 88, v.tBold, 0xFFFFFFFF, 0, -.035f);
      v.text(c, v.meta(h), 96, 286, 26, v.tMed, 0xCCDAE2F0, 0, 0);
      // Subtle tvOS navigation hint centered right above Dock (Image 1 "Swipe up..." spot)
      v.text(c, "OK  Open     ·     ◄  Sidebar     ·     ▲  Control Center     ·     ▼  All Apps", 960, 628, 16, v.tMed, 0x8CE0E6F2, 1, .02f);
      c.restore(); v.A = a0;
    }

    // 3. Scrolling Stage: Iconic Frosted Dock Tray (5-6 apps centered!) + 6-Column Full-Screen App Grid below!
    float dockTop = 668f - scroll;
    // Frosted translucent rounded tvOS Dock Tray (Image 1 & Image 3!)
    if (dockTop < 1100 && dockTop + 236 > -60) {
      float dw = 258, dh = 154, dgap = 28;
      int dCnt = Math.min(6, dockApps.size());
      float dockRowW = dCnt > 0 ? (dCnt * dw + (dCnt - 1) * dgap) : (6 * dw + 5 * dgap);
      float dx0 = 960f - dockRowW / 2f;
      R.set(Math.min(74f, dx0 - 40f), dockTop, Math.max(1846f, dx0 + dockRowW + 40f), dockTop + 236);
      if (dCnt > 0 && dCnt < 6) R.set(dx0 - 44f, dockTop, dx0 + dockRowW + 44f, dockTop + 236);
      v.pF.setColor(v.mul(0x78282D38, 1)); c.drawRoundRect(R, 48, 48, v.pF);
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.5f); v.pF.setColor(v.mul(0x36FFFFFF, 1));
      c.drawRoundRect(R, 48, 48, v.pF); v.pF.setStyle(Paint.Style.FILL);
      int focDockIdx = -1;
      for (int i = 0; i < dCnt; i++) {
        boolean foc = v.overlay == 0 && !v.tvSideOpen && v.tvRow == 0 && v.tvCol == i;
        if (foc) { focDockIdx = i; continue; }
        drawAppleTvTile(v, c, v.tvSc, dockApps.get(i), dx0 + i * (dw + dgap), dockTop + 41, dw, dh, false, true, now);
      }
      // Draw focused dock tile LAST so its 1.15x scale + deep drop shadow elevates cleanly over neighbors!
      if (focDockIdx >= 0) {
        drawAppleTvTile(v, c, v.tvSc, dockApps.get(focDockIdx), dx0 + focDockIdx * (dw + dgap), dockTop + 41, dw, dh, true, true, now);
      }
    }

    // Full-Screen 6-Column tvOS App Grid below the Dock (peeks cleanly at y = 948, exact Image 1 & Image 4!)
    float gridY0 = 948f - scroll;
    float gw = 258, gh = 154, ggapX = 28, ggapY = 86;
    int gRow0Cnt = Math.min(6, gridApps.size());
    float gx0 = (gRow0Cnt > 0 && gRow0Cnt < 6) ? (960f - (gRow0Cnt * gw + (gRow0Cnt - 1) * ggapX) / 2f) : 116f;
    int focGridIdx = -1;
    for (int i = 0; i < gridApps.size(); i++) {
      int r = i / 6, col = i % 6;
      float y = gridY0 + r * (gh + ggapY);
      if (y > 1130 || y + gh < -80) continue;
      boolean foc = v.overlay == 0 && !v.tvSideOpen && v.tvRow == r + 1 && v.tvCol == col;
      if (foc) { focGridIdx = i; continue; }
      drawAppleTvTile(v, c, v.tvGridSc, gridApps.get(i), gx0 + col * (gw + ggapX), y, gw, gh, false, false, now);
    }
    if (focGridIdx >= 0) {
      int r = focGridIdx / 6, col = focGridIdx % 6;
      float y = gridY0 + r * (gh + ggapY);
      drawAppleTvTile(v, c, v.tvGridSc, gridApps.get(focGridIdx), gx0 + col * (gw + ggapX), y, gw, gh, true, false, now);
    }

    // 4. Iconic Top-Right tvOS Frosted Status Pill (Image 1!)
    drawAppleTvStatusPill(v, c);

    // 5. Iconic Floating Translucent Left Sidebar (Image 2!)
    if (v.tvSideP.x > .01f) {
      drawAppleTvSidebar(v, c, now);
    }
  }

  /** Signature tvOS 3D Parallax Focus Card with moving elliptical specular reflection & label underneath! */
  static void drawAppleTvTile(VanillaView v, Canvas c, HashMap<Item, Spring> m, Item it, float x, float y, float w, float h, boolean foc, boolean inDock, long now) {
    Spring sp = m.get(it); if (sp == null) { sp = new Spring(1f, 290, 21, .0008f); m.put(it, sp); }
    sp.set(foc ? 1.15f : 1f);
    if (v.reduced) sp.snap(sp.target); else v.anim |= sp.step(v.dt);
    float sc = sp.x, k = Math.max(0f, Math.min(1f, (sc - 1f) / .15f));
    float cx = x + w / 2f, cy = y + h / 2f, rad = 28f;

    c.save();
    c.scale(sc, sc, cx, cy);
    // Signature tvOS 3D perspective tilt on focused tile!
    float rx = 0, ry = 0;
    if (k > .02f && !v.reduced) {
      ry = v.tilt.x * 7.5f + (float) Math.sin(now / 1900.0) * 2.2f * k;
      rx = -v.tvTiltY.x * 5.5f + (float) Math.cos(now / 2300.0) * 1.6f * k;
      CAM.save(); CAM.setLocation(0, 0, -18); CAM.rotateY(ry); CAM.rotateX(rx); CAM.getMatrix(M); CAM.restore();
      M.preTranslate(-cx, -cy); M.postTranslate(cx, cy); c.concat(M);
      v.anim = true;
    }

    R.set(x, y, x + w, y + h);
    if (k > .04f && Build.VERSION.SDK_INT >= 28) {
      v.pF.setShadowLayer(42 * k, -ry * 1.4f, 24 * k, ((int) (185 * k) << 24));
    }
    int tileBg = it.anim ? 0xFF0A1416 : (it.kind == 1 ? 0xFF1A2232 : 0xFF1C202B);
    v.pF.setColor(v.mul(tileBg, 1)); c.drawRoundRect(R, rad, rad, v.pF);
    v.pF.clearShadowLayer();

    c.save(); P.reset(); P.addRoundRect(R, rad, rad, Path.Direction.CW); c.clipPath(P);
    if (it.anim) {
      v.pF.setAlpha(255);
      v.pF.setShader(new RadialGradient(cx, cy, w * .52f, 0x5029DFEB, 0x000A1416, Shader.TileMode.CLAMP));
      c.drawRect(R, v.pF); v.pF.setShader(null);
      R2.set(cx - 48, cy - 48, cx + 48, cy + 48);
      Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, (int) (255 * v.A), now, v.reduced);
      if (!v.reduced) v.anim = true;
    } else if (it.banner != null) {
      if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      M.setScale(w / it.banner.getWidth(), h / it.banner.getHeight()); M.postTranslate(x, y);
      it.shader.setLocalMatrix(M);
      v.pG.setShader(it.shader); v.pG.setAlpha((int) (255 * v.A)); c.drawRect(R, v.pG); v.pG.setShader(null);
    } else if (it.kind == 1) {
      v.pF.setAlpha(255);
      v.pF.setShader(new LinearGradient(x, y, x + w, y + h, 0xFF2B4370, 0xFF121A2C, Shader.TileMode.CLAMP));
      c.drawRect(R, v.pF); v.pF.setShader(null);
      v.text(c, v.fit(it.label, w - 32, 34, v.tBold, -.02f), cx, cy + 6, 34, v.tBold, 0xFFFFFFFF, 1, -.02f);
      v.text(c, it.sub.toUpperCase(Locale.US), cx, cy + 38, 13, v.tMono, 0xBBBFD8FF, 1, .16f);
    } else if (it.icon != null) {
      v.pF.setAlpha(255);
      v.pF.setShader(new LinearGradient(x, y, x + w, y + h, it.accent, 0xFF151924, Shader.TileMode.CLAMP));
      c.drawRect(R, v.pF); v.pF.setShader(null);
      R2.set(cx - 48, cy - 48, cx + 48, cy + 48);
      v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * v.A)); c.drawBitmap(it.icon, null, R2, v.pB);
    }

    // Signature tvOS gliding elliptical glass reflection (shifts opposite to 3D tilt!)
    if (k > .02f) {
      M.setScale(w * 0.85f, h * 0.95f);
      M.postTranslate(cx - ry * 12f - w * .18f, cy + rx * 10f - h * .34f);
      TVOS_SPECULAR.setLocalMatrix(M);
      v.pG.setShader(TVOS_SPECULAR); v.pG.setAlpha((int) (255 * k * v.A));
      c.drawRect(R, v.pG); v.pG.setShader(null);
    }
    c.restore();

    // Subtle specular glass rim on focused card
    if (k > .02f) {
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.6f);
      v.pF.setColor(((int) (135 * k * v.A) << 24) | 0xFFFFFF);
      c.drawRoundRect(R, rad, rad, v.pF); v.pF.setStyle(Paint.Style.FILL);
    }
    c.restore();

    // Focused App Label smoothly fading in right beneath grid cards (exact Image 4: "• Disney+", clean dock like Images 1 & 3!)
    if (!inDock && k > .05f) {
      float a0 = v.A; v.A *= k;
      float ly = y + h + 46f;
      String lab = v.fit(it.label, w + 48, 22, v.tMed, -.01f);
      float tw = v.text(c, lab, cx + 8, ly, 22, v.tMed, 0xFFF2F5FA, 1, -.01f);
      v.pF.setColor(v.mul(0xFF38B6FF, 1));
      c.drawCircle(cx + 8 - tw / 2f - 12, ly - 7, 4.5f, v.pF);
      v.A = a0;
    }
  }

  /** Compact top-right tvOS frosted glass status pill (exact Image 1, focusable on UP!). */
  static void drawAppleTvStatusPill(VanillaView v, Canvas c) {
    boolean foc = v.overlay == 0 && !v.tvSideOpen && v.tvRow == -1;
    c.save();
    if (foc) c.scale(1.06f, 1.06f, 1732, 69);
    R.set(1596, 40, 1868, 98);
    if (foc && Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(26, 0, 10, 0x77000000);
    v.pF.setColor(foc ? 0xF5F5F7FA : 0x9A262B36); c.drawRoundRect(R, 29, 29, v.pF);
    v.pF.clearShadowLayer();
    v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(foc ? 2f : 1.2f);
    v.pF.setColor(foc ? 0xFFFFFFFF : 0x30FFFFFF);
    c.drawRoundRect(R, 29, 29, v.pF); v.pF.setStyle(Paint.Style.FILL);
    int fg = foc ? 0xFF14171F : 0xFFF5F7FA;
    v.text(c, cachedTvTime, 1622, 77, 23, v.tMed, fg, 0, -.01f);
    Gfx.icon(c, "wifi", 1748, 69, 22, foc ? 0xFF14171F : 0xDDFFFFFF, v.pI);
    String dns = Sys.dnsName(v.ctx());
    boolean shielded = dns != null && !"Off".equals(dns);
    Gfx.icon(c, "shield", 1790, 69, 21, shielded ? (foc ? 0xFF0E9F6E : 0xFF34D399) : (foc ? 0x6614171F : 0x77FFFFFF), v.pI);
    v.pF.setColor(foc ? 0x1A14171F : 0x28FFFFFF); c.drawCircle(1836, 69, 20, v.pF);
    Gfx.icon(c, "cc", 1836, 69, 20, fg, v.pI);
    c.restore();
  }

  /** Authentic Floating Rounded Translucent tvOS Left Sidebar (exact Image 2!). */
  static void drawAppleTvSidebar(VanillaView v, Canvas c, long now) {
    float p = Math.max(0f, Math.min(1f, v.tvSideP.x));
    float tx = -420f * (1f - p);
    float a0 = v.A; v.A *= p;

    // Subtle dark dim over right content
    v.pF.setColor(((int) (115 * p) << 24)); c.drawRect(0, 0, 1920, 1080, v.pF);

    c.save(); c.translate(tx, 0);
    R.set(38, 38, 418, 1042);
    if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(48, 8, 18, 0x88000000);
    v.pF.setColor(0xE81C2028); c.drawRoundRect(R, 36, 36, v.pF); v.pF.clearShadowLayer();
    v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.5f); v.pF.setColor(0x2EFFFFFF);
    c.drawRoundRect(R, 36, 36, v.pF); v.pF.setStyle(Paint.Style.FILL);

    // Header: avatar badge + brand + clock (Image 2 top row!)
    v.pF.setColor(0x26FFFFFF); c.drawCircle(90, 96, 26, v.pF);
    Gfx.logo(c, 90, 96, 26, 0xFFFFFFFF, v.pI);
    v.text(c, "vanillaOS", 130, 104, 24, v.tBold, 0xFFFFFFFF, 0, -.02f);
    v.text(c, cachedTvTime, 386, 103, 18, v.tReg, 0x99DDE4F0, 2, 0);

    // Main Sidebar Destinations (exact Image 2 white-pill selection highlight!)
    String[][] nav = {{"search", "Search"}, {"home", "Home"}, {"grid", "All Apps"}, {"tv", "Inputs"}, {"cc", "Control Center"}, {"gear", "Settings"}};
    ArrayList<Item> pinned = v.tvosDockItems();
    int pinCount = Math.min(3, pinned.size());

    float y0 = 166, pitch = 74;
    for (int i = 0; i < nav.length; i++) {
      float y = y0 + i * pitch, cy = y + 32;
      boolean foc = v.tvSideIdx == i;
      if (foc) {
        R2.set(58, y, 398, y + 64);
        if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(22, 0, 8, 0x55000000);
        v.pF.setColor(0xFFF5F7FA); c.drawRoundRect(R2, 18, 18, v.pF); v.pF.clearShadowLayer();
      }
      int col = foc ? 0xFF14171F : 0xFFE5EAF2;
      Gfx.icon(c, nav[i][0], 96, cy, 24, col, v.pI);
      v.text(c, nav[i][1], 134, cy + 9, 24, foc ? v.tBold : v.tMed, col, 0, -.01f);
    }

    // "Pinned Apps" section underneath (exact Image 2 "Channels & Apps" section!)
    float py0 = y0 + nav.length * pitch + 24;
    v.pF.setColor(0x18FFFFFF); c.drawRect(64, py0 - 12, 392, py0 - 10.5f, v.pF);
    v.text(c, "Pinned Apps", 74, py0 + 20, 17, v.tMed, 0x88C8D2E2, 0, .02f);
    for (int j = 0; j < pinCount; j++) {
      Item it = pinned.get(j);
      int idx = nav.length + j;
      float y = py0 + 40 + j * 74, cy = y + 32;
      boolean foc = v.tvSideIdx == idx;
      if (foc) {
        R2.set(58, y, 398, y + 64);
        v.pF.setColor(0xFFF5F7FA); c.drawRoundRect(R2, 18, 18, v.pF);
      }
      if (it.anim) {
        R2.set(76, cy - 18, 112, cy + 18);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, (int) (255 * p), now, v.reduced);
      } else if (it.icon != null) {
        R2.set(76, cy - 18, 112, cy + 18);
        v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * p)); c.drawBitmap(it.icon, null, R2, v.pB);
      } else {
        Gfx.icon(c, "play", 94, cy, 22, foc ? 0xFF14171F : 0xFFE5EAF2, v.pI);
      }
      v.text(c, v.fit(it.label, 240, 23, foc ? v.tBold : v.tMed, 0), 134, cy + 8, 23, foc ? v.tBold : v.tMed, foc ? 0xFF14171F : 0xFFE5EAF2, 0, 0);
    }

    c.restore(); v.A = a0;
  }

  // =========================================================================
  // 2 & 3. CAROUSEL FLAT & CAROUSEL 3D (Clean Radial-Blurred App Icon + Fixed 3D Arc)
  // =========================================================================

  static void drawCarouselHome(VanillaView v, Canvas c, boolean is3D) {
    long now = SystemClock.uptimeMillis();
    VanillaView.Row row = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));
    ArrayList<Item> items = row == null ? v.shown : row.items;
    int count = items.size();

    // Subtle procedural radially-blurred focused app icon centered behind the carousel!
    float hf = v.heroF.x;
    for (int i = 0; i < 2; i++) {
      Item it = i == 0 ? v.heroOld : v.hero;
      float a = i == 0 ? 1f - hf : hf;
      if (it == null || a < .01f) continue;
      // Soft understated ambient tint from focused app's accent
      v.pF.setAlpha(255);
      v.pF.setShader(new RadialGradient(960, 440, 780,
        ((int) (46 * a * v.A) << 24) | (it.accent & 0xFFFFFF), it.accent & 0xFFFFFF, Shader.TileMode.CLAMP));
      c.drawCircle(960, 440, 780, v.pF); v.pF.setShader(null);
      // Procedurally radially-blurred icon centered behind the apps (subtle, clean, not overpowering)
      Bitmap rb = v.radialIconBmp(it);
      if (rb != null) {
        float sz = 920f * (0.94f + 0.06f * (i == 1 ? hf : 1f));
        R.set(960 - sz / 2f, 430 - sz / 2f, 960 + sz / 2f, 430 + sz / 2f);
        v.pB.setColorFilter(null);
        v.pB.setAlpha((int) (108 * a * v.A)); // Restrained ~42% opacity -> clean, atmospheric, never obvious!
        c.drawBitmap(rb, null, R, v.pB);
      }
    }
    // Gentle dark bottom gradient so the carousel icons pop crisply
    v.pF.setAlpha(255);
    v.pF.setShader(new LinearGradient(0, 620, 0, 1080, 0x0005060A, 0xCC040508, Shader.TileMode.CLAMP));
    c.drawRect(0, 620, 1920, 1080, v.pF); v.pF.setShader(null);

    // Ultra-clean header: vanillaOS top-left, time + date top-right
    float x = v.text(c, "vanilla", 72, 92, 44, v.tBold, 0xFFFFFFFF, 0, -.03f);
    v.text(c, "OS", 72 + x, 92, 44, v.tLight, 0xCCFFFFFF, 0, -.02f);

    Date d = new Date();
    String clk = new SimpleDateFormat(v.h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
    String dt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(d);
    v.text(c, clk, 1848, 86, 44, v.tBold, 0xFFFFFFFF, 2, -.02f);
    v.text(c, dt, 1848, 120, 21, v.tReg, 0x99DDE3F0, 2, 0);

    // Floating top nav capsule fades in cleanly when pressing Up (zone == 0)
    if (v.carNavA.x > .01f) {
      float a0 = v.A; v.A *= v.carNavA.x;
      c.save(); c.translate(0, -22 + 22 * v.carNavA.x);
      R.set(v.capL, 42, v.capR, 110);
      v.glass(c, R, 34, 1, false);
      boolean bf = v.zone == 0 && v.overlay == 0;
      float lw = v.lensW.x, lh = 52;
      R2.set(v.lensX.x - lw / 2, 76 - lh / 2, v.lensX.x + lw / 2, 76 + lh / 2);
      if (bf && v.bar < VanillaView.NT) { v.pF.setColor(v.mul(0xFFFFFFFF, 1)); c.drawRoundRect(R2, lh / 2, lh / 2, v.pF); }
      for (int i = 0; i < VanillaView.NT; i++) {
        boolean u = bf && v.bar < VanillaView.NT && Math.abs(v.lensX.x - v.tabX[i] - v.tabW[i] / 2) < v.tabW[i] / 2;
        v.text(c, VanillaView.TABS[i], v.tabX[i] + v.tabW[i] / 2, 85, 25, i == v.tab ? v.tBold : v.tMed, u ? 0xFF0A0C12 : 0xCCDDE4F2, 1, 0);
      }
      boolean cf = bf && v.bar == VanillaView.NT;
      R.set(v.capR + 18, 44, v.capR + 82, 108);
      if (cf) { v.pF.setColor(v.mul(0xFFFFFFFF, 1)); c.drawOval(R, v.pF); } else v.glass(c, R, 32, 1, false);
      Gfx.icon(c, "cc", R.centerX(), R.centerY(), 28, v.mul(cf ? 0xFF0A0C12 : 0xFFFFFFFF, 1), v.pI);
      c.restore(); v.A = a0;
    }

    if (count == 0) {
      v.text(c, v.loading ? "Loading..." : "No apps", 960, 760, 36, v.tMed, 0xAAFFFFFF, 1, 0);
      return;
    }

    float pos = v.carPos.x;
    int centerIdx = Math.max(0, Math.min(count - 1, Math.round(pos)));
    Item centerItem = items.get(centerIdx);

    // Clean focused app title & collection subtitle floating above center tile
    float focusAlpha = (v.zone == 1 && v.overlay == 0) ? 1f : 0.42f;
    if (centerItem != null) {
      float a0 = v.A; v.A *= focusAlpha;
      String rowName = row != null ? row.title.toUpperCase(Locale.US) : "APPS";
      float ty = is3D ? 598 : 614;
      v.text(c, v.fit(centerItem.label, 880, 44, v.tBold, -.025f), 960, ty, 44, v.tBold, 0xFFF5F7FC, 1, -.025f);
      v.text(c, rowName + "   ·   " + v.meta(centerItem).toUpperCase(Locale.US), 960, ty + 32, 14, v.tMono, 0x88C8D0E0, 1, .20f);
      v.A = a0;
    }

    // Render carousel icons back-to-front so center tile sits cleanly on top
    int maxDist = 6;
    for (int dist = maxDist; dist >= 0; dist--) {
      for (int side = (dist == 0 ? 0 : -1); side <= (dist == 0 ? 0 : 1); side += 2) {
        int i = centerIdx + side * dist;
        if (i < 0 || i >= count) continue;
        float delta = i - pos;
        if (Math.abs(delta) > 6.2f) continue;
        if (is3D) drawCar3DTile(v, c, items.get(i), delta, v.zone == 1 && v.overlay == 0, now);
        else drawCarFlatTile(v, c, items.get(i), delta, v.zone == 1 && v.overlay == 0, now);
      }
    }

    // Subtle collection dots at the very bottom
    if (v.rows.size() > 1) {
      float span = (v.rows.size() - 1) * 20f;
      for (int i = 0; i < v.rows.size(); i++) {
        boolean cur = i == v.hRow;
        v.pF.setColor(cur ? 0xDDFFFFFF : 0x3CFFFFFF);
        c.drawCircle(960 - span / 2f + i * 20f, 1028, cur ? 4.2f : 2.8f, v.pF);
      }
    }
  }

  /** Carousel Flat (Image 3): level borderless glowing horizontal squircle dock. */
  static void drawCarFlatTile(VanillaView v, Canvas c, Item it, float d, boolean activeZone, long now) {
    float ad = Math.abs(d);
    float focus = Math.max(0f, 1f - ad);
    float size = 176f + 62f * (focus * focus);
    float sign = d < 0 ? -1f : 1f;
    float cx = 960f + d * 204f + sign * Math.min(1f, ad) * 24f;
    float cy = 830f - focus * 10f;
    float alpha = Math.max(0f, Math.min(1f, 1.05f - ad * 0.16f));
    if (alpha < .02f) return;

    drawCleanSquircle(v, c, it, cx, cy, size, focus, activeZone, false, alpha, now);
  }

  /** Carousel 3D (1:1 fixed Reference Image 4): wide panoramic subtle 3D cylinder curve, zero crooked tumbling, zero harsh outlines. */
  static void drawCar3DTile(VanillaView v, Canvas c, Item it, float d, boolean activeZone, long now) {
    float ad = Math.abs(d);
    float focus = Math.max(0f, 1f - ad);
    float sign = d < 0 ? -1f : 1f;

    // Smooth panoramic convex horizon arc (subtle drop + gentle horizontal perspective compression)
    float cx = 960f + d * 224f + sign * Math.min(1f, ad) * 20f - sign * Math.min(68f, ad * ad * 8.5f);
    float cy = 812f + (d * d) * 11.5f - focus * 12f;
    float depthScale = 1f / (1f + ad * 0.085f);
    float size = (188f + 56f * (focus * focus)) * depthScale;
    float alpha = Math.max(0f, Math.min(1f, 1.06f - ad * 0.155f));
    if (alpha < .02f) return;

    c.save();
    // Clean, restrained telephoto 3D cylinder turn — matches Reference Image 4 without twisted/crooked corners!
    CAM.save();
    CAM.setLocation(0, 0, -26);
    CAM.rotateY(-d * 10.5f);
    CAM.rotateZ(-d * 1.15f); // Ultra-subtle tangent harmony along the gentle curve
    CAM.getMatrix(M);
    CAM.restore();
    M.preTranslate(-cx, -cy);
    M.postTranslate(cx, cy);
    c.concat(M);

    drawCleanSquircle(v, c, it, cx, cy, size, focus, activeZone, true, alpha, now);
    c.restore();
  }

  /** Clean, borderless squircle tile matching Images 3 & 4 — soft diffused glow halo, zero chalky/gray borders! */
  static void drawCleanSquircle(VanillaView v, Canvas c, Item it, float cx, float cy, float size, float focus, boolean activeZone, boolean is3D, float alpha, long now) {
    float half = size / 2f, rad = size * 0.235f;
    R.set(cx - half, cy - half, cx + half, cy + half);
    int ia = (int) (255 * alpha * v.A);

    // Soft diffused outer halo radiating smoothly from behind focused icon (tinted subtly to app accent + white)
    if (focus > .04f && activeZone) {
      int accent = it.anim ? 0xFF29DFEB : it.accent;
      int rC = (((accent >> 16) & 255) + 255) / 2;
      int gC = (((accent >> 8) & 255) + 255) / 2;
      int bC = ((accent & 255) + 255) / 2;
      int glowRgb = (rC << 16) | (gC << 8) | bC;
      float gr = half * (is3D ? 1.95f : 1.80f);
      v.pF.setAlpha(255);
      v.pF.setShader(new RadialGradient(cx, cy, gr,
        new int[]{((int) (145 * focus * alpha) << 24) | glowRgb, ((int) (48 * focus * alpha) << 24) | glowRgb, glowRgb},
        new float[]{0f, .52f, 1f}, Shader.TileMode.CLAMP));
      c.drawCircle(cx, cy, gr, v.pF);
      v.pF.setShader(null);
    }

    // Soft ambient elevation shadow
    if (Build.VERSION.SDK_INT >= 28) {
      v.pF.setShadowLayer(22 + 24 * focus, 0, 12 + 10 * focus, ((int) (135 * alpha) << 24));
    }
    int bgCol = it.anim ? 0xFF0A1416 : (it.kind == 1 ? 0xFF141926 : 0xFF151822);
    v.pF.setColor((ia << 24) | (bgCol & 0xFFFFFF));
    c.drawRoundRect(R, rad, rad, v.pF);
    v.pF.clearShadowLayer();

    c.save();
    P.reset(); P.addRoundRect(R, rad, rad, Path.Direction.CW);
    c.clipPath(P);

    if (it.anim) {
      v.pF.setAlpha(255);
      v.pF.setShader(new RadialGradient(cx, cy, half * 1.15f, ((int) (68 * alpha) << 24) | 0x29DFEB, 0x000A1416, Shader.TileMode.CLAMP));
      c.drawRect(R, v.pF); v.pF.setShader(null);
      float pad = size * 0.14f;
      R2.set(R.left + pad, R.top + pad, R.right - pad, R.bottom - pad);
      Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, ia, now, v.reduced);
      if (!v.reduced) v.anim = true;
    } else if (it.kind == 1) {
      v.pF.setAlpha(255);
      v.pF.setShader(new LinearGradient(R.left, R.top, R.right, R.bottom, 0xFF1F2B47, 0xFF0D111E, Shader.TileMode.CLAMP));
      c.drawRect(R, v.pF); v.pF.setShader(null);
      v.text(c, v.fit(it.label, size - 24, size * 0.21f, v.tBold, -.03f), cx, cy + size * 0.05f, size * 0.21f, v.tBold, (ia << 24) | 0xFFFFFF, 1, -.03f);
      v.text(c, "INPUT", cx, cy + size * 0.28f, size * 0.08f, v.tMono, ((int) (ia * .7f) << 24) | 0xA8C6FF, 1, .2f);
    } else if (it.icon != null) {
      // Clean full-bleed squircle icon (zero nested frame!)
      v.pB.setColorFilter(null); v.pB.setAlpha(ia);
      c.drawBitmap(it.icon, null, R, v.pB);
    } else if (it.banner != null) {
      float bh = size, bw = size * it.banner.getWidth() / (float) Math.max(1, it.banner.getHeight());
      R2.set(cx - bw / 2f, cy - bh / 2f, cx + bw / 2f, cy + bh / 2f);
      v.pB.setColorFilter(null); v.pB.setAlpha(ia);
      c.drawBitmap(it.banner, null, R2, v.pB);
    } else {
      Gfx.icon(c, "tv", cx, cy, size * 0.45f, (ia << 24) | 0xFFFFFF, v.pI);
    }

    // Delicate top glass sheen (super subtle, never milky)
    v.pF.setAlpha(255);
    v.pF.setShader(new LinearGradient(R.left, R.top, R.left, R.top + size * 0.42f,
      ((int) ((24 + 28 * focus) * alpha) << 24) | 0xFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
    c.drawRect(R.left, R.top, R.right, R.top + size * 0.42f, v.pF);
    v.pF.setShader(null);

    // Subtle atmospheric dim on peripheral tiles
    if (focus < 0.99f) {
      v.pF.setColor(((int) ((1f - focus) * 62 * alpha) << 24) | 0x040508);
      c.drawRect(R, v.pF);
    }
    c.restore();

    // ONLY a whisper-thin specular inner edge on the focused center tile (ZERO outline on unfocused tiles!)
    if (focus > .55f && activeZone) {
      v.pF.setStyle(Paint.Style.STROKE);
      v.pF.setStrokeWidth(1.4f);
      v.pF.setColor(((int) (105 * focus * alpha) << 24) | 0xFFFFFF);
      c.drawRoundRect(R, rad, rad, v.pF);
      v.pF.setStyle(Paint.Style.FILL);
    }
  }

  // =========================================================================
  // 4. CINEMA NOIR (OLED Home Theater + Vertical Left Rail + Warm Amber)
  // =========================================================================

  static void drawNoirHome(VanillaView v, Canvas c) {
    long now = SystemClock.uptimeMillis();
    Item h = v.hero;
    VanillaView.Row fr = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));

    float f = v.heroF.x;
    for (int i = 0; i < 2; i++) {
      Item it = i == 0 ? v.heroOld : v.hero;
      float a = i == 0 ? 1 - f : f;
      if (it == null || a < .01f) continue;
      Bitmap b = v.heroBmp(it); if (b == null) continue;
      R.set(760, -80, 2020, 660);
      v.pB.setColorFilter(null); v.pB.setAlpha((int) (210 * a * v.A));
      c.drawBitmap(b, null, R, v.pB);
    }

    v.pF.setColor(0x1CF4F1EA);
    c.drawRect(126, 0, 127.5f, 1080, v.pF);
    c.drawRect(126, 526, 1860, 527.5f, v.pF);

    Date d = new Date();
    v.pF.setColor(0xFFF5A623); c.drawCircle(178, 72, 5, v.pF);
    v.text(c, "CINEMA NOIR   ·   " + (fr != null ? fr.title.toUpperCase(Locale.US) : "HOME"), 198, 78, 15, v.tMono, 0xFF9C968B, 0, .24f);
    String clk = new SimpleDateFormat(v.h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
    v.text(c, clk + "   ·   " + new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(d).toUpperCase(Locale.US), 1852, 78, 18, v.tMono, 0xFFEAE5DC, 2, .18f);

    float a0 = v.A; v.A *= .35f + .65f * f;
    if (h != null && fr != null) v.text(c, String.format(Locale.US, "%02d / %02d", fr.col + 1, fr.items.size()), 172, 186, 17, v.tMono, 0xFFF5A623, 0, .24f);
    v.text(c, v.fit(h == null ? "vanillaOS" : h.label, 960, 102, v.tBold, -.04f), 168, 298 + (1 - f) * 16, 102, v.tBold, 0xFFF4F1EA, 0, -.04f);
    v.pF.setColor(0xFFF5A623); c.drawRect(172, 326, 256, 330, v.pF);
    v.text(c, h == null ? "" : v.meta(h), 172, 376, 25, v.tReg, 0xFF9E988E, 0, .01f);
    v.A = a0;
    v.text(c, h != null && h.kind == 1 ? "OK  WATCH" : "OK  LAUNCH        MENU  OPTIONS        ◄  NAVIGATION RAIL", 172, 468, 14, v.tMono, 0xFF757067, 0, .2f);

    if (h != null) {
      R.set(1340, 152, 1848, 438);
      if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(44, 0, 18, 0xCC000000);
      v.pF.setColor(0xE60E0E12); c.drawRoundRect(R, 18, 18, v.pF); v.pF.clearShadowLayer();
      c.save(); P.reset(); P.addRoundRect(R, 18, 18, Path.Direction.CW); c.clipPath(P);
      if (h.anim) {
        R2.set(R.centerX() - 82, R.centerY() - 82, R.centerX() + 82, R.centerY() + 82);
        Gfx.drawCompass(v.ctx(), c, h.icon, R2, v.pB, null, (int) (255 * f), now, v.reduced);
        if (!v.reduced) v.anim = true;
      } else if (h.big != null || h.banner != null) {
        Bitmap bb = h.big != null ? h.big : h.banner;
        v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * f)); c.drawBitmap(bb, null, R, v.pB);
      } else if (h.icon != null) {
        R2.set(R.centerX() - 78, R.centerY() - 78, R.centerX() + 78, R.centerY() + 78);
        v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * f)); c.drawBitmap(h.icon, null, R2, v.pB);
      }
      c.restore();
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.6f); v.pF.setColor(0x55F5A623);
      c.drawRoundRect(R, 18, 18, v.pF); v.pF.setStyle(Paint.Style.FILL);
    }

    c.save(); c.clipRect(130, 530, 1920, 1080);
    for (int i = 0; i < v.rows.size(); i++) {
      VanillaView.Row r = v.rows.get(i);
      float y = 594 + i * 296 - v.hY.x;
      if (y > 1100 || y < 220) continue;
      float a1 = v.A; v.A *= y < 594 ? Math.max(0, 1 - (594 - y) / 240f) : 1;
      v.anim |= r.sx.step(v.reduced ? 1 : v.dt);
      v.text(c, r.title.toUpperCase(Locale.US), 172, y - 22, 15, v.tMono, i == v.hRow && v.zone == 1 ? 0xFFF5A623 : 0xFF6B6760, 0, .24f);
      for (int j = 0; j < r.items.size(); j++) {
        float x = 172 + j * 356 - r.sx.x;
        if (x > 1940 || x < -260) continue;
        drawNoirTile(v, c, r.sc, r.items.get(j), x, y, v.zone == 1 && v.overlay == 0 && i == v.hRow && j == r.col, now);
      }
      v.A = a1;
    }
    c.restore();
    drawNoirRail(v, c);
  }

  static void drawNoirTile(VanillaView v, Canvas c, HashMap<Item, Spring> m, Item it, float x, float y, boolean foc, long now) {
    Spring s = m.get(it); if (s == null) { s = new Spring(1, 300, 22, .0005f); m.put(it, s); }
    s.set(foc ? 1.07f : 1f); if (v.reduced) s.snap(s.target); else v.anim |= s.step(v.dt);
    float sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .07f)), cx = x + 160, cy = y + 90;
    c.save(); c.scale(sc, sc, cx, cy);
    R.set(x, y, x + 320, y + 180);
    v.pF.setColor(v.mul(0xFF121215, 1)); c.drawRoundRect(R, 12, 12, v.pF);
    if (it.anim) {
      R2.set(cx - 46, y + 22, cx + 46, y + 114);
      Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, (int) (255 * v.A), now, v.reduced);
      if (!v.reduced) v.anim = true;
      v.text(c, it.label, cx, y + 154, 22, v.tMed, 0xFFF4F1EA, 1, .02f);
    } else if (it.banner != null) {
      if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
      M.setScale(320f / it.banner.getWidth(), 180f / it.banner.getHeight()); M.postTranslate(x, y); it.shader.setLocalMatrix(M);
      v.pG.setShader(it.shader); v.pG.setAlpha((int) ((180 + 75 * k) * v.A));
      c.drawRoundRect(R, 12, 12, v.pG); v.pG.setShader(null);
    } else if (it.kind == 1) {
      v.text(c, v.fit(it.label, 280, 42, v.tBold, -.03f), cx, cy + 8, 42, v.tBold, foc ? 0xFFF5A623 : 0xFFEAE5DC, 1, -.03f);
      v.text(c, it.sub.toUpperCase(Locale.US), cx, y + 150, 14, v.tMono, 0xFF8C877E, 1, .2f);
    } else {
      if (it.icon != null) { R2.set(cx - 42, y + 26, cx + 42, y + 110); v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * v.A)); c.drawBitmap(it.icon, null, R2, v.pB); }
      v.text(c, v.fit(it.label, 280, 22, v.tMed, 0), cx, y + 154, 22, v.tMed, 0xFFF4F1EA, 1, 0);
    }
    v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(foc ? 2.5f : 1f);
    v.pF.setColor(foc ? v.mul(0xFFF5A623, k) : v.mul(0x28F4F1EA, 1));
    c.drawRoundRect(R, 12, 12, v.pF); v.pF.setStyle(Paint.Style.FILL);
    if (k > .02f) { v.pF.setColor(v.mul(0xFFF5A623, k)); c.drawRect(cx - 34 * k, y + 190, cx + 34 * k, y + 193.5f, v.pF); }
    c.restore();
  }

  static void drawNoirRail(VanillaView v, Canvas c) {
    v.pF.setColor(0xFA060608); c.drawRect(0, 0, 126, 1080, v.pF);
    Gfx.logo(c, 63, 74, 44, 0xFFF5A623, v.pI);
    String[] icons = {"home", "grid", "search", "gear", "cc"};
    boolean rf = v.zone == 0 && v.overlay == 0;
    for (int i = 0; i < icons.length; i++) {
      float cy = 280 + i * 116;
      boolean active = (i == v.tab && i < 4) || (rf && v.bar == i);
      boolean focused = rf && v.bar == i;
      if (focused) {
        v.pF.setColor(0xFFF5A623); c.drawRoundRect(0, cy - 26, 5, cy + 26, 3, 3, v.pF);
        v.pF.setColor(0x22F5A623); c.drawCircle(63, cy, 34, v.pF);
      } else if (i == v.tab && i < 4) {
        v.pF.setColor(0xFFF5A623); c.drawCircle(12, cy, 3.5f, v.pF);
      }
      Gfx.icon(c, icons[i], 63, cy, 30, focused ? 0xFFF5A623 : active ? 0xFFF4F1EA : 0xFF6B6760, v.pI);
    }
  }

  // =========================================================================
  // 5. PS XMB (PlayStation CrossMediaBar + Live Animated Silk Waves!)
  // =========================================================================

  static void drawXmbHome(VanillaView v, Canvas c) {
    long now = SystemClock.uptimeMillis();
    float T = v.reduced ? 0f : now / 1000f;
    if (!v.reduced) v.anim = true;

    // 3 flowing translucent silk XMB wave ribbons drifting gently across screen
    for (int w = 0; w < 3; w++) {
      P.reset();
      float baseY = 480 + w * 72;
      P.moveTo(0, 1080);
      for (int i = 0; i <= 32; i++) {
        float u = i / 32f, x = u * 1920f;
        float y = baseY + (float) Math.sin(u * 4.2 + T * (0.45f + w * 0.14f) + w * 1.9) * (62 + w * 18)
          + (float) Math.cos(u * 2.1 - T * 0.28f + w) * 34;
        P.lineTo(x, y);
      }
      P.lineTo(1920, 1080); P.close();
      v.pF.setAlpha(255);
      v.pF.setShader(new LinearGradient(0, baseY - 90, 0, baseY + 220,
        ((int) (36 - w * 7) << 24) | 0x8CE2FF, 0x000A2644, Shader.TileMode.CLAMP));
      c.drawPath(P, v.pF); v.pF.setShader(null);
    }

    // Minimalist clock & status top-right (classic XMB corner box)
    Date d = new Date();
    String clk = new SimpleDateFormat(v.h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
    String dt = new SimpleDateFormat("M/d", Locale.getDefault()).format(d);
    R.set(1640, 44, 1860, 104);
    v.pF.setColor(0x20FFFFFF); c.drawRoundRect(R, 12, 12, v.pF);
    v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.2f); v.pF.setColor(0x40FFFFFF);
    c.drawRoundRect(R, 12, 12, v.pF); v.pF.setStyle(Paint.Style.FILL);
    v.text(c, dt + "   " + clk, R.centerX(), R.centerY() + 9, 25, v.tMed, 0xFFF2F8FF, 1, .02f);

    // Build XMB Horizontal Categories: [rows..., Search, Settings, Control Center]
    int nRows = v.rows.size();
    int totalCats = nRows + 3;
    float focusX = 480f, barY = 310f;

    // Horizontal XMB Category Bar (gliding smoothly across focusX = 480)
    for (int i = 0; i < totalCats; i++) {
      float dx = i - v.xmbCatX.x;
      float cx = focusX + dx * 224f;
      if (cx < -120 || cx > 2040) continue;
      boolean isCur = Math.abs(dx) < .45f;
      float sc = isCur ? 1.24f : 0.88f;
      float al = Math.max(0.25f, Math.min(1f, 1.05f - Math.abs(dx) * 0.22f));
      String catIcon = i < nRows ? xmbRowIcon(v.rows.get(i).title) : (i == nRows ? "search" : i == nRows + 1 ? "gear" : "cc");
      String catName = i < nRows ? v.rows.get(i).title : (i == nRows ? "Search" : i == nRows + 1 ? "Settings" : "Control");
      c.save(); c.scale(sc, sc, cx, barY);
      if (isCur) {
        v.pF.setAlpha(255);
        v.pF.setShader(new RadialGradient(cx, barY, 72, 0x5556CCF2, 0x0056CCF2, Shader.TileMode.CLAMP));
        c.drawCircle(cx, barY, 72, v.pF); v.pF.setShader(null);
      }
      Gfx.icon(c, catIcon, cx, barY, 54, ((int) (255 * al) << 24) | 0xFFFFFF, v.pI);
      c.restore();
      v.text(c, catName, cx, barY + 72, isCur ? 22 : 18, isCur ? v.tBold : v.tReg,
        ((int) ((isCur ? 255 : 145) * al) << 24) | 0xE8F6FF, 1, .02f);
    }

    // Vertical XMB Item Column intersecting right at x = 480!
    int catIdx = Math.max(0, Math.min(totalCats - 1, v.xmbCat));
    if (catIdx < nRows) {
      VanillaView.Row r = v.rows.get(catIdx);
      float focusY = 560f;
      c.save(); c.clipRect(240, 416, 1860, 976);
      for (int j = 0; j < r.items.size(); j++) {
        float dy = j - v.xmbRowY.x;
        float cy = focusY + dy * 158f;
        if (cy < 320 || cy > 1140) continue;
        Item it = r.items.get(j);
        boolean isFoc = Math.abs(dy) < .45f && v.overlay == 0;
        float dist = Math.abs(dy);
        float al = Math.max(0f, Math.min(1f, 1.05f - dist * 0.28f));
        if (al < .03f) continue;
        float sz = isFoc ? 124f : 86f;
        int ia = (int) (255 * al * v.A);

        if (isFoc) {
          v.pF.setAlpha(255);
          v.pF.setShader(new RadialGradient(focusX, cy, 118, 0x5856CCF2, 0x0056CCF2, Shader.TileMode.CLAMP));
          c.drawCircle(focusX, cy, 118, v.pF); v.pF.setShader(null);
        }
        R.set(focusX - sz / 2f, cy - sz / 2f, focusX + sz / 2f, cy + sz / 2f);
        c.save(); P.reset(); P.addRoundRect(R, sz * .22f, sz * .22f, Path.Direction.CW); c.clipPath(P);
        if (it.anim) {
          v.pF.setColor((ia << 24) | 0x0A1517); c.drawRect(R, v.pF);
          float pad = sz * .12f; R2.set(R.left + pad, R.top + pad, R.right - pad, R.bottom - pad);
          Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, ia, now, v.reduced);
        } else if (it.icon != null) {
          v.pB.setColorFilter(null); v.pB.setAlpha(ia); c.drawBitmap(it.icon, null, R, v.pB);
        } else if (it.banner != null) {
          v.pB.setColorFilter(null); v.pB.setAlpha(ia); c.drawBitmap(it.banner, null, R, v.pB);
        } else {
          v.pF.setColor((ia << 24) | 0x16385C); c.drawRect(R, v.pF);
          Gfx.icon(c, "tv", focusX, cy, sz * .5f, (ia << 24) | 0xFFFFFF, v.pI);
        }
        c.restore();

        // Crisp title & metadata beside the icon (classic XMB vertical text alignment!)
        float tx = focusX + 94f;
        v.text(c, v.fit(it.label, 940, isFoc ? 38 : 26, isFoc ? v.tBold : v.tReg, -.01f),
          tx, cy + (isFoc ? 4 : 9), isFoc ? 38 : 26, isFoc ? v.tBold : v.tReg, (ia << 24) | 0xF5FBFF, 0, -.01f);
        if (isFoc) {
          v.text(c, v.meta(it).toUpperCase(Locale.US), tx + 2, cy + 38, 15, v.tMono, ((int) (ia * .75f) << 24) | 0x9ADFFF, 0, .18f);
        }
      }
      c.restore();
    } else {
      // Utility XMB Column (Search / Settings / Control Center)
      String msg = catIdx == nRows ? "Press OK to search all apps" : catIdx == nRows + 1 ? "Press OK to open Settings" : "Press OK to open Control Center";
      v.text(c, msg, focusX + 94, 568, 30, v.tMed, 0xDDF0FAFF, 0, 0);
    }

    // Subtle bottom key legend
    v.text(c, "◄►  CATEGORY      ·      ▲▼  SELECT      ·      OK  OPEN      ·      MENU  OPTIONS", 960, 1034, 14, v.tMono, 0x80B8E4FF, 1, .18f);
  }

  static String xmbRowIcon(String title) {
    if ("Favorites".equals(title)) return "star";
    if ("Recent".equals(title)) return "play";
    if ("Inputs".equals(title)) return "tv";
    return "grid";
  }

  // =========================================================================
  // 6. RETRO CRT (90s Broadcast Phosphor Monitor + Scanlines + Arcade Carts)
  // =========================================================================

  static void drawRetroHome(VanillaView v, Canvas c) {
    long now = SystemClock.uptimeMillis();
    Item h = v.hero;
    VanillaView.Row fr = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));
    boolean blink = (now / 600) % 2 == 0;
    if (!v.reduced) v.anim = true;

    // Top CRT Broadcast OSD bar
    v.pF.setColor(0xFF39FF88); if (blink) c.drawCircle(92, 168, 6.5f, v.pF);
    v.text(c, "CH-0" + (v.hRow + 1) + "  //  " + (fr != null ? fr.title.toUpperCase(Locale.US) : "READY"), 114, 175, 18, v.tMono, 0xFF39FF88, 0, .18f);
    Date d = new Date();
    String ts = new SimpleDateFormat(v.h24 ? "HH:mm:ss" : "h:mm:ss a", Locale.getDefault()).format(d);
    v.text(c, "1080P  60HZ  //  " + ts, 1840, 175, 18, v.tMono, 0xFF38F9FF, 2, .16f);

    // Double phosphor hairline rule
    v.pF.setColor(0x5539FF88); c.drawRect(76, 198, 1844, 200, v.pF);
    v.pF.setColor(0x2838F9FF); c.drawRect(76, 204, 1844, 205.5f, v.pF);

    // Hero Left Terminal Block
    v.text(c, "> " + v.fit(h == null ? "VANILLA_OS" : h.label.toUpperCase(Locale.US), 1040, 74, v.tMono, -.02f), 76, 318, 74, v.tMono, 0xFFE8FFF2, 0, -.02f);
    v.text(c, "[ " + (h == null ? "SYSTEM" : v.meta(h).toUpperCase(Locale.US)) + " ]", 82, 376, 20, v.tMono, 0xFF38F9FF, 0, .16f);
    v.text(c, "EXEC: [OK]   OPTIONS: [MENU]   NAV: [D-PAD]", 82, 444, 15, v.tMono, 0x9939FF88, 0, .18f);

    // Right Phosphor Monitor Box
    if (h != null) {
      R.set(1330, 232, 1840, 488);
      v.pF.setColor(0xDD06120F); c.drawRoundRect(R, 8, 8, v.pF);
      c.save(); P.reset(); P.addRoundRect(R, 8, 8, Path.Direction.CW); c.clipPath(P);
      if (h.anim) {
        R2.set(R.centerX() - 84, R.centerY() - 84, R.centerX() + 84, R.centerY() + 84);
        Gfx.drawCompass(v.ctx(), c, h.icon, R2, v.pB, null, 255, now, v.reduced);
      } else if (h.big != null || h.banner != null) {
        v.pB.setColorFilter(null); v.pB.setAlpha(230); c.drawBitmap(h.big != null ? h.big : h.banner, null, R, v.pB);
      } else if (h.icon != null) {
        R2.set(R.centerX() - 74, R.centerY() - 74, R.centerX() + 74, R.centerY() + 74);
        v.pB.setColorFilter(null); v.pB.setAlpha(240); c.drawBitmap(h.icon, null, R2, v.pB);
      }
      // Subtle scanline overlay on monitor preview
      v.pF.setColor(0x22000000); for (float sy = R.top; sy < R.bottom; sy += 6) c.drawRect(R.left, sy, R.right, sy + 2, v.pF);
      c.restore();
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.2f); v.pF.setColor(0xAA39FF88);
      c.drawRoundRect(R, 8, 8, v.pF); v.pF.setStyle(Paint.Style.FILL);
    }

    // Cartridge Rows
    c.save(); c.clipRect(0, 520, 1920, 1080);
    for (int i = 0; i < v.rows.size(); i++) {
      VanillaView.Row r = v.rows.get(i);
      float y = 588 + i * 296 - v.hY.x; if (y > 1100 || y < 220) continue;
      float a1 = v.A; v.A *= y < 588 ? Math.max(0, 1 - (588 - y) / 240f) : 1;
      v.anim |= r.sx.step(v.reduced ? 1 : v.dt);
      v.text(c, "// " + r.title.toUpperCase(Locale.US), 80, y - 22, 16, v.tMono, i == v.hRow && v.zone == 1 ? 0xFF39FF88 : 0x6639FF88, 0, .2f);
      for (int j = 0; j < r.items.size(); j++) {
        float x = 80 + j * 360 - r.sx.x; if (x > 1940 || x < -340) continue;
        drawRetroTile(v, c, r.sc, r.items.get(j), x, y, v.zone == 1 && v.overlay == 0 && i == v.hRow && j == r.col, now);
      }
      v.A = a1;
    }
    c.restore();
  }

  static void drawRetroTile(VanillaView v, Canvas c, HashMap<Item, Spring> m, Item it, float x, float y, boolean foc, long now) {
    Spring s = m.get(it); if (s == null) { s = new Spring(1, 320, 22, .0005f); m.put(it, s); }
    s.set(foc ? 1.075f : 1f); if (v.reduced) s.snap(s.target); else v.anim |= s.step(v.dt);
    float sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .075f)), cx = x + 160, cy = y + 90;
    c.save(); c.scale(sc, sc, cx, cy);
    R.set(x, y, x + 320, y + 180);
    if (foc && Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(28, 0, 0, 0x8839FF88);
    v.pF.setColor(v.mul(0xFF0A1713, 1)); c.drawRoundRect(R, 8, 8, v.pF); v.pF.clearShadowLayer();
    c.save(); P.reset(); P.addRoundRect(R, 8, 8, Path.Direction.CW); c.clipPath(P);
    if (it.anim) {
      R2.set(cx - 46, y + 22, cx + 46, y + 114);
      Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, (int) (255 * v.A), now, v.reduced);
      v.text(c, it.label.toUpperCase(Locale.US), cx, y + 154, 18, v.tMono, 0xFF39FF88, 1, .1f);
    } else if (it.banner != null) {
      v.pB.setColorFilter(null); v.pB.setAlpha((int) ((190 + 65 * k) * v.A)); c.drawBitmap(it.banner, null, R, v.pB);
    } else {
      if (it.icon != null) { R2.set(cx - 42, y + 24, cx + 42, y + 108); v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * v.A)); c.drawBitmap(it.icon, null, R2, v.pB); }
      v.text(c, v.fit(it.label.toUpperCase(Locale.US), 280, 18, v.tMono, .08f), cx, y + 152, 18, v.tMono, 0xFFD2FFE4, 1, .08f);
    }
    c.restore();
    v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(foc ? 3f : 1.3f);
    v.pF.setColor(foc ? v.mul(0xFF39FF88, 1) : v.mul(0x4439FF88, 1));
    c.drawRoundRect(R, 8, 8, v.pF); v.pF.setStyle(Paint.Style.FILL);
    c.restore();
  }

  // =========================================================================
  // 7. NORDIC MIST (Warm Alabaster-Linen Daylight Editorial Gallery + Terracotta)
  // =========================================================================

  static void drawNordicHome(VanillaView v, Canvas c) {
    long now = SystemClock.uptimeMillis();
    Item h = v.hero;
    VanillaView.Row fr = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));
    float f = v.heroF.x;

    // Clean warm architectural hairline beneath header
    v.pF.setColor(0x18262420); c.drawRect(80, 134, 1840, 135.5f, v.pF);

    // Editorial daylight hero: generous calm breathing room + warm terracotta accent
    float a0 = v.A; v.A *= .35f + .65f * f;
    if (fr != null) v.text(c, fr.title.toUpperCase(Locale.US) + "   —   " + String.format(Locale.US, "%02d / %02d", fr.col + 1, fr.items.size()), 80, 212, 15, v.tMono, 0xFFD96B43, 0, .22f);
    v.text(c, v.fit(h == null ? "vanillaOS" : h.label, 980, 96, v.tBold, -.035f), 76, 322 + (1 - f) * 14, 96, v.tBold, 0xFF232523, 0, -.035f);
    v.text(c, h == null ? "" : v.meta(h), 80, 382, 26, v.tReg, 0xFF706C64, 0, 0);
    v.A = a0;
    v.pF.setColor(0xFFD96B43); c.drawRoundRect(80, 424, 148, 429, 3, 3, v.pF);
    v.text(c, "OK  OPEN        MENU  OPTIONS", 168, 432, 14, v.tMono, 0xFF7B766E, 0, .2f);

    // Warm matte framed hero artwork card on right
    if (h != null) {
      R.set(1260, 174, 1840, 496);
      if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(42, 0, 18, 0x26382C1E);
      v.pF.setColor(0xFFFCFBF8); c.drawRoundRect(R, 28, 28, v.pF); v.pF.clearShadowLayer();
      c.save(); P.reset(); P.addRoundRect(R, 28, 28, Path.Direction.CW); c.clipPath(P);
      if (h.anim) {
        v.pF.setColor(0xFF0E1B1C); c.drawRect(R, v.pF);
        R2.set(R.centerX() - 88, R.centerY() - 88, R.centerX() + 88, R.centerY() + 88);
        Gfx.drawCompass(v.ctx(), c, h.icon, R2, v.pB, null, (int) (255 * f), now, v.reduced);
        if (!v.reduced) v.anim = true;
      } else if (h.big != null || h.banner != null) {
        v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * f)); c.drawBitmap(h.big != null ? h.big : h.banner, null, R, v.pB);
      } else if (h.icon != null) {
        R2.set(R.centerX() - 82, R.centerY() - 82, R.centerX() + 82, R.centerY() + 82);
        v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * f)); c.drawBitmap(h.icon, null, R2, v.pB);
      }
      c.restore();
    }

    // Airy warm matte cards
    c.save(); c.clipRect(0, 534, 1920, 1080);
    for (int i = 0; i < v.rows.size(); i++) {
      VanillaView.Row r = v.rows.get(i);
      float y = 598 + i * 298 - v.hY.x; if (y > 1100 || y < 220) continue;
      float a1 = v.A; v.A *= y < 598 ? Math.max(0, 1 - (598 - y) / 240f) : 1;
      v.anim |= r.sx.step(v.reduced ? 1 : v.dt);
      v.text(c, r.title.toUpperCase(Locale.US), 80, y - 24, 15, v.tMono, i == v.hRow && v.zone == 1 ? 0xFFD96B43 : 0xFF8B857B, 0, .22f);
      for (int j = 0; j < r.items.size(); j++) {
        float x = 80 + j * 360 - r.sx.x; if (x > 1940 || x < -340) continue;
        drawNordicTile(v, c, r.sc, r.items.get(j), x, y, v.zone == 1 && v.overlay == 0 && i == v.hRow && j == r.col, now);
      }
      v.A = a1;
    }
    c.restore();
  }

  static void drawNordicTile(VanillaView v, Canvas c, HashMap<Item, Spring> m, Item it, float x, float y, boolean foc, long now) {
    Spring s = m.get(it); if (s == null) { s = new Spring(1, 300, 22, .0005f); m.put(it, s); }
    s.set(foc ? 1.08f : 1f); if (v.reduced) s.snap(s.target); else v.anim |= s.step(v.dt);
    float sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .08f)), cx = x + 160, cy = y + 90;
    c.save(); c.scale(sc, sc, cx, cy);
    R.set(x, y, x + 320, y + 180);
    if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(16 + 26 * k, 0, 8 + 12 * k, ((int) ((24 + 28 * k) * v.A) << 24) | 0x382818);
    v.pF.setColor(v.mul(0xFFFCFBF8, 1)); c.drawRoundRect(R, 24, 24, v.pF); v.pF.clearShadowLayer();
    c.save(); P.reset(); P.addRoundRect(R, 24, 24, Path.Direction.CW); c.clipPath(P);
    if (it.anim) {
      v.pF.setColor(0xFF0E1B1C); c.drawRect(R, v.pF);
      R2.set(cx - 46, y + 22, cx + 46, y + 114);
      Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, (int) (255 * v.A), now, v.reduced);
      if (!v.reduced) v.anim = true;
      v.text(c, it.label, cx, y + 154, 22, v.tMed, 0xFFF5F1EA, 1, 0);
    } else if (it.banner != null) {
      v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * v.A)); c.drawBitmap(it.banner, null, R, v.pB);
    } else {
      if (it.icon != null) { R2.set(cx - 44, y + 24, cx + 44, y + 112); v.pB.setColorFilter(null); v.pB.setAlpha((int) (255 * v.A)); c.drawBitmap(it.icon, null, R2, v.pB); }
      v.text(c, v.fit(it.label, 280, 22, v.tMed, 0), cx, y + 154, 22, v.tMed, 0xFF262926, 1, 0);
    }
    c.restore();
    if (k > .02f) {
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.6f); v.pF.setColor(v.mul(0xFFD96B43, k));
      c.drawRoundRect(R, 24, 24, v.pF); v.pF.setStyle(Paint.Style.FILL);
      v.pF.setColor(v.mul(0xFFD96B43, k)); c.drawRoundRect(cx - 28 * k, y + 190, cx + 28 * k, y + 194, 2, 2, v.pF);
    }
    c.restore();
  }

  // =========================================================================
  // 8. LIVE MINIATURE STYLE PREVIEWS FOR ALL 8 STYLES (Settings -> Style)
  // =========================================================================

  static void drawStylePreview(VanillaView v, Canvas c, RectF box, int st) {
    c.save();
    P.reset(); P.addRoundRect(box, 26, 26, Path.Direction.CW);
    c.clipPath(P);
    v.pF.setAlpha(255); v.pF.setStyle(Paint.Style.FILL); v.pF.setShader(null);
    float x = box.left, y = box.top, w = box.width(), h = box.height();

    if (st == Style.VANILLA) {
      v.pF.setShader(new LinearGradient(x, y, x + w, y + h, v.dark ? 0xFF14151A : 0xFFF4F5F8, v.dark ? 0xFF07080B : 0xFFDFE2EA, Shader.TileMode.CLAMP));
      c.drawRect(box, v.pF); v.pF.setShader(null);
      R.set(x + w * .30f, y + 18, x + w * .70f, y + 40); v.pF.setColor(v.dark ? 0x33FFFFFF : 0xBBFFFFFF); c.drawRoundRect(R, 11, 11, v.pF);
      R.set(x + w * .56f, y + 54, x + w * .93f, y + 148); v.pF.setColor(v.dark ? 0x26FFFFFF : 0xCCFFFFFF); c.drawRoundRect(R, 14, 14, v.pF);
      v.text(c, "vanillaOS", x + 28, y + 112, 34, v.tBold, v.dark ? 0xFFFFFFFF : 0xFF111318, 0, -.03f);
      for (int i = 0; i < 4; i++) {
        R.set(x + 28 + i * 116, y + 174, x + 28 + i * 116 + 102, y + 230);
        v.pF.setColor(i == 0 ? (v.dark ? 0xFFFFFFFF : 0xFF111318) : (v.dark ? 0x22FFFFFF : 0xAAFFFFFF)); c.drawRoundRect(R, 10, 10, v.pF);
      }
    } else if (st == Style.APPLE_TV) {
      v.pF.setShader(new LinearGradient(x, y, x + w, y + h, new int[]{0xFF284366, 0xFF152030, 0xFF0C0F16}, new float[]{0, .55f, 1}, Shader.TileMode.CLAMP));
      c.drawRect(box, v.pF); v.pF.setShader(null);
      // Mini tvOS status pill top-right
      R.set(x + w - 122, y + 14, x + w - 18, y + 34); v.pF.setColor(0x88384252); c.drawRoundRect(R, 10, 10, v.pF);
      v.text(c, "tvOS", x + 28, y + 72, 34, v.tBold, 0xFFFFFFFF, 0, -.03f);
      // Frosted dock pill tray with 6 colorful tiles
      R.set(x + 20, y + 146, x + w - 20, y + 216); v.pF.setColor(0x70283040); c.drawRoundRect(R, 18, 18, v.pF);
      int[] tc = {0xFF141820, 0xFFFF375F, 0xFFFFFFFF, 0xFF34C759, 0xFFFA2D48, 0xFF0A0A0E};
      for (int i = 0; i < 6; i++) {
        R.set(x + 32 + i * 78, y + 160, x + 32 + i * 78 + 68, y + 202);
        v.pF.setColor(tc[i]); c.drawRoundRect(R, 9, 9, v.pF);
      }
      // Peeking second row at bottom edge
      for (int i = 0; i < 6; i++) {
        R.set(x + 32 + i * 78, y + 230, x + 32 + i * 78 + 68, y + 260);
        v.pF.setColor(0x66405070); c.drawRoundRect(R, 8, 8, v.pF);
      }
    } else if (st == Style.WII) {
      v.pF.setColor(0xFFECEEF1); c.drawRect(box, v.pF);
      v.pF.setColor(0x168090A4); for (float sy = y; sy < y + h; sy += 6) c.drawRect(x, sy, x + w, sy + 2, v.pF);
      for (int r = 0; r < 3; r++) for (int col = 0; col < 4; col++) {
        R.set(x + 42 + col * 106, y + 20 + r * 52, x + 42 + col * 106 + 94, y + 20 + r * 52 + 44);
        v.pF.setColor(r == 0 && col == 0 ? 0xFF0E2428 : 0xFFFFFFFF); c.drawRoundRect(R, 8, 8, v.pF);
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(r == 0 && col == 0 ? 2.5f : 1.2f);
        v.pF.setColor(r == 0 && col == 0 ? 0xFF22A9F5 : 0xFFB0B7C2); c.drawRoundRect(R, 8, 8, v.pF); v.pF.setStyle(Paint.Style.FILL);
      }
      Path wv = new Path();
      wv.moveTo(x, y + 190); wv.lineTo(x + w * .2f, y + 190); wv.cubicTo(x + w * .3f, y + 190, x + w * .34f, y + 216, x + w * .44f, y + 216);
      wv.lineTo(x + w * .56f, y + 216); wv.cubicTo(x + w * .66f, y + 216, x + w * .7f, y + 190, x + w * .8f, y + 190);
      wv.lineTo(x + w, y + 190); wv.lineTo(x + w, y + h); wv.lineTo(x, y + h); wv.close();
      v.pF.setColor(0xFFD6DAE0); c.drawPath(wv, v.pF);
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.5f); v.pF.setColor(0xFF38B8FA); c.drawPath(wv, v.pF); v.pF.setStyle(Paint.Style.FILL);
      v.pF.setColor(0xFFFFFFFF); c.drawCircle(x + 48, y + 224, 18, v.pF); c.drawCircle(x + w - 48, y + 224, 18, v.pF);
    } else if (st == Style.CAROUSEL_FLAT || st == Style.CAROUSEL_3D) {
      v.pF.setColor(0xFF07090E); c.drawRect(box, v.pF);
      // Soft radial icon bloom behind center
      v.pF.setShader(new RadialGradient(x + w / 2f, y + 104, 150, 0x6629DFEB, 0x0007090E, Shader.TileMode.CLAMP));
      c.drawCircle(x + w / 2f, y + 104, 150, v.pF); v.pF.setShader(null);
      v.text(c, "vanillaOS", x + 22, y + 34, 17, v.tBold, 0xFFFFFFFF, 0, -.02f);
      int[] cols = {0xFF22C55E, 0xFFEF4444, 0xFF2563EB, 0xFF0E2528, 0xFF10B981, 0xFF9333EA, 0xFF0EA5E9};
      for (int i = -3; i <= 3; i++) {
        boolean mid = i == 0;
        float sc = st == Style.CAROUSEL_3D ? (1f / (1f + Math.abs(i) * 0.14f)) : (mid ? 1.24f : 0.92f);
        float sz = (mid ? 60f : 46f) * (st == Style.CAROUSEL_3D ? sc : 1f);
        float cx = x + w / 2f + i * 64f;
        float cy = y + (st == Style.CAROUSEL_3D ? (182f + i * i * 3.0f) : (186f - (mid ? 5 : 0)));
        if (mid) {
          v.pF.setShader(new RadialGradient(cx, cy, 52, 0x999CF0F8, 0x00000000, Shader.TileMode.CLAMP));
          c.drawCircle(cx, cy, 52, v.pF); v.pF.setShader(null);
        }
        R.set(cx - sz / 2f, cy - sz / 2f, cx + sz / 2f, cy + sz / 2f);
        v.pF.setColor(cols[i + 3]); c.drawRoundRect(R, sz * .24f, sz * .24f, v.pF);
      }
    } else if (st == Style.NOIR) {
      v.pF.setColor(0xFF060608); c.drawRect(box, v.pF);
      v.pF.setShader(new RadialGradient(x + w * .8f, y + h * .25f, w * .55f, 0x40F5A623, 0x00F5A623, Shader.TileMode.CLAMP));
      c.drawRect(box, v.pF); v.pF.setShader(null);
      v.pF.setColor(0x24F4F1EA); c.drawRect(x + 44, y, x + 45.5f, y + h, v.pF);
      v.pF.setColor(0xFFF5A623); c.drawCircle(x + 22, y + 64, 6, v.pF);
      v.text(c, "NOIR", x + 68, y + 108, 36, v.tBold, 0xFFF4F1EA, 0, -.03f);
      v.pF.setColor(0xFFF5A623); c.drawRect(x + 68, y + 122, x + 112, y + 125, v.pF);
      for (int i = 0; i < 4; i++) {
        R.set(x + 68 + i * 112, y + 166, x + 68 + i * 112 + 98, y + 222);
        v.pF.setColor(0xFF141418); c.drawRoundRect(R, 7, 7, v.pF);
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(i == 0 ? 2 : 1);
        v.pF.setColor(i == 0 ? 0xFFF5A623 : 0x26F4F1EA); c.drawRoundRect(R, 7, 7, v.pF); v.pF.setStyle(Paint.Style.FILL);
      }
    } else if (st == Style.XMB) {
      v.pF.setShader(new LinearGradient(x, y, x + w, y + h, 0xFF06162E, 0xFF0D3358, Shader.TileMode.CLAMP));
      c.drawRect(box, v.pF); v.pF.setShader(null);
      // Silk wave hint
      Path sw = new Path(); sw.moveTo(x, y + 160); sw.cubicTo(x + w * .35f, y + 90, x + w * .65f, y + 210, x + w, y + 120);
      sw.lineTo(x + w, y + h); sw.lineTo(x, y + h); sw.close();
      v.pF.setColor(0x2856CCF2); c.drawPath(sw, v.pF);
      for (int i = 0; i < 5; i++) { v.pF.setColor(i == 1 ? 0xFFFFFFFF : 0x66FFFFFF); c.drawCircle(x + 80 + i * 86, y + 72, i == 1 ? 15 : 10, v.pF); }
      for (int j = 0; j < 3; j++) { R.set(x + 148, y + 112 + j * 42, x + 184, y + 144 + j * 42); v.pF.setColor(j == 0 ? 0xFF56CCF2 : 0x44FFFFFF); c.drawRoundRect(R, 7, 7, v.pF); }
      v.text(c, "XMB", x + 202, y + 136, 22, v.tBold, 0xFFFFFFFF, 0, 0);
    } else if (st == Style.RETRO) {
      v.pF.setColor(0xFF06120E); c.drawRect(box, v.pF);
      v.pF.setColor(0x2239FF88); for (float sy = y; sy < y + h; sy += 6) c.drawRect(x, sy, x + w, sy + 1.5f, v.pF);
      v.text(c, "> CRT-90", x + 28, y + 74, 28, v.tMono, 0xFF39FF88, 0, .06f);
      v.pF.setColor(0x5539FF88); c.drawRect(x + 28, y + 92, x + w - 28, y + 94, v.pF);
      for (int i = 0; i < 4; i++) {
        R.set(x + 28 + i * 116, y + 148, x + 28 + i * 116 + 102, y + 216);
        v.pF.setColor(0xFF0A1D16); c.drawRoundRect(R, 5, 5, v.pF);
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(i == 0 ? 2.5f : 1);
        v.pF.setColor(i == 0 ? 0xFF39FF88 : 0x4439FF88); c.drawRoundRect(R, 5, 5, v.pF); v.pF.setStyle(Paint.Style.FILL);
      }
    } else { // Nordic Mist
      v.pF.setShader(new LinearGradient(x, y, x, y + h, 0xFFF7F4EE, 0xFFE6DFD2, Shader.TileMode.CLAMP));
      c.drawRect(box, v.pF); v.pF.setShader(null);
      v.text(c, "Nordic", x + 32, y + 84, 34, v.tBold, 0xFF232523, 0, -.03f);
      v.pF.setColor(0xFFD96B43); c.drawRoundRect(x + 32, y + 98, x + 84, y + 102, 2, 2, v.pF);
      for (int i = 0; i < 4; i++) {
        R.set(x + 32 + i * 116, y + 150, x + 32 + i * 116 + 102, y + 220);
        v.pF.setColor(0xFFFCFBF8); c.drawRoundRect(R, 12, 12, v.pF);
        if (i == 0) { v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2); v.pF.setColor(0xFFD96B43); c.drawRoundRect(R, 12, 12, v.pF); v.pF.setStyle(Paint.Style.FILL); }
      }
    }

    c.restore();
    v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.5f);
    v.pF.setColor(v.mul(v.cFg, .16f)); c.drawRoundRect(box, 26, 26, v.pF);
    v.pF.setStyle(Paint.Style.FILL);
  }
}
