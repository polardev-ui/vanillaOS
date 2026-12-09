package com.joshclark.vanillaos;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.KeyEvent;
import java.util.*;

/** First-run monochrome onboarding flow for vanillaOS:
 *  - Pure black (#000000) background, crisp pure white (#FFFFFF) accent
 *  - Step 0: Welcome to vanillaOS (Created by Josh Clark, powered by your TV's native hardware)
 *  - Step 1: Style Picker with real-time live canvas preview + full-screen interactive test drive
 *  - Step 2: Meet Compassplate (Free movies, TV shows, 10,000+ live TV channels, zero ads)
 *  - Step 3: Per-TV Privacy & Ad Blocking (default ON, configurable DNS provider & privacy toggles)
 *  - Step 4: Summary & Finish (saves synchronously to local TV storage alongside existing settings) */
final class Onboarding {
  static final int STEP_WELCOME = 0, STEP_STYLE = 1, STEP_COMPASS = 2, STEP_PRIVACY = 3, STEP_DONE = 4, STEP_COUNT = 5;

  // Onboarding design tokens: softened charcoal + crisp monochrome, shared by every step.
  static final int OB_BG = 0xFF07080A;
  static final int OB_SURFACE = 0xFF111318;
  static final int OB_SURFACE_ALT = 0xFF181B21;
  static final int OB_BORDER = 0xFF2B3038;
  static final int OB_BORDER_STRONG = 0xFF454B56;
  static final int OB_TEXT = 0xFFF5F6F7;
  static final int OB_DIM = 0xFFA0A6B0;
  static final int OB_FAINT = 0xFF6C727D;

  final VanillaView v;
  boolean active, closing, testingLive;
  int step = STEP_WELCOME;

  // Step-specific focus state
  int styleZone = 1;       // 0 = live preview frame, 1 = style cards strip, 2 = bottom buttons
  int stylePicked = 0;     // 0..Style.COUNT-1
  int styleBtn = 2;        // 0 = Back, 1 = Test Live, 2 = Continue
  int compassZone = 1;     // 0 = pin toggle, 1 = bottom buttons
  int compassBtn = 1;      // 0 = Back, 1 = Continue
  int privZone = 0;        // 0 = rows (0..3), 1 = bottom buttons
  int privRow = 0;         // 0 = Ad blocking, 1 = Provider, 2 = Limit tracking, 3 = Voice ads
  int privBtn = 1;         // 0 = Back, 1 = Continue
  int doneBtn = 1;         // 0 = Back, 1 = Finish

  // Draft settings (pre-populated from any existing saved TV settings!)
  boolean pinCompassFirst = true;
  boolean adBlockOn = true;
  int dnsIdx = 1;          // 1 = AdGuard, 2 = Mullvad, 3 = Control D
  boolean limitTracking = true;
  boolean blockVoiceAds = true;

  // Animation springs & timers
  long startMs, stepMs;
  final Spring alphaSp = new Spring(1f, 200, 24, .003f);
  final Spring styleScroll = new Spring(0f, 220, 26, .002f);
  final Spring testSp = new Spring(0f, 240, 26, .003f);

  final RectF r = new RectF(), r2 = new RectF(), pvRect = new RectF(210, 128, 1710, 668);
  final Path clipPath = new Path();
  final Paint pF = new Paint(Paint.ANTI_ALIAS_FLAG), pS = new Paint(Paint.ANTI_ALIAS_FLAG);

  Onboarding(VanillaView view) {
    v = view;
  }

  void start() {
    Context c = v.ctx();
    active = true;
    closing = false;
    testingLive = false;
    step = STEP_WELCOME;
    startMs = stepMs = SystemClock.uptimeMillis();
    alphaSp.snap(1f);
    testSp.snap(0f);

    // Pre-populate from any existing settings on the TV (never clobber existing config!)
    stylePicked = Style.current(c);
    styleScroll.snap(stylePicked);
    styleZone = 1;
    styleBtn = 2;

    ArrayList<String> fav = Prefs.list(c, "fav");
    pinCompassFirst = fav.isEmpty() || fav.contains(Sys.COMPASSPLATE_PKG);

    // Ad blocking defaults ON for first install, or reflects existing TV setting if already set
    if (Prefs.has(c, "adblock_on")) {
      adBlockOn = Prefs.b(c, "adblock_on", true);
    } else if (Sys.canWrite(c) && Sys.dnsHost(c).length() > 0) {
      adBlockOn = true;
    } else {
      adBlockOn = true; // Default ON
    }
    String existingDns = Sys.canWrite(c) && Sys.dnsHost(c).length() > 0
      ? Sys.dnsHost(c)
      : Prefs.s(c, "adblock_provider", Sys.DNS[1][1]);
    dnsIdx = 1;
    for (int i = 1; i < Sys.DNS.length; i++) {
      if (Sys.DNS[i][1].equals(existingDns)) { dnsIdx = i; break; }
    }
    limitTracking = Prefs.has(c, "limit_ad_tracking")
      ? Prefs.b(c, "limit_ad_tracking", true)
      : (!Sys.canWrite(c) || Sys.adLimited(c) || !Prefs.b(c, "onboarding_done", false));
    blockVoiceAds = Prefs.b(c, "novoice", true);

    compassZone = 1; compassBtn = 1;
    privZone = 0; privRow = 0; privBtn = 1;
    doneBtn = 1;

    // Ensure launcher home tab is clean behind live preview
    v.tab = 0;
    v.zone = 1;
    v.overlay = 0;
    v.wiiPrev = null;
    v.wiiPrevP.snap(0);
    Sfx.syncBgm(c, false, false);
    v.kick();
  }

  boolean wantsBgm() {
    return active && !closing && step == STEP_STYLE && stylePicked == Style.WII;
  }

  void goStep(int next) {
    step = Math.max(0, Math.min(STEP_COUNT - 1, next));
    stepMs = SystemClock.uptimeMillis();
    testingLive = false;
    testSp.set(0f);
    if (step == STEP_STYLE) {
      v.tab = 0; v.zone = 1;
      applyPreviewStyle(stylePicked, false);
    } else {
      Sfx.syncBgm(v.ctx(), false, false);
    }
    v.kick();
  }

  void applyPreviewStyle(int st, boolean announceSfx) {
    stylePicked = Math.max(0, Math.min(Style.COUNT - 1, st));
    styleScroll.set(stylePicked);
    Style.set(v.ctx(), stylePicked);
    v.loadPrefs();
    v.tab = 0;
    v.zone = 1;
    v.wiiPrev = null;
    v.wiiPrevP.snap(0);
    v.tvSideOpen = false;
    v.tvSideP.snap(0);
    v.syncCarousel(true);
    v.updateWiiHand(true);
    v.focusChanged();
    Sfx.syncBgm(v.ctx(), v.resumedActive && wantsBgm(), false);
    if (announceSfx) Sfx.play(Sfx.TICK, .92f);
    v.kick();
  }

  void finish() {
    Context c = v.ctx();
    // Apply & persist every configured choice alongside existing TV settings
    Style.set(c, stylePicked);
    Prefs.put(c, "adblock_on", adBlockOn);
    Prefs.put(c, "adblock_provider", Sys.DNS[dnsIdx][1]);
    Prefs.put(c, "limit_ad_tracking", limitTracking);
    Prefs.put(c, "novoice", blockVoiceAds);
    Prefs.put(c, "cp_pin_first", pinCompassFirst);

    // Pin Compassplate first if requested (preserving all other user favorites!)
    ArrayList<String> fav = Prefs.list(c, "fav");
    if (pinCompassFirst) {
      fav.remove(Sys.COMPASSPLATE_PKG);
      fav.add(0, Sys.COMPASSPLATE_PKG);
      Prefs.putList(c, "fav", fav);
      Prefs.put(c, "cp_fav_init", true);
    }

    // Apply system-level DNS ad blocker & ad tracking preference on TV
    Sys.setDns(c, adBlockOn ? Sys.DNS[dnsIdx][1] : "");
    Sys.setAdLimited(c, limitTracking);

    // Mark onboarding completed and flush synchronously to local TV storage
    Prefs.put(c, "onboarding_done", true);
    Prefs.saveLocalState(c);

    closing = true;
    testingLive = false;
    alphaSp.set(0f);
    v.loadPrefs();
    v.rebuild();
    v.goHome();
    Sfx.play(Sfx.CHIME);
    v.say("Welcome to vanillaOS");
    v.kick();
  }

  boolean key(int k, KeyEvent e) {
    if (!active || closing) return false;
    boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
    boolean back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B;
    boolean menu = k == KeyEvent.KEYCODE_MENU;
    int dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
    int dy = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
    if (!(ok || back || menu || dx != 0 || dy != 0)) return false;

    // Interactive Fullscreen Live Style Test Mode!
    if (testingLive) {
      if (back) {
        if (v.wiiPrev != null) {
          v.wiiPrev = null; v.wiiPrevP.set(0); Sfx.syncBgm(v.ctx(), v.resumedActive && wantsBgm(), false); Sfx.play(Sfx.CLOSE); v.kick();
          return true;
        }
        if (v.tvSideOpen) {
          v.tvSideOpen = false; v.tvSideP.set(0); Sfx.play(Sfx.CLOSE); v.kick();
          return true;
        }
        testingLive = false;
        testSp.set(0f);
        styleZone = 2;
        styleBtn = 2; // Highlight "Continue" right after returning from test drive!
        Sfx.play(Sfx.BACK);
        v.kick();
        return true;
      }
      if (ok && !(v.style == Style.WII && v.wiiPrev == null)) {
        if (v.style == Style.WII && v.wiiPrev != null && v.wiiPrevBtn == 0) {
          v.wiiPrev = null; v.wiiPrevP.set(0); Sfx.syncBgm(v.ctx(), v.resumedActive && wantsBgm(), false); Sfx.play(Sfx.CLOSE); v.kick();
          return true;
        }
        Sfx.play(Sfx.SELECT);
        v.say("Live preview  ·  Press BACK to switch style or continue");
        v.kick();
        return true;
      }
      if (menu) {
        testingLive = false;
        testSp.set(0f);
        Sfx.play(Sfx.CLOSE);
        v.kick();
        return true;
      }
      // Forward D-pad directly into the real VanillaView home navigation (clamped to Home tab)!
      v.tab = 0;
      v.key(k, e);
      if (v.tab != 0) { v.tab = 0; v.zone = 1; }
      return true;
    }

    if (step == STEP_WELCOME) {
      if (ok || dx > 0) { Sfx.play(Sfx.SELECT); goStep(STEP_STYLE); }
      return true;
    }

    if (step == STEP_STYLE) {
      if (back) { Sfx.play(Sfx.BACK); goStep(STEP_WELCOME); return true; }
      if (styleZone == 0) { // Live Preview Frame focused
        if (dy > 0) { styleZone = 1; Sfx.play(Sfx.TICK, .85f); }
        else if (dx != 0) { applyPreviewStyle((stylePicked + dx + Style.COUNT) % Style.COUNT, true); }
        else if (ok) { enterLiveTest(); }
      } else if (styleZone == 1) { // Style Cards Strip
        if (dx != 0) {
          int nxt = Math.max(0, Math.min(Style.COUNT - 1, stylePicked + dx));
          if (nxt != stylePicked) applyPreviewStyle(nxt, true);
          else Sfx.play(Sfx.BUMP, .55f);
        } else if (dy < 0) { styleZone = 0; Sfx.play(Sfx.TICK, .85f); }
        else if (dy > 0) { styleZone = 2; styleBtn = 2; Sfx.play(Sfx.TICK, .85f); }
        else if (ok) { styleZone = 2; styleBtn = 2; Sfx.play(Sfx.SELECT); }
      } else { // Bottom Action Buttons (0=Back, 1=Test Live, 2=Continue)
        if (dy < 0) { styleZone = 1; Sfx.play(Sfx.TICK, .85f); }
        else if (dx != 0) {
          int nb = Math.max(0, Math.min(2, styleBtn + dx));
          if (nb != styleBtn) { styleBtn = nb; Sfx.play(Sfx.TICK, .85f); } else Sfx.play(Sfx.BUMP, .55f);
        } else if (ok) {
          if (styleBtn == 0) { Sfx.play(Sfx.BACK); goStep(STEP_WELCOME); }
          else if (styleBtn == 1) { enterLiveTest(); }
          else { Sfx.play(Sfx.SELECT); goStep(STEP_COMPASS); }
        }
      }
      v.kick();
      return true;
    }

    if (step == STEP_COMPASS) {
      if (back) { Sfx.play(Sfx.BACK); goStep(STEP_STYLE); return true; }
      if (compassZone == 0) {
        if (dy > 0) { compassZone = 1; compassBtn = 1; Sfx.play(Sfx.TICK, .85f); }
        else if (ok || dx != 0) { pinCompassFirst = !pinCompassFirst; Sfx.play(Sfx.SELECT); }
      } else {
        if (dy < 0) { compassZone = 0; Sfx.play(Sfx.TICK, .85f); }
        else if (dx != 0) {
          int nb = Math.max(0, Math.min(1, compassBtn + dx));
          if (nb != compassBtn) { compassBtn = nb; Sfx.play(Sfx.TICK, .85f); } else Sfx.play(Sfx.BUMP, .55f);
        } else if (ok) {
          if (compassBtn == 0) { Sfx.play(Sfx.BACK); goStep(STEP_STYLE); }
          else { Sfx.play(Sfx.SELECT); goStep(STEP_PRIVACY); }
        }
      }
      v.kick();
      return true;
    }

    if (step == STEP_PRIVACY) {
      if (back) { Sfx.play(Sfx.BACK); goStep(STEP_COMPASS); return true; }
      if (privZone == 0) {
        if (dy < 0) {
          if (privRow > 0) {
            privRow--;
            if (privRow == 1 && !adBlockOn) privRow = 0;
            Sfx.play(Sfx.TICK, .85f);
          } else Sfx.play(Sfx.BUMP, .55f);
        } else if (dy > 0) {
          if (privRow < 3) {
            privRow++;
            if (privRow == 1 && !adBlockOn) privRow = 2;
            Sfx.play(Sfx.TICK, .85f);
          } else { privZone = 1; privBtn = 1; Sfx.play(Sfx.TICK, .85f); }
        } else if (ok || dx != 0) {
          if (privRow == 0) { adBlockOn = !adBlockOn; Sfx.play(Sfx.SELECT); }
          else if (privRow == 1 && adBlockOn) {
            int stepDir = dx < 0 ? -1 : 1;
            int count = Sys.DNS.length - 1; // 1..count
            dnsIdx = 1 + ((dnsIdx - 1 + stepDir + count) % count);
            Sfx.play(Sfx.TICK, .92f);
          } else if (privRow == 2) { limitTracking = !limitTracking; Sfx.play(Sfx.SELECT); }
          else if (privRow == 3) { blockVoiceAds = !blockVoiceAds; Sfx.play(Sfx.SELECT); }
        }
      } else {
        if (dy < 0) { privZone = 0; privRow = 3; Sfx.play(Sfx.TICK, .85f); }
        else if (dx != 0) {
          int nb = Math.max(0, Math.min(1, privBtn + dx));
          if (nb != privBtn) { privBtn = nb; Sfx.play(Sfx.TICK, .85f); } else Sfx.play(Sfx.BUMP, .55f);
        } else if (ok) {
          if (privBtn == 0) { Sfx.play(Sfx.BACK); goStep(STEP_COMPASS); }
          else { Sfx.play(Sfx.SELECT); goStep(STEP_DONE); }
        }
      }
      v.kick();
      return true;
    }

    if (step == STEP_DONE) {
      if (back) { Sfx.play(Sfx.BACK); goStep(STEP_PRIVACY); return true; }
      if (dx != 0) {
        int nb = Math.max(0, Math.min(1, doneBtn + dx));
        if (nb != doneBtn) { doneBtn = nb; Sfx.play(Sfx.TICK, .85f); } else Sfx.play(Sfx.BUMP, .55f);
      } else if (ok) {
        if (doneBtn == 0) { Sfx.play(Sfx.BACK); goStep(STEP_PRIVACY); }
        else { finish(); }
      }
      v.kick();
      return true;
    }
    return true;
  }

  void enterLiveTest() {
    testingLive = true;
    testSp.set(1f);
    v.tab = 0;
    v.zone = 1;
    v.focusChanged();
    Sfx.play(Sfx.OPEN);
    v.kick();
  }

  /* ---------------- Rendering (refined monochrome, legible hierarchy) ---------------- */
  void draw(Canvas c) {
    if (!active) return;
    boolean an = alphaSp.step(v.dt) | styleScroll.step(v.dt) | testSp.step(v.dt);
    if (closing && alphaSp.x < .015f) {
      active = false;
      closing = false;
      return;
    }
    if (an) v.anim = true;

    float prevA = v.A;
    float globalA = Math.max(0f, Math.min(1f, alphaSp.x));
    float chromeA = globalA * (1f - Math.max(0f, Math.min(1f, testSp.x)));

    // When testing live fullscreen, show the live VanillaView underneath + sleek top black/white pill
    if (testSp.x > 0.02f) {
      float pillA = globalA * Math.max(0f, Math.min(1f, testSp.x));
      v.A = pillA;
      String hint = "LIVE PREVIEW  ·  " + Style.name(stylePicked).toUpperCase(Locale.US)
        + "   ·   D-PAD TO TEST   ·   BACK TO SWITCH OR CONTINUE";
      v.pT.setTypeface(v.tMono); v.pT.setTextSize(15); v.pT.setLetterSpacing(.12f);
      float pw = v.pT.measureText(hint) + 64;
      r.set(960 - pw / 2f, 20, 960 + pw / 2f, 68);
      pF.setColor(aCol(0xEC000000, pillA));
      c.drawRoundRect(r, 24, 24, pF);
      pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(2f); pS.setColor(aCol(0xFFFFFFFF, pillA));
      c.drawRoundRect(r, 24, 24, pS);
      v.text(c, hint, 960, r.centerY() + 5, 15, v.tMono, 0xFFFFFFFF, 1, .12f);
    }

    if (chromeA <= 0.01f) {
      v.A = prevA;
      return;
    }

    // Refined charcoal canvas instead of flat pure black.
    pF.setColor(aCol(OB_BG, chromeA));
    c.drawRect(0, 0, 1920, 1080, pF);

    v.A = chromeA;
    drawProgressBar(c, chromeA);

    switch (step) {
      case STEP_WELCOME: drawWelcome(c, chromeA); break;
      case STEP_STYLE:   drawStyleStep(c, chromeA); break;
      case STEP_COMPASS: drawCompassStep(c, chromeA); break;
      case STEP_PRIVACY: drawPrivacyStep(c, chromeA); break;
      case STEP_DONE:    drawDoneStep(c, chromeA); break;
    }

    v.A = prevA;
  }

  void drawProgressBar(Canvas c, float a) {
    // Top subtle monochrome step bar
    float totalW = 340, segW = (totalW - (STEP_COUNT - 1) * 10) / STEP_COUNT, x0 = 960 - totalW / 2f;
    for (int i = 0; i < STEP_COUNT; i++) {
      r.set(x0 + i * (segW + 10), 42, x0 + i * (segW + 10) + segW, 47);
      pF.setColor(aCol(i <= step ? 0xFFFFFFFF : 0xFF262626, a));
      c.drawRoundRect(r, 2.5f, 2.5f, pF);
    }
    v.text(c, "STEP " + (step + 1) + " OF " + STEP_COUNT, 1844, 52, 14, v.tMono, 0xFF6B6B72, 2, .16f);
    Gfx.logo(c, 92, 46, 30, aCol(0xFFFFFFFF, a * .9f), v.pI);
    v.text(c, "vanillaOS", 118, 54, 21, v.tBold, 0xFFFFFFFF, 0, -.02f);
  }

  void drawWelcome(Canvas c, float a) {
    float elapsed = (SystemClock.uptimeMillis() - startMs) / 1000f;
    float logoT = Math.min(1f, elapsed / 0.95f);
    if (logoT < 1f) v.anim = true;

    Gfx.logoP(c, 960, 306, 204, aCol(OB_TEXT, a), v.pI, VanillaView.ease(logoT));

    // Subtle hero accent + clear hierarchy.
    pF.setColor(aCol(OB_BORDER_STRONG, a));
    c.drawRoundRect(960 - 46, 476, 960 + 46, 482, 3, 3, pF);

    v.text(c, "Welcome to vanillaOS", 960, 556, 76, v.tBold, OB_TEXT, 1, -.035f);
    v.text(c, "Created by Josh Clark, powered by your TV's native hardware.", 960, 620, 30, v.tReg, OB_DIM, 1, -.01f);

    // Monochrome spec strip with breathing room.
    v.text(c, "NATIVE 60FPS   ·   ZERO BLOAT   ·   PRIVATE BY DEFAULT", 960, 686, 15, v.tMono, OB_FAINT, 1, .22f);

    // Primary CTA + quiet instruction.
    drawButton(c, 960 - 180, 768, 360, 76, "Get Started   →", true, a);

    v.text(c, "PRESS OK TO BEGIN SETUP", 960, 918, 14, v.tMono, OB_FAINT, 1, .2f);
  }

  void drawStyleStep(Canvas c, float a) {
    v.text(c, "Choose your home screen style", 960, 100, 46, v.tBold, OB_TEXT, 1, -.03f);

    // Real-time LIVE preview viewport rendering the actual VanillaView home screen!
    // Aspect-fit instead of stretching the 1920×1080 scene into a non-16:9 rect.
    float pvScale = Math.min(pvRect.width() / 1920f, pvRect.height() / 1080f);
    float pvOffX = pvRect.left + (pvRect.width() - 1920f * pvScale) / 2f;
    float pvOffY = pvRect.top + (pvRect.height() - 1080f * pvScale) / 2f;

    c.save();
    clipPath.reset();
    clipPath.addRoundRect(pvRect, 24, 24, Path.Direction.CW);
    c.clipPath(clipPath);
    pF.setColor(aCol(OB_SURFACE, a));
    c.drawRoundRect(pvRect, 24, 24, pF);       // letterbox/frame backdrop
    c.translate(pvOffX, pvOffY);
    c.scale(pvScale, pvScale);                  // uniform scale, never stretch
    float savedA = v.A;
    v.A = a;
    v.drawScene(c);
    v.A = savedA;
    // Restore shared paint state used by VanillaView.drawScene.
    pF.setShader(null); pF.setStyle(Paint.Style.FILL); pF.setAlpha(255); pF.setColorFilter(null);
    pS.setShader(null); pS.setStyle(Paint.Style.STROKE); pS.setAlpha(255); pS.setColorFilter(null);
    c.restore();

    // Frame border around live preview (crisp white when focused)
    boolean pvFocused = (styleZone == 0);
    pS.setStyle(Paint.Style.STROKE);
    pS.setStrokeWidth(pvFocused ? 4f : 1.8f);
    pS.setColor(aCol(pvFocused ? OB_TEXT : OB_BORDER, a));
    c.drawRoundRect(pvRect, 24, 24, pS);

    // Clean monochrome badge inside bottom-right of live preview
    String pvBadge = pvFocused ? "PRESS OK TO TEST DRIVE FULLSCREEN" : ("LIVE PREVIEW  ·  " + Style.name(stylePicked).toUpperCase(Locale.US));
    v.pT.setTypeface(v.tMono); v.pT.setTextSize(13); v.pT.setLetterSpacing(.12f);
    float bw = v.pT.measureText(pvBadge) + 32;
    r2.set(pvRect.right - bw - 18, pvRect.bottom - 52, pvRect.right - 18, pvRect.bottom - 16);
    pF.setColor(aCol(pvFocused ? OB_TEXT : 0xDE000000, a));
    c.drawRoundRect(r2, 18, 18, pF);
    if (!pvFocused) {
      pS.setStrokeWidth(1.2f); pS.setColor(aCol(0x66FFFFFF, a));
      c.drawRoundRect(r2, 18, 18, pS);
    }
    v.text(c, pvBadge, r2.centerX(), r2.centerY() + 4.5f, 13, v.tMono, pvFocused ? 0xFF000000 : 0xFFFFFFFF, 1, .12f);

    // Horizontal Style Selector Strip (all 9 styles, centered around styleScroll.x)
    float cardW = 312, cardH = 112, gap = 20, stride = cardW + gap;
    float stripY = 696;
    c.save();
    c.clipRect(80, stripY - 10, 1840, stripY + cardH + 10);
    for (int i = 0; i < Style.COUNT; i++) {
      float cx = 960 + (i - styleScroll.x) * stride;
      if (cx + cardW / 2f < 60 || cx - cardW / 2f > 1860) continue;
      boolean sel = (i == stylePicked);
      boolean foc = (styleZone == 1 && sel);
      r.set(cx - cardW / 2f, stripY, cx + cardW / 2f, stripY + cardH);
      pF.setColor(aCol(foc ? OB_TEXT : sel ? OB_SURFACE_ALT : OB_SURFACE, a));
      c.drawRoundRect(r, 18, 18, pF);
      pS.setStrokeWidth(sel ? 2.5f : 1.2f);
      pS.setColor(aCol(sel ? OB_TEXT : OB_BORDER, a));
      c.drawRoundRect(r, 18, 18, pS);

      int titleCol = foc ? 0xFF000000 : 0xFFFFFFFF;
      int subCol = foc ? 0xFF333338 : 0xFF8C8C94;
      v.text(c, Style.NAMES[i], r.left + 24, r.top + 46, 25, v.tBold, titleCol, 0, -.02f);
      v.text(c, v.fit(Style.SUBS[i], cardW - 48, 14, v.tReg, 0), r.left + 24, r.top + 80, 14, v.tReg, subCol, 0, 0);
      if (sel && !foc) {
        pF.setColor(aCol(OB_TEXT, a));
        c.drawCircle(r.right - 22, r.top + 26, 5f, pF);
      }
    }
    c.restore();

    // Left / right scroll arrows hint on style strip
    if (stylePicked > 0) v.text(c, "‹", 108, stripY + cardH / 2f + 14, 42, v.tLight, OB_DIM, 1, 0);
    if (stylePicked < Style.COUNT - 1) v.text(c, "›", 1812, stripY + cardH / 2f + 14, 42, v.tLight, OB_DIM, 1, 0);

    // Style description caption
    v.text(c, v.fit(Style.DESCS[stylePicked], 1440, 18, v.tReg, 0), 960, 846, 18, v.tReg, OB_DIM, 1, 0);

    // Bottom Action Bar
    float btnY = 884, btnH = 66;
    drawButton(c, 492, btnY, 190, btnH, "←  Back", styleZone == 2 && styleBtn == 0, a);
    drawButton(c, 704, btnY, 330, btnH, "Test Live Fullscreen", styleZone == 2 && styleBtn == 1, a);
    drawButton(c, 1056, btnY, 372, btnH, "Continue with " + Style.name(stylePicked) + "  →", styleZone == 2 && styleBtn == 2, a);

    v.text(c, "◄ ► SWITCH STYLE   ·   ▲ PREVIEW / TEST LIVE   ·   ▼ ACTIONS", 960, 1004, 13, v.tMono, OB_FAINT, 1, .16f);
  }

  void drawCompassStep(Canvas c, float a) {
    // Centered Emblem + Title
    float iconSize = 104;
    r.set(960 - iconSize / 2f, 114, 960 + iconSize / 2f, 114 + iconSize);
    pF.setColor(aCol(0xFF0E0E10, a));
    c.drawRoundRect(r, 22, 22, pF);
    pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(2f); pS.setColor(aCol(0xFFFFFFFF, a));
    c.drawRoundRect(r, 22, 22, pS);
    r2.set(r.left + 16, r.top + 16, r.right - 16, r.bottom - 16);
    Gfx.drawCompass(v.ctx(), c, Gfx.compassIcon(v.ctx()), r2, v.pB, null, (int) (255 * a), SystemClock.uptimeMillis(), v.reduced);
    if (!v.reduced) v.anim = true;

    v.text(c, "INCLUDED WITH VANILLAOS", 960, 260, 14, v.tMono, 0xFF8E8E96, 1, .22f);
    v.text(c, "Meet Compassplate", 960, 326, 62, v.tBold, 0xFFFFFFFF, 1, -.03f);
    v.text(c, "Free movies, TV shows, and over 10,000 live TV channels — completely free, zero ads.", 960, 376, 25, v.tReg, 0xFFB8B8C0, 1, -.005f);

    // 3 Crisp Monochrome Feature Cards
    String[][] feats = {
      {"play", "Movies & TV Shows", "Trending films, complete series, cast info, and instant playback — free."},
      {"tv", "10,000+ Live TV Channels", "Live news, sports, entertainment, and global broadcasts straight on your TV."},
      {"music", "Zero Ads & Built-In Music", "No popups, no subscriptions, and ad-free 320kbps streaming music built in."}
    };
    float cw = 486, ch = 236, gap = 26, x0 = 960 - (cw * 3 + gap * 2) / 2f, cy0 = 426;
    for (int i = 0; i < 3; i++) {
      float cx = x0 + i * (cw + gap);
      r.set(cx, cy0, cx + cw, cy0 + ch);
      pF.setColor(aCol(OB_SURFACE, a));
      c.drawRoundRect(r, 20, 20, pF);
      pS.setStrokeWidth(1.5f); pS.setColor(aCol(OB_BORDER, a));
      c.drawRoundRect(r, 20, 20, pS);

      // Monochrome icon badge
      r2.set(cx + 28, cy0 + 28, cx + 84, cy0 + 84);
      pF.setColor(aCol(OB_SURFACE_ALT, a));
      c.drawRoundRect(r2, 14, 14, pF);
      Gfx.icon(c, feats[i][0], r2.centerX(), r2.centerY(), 28, aCol(0xFFFFFFFF, a), v.pI);

      v.text(c, feats[i][1], cx + 28, cy0 + 132, 26, v.tBold, 0xFFFFFFFF, 0, -.02f);
      v.drawWrapped(c, feats[i][2], cx + 28, cy0 + 168, cw - 56, 19, 27, v.tReg, 0xFF9A9AA2);
    }

    // Toggle row: Pin Compassplate first
    drawToggleRow(c, 220, 706, 1480, 92,
      "Pin Compassplate first on Home",
      "Places Compassplate at the front of your Favorites row so movies and live TV are one click away",
      pinCompassFirst, compassZone == 0, a);

    // Bottom Actions
    drawButton(c, 690, 856, 210, 68, "←  Back", compassZone == 1 && compassBtn == 0, a);
    drawButton(c, 924, 856, 306, 68, "Continue  →", compassZone == 1 && compassBtn == 1, a);
  }

  void drawPrivacyStep(Canvas c, float a) {
    v.text(c, "Privacy & Ad Blocking", 960, 140, 56, v.tBold, OB_TEXT, 1, -.03f);
    v.text(c, "Ad blocking is enabled by default on this TV to block ads and trackers. Configure your settings per TV below.", 960, 194, 23, v.tReg, OB_DIM, 1, -.005f);

    float rx = 240, rw = 1440, rh = 94, gap = 16, y0 = 250;

    // Row 0: Ad Blocking toggle (default ON)
    drawToggleRow(c, rx, y0, rw, rh,
      "Ad Blocking (Default On)",
      "Blocks ads, popups, and telemetry across this TV using encrypted Private DNS",
      adBlockOn, privZone == 0 && privRow == 0, a);

    // Row 1: DNS Ad-Block Provider selector
    float y1 = y0 + (rh + gap);
    boolean f1 = privZone == 0 && privRow == 1;
    r.set(rx, y1, rx + rw, y1 + rh);
    pF.setColor(aCol(f1 ? OB_TEXT : OB_SURFACE, a * (adBlockOn ? 1f : .45f)));
    c.drawRoundRect(r, 16, 16, pF);
    pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(f1 ? 2.5f : 1.5f);
    pS.setColor(aCol(f1 ? OB_TEXT : OB_BORDER, a * (adBlockOn ? 1f : .45f)));
    c.drawRoundRect(r, 16, 16, pS);
    float savedA = v.A;
    if (!adBlockOn) v.A = a * 0.42f;
    v.text(c, "DNS Ad-Block Provider", rx + 32, y1 + 42, 25, v.tBold, f1 ? 0xFF000000 : 0xFFFFFFFF, 0, -.015f);
    v.text(c, adBlockOn ? ("Hostname: " + Sys.DNS[dnsIdx][1]) : "Turn Ad Blocking on to choose a provider",
      rx + 32, y1 + 72, 16, v.tMono, f1 ? 0xFF333338 : 0xFF8C8C94, 0, .04f);
    String provLabel = adBlockOn ? ("◄   " + Sys.DNS[dnsIdx][0].toUpperCase(Locale.US) + "   ►") : "DISABLED";
    v.text(c, provLabel, rx + rw - 34, y1 + 55, 19, v.tMono, f1 ? 0xFF000000 : 0xFFFFFFFF, 2, .12f);
    v.A = savedA;

    // Row 2: Limit Ad Tracking
    drawToggleRow(c, rx, y0 + 2 * (rh + gap), rw, rh,
      "Limit Ad Tracking",
      "Signals apps on this TV to opt out of personalized ad tracking",
      limitTracking, privZone == 0 && privRow == 2, a);

    // Row 3: Block Voice / Alexa Ads
    drawToggleRow(c, rx, y0 + 3 * (rh + gap), rw, rh,
      "Block Voice / Alexa Ad Prompts",
      "Suppresses sponsored Fire TV prompts when pressing the remote mic key",
      blockVoiceAds, privZone == 0 && privRow == 3, a);

    // Subtle status line
    String permNote = Sys.canWrite(v.ctx())
      ? "SYSTEM PRIVATE DNS PERMISSION GRANTED   ·   APPLIES IMMEDIATELY ON THIS TV"
      : "SAVED LOCALLY TO THIS TV   ·   RUN THE VANILLAOS INSTALLER TO GRANT SYSTEM DNS PERMISSION";
    v.text(c, permNote, 960, 742, 14, v.tMono, 0xFF6E6E76, 1, .14f);

    // Bottom Actions
    drawButton(c, 690, 826, 210, 68, "←  Back", privZone == 1 && privBtn == 0, a);
    drawButton(c, 924, 826, 306, 68, "Continue  →", privZone == 1 && privBtn == 1, a);

    v.text(c, "▲ ▼ SELECT   ·   OK OR ◄ ► CONFIGURE", 960, 964, 13, v.tMono, 0xFF55555C, 1, .16f);
  }

  void drawDoneStep(Canvas c, float a) {
    Gfx.logo(c, 960, 166, 92, aCol(0xFFFFFFFF, a), v.pI);
    v.text(c, "You're all set", 960, 274, 60, v.tBold, OB_TEXT, 1, -.03f);
    v.text(c, "Your configuration will be saved to this TV alongside any existing settings.", 960, 324, 24, v.tReg, OB_DIM, 1, -.005f);

    // Clean monochrome summary card
    float sx = 340, sw = 1240, sy = 374, sh = 384;
    r.set(sx, sy, sx + sw, sy + sh);
    pF.setColor(aCol(OB_SURFACE, a));
    c.drawRoundRect(r, 24, 24, pF);
    pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(1.5f); pS.setColor(aCol(OB_BORDER, a));
    c.drawRoundRect(r, 24, 24, pS);

    String[][] rows = {
      {"HOMESCREEN STYLE", Style.NAMES[stylePicked] + "  ·  " + Style.SUBS[stylePicked]},
      {"COMPASSPLATE", pinCompassFirst ? "Pinned first on Home  ·  Free Movies, TV & 10,000+ Live Channels" : "Ready in Apps  ·  Free Movies, TV & 10,000+ Live Channels"},
      {"AD BLOCKING (THIS TV)", adBlockOn ? ("Enabled (Default)  ·  " + Sys.DNS[dnsIdx][0] + " (" + Sys.DNS[dnsIdx][1] + ")") : "Off (Can be re-enabled anytime in Settings)"},
      {"PRIVACY & STORAGE", "Limit Ad Tracking: " + (limitTracking ? "On" : "Off") + "   ·   Block Voice Ads: " + (blockVoiceAds ? "On" : "Off")}
    };

    for (int i = 0; i < rows.length; i++) {
      float ry = sy + 28 + i * 88;
      if (i > 0) {
        pF.setColor(aCol(OB_BORDER, a));
        c.drawRect(sx + 32, ry - 12, sx + sw - 32, ry - 10.5f, pF);
      }
      v.text(c, rows[i][0], sx + 36, ry + 20, 13, v.tMono, 0xFF82828A, 0, .16f);
      v.text(c, v.fit(rows[i][1], sw - 72, 23, v.tMed, 0), sx + 36, ry + 54, 23, v.tMed, 0xFFFFFFFF, 0, -.01f);
    }

    drawButton(c, 626, 828, 210, 72, "←  Back", doneBtn == 0, a);
    drawButton(c, 860, 828, 434, 72, "Finish & Launch vanillaOS  →", doneBtn == 1, a);
  }

  void drawToggleRow(Canvas c, float x, float y, float w, float h, String title, String sub, boolean on, boolean focused, float a) {
    r.set(x, y, x + w, y + h);
    pF.setColor(aCol(focused ? OB_TEXT : OB_SURFACE, a));
    c.drawRoundRect(r, 18, 18, pF);
    pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(focused ? 2.5f : 1.5f);
    pS.setColor(aCol(focused ? OB_TEXT : OB_BORDER, a));
    c.drawRoundRect(r, 18, 18, pS);

    v.text(c, title, x + 32, y + 42, 25, v.tBold, focused ? 0xFF000000 : 0xFFFFFFFF, 0, -.015f);
    v.text(c, v.fit(sub, w - 210, 17, v.tReg, 0), x + 32, y + 72, 17, v.tReg, focused ? 0xFF3A3A40 : 0xFF8C8C94, 0, 0);

    // Pure monochrome white/black pill toggle switch
    float swX = x + w - 104, swY = y + h / 2f - 18;
    r2.set(swX, swY, swX + 68, swY + 36);
    int track = focused ? (on ? 0xFF000000 : 0xFFD0D0D6) : (on ? 0xFFFFFFFF : 0xFF2A2A30);
    int knob = focused ? (on ? 0xFFFFFFFF : 0xFF44444A) : (on ? 0xFF000000 : 0xFF888890);
    pF.setColor(aCol(track, a));
    c.drawRoundRect(r2, 18, 18, pF);
    pF.setColor(aCol(knob, a));
    c.drawCircle(on ? swX + 49 : swX + 19, y + h / 2f, 13f, pF);
  }

  void drawButton(Canvas c, float x, float y, float w, float h, String label, boolean focused, float a) {
    r.set(x, y, x + w, y + h);
    pF.setColor(aCol(focused ? OB_TEXT : OB_SURFACE, a));
    c.drawRoundRect(r, 16, 16, pF);
    pS.setStyle(Paint.Style.STROKE);
    pS.setStrokeWidth(focused ? 2.5f : 1.5f);
    pS.setColor(aCol(focused ? OB_TEXT : OB_BORDER, a));
    c.drawRoundRect(r, 16, 16, pS);
    v.text(c, label, r.centerX(), r.centerY() + 8, 22, focused ? v.tBold : v.tMed, focused ? 0xFF000000 : OB_TEXT, 1, -.01f);
  }

  static int aCol(int argb, float a) {
    int alpha = Math.max(0, Math.min(255, (int) ((argb >>> 24) * a)));
    return (alpha << 24) | (argb & 0xFFFFFF);
  }
}
