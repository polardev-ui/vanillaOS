package com.joshclark.vanillaos;

import android.content.Context;
import android.media.*;
import java.io.*;
import java.util.Random;

/** Multi-style UI audio engine (8 unique soundscapes + 3-track Wii Menu music/intro engine):
 *  0 vanillaOS     : muffled, creamy lubed mechanical keyboard thocks (2-pole LP filtered)
 *  1 Wii Menu      : authentic Wii SFX + 01. Main Menu loop (45%), 06. Shop Channel Title loop on preview (45%), 02. Channel Intro on launch
 *  2 Carousel Flat : crystalline airy glass droplets
 *  3 Carousel 3D   : tactile spatial magnetic dial & deep lock pulses
 *  4 Cinema Noir   : precision hi-fi relay ticks & warm tube Rhodes
 *  5 PS XMB        : crisp glassy water-click ticks & serene crystal chimes
 *  6 Retro CRT     : warm muffled 16-bit triangle/pulse synth bloops
 *  7 Nordic Mist   : organic woodblock, warm marimba & brushed felt */
final class Sfx {
  static final int TICK = 0, SELECT = 1, BACK = 2, OPEN = 3, CLOSE = 4, BUMP = 5, CHIME = 6, PAGE = 7, START = 8, COUNT = 9;
  static final int SR = 22050;
  static SoundPool pool;
  static final int[][] ids = new int[Style.COUNT][COUNT];
  static final boolean[] loaded = new boolean[Style.COUNT];
  static Context app;
  static MediaPlayer mainBgm, prevBgm, introPlayer;
  static boolean bgmWanted, bgmPreview;
  static final Random jitter = new Random();

  static synchronized void init(Context c) {
    if (pool != null) return;
    app = c.getApplicationContext();
    pool = new SoundPool.Builder().setMaxStreams(6).setAudioAttributes(new AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
    ensureStyle(Style.current(app));
  }

  static void ensureStyle(final int st) {
    if (pool == null || st < 0 || st >= Style.COUNT || loaded[st]) return;
    loaded[st] = true;
    new Thread(() -> {
      try {
        if (st == Style.APPLE_TV) {
          ids[st][TICK]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_nav, 1);
          ids[st][SELECT] = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
          ids[st][BACK]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_back, 1);
          ids[st][OPEN]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
          ids[st][CLOSE]  = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_back, 1);
          ids[st][BUMP]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_bump, 1);
          ids[st][CHIME]  = load("tv_chime", chordChime(new float[]{261.63f, 392.00f, 523.25f, 659.25f}, 2400f, 0.08f, 1.9f, 0.14f));
          ids[st][PAGE]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_nav, 1);
          ids[st][START]  = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
        } else if (st == Style.WII) {
          ids[st][TICK]   = pool.load(app, com.joshclark.vanillaos.R.raw.wii_hover, 1);
          ids[st][SELECT] = pool.load(app, com.joshclark.vanillaos.R.raw.wii_select, 1);
          ids[st][BACK]   = pool.load(app, com.joshclark.vanillaos.R.raw.wii_cancel, 1);
          ids[st][OPEN]   = pool.load(app, com.joshclark.vanillaos.R.raw.wii_open, 1);
          ids[st][CLOSE]  = pool.load(app, com.joshclark.vanillaos.R.raw.wii_back, 1);
          ids[st][BUMP]   = pool.load(app, com.joshclark.vanillaos.R.raw.wii_vwoop, 1);
          ids[st][CHIME]  = pool.load(app, com.joshclark.vanillaos.R.raw.wii_startup, 1);
          ids[st][PAGE]   = pool.load(app, com.joshclark.vanillaos.R.raw.wii_page, 1);
          ids[st][START]  = pool.load(app, com.joshclark.vanillaos.R.raw.wii_start, 1);
        } else if (st == Style.APPLE_TV) {
          ids[st][TICK]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_nav, 1);
          ids[st][SELECT] = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
          ids[st][BACK]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_back, 1);
          ids[st][OPEN]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
          ids[st][CLOSE]  = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_back, 1);
          ids[st][BUMP]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_bump, 1);
          ids[st][CHIME]  = load("tv_chime", chordChime(new float[]{293.66f, 440.00f, 587.33f, 739.99f}, 2400f, 0.08f, 1.9f, 0.14f));
          ids[st][PAGE]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_nav, 1);
          ids[st][START]  = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
        } else if (st == Style.VANILLA) {
          ids[st][TICK]   = load("v_tick",   creamyTick(305, 160, 29, 0.72f, 1080));
          ids[st][SELECT] = load("v_sel",    creamySelect());
          ids[st][BACK]   = load("v_back",   creamyBack());
          ids[st][OPEN]   = load("v_open",   creamySwell(true));
          ids[st][CLOSE]  = load("v_close",  creamySwell(false));
          ids[st][BUMP]   = load("v_bump",   creamyBump());
          ids[st][CHIME]  = load("v_chime",  chordChime(new float[]{261.63f, 329.63f, 392.00f, 493.88f, 587.33f}, 1250f, 0.13f, 2.3f, 0.18f));
          ids[st][PAGE]   = load("v_page",   creamyTick(220, 120, 44, 0.68f, 920));
          ids[st][START]  = load("v_start",  creamySelect());
        } else if (st == Style.CAROUSEL_FLAT) {
          ids[st][TICK]   = load("cf_tick",  glassDrop(1180, 1340, 36, 0.23f, 3100));
          ids[st][SELECT] = load("cf_sel",   chordChime(new float[]{587.33f, 880.00f, 1108.73f}, 3300f, 0.024f, 0.24f, 0.21f));
          ids[st][BACK]   = load("cf_back",  glassDrop(860, 560, 120, 0.21f, 2300));
          ids[st][OPEN]   = load("cf_open",  glassSweep(460, 1020, 185, 0.17f, 2700));
          ids[st][CLOSE]  = load("cf_close", glassSweep(900, 400, 155, 0.15f, 2100));
          ids[st][BUMP]   = load("cf_bump",  glassDrop(250, 180, 62, 0.27f, 1200));
          ids[st][CHIME]  = load("cf_chime", chordChime(new float[]{293.66f, 440.00f, 554.37f, 659.25f, 880.00f}, 3100f, 0.09f, 2.2f, 0.14f));
          ids[st][PAGE]   = load("cf_page",  glassDrop(960, 1220, 52, 0.21f, 2900));
          ids[st][START]  = load("cf_start", chordChime(new float[]{440.00f, 659.25f, 880.00f, 1108.73f}, 3500f, 0.04f, 0.42f, 0.18f));
        } else if (st == Style.CAROUSEL_3D) {
          ids[st][TICK]   = load("c3_tick",  magneticDetent(470, 195, 22, 0.52f, 1650));
          ids[st][SELECT] = load("c3_sel",   magneticLock());
          ids[st][BACK]   = load("c3_back",  magneticDetent(360, 145, 95, 0.36f, 1200));
          ids[st][OPEN]   = load("c3_open",  glassSweep(165, 540, 210, 0.25f, 1600));
          ids[st][CLOSE]  = load("c3_close", glassSweep(460, 135, 175, 0.23f, 1300));
          ids[st][BUMP]   = load("c3_bump",  magneticDetent(105, 60, 72, 0.55f, 520));
          ids[st][CHIME]  = load("c3_chime", chordChime(new float[]{164.81f, 220.00f, 329.63f, 392.00f, 493.88f}, 1800f, 0.12f, 2.4f, 0.18f));
          ids[st][PAGE]   = load("c3_page",  magneticDetent(320, 160, 42, 0.46f, 1400));
          ids[st][START]  = load("c3_start", magneticLock());
        } else if (st == Style.NOIR) {
          ids[st][TICK]   = load("n_tick",   relayTick(640, 16, 0.48f, 1900));
          ids[st][SELECT] = load("n_sel",    chordChime(new float[]{293.66f, 440.00f}, 1500f, 0.015f, 0.22f, 0.25f));
          ids[st][BACK]   = load("n_back",   relayTick(210, 75, 0.38f, 950));
          ids[st][OPEN]   = load("n_open",   chordChime(new float[]{220.00f, 329.63f}, 1350f, 0.045f, 0.20f, 0.22f));
          ids[st][CLOSE]  = load("n_close",  chordChime(new float[]{329.63f, 196.00f}, 1150f, 0.045f, 0.18f, 0.20f));
          ids[st][BUMP]   = load("n_bump",   creamyBump());
          ids[st][CHIME]  = load("n_chime",  chordChime(new float[]{174.61f, 220.00f, 261.63f, 329.63f, 392.00f}, 1350f, 0.14f, 2.5f, 0.18f));
          ids[st][PAGE]   = load("n_page",   relayTick(460, 26, 0.44f, 1600));
          ids[st][START]  = load("n_start",  chordChime(new float[]{220.00f, 293.66f, 440.00f}, 1600f, 0.04f, 0.38f, 0.22f));
        } else if (st == Style.XMB) {
          // Crisp iconic PS3/PSP XMB short glassy click & serene chime
          ids[st][TICK]   = load("x_tick",   xmbClick(2150, 14, 0.34f));
          ids[st][SELECT] = load("x_sel",    chordChime(new float[]{659.25f, 987.77f, 1318.5f}, 3600f, 0.018f, 0.26f, 0.17f));
          ids[st][BACK]   = load("x_back",   glassDrop(720, 440, 105, 0.22f, 2200));
          ids[st][OPEN]   = load("x_open",   glassSweep(520, 1280, 180, 0.18f, 3000));
          ids[st][CLOSE]  = load("x_close",  glassSweep(1100, 440, 155, 0.16f, 2400));
          ids[st][BUMP]   = load("x_bump",   xmbClick(680, 36, 0.30f));
          ids[st][CHIME]  = load("x_chime",  chordChime(new float[]{329.63f, 440.00f, 554.37f, 659.25f, 987.77f}, 3400f, 0.10f, 2.5f, 0.14f));
          ids[st][PAGE]   = load("x_page",   xmbClick(1750, 18, 0.32f));
          ids[st][START]  = load("x_start",  chordChime(new float[]{523.25f, 783.99f, 1046.5f}, 3800f, 0.03f, 0.45f, 0.18f));
        } else if (st == Style.RETRO) {
          // Warm muffled 16-bit chiptune triangle/pulse synth
          ids[st][TICK]   = load("r_tick",   retroBlip(520, 660, 26, 0.32f, 1850));
          ids[st][SELECT] = load("r_sel",    retroArp(new float[]{523.25f, 659.25f, 783.99f}, 38, 0.28f));
          ids[st][BACK]   = load("r_back",   retroArp(new float[]{523.25f, 392.00f}, 42, 0.26f));
          ids[st][OPEN]   = load("r_open",   retroArp(new float[]{392.00f, 523.25f, 659.25f, 783.99f}, 35, 0.24f));
          ids[st][CLOSE]  = load("r_close",  retroArp(new float[]{659.25f, 523.25f, 392.00f}, 35, 0.22f));
          ids[st][BUMP]   = load("r_bump",   retroBlip(155, 110, 58, 0.38f, 700));
          ids[st][CHIME]  = load("r_chime",  retroArp(new float[]{261.63f, 329.63f, 392.00f, 523.25f, 659.25f, 783.99f}, 85, 0.24f));
          ids[st][PAGE]   = load("r_page",   retroBlip(440, 587, 34, 0.30f, 1750));
          ids[st][START]  = load("r_start",  retroArp(new float[]{523.25f, 659.25f, 783.99f, 1046.5f}, 48, 0.28f));
        } else if (st == Style.APPLE_TV) {
          // Authentic tvOS UI sound effects (downloaded ogg/wav) + airy Apple TV glass swells
          ids[st][TICK]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_nav, 1);
          ids[st][SELECT] = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
          ids[st][BACK]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_back, 1);
          ids[st][OPEN]   = load("atv_open",  glassSweep(340, 740, 155, 0.16f, 2000));
          ids[st][CLOSE]  = load("atv_close", glassSweep(680, 310, 135, 0.15f, 1800));
          ids[st][BUMP]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_bump, 1);
          ids[st][CHIME]  = load("atv_chime", chordChime(new float[]{392.00f, 523.25f, 659.25f, 783.99f}, 2400f, 0.085f, 1.9f, 0.14f));
          ids[st][PAGE]   = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_nav, 1);
          ids[st][START]  = pool.load(app, com.joshclark.vanillaos.R.raw.tvos_click, 1);
        } else { // Style.NORDIC
          // Soft acoustic woodblock / warm marimba & brushed felt
          ids[st][TICK]   = load("d_tick",   woodblock(680, 32, 0.42f));
          ids[st][SELECT] = load("d_sel",    chordChime(new float[]{392.00f, 587.33f}, 1600f, 0.025f, 0.25f, 0.24f));
          ids[st][BACK]   = load("d_back",   woodblock(410, 55, 0.36f));
          ids[st][OPEN]   = load("d_open",   chordChime(new float[]{349.23f, 440.00f, 523.25f}, 1500f, 0.035f, 0.28f, 0.20f));
          ids[st][CLOSE]  = load("d_close",  chordChime(new float[]{523.25f, 392.00f}, 1300f, 0.035f, 0.22f, 0.19f));
          ids[st][BUMP]   = load("d_bump",   creamyBump());
          ids[st][CHIME]  = load("d_chime",  chordChime(new float[]{293.66f, 349.23f, 440.00f, 523.25f, 659.25f}, 1650f, 0.12f, 2.3f, 0.18f));
          ids[st][PAGE]   = load("d_page",   woodblock(540, 40, 0.38f));
          ids[st][START]  = load("d_start",  chordChime(new float[]{392.00f, 493.88f, 587.33f}, 1700f, 0.03f, 0.38f, 0.22f));
        }
      } catch (Throwable ignored) {}
    }).start();
  }

  static void play(int s) { play(s, 1f); }
  static void play(int s, float v) {
    if (pool == null || app == null || s < 0 || s >= COUNT || !Prefs.b(app, "sfx", true)) return;
    int st = Style.current(app);
    if (!loaded[st]) { ensureStyle(st); return; }
    int id = ids[st][s];
    if (id == 0) return;
    float rate = (s == TICK && (st == Style.VANILLA || st == Style.NOIR || st == Style.NORDIC)) ? (0.97f + jitter.nextFloat() * 0.06f) : 1f;
    float vol = st == Style.WII ? Math.min(1f, v * 0.80f) : v;
    pool.play(id, vol, vol, 1, 0, rate);
  }

  /** Manages Wii Menu looping BGM:
   *  - Main Menu grid: 01. Main Menu.mp3 @ 45% volume
   *  - Channel Preview (Wii Menu / Start): 06. Shop Channel Title.mp3 @ 45% volume */
  static synchronized void syncBgm(Context c, boolean active) { syncBgm(c, active, bgmPreview); }
  static synchronized void syncBgm(Context c, boolean active, boolean previewMode) {
    if (c != null && app == null) app = c.getApplicationContext();
    bgmWanted = active;
    bgmPreview = previewMode;
    if (app == null) return;
    boolean wantWii = bgmWanted && Style.current(app) == Style.WII && Prefs.b(app, "bgm", true);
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
          prevBgm = MediaPlayer.create(app, com.joshclark.vanillaos.R.raw.wii_preview_bgm);
          if (prevBgm != null) { prevBgm.setLooping(true); prevBgm.setVolume(0.45f, 0.45f); prevBgm.start(); }
        } catch (Throwable t) { releasePrevBgm(); }
      } else if (!prevBgm.isPlaying()) {
        try { prevBgm.seekTo(0); prevBgm.setVolume(0.45f, 0.45f); prevBgm.start(); } catch (Throwable t) { releasePrevBgm(); }
      }
    } else {
      releasePrevBgm();
      if (mainBgm == null) {
        try {
          mainBgm = MediaPlayer.create(app, com.joshclark.vanillaos.R.raw.wii_bgm);
          if (mainBgm != null) { mainBgm.setLooping(true); mainBgm.setVolume(0.45f, 0.45f); mainBgm.start(); }
        } catch (Throwable t) { releaseMainBgm(); }
      } else if (!mainBgm.isPlaying()) {
        try { mainBgm.setVolume(0.45f, 0.45f); mainBgm.start(); } catch (Throwable t) { releaseMainBgm(); }
      }
    }
  }

  /** Plays 02. Channel Intro.mp3 in full when opening an app in Wii Menu style. */
  static synchronized void playWiiLaunch(Context c) {
    if (c != null && app == null) app = c.getApplicationContext();
    if (app == null || !Prefs.b(app, "sfx", true)) return;
    pauseMp(mainBgm);
    releasePrevBgm();
    releaseIntro();
    try {
      introPlayer = MediaPlayer.create(app, com.joshclark.vanillaos.R.raw.wii_intro);
      if (introPlayer != null) {
        introPlayer.setLooping(false);
        introPlayer.setVolume(0.85f, 0.85f);
        introPlayer.setOnCompletionListener(mp -> releaseIntro());
        introPlayer.start();
      }
    } catch (Throwable t) { releaseIntro(); }
  }

  static void pauseMp(MediaPlayer mp) { if (mp != null) try { if (mp.isPlaying()) mp.pause(); } catch (Throwable ignored) {} }
  static void releaseMainBgm() { if (mainBgm != null) { try { if (mainBgm.isPlaying()) mainBgm.stop(); } catch (Throwable ignored) {} try { mainBgm.release(); } catch (Throwable ignored) {} mainBgm = null; } }
  static void releasePrevBgm() { if (prevBgm != null) { try { if (prevBgm.isPlaying()) prevBgm.stop(); } catch (Throwable ignored) {} try { prevBgm.release(); } catch (Throwable ignored) {} prevBgm = null; } }
  static synchronized void releaseIntro() { if (introPlayer != null) { try { if (introPlayer.isPlaying()) introPlayer.stop(); } catch (Throwable ignored) {} try { introPlayer.release(); } catch (Throwable ignored) {} introPlayer = null; } }
  static synchronized void stopBgm() { releaseMainBgm(); releasePrevBgm(); }

  // ---------- DSP synthesizers ----------

  static void lowPass(float[] buf, float cutoffHz, float q) {
    double w0 = 2.0 * Math.PI * Math.min(cutoffHz, SR * 0.45f) / SR;
    double cos = Math.cos(w0), sin = Math.sin(w0), alpha = sin / (2.0 * q);
    double b0 = (1 - cos) / 2, b1 = 1 - cos, b2 = b0;
    double a0 = 1 + alpha, a1 = -2 * cos, a2 = 1 - alpha;
    b0 /= a0; b1 /= a0; b2 /= a0; a1 /= a0; a2 /= a0;
    double x1 = 0, x2 = 0, y1 = 0, y2 = 0;
    for (int i = 0; i < buf.length; i++) {
      double x0 = buf[i];
      double y0 = b0 * x0 + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2;
      x2 = x1; x1 = x0; y2 = y1; y1 = y0;
      buf[i] = (float) y0;
    }
  }

  static short[] toPcm(float[] buf) {
    short[] o = new short[buf.length];
    for (int i = 0; i < buf.length; i++) o[i] = (short) (Math.max(-1.0, Math.min(1.0, Math.tanh(buf[i]))) * 32767);
    return o;
  }

  static short[] creamyTick(float f0, float f1, int ms, float amp, float lpHz) {
    int n = Math.max(1, (int) (SR * ms / 1000f));
    float[] b = new float[n]; double ph1 = 0, ph2 = 0; Random r = new Random(17);
    for (int i = 0; i < n; i++) {
      float t = i / (float) n, f = f0 + (f1 - f0) * (float) Math.pow(t, 0.65);
      ph1 += 2 * Math.PI * f / SR; ph2 += 2 * Math.PI * (f * 2.15f) / SR;
      double att = Math.min(1.0, i / (SR * 0.0018));
      double body = (Math.sin(ph1) * 0.82 + Math.sin(ph2) * 0.24) * Math.exp(-t * 6.5);
      double stem = (r.nextFloat() * 2 - 1) * Math.exp(-t * 16.0) * 0.45;
      b[i] = (float) ((body + stem) * att * amp);
    }
    lowPass(b, lpHz, 0.85f); lowPass(b, lpHz * 1.15f, 0.707f); return toPcm(b);
  }

  static short[] creamySelect() {
    int n = (int) (SR * 0.13f); float[] b = new float[n]; double p1 = 0, p2 = 0, p3 = 0; Random r = new Random(29);
    int upStart = (int) (SR * 0.022f);
    for (int i = 0; i < n; i++) {
      float t = i / (float) SR, fDown = 340f - 160f * Math.min(1f, t / 0.03f);
      p1 += 2 * Math.PI * fDown / SR;
      double down = (Math.sin(p1) + 0.35 * (r.nextFloat() * 2 - 1) * Math.exp(-t * 180)) * Math.exp(-t * 65) * 0.65;
      double up = 0;
      if (i >= upStart) {
        float tu = (i - upStart) / (float) SR; p2 += 2 * Math.PI * 440.0 / SR; p3 += 2 * Math.PI * 659.25 / SR;
        up = (Math.sin(p2) * 0.65 + Math.sin(p3) * 0.35) * Math.min(1.0, tu / 0.004) * Math.exp(-tu * 26) * 0.45;
      }
      b[i] = (float) (down + up);
    }
    lowPass(b, 1220f, 0.8f); lowPass(b, 1500f, 0.707f); return toPcm(b);
  }

  static short[] creamyBack() {
    int n = (int) (SR * 0.095f); float[] b = new float[n]; double p = 0; Random r = new Random(31);
    for (int i = 0; i < n; i++) {
      float t = i / (float) SR; p += 2 * Math.PI * (250f - 125f * Math.min(1f, t / 0.07f)) / SR;
      b[i] = (float) ((Math.sin(p) * 0.8 + (r.nextFloat() * 2 - 1) * Math.exp(-t * 140) * 0.25) * Math.min(1.0, t / 0.0025) * Math.exp(-t * 34) * 0.58);
    }
    lowPass(b, 900f, 0.75f); return toPcm(b);
  }

  static short[] creamyBump() {
    int n = (int) (SR * 0.07f); float[] b = new float[n]; double p = 0;
    for (int i = 0; i < n; i++) {
      float t = i / (float) SR; p += 2 * Math.PI * (118f - 48f * Math.min(1f, t / 0.06f)) / SR;
      b[i] = (float) (Math.sin(p) * Math.min(1.0, t / 0.004) * Math.exp(-t * 42) * 0.55);
    }
    lowPass(b, 460f, 0.707f); return toPcm(b);
  }

  static short[] creamySwell(boolean up) {
    int n = (int) (SR * 0.17f); float[] b = new float[n]; double p1 = 0, p2 = 0; Random r = new Random(43);
    for (int i = 0; i < n; i++) {
      float u = i / (float) n, f = up ? (230f + 220f * u) : (430f - 210f * u);
      p1 += 2 * Math.PI * f / SR; p2 += 2 * Math.PI * (f * 1.5f) / SR;
      b[i] = (float) ((Math.sin(p1) * 0.55 + Math.sin(p2) * 0.25 + (r.nextFloat() * 2 - 1) * 0.14) * Math.sin(Math.PI * u) * Math.pow(1 - u, 0.5) * 0.34);
    }
    lowPass(b, up ? 1050f : 860f, 0.8f); return toPcm(b);
  }

  static short[] glassDrop(float f0, float f1, int ms, float amp, float lpHz) {
    int n = Math.max(1, (int) (SR * ms / 1000f)); float[] b = new float[n]; double p1 = 0, p2 = 0;
    for (int i = 0; i < n; i++) {
      float u = i / (float) n, f = f0 + (f1 - f0) * u; p1 += 2 * Math.PI * f / SR; p2 += 2 * Math.PI * (f * 2.0f) / SR;
      b[i] = (float) ((Math.sin(p1) + 0.32 * Math.sin(p2)) * Math.min(1.0, i / (SR * 0.003)) * Math.pow(1 - u, 2.4) * amp);
    }
    lowPass(b, lpHz, 0.75f); return toPcm(b);
  }

  static short[] glassSweep(float f0, float f1, int ms, float amp, float lpHz) {
    int n = Math.max(1, (int) (SR * ms / 1000f)); float[] b = new float[n]; double p1 = 0, p2 = 0;
    for (int i = 0; i < n; i++) {
      float u = i / (float) n, f = f0 + (f1 - f0) * (1 - (1 - u) * (1 - u)); p1 += 2 * Math.PI * f / SR; p2 += 2 * Math.PI * (f * 1.5f) / SR;
      b[i] = (float) ((Math.sin(p1) * 0.7 + Math.sin(p2) * 0.35) * Math.sin(Math.PI * u) * Math.pow(1 - u, 0.7) * amp);
    }
    lowPass(b, lpHz, 0.8f); return toPcm(b);
  }

  static short[] magneticDetent(float f0, float f1, int ms, float amp, float lpHz) {
    int n = Math.max(1, (int) (SR * ms / 1000f)); float[] b = new float[n]; double p1 = 0, ps = 0;
    for (int i = 0; i < n; i++) {
      float u = i / (float) n, f = f0 + (f1 - f0) * (float) Math.pow(u, 0.5); p1 += 2 * Math.PI * f / SR; ps += 2 * Math.PI * 135.0 / SR;
      b[i] = (float) ((Math.sin(p1) * 0.7 + Math.sin(ps) * 0.45) * Math.min(1.0, i / (SR * 0.0012)) * Math.exp(-u * 6.0) * amp);
    }
    lowPass(b, lpHz, 0.9f); return toPcm(b);
  }

  static short[] magneticLock() {
    int n = (int) (SR * 0.16f); float[] b = new float[n]; double p1 = 0, p2 = 0, p3 = 0;
    for (int i = 0; i < n; i++) {
      float t = i / (float) SR; p1 += 2 * Math.PI * 165.0 / SR; p2 += 2 * Math.PI * 330.0 / SR; p3 += 2 * Math.PI * 495.0 / SR;
      double click = Math.sin(2 * Math.PI * 520 * t) * Math.exp(-t * 140) * 0.45;
      double body = (Math.sin(p1) * 0.5 + Math.sin(p2) * 0.35 + Math.sin(p3) * 0.25) * Math.exp(-t * 20) * 0.45;
      b[i] = (float) ((click + body) * Math.min(1.0, t / 0.002));
    }
    lowPass(b, 1650f, 0.85f); return toPcm(b);
  }

  static short[] relayTick(float freq, int ms, float amp, float lpHz) {
    int n = Math.max(1, (int) (SR * ms / 1000f)); float[] b = new float[n]; double p = 0; Random r = new Random(53);
    for (int i = 0; i < n; i++) {
      float u = i / (float) n; p += 2 * Math.PI * freq / SR;
      b[i] = (float) (((r.nextFloat() * 2 - 1) * Math.exp(-u * 14.0) * 0.55 + Math.sin(p) * Math.exp(-u * 8.5) * 0.65) * amp);
    }
    lowPass(b, lpHz, 0.8f); return toPcm(b);
  }

  static short[] xmbClick(float freq, int ms, float amp) {
    int n = Math.max(1, (int) (SR * ms / 1000f)); float[] b = new float[n]; double p = 0, p2 = 0;
    for (int i = 0; i < n; i++) {
      float u = i / (float) n; p += 2 * Math.PI * freq / SR; p2 += 2 * Math.PI * (freq * 1.48f) / SR;
      b[i] = (float) ((Math.sin(p) * 0.72 + Math.sin(p2) * 0.28) * Math.min(1.0, i / (SR * 0.0008)) * Math.exp(-u * 9.0) * amp);
    }
    lowPass(b, 3800f, 0.75f); return toPcm(b);
  }

  static short[] retroBlip(float f0, float f1, int ms, float amp, float lpHz) {
    int n = Math.max(1, (int) (SR * ms / 1000f)); float[] b = new float[n]; double ph = 0;
    for (int i = 0; i < n; i++) {
      float u = i / (float) n, f = f0 + (f1 - f0) * u; ph = (ph + f / SR) % 1.0;
      double tri = 4.0 * Math.abs(ph - 0.5) - 1.0;
      double sq = ph < 0.25 ? 0.5 : -0.5;
      b[i] = (float) ((tri * 0.72 + sq * 0.28) * Math.min(1.0, i / (SR * 0.002)) * Math.pow(1 - u, 1.4) * amp);
    }
    lowPass(b, lpHz, 0.8f); return toPcm(b);
  }

  static short[] retroArp(float[] notes, int stepMs, float amp) {
    int step = Math.max(1, (int) (SR * stepMs / 1000f)), n = step * notes.length + (int) (SR * 0.08f);
    float[] b = new float[n]; double ph = 0;
    for (int i = 0; i < n; i++) {
      int k = Math.min(notes.length - 1, i / step);
      float f = notes[k]; ph = (ph + f / SR) % 1.0;
      double tri = 4.0 * Math.abs(ph - 0.5) - 1.0;
      double env = (i >= step * notes.length) ? Math.exp(-(i - step * notes.length) / (SR * 0.03)) : 1.0;
      b[i] = (float) (tri * env * amp);
    }
    lowPass(b, 1950f, 0.75f); return toPcm(b);
  }

  static short[] woodblock(float freq, int ms, float amp) {
    int n = Math.max(1, (int) (SR * ms / 1000f)); float[] b = new float[n]; double p1 = 0, p2 = 0;
    for (int i = 0; i < n; i++) {
      float u = i / (float) n; p1 += 2 * Math.PI * freq / SR; p2 += 2 * Math.PI * (freq * 2.75f) / SR;
      b[i] = (float) ((Math.sin(p1) * 0.82 + Math.sin(p2) * 0.28 * Math.exp(-u * 12)) * Math.min(1.0, i / (SR * 0.0015)) * Math.exp(-u * 7.5) * amp);
    }
    lowPass(b, 1750f, 0.85f); return toPcm(b);
  }

  static short[] chordChime(float[] notes, float lpHz, float stepSec, float durSec, float amp) {
    int n = (int) (SR * durSec); float[] mix = new float[n];
    for (int k = 0; k < notes.length; k++) {
      int st = (int) (SR * stepSec * k);
      for (int i = st; i < n; i++) {
        float t = (i - st) / (float) SR;
        double env = Math.min(1.0, t / 0.012) * Math.exp(-t * (durSec < 0.6f ? 9.5 : 2.3));
        mix[i] += (float) ((Math.sin(2 * Math.PI * notes[k] * t) + 0.25 * Math.sin(4 * Math.PI * notes[k] * t)) * env * amp);
      }
    }
    lowPass(mix, lpHz, 0.75f); return toPcm(mix);
  }

  static int load(String name, short[] pcm) {
    try {
      File f = new File(app.getCacheDir(), "sfx3_" + name + ".wav");
      int d = pcm.length * 2; ByteArrayOutputStream b = new ByteArrayOutputStream(44 + d);
      b.write("RIFF".getBytes()); le(b, 36 + d, 4); b.write("WAVEfmt ".getBytes());
      le(b, 16, 4); le(b, 1, 2); le(b, 1, 2); le(b, SR, 4); le(b, SR * 2, 4); le(b, 2, 2); le(b, 16, 2);
      b.write("data".getBytes()); le(b, d, 4); for (short s : pcm) le(b, s, 2);
      FileOutputStream o = new FileOutputStream(f); o.write(b.toByteArray()); o.close();
      return pool.load(f.getPath(), 1);
    } catch (Exception e) { return 0; }
  }

  static void le(ByteArrayOutputStream b, int v, int n) { for (int i = 0; i < n; i++) b.write((v >> (8 * i)) & 255); }
}
