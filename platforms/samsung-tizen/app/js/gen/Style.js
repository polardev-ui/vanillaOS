// Generated from Support.java by tools/j2js.py — do not edit; put changes in overrides.js.
var Style = (function () {
  const $S = {};
  let VANILLA = 0, APPLE_TV = 1, WII = 2, CAROUSEL_FLAT = 3, CAROUSEL_3D = 4, NOIR = 5, XMB = 6, RETRO = 7, NORDIC = 8, COUNT = 9;
  let KEYS = ["vanilla", "apple_tv", "wii", "carousel_flat", "carousel_3d", "noir", "xmb", "retro", "nordic"];
  let NAMES = ["vanillaOS", "Apple TV", "Wii Menu", "Carousel Flat", "Carousel 3D", "Cinema Noir", "PS XMB", "Retro CRT", "Nordic Mist"];
  let SUBS = [
      "Liquid Glass  ·  Creamy Keyboard",
      "tvOS Top Shelf  ·  3D Parallax & Bento CC",
      "1:1 Classic Channels  ·  60fps & Wii Music",
      "Radial Icon Backdrop  ·  Flat Dock",
      "Radial Icon Backdrop  ·  3D Curved Wheel",
      "OLED Home Theater  ·  Warm Amber",
      "CrossMediaBar  ·  Flowing Silk Waves",
      "Phosphor CRT Monitor  ·  16-Bit Bloops",
      "Warm Alabaster Gallery  ·  Soft Marimba"
    ];
  let DESCS = [
      "Refined editorial liquid-glass launcher with ambient hero artwork and muffled creamy keycap sounds.",
      "Authentic tvOS experience with full-bleed Top Shelf, frosted 6-app dock, 3D parallax icon tilt, floating left sidebar, Bento Control Center, and tvOS SFX.",
      "1:1 60fps-optimized Wii Channels 4x3 grid with peeking pages, wavy blue dock, 7-segment clock, channel preview music, and intro chimes.",
      "Clean dark ambient stage showing a subtly radially-blurred focused app icon behind a borderless glowing flat squircle dock.",
      "Subtly radially-blurred focused app backdrop behind a smooth panoramic 3D curved perspective carousel and magnetic dial haptics.",
      "Pitch-black OLED theater canvas with a vertical left rail, amber architectural hairlines, and analog hi-fi relay sounds.",
      "Classic horizontal-and-vertical CrossMediaBar intersecting over flowing translucent silk waves with crisp glassy clicks.",
      "Retro 90s broadcast CRT phosphor monitor with fine scanlines, emerald-cyan telemetry, and warm muffled 16-bit synth sounds.",
      "Calm Scandinavian daylight editorial gallery in warm alabaster linen and terracotta accents with soft acoustic woodblock sounds."
    ];
  function current(c) {
      let k = Prefs.s(c, "style", "vanilla");
      for (let i = 0; i < KEYS.length; i++) if (KEYS[i].equals(k)) return i;
      return VANILLA;
    }
  function set(c, st) {
      let clamped = Math.max(0, Math.min(COUNT - 1, st));
      Prefs.put(c, "style", KEYS[clamped]);
      Sfx.ensureStyle(clamped);
    }
  function name(st) { return NAMES[Math.max(0, Math.min(COUNT - 1, st))]; }
  function isDark(st, userDark) {
      if (st == WII || st == NORDIC) return false;
      if (st == APPLE_TV || st == CAROUSEL_FLAT || st == CAROUSEL_3D || st == NOIR || st == XMB || st == RETRO) return true;
      return userDark;
    }
  function accent(st, userDark) {
      switch (st) {
        case APPLE_TV: return (0xFFFFFFFF|0);
        case WII: return (0xFF28A9F4|0);
        case CAROUSEL_FLAT: return (0xFFE5ECFF|0);
        case CAROUSEL_3D: return (0xFFD8D0FF|0);
        case NOIR: return (0xFFF5A623|0);
        case XMB: return (0xFF56CCF2|0);
        case RETRO: return (0xFF39FF88|0);
        case NORDIC: return (0xFFD96B43|0);
        default: return userDark ? (0xFFF5F5F5|0) : (0xFF111111|0);
      }
    }
  Object.defineProperty($S, "VANILLA", {get: () => VANILLA, set: (v$) => { VANILLA = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "APPLE_TV", {get: () => APPLE_TV, set: (v$) => { APPLE_TV = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "WII", {get: () => WII, set: (v$) => { WII = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "CAROUSEL_FLAT", {get: () => CAROUSEL_FLAT, set: (v$) => { CAROUSEL_FLAT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "CAROUSEL_3D", {get: () => CAROUSEL_3D, set: (v$) => { CAROUSEL_3D = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "NOIR", {get: () => NOIR, set: (v$) => { NOIR = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "XMB", {get: () => XMB, set: (v$) => { XMB = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "RETRO", {get: () => RETRO, set: (v$) => { RETRO = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "NORDIC", {get: () => NORDIC, set: (v$) => { NORDIC = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "COUNT", {get: () => COUNT, set: (v$) => { COUNT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "KEYS", {get: () => KEYS, set: (v$) => { KEYS = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "NAMES", {get: () => NAMES, set: (v$) => { NAMES = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "SUBS", {get: () => SUBS, set: (v$) => { SUBS = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "DESCS", {get: () => DESCS, set: (v$) => { DESCS = v$; }, enumerable: true, configurable: true});
  $S.current = current;
  $S.set = set;
  $S.name = name;
  $S.isDark = isDark;
  $S.accent = accent;
  return $S;
})();
