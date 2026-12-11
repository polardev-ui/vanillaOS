// Generated from Sfx.java by tools/j2js.py — do not edit; put changes in overrides.js.
var Sfx = (function () {
  const $S = {};
  let TICK = 0, SELECT = 1, BACK = 2, OPEN = 3, CLOSE = 4, BUMP = 5, CHIME = 6, PAGE = 7, START = 8, COUNT = 9;
  let SR = 22050;
  let pool = null;
  let ids = jarrN([Style.COUNT, COUNT], "I");
  let loaded = jarr(Style.COUNT, "Z");
  let app = null;
  let mainBgm = null, prevBgm = null, introPlayer = null;
  let bgmWanted = false, bgmPreview = false;
  let jitter = new Random();
  function init(c) {
      if (pool != null) return;
      app = c.getApplicationContext();
      pool = new SoundPool.Builder().setMaxStreams(6).setAudioAttributes(new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
      ensureStyle(Style.current(app));
    }
  function ensureStyle(st) {
      if (pool == null || st < 0 || st >= Style.COUNT || loaded[st]) return;
      loaded[st] = true;
      new Thread(() => {
        try {
          if (st == Style.APPLE_TV) {
            ids[st][TICK]   = pool.load(app, R.raw.tvos_nav, 1);
            ids[st][SELECT] = pool.load(app, R.raw.tvos_click, 1);
            ids[st][BACK]   = pool.load(app, R.raw.tvos_back, 1);
            ids[st][OPEN]   = pool.load(app, R.raw.tvos_click, 1);
            ids[st][CLOSE]  = pool.load(app, R.raw.tvos_back, 1);
            ids[st][BUMP]   = pool.load(app, R.raw.tvos_bump, 1);
            ids[st][CHIME]  = load("tv_chime", chordChime([261.63, 392.00, 523.25, 659.25], 2400.0, 0.08, 1.9, 0.14));
            ids[st][PAGE]   = pool.load(app, R.raw.tvos_nav, 1);
            ids[st][START]  = pool.load(app, R.raw.tvos_click, 1);
          } else if (st == Style.WII) {
            ids[st][TICK]   = pool.load(app, R.raw.wii_hover, 1);
            ids[st][SELECT] = pool.load(app, R.raw.wii_select, 1);
            ids[st][BACK]   = pool.load(app, R.raw.wii_cancel, 1);
            ids[st][OPEN]   = pool.load(app, R.raw.wii_open, 1);
            ids[st][CLOSE]  = pool.load(app, R.raw.wii_back, 1);
            ids[st][BUMP]   = pool.load(app, R.raw.wii_vwoop, 1);
            ids[st][CHIME]  = pool.load(app, R.raw.wii_startup, 1);
            ids[st][PAGE]   = pool.load(app, R.raw.wii_page, 1);
            ids[st][START]  = pool.load(app, R.raw.wii_start, 1);
          } else if (st == Style.APPLE_TV) {
            ids[st][TICK]   = pool.load(app, R.raw.tvos_nav, 1);
            ids[st][SELECT] = pool.load(app, R.raw.tvos_click, 1);
            ids[st][BACK]   = pool.load(app, R.raw.tvos_back, 1);
            ids[st][OPEN]   = pool.load(app, R.raw.tvos_click, 1);
            ids[st][CLOSE]  = pool.load(app, R.raw.tvos_back, 1);
            ids[st][BUMP]   = pool.load(app, R.raw.tvos_bump, 1);
            ids[st][CHIME]  = load("tv_chime", chordChime([293.66, 440.00, 587.33, 739.99], 2400.0, 0.08, 1.9, 0.14));
            ids[st][PAGE]   = pool.load(app, R.raw.tvos_nav, 1);
            ids[st][START]  = pool.load(app, R.raw.tvos_click, 1);
          } else if (st == Style.VANILLA) {
            ids[st][TICK]   = load("v_tick",   creamyTick(305, 160, 29, 0.72, 1080));
            ids[st][SELECT] = load("v_sel",    creamySelect());
            ids[st][BACK]   = load("v_back",   creamyBack());
            ids[st][OPEN]   = load("v_open",   creamySwell(true));
            ids[st][CLOSE]  = load("v_close",  creamySwell(false));
            ids[st][BUMP]   = load("v_bump",   creamyBump());
            ids[st][CHIME]  = load("v_chime",  chordChime([261.63, 329.63, 392.00, 493.88, 587.33], 1250.0, 0.13, 2.3, 0.18));
            ids[st][PAGE]   = load("v_page",   creamyTick(220, 120, 44, 0.68, 920));
            ids[st][START]  = load("v_start",  creamySelect());
          } else if (st == Style.CAROUSEL_FLAT) {
            ids[st][TICK]   = load("cf_tick",  glassDrop(1180, 1340, 36, 0.23, 3100));
            ids[st][SELECT] = load("cf_sel",   chordChime([587.33, 880.00, 1108.73], 3300.0, 0.024, 0.24, 0.21));
            ids[st][BACK]   = load("cf_back",  glassDrop(860, 560, 120, 0.21, 2300));
            ids[st][OPEN]   = load("cf_open",  glassSweep(460, 1020, 185, 0.17, 2700));
            ids[st][CLOSE]  = load("cf_close", glassSweep(900, 400, 155, 0.15, 2100));
            ids[st][BUMP]   = load("cf_bump",  glassDrop(250, 180, 62, 0.27, 1200));
            ids[st][CHIME]  = load("cf_chime", chordChime([293.66, 440.00, 554.37, 659.25, 880.00], 3100.0, 0.09, 2.2, 0.14));
            ids[st][PAGE]   = load("cf_page",  glassDrop(960, 1220, 52, 0.21, 2900));
            ids[st][START]  = load("cf_start", chordChime([440.00, 659.25, 880.00, 1108.73], 3500.0, 0.04, 0.42, 0.18));
          } else if (st == Style.CAROUSEL_3D) {
            ids[st][TICK]   = load("c3_tick",  magneticDetent(470, 195, 22, 0.52, 1650));
            ids[st][SELECT] = load("c3_sel",   magneticLock());
            ids[st][BACK]   = load("c3_back",  magneticDetent(360, 145, 95, 0.36, 1200));
            ids[st][OPEN]   = load("c3_open",  glassSweep(165, 540, 210, 0.25, 1600));
            ids[st][CLOSE]  = load("c3_close", glassSweep(460, 135, 175, 0.23, 1300));
            ids[st][BUMP]   = load("c3_bump",  magneticDetent(105, 60, 72, 0.55, 520));
            ids[st][CHIME]  = load("c3_chime", chordChime([164.81, 220.00, 329.63, 392.00, 493.88], 1800.0, 0.12, 2.4, 0.18));
            ids[st][PAGE]   = load("c3_page",  magneticDetent(320, 160, 42, 0.46, 1400));
            ids[st][START]  = load("c3_start", magneticLock());
          } else if (st == Style.NOIR) {
            ids[st][TICK]   = load("n_tick",   relayTick(640, 16, 0.48, 1900));
            ids[st][SELECT] = load("n_sel",    chordChime([293.66, 440.00], 1500.0, 0.015, 0.22, 0.25));
            ids[st][BACK]   = load("n_back",   relayTick(210, 75, 0.38, 950));
            ids[st][OPEN]   = load("n_open",   chordChime([220.00, 329.63], 1350.0, 0.045, 0.20, 0.22));
            ids[st][CLOSE]  = load("n_close",  chordChime([329.63, 196.00], 1150.0, 0.045, 0.18, 0.20));
            ids[st][BUMP]   = load("n_bump",   creamyBump());
            ids[st][CHIME]  = load("n_chime",  chordChime([174.61, 220.00, 261.63, 329.63, 392.00], 1350.0, 0.14, 2.5, 0.18));
            ids[st][PAGE]   = load("n_page",   relayTick(460, 26, 0.44, 1600));
            ids[st][START]  = load("n_start",  chordChime([220.00, 293.66, 440.00], 1600.0, 0.04, 0.38, 0.22));
          } else if (st == Style.XMB) {
            // Crisp iconic PS3/PSP XMB short glassy click & serene chime
            ids[st][TICK]   = load("x_tick",   xmbClick(2150, 14, 0.34));
            ids[st][SELECT] = load("x_sel",    chordChime([659.25, 987.77, 1318.5], 3600.0, 0.018, 0.26, 0.17));
            ids[st][BACK]   = load("x_back",   glassDrop(720, 440, 105, 0.22, 2200));
            ids[st][OPEN]   = load("x_open",   glassSweep(520, 1280, 180, 0.18, 3000));
            ids[st][CLOSE]  = load("x_close",  glassSweep(1100, 440, 155, 0.16, 2400));
            ids[st][BUMP]   = load("x_bump",   xmbClick(680, 36, 0.30));
            ids[st][CHIME]  = load("x_chime",  chordChime([329.63, 440.00, 554.37, 659.25, 987.77], 3400.0, 0.10, 2.5, 0.14));
            ids[st][PAGE]   = load("x_page",   xmbClick(1750, 18, 0.32));
            ids[st][START]  = load("x_start",  chordChime([523.25, 783.99, 1046.5], 3800.0, 0.03, 0.45, 0.18));
          } else if (st == Style.RETRO) {
            // Warm muffled 16-bit chiptune triangle/pulse synth
            ids[st][TICK]   = load("r_tick",   retroBlip(520, 660, 26, 0.32, 1850));
            ids[st][SELECT] = load("r_sel",    retroArp([523.25, 659.25, 783.99], 38, 0.28));
            ids[st][BACK]   = load("r_back",   retroArp([523.25, 392.00], 42, 0.26));
            ids[st][OPEN]   = load("r_open",   retroArp([392.00, 523.25, 659.25, 783.99], 35, 0.24));
            ids[st][CLOSE]  = load("r_close",  retroArp([659.25, 523.25, 392.00], 35, 0.22));
            ids[st][BUMP]   = load("r_bump",   retroBlip(155, 110, 58, 0.38, 700));
            ids[st][CHIME]  = load("r_chime",  retroArp([261.63, 329.63, 392.00, 523.25, 659.25, 783.99], 85, 0.24));
            ids[st][PAGE]   = load("r_page",   retroBlip(440, 587, 34, 0.30, 1750));
            ids[st][START]  = load("r_start",  retroArp([523.25, 659.25, 783.99, 1046.5], 48, 0.28));
          } else if (st == Style.APPLE_TV) {
            // Authentic tvOS UI sound effects (downloaded ogg/wav) + airy Apple TV glass swells
            ids[st][TICK]   = pool.load(app, R.raw.tvos_nav, 1);
            ids[st][SELECT] = pool.load(app, R.raw.tvos_click, 1);
            ids[st][BACK]   = pool.load(app, R.raw.tvos_back, 1);
            ids[st][OPEN]   = load("atv_open",  glassSweep(340, 740, 155, 0.16, 2000));
            ids[st][CLOSE]  = load("atv_close", glassSweep(680, 310, 135, 0.15, 1800));
            ids[st][BUMP]   = pool.load(app, R.raw.tvos_bump, 1);
            ids[st][CHIME]  = load("atv_chime", chordChime([392.00, 523.25, 659.25, 783.99], 2400.0, 0.085, 1.9, 0.14));
            ids[st][PAGE]   = pool.load(app, R.raw.tvos_nav, 1);
            ids[st][START]  = pool.load(app, R.raw.tvos_click, 1);
          } else { // Style.NORDIC
            // Soft acoustic woodblock / warm marimba & brushed felt
            ids[st][TICK]   = load("d_tick",   woodblock(680, 32, 0.42));
            ids[st][SELECT] = load("d_sel",    chordChime([392.00, 587.33], 1600.0, 0.025, 0.25, 0.24));
            ids[st][BACK]   = load("d_back",   woodblock(410, 55, 0.36));
            ids[st][OPEN]   = load("d_open",   chordChime([349.23, 440.00, 523.25], 1500.0, 0.035, 0.28, 0.20));
            ids[st][CLOSE]  = load("d_close",  chordChime([523.25, 392.00], 1300.0, 0.035, 0.22, 0.19));
            ids[st][BUMP]   = load("d_bump",   creamyBump());
            ids[st][CHIME]  = load("d_chime",  chordChime([293.66, 349.23, 440.00, 523.25, 659.25], 1650.0, 0.12, 2.3, 0.18));
            ids[st][PAGE]   = load("d_page",   woodblock(540, 40, 0.38));
            ids[st][START]  = load("d_start",  chordChime([392.00, 493.88, 587.33], 1700.0, 0.03, 0.38, 0.22));
          }
        } catch (ignored) {}
      }).start();
    }
  function play$1(s) { play(s, 1.0); }
  function play$2(s, v) {
      if (pool == null || app == null || s < 0 || s >= COUNT || !Prefs.b(app, "sfx", true)) return;
      let st = Style.current(app);
      if (!loaded[st]) { ensureStyle(st); return; }
      let id = ids[st][s];
      if (id == 0) return;
      let rate = (s == TICK && (st == Style.VANILLA || st == Style.NOIR || st == Style.NORDIC)) ? (0.97 + jitter.nextFloat() * 0.06) : 1.0;
      let vol = st == Style.WII ? Math.min(1.0, v * 0.80) : v;
      pool.play(id, vol, vol, 1, 0, rate);
    }
  function play() {
      switch (arguments.length) {
        case 1: return play$1.apply(null, arguments);
        case 2: return play$2.apply(null, arguments);
        default: throw new Error("Sfx.play: bad arity " + arguments.length);
      }
    }
  function syncBgm$2(c, active) { syncBgm(c, active, bgmPreview); }
  function syncBgm$3(c, active, previewMode) {
      if (c != null && app == null) app = c.getApplicationContext();
      bgmWanted = active;
      bgmPreview = previewMode;
      if (app == null) return;
      let wantWii = bgmWanted && Style.current(app) == Style.WII && Prefs.b(app, "bgm", true);
      if (!wantWii) {
        if (Style.current(app) != Style.WII || !Prefs.b(app, "bgm", true)) stopBgm();
        else {
          pauseMp(mainBgm);
          pauseMp(prevBgm);
        }
        return;
      }
      if (previewMode) {
        pauseMp(mainBgm);
        if (prevBgm == null) {
          try {
            prevBgm = MediaPlayer.create(app, R.raw.wii_preview_bgm);
            if (prevBgm != null) { prevBgm.setLooping(true); prevBgm.setVolume(0.45, 0.45); prevBgm.start(); }
          } catch (t) { releasePrevBgm(); }
        } else if (!prevBgm.isPlaying()) {
          try { prevBgm.seekTo(0); prevBgm.setVolume(0.45, 0.45); prevBgm.start(); } catch (t) { releasePrevBgm(); }
        }
      } else {
        releasePrevBgm();
        if (mainBgm == null) {
          try {
            mainBgm = MediaPlayer.create(app, R.raw.wii_bgm);
            if (mainBgm != null) { mainBgm.setLooping(true); mainBgm.setVolume(0.45, 0.45); mainBgm.start(); }
          } catch (t) { releaseMainBgm(); }
        } else if (!mainBgm.isPlaying()) {
          try { mainBgm.setVolume(0.45, 0.45); mainBgm.start(); } catch (t) { releaseMainBgm(); }
        }
      }
    }
  function syncBgm() {
      switch (arguments.length) {
        case 2: return syncBgm$2.apply(null, arguments);
        case 3: return syncBgm$3.apply(null, arguments);
        default: throw new Error("Sfx.syncBgm: bad arity " + arguments.length);
      }
    }
  function playWiiLaunch(c) {
      if (c != null && app == null) app = c.getApplicationContext();
      if (app == null || !Prefs.b(app, "sfx", true)) return;
      pauseMp(mainBgm);
      releasePrevBgm();
      releaseIntro();
      try {
        introPlayer = MediaPlayer.create(app, R.raw.wii_intro);
        if (introPlayer != null) {
          introPlayer.setLooping(false);
          introPlayer.setVolume(0.85, 0.85);
          introPlayer.setOnCompletionListener(mp => releaseIntro());
          introPlayer.start();
        }
      } catch (t) { releaseIntro(); }
    }
  function pauseMp(mp) { if (mp != null) try { if (mp.isPlaying()) mp.pause(); } catch (ignored) {} }
  function releaseMainBgm() { if (mainBgm != null) { try { if (mainBgm.isPlaying()) mainBgm.stop(); } catch (ignored) {} try { mainBgm.release(); } catch (ignored) {} mainBgm = null; } }
  function releasePrevBgm() { if (prevBgm != null) { try { if (prevBgm.isPlaying()) prevBgm.stop(); } catch (ignored) {} try { prevBgm.release(); } catch (ignored) {} prevBgm = null; } }
  function releaseIntro() { if (introPlayer != null) { try { if (introPlayer.isPlaying()) introPlayer.stop(); } catch (ignored) {} try { introPlayer.release(); } catch (ignored) {} introPlayer = null; } }
  function stopBgm() { releaseMainBgm(); releasePrevBgm(); }
  function lowPass(buf, cutoffHz, q) {
      let w0 = 2.0 * Math.PI * Math.min(cutoffHz, SR * 0.45) / SR;
      let cos = Math.cos(w0), sin = Math.sin(w0), alpha = sin / (2.0 * q);
      let b0 = (1 - cos) / 2, b1 = 1 - cos, b2 = b0;
      let a0 = 1 + alpha, a1 = -2 * cos, a2 = 1 - alpha;
      b0 /= a0; b1 /= a0; b2 /= a0; a1 /= a0; a2 /= a0;
      let x1 = 0, x2 = 0, y1 = 0, y2 = 0;
      for (let i = 0; i < buf.length; i++) {
        let x0 = buf[i];
        let y0 = b0 * x0 + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2;
        x2 = x1; x1 = x0; y2 = y1; y1 = y0;
        buf[i] =  y0;
      }
    }
  function toPcm(buf) {
      let o = jarr(buf.length, "S");
      for (let i = 0; i < buf.length; i++) o[i] = $s16( (Math.max(-1.0, Math.min(1.0, Math.tanh(buf[i]))) * 32767));
      return o;
    }
  function creamyTick(f0, f1, ms, amp, lpHz) {
      let n = Math.max(1, $i( (SR * ms / 1000.0)));
      let b = jarr(n, "F"); let ph1 = 0, ph2 = 0; let r = new Random(17);
      for (let i = 0; i < n; i++) {
        let t = i /  n, f = f0 + (f1 - f0) *  Math.pow(t, 0.65);
        ph1 += 2 * Math.PI * f / SR; ph2 += 2 * Math.PI * (f * 2.15) / SR;
        let att = Math.min(1.0, i / (SR * 0.0018));
        let body = (Math.sin(ph1) * 0.82 + Math.sin(ph2) * 0.24) * Math.exp(-t * 6.5);
        let stem = (r.nextFloat() * 2 - 1) * Math.exp(-t * 16.0) * 0.45;
        b[i] =  ((body + stem) * att * amp);
      }
      lowPass(b, lpHz, 0.85); lowPass(b, lpHz * 1.15, 0.707); return toPcm(b);
    }
  function creamySelect() {
      let n = $i( (SR * 0.13)); let b = jarr(n, "F"); let p1 = 0, p2 = 0, p3 = 0; let r = new Random(29);
      let upStart = $i( (SR * 0.022));
      for (let i = 0; i < n; i++) {
        let t = i /  SR, fDown = 340.0 - 160.0 * Math.min(1.0, t / 0.03);
        p1 += 2 * Math.PI * fDown / SR;
        let down = (Math.sin(p1) + 0.35 * (r.nextFloat() * 2 - 1) * Math.exp(-t * 180)) * Math.exp(-t * 65) * 0.65;
        let up = 0;
        if (i >= upStart) {
          let tu = (i - upStart) /  SR; p2 += 2 * Math.PI * 440.0 / SR; p3 += 2 * Math.PI * 659.25 / SR;
          up = (Math.sin(p2) * 0.65 + Math.sin(p3) * 0.35) * Math.min(1.0, tu / 0.004) * Math.exp(-tu * 26) * 0.45;
        }
        b[i] =  (down + up);
      }
      lowPass(b, 1220.0, 0.8); lowPass(b, 1500.0, 0.707); return toPcm(b);
    }
  function creamyBack() {
      let n = $i( (SR * 0.095)); let b = jarr(n, "F"); let p = 0; let r = new Random(31);
      for (let i = 0; i < n; i++) {
        let t = i /  SR; p += 2 * Math.PI * (250.0 - 125.0 * Math.min(1.0, t / 0.07)) / SR;
        b[i] =  ((Math.sin(p) * 0.8 + (r.nextFloat() * 2 - 1) * Math.exp(-t * 140) * 0.25) * Math.min(1.0, t / 0.0025) * Math.exp(-t * 34) * 0.58);
      }
      lowPass(b, 900.0, 0.75); return toPcm(b);
    }
  function creamyBump() {
      let n = $i( (SR * 0.07)); let b = jarr(n, "F"); let p = 0;
      for (let i = 0; i < n; i++) {
        let t = i /  SR; p += 2 * Math.PI * (118.0 - 48.0 * Math.min(1.0, t / 0.06)) / SR;
        b[i] =  (Math.sin(p) * Math.min(1.0, t / 0.004) * Math.exp(-t * 42) * 0.55);
      }
      lowPass(b, 460.0, 0.707); return toPcm(b);
    }
  function creamySwell(up) {
      let n = $i( (SR * 0.17)); let b = jarr(n, "F"); let p1 = 0, p2 = 0; let r = new Random(43);
      for (let i = 0; i < n; i++) {
        let u = i /  n, f = up ? (230.0 + 220.0 * u) : (430.0 - 210.0 * u);
        p1 += 2 * Math.PI * f / SR; p2 += 2 * Math.PI * (f * 1.5) / SR;
        b[i] =  ((Math.sin(p1) * 0.55 + Math.sin(p2) * 0.25 + (r.nextFloat() * 2 - 1) * 0.14) * Math.sin(Math.PI * u) * Math.pow(1 - u, 0.5) * 0.34);
      }
      lowPass(b, up ? 1050.0 : 860.0, 0.8); return toPcm(b);
    }
  function glassDrop(f0, f1, ms, amp, lpHz) {
      let n = Math.max(1, $i( (SR * ms / 1000.0))); let b = jarr(n, "F"); let p1 = 0, p2 = 0;
      for (let i = 0; i < n; i++) {
        let u = i /  n, f = f0 + (f1 - f0) * u; p1 += 2 * Math.PI * f / SR; p2 += 2 * Math.PI * (f * 2.0) / SR;
        b[i] =  ((Math.sin(p1) + 0.32 * Math.sin(p2)) * Math.min(1.0, i / (SR * 0.003)) * Math.pow(1 - u, 2.4) * amp);
      }
      lowPass(b, lpHz, 0.75); return toPcm(b);
    }
  function glassSweep(f0, f1, ms, amp, lpHz) {
      let n = Math.max(1, $i( (SR * ms / 1000.0))); let b = jarr(n, "F"); let p1 = 0, p2 = 0;
      for (let i = 0; i < n; i++) {
        let u = i /  n, f = f0 + (f1 - f0) * (1 - (1 - u) * (1 - u)); p1 += 2 * Math.PI * f / SR; p2 += 2 * Math.PI * (f * 1.5) / SR;
        b[i] =  ((Math.sin(p1) * 0.7 + Math.sin(p2) * 0.35) * Math.sin(Math.PI * u) * Math.pow(1 - u, 0.7) * amp);
      }
      lowPass(b, lpHz, 0.8); return toPcm(b);
    }
  function magneticDetent(f0, f1, ms, amp, lpHz) {
      let n = Math.max(1, $i( (SR * ms / 1000.0))); let b = jarr(n, "F"); let p1 = 0, ps = 0;
      for (let i = 0; i < n; i++) {
        let u = i /  n, f = f0 + (f1 - f0) *  Math.pow(u, 0.5); p1 += 2 * Math.PI * f / SR; ps += 2 * Math.PI * 135.0 / SR;
        b[i] =  ((Math.sin(p1) * 0.7 + Math.sin(ps) * 0.45) * Math.min(1.0, i / (SR * 0.0012)) * Math.exp(-u * 6.0) * amp);
      }
      lowPass(b, lpHz, 0.9); return toPcm(b);
    }
  function magneticLock() {
      let n = $i( (SR * 0.16)); let b = jarr(n, "F"); let p1 = 0, p2 = 0, p3 = 0;
      for (let i = 0; i < n; i++) {
        let t = i /  SR; p1 += 2 * Math.PI * 165.0 / SR; p2 += 2 * Math.PI * 330.0 / SR; p3 += 2 * Math.PI * 495.0 / SR;
        let click = Math.sin(2 * Math.PI * 520 * t) * Math.exp(-t * 140) * 0.45;
        let body = (Math.sin(p1) * 0.5 + Math.sin(p2) * 0.35 + Math.sin(p3) * 0.25) * Math.exp(-t * 20) * 0.45;
        b[i] =  ((click + body) * Math.min(1.0, t / 0.002));
      }
      lowPass(b, 1650.0, 0.85); return toPcm(b);
    }
  function relayTick(freq, ms, amp, lpHz) {
      let n = Math.max(1, $i( (SR * ms / 1000.0))); let b = jarr(n, "F"); let p = 0; let r = new Random(53);
      for (let i = 0; i < n; i++) {
        let u = i /  n; p += 2 * Math.PI * freq / SR;
        b[i] =  (((r.nextFloat() * 2 - 1) * Math.exp(-u * 14.0) * 0.55 + Math.sin(p) * Math.exp(-u * 8.5) * 0.65) * amp);
      }
      lowPass(b, lpHz, 0.8); return toPcm(b);
    }
  function xmbClick(freq, ms, amp) {
      let n = Math.max(1, $i( (SR * ms / 1000.0))); let b = jarr(n, "F"); let p = 0, p2 = 0;
      for (let i = 0; i < n; i++) {
        let u = i /  n; p += 2 * Math.PI * freq / SR; p2 += 2 * Math.PI * (freq * 1.48) / SR;
        b[i] =  ((Math.sin(p) * 0.72 + Math.sin(p2) * 0.28) * Math.min(1.0, i / (SR * 0.0008)) * Math.exp(-u * 9.0) * amp);
      }
      lowPass(b, 3800.0, 0.75); return toPcm(b);
    }
  function retroBlip(f0, f1, ms, amp, lpHz) {
      let n = Math.max(1, $i( (SR * ms / 1000.0))); let b = jarr(n, "F"); let ph = 0;
      for (let i = 0; i < n; i++) {
        let u = i /  n, f = f0 + (f1 - f0) * u; ph = (ph + f / SR) % 1.0;
        let tri = 4.0 * Math.abs(ph - 0.5) - 1.0;
        let sq = ph < 0.25 ? 0.5 : -0.5;
        b[i] =  ((tri * 0.72 + sq * 0.28) * Math.min(1.0, i / (SR * 0.002)) * Math.pow(1 - u, 1.4) * amp);
      }
      lowPass(b, lpHz, 0.8); return toPcm(b);
    }
  function retroArp(notes, stepMs, amp) {
      let step = Math.max(1, $i( (SR * stepMs / 1000.0))), n = step * notes.length + $i( (SR * 0.08));
      let b = jarr(n, "F"); let ph = 0;
      for (let i = 0; i < n; i++) {
        let k = Math.min(notes.length - 1, $idiv(i , step));
        let f = notes[k]; ph = (ph + f / SR) % 1.0;
        let tri = 4.0 * Math.abs(ph - 0.5) - 1.0;
        let env = (i >= step * notes.length) ? Math.exp(-(i - step * notes.length) / (SR * 0.03)) : 1.0;
        b[i] =  (tri * env * amp);
      }
      lowPass(b, 1950.0, 0.75); return toPcm(b);
    }
  function woodblock(freq, ms, amp) {
      let n = Math.max(1, $i( (SR * ms / 1000.0))); let b = jarr(n, "F"); let p1 = 0, p2 = 0;
      for (let i = 0; i < n; i++) {
        let u = i /  n; p1 += 2 * Math.PI * freq / SR; p2 += 2 * Math.PI * (freq * 2.75) / SR;
        b[i] =  ((Math.sin(p1) * 0.82 + Math.sin(p2) * 0.28 * Math.exp(-u * 12)) * Math.min(1.0, i / (SR * 0.0015)) * Math.exp(-u * 7.5) * amp);
      }
      lowPass(b, 1750.0, 0.85); return toPcm(b);
    }
  function chordChime(notes, lpHz, stepSec, durSec, amp) {
      let n = $i( (SR * durSec)); let mix = jarr(n, "F");
      for (let k = 0; k < notes.length; k++) {
        let st = $i( (SR * stepSec * k));
        for (let i = st; i < n; i++) {
          let t = (i - st) /  SR;
          let env = Math.min(1.0, t / 0.012) * Math.exp(-t * (durSec < 0.6 ? 9.5 : 2.3));
          mix[i] +=  ((Math.sin(2 * Math.PI * notes[k] * t) + 0.25 * Math.sin(4 * Math.PI * notes[k] * t)) * env * amp);
        }
      }
      lowPass(mix, lpHz, 0.75); return toPcm(mix);
    }
  function load(name, pcm) { return pool == null ? 0 : pool.loadPcm(pcm, SR); }
  function le(b, v, n) { for (let i = 0; i < n; i++) b.write((v >> (8 * i)) & 255); }
  Object.defineProperty($S, "TICK", {get: () => TICK, set: (v$) => { TICK = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "SELECT", {get: () => SELECT, set: (v$) => { SELECT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "BACK", {get: () => BACK, set: (v$) => { BACK = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OPEN", {get: () => OPEN, set: (v$) => { OPEN = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "CLOSE", {get: () => CLOSE, set: (v$) => { CLOSE = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "BUMP", {get: () => BUMP, set: (v$) => { BUMP = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "CHIME", {get: () => CHIME, set: (v$) => { CHIME = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "PAGE", {get: () => PAGE, set: (v$) => { PAGE = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "START", {get: () => START, set: (v$) => { START = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "COUNT", {get: () => COUNT, set: (v$) => { COUNT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "SR", {get: () => SR, set: (v$) => { SR = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "pool", {get: () => pool, set: (v$) => { pool = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "ids", {get: () => ids, set: (v$) => { ids = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "loaded", {get: () => loaded, set: (v$) => { loaded = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "app", {get: () => app, set: (v$) => { app = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "mainBgm", {get: () => mainBgm, set: (v$) => { mainBgm = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "prevBgm", {get: () => prevBgm, set: (v$) => { prevBgm = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "introPlayer", {get: () => introPlayer, set: (v$) => { introPlayer = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "bgmWanted", {get: () => bgmWanted, set: (v$) => { bgmWanted = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "bgmPreview", {get: () => bgmPreview, set: (v$) => { bgmPreview = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "jitter", {get: () => jitter, set: (v$) => { jitter = v$; }, enumerable: true, configurable: true});
  $S.init = init;
  $S.ensureStyle = ensureStyle;
  $S.play = play;
  $S.syncBgm = syncBgm;
  $S.playWiiLaunch = playWiiLaunch;
  $S.pauseMp = pauseMp;
  $S.releaseMainBgm = releaseMainBgm;
  $S.releasePrevBgm = releasePrevBgm;
  $S.releaseIntro = releaseIntro;
  $S.stopBgm = stopBgm;
  $S.lowPass = lowPass;
  $S.toPcm = toPcm;
  $S.creamyTick = creamyTick;
  $S.creamySelect = creamySelect;
  $S.creamyBack = creamyBack;
  $S.creamyBump = creamyBump;
  $S.creamySwell = creamySwell;
  $S.glassDrop = glassDrop;
  $S.glassSweep = glassSweep;
  $S.magneticDetent = magneticDetent;
  $S.magneticLock = magneticLock;
  $S.relayTick = relayTick;
  $S.xmbClick = xmbClick;
  $S.retroBlip = retroBlip;
  $S.retroArp = retroArp;
  $S.woodblock = woodblock;
  $S.chordChime = chordChime;
  $S.load = load;
  $S.le = le;
  return $S;
})();
