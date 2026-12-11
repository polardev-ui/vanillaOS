/* Hand-written replacements spliced into the generated classes by tools/j2js.py.
 * This file is NOT loaded at runtime; edit it and re-run the converter.
 *
 *   //@override Class.method   replaces every Java overload of that method
 *   //@add Class               extra code placed inside the class closure
 *   //@end
 */

//@override Prefs.put
function put(c, k, v) {
  const e = p(c).edit();
  if (typeof v === 'boolean') e.putBoolean(k, v); else if (typeof v === 'number') e.putInt(k, v); else e.putString(k, v);
  e.apply();
  if (k === 'style' || k === 'sfx' || k === 'bgm') { try { VanillaHost.prefsChanged(k); } catch (err) {} }
}
//@end

//@override Prefs.saveLocalState
function saveLocalState(c) { /* localStorage already persists on the TV */ }
//@end

//@override Prefs.restoreLocalState
function restoreLocalState(c) {}
//@end

//@override Gfx.compassIcon
function compassIcon(c) { return assetBitmap('assets/compassplate.png'); }
//@end

//@override Gfx.ensureCompassGif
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
//@end

//@override Sfx.load
function load(name, pcm) { return pool == null ? 0 : pool.loadPcm(pcm, SR); }
//@end

//@override VanillaView.registerRx
function registerRx(a) { /* no broadcast receivers on Tizen */ }
//@end

/* ---------------------------------------------------------------- Tizen performance: cached pictures
 * The TV's GPU pays a fixed cost per draw call, so anything that is not moving or animating is drawn once into an
 * image (Canvas.cachedDraw) and blitted. Focused, animating or fading items still draw live through method$raw,
 * so they look and move exactly as on Fire TV. */

//@wrap StylesUI.drawNordicTile
function drawNordicTile(v, c, m, it, x, y, foc, now) {
  let s = m.get(it);
  if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawNordicTile$raw(v, c, m, it, x, y, foc, now); return; }
  c.cachedDraw('nordic|' + itemKey(it), x - 44, y - 44, x + 364, y + 236, function (cc) { drawNordicTile$raw(v, cc, m, it, x, y, foc, now); });
}
//@end

//@wrap StylesUI.drawNoirTile
function drawNoirTile(v, c, m, it, x, y, foc, now) {
  let s = m.get(it);
  if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawNoirTile$raw(v, c, m, it, x, y, foc, now); return; }
  c.cachedDraw('noir|' + itemKey(it), x - 4, y - 4, x + 324, y + 184, function (cc) { drawNoirTile$raw(v, cc, m, it, x, y, foc, now); });
}
//@end

//@wrap StylesUI.drawRetroTile
function drawRetroTile(v, c, m, it, x, y, foc, now) {
  let s = m.get(it);
  if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawRetroTile$raw(v, c, m, it, x, y, foc, now); return; }
  c.cachedDraw('retro|' + itemKey(it), x - 4, y - 4, x + 324, y + 184, function (cc) { drawRetroTile$raw(v, cc, m, it, x, y, foc, now); });
}
//@end

//@wrap StylesUI.drawAppleTvTile
function drawAppleTvTile(v, c, m, it, x, y, w, h, foc, inDock, now) {
  let s = m.get(it);
  if (foc || it.anim || v.A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawAppleTvTile$raw(v, c, m, it, x, y, w, h, foc, inDock, now); return; }
  c.cachedDraw('atv|' + w + 'x' + h + '|' + itemKey(it), x - 4, y - 4, x + w + 4, y + h + 4, function (cc) { drawAppleTvTile$raw(v, cc, m, it, x, y, w, h, foc, inDock, now); });
}
//@end

//@wrap StylesUI.drawCleanSquircle
function drawCleanSquircle(v, c, it, cx, cy, size, focus, activeZone, is3D, alpha, now) {
  if (focus !== 0 || it.anim || v.A < .999) { drawCleanSquircle$raw(v, c, it, cx, cy, size, focus, activeZone, is3D, alpha, now); return; }
  let h = size / 2;
  c.cachedDraw('sq|' + size.toFixed(2) + '|' + alpha.toFixed(3) + '|' + is3D + '|' + activeZone + '|' + itemKey(it),
    cx - h - 46, cy - h - 46, cx + h + 46, cy + h + 60,
    function (cc) { drawCleanSquircle$raw(v, cc, it, cx, cy, size, focus, activeZone, is3D, alpha, now); });
}
//@end

//@wrap VanillaView.drawTile
function drawTile(c, m, it, x, y, f) {
  let s = m.get(it);
  if (f || it.anim || A < .999 || s == null || s.x !== 1 || s.v !== 0) { drawTile$raw(c, m, it, x, y, f); return; }
  c.cachedDraw('vt|' + style + '|' + dark + '|' + mono + '|' + cTile + '|' + cFg + '|' + cDim + '|' + cAccent + '|' + itemKey(it),
    x - 4, y - 4, x + 324, y + 184, function (cc) { drawTile$raw(cc, m, it, x, y, f); });
}
//@end

//@wrap VanillaView.glass
function glass(c, r, rad, a, useSnap) {
  if (a !== 1 || A < .999 || (useSnap && snapSh != null)) { glass$raw(c, r, rad, a, useSnap); return; }
  let l = r.left, t = r.top, rr = r.right, b = r.bottom;
  c.cachedDraw('gl|' + l + ',' + t + ',' + rr + ',' + b + '|' + rad + '|' + dark + '|' + cBg + '|' + cTint + '|' + wallM.m.join(',') + '|' + bmpKey(wallBlur),
    l - 82, t - 82, rr + 82, b + 100, function (cc) { let q = new RectF(l, t, rr, b); glass$raw(cc, q, rad, a, useSnap); });
}
//@end

//@wrap Gfx.drawSevenSeg
function drawSevenSeg(c, s, cx, cy, h, col, p) {
  let hw = s.length * h * 0.4 + 6;
  c.cachedDraw('seg|' + s + '|' + h + '|' + col, cx - hw, cy - h / 2 - 6, cx + hw, cy + h / 2 + 6, function (cc) { drawSevenSeg$raw(cc, s, cx, cy, h, col, p); });
  p.setStyle(Paint.Style.FILL); p.setShader(null); p.setColor(col);
}
//@end

//@wrap Gfx.drawWiiHand
function drawWiiHand(c, tipX, tipY, scale, p, pT, tBold) {
  c.cachedDraw('hand|' + scale, tipX - 50, tipY - 25, tipX + 75, tipY + 95, function (cc) { drawWiiHand$raw(cc, tipX, tipY, scale, p, pT, tBold); });
  p.setStyle(Paint.Style.FILL);
}
//@end

//@wrap Gfx.icon
function icon(c, n, x, y, s, color, p) {
  let e = s * 0.7 + 3;
  c.cachedDraw('ic|' + n + '|' + s + '|' + color, x - e, y - e, x + e, y + e, function (cc) { icon$raw(cc, n, x, y, s, color, p); });
  p.setShader(null); p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(s * 0.09); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
}
//@end
