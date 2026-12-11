// Generated from Support.java by tools/j2js.py — do not edit; put changes in overrides.js.
var Prefs = (function () {
  const $S = {};
  let STATE_FILE = "vanilla_state.json";
  function p(c) { return c.getSharedPreferences("vanilla", Context.MODE_PRIVATE); }
  function b(c, k, d) { return p(c).getBoolean(k, d); }
  function put(c, k, v) {
    const e = p(c).edit();
    if (typeof v === 'boolean') e.putBoolean(k, v); else if (typeof v === 'number') e.putInt(k, v); else e.putString(k, v);
    e.apply();
    if (k === 'style' || k === 'sfx' || k === 'bgm') { try { VanillaHost.prefsChanged(k); } catch (err) {} }
  }
  function s(c, k, d) { return p(c).getString(k, d); }
  function has(c, k) { return p(c).contains(k); }
  function list(c, k) { let r = []; for (let x  of  s(c, k, "").jsplit(",")) if (x.length > 0) r.add(x); return r; }
  function putList(c, k, l) { put(c, k, TextUtils.join(",", l)); }
  function saveLocalState(c) { /* localStorage already persists on the TV */ }
  function restoreLocalState(c) {}
  Object.defineProperty($S, "STATE_FILE", {get: () => STATE_FILE, set: (v$) => { STATE_FILE = v$; }, enumerable: true, configurable: true});
  $S.p = p;
  $S.b = b;
  $S.put = put;
  $S.s = s;
  $S.has = has;
  $S.list = list;
  $S.putList = putList;
  $S.saveLocalState = saveLocalState;
  $S.restoreLocalState = restoreLocalState;
  return $S;
})();
