// Generated from Support.java by tools/j2js.py — do not edit; put changes in overrides.js.
var Gfx = (function () {
  const $S = {};
  let R = new RectF();
  let P = new Path(), Q = new Path();
  let PM = new PathMeasure();
  let D = new Path();
  let compassMovie = null;
  let compassFrame = null;
  let compassCanvas = null;
  let compassDur = 1450, lastMovieMs = -1;
  let wiiDockBmp = null, wiiEmptyBmp = null, wiiOrbBmp = null, wiiPrevBgBmp = null, wiiPillBmp = null, wiiSdBmp = null, wiiArrL = null, wiiArrR = null;
  function logo(c, cx, cy, h, color, p) {
      let s = h / 887.0; c.save(); c.translate(cx - 606.0 * s, cy - 621.5 * s); c.scale(s, s);
      p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(62); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(color);
      c.drawCircle(503, 468, 266, p);
      P.reset(); P.moveTo(493, 769); P.lineTo(887.3, 1025.1); R.set(861, 920, 975, 1034); P.arcTo(R, 122.5, -147.9, false); P.lineTo(786, 560);
      c.drawPath(P, p); c.restore(); p.setStyle(Paint.Style.FILL);
    }
  function icon$raw(c, n, x, y, s, color, p) {
      let u = s / 2; p.setShader(null); p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.09);
      p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); P.reset();
      switch (n) {
        case "moon": P.addCircle(x, y, u * .8, Path.Direction.CW); Q.reset(); Q.addCircle(x + u * .45, y - u * .35, u * .68, Path.Direction.CW); P.op(Q, Path.Op.DIFFERENCE); p.setStyle(Paint.Style.FILL); c.drawPath(P, p); break;
        case "sun": c.drawCircle(x, y, u * .36, p); for (let i = 0; i < 8; i++) { let a = i * Math.PI / 4; c.drawLine(x +  Math.cos(a) * u * .62, y +  Math.sin(a) * u * .62, x +  Math.cos(a) * u * .9, y +  Math.sin(a) * u * .9, p); } break;
        case "shield": P.moveTo(x, y - u * .9); P.lineTo(x + u * .75, y - u * .6); P.lineTo(x + u * .7, y + u * .1); P.quadTo(x + u * .55, y + u * .7, x, y + u * .95); P.quadTo(x - u * .55, y + u * .7, x - u * .7, y + u * .1); P.lineTo(x - u * .75, y - u * .6); P.close(); c.drawPath(P, p); break;
        case "vol": P.moveTo(x - u * .85, y - u * .3); P.lineTo(x - u * .45, y - u * .3); P.lineTo(x, y - u * .75); P.lineTo(x, y + u * .75); P.lineTo(x - u * .45, y + u * .3); P.lineTo(x - u * .85, y + u * .3); P.close(); c.drawPath(P, p);
          R.set(x - u * .2, y - u * .5, x + u * .6, y + u * .5); c.drawArc(R, -50, 100, false, p); R.set(x - u * .25, y - u * .9, x + u * .95, y + u * .9); c.drawArc(R, -50, 100, false, p); break;
        case "wifi": for (let i = 1; i <= 3; i++) { let r = u * .33 * i; R.set(x - r, y + u * .55 - r, x + r, y + u * .55 + r); c.drawArc(R, 225, 90, false, p); } p.setStyle(Paint.Style.FILL); c.drawCircle(x, y + u * .55, u * .1, p); break;
        case "gear": c.drawCircle(x, y, u * .32, p); for (let i = 0; i < 8; i++) { let a = i * Math.PI / 4; c.drawLine(x +  Math.cos(a) * u * .55, y +  Math.sin(a) * u * .55, x +  Math.cos(a) * u * .85, y +  Math.sin(a) * u * .85, p); } R.set(x - u * .6, y - u * .6, x + u * .6, y + u * .6); c.drawOval(R, p); break;
        case "tv": R.set(x - u * .9, y - u * .6, x + u * .9, y + u * .45); c.drawRoundRect(R, u * .12, u * .12, p); c.drawLine(x - u * .4, y + u * .8, x + u * .4, y + u * .8, p); break;
        case "cc": c.drawLine(x - u * .8, y - u * .35, x + u * .8, y - u * .35, p); c.drawLine(x - u * .8, y + u * .35, x + u * .8, y + u * .35, p); p.setStyle(Paint.Style.FILL); c.drawCircle(x + u * .35, y - u * .35, u * .22, p); c.drawCircle(x - u * .35, y + u * .35, u * .22, p); break;
        case "home": P.moveTo(x - u * .8, y - u * .05); P.lineTo(x, y - u * .8); P.lineTo(x + u * .8, y - u * .05); P.moveTo(x - u * .55, y - u * .25); P.lineTo(x - u * .55, y + u * .8); P.lineTo(x + u * .55, y + u * .8); P.lineTo(x + u * .55, y - u * .25); c.drawPath(P, p); break;
        case "bt": P.moveTo(x - u * .45, y - u * .42); P.lineTo(x + u * .42, y + u * .4); P.lineTo(x, y + u * .85); P.lineTo(x, y - u * .85); P.lineTo(x + u * .42, y - u * .4); P.lineTo(x - u * .45, y + u * .42); c.drawPath(P, p); break;
        case "search": c.drawCircle(x - u * .15, y - u * .15, u * .55, p); c.drawLine(x + u * .26, y + u * .26, x + u * .8, y + u * .8, p); break;
        case "mute": P.moveTo(x - u * .85, y - u * .3); P.lineTo(x - u * .45, y - u * .3); P.lineTo(x, y - u * .75); P.lineTo(x, y + u * .75); P.lineTo(x - u * .45, y + u * .3); P.lineTo(x - u * .85, y + u * .3); P.close(); c.drawPath(P, p);
          c.drawLine(x + u * .3, y - u * .3, x + u * .85, y + u * .3, p); c.drawLine(x + u * .85, y - u * .3, x + u * .3, y + u * .3, p); break;
        case "power": R.set(x - u * .72, y - u * .66, x + u * .72, y + u * .78); c.drawArc(R, -55, 290, false, p); c.drawLine(x, y - u * .9, x, y - u * .05, p); break;
        case "grid": for (let i = 0; i < 4; i++) { let gx = x + (i % 2 == 0 ? -u * .8 : u * .1), gy = y + (i < 2 ? -u * .8 : u * .1); R.set(gx, gy, gx + u * .7, gy + u * .7); c.drawRoundRect(R, u * .14, u * .14, p); } break;
        case "palette": c.drawCircle(x, y, u * .78, p); p.setStyle(Paint.Style.FILL);
          c.drawCircle(x - u * .32, y - u * .24, u * .14, p); c.drawCircle(x + u * .28, y - u * .26, u * .14, p);
          c.drawCircle(x - u * .26, y + u * .28, u * .14, p); c.drawCircle(x + u * .32, y + u * .24, u * .16, p); break;
        case "star": for (let i = 0; i < 10; i++) { let a = -Math.PI / 2 + i * Math.PI / 5; let rr = (i % 2 == 0) ? u * .85 : u * .38;
          let px = x +  Math.cos(a) * rr, py = y +  Math.sin(a) * rr; if (i == 0) P.moveTo(px, py); else P.lineTo(px, py); } P.close(); c.drawPath(P, p); break;
        case "info": c.drawCircle(x, y, u * .82, p); c.drawLine(x, y - u * .08, x, y + u * .44, p); p.setStyle(Paint.Style.FILL); c.drawCircle(x, y - u * .36, u * .11, p); break;
        case "play": P.moveTo(x - u * .42, y - u * .68); P.lineTo(x + u * .66, y); P.lineTo(x - u * .42, y + u * .68); P.close(); c.drawPath(P, p); break;
        case "music": c.drawLine(x - u * .22, y + u * .48, x - u * .22, y - u * .55, p); c.drawLine(x - u * .22, y - u * .55, x + u * .58, y - u * .72, p);
          c.drawLine(x + u * .58, y - u * .72, x + u * .58, y + u * .30, p); p.setStyle(Paint.Style.FILL);
          c.drawCircle(x - u * .42, y + u * .50, u * .24, p); c.drawCircle(x + u * .38, y + u * .32, u * .24, p); break;
        case "mail": R.set(x - u * .82, y - u * .56, x + u * .82, y + u * .56); c.drawRoundRect(R, u * .14, u * .14, p);
          P.moveTo(x - u * .76, y - u * .48); P.lineTo(x, y + u * .12); P.lineTo(x + u * .76, y - u * .48); c.drawPath(P, p); break;
        case "sd": P.moveTo(x - u * .58, y - u * .78); P.lineTo(x + u * .24, y - u * .78); P.lineTo(x + u * .58, y - u * .44);
          P.lineTo(x + u * .58, y + u * .78); P.lineTo(x - u * .58, y + u * .78); P.close(); c.drawPath(P, p);
          c.drawLine(x - u * .26, y - u * .52, x - u * .26, y - u * .22, p); c.drawLine(x + u * .04, y - u * .52, x + u * .04, y - u * .22, p); break;
        case "eye": R.set(x - u * .86, y - u * .46, x + u * .86, y + u * .46); c.drawOval(R, p); c.drawCircle(x, y, u * .24, p); break;
        case "up": c.drawLine(x, y + u * .68, x, y - u * .62, p); P.moveTo(x - u * .45, y - u * .18); P.lineTo(x, y - u * .66); P.lineTo(x + u * .45, y - u * .18); c.drawPath(P, p); break;
        case "trash": c.drawLine(x - u * .68, y - u * .46, x + u * .68, y - u * .46, p); c.drawLine(x - u * .28, y - u * .74, x + u * .28, y - u * .74, p);
          P.moveTo(x - u * .52, y - u * .46); P.lineTo(x - u * .42, y + u * .74); P.lineTo(x + u * .42, y + u * .74); P.lineTo(x + u * .52, y - u * .46); c.drawPath(P, p); break;
        case "remote": R.set(x - u * .44, y - u * .86, x + u * .44, y + u * .86); c.drawRoundRect(R, u * .26, u * .26, p);
          c.drawCircle(x, y - u * .28, u * .22, p); p.setStyle(Paint.Style.FILL); c.drawCircle(x, y + u * .36, u * .10, p); break;
        default: P.moveTo(x - u * .25, y - u * .5); P.lineTo(x + u * .25, y); P.lineTo(x - u * .25, y + u * .5); c.drawPath(P, p);
      }
      p.setStyle(Paint.Style.FILL);
    }
  function icon(c, n, x, y, s, color, p) {
    let e = s * 0.7 + 3;
    c.cachedDraw('ic|' + n + '|' + s + '|' + color, x - e, y - e, x + e, y + e, function (cc) { icon$raw(cc, n, x, y, s, color, p); });
    p.setShader(null); p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.09); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
  }
  function font(w) {
      if (Build.VERSION.SDK_INT >= 28) return Typeface.create(Typeface.DEFAULT, w, false);
      return Typeface.create(w >= 700 ? "sans-serif" : w >= 500 ? "sans-serif-medium" : w <= 300 ? "sans-serif-light" : "sans-serif", w >= 700 ? Typeface.BOLD : Typeface.NORMAL);
    }
  function logoP(c, cx, cy, h, color, p, t) {
      let s = h / 887.0; c.save(); c.translate(cx - 606.0 * s, cy - 621.5 * s); c.scale(s, s);
      p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(62); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); p.setColor(color);
      let a = Math.min(1, t / .62); R.set(237, 202, 769, 734); if (a > 0) c.drawArc(R, 128, 360 * a, false, p);
      let b = Math.max(0, Math.min(1, (t - .5) / .5));
      if (b > 0) { P.reset(); P.moveTo(493, 769); P.lineTo(887.3, 1025.1); R.set(861, 920, 975, 1034); P.arcTo(R, 122.5, -147.9, false); P.lineTo(786, 560);
        PM.setPath(P, false); D.reset(); PM.getSegment(0, PM.getLength() * b, D, true); c.drawPath(D, p); }
      c.restore(); p.setStyle(Paint.Style.FILL);
    }
  function cl(v, lo, hi) { return v < lo ? lo : v > hi ? hi : v; }
  function pass(in_, out, w, h, r, hz) {
      let len = hz ? w : h, lines = hz ? h : w; let d = 1.0 / (2 * r + 1);
      for (let l = 0; l < lines; l++) {
        let sa = 0, sr = 0, sg = 0, sb = 0;
        for (let k = -r; k <= r; k++) { let q = cl(k, 0, len - 1), px = in_[hz ? l * w + q : q * w + l]; sa += px >>> 24; sr += (px >> 16) & 255; sg += (px >> 8) & 255; sb += px & 255; }
        for (let i = 0; i < len; i++) {
          out[hz ? l * w + i : i * w + l] = ($i( (sa * d)) << 24) | ($i( (sr * d)) << 16) | ($i( (sg * d)) << 8) | $i( (sb * d));
          let qo = cl(i - r, 0, len - 1), qi = cl(i + r + 1, 0, len - 1);
          let po = in_[hz ? l * w + qo : qo * w + l], pi = in_[hz ? l * w + qi : qi * w + l];
          sa += (pi >>> 24) - (po >>> 24); sr += ((pi >> 16) & 255) - ((po >> 16) & 255); sg += ((pi >> 8) & 255) - ((po >> 8) & 255); sb += (pi & 255) - (po & 255);
        }
      }
    }
  function blur(src, w, h, r, passes, vignette) {
      let b = Bitmap.createScaledBitmap(src, w, h, true).copy(Bitmap.Config.ARGB_8888, true);
      let a = jarr(w * h, "I"), t = jarr(w * h, "I"); b.getPixels(a, 0, w, 0, 0, w, h);
      for (let i = 0; i < passes; i++) { pass(a, t, w, h, r, true); pass(t, a, w, h, r, false); }
      if (vignette) for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
        let dx = (x - w / 2.0) / (w / 2.0), dy = (y - h / 2.0) / (h / 2.0), v = Math.max(0, Math.min(1, 1.1 -  Math.sqrt(dx * dx + dy * dy)));
        let px = a[y * w + x]; a[y * w + x] = ($i( ((px >>> 24) * v * v)) << 24) | (px & 0xFFFFFF);
      }
      b.setPixels(a, 0, w, 0, 0, w, h); return b;
    }
  function compassIcon(c) { return assetBitmap('assets/compassplate.png'); }
  function ensureCompassGif(c) {
    if (compassMovie != null) return;
    compassMovie = Movie.decodeStream('assets/compassplate.gif');
    compassMovie.img.style.cssText = 'position:fixed;left:0;top:0;width:2px;height:2px;opacity:0.01;pointer-events:none';
    document.body.appendChild(compassMovie.img);
    compassDur = 1450;
    compassFrame = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
    compassCanvas = new Canvas(compassFrame);
    lastMovieMs = -1;
  }
  function drawCompass(c, cv, fallback, dst, pB, cf, alpha, nowMs, reduced) {
      if (alpha <= 0) return;
      ensureCompassGif(c);
      let src = fallback;
      if (compassMovie != null && compassFrame != null) {
        let t = reduced ? 0 : $i( (nowMs % compassDur));
        if (t != lastMovieMs) {
          lastMovieMs = t;
          compassCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
          compassMovie.setTime(t);
          compassMovie.draw(compassCanvas, 0, 0);
        }
        src = compassFrame;
      }
      if (src == null) return;
      let prevFilter = pB.isFilterBitmap();
      pB.setFilterBitmap(false); pB.setColorFilter(cf); pB.setAlpha(alpha);
      cv.drawBitmap(src, null, dst, pB);
      pB.setColorFilter(null); pB.setFilterBitmap(prevFilter);
    }
  function dominantColor(b) {
      if (b == null) return (0xFF6366F1|0);
      try {
        let w = b.getWidth(), h = b.getHeight();
        let sr = 0, sg = 0, sb = 0, cnt = 0;
        let hsv = jarr(3, "F");
        for (let y = $idiv(h , 6); y < h * 5 / 6; y += Math.max(1, $idiv(h , 12))) {
          for (let x = $idiv(w , 6); x < w * 5 / 6; x += Math.max(1, $idiv(w , 12))) {
            let px = b.getPixel(x, y);
            if ((px >>> 24) < 160) continue;
            Color.colorToHSV(px, hsv);
            if (hsv[1] > 0.25 && hsv[2] > 0.2) {
              sr += (px >> 16) & 255; sg += (px >> 8) & 255; sb += px & 255; cnt++;
            }
          }
        }
        if (cnt > 0) return (0xFF000000|0) | ($i( ($idiv(sr , cnt))) << 16) | ($i( ($idiv(sg , cnt))) << 8) | $i( ($idiv(sb , cnt)));
      } catch (ignored) {}
      return (0xFF6E8BFF|0);
    }
  function drawSevenSeg$raw(c, s, cx, cy, h, col, p) {
      let MASK = [0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F];
      let dw = h * 0.54, gap = h * 0.18, th = Math.max(3.0, h * 0.12), cw = h * 0.26;
      let total = 0;
      for (let i = 0; i < s.length; i++) {
        let ch = s.charAt(i);
        total += (ch == ":" || ch == " ") ? cw : dw;
        if (i < s.length - 1) total += gap;
      }
      let x = cx - total / 2.0, top = cy - h / 2.0, mid = cy, bot = cy + h / 2.0, rad = th * 0.45;
      p.setStyle(Paint.Style.FILL); p.setShader(null); p.setColor(col);
      for (let i = 0; i < s.length; i++) {
        let ch = s.charAt(i);
        if (ch == ":") {
          c.drawRoundRect(x + cw * .3, cy - h * .24, x + cw * .3 + th, cy - h * .24 + th, rad, rad, p);
          c.drawRoundRect(x + cw * .3, cy + h * .14, x + cw * .3 + th, cy + h * .14 + th, rad, rad, p);
          x += cw + gap; continue;
        }
        if (ch == " ") { x += cw + gap; continue; }
        if (ch >= "0" && ch <= "9") {
          let m = MASK[ch - "0"];
          let pad = th * 0.55;
          if ((m & 1) != 0) c.drawRoundRect(x + pad, top, x + dw - pad, top + th, rad, rad, p); // top
          if ((m & 2) != 0) c.drawRoundRect(x + dw - th, top + pad, x + dw, mid - pad * .4, rad, rad, p); // TR
          if ((m & 4) != 0) c.drawRoundRect(x + dw - th, mid + pad * .4, x + dw, bot - pad, rad, rad, p); // BR
          if ((m & 8) != 0) c.drawRoundRect(x + pad, bot - th, x + dw - pad, bot, rad, rad, p); // bottom
          if ((m & 16) != 0) c.drawRoundRect(x, mid + pad * .4, x + th, bot - pad, rad, rad, p); // BL
          if ((m & 32) != 0) c.drawRoundRect(x, top + pad, x + th, mid - pad * .4, rad, rad, p); // TL
          if ((m & 64) != 0) c.drawRoundRect(x + pad, mid - th / 2.0, x + dw - pad, mid + th / 2.0, rad, rad, p); // mid
        }
        x += dw + gap;
      }
    }
  function drawSevenSeg(c, s, cx, cy, h, col, p) {
    let hw = s.length * h * 0.4 + 6;
    c.cachedDraw('seg|' + s + '|' + h + '|' + col, cx - hw, cy - h / 2 - 6, cx + hw, cy + h / 2 + 6, function (cc) { drawSevenSeg$raw(cc, s, cx, cy, h, col, p); });
    p.setStyle(Paint.Style.FILL); p.setShader(null); p.setColor(col);
  }
  function drawWiiHand$raw(c, tipX, tipY, scale, p, pT, tBold) {
      c.save(); c.translate(tipX, tipY); c.scale(scale, scale); c.rotate(-10.0);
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
      p.setColor((0xFFFDFEFF|0)); c.drawPath(P, p);
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.2); p.setStrokeJoin(Paint.Join.ROUND);
      p.setColor((0xFF1F2A38|0)); c.drawPath(P, p);
      // Iconic blue "1" indicator on palm
      pT.setTypeface(tBold); pT.setTextSize(26); pT.setTextAlign(Paint.Align.CENTER); pT.setLetterSpacing(0);
      pT.setColor((0xFF28A9F4|0)); c.drawText("1", 14, 57, pT);
      p.setStyle(Paint.Style.FILL);
      c.restore();
    }
  function drawWiiHand(c, tipX, tipY, scale, p, pT, tBold) {
    c.cachedDraw('hand|' + scale, tipX - 50, tipY - 25, tipX + 75, tipY + 95, function (cc) { drawWiiHand$raw(cc, tipX, tipY, scale, p, pT, tBold); });
    p.setStyle(Paint.Style.FILL);
  }
  function radialBlur(src) {
      if (src == null) return null;
      let sz = 160;
      let pad = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
      let cv = new Canvas(pad);
      let pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
      // Draw source centered with generous margin so radial rays fade cleanly without hitting edges
      let inner = 84, off = $idiv((sz - inner) , 2);
      cv.drawBitmap(src, null, new Rect(off, off, off + inner, off + inner), pt);
      let in_ = jarr(sz * sz, "I"), out = jarr(sz * sz, "I"), tmp = jarr(sz * sz, "I");
      pad.getPixels(in_, 0, sz, 0, 0, sz, sz);
      // 14-tap outward radial zoom blur centered at (sz/2, sz/2)
      let half = sz * 0.5;
      let taps = 14;
      for (let y = 0; y < sz; y++) {
        for (let x = 0; x < sz; x++) {
          let dx = x - half, dy = y - half;
          let sa = 0, sr = 0, sg = 0, sb = 0, sw = 0;
          for (let k = 0; k < taps; k++) {
            let frac = k /  (taps - 1);
            let sc = 1.0 - frac * 0.42; // sample inward along radial vector for outward bloom
            let sx = cl(Math.round(half + dx * sc), 0, sz - 1);
            let sy = cl(Math.round(half + dy * sc), 0, sz - 1);
            let px = in_[sy * sz + sx];
            let w = 1.0 - frac * 0.55;
            let a = (px >>> 24) * w;
            sa += a;
            sr += ((px >> 16) & 255) * a;
            sg += ((px >> 8) & 255) * a;
            sb += (px & 255) * a;
            sw += w;
          }
          let fa = cl(Math.round(sa / sw), 0, 255);
          let fr = sa > 1 ? cl(Math.round(sr / sa), 0, 255) : 0;
          let fg = sa > 1 ? cl(Math.round(sg / sa), 0, 255) : 0;
          let fb = sa > 1 ? cl(Math.round(sb / sa), 0, 255) : 0;
          out[y * sz + x] = (fa << 24) | (fr << 16) | (fg << 8) | fb;
        }
      }
      // 3 gentle softening passes so the radial blur is silky and understated (not noisy or harsh)
      for (let i = 0; i < 3; i++) { pass(out, tmp, sz, sz, 6, true); pass(tmp, out, sz, sz, 6, false); }
      // Smooth circular fade-to-transparent vignette
      for (let y = 0; y < sz; y++) {
        for (let x = 0; x < sz; x++) {
          let nx = (x - half) / half, ny = (y - half) / half;
          let d =  Math.sqrt(nx * nx + ny * ny);
          let v = Math.max(0.0, Math.min(1.0, 1.0 - d));
          v = v * v * (3.0 - 2.0 * v); // smoothstep falloff
          let px = out[y * sz + x];
          out[y * sz + x] = ($i( ((px >>> 24) * v)) << 24) | (px & 0xFFFFFF);
        }
      }
      pad.setPixels(out, 0, sz, 0, 0, sz, sz);
      return pad;
    }
  function tvosWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
      p.setShader(new LinearGradient(0, 0, w, h, [(0xFF171C24|0), (0xFF0E1218|0), (0xFF0A0D12|0)], [0, .55, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      p.setShader(new RadialGradient(w * .55, h * .28, w * .68, 0x2A3B6FA8, 0x00000000, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      p.setShader(new RadialGradient(w * .20, h * .82, w * .52, 0x1E6A5299, 0x00000000, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function carouselDarkWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
      p.setShader(new LinearGradient(0, 0, 0, h, [(0xFF0A0C12|0), (0xFF06080D|0), (0xFF040508|0)], [0, .55, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      p.setShader(new RadialGradient(w * .5, h * .42, w * .58, 0x1EFFFFFF, 0x00000000, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      let n = 96; let g = jarr(n * n, "I"); let rnd = new Random(11);
      for (let i = 0; i < g.length; i++) g[i] = (rnd.nextInt(9) << 24) | 0xFFFFFF;
      p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function xmbWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
      p.setShader(new LinearGradient(0, 0, w, h, [(0xFF06162E|0), (0xFF0D3358|0), (0xFF082240|0), (0xFF030C1A|0)], [0, .38, .72, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      p.setShader(new RadialGradient(w * .36, h * .44, w * .52, 0x3656CCF2, 0x00000000, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function retroWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      p.setShader(new RadialGradient(w * .5, h * .45, w * .68, [(0xFF0C1D18|0), (0xFF07110E|0), (0xFF020605|0)], [0, .62, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p); p.setShader(null);
      p.setColor(0x1639FF88);
      let step = Math.max(3, Math.round(h / 180.0));
      for (let y = 0; y < h; y += step * 2) c.drawRect(0, y, w, y + 1, p);
      p.setColor(0x2A000000);
      for (let y = step; y < h; y += step * 2) c.drawRect(0, y, w, y + 1.5, p);
      return b;
    }
  function nordicWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
      p.setShader(new LinearGradient(0, 0, 0, h, [(0xFFF7F4EE|0), (0xFFEFEAE0|0), (0xFFE6DFD2|0)], [0, .55, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      p.setShader(new RadialGradient(w * .78, h * .20, w * .52, 0x26D96B43, 0x00D96B43, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      let n = 96; let g = jarr(n * n, "I"); let rnd = new Random(29);
      for (let i = 0; i < g.length; i++) g[i] = (rnd.nextInt(7) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0x5A4A3A);
      p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function auroraWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
      let sx = w / 1920.0, sy = h / 1080.0; c.save(); c.scale(sx, sy);
      // Deep midnight base
      p.setShader(new LinearGradient(0, 0, 1920, 1080, [(0xFF040718|0), (0xFF080E2E|0), (0xFF0B0A2B|0), (0xFF030512|0)], [0, .42, .76, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, 1920, 1080, p);
      // Atmospheric blue & violet glows
      p.setShader(new RadialGradient(1540, 180, 920, (0xAA6A2BFF|0), 0x006A2BFF, Shader.TileMode.CLAMP)); c.drawCircle(1540, 180, 920, p);
      p.setShader(new RadialGradient(680, 420, 860, (0x881A56FF|0), 0x001A56FF, Shader.TileMode.CLAMP)); c.drawCircle(680, 420, 860, p);
      p.setShader(new RadialGradient(1900, 320, 760, (0xBB8C38FF|0), 0x008C38FF, Shader.TileMode.CLAMP)); c.drawCircle(1900, 320, 760, p);
      // Sculptural Ribbon 1 (upper sweeping diagonal wave)
      let w1 = new Path();
      w1.moveTo(-100, 360); w1.cubicTo(420, 180, 980, 620, 1540, -60);
      w1.lineTo(2050, -60); w1.lineTo(2050, 420);
      w1.cubicTo(1480, 320, 920, 860, -100, 620); w1.close();
      p.setShader(new LinearGradient(120, 520, 1780, 120, [0x20061547, (0xD82155F7|0), (0xEB5E43FF|0), (0xFF9F4BFF|0)], [0, .35, .72, 1], Shader.TileMode.CLAMP));
      c.drawPath(w1, p);
      // Sculptural Ribbon 2 (hero mid-screen blue silk fold)
      let w2 = new Path();
      w2.moveTo(-120, 290); w2.cubicTo(360, 220, 760, 580, 1280, 640);
      w2.cubicTo(1560, 670, 1780, 490, 2040, 310); w2.lineTo(2040, 1120); w2.lineTo(-120, 1120); w2.close();
      p.setShader(new LinearGradient(0, 280, 1650, 960, [(0xCC1E4DE8|0), (0xF02B66FF|0), (0xB80E2068|0), (0xEE040614|0)], [0, .34, .64, 1], Shader.TileMode.CLAMP));
      c.drawPath(w2, p);
      // Luminous silk rim highlights along fold crests
      let crest = new Path();
      crest.moveTo(-80, 300); crest.cubicTo(360, 232, 760, 584, 1280, 642); crest.cubicTo(1560, 672, 1780, 494, 2020, 316);
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7);
      p.setShader(new LinearGradient(0, 300, 1920, 320, [0x444B8BFF, (0xBB7FB2FF|0), (0xEEB78CFF|0), 0x668A3FFC], [0, .38, .75, 1], Shader.TileMode.CLAMP));
      c.drawPath(crest, p);
      p.setStyle(Paint.Style.FILL);
      // Sculptural Ribbon 3 (lower foreground dark fold framing the carousel)
      let w3 = new Path();
      w3.moveTo(-120, 680); w3.cubicTo(480, 460, 1040, 790, 2040, 540);
      w3.lineTo(2040, 1140); w3.lineTo(-120, 1140); w3.close();
      p.setShader(new LinearGradient(960, 520, 960, 1080, [(0xAA10225E|0), (0xE6070B22|0), (0xFF030510|0)], [0, .42, 1], Shader.TileMode.CLAMP));
      c.drawPath(w3, p);
      // Subtle dark vignette at bottom for carousel legibility
      p.setShader(new LinearGradient(0, 720, 0, 1080, 0x00030510, (0xE802030A|0), Shader.TileMode.CLAMP));
      c.drawRect(0, 720, 1920, 1080, p);
      c.restore();
      // Fine grain eliminates banding
      let n = 96; let g = jarr(n * n, "I"); let rnd = new Random(19);
      for (let i = 0; i < g.length; i++) g[i] = (rnd.nextInt(10) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0);
      p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function wiiWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      p.setShader(new LinearGradient(0, 0, 0, h, [(0xFFEDEDEF|0), (0xFFE5E6EA|0), (0xFFDCDDE2|0)], [0, .65, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p); p.setShader(null);
      // Subtle horizontal Wii scanlines
      p.setColor(0x28FFFFFF);
      let step = Math.max(2, Math.round(h / 180.0));
      for (let y = 0; y < h; y += step * 2) c.drawRect(0, y, w, y + step, p);
      p.setColor(0x149AA2B0);
      for (let y = step; y < h; y += step * 2) c.drawRect(0, y, w, y + step, p);
      // Soft radial brightness bloom in center
      p.setShader(new RadialGradient(w * .5, h * .38, w * .58, 0x45FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function noirWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
      c.drawColor((0xFF050506|0));
      p.setShader(new RadialGradient(w * .82, h * .18, w * .58, 0x26F5A623, 0x00F5A623, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      p.setShader(new RadialGradient(w * .16, h * .88, w * .45, 0x18D97706, 0x00D97706, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      let n = 96; let g = jarr(n * n, "I"); let rnd = new Random(23);
      for (let i = 0; i < g.length; i++) g[i] = (rnd.nextInt(12) << 24) | 0xFFFFFF;
      p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function appleTvWallpaper(w, h) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
      p.setShader(new LinearGradient(0, 0, 0, h, [(0xFF171A22|0), (0xFF11131A|0), (0xFF0A0B0F|0)], [0, .55, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      p.setShader(new RadialGradient(w * .5, h * .28, w * .65, 0x22FFFFFF, 0x00000000, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h, p);
      let n = 96; let g = jarr(n * n, "I"); let rnd = new Random(37);
      for (let i = 0; i < g.length; i++) g[i] = (rnd.nextInt(8) << 24) | 0xFFFFFF;
      p.setShader(new BitmapShader(Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
      c.drawRect(0, 0, w, h, p);
      return b;
    }
  function getWiiDockBmp() {
      if (wiiDockBmp != null) return wiiDockBmp;
      let w = 1920, h = 320; // Covers y = 760..1080
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      let wp = new Path();
      wp.moveTo(0, 10); wp.lineTo(292, 10);
      wp.cubicTo(458, 10, 526, 118, 704, 118); wp.lineTo(1216, 118);
      wp.cubicTo(1394, 118, 1462, 10, 1628, 10); wp.lineTo(1920, 10);
      wp.lineTo(1920, h); wp.lineTo(0, h); wp.close();
      p.setShader(new LinearGradient(0, 10, 0, h, [(0xFFD0D4DB|0), (0xFFE3E6EC|0), (0xFFD2D6DD|0)], [0, .38, 1], Shader.TileMode.CLAMP));
      c.drawPath(wp, p); p.setShader(null);
      c.save(); c.clipPath(wp);
      p.setColor(0x16FFFFFF);
      for (let y = 10; y < h; y += 6) c.drawRect(0, y, w, y + 2, p);
      c.restore();
      let wave = new Path();
      wave.moveTo(0, 12); wave.lineTo(292, 12);
      wave.cubicTo(458, 12, 526, 120, 704, 120); wave.lineTo(1216, 120);
      wave.cubicTo(1394, 120, 1462, 12, 1628, 12); wave.lineTo(1920, 12);
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(11); p.setColor(0x3C35B8FF); c.drawPath(wave, p);
      p.setStrokeWidth(4.5); p.setColor((0xFF4AC0FA|0)); c.drawPath(wave, p);
      p.setStyle(Paint.Style.FILL);
      for (let cx  of  [190.0, 1730.0]) {
        p.setColor((0xFFC4C8D0|0)); c.drawCircle(cx, 164, 100, p);
        p.setColor((0xFFE7EAEE|0)); c.drawCircle(cx, 164, 95, p);
      }
      wiiDockBmp = b; return b;
    }
  function getWiiOrbBmp() {
      if (wiiOrbBmp != null) return wiiOrbBmp;
      let sz = 180; let cx = sz / 2.0, cy = sz / 2.0, rad = 84.0;
      let b = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b); let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      p.setShader(new LinearGradient(cx, cy - rad, cx, cy + rad, [(0xFFFFFFFF|0), (0xFFECEFF4|0), (0xFFD4D9E2|0), (0xFFF5F8FC|0)], [0, .48, .82, 1], Shader.TileMode.CLAMP));
      c.drawCircle(cx, cy, rad, p); p.setShader(null);
      let r = new RectF(cx - rad * .66, cy - rad * .82, cx + rad * .66, cy - rad * .08);
      p.setShader(new LinearGradient(cx, r.top, cx, r.bottom, (0xBBFFFFFF|0), 0x00FFFFFF, Shader.TileMode.CLAMP));
      c.drawOval(r, p); p.setShader(null);
      wiiOrbBmp = b; return b;
    }
  function getWiiSdBmp() {
      if (wiiSdBmp != null) return wiiSdBmp;
      let w = 84, h = 104;
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b); let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      let sd = new Path();
      let l = 6, t = 6, r = w - 6, bt = h - 6;
      sd.moveTo(l + 18, t); sd.lineTo(r - 6, t); sd.quadTo(r, t, r, t + 6);
      sd.lineTo(r, bt - 6); sd.quadTo(r, bt, r - 6, bt); sd.lineTo(l + 6, bt); sd.quadTo(l, bt, l, bt - 6);
      sd.lineTo(l, t + 18); sd.close();
      p.setColor((0xFF47B9F4|0)); c.drawPath(sd, p);
      p.setColor((0xFFF6FBFF|0)); c.drawRoundRect(new RectF(w / 2.0 - 24, h / 2.0 - 16, w / 2.0 + 24, h / 2.0 + 32), 6, 6, p);
      icon(c, "search", w / 2.0, h / 2.0 + 8, 28, (0xFF289DE0|0), p);
      wiiSdBmp = b; return b;
    }
  function getWiiArrowBmp(dir) {
      if (dir < 0 && wiiArrL != null) return wiiArrL;
      if (dir > 0 && wiiArrR != null) return wiiArrR;
      let w = 64, h = 84; let cx = w / 2.0, cy = h / 2.0;
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b); let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      let ap = new Path();
      ap.moveTo(cx + dir * 24, cy); ap.lineTo(cx - dir * 18, cy - 34);
      ap.lineTo(cx - dir * 8, cy); ap.lineTo(cx - dir * 18, cy + 34); ap.close();
      p.setShader(new LinearGradient(cx, cy - 34, cx, cy + 34, (0xFFC2EFFF|0), (0xFF28B5FF|0), Shader.TileMode.CLAMP));
      c.drawPath(ap, p); p.setShader(null);
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5); p.setColor((0xFF147CC2|0));
      c.drawPath(ap, p);
      if (dir < 0) wiiArrL = b; else wiiArrR = b;
      return b;
    }
  function getWiiEmptyBmp(tBold) {
      if (wiiEmptyBmp != null) return wiiEmptyBmp;
      let w = 376, h = 198; let rad = 24.0;
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b); let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      let r = new RectF(2, 2, w - 2, h - 2);
      let clip = new Path(); clip.addRoundRect(r, rad, rad, Path.Direction.CW);
      c.save(); c.clipPath(clip);
      p.setColor((0xFFDADCE2|0)); c.drawRect(r, p);
      p.setColor(0x1EFFFFFF);
      for (let y = 0; y < h; y += 6) c.drawRect(0, y, w, y + 2.5, p);
      p.setShader(new LinearGradient(0, 0, 0, h, [0x42FFFFFF, 0x08FFFFFF, 0x26929AA8], [0, .5, 1], Shader.TileMode.CLAMP));
      c.drawRect(r, p); p.setShader(null);
      let pt = new Paint(Paint.ANTI_ALIAS_FLAG);
      pt.setTypeface(tBold); pt.setTextSize(34); pt.setTextAlign(Paint.Align.CENTER); pt.setColor(0x267C8594);
      c.drawText("vanilla", w / 2.0, h / 2.0 + 12, pt);
      c.restore();
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4); p.setColor((0xFFB3BAC5|0));
      c.drawRoundRect(r, rad, rad, p);
      wiiEmptyBmp = b; return b;
    }
  function getWiiChannelCard(it, tBold, tMed, tMono) {
      if (it.wiiCard != null) return it.wiiCard;
      let w = 376, h = 198; let rad = 24.0;
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
      let pt = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
      let r = new RectF(2, 2, w - 2, h - 2);
      let clip = new Path(); clip.addRoundRect(r, rad, rad, Path.Direction.CW);
      c.save(); c.clipPath(clip);
      if (it.anim) {
        p.setShader(new LinearGradient(0, 0, 0, h, [(0xFF0E2023|0), (0xFF091416|0), (0xFF103138|0)], [0, .55, 1], Shader.TileMode.CLAMP));
        c.drawRect(r, p); p.setShader(null);
        pt.setTypeface(tBold); pt.setTextSize(25); pt.setTextAlign(Paint.Align.CENTER); pt.setColor((0xFFE6FAFC|0));
        c.drawText("compassplate", w / 2.0, 168, pt);
      } else if (it.banner != null) {
        c.drawBitmap(it.banner, null, r, p);
      } else if (it.kind == 1) {
        p.setShader(new LinearGradient(0, 0, 0, h, (0xFF2B78CC|0), (0xFF0E3774|0), Shader.TileMode.CLAMP));
        c.drawRect(r, p); p.setShader(null);
        pt.setTypeface(tBold); pt.setTextSize(40); pt.setTextAlign(Paint.Align.CENTER); pt.setColor((0xFFFFFFFF|0));
        c.drawText(it.label, w / 2.0, h / 2.0 + 4, pt);
        pt.setTypeface(tMono); pt.setTextSize(15); pt.setColor((0xCCBEE4FF|0));
        c.drawText(it.sub.toUpperCase(Locale.US), w / 2.0, h / 2.0 + 44, pt);
      } else {
        p.setShader(new LinearGradient(0, 0, 0, h, [(0xFFFFFFFF|0), (0xFFF5F9FD|0), (0xFFE0F1FA|0)], [0, .64, 1], Shader.TileMode.CLAMP));
        c.drawRect(r, p); p.setShader(null);
        if (it.icon != null) c.drawBitmap(it.icon, null, new RectF(w / 2.0 - 48, 20, w / 2.0 + 48, 116), p);
        pt.setTypeface(tMed); pt.setTextSize(24); pt.setTextAlign(Paint.Align.CENTER); pt.setColor((0xFF344154|0));
        let lb = it.label;
        while (lb.length > 1 && pt.measureText(lb) > w - 40) lb = lb.substring(0, lb.length - 1);
        if (!lb.equals(it.label)) lb = lb.trim() + "…";
        c.drawText(lb, w / 2.0, 162, pt);
      }
      p.setShader(new LinearGradient(0, 0, 0, h * .44, 0x48FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, h * .44, p); p.setShader(null);
      c.restore();
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.4); p.setColor((0xFFB3BAC5|0));
      c.drawRoundRect(r, rad, rad, p);
      it.wiiCard = b; return b;
    }
  function getWiiPreviewBgBmp() {
      if (wiiPrevBgBmp != null) return wiiPrevBgBmp;
      let w = 916, h = 506; // Half-res crisp pinstripe bg scaled 2x -> tiny RAM, instant GPU blit!
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b); let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      p.setShader(new LinearGradient(0, 0, 0, 373, [(0xFFC5C9D0|0), (0xFFF2F3F5|0), (0xFFFFFFFF|0), (0xFFFFFFFF|0)], [0, .34, .58, 1], Shader.TileMode.CLAMP));
      c.drawRect(0, 0, w, 373, p); p.setShader(null);
      p.setColor(0x18FFFFFF);
      for (let y = 0; y < 204; y += 4) c.drawRect(0, y, w, y + 1.5, p);
      p.setShader(new LinearGradient(0, 373, 0, h, (0xFFDDDFE3|0), (0xFFC7CBD2|0), Shader.TileMode.CLAMP));
      c.drawRect(0, 373, w, h, p); p.setShader(null);
      p.setColor(0x1CFFFFFF);
      for (let y = 373; y < h; y += 4) c.drawRect(0, y, w, y + 1.5, p);
      p.setColor((0xFF4D535D|0)); c.drawRect(0, 372.5, w, 374.0, p);
      wiiPrevBgBmp = b; return b;
    }
  function getWiiPillBmp() {
      if (wiiPillBmp != null) return wiiPillBmp;
      let w = 470, h = 128; let rad = h / 2.0;
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      let c = new Canvas(b); let p = new Paint(Paint.ANTI_ALIAS_FLAG);
      let r = new RectF(2, 2, w - 2, h - 2);
      p.setShader(new LinearGradient(0, 0, 0, h, [(0xFFFFFFFF|0), (0xFFF3F6FA|0), (0xFFD9E1EA|0), (0xFFEEF5FB|0)], [0, .45, .86, 1], Shader.TileMode.CLAMP));
      c.drawRoundRect(r, rad, rad, p); p.setShader(null);
      let r2 = new RectF(26, 8, w - 26, h / 2.0 + 4);
      p.setShader(new LinearGradient(0, r2.top, 0, r2.bottom, (0xCCFFFFFF|0), 0x00FFFFFF, Shader.TileMode.CLAMP));
      c.drawRoundRect(r2, rad * .6, rad * .6, p); p.setShader(null);
      wiiPillBmp = b; return b;
    }
  function wallpaper(w, h, dark, style) {
      let b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); let c = new Canvas(b);
      let p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG); let k = w / 2000.0; c.save(); c.scale(k, k);
      p.setShader(new LinearGradient(0, 0, 0, 1160, dark ? (0xFF0C0C0C|0) : (0xFFF8F8F8|0), dark ? (0xFF020202|0) : (0xFFE2E2E2|0), Shader.TileMode.CLAMP)); c.drawRect(0, 0, 2000, 1160, p);
      if (!"plain".equals(style)) {
        let bl = [[1550, 160, 760, 1], [260, 1060, 700, 1], [980, 620, 520, -1], [1850, 980, 520, -1]];
        for (let q  of  bl) {
          let col = q[3] > 0 ? (dark ? 0x2EFFFFFF : (0xFFFFFFFF|0)) : (dark ? 0x14FFFFFF : 0x16000000);
          p.setShader(new RadialGradient(q[0], q[1], q[2], col, col & 0xFFFFFF, Shader.TileMode.CLAMP)); c.drawCircle(q[0], q[1], q[2], p);
        }
      }
      p.setShader(null);
      if ("grid".equals(style)) { p.setColor(dark ? 0x10FFFFFF : 0x0F000000); p.setStrokeWidth(2); for (let x = 40; x < 2000; x += 120) c.drawLine(x, 0, x, 1160, p); for (let y = 40; y < 1160; y += 120) c.drawLine(0, y, 2000, y, p); }
      logo(c, 1580, 800, 980, dark ? 0x0CFFFFFF : 0x09000000, p);
      c.restore();
      let n = 96; let g = jarr(n * n, "I"); let rnd = new Random(7);
      for (let i = 0; i < g.length; i++) g[i] = (rnd.nextInt(dark ? 14 : 10) << 24) | (rnd.nextBoolean() ? 0xFFFFFF : 0);
      let nb = Bitmap.createBitmap(g, n, n, Bitmap.Config.ARGB_8888);
      p.setShader(new BitmapShader(nb, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)); c.drawRect(0, 0, w, h, p);
      return b;
    }
  Object.defineProperty($S, "R", {get: () => R, set: (v$) => { R = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "P", {get: () => P, set: (v$) => { P = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "Q", {get: () => Q, set: (v$) => { Q = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "PM", {get: () => PM, set: (v$) => { PM = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "D", {get: () => D, set: (v$) => { D = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "compassMovie", {get: () => compassMovie, set: (v$) => { compassMovie = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "compassFrame", {get: () => compassFrame, set: (v$) => { compassFrame = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "compassCanvas", {get: () => compassCanvas, set: (v$) => { compassCanvas = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "compassDur", {get: () => compassDur, set: (v$) => { compassDur = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "lastMovieMs", {get: () => lastMovieMs, set: (v$) => { lastMovieMs = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiDockBmp", {get: () => wiiDockBmp, set: (v$) => { wiiDockBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiEmptyBmp", {get: () => wiiEmptyBmp, set: (v$) => { wiiEmptyBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiOrbBmp", {get: () => wiiOrbBmp, set: (v$) => { wiiOrbBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiPrevBgBmp", {get: () => wiiPrevBgBmp, set: (v$) => { wiiPrevBgBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiPillBmp", {get: () => wiiPillBmp, set: (v$) => { wiiPillBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiSdBmp", {get: () => wiiSdBmp, set: (v$) => { wiiSdBmp = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiArrL", {get: () => wiiArrL, set: (v$) => { wiiArrL = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "wiiArrR", {get: () => wiiArrR, set: (v$) => { wiiArrR = v$; }, enumerable: true, configurable: true});
  $S.logo = logo;
  $S.icon = icon;
  $S.font = font;
  $S.logoP = logoP;
  $S.cl = cl;
  $S.pass = pass;
  $S.blur = blur;
  $S.compassIcon = compassIcon;
  $S.ensureCompassGif = ensureCompassGif;
  $S.drawCompass = drawCompass;
  $S.dominantColor = dominantColor;
  $S.drawSevenSeg = drawSevenSeg;
  $S.drawWiiHand = drawWiiHand;
  $S.radialBlur = radialBlur;
  $S.tvosWallpaper = tvosWallpaper;
  $S.carouselDarkWallpaper = carouselDarkWallpaper;
  $S.xmbWallpaper = xmbWallpaper;
  $S.retroWallpaper = retroWallpaper;
  $S.nordicWallpaper = nordicWallpaper;
  $S.auroraWallpaper = auroraWallpaper;
  $S.wiiWallpaper = wiiWallpaper;
  $S.noirWallpaper = noirWallpaper;
  $S.appleTvWallpaper = appleTvWallpaper;
  $S.getWiiDockBmp = getWiiDockBmp;
  $S.getWiiOrbBmp = getWiiOrbBmp;
  $S.getWiiSdBmp = getWiiSdBmp;
  $S.getWiiArrowBmp = getWiiArrowBmp;
  $S.getWiiEmptyBmp = getWiiEmptyBmp;
  $S.getWiiChannelCard = getWiiChannelCard;
  $S.getWiiPreviewBgBmp = getWiiPreviewBgBmp;
  $S.getWiiPillBmp = getWiiPillBmp;
  $S.wallpaper = wallpaper;
  return $S;
})();
