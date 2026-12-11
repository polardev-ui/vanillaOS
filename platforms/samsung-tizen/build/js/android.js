/* vanillaOS for Samsung Tizen — a small Android graphics API layer over HTML canvas.
 * It lets the Fire TV drawing code (VanillaView / StylesUI / Gfx / Onboarding) run almost line for line. */
'use strict';

var FILL = 0, STROKE = 1;
var DPR_TEXT_CACHE_PX = 3000000; // pixel budget for cached text sprites
var TEXT_SPRITES = true;          // draw all text from cached sprites (fillText is slow on TV CPUs)

var _cssCache = new Map();
function css(c) {
  c = c >>> 0;
  var s = _cssCache.get(c);
  if (s === undefined) {
    s = 'rgba(' + ((c >>> 16) & 255) + ',' + ((c >>> 8) & 255) + ',' + (c & 255) + ',' + (((c >>> 24) & 255) / 255).toFixed(4) + ')';
    if (_cssCache.size > 6000) _cssCache.clear();
    _cssCache.set(c, s);
  }
  return s;
}

// ---------------------------------------------------------------- geometry
class RectF {
  constructor(l, t, r, b) {
    if (l instanceof RectF) { this.left = l.left; this.top = l.top; this.right = l.right; this.bottom = l.bottom; return; }
    this.left = l || 0; this.top = t || 0; this.right = r || 0; this.bottom = b || 0;
  }
  set(l, t, r, b) {
    if (l instanceof RectF) { this.left = l.left; this.top = l.top; this.right = l.right; this.bottom = l.bottom; return this; }
    this.left = l; this.top = t; this.right = r; this.bottom = b; return this;
  }
  width() { return this.right - this.left; }
  height() { return this.bottom - this.top; }
  centerX() { return (this.left + this.right) / 2; }
  centerY() { return (this.top + this.bottom) / 2; }
}

/** Full 3x3 matrix (row-major): x' = (m0 x + m1 y + m2) / (m6 x + m7 y + m8). */
class Matrix {
  constructor() { this.m = [1, 0, 0, 0, 1, 0, 0, 0, 1]; }
  reset() { var m = this.m; m[0] = 1; m[1] = 0; m[2] = 0; m[3] = 0; m[4] = 1; m[5] = 0; m[6] = 0; m[7] = 0; m[8] = 1; return this; }
  set(o) { for (var i = 0; i < 9; i++) this.m[i] = o.m[i]; return this; }
  isAffine() { var m = this.m; return m[6] === 0 && m[7] === 0 && m[8] === 1; }
  static mul(A, B) { // A*B
    var r = new Array(9);
    for (var i = 0; i < 3; i++) for (var j = 0; j < 3; j++)
      r[i * 3 + j] = A[i * 3] * B[j] + A[i * 3 + 1] * B[3 + j] + A[i * 3 + 2] * B[6 + j];
    return r;
  }
  setScale(sx, sy, px, py) {
    this.reset(); var m = this.m; m[0] = sx; m[4] = sy;
    if (px !== undefined) { m[2] = px - sx * px; m[5] = py - sy * py; }
    return this;
  }
  postTranslate(dx, dy) { this.m = Matrix.mul([1, 0, dx, 0, 1, dy, 0, 0, 1], this.m); return this; }
  preTranslate(dx, dy) { this.m = Matrix.mul(this.m, [1, 0, dx, 0, 1, dy, 0, 0, 1]); return this; }
  postScale(sx, sy, px, py) {
    px = px || 0; py = py || 0;
    this.m = Matrix.mul([sx, 0, px - sx * px, 0, sy, py - sy * py, 0, 0, 1], this.m); return this;
  }
  map(x, y) {
    var m = this.m, w = m[6] * x + m[7] * y + m[8];
    return [(m[0] * x + m[1] * y + m[2]) / w, (m[3] * x + m[4] * y + m[5]) / w];
  }
}

/** Android graphics.Camera: rotate a plane in 3D and project it with perspective (default eye at z = -8in = -576px). */
class Camera {
  constructor() { this.R = [1, 0, 0, 0, 1, 0, 0, 0, 1]; this.z = -8; this.st = []; }
  save() { this.st.push([this.R.slice(), this.z]); }
  restore() { var s = this.st.pop(); if (s) { this.R = s[0]; this.z = s[1]; } }
  setLocation(x, y, z) { this.z = z; }
  _rot(M) { this.R = Matrix.mul(this.R, M); }
  rotateY(deg) { var a = deg * Math.PI / 180, c = Math.cos(a), s = Math.sin(a); this._rot([c, 0, s, 0, 1, 0, -s, 0, c]); }
  rotateX(deg) { var a = deg * Math.PI / 180, c = Math.cos(a), s = Math.sin(a); this._rot([1, 0, 0, 0, c, s, 0, -s, c]); }
  rotateZ(deg) { var a = deg * Math.PI / 180, c = Math.cos(a), s = Math.sin(a); this._rot([c, s, 0, -s, c, 0, 0, 0, 1]); }
  getMatrix(M) {
    var R = this.R, L = -this.z * 72;
    M.m = [R[0], R[1], 0, R[3], R[4], 0, R[6] / L, R[7] / L, 1];
  }
}

// ---------------------------------------------------------------- shaders
function _stops(g, colors, pos) {
  var n = colors.length;
  for (var i = 0; i < n; i++) {
    var p = pos ? pos[i] : (n === 1 ? 0 : i / (n - 1));
    g.addColorStop(Math.max(0, Math.min(1, p)), css(colors[i]));
  }
  return g;
}
class LinearGradient {
  constructor(x0, y0, x1, y1, c0, c1, pos) {
    this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1;
    if (Array.isArray(c0)) { this.colors = c0; this.pos = c1 || null; }
    else { this.colors = [c0, c1]; this.pos = null; }
    this.local = null; this._g = null; this._k = '';
  }
  setLocalMatrix(M) { this.local = M ? new Matrix().set(M) : null; this._g = null; }
  needsClip() {
    if (!this.local || (this.x0 === this.x1) || (this.y0 === this.y1)) return false;
    var m = this.local.m; return Math.abs(Math.abs(m[0]) - Math.abs(m[4])) > 1e-3 || m[1] !== 0 || m[3] !== 0;
  }
  rawStyle(ctx) { if (!this._raw) this._raw = _stops(ctx.createLinearGradient(this.x0, this.y0, this.x1, this.y1), this.colors, this.pos); return this._raw; }
  style(ctx) {
    var a = [this.x0, this.y0], b = [this.x1, this.y1];
    if (this.local) {
      a = this.local.map(this.x0, this.y0); b = this.local.map(this.x1, this.y1);
      // keep the gradient perpendicular extent consistent under non-uniform scale
    }
    var k = a[0] + ',' + a[1] + ',' + b[0] + ',' + b[1];
    if (this._g && this._k === k) return this._g;
    this._k = k;
    this._g = _stops(ctx.createLinearGradient(a[0], a[1], b[0], b[1]), this.colors, this.pos);
    return this._g;
  }
}
class RadialGradient {
  constructor(cx, cy, r, c0, c1, pos) {
    this.cx = cx; this.cy = cy; this.r = Math.max(0.0001, r);
    if (Array.isArray(c0)) { this.colors = c0; this.pos = c1 || null; }
    else { this.colors = [c0, c1]; this.pos = null; }
    this.local = null; this._g = null; this._k = '';
  }
  setLocalMatrix(M) { this.local = M ? new Matrix().set(M) : null; this._g = null; }
  needsClip() { if (!this.local) return false; var m = this.local.m; return Math.abs(Math.abs(m[0]) - Math.abs(m[4])) > 1e-4 || m[1] !== 0 || m[3] !== 0; }
  style(ctx) {
    var cx = this.cx, cy = this.cy, r = this.r;
    if (this.local && !this.needsClip()) { var p = this.local.map(cx, cy); cx = p[0]; cy = p[1]; r *= Math.abs(this.local.m[0]); }
    var k = cx + ',' + cy + ',' + r;
    if (this._g && this._k === k) return this._g;
    this._k = k;
    this._g = _stops(ctx.createRadialGradient(cx, cy, 0, cx, cy, r), this.colors, this.pos);
    return this._g;
  }
  rawStyle(ctx) { // gradient in its own local space
    if (!this._raw) this._raw = _stops(ctx.createRadialGradient(this.cx, this.cy, 0, this.cx, this.cy, this.r), this.colors, this.pos);
    return this._raw;
  }
}
var CLAMP = 0, REPEAT = 1;
class BitmapShader {
  constructor(bmp, tx) { this.bmp = bmp; this.repeat = tx === REPEAT; this.local = null; this._pat = null; }
  setLocalMatrix(M) { this.local = M ? new Matrix().set(M) : null; }
  needsClip() { return true; }
  style(ctx) {
    if (!this._pat) this._pat = ctx.createPattern(this.bmp.src(), 'repeat');
    return this._pat;
  }
}

// ---------------------------------------------------------------- bitmaps
function _newCanvas(w, h) { var c = document.createElement('canvas'); c.width = Math.max(1, Math.ceil(w)); c.height = Math.max(1, Math.ceil(h)); return c; }
class Bitmap {
  constructor(w, h, el) {
    if (el) { this.el = el; this.width = w; this.height = h; this.ready = true; return; }
    this.el = _newCanvas(w, h); this.width = this.el.width; this.height = this.el.height; this.ready = true;
  }
  static createBitmap(w, h) { return new Bitmap(w, h); }
  static fromUrl(url, onload) {
    var img = new Image(), b = new Bitmap(1, 1, img);
    b.ready = false;
    img.onload = function () { b.width = img.naturalWidth || 1; b.height = img.naturalHeight || 1; b.ready = true; if (onload) onload(b); };
    img.onerror = function () { b.failed = true; if (onload) onload(null); };
    img.src = url;
    return b;
  }
  src() { return this.el; }
  getWidth() { return this.width; }
  getHeight() { return this.height; }
  ctx() { this.ver = (this.ver || 0) + 1; return this.el.getContext('2d'); }
}

// ---------------------------------------------------------------- typefaces & paint
class Typeface {
  constructor(weight, mono) { this.w = weight; this.mono = !!mono; }
  font(size) { return this.mono ? (size + 'px DroidSansMono, monospace') : (this.w + ' ' + size + 'px Roboto, sans-serif'); }
}
Typeface.BOLD = new Typeface(800); Typeface.MEDIUM = new Typeface(500); Typeface.REGULAR = new Typeface(400);
Typeface.LIGHT = new Typeface(300); Typeface.MONOSPACE = new Typeface(400, true);

class ColorFilter { constructor(sat) { this.sat = sat; } css() { return 'saturate(' + Math.max(0, this.sat).toFixed(3) + ')'; } }

class Paint {
  constructor(src) {
    if (src instanceof Paint) { Object.assign(this, src); return; }
    this.color = 0xFF000000; this.style = FILL; this.sw = 0; this.cap = 'butt'; this.join = 'miter';
    this.shader = null; this.cf = null; this.shadow = null; this.size = 12; this.tf = Typeface.REGULAR;
    this.align = 0; this.ls = 0; this.filterBmp = true;
  }
  setColor(c) { this.color = c >>> 0; }
  getColor() { return this.color; }
  setAlpha(a) { this.color = (((a & 255) << 24) | (this.color & 0xFFFFFF)) >>> 0; }
  getAlpha() { return this.color >>> 24; }
  setStyle(s) { this.style = s; }
  setStrokeWidth(w) { this.sw = w; }
  setStrokeCap(c) { this.cap = c; }
  setStrokeJoin(j) { this.join = j; }
  setShader(s) { this.shader = s; }
  setColorFilter(cf) { this.cf = cf; }
  setShadowLayer(r, dx, dy, c) { this.shadow = [r, dx, dy, c >>> 0]; }
  clearShadowLayer() { this.shadow = null; }
  setTypeface(t) { this.tf = t; }
  setTextSize(s) { this.size = s; }
  setTextAlign(a) { this.align = a; }
  setLetterSpacing(s) { this.ls = s; }
  setFilterBitmap(f) { this.filterBmp = f; }
  isFilterBitmap() { return this.filterBmp; }
  font() { return this.tf.font(this.size); }
  set(o) { Object.assign(this, o); }
  reset() { Object.assign(this, new Paint()); }
  setAntiAlias() {} setDither() {} setFlags() {} setXfermode() {} setStrokeMiter() {} setFakeBoldText() {} setSubpixelText() {} setMaskFilter() {} setPathEffect() {}
  getTextSize() { return this.size; } getStrokeWidth() { return this.sw; } getStyle() { return this.style; } getShader() { return this.shader; } getTypeface() { return this.tf; }
  ascent() { return -this.size * 0.93; } descent() { return this.size * 0.24; }
  measureText(s) { return TextMeasure.width(this.font(), s) + (this.ls ? s.length * this.ls * this.size : 0); }
}
var ROUND = 'round';

var TextMeasure = {
  ctx: null, cache: new Map(),
  width: function (font, s) {
    if (!this.ctx) this.ctx = _newCanvas(4, 4).getContext('2d');
    var k = font + '\u0001' + s, w = this.cache.get(k);
    if (w === undefined) {
      this.ctx.font = font; w = this.ctx.measureText(s).width;
      if (this.cache.size > 8000) this.cache.clear();
      this.cache.set(k, w);
    }
    return w;
  }
};

// Letter-spaced text cache (Tizen's Chromium has no ctx.letterSpacing)
var TextCache = {
  map: new Map(), px: 0,
  get: function (font, s, ls, size, rgb, scale) {
    var k = font + '|' + ls + '|' + rgb + '|' + scale + '|' + s, e = this.map.get(k);
    if (e) { this.map.delete(k); this.map.set(k, e); return e; }
    var sp = ls * size, base = TextMeasure.width(font, s), W = base + s.length * sp, pad = Math.ceil(size * 0.35) + 2;
    var asc = Math.ceil(size * 1.08), desc = Math.ceil(size * 0.42);
    var cw = Math.ceil((Math.abs(W) + pad * 2) * scale), ch = Math.ceil((asc + desc) * scale);
    var cv = _newCanvas(cw, ch), x = cv.getContext('2d');
    x.scale(scale, scale); x.font = font; x.fillStyle = css(0xFF000000 | rgb); x.textBaseline = 'alphabetic'; x.textAlign = 'left';
    if (!ls) x.fillText(s, pad, asc);
    else { var cx = pad + sp / 2; for (var i = 0; i < s.length; i++) { var chr = s.charAt(i); x.fillText(chr, cx, asc); cx += TextMeasure.width(font, chr) + sp; } }
    e = { cv: cv, pad: pad, asc: asc, W: W, scale: scale, n: cw * ch };
    this.map.set(k, e); this.px += e.n;
    while (this.px > DPR_TEXT_CACHE_PX && this.map.size > 1) {
      var first = this.map.keys().next().value, fe = this.map.get(first); this.map.delete(first); this.px -= fe.n;
    }
    return e;
  }
};
var NATIVE_LS = (function () { try { return 'letterSpacing' in _newCanvas(2, 2).getContext('2d'); } catch (e) { return false; } })();

// ---------------------------------------------------------------- performance caches (Tizen TVs have weak GPUs:
// ctx.filter costs ~11 ms per draw and shadowBlur ~3 ms per shape, so both are rendered once into sprites)
function _lru(budget) {
  return {
    map: new Map(), px: 0, budget: budget,
    get: function (k) { var e = this.map.get(k); if (e) { this.map.delete(k); this.map.set(k, e); } return e; },
    put: function (k, e, n) {
      e._n = n; this.map.set(k, e); this.px += n;
      while (this.px > this.budget && this.map.size > 1) { var f = this.map.keys().next().value; this.px -= this.map.get(f)._n; this.map.delete(f); }
      return e;
    }
  };
}
var _bmpIds = 0;
/** saturation-filtered copy of a bitmap (Android ColorMatrix.setSaturation == CSS saturate()) */
var FilterCache = {
  lru: _lru(3500000),
  src: function (bmp, sat) {
    var q = Math.round(Math.max(0, Math.min(1, sat)) * 24) / 24;
    if (q >= 1) return bmp.src();
    var id = bmp._fid || (bmp._fid = ++_bmpIds), w = bmp.width, h = bmp.height, ver = bmp.ver || 0;
    var k = id + ':' + w + 'x' + h + ':' + q, e = this.lru.get(k);
    if (e && e._ver === ver) return e;
    var cv = e || _newCanvas(w, h), x = cv.getContext('2d');
    x.clearRect(0, 0, cv.width, cv.height);
    x.drawImage(bmp.src(), 0, 0, w, h);
    try {
      var im = x.getImageData(0, 0, cv.width, cv.height), d = im.data, i, r, g, b;
      var a0 = 0.213 + 0.787 * q, a1 = 0.715 - 0.715 * q, a2 = 0.072 - 0.072 * q;
      var b0 = 0.213 - 0.213 * q, b1 = 0.715 + 0.285 * q, c2 = 0.072 + 0.928 * q;
      for (i = 0; i < d.length; i += 4) {
        r = d[i]; g = d[i + 1]; b = d[i + 2];
        d[i] = a0 * r + a1 * g + a2 * b; d[i + 1] = b0 * r + b1 * g + a2 * b; d[i + 2] = b0 * r + a1 * g + c2 * b;
      }
      x.putImageData(im, 0, 0);
    } catch (err) { // tainted (another app's icon): let the browser filter it once
      x.clearRect(0, 0, cv.width, cv.height); x.filter = 'saturate(' + q + ')'; x.drawImage(bmp.src(), 0, 0, w, h); x.filter = 'none';
    }
    cv._ver = ver;
    return e ? cv : this.lru.put(k, cv, cv.width * cv.height);
  }
};
/** blurred drop shadow of a rect / round rect / oval, pre-rendered once per size and drawn as one image */
var ShadowCache = {
  lru: _lru(3000000),
  draw: function (ctx, sf, kind, l, t, r, b, rx, ry, sh, alpha) {
    var w = r - l, h = b - t, col = sh[3] >>> 0;
    if (w <= 0 || h <= 0 || (col >>> 24) === 0 || alpha <= 0) return;
    var B = sh[0] * 1.15; // local units; the device blur is B * sf, like _paint
    // Sizes snap to ~6% steps (the sprite is stretched to fit; a soft shadow hides that) and the corner radius is kept
    // relative to the snapped size, so shapes that zoom (carousels) reuse a handful of sprites instead of making new ones.
    function qz(v) { var st = Math.max(1, Math.pow(2, Math.floor(Math.log(v) / Math.LN2)) / 16); return Math.max(1, Math.round(v / st) * st); }
    var wq = qz(w), hq = qz(h), rq = Math.round(Math.min(rx, w / 2) * wq / w), ryq = Math.round(Math.min(ry, h / 2) * hq / h);
    // A blur needs only ~3 texels per sigma (sigma = blur / 2), so render at that density, as a power of two that
    // doesn't depend on the current zoom. Building a sprite blurs on the CPU, which is what made zooming slow.
    var k = Math.min(sf, 6 / Math.max(B, 1e-3)); k = Math.max(0.0625, Math.min(4, Math.pow(2, Math.ceil(Math.log(k) / Math.LN2 - 1e-9))));
    var pad = Math.ceil(B * 1.5 + 2);
    var key = kind + '|' + wq + '|' + hq + '|' + rq + '|' + ryq + '|' + B.toFixed(1) + '|' + col + '|' + k, e = this.lru.get(key);
    if (!e) {
      var cv = _newCanvas((wq + 2 * pad) * k, (hq + 2 * pad) * k), x = cv.getContext('2d'), off = wq + 4 * pad + 64;
      x.setTransform(k, 0, 0, k, 0, 0);
      x.shadowBlur = B * k; x.shadowColor = css(col); x.shadowOffsetX = off * k; x.fillStyle = '#000';
      x.beginPath(); _traceKind(x, kind, pad - off, pad, pad - off + wq, pad + hq, rq, ryq); x.fill();
      e = this.lru.put(key, { cv: cv, pad: pad, wq: wq, hq: hq, k: k }, cv.width * cv.height);
    }
    var sx = w / e.wq, sy = h / e.hq, ga = ctx.globalAlpha;
    ctx.globalAlpha = alpha;
    ctx.drawImage(e.cv, l - e.pad * sx + sh[1], t - e.pad * sy + sh[2], (e.wq + 2 * e.pad) * sx, (e.hq + 2 * e.pad) * sy);
    ctx.globalAlpha = ga;
  }
};
/** Gradient fills cost ~3x the GPU time of an image the same size on the TV (3 full-screen gradients: 40 ms vs
 * 14 ms), so the common cases are drawn from a small cached image of the gradient stretched into place: a linear
 * gradient filling a rect, and a radial gradient filling its own circle. Stop alphas are normalised so one image
 * serves every opacity (scaling every stop's alpha == globalAlpha). Paths with a fading vertical gradient are
 * clipped to the band where the gradient is visible. */
var GradCache = {
  lru: _lru(2500000),
  norm: function (colors) {
    var M = 0, i, out = [];
    for (i = 0; i < colors.length; i++) M = Math.max(M, colors[i] >>> 24);
    if (!M) return null;
    for (i = 0; i < colors.length; i++) out.push(((Math.round((colors[i] >>> 24) * 255 / M) << 24) | (colors[i] & 0xFFFFFF)) >>> 0);
    return { a: M / 255, c: out };
  },
  img: function (key, w, h, paint) {
    var e = this.lru.get(key);
    if (!e) { var cv = _newCanvas(w, h); paint(cv.getContext('2d')); e = this.lru.put(key, { el: cv }, cv.width * cv.height); }
    return e.el;
  },
  /** axis of a linear gradient after its local matrix: {vert, g0 <= g1, colors, pos}, or null */
  axis: function (sh) {
    if (!(sh instanceof LinearGradient) || sh.needsClip()) return null;
    var a = [sh.x0, sh.y0], z = [sh.x1, sh.y1];
    if (sh.local) { a = sh.local.map(sh.x0, sh.y0); z = sh.local.map(sh.x1, sh.y1); }
    var vert = Math.abs(a[0] - z[0]) < 1e-6, horiz = Math.abs(a[1] - z[1]) < 1e-6;
    if (vert === horiz) return null;
    var g0 = vert ? a[1] : a[0], g1 = vert ? z[1] : z[0], cols = sh.colors, pos = sh.pos;
    if (g0 > g1) { var tmp = g0; g0 = g1; g1 = tmp; cols = cols.slice().reverse(); pos = pos ? pos.map(function (q) { return 1 - q; }).reverse() : null; }
    if (g1 - g0 < 1e-3) return null;
    return { vert: vert, g0: g0, g1: g1, n: this.norm(cols), pos: pos };
  },
  /** fill [l,t,r,b] with a linear gradient; false when not handled here */
  rect: function (cv, sh, l, t, r, b, alpha) {
    var A = this.axis(sh); if (!A) return false;
    var n = A.n; if (!n) return true;
    var vert = A.vert, lo = vert ? t : l, hi = vert ? b : r;
    if ((n.c[0] >>> 24) === 0) lo = Math.max(lo, A.g0);                // nothing visible before the first stop...
    if ((n.c[n.c.length - 1] >>> 24) === 0) hi = Math.min(hi, A.g1);   // ...or after the last
    if (!(hi > lo)) return true;
    var m = cv.m, s = vert ? Math.hypot(m[2], m[3]) : Math.hypot(m[0], m[1]); // device px per unit along the axis
    var L = Math.ceil((hi - lo) * s);
    if (!(L >= 1 && L <= 4096)) return false;
    var o0 = (A.g0 - lo) / (hi - lo) * L, o1 = (A.g1 - lo) / (hi - lo) * L, pos = A.pos;
    var el = this.img((vert ? 'V' : 'H') + L + '|' + o0.toFixed(2) + '|' + o1.toFixed(2) + '|' + n.c.join(',') + '|' + (pos ? pos.join(',') : ''),
      vert ? 2 : L, vert ? L : 2, function (x) {
        x.fillStyle = _stops(vert ? x.createLinearGradient(0, o0, 0, o1) : x.createLinearGradient(o0, 0, o1, 0), n.c, pos);
        x.fillRect(0, 0, vert ? 2 : L, vert ? L : 2);
      });
    var ctx = cv.ctx, sm = ctx.imageSmoothingEnabled;
    ctx.globalAlpha = alpha * n.a; ctx.imageSmoothingEnabled = true;
    if (vert) ctx.drawImage(el, 0, 0, 2, L, l, lo, r - l, hi - lo); else ctx.drawImage(el, 0, 0, L, 2, lo, t, hi - lo, b - t);
    ctx.globalAlpha = 1; ctx.imageSmoothingEnabled = sm;
    return true;
  },
  /** fill the circle (cx, cy, rad) with a radial gradient centred on it with the same radius */
  circle: function (cv, sh, cx, cy, rad, alpha) {
    if (!(sh instanceof RadialGradient) || sh.needsClip()) return false;
    var gx = sh.cx, gy = sh.cy, gr = sh.r;
    if (sh.local) { var q = sh.local.map(gx, gy); gx = q[0]; gy = q[1]; gr *= Math.abs(sh.local.m[0]); }
    if (Math.abs(gx - cx) > 1e-3 || Math.abs(gy - cy) > 1e-3 || Math.abs(gr - rad) > 1e-3) return false;
    var n = this.norm(sh.colors); if (!n) return true;
    if ((n.c[n.c.length - 1] >>> 24) !== 0) return false; // the image's corners lie outside the circle: they must be clear
    var m = cv.m, raw = 2 * rad * Math.sqrt(Math.abs(m[0] * m[3] - m[1] * m[2]));
    var S = Math.min(640, Math.max(8, Math.ceil(raw / 16) * 16)), pos = sh.pos;
    var el = this.img('R' + S + '|' + n.c.join(',') + '|' + (pos ? pos.join(',') : ''), S, S, function (x) {
      x.fillStyle = _stops(x.createRadialGradient(S / 2, S / 2, 0, S / 2, S / 2, S / 2), n.c, pos); x.fillRect(0, 0, S, S);
    });
    var ctx = cv.ctx, sm = ctx.imageSmoothingEnabled;
    ctx.globalAlpha = alpha * n.a; ctx.imageSmoothingEnabled = true;
    ctx.drawImage(el, cx - rad, cy - rad, 2 * rad, 2 * rad);
    ctx.globalAlpha = 1; ctx.imageSmoothingEnabled = sm;
    return true;
  },
  /** for a path filled with a vertical gradient that fades out: the [top, bottom] band worth filling, or null */
  band: function (cv, sh, top, bot) {
    var A = this.axis(sh); if (!A || !A.vert) return null;
    var n = A.n; if (!n) return [top, top];
    var lo = top, hi = bot;
    if ((n.c[0] >>> 24) === 0) lo = Math.max(lo, A.g0);
    if ((n.c[n.c.length - 1] >>> 24) === 0) hi = Math.min(hi, A.g1);
    if (hi - lo > 0.85 * (bot - top)) return null; // not worth a clip
    var m = cv.m;
    if (m[1] === 0 && m[2] === 0 && m[3] > 0) { // snap outwards to whole device pixels so the clip is a plain scissor
      lo = (Math.floor(m[3] * lo + m[5]) - m[5]) / m[3]; hi = (Math.ceil(m[3] * hi + m[5]) - m[5]) / m[3];
    }
    return [lo, Math.max(lo, hi)];
  }
};
/** Pictures: a part of the UI that looks the same frame after frame (a resting tile, the clock) is drawn once
 * into an image and then blitted. Only cached once it has been asked for with the same key two frames running. */
var PicCache = { lru: _lru(6000000), seen: new Map(), frame: 0, on: true };
function bmpKey(b) { return b == null ? '-' : (b._fid || (b._fid = ++_bmpIds)) + '.' + (b.ver || 0) + (b.ready ? '' : 'n') + (b.failed ? 'f' : ''); }
function itemKey(it) {
  return it.id + '|' + it.kind + '|' + it.label + '|' + (it.sub || '') + '|' + it.accent + '|' + bmpKey(it.banner) + '|' + bmpKey(it.icon) +
    '|' + it.inState + '|' + (it.passthrough ? 1 : 0) + '|' + (it.anim ? 1 : 0);
}
function _traceKind(ctx, kind, l, t, r, b, rx, ry) {
  if (kind === 1) rrectTrace(ctx, l, t, r, b, rx, ry);
  else if (kind === 2) { var cx = (l + r) / 2, cy = (t + b) / 2; ctx.moveTo(r, cy); ctx.ellipse(cx, cy, (r - l) / 2, (b - t) / 2, 0, 0, Math.PI * 2); }
  else ctx.rect(l, t, r - l, b - t);
}

// ---------------------------------------------------------------- paths
class Path {
  constructor() { this.reset(); }
  reset() { this.cmds = []; this._p = null; this.diff = null; this.minX = Infinity; this.minY = Infinity; this.maxX = -Infinity; this.maxY = -Infinity; this.cx = 0; this.cy = 0; this.sx = 0; this.sy = 0; }
  _b(x, y) { if (x < this.minX) this.minX = x; if (x > this.maxX) this.maxX = x; if (y < this.minY) this.minY = y; if (y > this.maxY) this.maxY = y; }
  moveTo(x, y) { this.cmds.push([0, x, y]); this._b(x, y); this.cx = this.sx = x; this.cy = this.sy = y; this._p = null; }
  lineTo(x, y) { if (!this.cmds.length) this.moveTo(this.cx, this.cy); this.cmds.push([1, x, y]); this._b(x, y); this.cx = x; this.cy = y; this._p = null; }
  quadTo(x1, y1, x, y) { if (!this.cmds.length) this.moveTo(this.cx, this.cy); this.cmds.push([2, x1, y1, x, y]); this._b(x1, y1); this._b(x, y); this.cx = x; this.cy = y; this._p = null; }
  cubicTo(x1, y1, x2, y2, x, y) { if (!this.cmds.length) this.moveTo(this.cx, this.cy); this.cmds.push([3, x1, y1, x2, y2, x, y]); this._b(x1, y1); this._b(x2, y2); this._b(x, y); this.cx = x; this.cy = y; this._p = null; }
  close() { this.cmds.push([4]); this.cx = this.sx; this.cy = this.sy; this._p = null; }
  /** Android arcTo(oval, startDeg, sweepDeg, forceMoveTo) */
  arcTo(r, start, sweep, force) {
    var cx = r.centerX(), cy = r.centerY(), rx = r.width() / 2, ry = r.height() / 2;
    var a0 = start * Math.PI / 180, a1 = (start + sweep) * Math.PI / 180;
    var x0 = cx + rx * Math.cos(a0), y0 = cy + ry * Math.sin(a0);
    if (!this.cmds.length || force) this.moveTo(x0, y0); else this.lineTo(x0, y0);
    this.cmds.push([5, cx, cy, rx, ry, a0, a1, sweep < 0]);
    this._b(cx - rx, cy - ry); this._b(cx + rx, cy + ry);
    this.cx = cx + rx * Math.cos(a1); this.cy = cy + ry * Math.sin(a1); this._p = null;
  }
  /** only DIFFERENCE is used (the moon icon): drawn as clip(this) + evenodd(this, q) */
  op(q, mode) { var c = new Path(); c.cmds = q.cmds.slice(); this.diff = c; this._p = null; return true; }
  addCircle(x, y, r) { this.cmds.push([0, x + r, y]); this.cmds.push([5, x, y, r, r, 0, Math.PI * 2, false]); this.cmds.push([4]); this._b(x - r, y - r); this._b(x + r, y + r); this._p = null; }
  addRect(l, t, r, b) { this.cmds.push([6, l, t, r - l, b - t]); this._b(l, t); this._b(r, b); this._p = null; }
  addRoundRect(rc, rx, ry) { this.cmds.push([7, rc.left, rc.top, rc.right, rc.bottom, rx, ry]); this._b(rc.left, rc.top); this._b(rc.right, rc.bottom); this._p = null; }
  trace(ctx) {
    for (var i = 0; i < this.cmds.length; i++) {
      var c = this.cmds[i];
      switch (c[0]) {
        case 0: ctx.moveTo(c[1], c[2]); break;
        case 1: ctx.lineTo(c[1], c[2]); break;
        case 2: ctx.quadraticCurveTo(c[1], c[2], c[3], c[4]); break;
        case 3: ctx.bezierCurveTo(c[1], c[2], c[3], c[4], c[5], c[6]); break;
        case 4: ctx.closePath(); break;
        case 5: ctx.ellipse(c[1], c[2], Math.max(0, c[3]), Math.max(0, c[4]), 0, c[5], c[6], c[7]); break;
        case 6: ctx.rect(c[1], c[2], c[3], c[4]); break;
        case 7: rrectTrace(ctx, c[1], c[2], c[3], c[4], c[5], c[6]); break;
      }
    }
  }
  p2d() { if (!this._p) { this._p = new Path2D(); this.trace(this._p); } return this._p; }
  /** Flatten to a polyline (for PathMeasure) */
  points() {
    var pts = [], cx = 0, cy = 0, sx = 0, sy = 0, N = 24;
    for (var i = 0; i < this.cmds.length; i++) {
      var c = this.cmds[i];
      if (c[0] === 0) { cx = sx = c[1]; cy = sy = c[2]; pts.push([cx, cy, true]); }
      else if (c[0] === 1) { cx = c[1]; cy = c[2]; pts.push([cx, cy]); }
      else if (c[0] === 2) { for (var k = 1; k <= N; k++) { var t = k / N, u = 1 - t; pts.push([u * u * cx + 2 * u * t * c[1] + t * t * c[3], u * u * cy + 2 * u * t * c[2] + t * t * c[4]]); } cx = c[3]; cy = c[4]; }
      else if (c[0] === 3) { for (var k3 = 1; k3 <= N; k3++) { var t3 = k3 / N, u3 = 1 - t3; pts.push([u3 * u3 * u3 * cx + 3 * u3 * u3 * t3 * c[1] + 3 * u3 * t3 * t3 * c[3] + t3 * t3 * t3 * c[5], u3 * u3 * u3 * cy + 3 * u3 * u3 * t3 * c[2] + 3 * u3 * t3 * t3 * c[4] + t3 * t3 * t3 * c[6]]); } cx = c[5]; cy = c[6]; }
      else if (c[0] === 5) { for (var k5 = 0; k5 <= 48; k5++) { var a = c[5] + (c[6] - c[5]) * k5 / 48; pts.push([c[1] + c[3] * Math.cos(a), c[2] + c[4] * Math.sin(a)]); } cx = pts[pts.length - 1][0]; cy = pts[pts.length - 1][1]; }
      else if (c[0] === 4) { pts.push([sx, sy]); cx = sx; cy = sy; }
    }
    return pts;
  }
}
function rrectTrace(ctx, l, t, r, b, rx, ry) {
  var w = r - l, h = b - t;
  rx = Math.max(0, Math.min(rx, w / 2)); ry = Math.max(0, Math.min(ry === undefined ? rx : ry, h / 2));
  if (rx <= 0 || ry <= 0) { ctx.rect(l, t, w, h); return; }
  if (Math.abs(rx - ry) < 0.01) {
    ctx.moveTo(l + rx, t);
    ctx.arcTo(r, t, r, b, rx); ctx.arcTo(r, b, l, b, rx); ctx.arcTo(l, b, l, t, rx); ctx.arcTo(l, t, r, t, rx);
    ctx.closePath(); return;
  }
  var H = Math.PI / 2;
  ctx.moveTo(l + rx, t);
  ctx.lineTo(r - rx, t); ctx.ellipse(r - rx, t + ry, rx, ry, 0, -H, 0, false);
  ctx.lineTo(r, b - ry); ctx.ellipse(r - rx, b - ry, rx, ry, 0, 0, H, false);
  ctx.lineTo(l + rx, b); ctx.ellipse(l + rx, b - ry, rx, ry, 0, H, 2 * H, false);
  ctx.lineTo(l, t + ry); ctx.ellipse(l + rx, t + ry, rx, ry, 0, 2 * H, 3 * H, false);
  ctx.closePath();
}

/** PathMeasure subset: progressive stroke of a path (used by the animated logo). */
function drawPathSegment(canvas, path, frac, p) {
  var pts = path.points(), len = 0, segs = [];
  for (var i = 1; i < pts.length; i++) { if (pts[i][2]) continue; var d = Math.hypot(pts[i][0] - pts[i - 1][0], pts[i][1] - pts[i - 1][1]); segs.push(d); len += d; }
  var want = len * frac, sub = new Path(), acc = 0, j = 0;
  sub.moveTo(pts[0][0], pts[0][1]);
  for (var k = 1; k < pts.length && acc < want; k++) {
    if (pts[k][2]) { sub.moveTo(pts[k][0], pts[k][1]); continue; }
    var dl = segs[j++];
    if (acc + dl <= want) sub.lineTo(pts[k][0], pts[k][1]);
    else { var t = (want - acc) / dl; sub.lineTo(pts[k - 1][0] + (pts[k][0] - pts[k - 1][0]) * t, pts[k - 1][1] + (pts[k][1] - pts[k - 1][1]) * t); }
    acc += dl;
  }
  canvas.drawPath(sub, p);
}

// ---------------------------------------------------------------- canvas
var _scratch = null;
class Canvas {
  /** target: Bitmap, or an HTMLCanvasElement with a design->pixel scale */
  constructor(target, scale) {
    this.bmp = target instanceof Bitmap ? target : null;
    if (this.bmp) { this.bmp.ver = (this.bmp.ver || 0) + 1; _trackDraws(this); }
    this.el = target instanceof Bitmap ? target.el : target;
    this.ctx = this.main = this.el.getContext('2d');
    this.base = scale || 1;
    this.m = [this.base, 0, 0, this.base, 0, 0];
    this.stack = []; this.cap = null;
    this.ctx.setTransform(this.base, 0, 0, this.base, 0, 0);
  }
  begin(scale) { // reset for a new frame
    this.base = scale || this.base; this.stack.length = 0; this.cap = null; this.ctx = this.main; PicCache.frame++;
    this.m = [this.base, 0, 0, this.base, 0, 0];
    this.ctx.setTransform(1, 0, 0, 1, 0, 0); this.ctx.globalAlpha = 1; this.ctx.shadowColor = 'rgba(0,0,0,0)';
  }
  _setT() { var m = this.m; this.ctx.setTransform(m[0], m[1], m[2], m[3], m[4], m[5]); }
  _mulT(a, b, c, d, e, f) { // m = m * [a b c d e f] (canvas order)
    var m = this.m;
    this.m = [m[0] * a + m[2] * b, m[1] * a + m[3] * b, m[0] * c + m[2] * d, m[1] * c + m[3] * d, m[0] * e + m[2] * f + m[4], m[1] * e + m[3] * f + m[5]];
    this._setT();
  }
  scaleFactor() { var m = this.m; return Math.sqrt(Math.abs(m[0] * m[3] - m[1] * m[2])); }
  save() { this.stack.push({ m: this.m.slice(), ctx: this.ctx }); this.ctx.save(); return this.stack.length; }
  restore() {
    var e = this.stack.pop(); if (!e) return;
    if (this.cap && e.ctx !== this.ctx) this._endCapture();
    e.ctx.restore(); this.ctx = e.ctx; this.m = e.m; this._setT();
  }
  translate(dx, dy) { this._mulT(1, 0, 0, 1, dx, dy); }
  scale(sx, sy, px, py) {
    if (px === undefined) this._mulT(sx, 0, 0, sy, 0, 0);
    else this._mulT(sx, 0, 0, sy, px - sx * px, py - sy * py);
  }
  rotate(deg, px, py) {
    var a = deg * Math.PI / 180, c = Math.cos(a), s = Math.sin(a);
    px = px || 0; py = py || 0;
    this._mulT(c, s, -s, c, px - c * px + s * py, py - s * px - c * py);
  }
  /** concat a Matrix. Perspective matrices need the local bounds of what follows (drawn via strips on restore). */
  concat(M, bounds) {
    var m = M.m;
    if (M.isAffine()) { this._mulT(m[0], m[3], m[1], m[4], m[2], m[5]); return; }
    if (this.cap || !bounds) { this._mulT(m[0] / m[8], m[3] / m[8], m[1] / m[8], m[4] / m[8], m[2] / m[8], m[5] / m[8]); return; }
    var W = this.main.canvas.width, H = this.main.canvas.height;
    if (!_scratch || _scratch.width !== W || _scratch.height !== H) _scratch = _newCanvas(W, H);
    var sc = _scratch.getContext('2d'), k = this.base;
    var l = Math.floor(bounds.left), t = Math.floor(bounds.top), r = Math.ceil(bounds.right), b = Math.ceil(bounds.bottom);
    sc.setTransform(1, 0, 0, 1, 0, 0); sc.globalAlpha = 1; sc.shadowColor = 'rgba(0,0,0,0)'; sc.filter = 'none';
    sc.clearRect(l * k - 2, t * k - 2, (r - l) * k + 4, (b - t) * k + 4);
    sc.save();
    this.cap = { T: this.m.slice(), M: new Matrix().set(M), l: l, t: t, r: r, b: b };
    this.ctx = sc; this.m = [k, 0, 0, k, 0, 0]; this._setT();
  }
  _endCapture() {
    var c = this.cap; this.cap = null;
    var sc = _scratch.getContext('2d'); sc.restore();
    var ctx = this.main, k = this.base, T = c.T, M = c.M;
    var m = M.m, vertical = Math.abs(m[6]) >= Math.abs(m[7]);
    var N = 18, w = c.r - c.l, h = c.b - c.t;
    ctx.save(); ctx.globalAlpha = 1; ctx.shadowColor = 'rgba(0,0,0,0)'; ctx.filter = 'none';
    for (var i = 0; i < N; i++) {
      var x0, x1, y0, y1;
      if (vertical) { x0 = c.l + w * i / N; x1 = c.l + w * (i + 1) / N; y0 = c.t; y1 = c.b; }
      else { x0 = c.l; x1 = c.r; y0 = c.t + h * i / N; y1 = c.t + h * (i + 1) / N; }
      var p00 = M.map(x0, y0), p10 = M.map(x1, y0), p01 = M.map(x0, y1);
      var ax = (p10[0] - p00[0]) / (x1 - x0), ay = (p10[1] - p00[1]) / (x1 - x0);
      var bx = (p01[0] - p00[0]) / (y1 - y0), by = (p01[1] - p00[1]) / (y1 - y0);
      var ex = p00[0] - ax * x0 - bx * y0, ey = p00[1] - ay * x0 - by * y0;
      // final = T * A
      ctx.setTransform(T[0] * ax + T[2] * ay, T[1] * ax + T[3] * ay, T[0] * bx + T[2] * by, T[1] * bx + T[3] * by,
        T[0] * ex + T[2] * ey + T[4], T[1] * ex + T[3] * ey + T[5]);
      var ov = vertical ? 0.6 : 0, ovy = vertical ? 0 : 0.6;
      ctx.drawImage(_scratch, x0 * k, y0 * k, (x1 - x0 + ov) * k, (y1 - y0 + ovy) * k, x0, y0, x1 - x0 + ov, y1 - y0 + ovy);
    }
    ctx.restore();
  }
  getWidth() { return this.el.width; } getHeight() { return this.el.height; }
  /** draw fn(canvas) — which paints inside local bounds l,t,r,b — from a cached picture keyed by key */
  cachedDraw(key, l, t, r, b, fn) {
    var m = this.m;
    if (!PicCache.on || this.bmp || this.cap || m[1] !== 0 || m[2] !== 0 || !(r > l) || !(b > t)) { fn(this); return; }
    var k = Math.max(Math.abs(m[0]), Math.abs(m[3]));
    k = k <= 1 ? Math.max(0.25, Math.round(k * 8) / 8) : Math.ceil(k * 8) / 8;
    var W = Math.ceil(r - l), H = Math.ceil(b - t), kk = key + '@' + k + '@' + W + 'x' + H, e = PicCache.lru.get(kk);
    if (!e) {
      var seen = PicCache.seen.get(kk); PicCache.seen.set(kk, PicCache.frame);
      if (PicCache.seen.size > 5000) PicCache.seen.clear();
      if (seen === undefined || seen < PicCache.frame - 1) { fn(this); return; }
      var bmp = new Bitmap(W * k, H * k), cv = new Canvas(bmp, k);
      cv.translate(-l, -t); fn(cv);
      e = PicCache.lru.put(kk, { el: bmp.el, w: W, h: H }, bmp.el.width * bmp.el.height);
    }
    var ctx = this.ctx, ga = ctx.globalAlpha; ctx.globalAlpha = 1;
    ctx.drawImage(e.el, l, t, e.w, e.h);
    ctx.globalAlpha = ga;
  }
  drawPaint(p) { var ctx = this.ctx; ctx.save(); ctx.setTransform(1, 0, 0, 1, 0, 0); this._paint(p); ctx.fillRect(0, 0, this.el.width, this.el.height); this._unpaint(p); ctx.restore(); }
  clipRect(l, t, r, b) {
    if (l instanceof RectF) { t = l.top; r = l.right; b = l.bottom; l = l.left; }
    this.ctx.beginPath(); this.ctx.rect(l, t, r - l, b - t); this.ctx.clip();
  }
  clipPath(p) { this.ctx.clip(p.p2d()); }

  _paint(p, forBitmap) {
    var ctx = this.ctx;
    if (p.shadow) {
      ctx.shadowBlur = p.shadow[0] * 1.15 * this.scaleFactor(); ctx.shadowOffsetX = p.shadow[1] * this.scaleFactor();
      ctx.shadowOffsetY = p.shadow[2] * this.scaleFactor(); ctx.shadowColor = css(p.shadow[3]);
    }
    if (forBitmap) return;
    if (p.shader) {
      ctx.globalAlpha = (p.color >>> 24) / 255;
      var st = p.shader.style(ctx);
      if (p.style === STROKE) ctx.strokeStyle = st; else ctx.fillStyle = st;
    } else {
      ctx.globalAlpha = 1;
      if (p.style === STROKE) ctx.strokeStyle = css(p.color); else ctx.fillStyle = css(p.color);
    }
    if (p.style === STROKE) { ctx.lineWidth = p.sw > 0 ? p.sw : 1 / this.scaleFactor(); ctx.lineCap = p.cap; ctx.lineJoin = p.join; }
  }
  _unpaint(p) {
    var ctx = this.ctx;
    if (p.shadow) { ctx.shadowColor = 'rgba(0,0,0,0)'; ctx.shadowBlur = 0; ctx.shadowOffsetX = 0; ctx.shadowOffsetY = 0; }
    ctx.globalAlpha = 1;
  }
  /** shape: function(ctx) tracing the path; bounds [l,t,r,b] */
  _shape(trace, l, t, r, b, p, kind, rx, ry) {
    var ctx = this.ctx, sh = p.shader;
    if (sh && sh.needsClip && sh.needsClip() && p.style !== STROKE) { this._shaderClip(trace, l, t, r, b, p, kind, rx, ry); return; }
    if ((p.color >>> 24) === 0 && !sh) return;
    if (p.shadow && kind !== undefined && p.style !== STROKE) {
      ShadowCache.draw(ctx, this.scaleFactor(), kind, l, t, r, b, rx || 0, ry === undefined ? rx || 0 : ry, p.shadow, (p.color >>> 24) / 255);
      var s0 = p.shadow; p.shadow = null;
      this._paint(p); ctx.beginPath(); trace(ctx); ctx.fill(); this._unpaint(p);
      p.shadow = s0; return;
    }
    this._paint(p);
    ctx.beginPath(); trace(ctx);
    if (p.style === STROKE) ctx.stroke(); else ctx.fill();
    this._unpaint(p);
  }
  _shaderClip(trace, l, t, r, b, p, kind, rx, ry) {
    var ctx = this.ctx, sh = p.shader, a = (p.color >>> 24) / 255;
    if (a <= 0) return;
    if (p.shadow && kind !== undefined) ShadowCache.draw(ctx, this.scaleFactor(), kind, l, t, r, b, rx || 0, ry === undefined ? rx || 0 : ry, p.shadow, a);
    else if (p.shadow) { // shadow pass: draw the plain shape with the shadow, then the shader on top
      var c0 = p.color; this._paint(p); ctx.fillStyle = css(0xFF000000); ctx.globalAlpha = a;
      ctx.beginPath(); trace(ctx); ctx.fill(); this._unpaint(p); p.color = c0;
    }
    var m0 = this.m.slice();
    ctx.save(); ctx.beginPath(); trace(ctx); ctx.clip();
    ctx.globalAlpha = a;
    var isBmp = sh instanceof BitmapShader && !sh.repeat;
    if (p.cf && !isBmp) ctx.filter = p.cf.css();
    var M = sh.local ? sh.local.m : null;
    if (M) this._mulT(M[0], M[3], M[1], M[4], M[2], M[5]);
    if (isBmp) {
      if (sh.bmp.ready) {
        var bw = sh.bmp.width, bh = sh.bmp.height, img = p.cf ? FilterCache.src(sh.bmp, p.cf.sat) : sh.bmp.src();
        // map the shape bounds into bitmap space and draw just that part (a full-screen quad under a clip is slow)
        var iv = M ? invAffine(M) : null, cs = [[l, t], [r, t], [l, b], [r, b]], x0 = Infinity, y0 = Infinity, x1 = -Infinity, y1 = -Infinity;
        for (var j = 0; j < 4; j++) {
          var u = iv ? iv[0] * cs[j][0] + iv[1] * cs[j][1] + iv[2] : cs[j][0], v = iv ? iv[3] * cs[j][0] + iv[4] * cs[j][1] + iv[5] : cs[j][1];
          if (u < x0) x0 = u; if (u > x1) x1 = u; if (v < y0) y0 = v; if (v > y1) y1 = v;
        }
        x0 = Math.max(0, Math.floor(x0) - 1); y0 = Math.max(0, Math.floor(y0) - 1); x1 = Math.min(bw, Math.ceil(x1) + 1); y1 = Math.min(bh, Math.ceil(y1) + 1);
        if (x1 > x0 && y1 > y0) ctx.drawImage(img, x0, y0, x1 - x0, y1 - y0, x0, y0, x1 - x0, y1 - y0);
      }
    } else {
      // radial gradient in local space: fill the inverse-mapped bounds
      var inv = M ? invAffine(M) : null, pts = [[l, t], [r, t], [l, b], [r, b]], mnx = Infinity, mny = Infinity, mxx = -Infinity, mxy = -Infinity;
      for (var i = 0; i < 4; i++) {
        var q = inv ? [inv[0] * pts[i][0] + inv[1] * pts[i][1] + inv[2], inv[3] * pts[i][0] + inv[4] * pts[i][1] + inv[5]] : pts[i];
        mnx = Math.min(mnx, q[0]); mny = Math.min(mny, q[1]); mxx = Math.max(mxx, q[0]); mxy = Math.max(mxy, q[1]);
      }
      ctx.fillStyle = sh instanceof BitmapShader ? sh.style(ctx) : sh.rawStyle(ctx); ctx.fillRect(mnx, mny, mxx - mnx, mxy - mny);
    }
    ctx.restore(); this.m = m0; this._setT();
  }
  _restoreT() { this._setT(); }

  drawRect(l, t, r, b, p) {
    if (l instanceof RectF) { p = t; t = l.top; r = l.right; b = l.bottom; l = l.left; }
    var sh = p.shader;
    if (!sh && p.style !== STROKE && !p.shadow) {
      if ((p.color >>> 24) === 0) return;
      var ctx = this.ctx; ctx.globalAlpha = 1; ctx.fillStyle = css(p.color); ctx.fillRect(l, t, r - l, b - t); return;
    }
    if (sh && p.style !== STROKE && !p.shadow && !p.cf && GradCache.rect(this, sh, l, t, r, b, (p.color >>> 24) / 255)) return;
    this._shape(function (ctx) { ctx.rect(l, t, r - l, b - t); }, l, t, r, b, p, 0, 0, 0);
  }
  drawRoundRect(l, t, r, b, rx, ry, p) {
    if (l instanceof RectF) { p = b; ry = r; rx = t; t = l.top; r = l.right; b = l.bottom; l = l.left; }
    this._shape(function (ctx) { rrectTrace(ctx, l, t, r, b, rx, ry); }, l, t, r, b, p, 1, rx, ry === undefined ? rx : ry);
  }
  drawCircle(cx, cy, rad, p) {
    if (rad <= 0) return;
    var sh = p.shader;
    if (sh && p.style !== STROKE && !p.shadow && !p.cf && GradCache.circle(this, sh, cx, cy, rad, (p.color >>> 24) / 255)) return;
    this._shape(function (ctx) { ctx.moveTo(cx + rad, cy); ctx.arc(cx, cy, rad, 0, Math.PI * 2); }, cx - rad, cy - rad, cx + rad, cy + rad, p, 2, 0, 0);
  }
  drawOval(r, p) {
    var cx = r.centerX(), cy = r.centerY(), rx = r.width() / 2, ry = r.height() / 2;
    this._shape(function (ctx) { ctx.moveTo(cx + rx, cy); ctx.ellipse(cx, cy, Math.max(0, rx), Math.max(0, ry), 0, 0, Math.PI * 2); }, r.left, r.top, r.right, r.bottom, p, 2, 0, 0);
  }
  drawArc(r, start, sweep, useCenter, p) {
    var cx = r.centerX(), cy = r.centerY(), rx = r.width() / 2, ry = r.height() / 2;
    var a0 = start * Math.PI / 180, a1 = (start + sweep) * Math.PI / 180;
    this._shape(function (ctx) {
      if (useCenter) ctx.moveTo(cx, cy); else ctx.moveTo(cx + rx * Math.cos(a0), cy + ry * Math.sin(a0));
      ctx.ellipse(cx, cy, rx, ry, 0, a0, a1, sweep < 0);
      if (useCenter) ctx.closePath();
    }, r.left, r.top, r.right, r.bottom, p);
  }
  drawLine(x0, y0, x1, y1, p) {
    var ctx = this.ctx; this._paint(p);
    ctx.strokeStyle = p.shader ? p.shader.style(ctx) : css(p.color);
    ctx.lineWidth = p.sw > 0 ? p.sw : 1; ctx.lineCap = p.cap;
    ctx.beginPath(); ctx.moveTo(x0, y0); ctx.lineTo(x1, y1); ctx.stroke(); this._unpaint(p);
  }
  drawPath(path, p) {
    var pp = path.p2d(), ctx = this.ctx, sh = p.shader;
    if (path.diff && p.style !== STROKE) {
      var both = new Path2D(); path.trace(both); path.diff.trace(both);
      ctx.save(); ctx.clip(pp); this._paint(p); ctx.fill(both, 'evenodd'); this._unpaint(p); ctx.restore(); return;
    }
    if (sh && sh.needsClip && sh.needsClip() && p.style !== STROKE) {
      this._shaderClip(function (c) { path.trace(c); }, path.minX, path.minY, path.maxX, path.maxY, p); return;
    }
    var band = sh && p.style !== STROKE && !p.shadow && !p.cf ? GradCache.band(this, sh, path.minY, path.maxY) : null;
    if (band) { // the gradient is transparent past the band: don't make the GPU fill that part
      if (!(band[1] > band[0])) return;
      ctx.save(); ctx.beginPath(); ctx.rect(path.minX - 2, band[0], path.maxX - path.minX + 4, band[1] - band[0]); ctx.clip();
      this._paint(p); ctx.fill(pp); this._unpaint(p); ctx.restore(); return;
    }
    this._paint(p);
    if (p.style === STROKE) ctx.stroke(pp); else ctx.fill(pp);
    this._unpaint(p);
  }
  drawColor(c) {
    var ctx = this.ctx; ctx.save(); ctx.setTransform(1, 0, 0, 1, 0, 0);
    if ((c >>> 0) === 0) ctx.clearRect(0, 0, this.el.width, this.el.height);
    else { ctx.globalAlpha = 1; ctx.fillStyle = css(c); ctx.fillRect(0, 0, this.el.width, this.el.height); }
    ctx.restore();
  }
  /** drawBitmap(bmp, x, y, p) | drawBitmap(bmp, src|null, dst, p) */
  drawBitmap(bmp, a, b, p) {
    if (!bmp || !bmp.ready) return;
    var ctx = this.ctx, alpha = p ? (p.color >>> 24) / 255 : 1;
    if (alpha <= 0) return;
    ctx.globalAlpha = alpha;
    var img = (p && p.cf) ? FilterCache.src(bmp, p.cf.sat) : bmp.src();
    if (p && !p.filterBmp) ctx.imageSmoothingEnabled = false;
    if (p && p.shadow) this._paint(p, true);
    try {
      if (typeof a === 'number') ctx.drawImage(img, a, b);
      else if (a) ctx.drawImage(img, a.left, a.top, a.width(), a.height(), b.left, b.top, b.width(), b.height());
      else ctx.drawImage(img, b.left, b.top, b.width(), b.height());
    } catch (e) {}
    if (p && p.shadow) this._unpaint(p);
    if (p && !p.filterBmp) ctx.imageSmoothingEnabled = true;
    ctx.globalAlpha = 1;
  }
  drawText(s, x, y, p) {
    if (!s) return;
    var ctx = this.ctx, a = p.color >>> 24;
    if (a === 0) return;
    var font = p.font();
    if (TEXT_SPRITES && !this.bmp) { this._textSprite(s, x, y, p, font, a); return; }
    if (!p.ls || NATIVE_LS) {
      ctx.font = font; ctx.fillStyle = css(p.color); ctx.globalAlpha = 1; ctx.textBaseline = 'alphabetic';
      if (NATIVE_LS) ctx.letterSpacing = (p.ls ? p.ls * p.size : 0) + 'px';
      var w = p.ls ? p.measureText(s) : 0;
      if (p.ls && NATIVE_LS) { ctx.textAlign = 'left'; ctx.fillText(s, x - w * (p.align === 1 ? .5 : p.align === 2 ? 1 : 0) + p.ls * p.size / 2, y); }
      else { ctx.textAlign = p.align === 1 ? 'center' : p.align === 2 ? 'right' : 'left'; ctx.fillText(s, x, y); }
      if (NATIVE_LS) ctx.letterSpacing = '0px';
      return;
    }
    this._textSprite(s, x, y, p, font, a);
  }
  _textSprite(s, x, y, p, font, a) {
    var ctx = this.ctx, sf = this.scaleFactor();
    var sc = sf <= 1 ? Math.max(0.5, Math.round(sf * 4) / 4) : Math.ceil(sf * 4) / 4;
    var e = TextCache.get(font, s, p.ls || 0, p.size, p.color & 0xFFFFFF, sc);
    var x0 = x - e.W * (p.align === 1 ? .5 : p.align === 2 ? 1 : 0) - e.pad, y0 = y - e.asc, m = this.m;
    if (m[1] === 0 && m[2] === 0 && Math.abs(m[0] - sc) < 1e-6 && Math.abs(m[3] - sc) < 1e-6) { // 1:1 with the screen: land on whole pixels
      x0 = (Math.round(m[0] * x0 + m[4]) - m[4]) / m[0]; y0 = (Math.round(m[3] * y0 + m[5]) - m[5]) / m[3];
    }
    ctx.globalAlpha = a / 255;
    ctx.drawImage(e.cv, x0, y0, e.cv.width / sc, e.cv.height / sc);
    ctx.globalAlpha = 1;
  }
}
/** offscreen (Bitmap-backed) canvases mark their bitmap changed on every draw; the screen canvas skips this */
var _DRAWS = ['drawPaint', 'drawRect', 'drawRoundRect', 'drawCircle', 'drawOval', 'drawArc', 'drawLine', 'drawPath', 'drawColor', 'drawBitmap', 'drawText'];
function _trackDraws(cv) {
  _DRAWS.forEach(function (n) {
    var f = Canvas.prototype[n];
    cv[n] = function () { this.bmp.ver = (this.bmp.ver || 0) + 1; return f.apply(this, arguments); };
  });
}
function invAffine(M) { // M = 3x3 affine row-major -> inverse as [a b c d e f] in row-major 2x3
  var a = M[0], b = M[1], c = M[2], d = M[3], e = M[4], f = M[5], det = a * e - b * d;
  if (Math.abs(det) < 1e-12) return [1, 0, 0, 0, 1, 0];
  return [e / det, -b / det, (b * f - c * e) / det, -d / det, a / det, (c * d - a * f) / det];
}

// ---------------------------------------------------------------- spring physics (identical to Support.java)
class Spring {
  constructor(init, k, c, eps) { this.x = this.target = init; this.v = 0; this.k = k; this.c = c; this.eps = eps; }
  set(t) { this.target = t; }
  snap(t) { this.x = this.target = t; this.v = 0; }
  step(dt) {
    if (this.x === this.target && this.v === 0) return false;
    var n = Math.max(1, Math.ceil(dt / 0.006)), h = dt / n;
    for (var i = 0; i < n; i++) { var a = this.k * (this.target - this.x) - this.c * this.v; this.v += a * h; this.x += this.v * h; }
    if (Math.abs(this.target - this.x) < this.eps && Math.abs(this.v) < this.eps * 8) { this.x = this.target; this.v = 0; return false; }
    return true;
  }
}

class Item {
  constructor() {
    this.kind = 0; this.id = ''; this.label = ''; this.sub = ''; this.pkg = ''; this.url = null; this.tv = true; this.anim = false;
    this.banner = null; this.icon = null; this.blur = null; this.big = null; this.radBlur = null; this.wiiCard = null;
    this.shader = null; this.bigSh = null; this.inState = -1; this.cat = -1; this.accent = 0xFF6366F1; this.sys = false; this.passthrough = false;
    this.inputId = null; this.cn = null; this.iconSh = null;
  }
}

// ---------------------------------------------------------------- date formatting (SimpleDateFormat subset)
var DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'], MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
function fmtDate(pat, d) {
  var out = '', i = 0;
  function p2(n) { return n < 10 ? '0' + n : '' + n; }
  while (i < pat.length) {
    var ch = pat.charAt(i), j = i; while (j < pat.length && pat.charAt(j) === ch) j++;
    var n = j - i;
    switch (ch) {
      case 'H': out += n > 1 ? p2(d.getHours()) : d.getHours(); break;
      case 'h': var h = d.getHours() % 12; if (h === 0) h = 12; out += n > 1 ? p2(h) : h; break;
      case 'm': out += p2(d.getMinutes()); break;
      case 's': out += p2(d.getSeconds()); break;
      case 'a': out += d.getHours() < 12 ? 'AM' : 'PM'; break;
      case 'E': out += DAYS[d.getDay()]; break;
      case 'd': out += n > 1 ? p2(d.getDate()) : d.getDate(); break;
      case 'M': out += n >= 3 ? MONTHS[d.getMonth()] : (n > 1 ? p2(d.getMonth() + 1) : (d.getMonth() + 1)); break;
      default: out += pat.substring(i, j);
    }
    i = j;
  }
  return out;
}
function uptime() { return (window.performance && performance.now) ? performance.now() : Date.now(); }
function clampi(v, lo, hi) { return v < lo ? lo : v > hi ? hi : v; }
