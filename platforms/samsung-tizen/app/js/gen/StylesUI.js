// Generated from StylesUI.java by tools/j2js.py — do not edit; put changes in overrides.js.
var StylesUI = (function () {
  const $S = {};
  let R = new RectF(), R2 = new RectF();
  let P = new Path();
  let M = new Matrix();
  let CAM = new Camera();
  let WII_GX0 = 154.0, WII_GY0 = 72.0, WII_CW = 376.0, WII_CH = 198.0, WII_GAPX = 34.0, WII_GAPY = 26.0;
  let WII_PAGE_STRIDE = 1666.0;
  let wiiDockBmp = null, wiiEmptyBmp = null, wiiOrbBmp = null, wiiSdBmp = null, wiiPillBmp = null, wiiPrevBgBmp = null;
  let lastClkTick = -1;
  let lastClk24 = false;
  let cachedWiiTime = "12:00", cachedWiiAmPm = "", cachedWiiDate = "Mon 1/1", cachedTvTime = "12:00";
  let TVOS_SPECULAR = new RadialGradient(0, 0, 1, [0x58FFFFFF, 0x16FFFFFF, 0x00FFFFFF], [0.0, .48, 1.0], Shader.TileMode.CLAMP);
  let TVOS_VIG_L = new LinearGradient(0, 0, 960, 0, (0xB8090B0F|0), 0x00090B0F, Shader.TileMode.CLAMP);
  let TVOS_VIG_B = new LinearGradient(0, 420, 0, 1080, 0x00090B10, (0xF20B0E14|0), Shader.TileMode.CLAMP);
  function refreshClockCache(now, h24) {
      let t = now / 650;
      if (t == lastClkTick && h24 == lastClk24) return;
      lastClkTick = t; lastClk24 = h24;
      let d = new Date();
      let blink = (t % 2) == 0;
      cachedWiiTime = new SimpleDateFormat(h24 ? (blink ? "HH:mm" : "HH mm") : (blink ? "h:mm" : "h mm"), Locale.getDefault()).format(d);
      cachedWiiAmPm = h24 ? "" : new SimpleDateFormat("a", Locale.US).format(d).toUpperCase(Locale.US);
      cachedWiiDate = new SimpleDateFormat("EEE M/d", Locale.getDefault()).format(d);
      cachedTvTime = new SimpleDateFormat(h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
    }
  function wiiSlotRect(col, row, pageOffsetX, out) {
      let x = WII_GX0 + col * (WII_CW + WII_GAPX) + pageOffsetX;
      let y = WII_GY0 + row * (WII_CH + WII_GAPY);
      out.set(x, y, x + WII_CW, y + WII_CH);
    }
  function ensureWiiCaches(v) {
      if (wiiDockBmp != null) return;
      let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      let pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);

      // 1. Wavy bottom dock (1920 x 320, drawn at y = 760)
      wiiDockBmp = Bitmap.createBitmap(1920, 320, Bitmap.Config.ARGB_8888);
      let dc = new Canvas(wiiDockBmp);
      let dp = new Path();
      dp.moveTo(0, 10); dp.lineTo(292, 10);
      dp.cubicTo(458, 10, 526, 118, 704, 118);
      dp.lineTo(1216, 118);
      dp.cubicTo(1394, 118, 1462, 10, 1628, 10);
      dp.lineTo(1920, 10); dp.lineTo(1920, 320); dp.lineTo(0, 320); dp.close();
      p.setShader(new LinearGradient(0, 10, 0, 320, [(0xFFD1D5DC|0), (0xFFE3E6EC|0), (0xFFD2D6DD|0)], [0, .38, 1], Shader.TileMode.CLAMP));
      dc.drawPath(dp, p); p.setShader(null);
      dc.save(); dc.clipPath(dp);
      p.setColor(0x16FFFFFF);
      for (let y = 10; y < 320; y += 6) dc.drawRect(0, y, 1920, y + 2, p);
      dc.restore();
      // Recessed circular orb grooves baked into dock
      for (let ox  of  [190.0, 1730.0]) {
        p.setColor((0xFFC4C8D0|0)); dc.drawCircle(ox, 164, 100, p);
        p.setColor((0xFFE7EAEE|0)); dc.drawCircle(ox, 164, 95, p);
      }
      let wv = new Path();
      wv.moveTo(0, 12); wv.lineTo(292, 12);
      wv.cubicTo(458, 12, 526, 120, 704, 120);
      wv.lineTo(1216, 120);
      wv.cubicTo(1394, 120, 1462, 12, 1628, 12); wv.lineTo(1920, 12);
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(11); p.setColor(0x3C35B8FF); dc.drawPath(wv, p);
      p.setStrokeWidth(4.5); p.setColor((0xFF4AC0FA|0)); dc.drawPath(wv, p);
      p.setStyle(Paint.Style.FILL);

      // 2. Empty Wii channel slot (376 x 198)
      wiiEmptyBmp = Bitmap.createBitmap(376, 198, Bitmap.Config.ARGB_8888);
      let ec = new Canvas(wiiEmptyBmp);
      let er = new RectF(1.5, 1.5, 374.5, 196.5);
      p.setColor((0xFFDADCE2|0)); ec.drawRoundRect(er, 24, 24, p);
      let ep = new Path(); ep.addRoundRect(er, 24, 24, Path.Direction.CW);
      ec.save(); ec.clipPath(ep);
      p.setColor(0x1CFFFFFF); for (let y = 0; y < 198; y += 6) ec.drawRect(0, y, 376, y + 2.5, p);
      p.setAlpha(255);
      p.setShader(new LinearGradient(0, 0, 0, 198, [0x42FFFFFF, 0x08FFFFFF, 0x26929AA8], [0, .5, 1], Shader.TileMode.CLAMP));
      ec.drawRect(er, p); p.setShader(null);
      pt.setTypeface(v.tBold); pt.setTextSize(34); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0x287C8594);
      ec.drawText("vanilla", 188, 111, pt);
      ec.restore();
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4); p.setColor((0xFFB3BAC5|0)); ec.drawRoundRect(er, 24, 24, p); p.setStyle(Paint.Style.FILL);

      // 3. Glossy Wii orb sphere (184 x 184)
      wiiOrbBmp = Bitmap.createBitmap(184, 184, Bitmap.Config.ARGB_8888);
      let oc = new Canvas(wiiOrbBmp);
      p.setShader(new LinearGradient(92, 8, 92, 176, [(0xFFFFFFFF|0), (0xFFECEFF4|0), (0xFFD4D9E2|0), (0xFFF5F8FC|0)], [0, .48, .82, 1], Shader.TileMode.CLAMP));
      oc.drawCircle(92, 92, 84, p); p.setShader(null);
      p.setShader(new LinearGradient(92, 22, 92, 86, (0xBBFFFFFF|0), 0x00FFFFFF, Shader.TileMode.CLAMP));
      oc.drawOval(new RectF(36, 22, 148, 86), p); p.setShader(null);
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.5); p.setColor((0xFF66C7F7|0)); oc.drawCircle(92, 92, 84, p); p.setStyle(Paint.Style.FILL);

      // 4. Clipped-corner blue Wii SD Card button (84 x 102)
      wiiSdBmp = Bitmap.createBitmap(84, 102, Bitmap.Config.ARGB_8888);
      let sc = new Canvas(wiiSdBmp);
      let sd = new Path();
      sd.moveTo(24, 5); sd.lineTo(73, 5); sd.quadTo(79, 5, 79, 11); sd.lineTo(79, 91); sd.quadTo(79, 97, 73, 97);
      sd.lineTo(11, 97); sd.quadTo(5, 97, 5, 91); sd.lineTo(5, 24); sd.close();
      p.setColor((0xFF47B9F4|0)); sc.drawPath(sd, p);
      p.setColor((0xFFF6FBFF|0)); sc.drawRoundRect(new RectF(18, 35, 66, 83), 6, 6, p);
      Gfx.icon(sc, "search", 42, 59, 28, (0xFF289DE0|0), p);

      // 5. Glossy Wii preview pill button (470 x 128)
      wiiPillBmp = Bitmap.createBitmap(470, 128, Bitmap.Config.ARGB_8888);
      let pc = new Canvas(wiiPillBmp);
      let pr = new RectF(4, 4, 466, 124);
      p.setShader(new LinearGradient(235, 4, 235, 124, [(0xFFFFFFFF|0), (0xFFF3F6FA|0), (0xFFD9E1EA|0), (0xFFEEF5FB|0)], [0, .45, .86, 1], Shader.TileMode.CLAMP));
      pc.drawRoundRect(pr, 60, 60, p); p.setShader(null);
      p.setShader(new LinearGradient(235, 12, 235, 68, (0xCCFFFFFF|0), 0x00FFFFFF, Shader.TileMode.CLAMP));
      pc.drawRoundRect(new RectF(30, 12, 440, 68), 36, 36, p); p.setShader(null);
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.2); p.setColor((0xFF69C6F5|0)); pc.drawRoundRect(pr, 60, 60, p); p.setStyle(Paint.Style.FILL);

      // 6. Preview modal backdrop (916 x 506 = half-res 2x scaled cleanly in 1 drawBitmap!)
      wiiPrevBgBmp = Bitmap.createBitmap(916, 506, Bitmap.Config.ARGB_8888);
      let bc = new Canvas(wiiPrevBgBmp);
      p.setShader(new LinearGradient(0, 0, 0, 373, [(0xFFC5C9D0|0), (0xFFF2F3F5|0), (0xFFFFFFFF|0), (0xFFFFFFFF|0)], [0, .34, .58, 1], Shader.TileMode.CLAMP));
      bc.drawRect(0, 0, 916, 373, p); p.setShader(null);
      p.setColor(0x18FFFFFF); for (let y = 0; y < 205; y += 4) bc.drawRect(0, y, 916, y + 1.5, p);
      p.setAlpha(255);
      p.setShader(new LinearGradient(0, 373, 0, 506, (0xFFDDDFE3|0), (0xFFC7CBD2|0), Shader.TileMode.CLAMP));
      bc.drawRect(0, 373, 916, 506, p); p.setShader(null);
      p.setColor(0x1CFFFFFF); for (let y = 373; y < 506; y += 4) bc.drawRect(0, y, 916, y + 1.5, p);
      p.setColor((0xFF4D535D|0)); bc.drawRect(0, 372, 916, 374, p);
    }
  function getWiiCard(v, it) {
      if (it.wiiCard != null) return it.wiiCard;
      let b = Bitmap.createBitmap(376, 198, Bitmap.Config.ARGB_8888);
      let cc = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
      let pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
      let r = new RectF(1.5, 1.5, 374.5, 196.5);
      let clip = new Path(); clip.addRoundRect(r, 24, 24, Path.Direction.CW);
      cc.save(); cc.clipPath(clip);
      if (it.anim) {
        p.setShader(new LinearGradient(0, 0, 0, 198, [(0xFF0E2023|0), (0xFF091416|0), (0xFF103138|0)], [0, .55, 1], Shader.TileMode.CLAMP));
        cc.drawRect(r, p); p.setShader(null);
        pt.setTypeface(v.tBold); pt.setTextSize(25); pt.setTextAlign(Paint.Align.CENTER); pt.setColor((0xFFE6FAFC|0));
        cc.drawText("compassplate", 188, 168, pt);
      } else if (it.banner != null) {
        cc.drawBitmap(it.banner, null, r, p);
      } else if (it.kind == 1) {
        p.setShader(new LinearGradient(0, 0, 0, 198, (0xFF2B78CC|0), (0xFF0E3774|0), Shader.TileMode.CLAMP));
        cc.drawRect(r, p); p.setShader(null);
        pt.setTypeface(v.tBold); pt.setTextSize(40); pt.setTextAlign(Paint.Align.CENTER); pt.setColor((0xFFFFFFFF|0));
        cc.drawText(v.fit(it.label, 336, 40, v.tBold, -.02), 188, 103, pt);
        pt.setTypeface(v.tMono); pt.setTextSize(15); pt.setColor((0xCCBEE4FF|0));
        cc.drawText(it.sub.toUpperCase(Locale.US), 188, 143, pt);
      } else {
        p.setShader(new LinearGradient(0, 0, 0, 198, [(0xFFFFFFFF|0), (0xFFF5F9FD|0), (0xFFE0F1FA|0)], [0, .64, 1], Shader.TileMode.CLAMP));
        cc.drawRect(r, p); p.setShader(null);
        if (it.icon != null) cc.drawBitmap(it.icon, null, new RectF(140, 20, 236, 116), p);
        pt.setTypeface(v.tMed); pt.setTextSize(24); pt.setTextAlign(Paint.Align.CENTER); pt.setColor((0xFF344154|0));
        cc.drawText(v.fit(it.label, 340, 24, v.tMed, 0), 188, 162, pt);
      }
      // Glossy Frutiger Aero top highlight baked into card
      p.setShader(new LinearGradient(0, 0, 0, 88, 0x48FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
      cc.drawRect(0, 0, 376, 88, p); p.setShader(null);
      cc.restore();
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4); p.setColor((0xFFB3BAC5|0));
      cc.drawRoundRect(r, 24, 24, p);
      it.wiiCard = b;
      return b;
    }
  function drawWiiHome(v, c) {
      ensureWiiCaches(v);
      let list = v.wiiItems();
      let totalPages = Math.max(1, (list.size() + 11) / 12);
      let now = SystemClock.uptimeMillis();
      let pulse = 0.52 + 0.48 *  Math.sin(now / 260.0);

      // 4x3 Channel Grid — ZERO per-frame allocations, ZERO clipPath! Runs at locked 60fps on Fire TV!
      let minPg = Math.max(0, $i( Math.floor(v.wiiPageX.x)) - 1);
      let maxPg = Math.min(totalPages, $i( Math.ceil(v.wiiPageX.x)) + 1);
      for (let pg = minPg; pg <= maxPg; pg++) {
        let ox = (pg - v.wiiPageX.x) * WII_PAGE_STRIDE;
        if (ox > 1860.0 || ox < -1860.0) continue;
        for (let row = 0; row < 3; row++) {
          for (let col = 0; col < 4; col++) {
            let x = WII_GX0 + col * (WII_CW + WII_GAPX) + ox;
            if (x > 1930.0 || x + WII_CW < -10.0) continue;
            let slot = pg * 12 + row * 4 + col;
            let it = slot < list.size() ? list.get(slot) : null;
            let foc = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 0 && pg == v.wiiPage && row == v.wiiRow && col == v.wiiCol;
            let y = WII_GY0 + row * (WII_CH + WII_GAPY);
            drawWiiChannelFast(v, c, slot, it, x, y, foc, pulse, now);
          }
        }
      }

      if (v.wiiPage > 0) drawWiiArrow(c, 64, 384, -1, (0xFF28B5FF|0), v.pF);
      if (v.wiiPage < totalPages - 1) drawWiiArrow(c, 1856, 384, 1, (0xFF28B5FF|0), v.pF);

      // Floating crisp white channel label bubble
      if (v.wiiZone == 0 && v.wiiPrev == null && v.overlay == 0) {
        let idx = v.wiiPage * 12 + v.wiiRow * 4 + v.wiiCol;
        if (idx < list.size()) {
          let fi = list.get(idx);
          let fx = WII_GX0 + v.wiiCol * (WII_CW + WII_GAPX) + WII_CW / 2.0;
          let fy = WII_GY0 + v.wiiRow * (WII_CH + WII_GAPY) + (v.wiiRow == 2 ? -24 : WII_CH + 14);
          let lab = v.fit(fi.label, 380, 25, v.tMed, 0);
          v.pT.setTypeface(v.tMed); v.pT.setTextSize(25); v.pT.setLetterSpacing(0);
          let tw = v.pT.measureText(lab) + 46;
          let bx = Math.max(120, Math.min(1800 - tw, fx - tw / 2.0));
          R.set(bx, fy - 23, bx + tw, fy + 23);
          v.pF.setColor(0x28000000); R2.set(R.left, R.top + 4, R.right, R.bottom + 4); c.drawRoundRect(R2, 23, 23, v.pF);
          v.pF.setColor((0xFCFFFFFF|0)); c.drawRoundRect(R, 23, 23, v.pF);
          v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.2); v.pF.setColor((0xFF7FD1FA|0));
          c.drawRoundRect(R, 23, 23, v.pF); v.pF.setStyle(Paint.Style.FILL);
          v.text(c, lab, R.centerX(), R.centerY() + 8, 25, v.tMed, (0xFF39414D|0), 1, 0);
        }
      }

      // 1-drawBitmap Pre-baked Wavy Bottom Wii Dock!
      drawWiiDockFast(v, c, now, pulse);

      // Wii Hand Pointer ("1") with natural velocity wrist tilt
      if (v.overlay == 0 && v.wiiPrev == null && v.wiiPrevP.x < .02) {
        let tiltDeg = Math.max(-14.0, Math.min(14.0, v.wiiHandX.v * 0.012));
        c.save(); c.rotate(tiltDeg, v.wiiHandX.x, v.wiiHandY.x);
        Gfx.drawWiiHand(c, v.wiiHandX.x, v.wiiHandY.x, 0.90, v.pF, v.pT, v.tBold);
        c.restore();
      }

      if (v.wiiPrev != null || v.wiiPrevP.x > .01) drawWiiPreview(v, c, now, pulse);
    }
  function drawWiiChannelFast(v, c, slot, it, x, y, foc, pulse, now) {
      let sp = v.wiiSc.get(slot);
      if (sp == null) { sp = new Spring(1.0, 320, 22, .001); v.wiiSc.put(slot, sp); }
      sp.set(foc ? 1.045 : 1.0);
      if (v.reduced) sp.snap(sp.target); else v.anim |= sp.step(v.dt);
      let sc = sp.x, k = Math.max(0.0, Math.min(1.0, (sc - 1.0) / .045));
      let cx = x + WII_CW / 2.0, cy = y + WII_CH / 2.0;

      let needScale = sc > 1.001;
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
      if (k > .02) {
        R.set(x + 1.5, y + 1.5, x + WII_CW - 1.5, y + WII_CH - 1.5);
        v.pF.setStyle(Paint.Style.STROKE);
        v.pF.setStrokeWidth(9.5 * k); v.pF.setColor(($i( ((95 + 85 * pulse) * k)) << 24) | 0x35BEFF);
        c.drawRoundRect(R, 24, 24, v.pF);
        v.pF.setStrokeWidth(4.4); v.pF.setColor(($i( (255 * k)) << 24) | 0x1AA8F8);
        c.drawRoundRect(R, 24, 24, v.pF);
        v.pF.setStyle(Paint.Style.FILL);
      }
      if (needScale) c.restore();
    }
  function drawWiiArrow(c, cx, cy, dir, col, p) {
      P.reset();
      P.moveTo(cx + dir * 24, cy); P.lineTo(cx - dir * 18, cy - 34); P.lineTo(cx - dir * 8, cy); P.lineTo(cx - dir * 18, cy + 34); P.close();
      p.setStyle(Paint.Style.FILL); p.setAlpha(255); p.setColor(col); c.drawPath(P, p);
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4); p.setColor((0xFF147CC2|0)); c.drawPath(P, p); p.setStyle(Paint.Style.FILL);
    }
  function drawWiiDockFast(v, c, now, pulse) {
      v.pB.setColorFilter(null); v.pB.setAlpha(255);
      c.drawBitmap(wiiDockBmp, 0, 760, v.pB);

      refreshClockCache(now, v.h24);
      Gfx.drawSevenSeg(c, cachedWiiTime, v.h24 ? 960 : 936, 816, 62, (0xFF838A95|0), v.pF);
      if (!v.h24) v.text(c, cachedWiiAmPm, 1084, 842, 27, v.tBold, (0xFF8C929C|0), 0, .04);
      v.text(c, cachedWiiDate, 960, 962, 48, v.tBold, (0xFF69707C|0), 1, .01);

      let f0 = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 1 && v.wiiDock == 0;
      let f1 = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 1 && v.wiiDock == 1;
      let f2 = v.overlay == 0 && v.wiiPrev == null && v.wiiZone == 1 && v.wiiDock == 2;

      drawWiiOrbFast(v, c, 190, 924, "Wii", null, null, f0, pulse);
      c.save(); if (f1) c.scale(1.12, 1.12, 378, 954);
      c.drawBitmap(wiiSdBmp, 378 - 42, 954 - 51, v.pB);
      if (f1) { v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(5); v.pF.setColor(($i( (170 + 80 * pulse)) << 24) | 0x20ACFA); R.set(336, 904, 420, 1004); c.drawRoundRect(R, 14, 14, v.pF); v.pF.setStyle(Paint.Style.FILL); }
      c.restore();
      drawWiiOrbFast(v, c, 1730, 924, null, "mail", "1", f2, pulse);

      if (v.wiiZone == 1 && v.overlay == 0 && v.wiiPrev == null) {
        let h = v.wiiDock == 0 ? "Wii Options & Settings" : v.wiiDock == 1 ? "Search Channels" : "Control Center & Inputs";
        v.text(c, h.toUpperCase(Locale.US), 960, 1034, 15, v.tMono, (0xFF3E89B5|0), 1, .16);
      }
    }
  function drawWiiOrbFast(v, c, cx, cy, label, icon, badge, foc, pulse) {
      c.save(); if (foc) c.scale(1.07, 1.07, cx, cy);
      c.drawBitmap(wiiOrbBmp, cx - 92, cy - 92, v.pB);
      if (foc) {
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(7); v.pF.setColor(($i( (180 + 75 * pulse)) << 24) | 0x1FA9FA);
        c.drawCircle(cx, cy, 84, v.pF); v.pF.setStyle(Paint.Style.FILL);
      }
      if (label != null) v.text(c, label, cx, cy + 16, 48, v.tBold, foc ? (0xFF1D89D4|0) : (0xFF838A94|0), 1, -.02);
      else if (icon != null) {
        Gfx.icon(c, icon, cx, cy - 6, 56, foc ? (0xFF1D89D4|0) : (0xFF838A94|0), v.pI);
        if (badge != null) v.text(c, badge, cx, cy + 52, 24, v.tBold, foc ? (0xFF1D89D4|0) : (0xFF838A94|0), 1, 0);
      }
      c.restore();
    }
  function drawWiiPreview(v, c, now, pulse) {
      let p = Math.max(0.0, Math.min(1.0, v.wiiPrevP.x));
      let it = v.wiiPrev != null ? v.wiiPrev : v.wiiPrevLast;
      if (p < .01 || it == null) return;
      let a0 = v.A; v.A = p;

      v.pF.setColor(($i( (248 * p)) << 24)); c.drawRect(0, 0, 1920, 1080, v.pF);
      let L = v.lerp(v.wiiFrom.left, 44.0, p), T = v.lerp(v.wiiFrom.top, 34.0, p);
      let Rr = v.lerp(v.wiiFrom.right, 1876.0, p), B = v.lerp(v.wiiFrom.bottom, 1046.0, p);
      let rad = v.lerp(24.0, 66.0, p);
      let sx = (Rr - L) / 1832.0, sy = (B - T) / 1012.0;

      c.save();
      R.set(L, T, Rr, B); P.reset(); P.addRoundRect(R, rad, rad, Path.Direction.CW); c.clipPath(P);
      c.translate(L - 44.0 * sx, T - 34.0 * sy); c.scale(sx, sy);

      // 1-drawBitmap pre-baked pinstriped preview stage!
      R.set(44, 34, 1876, 1046); v.pB.setColorFilter(null); v.pB.setAlpha(255);
      c.drawBitmap(wiiPrevBgBmp, null, R, v.pB);

      if (it.anim) {
        R2.set(960 - 94, 168, 960 + 94, 356);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, $i( (255 * p)), now, v.reduced);
        if (!v.reduced) v.anim = true;
      } else if (it.big != null || it.banner != null) {
        let b = it.big != null ? it.big : it.banner;
        R2.set(960 - 256, 122, 960 + 256, 410);
        v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * p))); c.drawBitmap(b, null, R2, v.pB);
      } else if (it.icon != null) {
        R2.set(960 - 90, 170, 960 + 90, 350);
        v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * p))); c.drawBitmap(it.icon, null, R2, v.pB);
      }

      let title = v.fit(it.label, 1300, 74, v.tReg, -.01);
      let ty = 524;
      v.text(c, title, 960, ty, 74, v.tReg, (0xFF4A4E55|0), 1, -.01);
      c.save(); c.translate(0, ty + 14); c.scale(1.0, -0.78, 960, 0);
      v.text(c, title, 960, 0, 74, v.tReg, 0x3A4A4E55, 1, -.01);
      c.restore();

      v.text(c, v.meta(it).toUpperCase(Locale.US), 960, 686, 17, v.tMono, (0xFF8C94A0|0), 1, .2);
      drawWiiArrow(c, 108, 412, -1, (0xFF28B5FF|0), v.pF);
      drawWiiArrow(c, 1812, 412, 1, (0xFF28B5FF|0), v.pF);

      drawWiiPillFast(v, c, 668, 912, "Wii Menu", v.wiiPrevBtn == 0, pulse);
      drawWiiPillFast(v, c, 1252, 912, "Start", v.wiiPrevBtn == 1, pulse);

      c.restore(); v.A = a0;
    }
  function drawWiiPillFast(v, c, cx, cy, label, foc, pulse) {
      c.save(); if (foc) c.scale(1.055, 1.055, cx, cy);
      v.pB.setColorFilter(null); v.pB.setAlpha(255);
      c.drawBitmap(wiiPillBmp, cx - 235, cy - 64, v.pB);
      if (foc) {
        R.set(cx - 231, cy - 60, cx + 231, cy + 60);
        v.pF.setStyle(Paint.Style.STROKE);
        v.pF.setStrokeWidth(9.5); v.pF.setColor(($i( (95 + 90 * pulse)) << 24) | 0x2AB8FF); c.drawRoundRect(R, 60, 60, v.pF);
        v.pF.setStrokeWidth(4.5); v.pF.setColor((0xFF1AA7F5|0)); c.drawRoundRect(R, 60, 60, v.pF);
        v.pF.setStyle(Paint.Style.FILL);
      }
      v.text(c, label, cx, cy + 17, 46, v.tReg, foc ? (0xFF142438|0) : (0xFF333942|0), 1, 0);
      c.restore();
    }
  function drawAppleTvHome(v, c) {
      let now = SystemClock.uptimeMillis();
      refreshClockCache(now, v.h24);
      let dockApps = v.tvosDockItems();
      let gridApps = v.tvosGridItems();
      let scroll = v.tvScrollY.x; // 0 = Top Shelf + Dock view, >0 = full 6-col grid view
      let topVis = Math.max(0.0, Math.min(1.0, 1.0 - scroll / 460.0));
      let h = v.hero;

      // 1. Full-bleed cinematic Top Shelf backdrop (smoothly cross-fading + subtle dim as user scrolls into grid)
      let hf = v.heroF.x;
      for (let i = 0; i < 2; i++) {
        let it = i == 0 ? v.heroOld : v.hero;
        let a = i == 0 ? 1.0 - hf : hf;
        if (it == null || a < .01) continue;
        let bg = (topVis > .1 && (it.big != null || it.banner != null)) ? (it.big != null ? it.big : it.banner) : v.heroBmp(it);
        if (bg != null) {
          // Full-bleed aspect fill across top 820px with subtle ambient Ken Burns drift
          let drift = v.reduced ? 0 :  Math.sin(now / 6500.0) * 18.0;
          R.set(-40 + drift, -20 - scroll * 0.25, 1960 + drift, 860 - scroll * 0.25);
          v.pB.setColorFilter(null);
          v.pB.setAlpha($i( ((165 * topVis + 65 * (1.0 - topVis)) * a * v.A)));
          c.drawBitmap(bg, null, R, v.pB);
        }
        // Subtle ambient accent tint for icon-only apps like compassplate
        if (it.anim || it.banner == null) {
          v.pF.setAlpha(255);
          v.pF.setShader(new RadialGradient(1120, 320 - scroll * .3, 760,
            ($i( (85 * a * topVis)) << 24) | (it.accent & 0xFFFFFF), it.accent & 0xFFFFFF, Shader.TileMode.CLAMP));
          c.drawCircle(1120, 320 - scroll * .3, 760, v.pF); v.pF.setShader(null);
          if (it.anim && topVis > .05) {
            R2.set(1120 - 150, 290 - 150 - scroll * .4, 1120 + 150, 290 + 150 - scroll * .4);
            Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, $i( (225 * a * topVis)), now, v.reduced);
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
      if (topVis > .02 && h != null) {
        let a0 = v.A; v.A *= topVis * (.4 + .6 * hf);
        c.save(); c.translate(0, -scroll * 0.45);
        let kLabel = h.url != null ? "FEATURED WEB APP" : h.kind == 1 ? "TV INPUT" : "TOP SHELF";
        v.text(c, kLabel, 96, 134, 16, v.tMono, (0xB8E2E8F5|0), 0, .24);
        v.text(c, v.fit(h.label, 960, 88, v.tBold, -.035), 92, 232 + (1 - hf) * 14, 88, v.tBold, (0xFFFFFFFF|0), 0, -.035);
        v.text(c, v.meta(h), 96, 286, 26, v.tMed, (0xCCDAE2F0|0), 0, 0);
        // Subtle tvOS navigation hint centered right above Dock (Image 1 "Swipe up..." spot)
        v.text(c, "OK  Open     ·     ◄  Sidebar     ·     ▲  Control Center     ·     ▼  All Apps", 960, 628, 16, v.tMed, (0x8CE0E6F2|0), 1, .02);
        c.restore(); v.A = a0;
      }

      // 3. Scrolling Stage: Iconic Frosted Dock Tray (5-6 apps centered!) + 6-Column Full-Screen App Grid below!
      let dockTop = 668.0 - scroll;
      // Frosted translucent rounded tvOS Dock Tray (Image 1 & Image 3!)
      if (dockTop < 1100 && dockTop + 236 > -60) {
        let dw = 258, dh = 154, dgap = 28;
        let dCnt = Math.min(6, dockApps.size());
        let dockRowW = dCnt > 0 ? (dCnt * dw + (dCnt - 1) * dgap) : (6 * dw + 5 * dgap);
        let dx0 = 960.0 - dockRowW / 2.0;
        R.set(Math.min(74.0, dx0 - 40.0), dockTop, Math.max(1846.0, dx0 + dockRowW + 40.0), dockTop + 236);
        if (dCnt > 0 && dCnt < 6) R.set(dx0 - 44.0, dockTop, dx0 + dockRowW + 44.0, dockTop + 236);
        v.pF.setColor(v.mul(0x78282D38, 1)); c.drawRoundRect(R, 48, 48, v.pF);
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.5); v.pF.setColor(v.mul(0x36FFFFFF, 1));
        c.drawRoundRect(R, 48, 48, v.pF); v.pF.setStyle(Paint.Style.FILL);
        let focDockIdx = -1;
        for (let i = 0; i < dCnt; i++) {
          let foc = v.overlay == 0 && !v.tvSideOpen && v.tvRow == 0 && v.tvCol == i;
          if (foc) { focDockIdx = i; continue; }
          drawAppleTvTile(v, c, v.tvSc, dockApps.get(i), dx0 + i * (dw + dgap), dockTop + 41, dw, dh, false, true, now);
        }
        // Draw focused dock tile LAST so its 1.15x scale + deep drop shadow elevates cleanly over neighbors!
        if (focDockIdx >= 0) {
          drawAppleTvTile(v, c, v.tvSc, dockApps.get(focDockIdx), dx0 + focDockIdx * (dw + dgap), dockTop + 41, dw, dh, true, true, now);
        }
      }

      // Full-Screen 6-Column tvOS App Grid below the Dock (peeks cleanly at y = 948, exact Image 1 & Image 4!)
      let gridY0 = 948.0 - scroll;
      let gw = 258, gh = 154, ggapX = 28, ggapY = 86;
      let gRow0Cnt = Math.min(6, gridApps.size());
      let gx0 = (gRow0Cnt > 0 && gRow0Cnt < 6) ? (960.0 - (gRow0Cnt * gw + (gRow0Cnt - 1) * ggapX) / 2.0) : 116.0;
      let focGridIdx = -1;
      for (let i = 0; i < gridApps.size(); i++) {
        let r = $idiv(i , 6), col = i % 6;
        let y = gridY0 + r * (gh + ggapY);
        if (y > 1130 || y + gh < -80) continue;
        let foc = v.overlay == 0 && !v.tvSideOpen && v.tvRow == r + 1 && v.tvCol == col;
        if (foc) { focGridIdx = i; continue; }
        drawAppleTvTile(v, c, v.tvGridSc, gridApps.get(i), gx0 + col * (gw + ggapX), y, gw, gh, false, false, now);
      }
      if (focGridIdx >= 0) {
        let r = $idiv(focGridIdx , 6), col = focGridIdx % 6;
        let y = gridY0 + r * (gh + ggapY);
        drawAppleTvTile(v, c, v.tvGridSc, gridApps.get(focGridIdx), gx0 + col * (gw + ggapX), y, gw, gh, true, false, now);
      }

      // 4. Iconic Top-Right tvOS Frosted Status Pill (Image 1!)
      drawAppleTvStatusPill(v, c);

      // 5. Iconic Floating Translucent Left Sidebar (Image 2!)
      if (v.tvSideP.x > .01) {
        drawAppleTvSidebar(v, c, now);
      }
    }
  function drawAppleTvTile$raw(v, c, m, it, x, y, w, h, foc, inDock, now) {
      let sp = m.get(it); if (sp == null) { sp = new Spring(1.0, 290, 21, .0008); m.put(it, sp); }
      sp.set(foc ? 1.15 : 1.0);
      if (v.reduced) sp.snap(sp.target); else v.anim |= sp.step(v.dt);
      let sc = sp.x, k = Math.max(0.0, Math.min(1.0, (sc - 1.0) / .15));
      let cx = x + w / 2.0, cy = y + h / 2.0, rad = 28.0;

      c.save();
      c.scale(sc, sc, cx, cy);
      // Signature tvOS 3D perspective tilt on focused tile!
      let rx = 0, ry = 0;
      if (k > .02 && !v.reduced) {
        ry = v.tilt.x * 7.5 +  Math.sin(now / 1900.0) * 2.2 * k;
        rx = -v.tvTiltY.x * 5.5 +  Math.cos(now / 2300.0) * 1.6 * k;
        CAM.save(); CAM.setLocation(0, 0, -18); CAM.rotateY(ry); CAM.rotateX(rx); CAM.getMatrix(M); CAM.restore();
        M.preTranslate(-cx, -cy); M.postTranslate(cx, cy); c.concat(M);
        v.anim = true;
      }

      R.set(x, y, x + w, y + h);
      if (k > .04 && Build.VERSION.SDK_INT >= 28) {
        v.pF.setShadowLayer(42 * k, -ry * 1.4, 24 * k, ($i( (185 * k)) << 24));
      }
      let tileBg = it.anim ? (0xFF0A1416|0) : (it.kind == 1 ? (0xFF1A2232|0) : (0xFF1C202B|0));
      v.pF.setColor(v.mul(tileBg, 1)); c.drawRoundRect(R, rad, rad, v.pF);
      v.pF.clearShadowLayer();

      c.save(); P.reset(); P.addRoundRect(R, rad, rad, Path.Direction.CW); c.clipPath(P);
      if (it.anim) {
        v.pF.setAlpha(255);
        v.pF.setShader(new RadialGradient(cx, cy, w * .52, 0x5029DFEB, 0x000A1416, Shader.TileMode.CLAMP));
        c.drawRect(R, v.pF); v.pF.setShader(null);
        R2.set(cx - 48, cy - 48, cx + 48, cy + 48);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, $i( (255 * v.A)), now, v.reduced);
        if (!v.reduced) v.anim = true;
      } else if (it.banner != null) {
        if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        M.setScale(w / it.banner.getWidth(), h / it.banner.getHeight()); M.postTranslate(x, y);
        it.shader.setLocalMatrix(M);
        v.pG.setShader(it.shader); v.pG.setAlpha($i( (255 * v.A))); c.drawRect(R, v.pG); v.pG.setShader(null);
      } else if (it.kind == 1) {
        v.pF.setAlpha(255);
        v.pF.setShader(new LinearGradient(x, y, x + w, y + h, (0xFF2B4370|0), (0xFF121A2C|0), Shader.TileMode.CLAMP));
        c.drawRect(R, v.pF); v.pF.setShader(null);
        v.text(c, v.fit(it.label, w - 32, 34, v.tBold, -.02), cx, cy + 6, 34, v.tBold, (0xFFFFFFFF|0), 1, -.02);
        v.text(c, it.sub.toUpperCase(Locale.US), cx, cy + 38, 13, v.tMono, (0xBBBFD8FF|0), 1, .16);
      } else if (it.icon != null) {
        v.pF.setAlpha(255);
        v.pF.setShader(new LinearGradient(x, y, x + w, y + h, it.accent, (0xFF151924|0), Shader.TileMode.CLAMP));
        c.drawRect(R, v.pF); v.pF.setShader(null);
        R2.set(cx - 48, cy - 48, cx + 48, cy + 48);
        v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * v.A))); c.drawBitmap(it.icon, null, R2, v.pB);
      }

      // Signature tvOS gliding elliptical glass reflection (shifts opposite to 3D tilt!)
      if (k > .02) {
        M.setScale(w * 0.85, h * 0.95);
        M.postTranslate(cx - ry * 12.0 - w * .18, cy + rx * 10.0 - h * .34);
        TVOS_SPECULAR.setLocalMatrix(M);
        v.pG.setShader(TVOS_SPECULAR); v.pG.setAlpha($i( (255 * k * v.A)));
        c.drawRect(R, v.pG); v.pG.setShader(null);
      }
      c.restore();

      // Subtle specular glass rim on focused card
      if (k > .02) {
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.6);
        v.pF.setColor(($i( (135 * k * v.A)) << 24) | 0xFFFFFF);
        c.drawRoundRect(R, rad, rad, v.pF); v.pF.setStyle(Paint.Style.FILL);
      }
      c.restore();

      // Focused App Label smoothly fading in right beneath grid cards (exact Image 4: "• Disney+", clean dock like Images 1 & 3!)
      if (!inDock && k > .05) {
        let a0 = v.A; v.A *= k;
        let ly = y + h + 46.0;
        let lab = v.fit(it.label, w + 48, 22, v.tMed, -.01);
        let tw = v.text(c, lab, cx + 8, ly, 22, v.tMed, (0xFFF2F5FA|0), 1, -.01);
        v.pF.setColor(v.mul((0xFF38B6FF|0), 1));
        c.drawCircle(cx + 8 - tw / 2.0 - 12, ly - 7, 4.5, v.pF);
        v.A = a0;
      }
    }
  function drawAppleTvTile(v, c, m, it, x, y, w, h, foc, inDock, now) {
    let s = m.get(it);
    if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawAppleTvTile$raw(v, c, m, it, x, y, w, h, foc, inDock, now); return; }
    c.cachedDraw('atv|' + w + 'x' + h + '|' + itemKey(it), x - 4, y - 4, x + w + 4, y + h + 4, function (cc) { drawAppleTvTile$raw(v, cc, m, it, x, y, w, h, foc, inDock, now); });
  }
  function drawAppleTvStatusPill(v, c) {
      let foc = v.overlay == 0 && !v.tvSideOpen && v.tvRow == -1;
      c.save();
      if (foc) c.scale(1.06, 1.06, 1732, 69);
      R.set(1596, 40, 1868, 98);
      if (foc && Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(26, 0, 10, 0x77000000);
      v.pF.setColor(foc ? (0xF5F5F7FA|0) : (0x9A262B36|0)); c.drawRoundRect(R, 29, 29, v.pF);
      v.pF.clearShadowLayer();
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(foc ? 2.0 : 1.2);
      v.pF.setColor(foc ? (0xFFFFFFFF|0) : 0x30FFFFFF);
      c.drawRoundRect(R, 29, 29, v.pF); v.pF.setStyle(Paint.Style.FILL);
      let fg = foc ? (0xFF14171F|0) : (0xFFF5F7FA|0);
      v.text(c, cachedTvTime, 1622, 77, 23, v.tMed, fg, 0, -.01);
      Gfx.icon(c, "wifi", 1748, 69, 22, foc ? (0xFF14171F|0) : (0xDDFFFFFF|0), v.pI);
      let dns = Sys.dnsName(v.ctx());
      let shielded = dns != null && !"Off".equals(dns);
      Gfx.icon(c, "shield", 1790, 69, 21, shielded ? (foc ? (0xFF0E9F6E|0) : (0xFF34D399|0)) : (foc ? 0x6614171F : 0x77FFFFFF), v.pI);
      v.pF.setColor(foc ? 0x1A14171F : 0x28FFFFFF); c.drawCircle(1836, 69, 20, v.pF);
      Gfx.icon(c, "cc", 1836, 69, 20, fg, v.pI);
      c.restore();
    }
  function drawAppleTvSidebar(v, c, now) {
      let p = Math.max(0.0, Math.min(1.0, v.tvSideP.x));
      let tx = -420.0 * (1.0 - p);
      let a0 = v.A; v.A *= p;

      // Subtle dark dim over right content
      v.pF.setColor(($i( (115 * p)) << 24)); c.drawRect(0, 0, 1920, 1080, v.pF);

      c.save(); c.translate(tx, 0);
      R.set(38, 38, 418, 1042);
      if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(48, 8, 18, (0x88000000|0));
      v.pF.setColor((0xE81C2028|0)); c.drawRoundRect(R, 36, 36, v.pF); v.pF.clearShadowLayer();
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.5); v.pF.setColor(0x2EFFFFFF);
      c.drawRoundRect(R, 36, 36, v.pF); v.pF.setStyle(Paint.Style.FILL);

      // Header: avatar badge + brand + clock (Image 2 top row!)
      v.pF.setColor(0x26FFFFFF); c.drawCircle(90, 96, 26, v.pF);
      Gfx.logo(c, 90, 96, 26, (0xFFFFFFFF|0), v.pI);
      v.text(c, "vanillaOS", 130, 104, 24, v.tBold, (0xFFFFFFFF|0), 0, -.02);
      v.text(c, cachedTvTime, 386, 103, 18, v.tReg, (0x99DDE4F0|0), 2, 0);

      // Main Sidebar Destinations (exact Image 2 white-pill selection highlight!)
      let nav = [["search", "Search"], ["home", "Home"], ["grid", "All Apps"], ["tv", "Inputs"], ["cc", "Control Center"], ["gear", "Settings"]];
      let pinned = v.tvosDockItems();
      let pinCount = Math.min(3, pinned.size());

      let y0 = 166, pitch = 74;
      for (let i = 0; i < nav.length; i++) {
        let y = y0 + i * pitch, cy = y + 32;
        let foc = v.tvSideIdx == i;
        if (foc) {
          R2.set(58, y, 398, y + 64);
          if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(22, 0, 8, 0x55000000);
          v.pF.setColor((0xFFF5F7FA|0)); c.drawRoundRect(R2, 18, 18, v.pF); v.pF.clearShadowLayer();
        }
        let col = foc ? (0xFF14171F|0) : (0xFFE5EAF2|0);
        Gfx.icon(c, nav[i][0], 96, cy, 24, col, v.pI);
        v.text(c, nav[i][1], 134, cy + 9, 24, foc ? v.tBold : v.tMed, col, 0, -.01);
      }

      // "Pinned Apps" section underneath (exact Image 2 "Channels & Apps" section!)
      let py0 = y0 + nav.length * pitch + 24;
      v.pF.setColor(0x18FFFFFF); c.drawRect(64, py0 - 12, 392, py0 - 10.5, v.pF);
      v.text(c, "Pinned Apps", 74, py0 + 20, 17, v.tMed, (0x88C8D2E2|0), 0, .02);
      for (let j = 0; j < pinCount; j++) {
        let it = pinned.get(j);
        let idx = nav.length + j;
        let y = py0 + 40 + j * 74, cy = y + 32;
        let foc = v.tvSideIdx == idx;
        if (foc) {
          R2.set(58, y, 398, y + 64);
          v.pF.setColor((0xFFF5F7FA|0)); c.drawRoundRect(R2, 18, 18, v.pF);
        }
        if (it.anim) {
          R2.set(76, cy - 18, 112, cy + 18);
          Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, $i( (255 * p)), now, v.reduced);
        } else if (it.icon != null) {
          R2.set(76, cy - 18, 112, cy + 18);
          v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * p))); c.drawBitmap(it.icon, null, R2, v.pB);
        } else {
          Gfx.icon(c, "play", 94, cy, 22, foc ? (0xFF14171F|0) : (0xFFE5EAF2|0), v.pI);
        }
        v.text(c, v.fit(it.label, 240, 23, foc ? v.tBold : v.tMed, 0), 134, cy + 8, 23, foc ? v.tBold : v.tMed, foc ? (0xFF14171F|0) : (0xFFE5EAF2|0), 0, 0);
      }

      c.restore(); v.A = a0;
    }
  function drawCarouselHome(v, c, is3D) {
      let now = SystemClock.uptimeMillis();
      let row = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));
      let items = row == null ? v.shown : row.items;
      let count = items.size();

      // Subtle procedural radially-blurred focused app icon centered behind the carousel!
      let hf = v.heroF.x;
      for (let i = 0; i < 2; i++) {
        let it = i == 0 ? v.heroOld : v.hero;
        let a = i == 0 ? 1.0 - hf : hf;
        if (it == null || a < .01) continue;
        // Soft understated ambient tint from focused app's accent
        v.pF.setAlpha(255);
        v.pF.setShader(new RadialGradient(960, 440, 780,
          ($i( (46 * a * v.A)) << 24) | (it.accent & 0xFFFFFF), it.accent & 0xFFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(960, 440, 780, v.pF); v.pF.setShader(null);
        // Procedurally radially-blurred icon centered behind the apps (subtle, clean, not overpowering)
        let rb = v.radialIconBmp(it);
        if (rb != null) {
          let sz = 920.0 * (0.94 + 0.06 * (i == 1 ? hf : 1.0));
          R.set(960 - sz / 2.0, 430 - sz / 2.0, 960 + sz / 2.0, 430 + sz / 2.0);
          v.pB.setColorFilter(null);
          v.pB.setAlpha($i( (108 * a * v.A))); // Restrained ~42% opacity -> clean, atmospheric, never obvious!
          c.drawBitmap(rb, null, R, v.pB);
        }
      }
      // Gentle dark bottom gradient so the carousel icons pop crisply
      v.pF.setAlpha(255);
      v.pF.setShader(new LinearGradient(0, 620, 0, 1080, 0x0005060A, (0xCC040508|0), Shader.TileMode.CLAMP));
      c.drawRect(0, 620, 1920, 1080, v.pF); v.pF.setShader(null);

      // Ultra-clean header: vanillaOS top-left, time + date top-right
      let x = v.text(c, "vanilla", 72, 92, 44, v.tBold, (0xFFFFFFFF|0), 0, -.03);
      v.text(c, "OS", 72 + x, 92, 44, v.tLight, (0xCCFFFFFF|0), 0, -.02);

      let d = new Date();
      let clk = new SimpleDateFormat(v.h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
      let dt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(d);
      v.text(c, clk, 1848, 86, 44, v.tBold, (0xFFFFFFFF|0), 2, -.02);
      v.text(c, dt, 1848, 120, 21, v.tReg, (0x99DDE3F0|0), 2, 0);

      // Floating top nav capsule fades in cleanly when pressing Up (zone == 0)
      if (v.carNavA.x > .01) {
        let a0 = v.A; v.A *= v.carNavA.x;
        c.save(); c.translate(0, -22 + 22 * v.carNavA.x);
        R.set(v.capL, 42, v.capR, 110);
        v.glass(c, R, 34, 1, false);
        let bf = v.zone == 0 && v.overlay == 0;
        let lw = v.lensW.x, lh = 52;
        R2.set(v.lensX.x - lw / 2, 76 - lh / 2, v.lensX.x + lw / 2, 76 + lh / 2);
        if (bf && v.bar < VanillaView.NT) { v.pF.setColor(v.mul((0xFFFFFFFF|0), 1)); c.drawRoundRect(R2, lh / 2, lh / 2, v.pF); }
        for (let i = 0; i < VanillaView.NT; i++) {
          let u = bf && v.bar < VanillaView.NT && Math.abs(v.lensX.x - v.tabX[i] - v.tabW[i] / 2) < v.tabW[i] / 2;
          v.text(c, VanillaView.TABS[i], v.tabX[i] + v.tabW[i] / 2, 85, 25, i == v.tab ? v.tBold : v.tMed, u ? (0xFF0A0C12|0) : (0xCCDDE4F2|0), 1, 0);
        }
        let cf = bf && v.bar == VanillaView.NT;
        R.set(v.capR + 18, 44, v.capR + 82, 108);
        if (cf) { v.pF.setColor(v.mul((0xFFFFFFFF|0), 1)); c.drawOval(R, v.pF); } else v.glass(c, R, 32, 1, false);
        Gfx.icon(c, "cc", R.centerX(), R.centerY(), 28, v.mul(cf ? (0xFF0A0C12|0) : (0xFFFFFFFF|0), 1), v.pI);
        c.restore(); v.A = a0;
      }

      if (count == 0) {
        v.text(c, v.loading ? "Loading..." : "No apps", 960, 760, 36, v.tMed, (0xAAFFFFFF|0), 1, 0);
        return;
      }

      let pos = v.carPos.x;
      let centerIdx = Math.max(0, Math.min(count - 1, Math.round(pos)));
      let centerItem = items.get(centerIdx);

      // Clean focused app title & collection subtitle floating above center tile
      let focusAlpha = (v.zone == 1 && v.overlay == 0) ? 1.0 : 0.42;
      if (centerItem != null) {
        let a0 = v.A; v.A *= focusAlpha;
        let rowName = row != null ? row.title.toUpperCase(Locale.US) : "APPS";
        let ty = is3D ? 598 : 614;
        v.text(c, v.fit(centerItem.label, 880, 44, v.tBold, -.025), 960, ty, 44, v.tBold, (0xFFF5F7FC|0), 1, -.025);
        v.text(c, rowName + "   ·   " + v.meta(centerItem).toUpperCase(Locale.US), 960, ty + 32, 14, v.tMono, (0x88C8D0E0|0), 1, .20);
        v.A = a0;
      }

      // Render carousel icons back-to-front so center tile sits cleanly on top
      let maxDist = 6;
      for (let dist = maxDist; dist >= 0; dist--) {
        for (let side = (dist == 0 ? 0 : -1); side <= (dist == 0 ? 0 : 1); side += 2) {
          let i = centerIdx + side * dist;
          if (i < 0 || i >= count) continue;
          let delta = i - pos;
          if (Math.abs(delta) > 6.2) continue;
          if (is3D) drawCar3DTile(v, c, items.get(i), delta, v.zone == 1 && v.overlay == 0, now);
          else drawCarFlatTile(v, c, items.get(i), delta, v.zone == 1 && v.overlay == 0, now);
        }
      }

      // Subtle collection dots at the very bottom
      if (v.rows.size() > 1) {
        let span = (v.rows.size() - 1) * 20.0;
        for (let i = 0; i < v.rows.size(); i++) {
          let cur = i == v.hRow;
          v.pF.setColor(cur ? (0xDDFFFFFF|0) : 0x3CFFFFFF);
          c.drawCircle(960 - span / 2.0 + i * 20.0, 1028, cur ? 4.2 : 2.8, v.pF);
        }
      }
    }
  function drawCarFlatTile(v, c, it, d, activeZone, now) {
      let ad = Math.abs(d);
      let focus = Math.max(0.0, 1.0 - ad);
      let size = 176.0 + 62.0 * (focus * focus);
      let sign = d < 0 ? -1.0 : 1.0;
      let cx = 960.0 + d * 204.0 + sign * Math.min(1.0, ad) * 24.0;
      let cy = 830.0 - focus * 10.0;
      let alpha = Math.max(0.0, Math.min(1.0, 1.05 - ad * 0.16));
      if (alpha < .02) return;

      drawCleanSquircle(v, c, it, cx, cy, size, focus, activeZone, false, alpha, now);
    }
  function drawCar3DTile(v, c, it, d, activeZone, now) {
      let ad = Math.abs(d);
      let focus = Math.max(0.0, 1.0 - ad);
      let sign = d < 0 ? -1.0 : 1.0;

      // Smooth panoramic convex horizon arc (subtle drop + gentle horizontal perspective compression)
      let cx = 960.0 + d * 224.0 + sign * Math.min(1.0, ad) * 20.0 - sign * Math.min(68.0, ad * ad * 8.5);
      let cy = 812.0 + (d * d) * 11.5 - focus * 12.0;
      let depthScale = 1.0 / (1.0 + ad * 0.085);
      let size = (188.0 + 56.0 * (focus * focus)) * depthScale;
      let alpha = Math.max(0.0, Math.min(1.0, 1.06 - ad * 0.155));
      if (alpha < .02) return;

      c.save();
      // Clean, restrained telephoto 3D cylinder turn — matches Reference Image 4 without twisted/crooked corners!
      CAM.save();
      CAM.setLocation(0, 0, -26);
      CAM.rotateY(-d * 10.5);
      CAM.rotateZ(-d * 1.15); // Ultra-subtle tangent harmony along the gentle curve
      CAM.getMatrix(M);
      CAM.restore();
      M.preTranslate(-cx, -cy);
      M.postTranslate(cx, cy);
      c.concat(M);

      drawCleanSquircle(v, c, it, cx, cy, size, focus, activeZone, true, alpha, now);
      c.restore();
    }
  function drawCleanSquircle$raw(v, c, it, cx, cy, size, focus, activeZone, is3D, alpha, now) {
      let half = size / 2.0, rad = size * 0.235;
      R.set(cx - half, cy - half, cx + half, cy + half);
      let ia = $i( (255 * alpha * v.A));

      // Soft diffused outer halo radiating smoothly from behind focused icon (tinted subtly to app accent + white)
      if (focus > .04 && activeZone) {
        let accent = it.anim ? (0xFF29DFEB|0) : it.accent;
        let rC = (((accent >> 16) & 255) + 255) / 2;
        let gC = (((accent >> 8) & 255) + 255) / 2;
        let bC = ((accent & 255) + 255) / 2;
        let glowRgb = (rC << 16) | (gC << 8) | bC;
        let gr = half * (is3D ? 1.95 : 1.80);
        v.pF.setAlpha(255);
        v.pF.setShader(new RadialGradient(cx, cy, gr,
          [($i( (145 * focus * alpha)) << 24) | glowRgb, ($i( (48 * focus * alpha)) << 24) | glowRgb, glowRgb],
          [0.0, .52, 1.0], Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, gr, v.pF);
        v.pF.setShader(null);
      }

      // Soft ambient elevation shadow
      if (Build.VERSION.SDK_INT >= 28) {
        v.pF.setShadowLayer(22 + 24 * focus, 0, 12 + 10 * focus, ($i( (135 * alpha)) << 24));
      }
      let bgCol = it.anim ? (0xFF0A1416|0) : (it.kind == 1 ? (0xFF141926|0) : (0xFF151822|0));
      v.pF.setColor((ia << 24) | (bgCol & 0xFFFFFF));
      c.drawRoundRect(R, rad, rad, v.pF);
      v.pF.clearShadowLayer();

      c.save();
      P.reset(); P.addRoundRect(R, rad, rad, Path.Direction.CW);
      c.clipPath(P);

      if (it.anim) {
        v.pF.setAlpha(255);
        v.pF.setShader(new RadialGradient(cx, cy, half * 1.15, ($i( (68 * alpha)) << 24) | 0x29DFEB, 0x000A1416, Shader.TileMode.CLAMP));
        c.drawRect(R, v.pF); v.pF.setShader(null);
        let pad = size * 0.14;
        R2.set(R.left + pad, R.top + pad, R.right - pad, R.bottom - pad);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, ia, now, v.reduced);
        if (!v.reduced) v.anim = true;
      } else if (it.kind == 1) {
        v.pF.setAlpha(255);
        v.pF.setShader(new LinearGradient(R.left, R.top, R.right, R.bottom, (0xFF1F2B47|0), (0xFF0D111E|0), Shader.TileMode.CLAMP));
        c.drawRect(R, v.pF); v.pF.setShader(null);
        v.text(c, v.fit(it.label, size - 24, size * 0.21, v.tBold, -.03), cx, cy + size * 0.05, size * 0.21, v.tBold, (ia << 24) | 0xFFFFFF, 1, -.03);
        v.text(c, "INPUT", cx, cy + size * 0.28, size * 0.08, v.tMono, ($i( (ia * .7)) << 24) | 0xA8C6FF, 1, .2);
      } else if (it.icon != null) {
        // Clean full-bleed squircle icon (zero nested frame!)
        v.pB.setColorFilter(null); v.pB.setAlpha(ia);
        c.drawBitmap(it.icon, null, R, v.pB);
      } else if (it.banner != null) {
        let bh = size, bw = size * it.banner.getWidth() /  Math.max(1, it.banner.getHeight());
        R2.set(cx - bw / 2.0, cy - bh / 2.0, cx + bw / 2.0, cy + bh / 2.0);
        v.pB.setColorFilter(null); v.pB.setAlpha(ia);
        c.drawBitmap(it.banner, null, R2, v.pB);
      } else {
        Gfx.icon(c, "tv", cx, cy, size * 0.45, (ia << 24) | 0xFFFFFF, v.pI);
      }

      // Delicate top glass sheen (super subtle, never milky)
      v.pF.setAlpha(255);
      v.pF.setShader(new LinearGradient(R.left, R.top, R.left, R.top + size * 0.42,
        ($i( ((24 + 28 * focus) * alpha)) << 24) | 0xFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
      c.drawRect(R.left, R.top, R.right, R.top + size * 0.42, v.pF);
      v.pF.setShader(null);

      // Subtle atmospheric dim on peripheral tiles
      if (focus < 0.99) {
        v.pF.setColor(($i( ((1.0 - focus) * 62 * alpha)) << 24) | 0x040508);
        c.drawRect(R, v.pF);
      }
      c.restore();

      // ONLY a whisper-thin specular inner edge on the focused center tile (ZERO outline on unfocused tiles!)
      if (focus > .55 && activeZone) {
        v.pF.setStyle(Paint.Style.STROKE);
        v.pF.setStrokeWidth(1.4);
        v.pF.setColor(($i( (105 * focus * alpha)) << 24) | 0xFFFFFF);
        c.drawRoundRect(R, rad, rad, v.pF);
        v.pF.setStyle(Paint.Style.FILL);
      }
    }
  function drawCleanSquircle(v, c, it, cx, cy, size, focus, activeZone, is3D, alpha, now) {
    if (focus !== 0 || it.anim || v.A < .999) { drawCleanSquircle$raw(v, c, it, cx, cy, size, focus, activeZone, is3D, alpha, now); return; }
    let h = size / 2;
    c.cachedDraw('sq|' + size.toFixed(2) + '|' + alpha.toFixed(3) + '|' + is3D + '|' + activeZone + '|' + itemKey(it),
      cx - h - 46, cy - h - 46, cx + h + 46, cy + h + 60,
      function (cc) { drawCleanSquircle$raw(v, cc, it, cx, cy, size, focus, activeZone, is3D, alpha, now); });
  }
  function drawNoirHome(v, c) {
      let now = SystemClock.uptimeMillis();
      let h = v.hero;
      let fr = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));

      let f = v.heroF.x;
      for (let i = 0; i < 2; i++) {
        let it = i == 0 ? v.heroOld : v.hero;
        let a = i == 0 ? 1 - f : f;
        if (it == null || a < .01) continue;
        let b = v.heroBmp(it); if (b == null) continue;
        R.set(760, -80, 2020, 660);
        v.pB.setColorFilter(null); v.pB.setAlpha($i( (210 * a * v.A)));
        c.drawBitmap(b, null, R, v.pB);
      }

      v.pF.setColor(0x1CF4F1EA);
      c.drawRect(126, 0, 127.5, 1080, v.pF);
      c.drawRect(126, 526, 1860, 527.5, v.pF);

      let d = new Date();
      v.pF.setColor((0xFFF5A623|0)); c.drawCircle(178, 72, 5, v.pF);
      v.text(c, "CINEMA NOIR   ·   " + (fr != null ? fr.title.toUpperCase(Locale.US) : "HOME"), 198, 78, 15, v.tMono, (0xFF9C968B|0), 0, .24);
      let clk = new SimpleDateFormat(v.h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
      v.text(c, clk + "   ·   " + new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(d).toUpperCase(Locale.US), 1852, 78, 18, v.tMono, (0xFFEAE5DC|0), 2, .18);

      let a0 = v.A; v.A *= .35 + .65 * f;
      if (h != null && fr != null) v.text(c, String.format(Locale.US, "%02d / %02d", fr.col + 1, fr.items.size()), 172, 186, 17, v.tMono, (0xFFF5A623|0), 0, .24);
      v.text(c, v.fit(h == null ? "vanillaOS" : h.label, 960, 102, v.tBold, -.04), 168, 298 + (1 - f) * 16, 102, v.tBold, (0xFFF4F1EA|0), 0, -.04);
      v.pF.setColor((0xFFF5A623|0)); c.drawRect(172, 326, 256, 330, v.pF);
      v.text(c, h == null ? "" : v.meta(h), 172, 376, 25, v.tReg, (0xFF9E988E|0), 0, .01);
      v.A = a0;
      v.text(c, h != null && h.kind == 1 ? "OK  WATCH" : "OK  LAUNCH        MENU  OPTIONS        ◄  NAVIGATION RAIL", 172, 468, 14, v.tMono, (0xFF757067|0), 0, .2);

      if (h != null) {
        R.set(1340, 152, 1848, 438);
        if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(44, 0, 18, (0xCC000000|0));
        v.pF.setColor((0xE60E0E12|0)); c.drawRoundRect(R, 18, 18, v.pF); v.pF.clearShadowLayer();
        c.save(); P.reset(); P.addRoundRect(R, 18, 18, Path.Direction.CW); c.clipPath(P);
        if (h.anim) {
          R2.set(R.centerX() - 82, R.centerY() - 82, R.centerX() + 82, R.centerY() + 82);
          Gfx.drawCompass(v.ctx(), c, h.icon, R2, v.pB, null, $i( (255 * f)), now, v.reduced);
          if (!v.reduced) v.anim = true;
        } else if (h.big != null || h.banner != null) {
          let bb = h.big != null ? h.big : h.banner;
          v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * f))); c.drawBitmap(bb, null, R, v.pB);
        } else if (h.icon != null) {
          R2.set(R.centerX() - 78, R.centerY() - 78, R.centerX() + 78, R.centerY() + 78);
          v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * f))); c.drawBitmap(h.icon, null, R2, v.pB);
        }
        c.restore();
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.6); v.pF.setColor(0x55F5A623);
        c.drawRoundRect(R, 18, 18, v.pF); v.pF.setStyle(Paint.Style.FILL);
      }

      c.save(); c.clipRect(130, 530, 1920, 1080);
      for (let i = 0; i < v.rows.size(); i++) {
        let r = v.rows.get(i);
        let y = 594 + i * 296 - v.hY.x;
        if (y > 1100 || y < 220) continue;
        let a1 = v.A; v.A *= y < 594 ? Math.max(0, 1 - (594 - y) / 240.0) : 1;
        v.anim |= r.sx.step(v.reduced ? 1 : v.dt);
        v.text(c, r.title.toUpperCase(Locale.US), 172, y - 22, 15, v.tMono, i == v.hRow && v.zone == 1 ? (0xFFF5A623|0) : (0xFF6B6760|0), 0, .24);
        for (let j = 0; j < r.items.size(); j++) {
          let x = 172 + j * 356 - r.sx.x;
          if (x > 1940 || x < -260) continue;
          drawNoirTile(v, c, r.sc, r.items.get(j), x, y, v.zone == 1 && v.overlay == 0 && i == v.hRow && j == r.col, now);
        }
        v.A = a1;
      }
      c.restore();
      drawNoirRail(v, c);
    }
  function drawNoirTile$raw(v, c, m, it, x, y, foc, now) {
      let s = m.get(it); if (s == null) { s = new Spring(1, 300, 22, .0005); m.put(it, s); }
      s.set(foc ? 1.07 : 1.0); if (v.reduced) s.snap(s.target); else v.anim |= s.step(v.dt);
      let sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .07)), cx = x + 160, cy = y + 90;
      c.save(); c.scale(sc, sc, cx, cy);
      R.set(x, y, x + 320, y + 180);
      v.pF.setColor(v.mul((0xFF121215|0), 1)); c.drawRoundRect(R, 12, 12, v.pF);
      if (it.anim) {
        R2.set(cx - 46, y + 22, cx + 46, y + 114);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, $i( (255 * v.A)), now, v.reduced);
        if (!v.reduced) v.anim = true;
        v.text(c, it.label, cx, y + 154, 22, v.tMed, (0xFFF4F1EA|0), 1, .02);
      } else if (it.banner != null) {
        if (it.shader == null) it.shader = new BitmapShader(it.banner, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        M.setScale(320.0 / it.banner.getWidth(), 180.0 / it.banner.getHeight()); M.postTranslate(x, y); it.shader.setLocalMatrix(M);
        v.pG.setShader(it.shader); v.pG.setAlpha($i( ((180 + 75 * k) * v.A)));
        c.drawRoundRect(R, 12, 12, v.pG); v.pG.setShader(null);
      } else if (it.kind == 1) {
        v.text(c, v.fit(it.label, 280, 42, v.tBold, -.03), cx, cy + 8, 42, v.tBold, foc ? (0xFFF5A623|0) : (0xFFEAE5DC|0), 1, -.03);
        v.text(c, it.sub.toUpperCase(Locale.US), cx, y + 150, 14, v.tMono, (0xFF8C877E|0), 1, .2);
      } else {
        if (it.icon != null) { R2.set(cx - 42, y + 26, cx + 42, y + 110); v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * v.A))); c.drawBitmap(it.icon, null, R2, v.pB); }
        v.text(c, v.fit(it.label, 280, 22, v.tMed, 0), cx, y + 154, 22, v.tMed, (0xFFF4F1EA|0), 1, 0);
      }
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(foc ? 2.5 : 1.0);
      v.pF.setColor(foc ? v.mul((0xFFF5A623|0), k) : v.mul(0x28F4F1EA, 1));
      c.drawRoundRect(R, 12, 12, v.pF); v.pF.setStyle(Paint.Style.FILL);
      if (k > .02) { v.pF.setColor(v.mul((0xFFF5A623|0), k)); c.drawRect(cx - 34 * k, y + 190, cx + 34 * k, y + 193.5, v.pF); }
      c.restore();
    }
  function drawNoirTile(v, c, m, it, x, y, foc, now) {
    let s = m.get(it);
    if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawNoirTile$raw(v, c, m, it, x, y, foc, now); return; }
    c.cachedDraw('noir|' + itemKey(it), x - 4, y - 4, x + 324, y + 184, function (cc) { drawNoirTile$raw(v, cc, m, it, x, y, foc, now); });
  }
  function drawNoirRail(v, c) {
      v.pF.setColor((0xFA060608|0)); c.drawRect(0, 0, 126, 1080, v.pF);
      Gfx.logo(c, 63, 74, 44, (0xFFF5A623|0), v.pI);
      let icons = ["home", "grid", "search", "gear", "cc"];
      let rf = v.zone == 0 && v.overlay == 0;
      for (let i = 0; i < icons.length; i++) {
        let cy = 280 + i * 116;
        let active = (i == v.tab && i < 4) || (rf && v.bar == i);
        let focused = rf && v.bar == i;
        if (focused) {
          v.pF.setColor((0xFFF5A623|0)); c.drawRoundRect(0, cy - 26, 5, cy + 26, 3, 3, v.pF);
          v.pF.setColor(0x22F5A623); c.drawCircle(63, cy, 34, v.pF);
        } else if (i == v.tab && i < 4) {
          v.pF.setColor((0xFFF5A623|0)); c.drawCircle(12, cy, 3.5, v.pF);
        }
        Gfx.icon(c, icons[i], 63, cy, 30, focused ? (0xFFF5A623|0) : active ? (0xFFF4F1EA|0) : (0xFF6B6760|0), v.pI);
      }
    }
  function drawXmbHome(v, c) {
      let now = SystemClock.uptimeMillis();
      let T = v.reduced ? 0.0 : now / 1000.0;
      if (!v.reduced) v.anim = true;

      // 3 flowing translucent silk XMB wave ribbons drifting gently across screen
      for (let w = 0; w < 3; w++) {
        P.reset();
        let baseY = 480 + w * 72;
        P.moveTo(0, 1080);
        for (let i = 0; i <= 32; i++) {
          let u = i / 32.0, x = u * 1920.0;
          let y = baseY +  Math.sin(u * 4.2 + T * (0.45 + w * 0.14) + w * 1.9) * (62 + w * 18)
            +  Math.cos(u * 2.1 - T * 0.28 + w) * 34;
          P.lineTo(x, y);
        }
        P.lineTo(1920, 1080); P.close();
        v.pF.setAlpha(255);
        v.pF.setShader(new LinearGradient(0, baseY - 90, 0, baseY + 220,
          ($i( (36 - w * 7)) << 24) | 0x8CE2FF, 0x000A2644, Shader.TileMode.CLAMP));
        c.drawPath(P, v.pF); v.pF.setShader(null);
      }

      // Minimalist clock & status top-right (classic XMB corner box)
      let d = new Date();
      let clk = new SimpleDateFormat(v.h24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(d);
      let dt = new SimpleDateFormat("M/d", Locale.getDefault()).format(d);
      R.set(1640, 44, 1860, 104);
      v.pF.setColor(0x20FFFFFF); c.drawRoundRect(R, 12, 12, v.pF);
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.2); v.pF.setColor(0x40FFFFFF);
      c.drawRoundRect(R, 12, 12, v.pF); v.pF.setStyle(Paint.Style.FILL);
      v.text(c, dt + "   " + clk, R.centerX(), R.centerY() + 9, 25, v.tMed, (0xFFF2F8FF|0), 1, .02);

      // Build XMB Horizontal Categories: [rows..., Search, Settings, Control Center]
      let nRows = v.rows.size();
      let totalCats = nRows + 3;
      let focusX = 480.0, barY = 310.0;

      // Horizontal XMB Category Bar (gliding smoothly across focusX = 480)
      for (let i = 0; i < totalCats; i++) {
        let dx = i - v.xmbCatX.x;
        let cx = focusX + dx * 224.0;
        if (cx < -120 || cx > 2040) continue;
        let isCur = Math.abs(dx) < .45;
        let sc = isCur ? 1.24 : 0.88;
        let al = Math.max(0.25, Math.min(1.0, 1.05 - Math.abs(dx) * 0.22));
        let catIcon = i < nRows ? xmbRowIcon(v.rows.get(i).title) : (i == nRows ? "search" : i == nRows + 1 ? "gear" : "cc");
        let catName = i < nRows ? v.rows.get(i).title : (i == nRows ? "Search" : i == nRows + 1 ? "Settings" : "Control");
        c.save(); c.scale(sc, sc, cx, barY);
        if (isCur) {
          v.pF.setAlpha(255);
          v.pF.setShader(new RadialGradient(cx, barY, 72, 0x5556CCF2, 0x0056CCF2, Shader.TileMode.CLAMP));
          c.drawCircle(cx, barY, 72, v.pF); v.pF.setShader(null);
        }
        Gfx.icon(c, catIcon, cx, barY, 54, ($i( (255 * al)) << 24) | 0xFFFFFF, v.pI);
        c.restore();
        v.text(c, catName, cx, barY + 72, isCur ? 22 : 18, isCur ? v.tBold : v.tReg,
          ($i( ((isCur ? 255 : 145) * al)) << 24) | 0xE8F6FF, 1, .02);
      }

      // Vertical XMB Item Column intersecting right at x = 480!
      let catIdx = Math.max(0, Math.min(totalCats - 1, v.xmbCat));
      if (catIdx < nRows) {
        let r = v.rows.get(catIdx);
        let focusY = 560.0;
        c.save(); c.clipRect(240, 416, 1860, 976);
        for (let j = 0; j < r.items.size(); j++) {
          let dy = j - v.xmbRowY.x;
          let cy = focusY + dy * 158.0;
          if (cy < 320 || cy > 1140) continue;
          let it = r.items.get(j);
          let isFoc = Math.abs(dy) < .45 && v.overlay == 0;
          let dist = Math.abs(dy);
          let al = Math.max(0.0, Math.min(1.0, 1.05 - dist * 0.28));
          if (al < .03) continue;
          let sz = isFoc ? 124.0 : 86.0;
          let ia = $i( (255 * al * v.A));

          if (isFoc) {
            v.pF.setAlpha(255);
            v.pF.setShader(new RadialGradient(focusX, cy, 118, 0x5856CCF2, 0x0056CCF2, Shader.TileMode.CLAMP));
            c.drawCircle(focusX, cy, 118, v.pF); v.pF.setShader(null);
          }
          R.set(focusX - sz / 2.0, cy - sz / 2.0, focusX + sz / 2.0, cy + sz / 2.0);
          c.save(); P.reset(); P.addRoundRect(R, sz * .22, sz * .22, Path.Direction.CW); c.clipPath(P);
          if (it.anim) {
            v.pF.setColor((ia << 24) | 0x0A1517); c.drawRect(R, v.pF);
            let pad = sz * .12; R2.set(R.left + pad, R.top + pad, R.right - pad, R.bottom - pad);
            Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, ia, now, v.reduced);
          } else if (it.icon != null) {
            v.pB.setColorFilter(null); v.pB.setAlpha(ia); c.drawBitmap(it.icon, null, R, v.pB);
          } else if (it.banner != null) {
            v.pB.setColorFilter(null); v.pB.setAlpha(ia); c.drawBitmap(it.banner, null, R, v.pB);
          } else {
            v.pF.setColor((ia << 24) | 0x16385C); c.drawRect(R, v.pF);
            Gfx.icon(c, "tv", focusX, cy, sz * .5, (ia << 24) | 0xFFFFFF, v.pI);
          }
          c.restore();

          // Crisp title & metadata beside the icon (classic XMB vertical text alignment!)
          let tx = focusX + 94.0;
          v.text(c, v.fit(it.label, 940, isFoc ? 38 : 26, isFoc ? v.tBold : v.tReg, -.01),
            tx, cy + (isFoc ? 4 : 9), isFoc ? 38 : 26, isFoc ? v.tBold : v.tReg, (ia << 24) | 0xF5FBFF, 0, -.01);
          if (isFoc) {
            v.text(c, v.meta(it).toUpperCase(Locale.US), tx + 2, cy + 38, 15, v.tMono, ($i( (ia * .75)) << 24) | 0x9ADFFF, 0, .18);
          }
        }
        c.restore();
      } else {
        // Utility XMB Column (Search / Settings / Control Center)
        let msg = catIdx == nRows ? "Press OK to search all apps" : catIdx == nRows + 1 ? "Press OK to open Settings" : "Press OK to open Control Center";
        v.text(c, msg, focusX + 94, 568, 30, v.tMed, (0xDDF0FAFF|0), 0, 0);
      }

      // Subtle bottom key legend
      v.text(c, "◄►  CATEGORY      ·      ▲▼  SELECT      ·      OK  OPEN      ·      MENU  OPTIONS", 960, 1034, 14, v.tMono, (0x80B8E4FF|0), 1, .18);
    }
  function xmbRowIcon(title) {
      if ("Favorites".equals(title)) return "star";
      if ("Recent".equals(title)) return "play";
      if ("Inputs".equals(title)) return "tv";
      return "grid";
    }
  function drawRetroHome(v, c) {
      let now = SystemClock.uptimeMillis();
      let h = v.hero;
      let fr = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));
      let blink = ($idiv(now , 600)) % 2 == 0;
      if (!v.reduced) v.anim = true;

      // Top CRT Broadcast OSD bar
      v.pF.setColor((0xFF39FF88|0)); if (blink) c.drawCircle(92, 168, 6.5, v.pF);
      v.text(c, "CH-0" + (v.hRow + 1) + "  //  " + (fr != null ? fr.title.toUpperCase(Locale.US) : "READY"), 114, 175, 18, v.tMono, (0xFF39FF88|0), 0, .18);
      let d = new Date();
      let ts = new SimpleDateFormat(v.h24 ? "HH:mm:ss" : "h:mm:ss a", Locale.getDefault()).format(d);
      v.text(c, "1080P  60HZ  //  " + ts, 1840, 175, 18, v.tMono, (0xFF38F9FF|0), 2, .16);

      // Double phosphor hairline rule
      v.pF.setColor(0x5539FF88); c.drawRect(76, 198, 1844, 200, v.pF);
      v.pF.setColor(0x2838F9FF); c.drawRect(76, 204, 1844, 205.5, v.pF);

      // Hero Left Terminal Block
      v.text(c, "> " + v.fit(h == null ? "VANILLA_OS" : h.label.toUpperCase(Locale.US), 1040, 74, v.tMono, -.02), 76, 318, 74, v.tMono, (0xFFE8FFF2|0), 0, -.02);
      v.text(c, "[ " + (h == null ? "SYSTEM" : v.meta(h).toUpperCase(Locale.US)) + " ]", 82, 376, 20, v.tMono, (0xFF38F9FF|0), 0, .16);
      v.text(c, "EXEC: [OK]   OPTIONS: [MENU]   NAV: [D-PAD]", 82, 444, 15, v.tMono, (0x9939FF88|0), 0, .18);

      // Right Phosphor Monitor Box
      if (h != null) {
        R.set(1330, 232, 1840, 488);
        v.pF.setColor((0xDD06120F|0)); c.drawRoundRect(R, 8, 8, v.pF);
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
        v.pF.setColor(0x22000000); for (let sy = R.top; sy < R.bottom; sy += 6) c.drawRect(R.left, sy, R.right, sy + 2, v.pF);
        c.restore();
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.2); v.pF.setColor((0xAA39FF88|0));
        c.drawRoundRect(R, 8, 8, v.pF); v.pF.setStyle(Paint.Style.FILL);
      }

      // Cartridge Rows
      c.save(); c.clipRect(0, 520, 1920, 1080);
      for (let i = 0; i < v.rows.size(); i++) {
        let r = v.rows.get(i);
        let y = 588 + i * 296 - v.hY.x; if (y > 1100 || y < 220) continue;
        let a1 = v.A; v.A *= y < 588 ? Math.max(0, 1 - (588 - y) / 240.0) : 1;
        v.anim |= r.sx.step(v.reduced ? 1 : v.dt);
        v.text(c, "// " + r.title.toUpperCase(Locale.US), 80, y - 22, 16, v.tMono, i == v.hRow && v.zone == 1 ? (0xFF39FF88|0) : 0x6639FF88, 0, .2);
        for (let j = 0; j < r.items.size(); j++) {
          let x = 80 + j * 360 - r.sx.x; if (x > 1940 || x < -340) continue;
          drawRetroTile(v, c, r.sc, r.items.get(j), x, y, v.zone == 1 && v.overlay == 0 && i == v.hRow && j == r.col, now);
        }
        v.A = a1;
      }
      c.restore();
    }
  function drawRetroTile$raw(v, c, m, it, x, y, foc, now) {
      let s = m.get(it); if (s == null) { s = new Spring(1, 320, 22, .0005); m.put(it, s); }
      s.set(foc ? 1.075 : 1.0); if (v.reduced) s.snap(s.target); else v.anim |= s.step(v.dt);
      let sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .075)), cx = x + 160, cy = y + 90;
      c.save(); c.scale(sc, sc, cx, cy);
      R.set(x, y, x + 320, y + 180);
      if (foc && Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(28, 0, 0, (0x8839FF88|0));
      v.pF.setColor(v.mul((0xFF0A1713|0), 1)); c.drawRoundRect(R, 8, 8, v.pF); v.pF.clearShadowLayer();
      c.save(); P.reset(); P.addRoundRect(R, 8, 8, Path.Direction.CW); c.clipPath(P);
      if (it.anim) {
        R2.set(cx - 46, y + 22, cx + 46, y + 114);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, $i( (255 * v.A)), now, v.reduced);
        v.text(c, it.label.toUpperCase(Locale.US), cx, y + 154, 18, v.tMono, (0xFF39FF88|0), 1, .1);
      } else if (it.banner != null) {
        v.pB.setColorFilter(null); v.pB.setAlpha($i( ((190 + 65 * k) * v.A))); c.drawBitmap(it.banner, null, R, v.pB);
      } else {
        if (it.icon != null) { R2.set(cx - 42, y + 24, cx + 42, y + 108); v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * v.A))); c.drawBitmap(it.icon, null, R2, v.pB); }
        v.text(c, v.fit(it.label.toUpperCase(Locale.US), 280, 18, v.tMono, .08), cx, y + 152, 18, v.tMono, (0xFFD2FFE4|0), 1, .08);
      }
      c.restore();
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(foc ? 3.0 : 1.3);
      v.pF.setColor(foc ? v.mul((0xFF39FF88|0), 1) : v.mul(0x4439FF88, 1));
      c.drawRoundRect(R, 8, 8, v.pF); v.pF.setStyle(Paint.Style.FILL);
      c.restore();
    }
  function drawRetroTile(v, c, m, it, x, y, foc, now) {
    let s = m.get(it);
    if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawRetroTile$raw(v, c, m, it, x, y, foc, now); return; }
    c.cachedDraw('retro|' + itemKey(it), x - 4, y - 4, x + 324, y + 184, function (cc) { drawRetroTile$raw(v, cc, m, it, x, y, foc, now); });
  }
  function drawNordicHome(v, c) {
      let now = SystemClock.uptimeMillis();
      let h = v.hero;
      let fr = v.rows.isEmpty() ? null : v.rows.get(Math.min(v.hRow, v.rows.size() - 1));
      let f = v.heroF.x;

      // Clean warm architectural hairline beneath header
      v.pF.setColor(0x18262420); c.drawRect(80, 134, 1840, 135.5, v.pF);

      // Editorial daylight hero: generous calm breathing room + warm terracotta accent
      let a0 = v.A; v.A *= .35 + .65 * f;
      if (fr != null) v.text(c, fr.title.toUpperCase(Locale.US) + "   —   " + String.format(Locale.US, "%02d / %02d", fr.col + 1, fr.items.size()), 80, 212, 15, v.tMono, (0xFFD96B43|0), 0, .22);
      v.text(c, v.fit(h == null ? "vanillaOS" : h.label, 980, 96, v.tBold, -.035), 76, 322 + (1 - f) * 14, 96, v.tBold, (0xFF232523|0), 0, -.035);
      v.text(c, h == null ? "" : v.meta(h), 80, 382, 26, v.tReg, (0xFF706C64|0), 0, 0);
      v.A = a0;
      v.pF.setColor((0xFFD96B43|0)); c.drawRoundRect(80, 424, 148, 429, 3, 3, v.pF);
      v.text(c, "OK  OPEN        MENU  OPTIONS", 168, 432, 14, v.tMono, (0xFF7B766E|0), 0, .2);

      // Warm matte framed hero artwork card on right
      if (h != null) {
        R.set(1260, 174, 1840, 496);
        if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(42, 0, 18, 0x26382C1E);
        v.pF.setColor((0xFFFCFBF8|0)); c.drawRoundRect(R, 28, 28, v.pF); v.pF.clearShadowLayer();
        c.save(); P.reset(); P.addRoundRect(R, 28, 28, Path.Direction.CW); c.clipPath(P);
        if (h.anim) {
          v.pF.setColor((0xFF0E1B1C|0)); c.drawRect(R, v.pF);
          R2.set(R.centerX() - 88, R.centerY() - 88, R.centerX() + 88, R.centerY() + 88);
          Gfx.drawCompass(v.ctx(), c, h.icon, R2, v.pB, null, $i( (255 * f)), now, v.reduced);
          if (!v.reduced) v.anim = true;
        } else if (h.big != null || h.banner != null) {
          v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * f))); c.drawBitmap(h.big != null ? h.big : h.banner, null, R, v.pB);
        } else if (h.icon != null) {
          R2.set(R.centerX() - 82, R.centerY() - 82, R.centerX() + 82, R.centerY() + 82);
          v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * f))); c.drawBitmap(h.icon, null, R2, v.pB);
        }
        c.restore();
      }

      // Airy warm matte cards
      c.save(); c.clipRect(0, 534, 1920, 1080);
      for (let i = 0; i < v.rows.size(); i++) {
        let r = v.rows.get(i);
        let y = 598 + i * 298 - v.hY.x; if (y > 1100 || y < 220) continue;
        let a1 = v.A; v.A *= y < 598 ? Math.max(0, 1 - (598 - y) / 240.0) : 1;
        v.anim |= r.sx.step(v.reduced ? 1 : v.dt);
        v.text(c, r.title.toUpperCase(Locale.US), 80, y - 24, 15, v.tMono, i == v.hRow && v.zone == 1 ? (0xFFD96B43|0) : (0xFF8B857B|0), 0, .22);
        for (let j = 0; j < r.items.size(); j++) {
          let x = 80 + j * 360 - r.sx.x; if (x > 1940 || x < -340) continue;
          drawNordicTile(v, c, r.sc, r.items.get(j), x, y, v.zone == 1 && v.overlay == 0 && i == v.hRow && j == r.col, now);
        }
        v.A = a1;
      }
      c.restore();
    }
  function drawNordicTile$raw(v, c, m, it, x, y, foc, now) {
      let s = m.get(it); if (s == null) { s = new Spring(1, 300, 22, .0005); m.put(it, s); }
      s.set(foc ? 1.08 : 1.0); if (v.reduced) s.snap(s.target); else v.anim |= s.step(v.dt);
      let sc = s.x, k = Math.max(0, Math.min(1, (sc - 1) / .08)), cx = x + 160, cy = y + 90;
      c.save(); c.scale(sc, sc, cx, cy);
      R.set(x, y, x + 320, y + 180);
      if (Build.VERSION.SDK_INT >= 28) v.pF.setShadowLayer(16 + 26 * k, 0, 8 + 12 * k, ($i( ((24 + 28 * k) * v.A)) << 24) | 0x382818);
      v.pF.setColor(v.mul((0xFFFCFBF8|0), 1)); c.drawRoundRect(R, 24, 24, v.pF); v.pF.clearShadowLayer();
      c.save(); P.reset(); P.addRoundRect(R, 24, 24, Path.Direction.CW); c.clipPath(P);
      if (it.anim) {
        v.pF.setColor((0xFF0E1B1C|0)); c.drawRect(R, v.pF);
        R2.set(cx - 46, y + 22, cx + 46, y + 114);
        Gfx.drawCompass(v.ctx(), c, it.icon, R2, v.pB, null, $i( (255 * v.A)), now, v.reduced);
        if (!v.reduced) v.anim = true;
        v.text(c, it.label, cx, y + 154, 22, v.tMed, (0xFFF5F1EA|0), 1, 0);
      } else if (it.banner != null) {
        v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * v.A))); c.drawBitmap(it.banner, null, R, v.pB);
      } else {
        if (it.icon != null) { R2.set(cx - 44, y + 24, cx + 44, y + 112); v.pB.setColorFilter(null); v.pB.setAlpha($i( (255 * v.A))); c.drawBitmap(it.icon, null, R2, v.pB); }
        v.text(c, v.fit(it.label, 280, 22, v.tMed, 0), cx, y + 154, 22, v.tMed, (0xFF262926|0), 1, 0);
      }
      c.restore();
      if (k > .02) {
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.6); v.pF.setColor(v.mul((0xFFD96B43|0), k));
        c.drawRoundRect(R, 24, 24, v.pF); v.pF.setStyle(Paint.Style.FILL);
        v.pF.setColor(v.mul((0xFFD96B43|0), k)); c.drawRoundRect(cx - 28 * k, y + 190, cx + 28 * k, y + 194, 2, 2, v.pF);
      }
      c.restore();
    }
  function drawNordicTile(v, c, m, it, x, y, foc, now) {
    let s = m.get(it);
    if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawNordicTile$raw(v, c, m, it, x, y, foc, now); return; }
    c.cachedDraw('nordic|' + itemKey(it), x - 44, y - 44, x + 364, y + 236, function (cc) { drawNordicTile$raw(v, cc, m, it, x, y, foc, now); });
  }
  function drawStylePreview(v, c, box, st) {
      c.save();
      P.reset(); P.addRoundRect(box, 26, 26, Path.Direction.CW);
      c.clipPath(P);
      v.pF.setAlpha(255); v.pF.setStyle(Paint.Style.FILL); v.pF.setShader(null);
      let x = box.left, y = box.top, w = box.width(), h = box.height();

      if (st == Style.VANILLA) {
        v.pF.setShader(new LinearGradient(x, y, x + w, y + h, v.dark ? (0xFF14151A|0) : (0xFFF4F5F8|0), v.dark ? (0xFF07080B|0) : (0xFFDFE2EA|0), Shader.TileMode.CLAMP));
        c.drawRect(box, v.pF); v.pF.setShader(null);
        R.set(x + w * .30, y + 18, x + w * .70, y + 40); v.pF.setColor(v.dark ? 0x33FFFFFF : (0xBBFFFFFF|0)); c.drawRoundRect(R, 11, 11, v.pF);
        R.set(x + w * .56, y + 54, x + w * .93, y + 148); v.pF.setColor(v.dark ? 0x26FFFFFF : (0xCCFFFFFF|0)); c.drawRoundRect(R, 14, 14, v.pF);
        v.text(c, "vanillaOS", x + 28, y + 112, 34, v.tBold, v.dark ? (0xFFFFFFFF|0) : (0xFF111318|0), 0, -.03);
        for (let i = 0; i < 4; i++) {
          R.set(x + 28 + i * 116, y + 174, x + 28 + i * 116 + 102, y + 230);
          v.pF.setColor(i == 0 ? (v.dark ? (0xFFFFFFFF|0) : (0xFF111318|0)) : (v.dark ? 0x22FFFFFF : (0xAAFFFFFF|0))); c.drawRoundRect(R, 10, 10, v.pF);
        }
      } else if (st == Style.APPLE_TV) {
        v.pF.setShader(new LinearGradient(x, y, x + w, y + h, [(0xFF284366|0), (0xFF152030|0), (0xFF0C0F16|0)], [0, .55, 1], Shader.TileMode.CLAMP));
        c.drawRect(box, v.pF); v.pF.setShader(null);
        // Mini tvOS status pill top-right
        R.set(x + w - 122, y + 14, x + w - 18, y + 34); v.pF.setColor((0x88384252|0)); c.drawRoundRect(R, 10, 10, v.pF);
        v.text(c, "tvOS", x + 28, y + 72, 34, v.tBold, (0xFFFFFFFF|0), 0, -.03);
        // Frosted dock pill tray with 6 colorful tiles
        R.set(x + 20, y + 146, x + w - 20, y + 216); v.pF.setColor(0x70283040); c.drawRoundRect(R, 18, 18, v.pF);
        let tc = [(0xFF141820|0), (0xFFFF375F|0), (0xFFFFFFFF|0), (0xFF34C759|0), (0xFFFA2D48|0), (0xFF0A0A0E|0)];
        for (let i = 0; i < 6; i++) {
          R.set(x + 32 + i * 78, y + 160, x + 32 + i * 78 + 68, y + 202);
          v.pF.setColor(tc[i]); c.drawRoundRect(R, 9, 9, v.pF);
        }
        // Peeking second row at bottom edge
        for (let i = 0; i < 6; i++) {
          R.set(x + 32 + i * 78, y + 230, x + 32 + i * 78 + 68, y + 260);
          v.pF.setColor(0x66405070); c.drawRoundRect(R, 8, 8, v.pF);
        }
      } else if (st == Style.WII) {
        v.pF.setColor((0xFFECEEF1|0)); c.drawRect(box, v.pF);
        v.pF.setColor(0x168090A4); for (let sy = y; sy < y + h; sy += 6) c.drawRect(x, sy, x + w, sy + 2, v.pF);
        for (let r = 0; r < 3; r++) for (let col = 0; col < 4; col++) {
          R.set(x + 42 + col * 106, y + 20 + r * 52, x + 42 + col * 106 + 94, y + 20 + r * 52 + 44);
          v.pF.setColor(r == 0 && col == 0 ? (0xFF0E2428|0) : (0xFFFFFFFF|0)); c.drawRoundRect(R, 8, 8, v.pF);
          v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(r == 0 && col == 0 ? 2.5 : 1.2);
          v.pF.setColor(r == 0 && col == 0 ? (0xFF22A9F5|0) : (0xFFB0B7C2|0)); c.drawRoundRect(R, 8, 8, v.pF); v.pF.setStyle(Paint.Style.FILL);
        }
        let wv = new Path();
        wv.moveTo(x, y + 190); wv.lineTo(x + w * .2, y + 190); wv.cubicTo(x + w * .3, y + 190, x + w * .34, y + 216, x + w * .44, y + 216);
        wv.lineTo(x + w * .56, y + 216); wv.cubicTo(x + w * .66, y + 216, x + w * .7, y + 190, x + w * .8, y + 190);
        wv.lineTo(x + w, y + 190); wv.lineTo(x + w, y + h); wv.lineTo(x, y + h); wv.close();
        v.pF.setColor((0xFFD6DAE0|0)); c.drawPath(wv, v.pF);
        v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2.5); v.pF.setColor((0xFF38B8FA|0)); c.drawPath(wv, v.pF); v.pF.setStyle(Paint.Style.FILL);
        v.pF.setColor((0xFFFFFFFF|0)); c.drawCircle(x + 48, y + 224, 18, v.pF); c.drawCircle(x + w - 48, y + 224, 18, v.pF);
      } else if (st == Style.CAROUSEL_FLAT || st == Style.CAROUSEL_3D) {
        v.pF.setColor((0xFF07090E|0)); c.drawRect(box, v.pF);
        // Soft radial icon bloom behind center
        v.pF.setShader(new RadialGradient(x + w / 2.0, y + 104, 150, 0x6629DFEB, 0x0007090E, Shader.TileMode.CLAMP));
        c.drawCircle(x + w / 2.0, y + 104, 150, v.pF); v.pF.setShader(null);
        v.text(c, "vanillaOS", x + 22, y + 34, 17, v.tBold, (0xFFFFFFFF|0), 0, -.02);
        let cols = [(0xFF22C55E|0), (0xFFEF4444|0), (0xFF2563EB|0), (0xFF0E2528|0), (0xFF10B981|0), (0xFF9333EA|0), (0xFF0EA5E9|0)];
        for (let i = -3; i <= 3; i++) {
          let mid = i == 0;
          let sc = st == Style.CAROUSEL_3D ? (1.0 / (1.0 + Math.abs(i) * 0.14)) : (mid ? 1.24 : 0.92);
          let sz = (mid ? 60.0 : 46.0) * (st == Style.CAROUSEL_3D ? sc : 1.0);
          let cx = x + w / 2.0 + i * 64.0;
          let cy = y + (st == Style.CAROUSEL_3D ? (182.0 + i * i * 3.0) : (186.0 - (mid ? 5 : 0)));
          if (mid) {
            v.pF.setShader(new RadialGradient(cx, cy, 52, (0x999CF0F8|0), 0x00000000, Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, 52, v.pF); v.pF.setShader(null);
          }
          R.set(cx - sz / 2.0, cy - sz / 2.0, cx + sz / 2.0, cy + sz / 2.0);
          v.pF.setColor(cols[i + 3]); c.drawRoundRect(R, sz * .24, sz * .24, v.pF);
        }
      } else if (st == Style.NOIR) {
        v.pF.setColor((0xFF060608|0)); c.drawRect(box, v.pF);
        v.pF.setShader(new RadialGradient(x + w * .8, y + h * .25, w * .55, 0x40F5A623, 0x00F5A623, Shader.TileMode.CLAMP));
        c.drawRect(box, v.pF); v.pF.setShader(null);
        v.pF.setColor(0x24F4F1EA); c.drawRect(x + 44, y, x + 45.5, y + h, v.pF);
        v.pF.setColor((0xFFF5A623|0)); c.drawCircle(x + 22, y + 64, 6, v.pF);
        v.text(c, "NOIR", x + 68, y + 108, 36, v.tBold, (0xFFF4F1EA|0), 0, -.03);
        v.pF.setColor((0xFFF5A623|0)); c.drawRect(x + 68, y + 122, x + 112, y + 125, v.pF);
        for (let i = 0; i < 4; i++) {
          R.set(x + 68 + i * 112, y + 166, x + 68 + i * 112 + 98, y + 222);
          v.pF.setColor((0xFF141418|0)); c.drawRoundRect(R, 7, 7, v.pF);
          v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(i == 0 ? 2 : 1);
          v.pF.setColor(i == 0 ? (0xFFF5A623|0) : 0x26F4F1EA); c.drawRoundRect(R, 7, 7, v.pF); v.pF.setStyle(Paint.Style.FILL);
        }
      } else if (st == Style.XMB) {
        v.pF.setShader(new LinearGradient(x, y, x + w, y + h, (0xFF06162E|0), (0xFF0D3358|0), Shader.TileMode.CLAMP));
        c.drawRect(box, v.pF); v.pF.setShader(null);
        // Silk wave hint
        let sw = new Path(); sw.moveTo(x, y + 160); sw.cubicTo(x + w * .35, y + 90, x + w * .65, y + 210, x + w, y + 120);
        sw.lineTo(x + w, y + h); sw.lineTo(x, y + h); sw.close();
        v.pF.setColor(0x2856CCF2); c.drawPath(sw, v.pF);
        for (let i = 0; i < 5; i++) { v.pF.setColor(i == 1 ? (0xFFFFFFFF|0) : 0x66FFFFFF); c.drawCircle(x + 80 + i * 86, y + 72, i == 1 ? 15 : 10, v.pF); }
        for (let j = 0; j < 3; j++) { R.set(x + 148, y + 112 + j * 42, x + 184, y + 144 + j * 42); v.pF.setColor(j == 0 ? (0xFF56CCF2|0) : 0x44FFFFFF); c.drawRoundRect(R, 7, 7, v.pF); }
        v.text(c, "XMB", x + 202, y + 136, 22, v.tBold, (0xFFFFFFFF|0), 0, 0);
      } else if (st == Style.RETRO) {
        v.pF.setColor((0xFF06120E|0)); c.drawRect(box, v.pF);
        v.pF.setColor(0x2239FF88); for (let sy = y; sy < y + h; sy += 6) c.drawRect(x, sy, x + w, sy + 1.5, v.pF);
        v.text(c, "> CRT-90", x + 28, y + 74, 28, v.tMono, (0xFF39FF88|0), 0, .06);
        v.pF.setColor(0x5539FF88); c.drawRect(x + 28, y + 92, x + w - 28, y + 94, v.pF);
        for (let i = 0; i < 4; i++) {
          R.set(x + 28 + i * 116, y + 148, x + 28 + i * 116 + 102, y + 216);
          v.pF.setColor((0xFF0A1D16|0)); c.drawRoundRect(R, 5, 5, v.pF);
          v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(i == 0 ? 2.5 : 1);
          v.pF.setColor(i == 0 ? (0xFF39FF88|0) : 0x4439FF88); c.drawRoundRect(R, 5, 5, v.pF); v.pF.setStyle(Paint.Style.FILL);
        }
      } else { // Nordic Mist
        v.pF.setShader(new LinearGradient(x, y, x, y + h, (0xFFF7F4EE|0), (0xFFE6DFD2|0), Shader.TileMode.CLAMP));
        c.drawRect(box, v.pF); v.pF.setShader(null);
        v.text(c, "Nordic", x + 32, y + 84, 34, v.tBold, (0xFF232523|0), 0, -.03);
        v.pF.setColor((0xFFD96B43|0)); c.drawRoundRect(x + 32, y + 98, x + 84, y + 102, 2, 2, v.pF);
        for (let i = 0; i < 4; i++) {
          R.set(x + 32 + i * 116, y + 150, x + 32 + i * 116 + 102, y + 220);
          v.pF.setColor((0xFFFCFBF8|0)); c.drawRoundRect(R, 12, 12, v.pF);
          if (i == 0) { v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(2); v.pF.setColor((0xFFD96B43|0)); c.drawRoundRect(R, 12, 12, v.pF); v.pF.setStyle(Paint.Style.FILL); }
        }
      }

      c.restore();
      v.pF.setStyle(Paint.Style.STROKE); v.pF.setStrokeWidth(1.5);
      v.pF.setColor(v.mul(v.cFg, .16)); c.drawRoundRect(box, 26, 26, v.pF);
      v.pF.setStyle(Paint.Style.FILL);
    }
  Object.defineProperty($S, "R", {get: () => R, set: (v$) => { R = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "R2", {get: () => R2, set: (v$) => { R2 = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "P", {get: () => P, set: (v$) => { P = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "M", {get: () => M, set: (v$) => { M = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "CAM", {get: () => CAM, set: (v$) => { CAM = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII_GX0", {get: () => WII_GX0, set: (v$) => { WII_GX0 = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII_GY0", {get: () => WII_GY0, set: (v$) => { WII_GY0 = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII_CW", {get: () => WII_CW, set: (v$) => { WII_CW = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII_CH", {get: () => WII_CH, set: (v$) => { WII_CH = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII_GAPX", {get: () => WII_GAPX, set: (v$) => { WII_GAPX = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII_GAPY", {get: () => WII_GAPY, set: (v$) => { WII_GAPY = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII_PAGE_STRIDE", {get: () => WII_PAGE_STRIDE, set: (v$) => { WII_PAGE_STRIDE = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiDockBmp", {get: () => wiiDockBmp, set: (v$) => { wiiDockBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiEmptyBmp", {get: () => wiiEmptyBmp, set: (v$) => { wiiEmptyBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiOrbBmp", {get: () => wiiOrbBmp, set: (v$) => { wiiOrbBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiSdBmp", {get: () => wiiSdBmp, set: (v$) => { wiiSdBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiPillBmp", {get: () => wiiPillBmp, set: (v$) => { wiiPillBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiPrevBgBmp", {get: () => wiiPrevBgBmp, set: (v$) => { wiiPrevBgBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "lastClkTick", {get: () => lastClkTick, set: (v$) => { lastClkTick = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "lastClk24", {get: () => lastClk24, set: (v$) => { lastClk24 = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "cachedWiiTime", {get: () => cachedWiiTime, set: (v$) => { cachedWiiTime = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "cachedWiiAmPm", {get: () => cachedWiiAmPm, set: (v$) => { cachedWiiAmPm = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "cachedWiiDate", {get: () => cachedWiiDate, set: (v$) => { cachedWiiDate = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "cachedTvTime", {get: () => cachedTvTime, set: (v$) => { cachedTvTime = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "TVOS_SPECULAR", {get: () => TVOS_SPECULAR, set: (v$) => { TVOS_SPECULAR = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "TVOS_VIG_L", {get: () => TVOS_VIG_L, set: (v$) => { TVOS_VIG_L = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "TVOS_VIG_B", {get: () => TVOS_VIG_B, set: (v$) => { TVOS_VIG_B = v$; }, enumerable: true, configurable: true});
  $S.refreshClockCache = refreshClockCache;
  $S.wiiSlotRect = wiiSlotRect;
  $S.ensureWiiCaches = ensureWiiCaches;
  $S.getWiiCard = getWiiCard;
  $S.drawWiiHome = drawWiiHome;
  $S.drawWiiChannelFast = drawWiiChannelFast;
  $S.drawWiiArrow = drawWiiArrow;
  $S.drawWiiDockFast = drawWiiDockFast;
  $S.drawWiiOrbFast = drawWiiOrbFast;
  $S.drawWiiPreview = drawWiiPreview;
  $S.drawWiiPillFast = drawWiiPillFast;
  $S.drawAppleTvHome = drawAppleTvHome;
  $S.drawAppleTvTile = drawAppleTvTile;
  $S.drawAppleTvStatusPill = drawAppleTvStatusPill;
  $S.drawAppleTvSidebar = drawAppleTvSidebar;
  $S.drawCarouselHome = drawCarouselHome;
  $S.drawCarFlatTile = drawCarFlatTile;
  $S.drawCar3DTile = drawCar3DTile;
  $S.drawCleanSquircle = drawCleanSquircle;
  $S.drawNoirHome = drawNoirHome;
  $S.drawNoirTile = drawNoirTile;
  $S.drawNoirRail = drawNoirRail;
  $S.drawXmbHome = drawXmbHome;
  $S.xmbRowIcon = xmbRowIcon;
  $S.drawRetroHome = drawRetroHome;
  $S.drawRetroTile = drawRetroTile;
  $S.drawNordicHome = drawNordicHome;
  $S.drawNordicTile = drawNordicTile;
  $S.drawStylePreview = drawStylePreview;
  return $S;
})();
