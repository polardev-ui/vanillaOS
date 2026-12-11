/* vanillaOS for Samsung Tizen — Java + Android runtime the generated code (js/gen/*.js) runs on.
 * Java collections/strings map onto JS types; Android services map onto Tizen web APIs or safe stand-ins. */
'use strict';

// ------------------------------------------------------------------------------------------ helpers
function _def(proto, name, fn) { Object.defineProperty(proto, name, { value: fn, writable: true, configurable: true, enumerable: false }); }
var $i = function (v) { return v | 0; };
var $idiv = function (a, b) { return Math.trunc(a / b); };
var $s16 = function (v) { return (v << 16) >> 16; };
var $b8 = function (v) { return (v << 24) >> 24; };
var $c16 = function (v) { return typeof v === 'string' ? v : String.fromCharCode(v & 0xFFFF); };
var $JBoolean = { [Symbol.hasInstance]: function (x) { return typeof x === 'boolean'; } };
var $JNumber = { [Symbol.hasInstance]: function (x) { return typeof x === 'number'; } };
var $JInteger = $JNumber, $JLong = $JNumber, $JFloat = $JNumber, $JDouble = $JNumber;
var $JString = { [Symbol.hasInstance]: function (x) { return typeof x === 'string'; } };

function jarr(n, kind) {
  n = Math.max(0, n | 0);
  switch (kind) {
    case 'F': return new Float64Array(n);
    case 'I': return new Int32Array(n);
    case 'S': return new Int16Array(n);
    case 'B': return new Int8Array(n);
    case 'Z': return new Array(n).fill(false);
    case 'C': return new Array(n).fill('\0');
    default: return new Array(n).fill(null);
  }
}
function jarrN(dims, kind) {
  if (dims.length === 1) return jarr(dims[0], kind);
  var out = new Array(dims[0]);
  for (var i = 0; i < dims[0]; i++) out[i] = jarrN(dims.slice(1), kind);
  return out;
}
function jlist(src) {
  if (src == null || typeof src === 'number') return [];
  if (src instanceof Map) return Array.from(src.values());
  return Array.from(src);
}

// ------------------------------------------------------------------------------------------ java.lang
_def(Object.prototype, 'equals', function (o) { return this === o; });
_def(Object.prototype, 'hashCode', function () { if (!this.$hash) _def(this, '$hash', (Math.random() * 0x7FFFFFFF) | 0); return this.$hash; });
_def(String.prototype, 'equals', function (o) { return o != null && String(this) === String(o); });
_def(Number.prototype, 'equals', function (o) { return Number(this) === o; });
_def(Boolean.prototype, 'equals', function (o) { return Boolean(this) === o; });
_def(String.prototype, 'equalsIgnoreCase', function (o) { return o != null && this.toLowerCase() === String(o).toLowerCase(); });
_def(String.prototype, 'isEmpty', function () { return this.length === 0; });
_def(String.prototype, 'contains', function (s) { return this.indexOf(String(s)) >= 0; });
_def(String.prototype, 'compareTo', function (o) { var a = String(this); return a < o ? -1 : a > o ? 1 : 0; });
_def(String.prototype, 'compareToIgnoreCase', function (o) { var a = this.toLowerCase(), b = String(o).toLowerCase(); return a < b ? -1 : a > b ? 1 : 0; });
_def(String.prototype, 'hashCode', function () { var h = 0; for (var i = 0; i < this.length; i++) h = (Math.imul(31, h) + this.charCodeAt(i)) | 0; return h; });
_def(String.prototype, 'toCharArray', function () { return this.split(''); });
_def(String.prototype, 'jgetBytes', function () { return Array.from(unescape(encodeURIComponent(this))).map(function (c) { return c.charCodeAt(0); }); });
_def(String.prototype, 'jsplit', function (re) {
  var parts = String(this).split(re.length === 1 && '.$|()[{^?*+\\'.indexOf(re) < 0 ? re : new RegExp(re));
  while (parts.length > 1 && parts[parts.length - 1] === '') parts.pop();
  if (parts.length === 1 && parts[0] === '' && this.length > 0) return [];
  return parts;
});
_def(String.prototype, 'jreplace', function (a, b) { return String(this).split(String(a)).join(String(b)); });
_def(String.prototype, 'jreplaceAll', function (re, b) { return String(this).replace(new RegExp(re, 'g'), String(b).replace(/\$(\d)/g, '$$$1')); });
_def(String.prototype, 'jmatches', function (re) { return new RegExp('^(?:' + re + ')$').test(this); });
_def(String.prototype, 'strip', String.prototype.trim);

_def(Function.prototype, 'run', function () { return this.apply(null, arguments); });
_def(Function.prototype, 'get', function () { return this.apply(null, arguments); });
_def(Function.prototype, 'accept', function () { return this.apply(null, arguments); });
_def(Function.prototype, 'compare', function (a, b) { return this(a, b); });

// java.util.List on arrays
_def(Array.prototype, 'add', function (a, b) { if (arguments.length === 2) { this.splice(a, 0, b); return; } this.push(a); return true; });
_def(Array.prototype, 'get', function (i) { if (i < 0 || i >= this.length) throw new RangeError('index ' + i + ' / ' + this.length); return this[i]; });
_def(Array.prototype, 'set', function (i, v) { var o = this[i]; this[i] = v; return o; });
_def(Array.prototype, 'size', function () { return this.length; });
_def(Array.prototype, 'isEmpty', function () { return this.length === 0; });
_def(Array.prototype, 'contains', function (x) { return this.indexOf(x) >= 0; });
_def(Array.prototype, 'clear', function () { this.length = 0; });
_def(Array.prototype, 'addAll', function (a, b) {
  var src = arguments.length === 2 ? b : a, items = src instanceof Map ? Array.from(src.values()) : Array.from(src);
  if (arguments.length === 2) this.splice.apply(this, [a, 0].concat(items)); else for (var i = 0; i < items.length; i++) this.push(items[i]);
  return items.length > 0;
});
_def(Array.prototype, 'remove', function (x) {
  if (typeof x === 'number' && (this.length === 0 || typeof this[0] !== 'number')) { return this.splice(x, 1)[0]; }
  var i = this.indexOf(x); if (i < 0) return false; this.splice(i, 1); return true;
});
_def(Array.prototype, 'removeIf', function (f) { var n = this.length; for (var i = this.length - 1; i >= 0; i--) if (f(this[i])) this.splice(i, 1); return n !== this.length; });
_def(Array.prototype, 'subList', function (a, b) { return this.slice(a, b); });
_def(Array.prototype, 'toArray', function () { return this.slice(); });
_def(Array.prototype, 'stream', function () { return this; });
[Float64Array, Int32Array, Int16Array, Int8Array, Float32Array].forEach(function (T) {
  _def(T.prototype, 'clone', function () { return this.slice(); });
});
_def(Array.prototype, 'clone', function () { return this.slice(); });

class JMap extends Map {
  constructor(src) { super(src instanceof Map ? src : undefined); }
  put(k, v) { var o = super.get(k); super.set(k, v); return o === undefined ? null : o; }
  get(k) { var v = super.get(k); return v === undefined ? null : v; }
  getOrDefault(k, d) { return super.has(k) ? super.get(k) : d; }
  containsKey(k) { return super.has(k); }
  remove(k) { var v = super.get(k); super.delete(k); return v === undefined ? null : v; }
  size() { return super.size; }
  isEmpty() { return super.size === 0; }
  keySet() { return Array.from(super.keys()); }
  values() { return Array.from(super.values()); }
  entrySet() { return Array.from(super.entries()).map(function (e) { return { getKey: function () { return e[0]; }, getValue: function () { return e[1]; } }; }); }
  putIfAbsent(k, v) { if (!super.has(k)) super.set(k, v); return super.get(k); }
  computeIfAbsent(k, f) { if (!super.has(k)) super.set(k, f(k)); return super.get(k); }
}
class JSet extends Set {
  constructor(src) { super(src ? Array.from(src) : undefined); }
  add(x) { if (super.has(x)) return false; super.add(x); return true; }
  contains(x) { return super.has(x); }
  remove(x) { return super.delete(x); }
  size() { return super.size; }
  isEmpty() { return super.size === 0; }
  addAll(c) { var ch = false; for (var x of c) ch = this.add(x) || ch; return ch; }
}

Math.toRadians = function (d) { return d * Math.PI / 180; };
Math.toDegrees = function (r) { return r * 180 / Math.PI; };
Math.signum = function (x) { return x > 0 ? 1 : x < 0 ? -1 : x; };
Math.floorMod = function (a, b) { return ((a % b) + b) % b; };
Math.floorDiv = function (a, b) { return Math.floor(a / b); };

var Integer = {
  MAX_VALUE: 2147483647, MIN_VALUE: -2147483648,
  parseInt: function (s) { var v = parseInt(s, 10); if (isNaN(v)) throw new Error('NumberFormatException: ' + s); return v; },
  valueOf: function (v) { return typeof v === 'string' ? Integer.parseInt(v) : v; },
  toString: function (v) { return String(v); },
  toHexString: function (v) { return (v >>> 0).toString(16); },
  compare: function (a, b) { return a < b ? -1 : a > b ? 1 : 0; },
  signum: function (v) { return v > 0 ? 1 : v < 0 ? -1 : 0; }
};
var Long = { MAX_VALUE: Number.MAX_SAFE_INTEGER, MIN_VALUE: -Number.MAX_SAFE_INTEGER, compare: Integer.compare, parseLong: Integer.parseInt, valueOf: Integer.valueOf, toString: Integer.toString };
var Float = { MAX_VALUE: 3.4028235e38, MIN_VALUE: 1.4e-45, NaN: NaN, compare: Integer.compare, isNaN: isNaN, parseFloat: function (s) { return parseFloat(s); }, valueOf: function (v) { return +v; } };
var Double = Float;
var JBoolean = { parseBoolean: function (s) { return String(s).toLowerCase() === 'true'; } };
var Character = {
  isLetterOrDigit: function (c) { return /[A-Za-z0-9]/.test(c); }, isDigit: function (c) { return /[0-9]/.test(c); },
  isLetter: function (c) { return /[A-Za-z]/.test(c); }, isWhitespace: function (c) { return /\s/.test(c); },
  toUpperCase: function (c) { return String(c).toUpperCase(); }, toLowerCase: function (c) { return String(c).toLowerCase(); }
};
String.valueOf = function (x) { return x == null ? 'null' : String(x); };
String.join = function (sep, list) { return Array.from(list).join(sep); };
String.format = function () {
  var args = Array.prototype.slice.call(arguments), fmt = args.shift();
  if (typeof fmt !== 'string') fmt = args.shift();
  var i = 0;
  return fmt.replace(/%([-0,+ ]*)(\d+)?(?:\.(\d+))?([dfsxX%n])/g, function (m, flags, width, prec, conv) {
    if (conv === '%') return '%';
    if (conv === 'n') return '\n';
    var v = args[i++], s;
    if (conv === 'd') { s = String(Math.trunc(v)); if (flags.indexOf(',') >= 0) s = s.replace(/\B(?=(\d{3})+(?!\d))/g, ','); }
    else if (conv === 'f') s = Number(v).toFixed(prec == null ? 6 : +prec);
    else if (conv === 'x' || conv === 'X') { s = (v >>> 0).toString(16); if (conv === 'X') s = s.toUpperCase(); }
    else s = String(v);
    if (width) { var pad = flags.indexOf('0') >= 0 ? '0' : ' '; while (s.length < +width) s = flags.indexOf('-') >= 0 ? s + ' ' : pad + s; }
    return s;
  });
};
var TextUtils = { join: function (sep, list) { return Array.from(list).join(sep); }, isEmpty: function (s) { return s == null || s.length === 0; } };
var Objects = { equals: function (a, b) { return a === b || (a != null && a.equals(b)); }, hash: function () { var h = 1; for (var i = 0; i < arguments.length; i++) h = (31 * h + (arguments[i] == null ? 0 : (typeof arguments[i] === 'string' ? arguments[i].hashCode() : (+arguments[i] | 0)))) | 0; return h; } };
var Collections = {
  sort: function (l, c) { l.sort(c ? function (a, b) { return c(a, b); } : undefined); },
  reverse: function (l) { l.reverse(); }, swap: function (l, i, j) { var t = l[i]; l[i] = l[j]; l[j] = t; },
  shuffle: function (l) { for (var i = l.length - 1; i > 0; i--) { var j = Math.floor(Math.random() * (i + 1)); var t = l[i]; l[i] = l[j]; l[j] = t; } },
  emptyList: function () { return []; }, unmodifiableList: function (l) { return l; }, addAll: function (l) { for (var i = 1; i < arguments.length; i++) l.push(arguments[i]); }
};
var Arrays = {
  asList: function () { return arguments.length === 1 && Array.isArray(arguments[0]) ? arguments[0].slice() : Array.prototype.slice.call(arguments); },
  fill: function (a, v) { a.fill(v); }, copyOf: function (a, n) { var b = new a.constructor(n); for (var i = 0; i < Math.min(n, a.length); i++) b[i] = a[i]; return b; },
  sort: function (a, c) { a.sort(c || function (x, y) { return x < y ? -1 : x > y ? 1 : 0; }); }, equals: function (a, b) { if (a.length !== b.length) return false; for (var i = 0; i < a.length; i++) if (a[i] !== b[i]) return false; return true; }
};
var _t0 = (window.performance && performance.now) ? performance.now() : Date.now();
var System = {
  currentTimeMillis: function () { return Date.now(); },
  nanoTime: function () { return Math.round(uptime() * 1e6); },
  arraycopy: function (s, sp, d, dp, n) { if (s === d && sp < dp) { for (var i = n - 1; i >= 0; i--) d[dp + i] = s[sp + i]; } else for (var j = 0; j < n; j++) d[dp + j] = s[sp + j]; },
  getProperty: function () { return null; }
};
var SystemClock = { uptimeMillis: function () { return Math.floor(uptime()); }, elapsedRealtime: function () { return Math.floor(uptime()); } };
var Log = { d: function () {}, i: function () {}, w: function (t, m) { console.warn(t, m); }, e: function (t, m) { console.error(t, m); } };

class Thread {
  constructor(r) { this.r = r; }
  start() { var r = this.r; setTimeout(function () { try { r.run ? r.run() : r(); } catch (e) { console.error(e); } }, 0); }
  static sleep() {}
}
var Looper = { getMainLooper: function () { return null; } };
class Handler {
  constructor() { this.t = new Map(); }
  post(r) { return this.postDelayed(r, 0); }
  postDelayed(r, ms) {
    var self = this, list = this.t.get(r) || [];
    var id = setTimeout(function () {
      var l = self.t.get(r); if (l) { var k = l.indexOf(id); if (k >= 0) l.splice(k, 1); }
      try { typeof r === 'function' ? r() : r.run(); } catch (e) { console.error(e); }
      if (window.VanillaHost) VanillaHost.wake();
    }, Math.max(0, ms));
    list.push(id); this.t.set(r, list); return true;
  }
  removeCallbacks(r) { var l = this.t.get(r); if (l) { l.forEach(clearTimeout); this.t.delete(r); } }
}

/** java.util.Random (deterministic when seeded; mulberry32 core) */
class Random {
  constructor(seed) { this.s = (seed === undefined ? (Math.random() * 4294967296) : seed) >>> 0; }
  _n() { var t = (this.s += 0x6D2B79F5) >>> 0; t = Math.imul(t ^ (t >>> 15), t | 1); t ^= t + Math.imul(t ^ (t >>> 7), t | 61); return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }
  nextFloat() { return this._n(); }
  nextDouble() { return this._n(); }
  nextInt(n) { return n === undefined ? ((this._n() * 4294967296) | 0) : Math.floor(this._n() * n); }
  nextBoolean() { return this._n() < 0.5; }
  nextGaussian() { var u = 1 - this._n(), v = this._n(); return Math.sqrt(-2 * Math.log(u)) * Math.cos(2 * Math.PI * v); }
}
class StringBuilder {
  constructor(s) { this.s = typeof s === 'string' ? s : ''; }
  append(x) { this.s += (x == null ? 'null' : String(x)); return this; }
  insert(i, x) { this.s = this.s.slice(0, i) + String(x) + this.s.slice(i); return this; }
  setLength(n) { this.s = this.s.slice(0, n); }
  get length() { return this.s.length; }
  charAt(i) { return this.s.charAt(i); }
  deleteCharAt(i) { this.s = this.s.slice(0, i) + this.s.slice(i + 1); return this; }
  reverse() { this.s = this.s.split('').reverse().join(''); return this; }
  toString() { return this.s; }
}
var Locale = { US: 'en-US', ROOT: '', ENGLISH: 'en', getDefault: function () { return 'en-US'; } };
class SimpleDateFormat {
  constructor(p) { this.p = p; }
  format(d) { return fmtDate(this.p, typeof d === 'number' ? new Date(d) : d); }
}
var Calendar = { getInstance: function () { var d = new Date(); return { get: function (f) { return [d.getFullYear(), d.getMonth(), d.getDate(), d.getHours(), d.getMinutes(), d.getDay() + 1][f]; } }; }, YEAR: 0, MONTH: 1, DAY_OF_MONTH: 2, HOUR_OF_DAY: 3, MINUTE: 4, DAY_OF_WEEK: 5 };

// ------------------------------------------------------------------------------------------ android.graphics extras
Paint.ANTI_ALIAS_FLAG = 1; Paint.FILTER_BITMAP_FLAG = 2; Paint.DITHER_FLAG = 4; Paint.SUBPIXEL_TEXT_FLAG = 128;
Paint.Style = { FILL: FILL, STROKE: STROKE, FILL_AND_STROKE: FILL };
Paint.Cap = { ROUND: 'round', BUTT: 'butt', SQUARE: 'square' };
Paint.Join = { ROUND: 'round', MITER: 'miter', BEVEL: 'bevel' };
Paint.Align = { LEFT: 0, CENTER: 1, RIGHT: 2 };
var Shader = { TileMode: { CLAMP: CLAMP, REPEAT: REPEAT, MIRROR: REPEAT } };
Path.Direction = { CW: 0, CCW: 1 };
Path.Op = { DIFFERENCE: 0, INTERSECT: 1, UNION: 2, XOR: 3, REVERSE_DIFFERENCE: 4 };
Bitmap.Config = { ARGB_8888: 0, RGB_565: 1, ALPHA_8: 2 };
var PorterDuff = { Mode: { CLEAR: 0, SRC: 1, SRC_OVER: 2 } };
Typeface.DEFAULT = Typeface.REGULAR; Typeface.NORMAL = 0; Typeface.BOLD_STYLE = 1; Typeface.SANS_SERIF = Typeface.REGULAR;
Typeface.create = function (fam, w, italic) {
  if (typeof w === 'number' && typeof italic === 'boolean') return new Typeface(w);
  var name = typeof fam === 'string' ? fam : '';
  if (name.indexOf('mono') >= 0) return Typeface.MONOSPACE;
  if (w === 1 || w === Typeface.BOLD) return Typeface.BOLD;
  if (name.indexOf('medium') >= 0) return Typeface.MEDIUM;
  if (name.indexOf('light') >= 0) return Typeface.LIGHT;
  return Typeface.REGULAR;
};
class ColorMatrix { constructor() { this.sat = 1; } setSaturation(s) { this.sat = s; } reset() { this.sat = 1; } }
class ColorMatrixColorFilter extends ColorFilter { constructor(cm) { super(cm.sat); } }
class Rect extends RectF {}
var Color = {
  TRANSPARENT: 0, BLACK: 0xFF000000 | 0, WHITE: -1,
  argb: function (a, r, g, b) { return ((a & 255) << 24) | ((r & 255) << 16) | ((g & 255) << 8) | (b & 255); },
  rgb: function (r, g, b) { return (0xFF << 24) | ((r & 255) << 16) | ((g & 255) << 8) | (b & 255); },
  alpha: function (c) { return c >>> 24; }, red: function (c) { return (c >> 16) & 255; }, green: function (c) { return (c >> 8) & 255; }, blue: function (c) { return c & 255; },
  colorToHSV: function (c, out) {
    var r = ((c >> 16) & 255) / 255, g = ((c >> 8) & 255) / 255, b = (c & 255) / 255, mx = Math.max(r, g, b), mn = Math.min(r, g, b), d = mx - mn, h = 0;
    if (d > 0) { if (mx === r) h = ((g - b) / d) % 6; else if (mx === g) h = (b - r) / d + 2; else h = (r - g) / d + 4; h *= 60; if (h < 0) h += 360; }
    out[0] = h; out[1] = mx === 0 ? 0 : d / mx; out[2] = mx;
  },
  HSVToColor: function (a, hsv) {
    if (hsv === undefined) { hsv = a; a = 255; }
    var h = hsv[0], s = hsv[1], v = hsv[2], c = v * s, x = c * (1 - Math.abs((h / 60) % 2 - 1)), m = v - c, r = 0, g = 0, b = 0;
    if (h < 60) { r = c; g = x; } else if (h < 120) { r = x; g = c; } else if (h < 180) { g = c; b = x; } else if (h < 240) { g = x; b = c; } else if (h < 300) { r = x; b = c; } else { r = c; b = x; }
    return Color.argb(a, Math.round((r + m) * 255), Math.round((g + m) * 255), Math.round((b + m) * 255));
  },
  parseColor: function (s) { s = s.replace('#', ''); if (s.length === 6) s = 'FF' + s; return parseInt(s, 16) | 0; }
};

// Bitmap pixel access (ARGB ints, like Android)
Bitmap.createBitmap = function (a, b, c, d) {
  if (a instanceof Bitmap) { // createBitmap(src) copy
    var cp = new Bitmap(a.width, a.height); cp.ctx().drawImage(a.src(), 0, 0); return cp;
  }
  if (a && typeof a.length === 'number' && typeof a !== 'string') { // createBitmap(int[] colors, w, h, cfg)
    var bm = new Bitmap(b, c); bm.setPixels(a, 0, b, 0, 0, b, c); return bm;
  }
  return new Bitmap(a, b);
};
Bitmap.createScaledBitmap = function (src, w, h) {
  var b = new Bitmap(w, h), x = b.ctx(); x.imageSmoothingEnabled = true; if (src.ready) x.drawImage(src.src(), 0, 0, w, h); return b;
};
Bitmap.prototype.copy = function () { return Bitmap.createBitmap(this); };
Bitmap.prototype.recycle = function () {};
Bitmap.prototype.isRecycled = function () { return false; };
Bitmap.prototype.eraseColor = function (c) { var x = this.ctx(); x.clearRect(0, 0, this.width, this.height); if (c) { x.fillStyle = css(c); x.fillRect(0, 0, this.width, this.height); } };
Bitmap.prototype._writable = function () {
  if (this.el instanceof HTMLCanvasElement) return this;
  var cv = _newCanvas(this.width, this.height); cv.getContext('2d').drawImage(this.el, 0, 0); this.el = cv; return this;
};
Bitmap.prototype.getPixels = function (out, off, stride, x, y, w, h) {
  this._writable();
  var d;
  try { d = this.ctx().getImageData(x, y, w, h).data; } catch (e) { return; } // tainted (cross-origin icon)
  for (var j = 0; j < h; j++) for (var i = 0; i < w; i++) {
    var k = (j * w + i) * 4;
    out[off + j * stride + i] = (d[k + 3] << 24) | (d[k] << 16) | (d[k + 1] << 8) | d[k + 2];
  }
};
Bitmap.prototype.setPixels = function (src, off, stride, x, y, w, h) {
  this._writable();
  var im = this.ctx().createImageData(w, h), d = im.data;
  for (var j = 0; j < h; j++) for (var i = 0; i < w; i++) {
    var p = src[off + j * stride + i], k = (j * w + i) * 4;
    d[k] = (p >> 16) & 255; d[k + 1] = (p >> 8) & 255; d[k + 2] = p & 255; d[k + 3] = (p >>> 24) & 255;
  }
  this.ctx().putImageData(im, x, y);
};
Bitmap.prototype.getPixel = function (x, y) {
  if (!this._px) { this._px = new Int32Array(this.width * this.height); this.getPixels(this._px, 0, this.width, 0, 0, this.width, this.height); }
  return this._px[y * this.width + x];
};
var BitmapFactory = {
  Options: function () { this.inScaled = true; },
  decodeResource: function (res, id) { return Bitmap.fromUrl(id, function () { if (window.VanillaHost) VanillaHost.wake(); }); }
};
var _bmpCache = new Map();
function assetBitmap(url) { var b = _bmpCache.get(url); if (!b) { b = Bitmap.fromUrl(url, function () { if (window.VanillaHost) VanillaHost.wake(); }); _bmpCache.set(url, b); } return b; }

/** android.graphics.Movie for the animated compassplate GIF: Chromium draws the live frame of an <img> GIF. */
class Movie {
  constructor(url) { this.img = new Image(); this.img.src = url; }
  static decodeStream(url) { return new Movie(url); }
  width() { return this.img.naturalWidth || 160; }
  height() { return this.img.naturalHeight || 160; }
  duration() { return 1450; }
  setTime() {}
  draw(canvas, x, y) {
    if (!this.img.complete) return;
    var b = canvas.bmp;
    if (b) b.ver = (b.ver || 0) + 1;
    // A frame-sized bitmap just points at the playing GIF: copying every frame into a canvas made the TV redraw
    // and re-upload it each frame. Drawing the <img> shows the same current frame.
    if (b && x === 0 && y === 0 && b.width === this.img.naturalWidth && b.height === this.img.naturalHeight) { b.el = this.img; return; }
    canvas.ctx.drawImage(this.img, x, y);
  }
}

class PathMeasure {
  constructor() { this.pts = []; this.len = 0; }
  setPath(path) {
    this.pts = path.points(); this.len = 0;
    for (var i = 1; i < this.pts.length; i++) if (!this.pts[i][2]) this.len += Math.hypot(this.pts[i][0] - this.pts[i - 1][0], this.pts[i][1] - this.pts[i - 1][1]);
  }
  getLength() { return this.len; }
  getSegment(a, b, dst, startWithMove) {
    var pts = this.pts, acc = 0, started = false;
    for (var k = 1; k < pts.length; k++) {
      if (pts[k][2]) continue;
      var x0 = pts[k - 1][0], y0 = pts[k - 1][1], x1 = pts[k][0], y1 = pts[k][1], d = Math.hypot(x1 - x0, y1 - y0);
      if (acc + d >= a && acc <= b && d > 0) {
        var t0 = Math.max(0, (a - acc) / d), t1 = Math.min(1, (b - acc) / d);
        if (!started) { dst.moveTo(x0 + (x1 - x0) * t0, y0 + (y1 - y0) * t0); started = true; }
        dst.lineTo(x0 + (x1 - x0) * t1, y0 + (y1 - y0) * t1);
      }
      acc += d;
      if (acc > b) break;
    }
    return started;
  }
}

// ------------------------------------------------------------------------------------------ android.view.KeyEvent
var KeyEvent = {
  KEYCODE_DPAD_UP: 19, KEYCODE_DPAD_DOWN: 20, KEYCODE_DPAD_LEFT: 21, KEYCODE_DPAD_RIGHT: 22, KEYCODE_DPAD_CENTER: 23,
  KEYCODE_ENTER: 66, KEYCODE_NUMPAD_ENTER: 160, KEYCODE_BUTTON_A: 96, KEYCODE_BUTTON_B: 97, KEYCODE_BACK: 4, KEYCODE_ESCAPE: 111,
  KEYCODE_MENU: 82, KEYCODE_HOME: 3, KEYCODE_SEARCH: 84, KEYCODE_SETTINGS: 176, KEYCODE_DEL: 67, KEYCODE_SPACE: 62,
  KEYCODE_MEDIA_PLAY_PAUSE: 85, KEYCODE_MEDIA_REWIND: 89, KEYCODE_MEDIA_FAST_FORWARD: 90, KEYCODE_VOLUME_UP: 24, KEYCODE_VOLUME_DOWN: 25,
  KEYCODE_VOLUME_MUTE: 164, KEYCODE_CHANNEL_UP: 166, KEYCODE_CHANNEL_DOWN: 167, KEYCODE_INFO: 165, KEYCODE_GUIDE: 172,
  KEYCODE_PROG_RED: 183, KEYCODE_PROG_GREEN: 184, KEYCODE_PROG_YELLOW: 185, KEYCODE_PROG_BLUE: 186, KEYCODE_TV_INPUT: 178, ACTION_DOWN: 0
};
for (var _d = 0; _d <= 9; _d++) KeyEvent['KEYCODE_' + _d] = 7 + _d;

// ------------------------------------------------------------------------------------------ android.content / os
var Build = { VERSION: { SDK_INT: 30, RELEASE: 'Tizen' }, MODEL: 'Samsung Smart TV', MANUFACTURER: 'Samsung', DISPLAY: 'Tizen', DEVICE: 'tizen' };
var _store = (function () { try { localStorage.setItem('__t', '1'); localStorage.removeItem('__t'); return localStorage; } catch (e) { var m = {}; return { getItem: function (k) { return k in m ? m[k] : null; }, setItem: function (k, v) { m[k] = String(v); }, removeItem: function (k) { delete m[k]; }, key: function (i) { return Object.keys(m)[i]; }, get length() { return Object.keys(m).length; } }; } })();
class SharedPreferences {
  constructor(ns) { this.ns = ns + ':'; }
  _get(k) { var v = _store.getItem(this.ns + k); if (v == null) return undefined; try { return JSON.parse(v); } catch (e) { return undefined; } }
  getBoolean(k, d) { var v = this._get(k); return typeof v === 'boolean' ? v : d; }
  getString(k, d) { var v = this._get(k); return typeof v === 'string' ? v : d; }
  getInt(k, d) { var v = this._get(k); return typeof v === 'number' ? v : d; }
  getLong(k, d) { return this.getInt(k, d); }
  getFloat(k, d) { return this.getInt(k, d); }
  contains(k) { return _store.getItem(this.ns + k) != null; }
  getAll() { var m = new JMap(); for (var i = 0; i < _store.length; i++) { var k = _store.key(i); if (k && k.indexOf(this.ns) === 0) m.put(k.slice(this.ns.length), this._get(k.slice(this.ns.length))); } return m; }
  edit() {
    var self = this, ops = [];
    var ed = {
      putBoolean: function (k, v) { ops.push([k, v]); return ed; }, putString: function (k, v) { ops.push([k, v]); return ed; },
      putInt: function (k, v) { ops.push([k, v]); return ed; }, putLong: function (k, v) { ops.push([k, v]); return ed; }, putFloat: function (k, v) { ops.push([k, v]); return ed; },
      remove: function (k) { ops.push([k, undefined]); return ed; }, clear: function () { ops.push([null]); return ed; },
      apply: function () { ed.commit(); },
      commit: function () { ops.forEach(function (o) { if (o[0] === null) return; if (o[1] === undefined || o[1] === null) _store.removeItem(self.ns + o[0]); else _store.setItem(self.ns + o[0], JSON.stringify(o[1])); }); ops = []; return true; }
    };
    return ed;
  }
}
var _prefs = {};
class Intent {
  constructor(a, b) { this.extras = {}; this.action = typeof a === 'string' ? a : null; this.cls = b || null; this.data = null; this.pkg = null; }
  putExtra(k, v) { this.extras[k] = v; return this; }
  getStringExtra(k) { return this.extras[k] == null ? null : String(this.extras[k]); }
  addCategory() { return this; } addFlags() { return this; } setFlags() { return this; } setComponent() { return this; }
  setPackage(p) { this.pkg = p; return this; } setData(d) { this.data = d; return this; } getAction() { return this.action; }
}
Object.assign(Intent, { ACTION_MAIN: 'android.intent.action.MAIN', ACTION_VIEW: 'android.intent.action.VIEW', ACTION_DELETE: 'android.intent.action.DELETE', CATEGORY_LAUNCHER: 'L', CATEGORY_LEANBACK_LAUNCHER: 'LL', CATEGORY_HOME: 'H', FLAG_ACTIVITY_NEW_TASK: 0, FLAG_ACTIVITY_RESET_TASK_IF_NEEDED: 0 });
class IntentFilter { addAction() {} addDataScheme() {} }
var Uri = { parse: function (s) { return { s: s, toString: function () { return s; } }; }, fromParts: function (a, b) { return Uri.parse(a + ':' + b); } };
var _settingsStore = new SharedPreferences('settings');
var Settings = {
  ACTION_SETTINGS: 'settings', ACTION_WIFI_SETTINGS: 'wifi', ACTION_DISPLAY_SETTINGS: 'display', ACTION_SOUND_SETTINGS: 'sound', ACTION_BLUETOOTH_SETTINGS: 'bt',
  ACTION_MANAGE_APPLICATIONS_SETTINGS: 'apps', ACTION_APPLICATION_DEVELOPMENT_SETTINGS: 'dev', ACTION_APPLICATION_DETAILS_SETTINGS: 'appdetails'
};
['Secure', 'Global', 'System'].forEach(function (ns) {
  Settings[ns] = {
    ENABLED_ACCESSIBILITY_SERVICES: 'enabled_accessibility_services', SCREEN_OFF_TIMEOUT: 'screen_off_timeout',
    getString: function (r, k) { return _settingsStore.getString(ns + k, null); },
    getInt: function (r, k, d) { return _settingsStore.getInt(ns + k, d === undefined ? 0 : d); },
    putString: function (r, k, v) { _settingsStore.edit().putString(ns + k, v).apply(); return true; },
    putInt: function (r, k, v) { _settingsStore.edit().putInt(ns + k, v).apply(); return true; }
  };
});

// Tizen TV volume backs AudioManager
var AudioManager = { STREAM_MUSIC: 3, ADJUST_RAISE: 1, ADJUST_LOWER: -1, ADJUST_TOGGLE_MUTE: 101, FLAG_SHOW_UI: 1 };
var _audioMgr = {
  _ac: function () { try { return window.tizen && tizen.tvaudiocontrol; } catch (e) { return null; } },
  getStreamVolume: function () { var a = this._ac(); try { return a ? a.getVolume() : 50; } catch (e) { return 50; } },
  getStreamMaxVolume: function () { return 100; },
  isStreamMute: function () { var a = this._ac(); try { return a ? a.isMute() : false; } catch (e) { return false; } },
  adjustStreamVolume: function (s, dir) { var a = this._ac(); if (!a) return; try { if (dir === 1) a.setVolumeUp(); else if (dir === -1) a.setVolumeDown(); else if (dir === 101) a.setMute(!a.isMute()); } catch (e) {} },
  setStreamVolume: function (s, v) { var a = this._ac(); try { if (a) a.setVolume(v); } catch (e) {} }
};
var WifiManager = { SCAN_RESULTS_AVAILABLE_ACTION: 'scan', NETWORK_STATE_CHANGED_ACTION: 'net', WIFI_STATE_CHANGED_ACTION: 'wifi', calculateSignalLevel: function (rssi, n) { return Math.max(0, Math.min(n - 1, Math.round((rssi + 100) / 50 * (n - 1)))); } };
var _wifiMgr = {
  isWifiEnabled: function () { return !!(TizenInfo.wifi && TizenInfo.wifi.status === 'ON'); },
  getConnectionInfo: function () {
    var w = TizenInfo.wifi;
    return { getNetworkId: function () { return w && w.ssid ? 1 : -1; }, getSSID: function () { return w ? w.ssid : ''; }, getRssi: function () { return w ? Math.round(-100 + (w.signalStrength || 0) * 60) : -100; },
      getLinkSpeed: function () { return 0; }, getFrequency: function () { return 5000; }, getIpAddress: function () { return 0; } };
  },
  getScanResults: function () { return []; }, startScan: function () { return false; }, setWifiEnabled: function () { return false; },
  addNetwork: function () { return -1; }, disconnect: function () {}, enableNetwork: function () {}, reconnect: function () {}
};
var BluetoothAdapter = { getDefaultAdapter: function () { return null; }, ACTION_DISCOVERY_FINISHED: 'btdone' };
var BluetoothDevice = { ACTION_FOUND: 'btfound', ACTION_BOND_STATE_CHANGED: 'bond', ACTION_ACL_CONNECTED: 'acl', ACTION_ACL_DISCONNECTED: 'acld', EXTRA_DEVICE: 'dev', BOND_BONDED: 12, BOND_BONDING: 11 };
var ActivityManager = { MemoryInfo: function () { this.availMem = 0; this.totalMem = 0; } };
var HomeService = { inst: null, bypass: function () {} };
var Panel = { SETTINGS: 0, INPUTS: 1, show: function () { return false; } };
var StatFs = function () { this.getAvailableBytes = function () { return 0; }; this.getTotalBytes = function () { return 0; }; };
var Environment = { getDataDirectory: function () { return { getPath: function () { return '/'; } }; } };

/** Resource ids are asset URLs. */
var R = {
  raw: new Proxy({}, { get: function (t, k) { return 'assets/snd/' + String(k) + (String(k).indexOf('tvos') === 0 ? '.wav' : '.mp3'); } }),
  drawable: new Proxy({}, { get: function (t, k) { return 'assets/' + String(k) + '.png'; } })
};

// ------------------------------------------------------------------------------------------ audio: SoundPool + MediaPlayer
var AudioOut = {
  ctx: null, master: null,
  get: function () {
    if (!this.ctx) {
      var AC = window.AudioContext || window.webkitAudioContext;
      if (!AC) return null;
      this.ctx = new AC(); this.master = this.ctx.createGain(); this.master.connect(this.ctx.destination);
    }
    if (this.ctx.state === 'suspended') { try { this.ctx.resume(); } catch (e) {} }
    return this.ctx;
  }
};
class SoundPool {
  constructor() { this.bufs = [null]; }
  _slot() { this.bufs.push(null); return this.bufs.length - 1; }
  load(a, b) { // load(ctx, resUrl, prio) | load(path, prio)
    var url = typeof a === 'string' ? a : b, id = this._slot(), self = this, ac = AudioOut.get();
    if (!ac) return id;
    fetch(url).then(function (r) { return r.arrayBuffer(); }).then(function (ab) {
      return new Promise(function (res, rej) { ac.decodeAudioData(ab, res, rej); });
    }).then(function (buf) { self.bufs[id] = buf; }).catch(function (e) { console.warn('sound', url, e); });
    return id;
  }
  loadPcm(pcm, sr) {
    var id = this._slot(), ac = AudioOut.get();
    if (!ac) return id;
    var buf = ac.createBuffer(1, Math.max(1, pcm.length), sr), ch = buf.getChannelData(0);
    for (var i = 0; i < pcm.length; i++) ch[i] = pcm[i] / 32768;
    this.bufs[id] = buf;
    return id;
  }
  play(id, lv, rv, prio, loop, rate) {
    var ac = AudioOut.get(), buf = this.bufs[id];
    if (!ac || !buf) return 0;
    var src = ac.createBufferSource(), g = ac.createGain();
    src.buffer = buf; src.playbackRate.value = rate || 1; g.gain.value = Math.max(lv, rv);
    src.connect(g); g.connect(AudioOut.master); src.start();
    return 1;
  }
}
SoundPool.Builder = function () { var b = { setMaxStreams: function () { return b; }, setAudioAttributes: function () { return b; }, build: function () { return new SoundPool(); } }; return b; };
var AudioAttributes = { USAGE_ASSISTANCE_SONIFICATION: 0, CONTENT_TYPE_SONIFICATION: 0, Builder: function () { var b = { setUsage: function () { return b; }, setContentType: function () { return b; }, build: function () { return {}; } }; return b; } };
class MediaPlayer {
  constructor(url) {
    this.a = new Audio(); this.a.preload = 'auto'; this.a.src = url; this.vol = 1; this.done = null; this.playing = false;
    var self = this;
    this.a.addEventListener('ended', function () { self.playing = false; if (self.done) self.done(self); });
  }
  static create(ctx, url) { return new MediaPlayer(url); }
  setLooping(l) { this.a.loop = l; }
  setVolume(l, r) { this.vol = Math.max(l, r); this.a.volume = Math.max(0, Math.min(1, this.vol)); }
  start() {
    this.playing = true; var self = this;
    var p = this.a.play();
    if (p && p.catch) p.catch(function () { MediaPlayer.pending.add(self); });
  }
  pause() { this.playing = false; MediaPlayer.pending.delete(this); this.a.pause(); }
  stop() { this.pause(); try { this.a.currentTime = 0; } catch (e) {} }
  release() { this.stop(); this.a.removeAttribute('src'); try { this.a.load(); } catch (e) {} }
  isPlaying() { return this.playing; }
  seekTo(ms) { try { this.a.currentTime = ms / 1000; } catch (e) {} }
  setOnCompletionListener(f) { this.done = f; }
}
/** players blocked by the autoplay policy retry on the next key press */
MediaPlayer.pending = new Set();
MediaPlayer.retry = function () { MediaPlayer.pending.forEach(function (m) { if (m.playing) { var p = m.a.play(); if (p && p.then) p.then(function () { MediaPlayer.pending.delete(m); }).catch(function () {}); } }); };

// ------------------------------------------------------------------------------------------ Context / Activity
var CTX = {
  getApplicationContext: function () { return CTX; },
  getSharedPreferences: function (n) { return _prefs[n] || (_prefs[n] = new SharedPreferences(n)); },
  getPackageName: function () { return 'vanillaOS1.Home'; },
  getContentResolver: function () { return {}; },
  getResources: function () { return {}; },
  getFilesDir: function () { return '/'; }, getCacheDir: function () { return '/'; },
  checkSelfPermission: function () { return -1; },
  getSystemService: function (s) { if (s === 'audio') return _audioMgr; if (s === 'wifi') return _wifiMgr; return null; },
  getPackageManager: function () { return { getLeanbackLaunchIntentForPackage: function () { return null; }, getLaunchIntentForPackage: function () { return null; } }; },
  startActivity: function (i) { if (!Sys.startIntent(i)) throw new Error('no activity'); },
  registerReceiver: function () {}, unregisterReceiver: function () {},
  moveTaskToBack: function () { Sys.hideApp(); return true; }
};
var Context = { AUDIO_SERVICE: 'audio', WIFI_SERVICE: 'wifi', CONNECTIVITY_SERVICE: 'conn', ACTIVITY_SERVICE: 'activity', USAGE_STATS_SERVICE: 'usage', TV_INPUT_SERVICE: 'tvinput', MODE_PRIVATE: 0 };
var PackageManager = { PERMISSION_GRANTED: 0 };

/** Live device info gathered from tizen.systeminfo (filled in asynchronously). */
var TizenInfo = { wifi: null, eth: null, net: null, build: null, mem: null, storage: null };

/** View plumbing for the generated VanillaView. */
function ViewBase(self) {
  var h = new Handler();
  return {
    invalidate: function () { if (window.VanillaHost) VanillaHost.wake(); },
    postInvalidate: function () { if (window.VanillaHost) VanillaHost.wake(); },
    postInvalidateOnAnimation: function () { if (window.VanillaHost) VanillaHost.wake(); },
    getContext: function () { return CTX; },
    getWidth: function () { return 1920; }, getHeight: function () { return 1080; },
    post: function (r) { return h.post(r); }, postDelayed: function (r, ms) { return h.postDelayed(r, ms); },
    removeCallbacks: function (r) { h.removeCallbacks(r); },
    setFocusable: function () {}, requestFocus: function () { return true; }, isShown: function () { return true; }, hasWindowFocus: function () { return true; }
  };
}

// ------------------------------------------------------------------------------------------ VanillaView nested classes
class Opt {
  constructor(i, l, v, r) { this.icon = i; this.label = l; this.sub = null; this.val = v; this.bval = null; this.run = r; this.nav = false; this.hdr = false; this.active = false; this.styleIdx = -1; }
}
class Cat { constructor(i, n, d, s) { this.icon = i; this.name = n; this.desc = d; this.sub = s; } }
class Row {
  constructor(t) { this.title = t; this.items = []; this.col = 0; this.sx = new Spring(0, 185, 25, .3); this.sc = new JMap(); }
}
