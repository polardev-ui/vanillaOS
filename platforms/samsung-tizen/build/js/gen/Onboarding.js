// Generated from Onboarding.java by tools/j2js.py — do not edit; put changes in overrides.js.
var Onboarding = (function () {
  const $S = {};
  let STEP_WELCOME = 0, STEP_STYLE = 1, STEP_COMPASS = 2, STEP_PRIVACY = 3, STEP_DONE = 4, STEP_COUNT = 5;
  let OB_BG = (0xFF07080A|0);
  let OB_SURFACE = (0xFF111318|0);
  let OB_SURFACE_ALT = (0xFF181B21|0);
  let OB_BORDER = (0xFF2B3038|0);
  let OB_BORDER_STRONG = (0xFF454B56|0);
  let OB_TEXT = (0xFFF5F6F7|0);
  let OB_DIM = (0xFFA0A6B0|0);
  let OB_FAINT = (0xFF6C727D|0);
  function aCol(argb, a) {
      let alpha = Math.max(0, Math.min(255, $i( ((argb >>> 24) * a))));
      return (alpha << 24) | (argb & 0xFFFFFF);
    }
  function Onboarding(view) {
    const self = this instanceof Onboarding ? this : Object.create(Onboarding.prototype);
    for (const k of $SK) Object.defineProperty(self, k, Object.getOwnPropertyDescriptor($S, k));
    let v = null;
    let active = false, closing = false, testingLive = false;
    let step = STEP_WELCOME;
    let styleZone = 1;
    let stylePicked = 0;
    let styleBtn = 2;
    let compassZone = 1;
    let compassBtn = 1;
    let privZone = 0;
    let privRow = 0;
    let privBtn = 1;
    let doneBtn = 1;
    let pinCompassFirst = true;
    let adBlockOn = true;
    let dnsIdx = 1;
    let limitTracking = true;
    let blockVoiceAds = true;
    let startMs = 0, stepMs = 0;
    let alphaSp = new Spring(1.0, 200, 24, .003);
    let styleScroll = new Spring(0.0, 220, 26, .002);
    let testSp = new Spring(0.0, 240, 26, .003);
    let r = new RectF(), r2 = new RectF(), pvRect = new RectF(210, 128, 1710, 668);
    let clipPath = new Path();
    let pF = new Paint(Paint.ANTI_ALIAS_FLAG), pS = new Paint(Paint.ANTI_ALIAS_FLAG);
    function start() {
        let c = v.ctx();
        active = true;
        closing = false;
        testingLive = false;
        step = STEP_WELCOME;
        startMs = stepMs = SystemClock.uptimeMillis();
        alphaSp.snap(1.0);
        testSp.snap(0.0);

        // Pre-populate from any existing settings on the TV (never clobber existing config!)
        stylePicked = Style.current(c);
        styleScroll.snap(stylePicked);
        styleZone = 1;
        styleBtn = 2;

        let fav = Prefs.list(c, "fav");
        pinCompassFirst = fav.isEmpty() || fav.contains(Sys.COMPASSPLATE_PKG);

        // Ad blocking defaults ON for first install, or reflects existing TV setting if already set
        if (Prefs.has(c, "adblock_on")) {
          adBlockOn = Prefs.b(c, "adblock_on", true);
        } else if (Sys.canWrite(c) && Sys.dnsHost(c).length > 0) {
          adBlockOn = true;
        } else {
          adBlockOn = true; // Default ON
        }
        let existingDns = Sys.canWrite(c) && Sys.dnsHost(c).length > 0
          ? Sys.dnsHost(c)
          : Prefs.s(c, "adblock_provider", Sys.DNS[1][1]);
        dnsIdx = 1;
        for (let i = 1; i < Sys.DNS.length; i++) {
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
    function wantsBgm() {
        return active && !closing && step == STEP_STYLE && stylePicked == Style.WII;
      }
    function goStep(next) {
        step = Math.max(0, Math.min(STEP_COUNT - 1, next));
        stepMs = SystemClock.uptimeMillis();
        testingLive = false;
        testSp.set(0.0);
        if (step == STEP_STYLE) {
          v.tab = 0; v.zone = 1;
          applyPreviewStyle(stylePicked, false);
        } else {
          Sfx.syncBgm(v.ctx(), false, false);
        }
        v.kick();
      }
    function applyPreviewStyle(st, announceSfx) {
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
        if (announceSfx) Sfx.play(Sfx.TICK, .92);
        v.kick();
      }
    function finish() {
        let c = v.ctx();
        // Apply & persist every configured choice alongside existing TV settings
        Style.set(c, stylePicked);
        Prefs.put(c, "adblock_on", adBlockOn);
        Prefs.put(c, "adblock_provider", Sys.DNS[dnsIdx][1]);
        Prefs.put(c, "limit_ad_tracking", limitTracking);
        Prefs.put(c, "novoice", blockVoiceAds);
        Prefs.put(c, "cp_pin_first", pinCompassFirst);

        // Pin Compassplate first if requested (preserving all other user favorites!)
        let fav = Prefs.list(c, "fav");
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
        alphaSp.set(0.0);
        v.loadPrefs();
        v.rebuild();
        v.goHome();
        Sfx.play(Sfx.CHIME);
        v.say("Welcome to vanillaOS");
        v.kick();
      }
    function key(k, e) {
        if (!active || closing) return false;
        let ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
        let back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B;
        let menu = k == KeyEvent.KEYCODE_MENU;
        let dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
        let dy = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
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
            testSp.set(0.0);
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
            testSp.set(0.0);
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
            if (dy > 0) { styleZone = 1; Sfx.play(Sfx.TICK, .85); }
            else if (dx != 0) { applyPreviewStyle((stylePicked + dx + Style.COUNT) % Style.COUNT, true); }
            else if (ok) { enterLiveTest(); }
          } else if (styleZone == 1) { // Style Cards Strip
            if (dx != 0) {
              let nxt = Math.max(0, Math.min(Style.COUNT - 1, stylePicked + dx));
              if (nxt != stylePicked) applyPreviewStyle(nxt, true);
              else Sfx.play(Sfx.BUMP, .55);
            } else if (dy < 0) { styleZone = 0; Sfx.play(Sfx.TICK, .85); }
            else if (dy > 0) { styleZone = 2; styleBtn = 2; Sfx.play(Sfx.TICK, .85); }
            else if (ok) { styleZone = 2; styleBtn = 2; Sfx.play(Sfx.SELECT); }
          } else { // Bottom Action Buttons (0=Back, 1=Test Live, 2=Continue)
            if (dy < 0) { styleZone = 1; Sfx.play(Sfx.TICK, .85); }
            else if (dx != 0) {
              let nb = Math.max(0, Math.min(2, styleBtn + dx));
              if (nb != styleBtn) { styleBtn = nb; Sfx.play(Sfx.TICK, .85); } else Sfx.play(Sfx.BUMP, .55);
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
            if (dy > 0) { compassZone = 1; compassBtn = 1; Sfx.play(Sfx.TICK, .85); }
            else if (ok || dx != 0) { pinCompassFirst = !pinCompassFirst; Sfx.play(Sfx.SELECT); }
          } else {
            if (dy < 0) { compassZone = 0; Sfx.play(Sfx.TICK, .85); }
            else if (dx != 0) {
              let nb = Math.max(0, Math.min(1, compassBtn + dx));
              if (nb != compassBtn) { compassBtn = nb; Sfx.play(Sfx.TICK, .85); } else Sfx.play(Sfx.BUMP, .55);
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
                Sfx.play(Sfx.TICK, .85);
              } else Sfx.play(Sfx.BUMP, .55);
            } else if (dy > 0) {
              if (privRow < 3) {
                privRow++;
                if (privRow == 1 && !adBlockOn) privRow = 2;
                Sfx.play(Sfx.TICK, .85);
              } else { privZone = 1; privBtn = 1; Sfx.play(Sfx.TICK, .85); }
            } else if (ok || dx != 0) {
              if (privRow == 0) { adBlockOn = !adBlockOn; Sfx.play(Sfx.SELECT); }
              else if (privRow == 1 && adBlockOn) {
                let stepDir = dx < 0 ? -1 : 1;
                let count = Sys.DNS.length - 1; // 1..count
                dnsIdx = 1 + ((dnsIdx - 1 + stepDir + count) % count);
                Sfx.play(Sfx.TICK, .92);
              } else if (privRow == 2) { limitTracking = !limitTracking; Sfx.play(Sfx.SELECT); }
              else if (privRow == 3) { blockVoiceAds = !blockVoiceAds; Sfx.play(Sfx.SELECT); }
            }
          } else {
            if (dy < 0) { privZone = 0; privRow = 3; Sfx.play(Sfx.TICK, .85); }
            else if (dx != 0) {
              let nb = Math.max(0, Math.min(1, privBtn + dx));
              if (nb != privBtn) { privBtn = nb; Sfx.play(Sfx.TICK, .85); } else Sfx.play(Sfx.BUMP, .55);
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
            let nb = Math.max(0, Math.min(1, doneBtn + dx));
            if (nb != doneBtn) { doneBtn = nb; Sfx.play(Sfx.TICK, .85); } else Sfx.play(Sfx.BUMP, .55);
          } else if (ok) {
            if (doneBtn == 0) { Sfx.play(Sfx.BACK); goStep(STEP_PRIVACY); }
            else { finish(); }
          }
          v.kick();
          return true;
        }
        return true;
      }
    function enterLiveTest() {
        testingLive = true;
        testSp.set(1.0);
        v.tab = 0;
        v.zone = 1;
        v.focusChanged();
        Sfx.play(Sfx.OPEN);
        v.kick();
      }
    function draw(c) {
        if (!active) return;
        let an = alphaSp.step(v.dt) | styleScroll.step(v.dt) | testSp.step(v.dt);
        if (closing && alphaSp.x < .015) {
          active = false;
          closing = false;
          return;
        }
        if (an) v.anim = true;

        let prevA = v.A;
        let globalA = Math.max(0.0, Math.min(1.0, alphaSp.x));
        let chromeA = globalA * (1.0 - Math.max(0.0, Math.min(1.0, testSp.x)));

        // When testing live fullscreen, show the live VanillaView underneath + sleek top black/white pill
        if (testSp.x > 0.02) {
          let pillA = globalA * Math.max(0.0, Math.min(1.0, testSp.x));
          v.A = pillA;
          let hint = "LIVE PREVIEW  ·  " + Style.name(stylePicked).toUpperCase(Locale.US)
            + "   ·   D-PAD TO TEST   ·   BACK TO SWITCH OR CONTINUE";
          v.pT.setTypeface(v.tMono); v.pT.setTextSize(15); v.pT.setLetterSpacing(.12);
          let pw = v.pT.measureText(hint) + 64;
          r.set(960 - pw / 2.0, 20, 960 + pw / 2.0, 68);
          pF.setColor(aCol((0xEC000000|0), pillA));
          c.drawRoundRect(r, 24, 24, pF);
          pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(2.0); pS.setColor(aCol((0xFFFFFFFF|0), pillA));
          c.drawRoundRect(r, 24, 24, pS);
          v.text(c, hint, 960, r.centerY() + 5, 15, v.tMono, (0xFFFFFFFF|0), 1, .12);
        }

        if (chromeA <= 0.01) {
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
    function drawProgressBar(c, a) {
        // Top subtle monochrome step bar
        let totalW = 340, segW = (totalW - (STEP_COUNT - 1) * 10) / STEP_COUNT, x0 = 960 - totalW / 2.0;
        for (let i = 0; i < STEP_COUNT; i++) {
          r.set(x0 + i * (segW + 10), 42, x0 + i * (segW + 10) + segW, 47);
          pF.setColor(aCol(i <= step ? (0xFFFFFFFF|0) : (0xFF262626|0), a));
          c.drawRoundRect(r, 2.5, 2.5, pF);
        }
        v.text(c, "STEP " + (step + 1) + " OF " + STEP_COUNT, 1844, 52, 14, v.tMono, (0xFF6B6B72|0), 2, .16);
        Gfx.logo(c, 92, 46, 30, aCol((0xFFFFFFFF|0), a * .9), v.pI);
        v.text(c, "vanillaOS", 118, 54, 21, v.tBold, (0xFFFFFFFF|0), 0, -.02);
      }
    function drawWelcome(c, a) {
        let elapsed = (SystemClock.uptimeMillis() - startMs) / 1000.0;
        let logoT = Math.min(1.0, elapsed / 0.95);
        if (logoT < 1.0) v.anim = true;

        Gfx.logoP(c, 960, 306, 204, aCol(OB_TEXT, a), v.pI, VanillaView.ease(logoT));

        // Subtle hero accent + clear hierarchy.
        pF.setColor(aCol(OB_BORDER_STRONG, a));
        c.drawRoundRect(960 - 46, 476, 960 + 46, 482, 3, 3, pF);

        v.text(c, "Welcome to vanillaOS", 960, 556, 76, v.tBold, OB_TEXT, 1, -.035);
        v.text(c, "Created by Josh Clark, powered by your TV's native hardware.", 960, 620, 30, v.tReg, OB_DIM, 1, -.01);

        // Monochrome spec strip with breathing room.
        v.text(c, "NATIVE 60FPS   ·   ZERO BLOAT   ·   PRIVATE BY DEFAULT", 960, 686, 15, v.tMono, OB_FAINT, 1, .22);

        // Primary CTA + quiet instruction.
        drawButton(c, 960 - 180, 768, 360, 76, "Get Started   →", true, a);

        v.text(c, "PRESS OK TO BEGIN SETUP", 960, 918, 14, v.tMono, OB_FAINT, 1, .2);
      }
    function drawStyleStep(c, a) {
        v.text(c, "Choose your home screen style", 960, 100, 46, v.tBold, OB_TEXT, 1, -.03);

        // Real-time LIVE preview viewport rendering the actual VanillaView home screen!
        // Aspect-fit instead of stretching the 1920×1080 scene into a non-16:9 rect.
        let pvScale = Math.min(pvRect.width() / 1920.0, pvRect.height() / 1080.0);
        let pvOffX = pvRect.left + (pvRect.width() - 1920.0 * pvScale) / 2.0;
        let pvOffY = pvRect.top + (pvRect.height() - 1080.0 * pvScale) / 2.0;

        c.save();
        clipPath.reset();
        clipPath.addRoundRect(pvRect, 24, 24, Path.Direction.CW);
        c.clipPath(clipPath);
        pF.setColor(aCol(OB_SURFACE, a));
        c.drawRoundRect(pvRect, 24, 24, pF);       // letterbox/frame backdrop
        c.translate(pvOffX, pvOffY);
        c.scale(pvScale, pvScale);                  // uniform scale, never stretch
        let savedA = v.A;
        v.A = a;
        v.drawScene(c);
        v.A = savedA;
        // Restore shared paint state used by VanillaView.drawScene.
        pF.setShader(null); pF.setStyle(Paint.Style.FILL); pF.setAlpha(255); pF.setColorFilter(null);
        pS.setShader(null); pS.setStyle(Paint.Style.STROKE); pS.setAlpha(255); pS.setColorFilter(null);
        c.restore();

        // Frame border around live preview (crisp white when focused)
        let pvFocused = (styleZone == 0);
        pS.setStyle(Paint.Style.STROKE);
        pS.setStrokeWidth(pvFocused ? 4.0 : 1.8);
        pS.setColor(aCol(pvFocused ? OB_TEXT : OB_BORDER, a));
        c.drawRoundRect(pvRect, 24, 24, pS);

        // Clean monochrome badge inside bottom-right of live preview
        let pvBadge = pvFocused ? "PRESS OK TO TEST DRIVE FULLSCREEN" : ("LIVE PREVIEW  ·  " + Style.name(stylePicked).toUpperCase(Locale.US));
        v.pT.setTypeface(v.tMono); v.pT.setTextSize(13); v.pT.setLetterSpacing(.12);
        let bw = v.pT.measureText(pvBadge) + 32;
        r2.set(pvRect.right - bw - 18, pvRect.bottom - 52, pvRect.right - 18, pvRect.bottom - 16);
        pF.setColor(aCol(pvFocused ? OB_TEXT : (0xDE000000|0), a));
        c.drawRoundRect(r2, 18, 18, pF);
        if (!pvFocused) {
          pS.setStrokeWidth(1.2); pS.setColor(aCol(0x66FFFFFF, a));
          c.drawRoundRect(r2, 18, 18, pS);
        }
        v.text(c, pvBadge, r2.centerX(), r2.centerY() + 4.5, 13, v.tMono, pvFocused ? (0xFF000000|0) : (0xFFFFFFFF|0), 1, .12);

        // Horizontal Style Selector Strip (all 9 styles, centered around styleScroll.x)
        let cardW = 312, cardH = 112, gap = 20, stride = cardW + gap;
        let stripY = 696;
        c.save();
        c.clipRect(80, stripY - 10, 1840, stripY + cardH + 10);
        for (let i = 0; i < Style.COUNT; i++) {
          let cx = 960 + (i - styleScroll.x) * stride;
          if (cx + cardW / 2.0 < 60 || cx - cardW / 2.0 > 1860) continue;
          let sel = (i == stylePicked);
          let foc = (styleZone == 1 && sel);
          r.set(cx - cardW / 2.0, stripY, cx + cardW / 2.0, stripY + cardH);
          pF.setColor(aCol(foc ? OB_TEXT : sel ? OB_SURFACE_ALT : OB_SURFACE, a));
          c.drawRoundRect(r, 18, 18, pF);
          pS.setStrokeWidth(sel ? 2.5 : 1.2);
          pS.setColor(aCol(sel ? OB_TEXT : OB_BORDER, a));
          c.drawRoundRect(r, 18, 18, pS);

          let titleCol = foc ? (0xFF000000|0) : (0xFFFFFFFF|0);
          let subCol = foc ? (0xFF333338|0) : (0xFF8C8C94|0);
          v.text(c, Style.NAMES[i], r.left + 24, r.top + 46, 25, v.tBold, titleCol, 0, -.02);
          v.text(c, v.fit(Style.SUBS[i], cardW - 48, 14, v.tReg, 0), r.left + 24, r.top + 80, 14, v.tReg, subCol, 0, 0);
          if (sel && !foc) {
            pF.setColor(aCol(OB_TEXT, a));
            c.drawCircle(r.right - 22, r.top + 26, 5.0, pF);
          }
        }
        c.restore();

        // Left / right scroll arrows hint on style strip
        if (stylePicked > 0) v.text(c, "‹", 108, stripY + cardH / 2.0 + 14, 42, v.tLight, OB_DIM, 1, 0);
        if (stylePicked < Style.COUNT - 1) v.text(c, "›", 1812, stripY + cardH / 2.0 + 14, 42, v.tLight, OB_DIM, 1, 0);

        // Style description caption
        v.text(c, v.fit(Style.DESCS[stylePicked], 1440, 18, v.tReg, 0), 960, 846, 18, v.tReg, OB_DIM, 1, 0);

        // Bottom Action Bar
        let btnY = 884, btnH = 66;
        drawButton(c, 492, btnY, 190, btnH, "←  Back", styleZone == 2 && styleBtn == 0, a);
        drawButton(c, 704, btnY, 330, btnH, "Test Live Fullscreen", styleZone == 2 && styleBtn == 1, a);
        drawButton(c, 1056, btnY, 372, btnH, "Continue with " + Style.name(stylePicked) + "  →", styleZone == 2 && styleBtn == 2, a);

        v.text(c, "◄ ► SWITCH STYLE   ·   ▲ PREVIEW / TEST LIVE   ·   ▼ ACTIONS", 960, 1004, 13, v.tMono, OB_FAINT, 1, .16);
      }
    function drawCompassStep(c, a) {
        // Centered Emblem + Title
        let iconSize = 104;
        r.set(960 - iconSize / 2.0, 114, 960 + iconSize / 2.0, 114 + iconSize);
        pF.setColor(aCol((0xFF0E0E10|0), a));
        c.drawRoundRect(r, 22, 22, pF);
        pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(2.0); pS.setColor(aCol((0xFFFFFFFF|0), a));
        c.drawRoundRect(r, 22, 22, pS);
        r2.set(r.left + 16, r.top + 16, r.right - 16, r.bottom - 16);
        Gfx.drawCompass(v.ctx(), c, Gfx.compassIcon(v.ctx()), r2, v.pB, null, $i( (255 * a)), SystemClock.uptimeMillis(), v.reduced);
        if (!v.reduced) v.anim = true;

        v.text(c, "INCLUDED WITH VANILLAOS", 960, 260, 14, v.tMono, (0xFF8E8E96|0), 1, .22);
        v.text(c, "Meet Compassplate", 960, 326, 62, v.tBold, (0xFFFFFFFF|0), 1, -.03);
        v.text(c, "Free movies, TV shows, and over 10,000 live TV channels — completely free, zero ads.", 960, 376, 25, v.tReg, (0xFFB8B8C0|0), 1, -.005);

        // 3 Crisp Monochrome Feature Cards
        let feats = [
          ["play", "Movies & TV Shows", "Trending films, complete series, cast info, and instant playback — free."],
          ["tv", "10,000+ Live TV Channels", "Live news, sports, entertainment, and global broadcasts straight on your TV."],
          ["music", "Zero Ads & Built-In Music", "No popups, no subscriptions, and ad-free 320kbps streaming music built in."]
        ];
        let cw = 486, ch = 236, gap = 26, x0 = 960 - (cw * 3 + gap * 2) / 2.0, cy0 = 426;
        for (let i = 0; i < 3; i++) {
          let cx = x0 + i * (cw + gap);
          r.set(cx, cy0, cx + cw, cy0 + ch);
          pF.setColor(aCol(OB_SURFACE, a));
          c.drawRoundRect(r, 20, 20, pF);
          pS.setStrokeWidth(1.5); pS.setColor(aCol(OB_BORDER, a));
          c.drawRoundRect(r, 20, 20, pS);

          // Monochrome icon badge
          r2.set(cx + 28, cy0 + 28, cx + 84, cy0 + 84);
          pF.setColor(aCol(OB_SURFACE_ALT, a));
          c.drawRoundRect(r2, 14, 14, pF);
          Gfx.icon(c, feats[i][0], r2.centerX(), r2.centerY(), 28, aCol((0xFFFFFFFF|0), a), v.pI);

          v.text(c, feats[i][1], cx + 28, cy0 + 132, 26, v.tBold, (0xFFFFFFFF|0), 0, -.02);
          v.drawWrapped(c, feats[i][2], cx + 28, cy0 + 168, cw - 56, 19, 27, v.tReg, (0xFF9A9AA2|0));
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
    function drawPrivacyStep(c, a) {
        v.text(c, "Privacy & Ad Blocking", 960, 140, 56, v.tBold, OB_TEXT, 1, -.03);
        v.text(c, "Ad blocking is enabled by default on this TV to block ads and trackers. Configure your settings per TV below.", 960, 194, 23, v.tReg, OB_DIM, 1, -.005);

        let rx = 240, rw = 1440, rh = 94, gap = 16, y0 = 250;

        // Row 0: Ad Blocking toggle (default ON)
        drawToggleRow(c, rx, y0, rw, rh,
          "Ad Blocking (Default On)",
          "Blocks ads, popups, and telemetry across this TV using encrypted Private DNS",
          adBlockOn, privZone == 0 && privRow == 0, a);

        // Row 1: DNS Ad-Block Provider selector
        let y1 = y0 + (rh + gap);
        let f1 = privZone == 0 && privRow == 1;
        r.set(rx, y1, rx + rw, y1 + rh);
        pF.setColor(aCol(f1 ? OB_TEXT : OB_SURFACE, a * (adBlockOn ? 1.0 : .45)));
        c.drawRoundRect(r, 16, 16, pF);
        pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(f1 ? 2.5 : 1.5);
        pS.setColor(aCol(f1 ? OB_TEXT : OB_BORDER, a * (adBlockOn ? 1.0 : .45)));
        c.drawRoundRect(r, 16, 16, pS);
        let savedA = v.A;
        if (!adBlockOn) v.A = a * 0.42;
        v.text(c, "DNS Ad-Block Provider", rx + 32, y1 + 42, 25, v.tBold, f1 ? (0xFF000000|0) : (0xFFFFFFFF|0), 0, -.015);
        v.text(c, adBlockOn ? ("Hostname: " + Sys.DNS[dnsIdx][1]) : "Turn Ad Blocking on to choose a provider",
          rx + 32, y1 + 72, 16, v.tMono, f1 ? (0xFF333338|0) : (0xFF8C8C94|0), 0, .04);
        let provLabel = adBlockOn ? ("◄   " + Sys.DNS[dnsIdx][0].toUpperCase(Locale.US) + "   ►") : "DISABLED";
        v.text(c, provLabel, rx + rw - 34, y1 + 55, 19, v.tMono, f1 ? (0xFF000000|0) : (0xFFFFFFFF|0), 2, .12);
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
        let permNote = Sys.canWrite(v.ctx())
          ? "SYSTEM PRIVATE DNS PERMISSION GRANTED   ·   APPLIES IMMEDIATELY ON THIS TV"
          : "SAVED LOCALLY TO THIS TV   ·   RUN THE VANILLAOS INSTALLER TO GRANT SYSTEM DNS PERMISSION";
        v.text(c, permNote, 960, 742, 14, v.tMono, (0xFF6E6E76|0), 1, .14);

        // Bottom Actions
        drawButton(c, 690, 826, 210, 68, "←  Back", privZone == 1 && privBtn == 0, a);
        drawButton(c, 924, 826, 306, 68, "Continue  →", privZone == 1 && privBtn == 1, a);

        v.text(c, "▲ ▼ SELECT   ·   OK OR ◄ ► CONFIGURE", 960, 964, 13, v.tMono, (0xFF55555C|0), 1, .16);
      }
    function drawDoneStep(c, a) {
        Gfx.logo(c, 960, 166, 92, aCol((0xFFFFFFFF|0), a), v.pI);
        v.text(c, "You're all set", 960, 274, 60, v.tBold, OB_TEXT, 1, -.03);
        v.text(c, "Your configuration will be saved to this TV alongside any existing settings.", 960, 324, 24, v.tReg, OB_DIM, 1, -.005);

        // Clean monochrome summary card
        let sx = 340, sw = 1240, sy = 374, sh = 384;
        r.set(sx, sy, sx + sw, sy + sh);
        pF.setColor(aCol(OB_SURFACE, a));
        c.drawRoundRect(r, 24, 24, pF);
        pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(1.5); pS.setColor(aCol(OB_BORDER, a));
        c.drawRoundRect(r, 24, 24, pS);

        let rows = [
          ["HOMESCREEN STYLE", Style.NAMES[stylePicked] + "  ·  " + Style.SUBS[stylePicked]],
          ["COMPASSPLATE", pinCompassFirst ? "Pinned first on Home  ·  Free Movies, TV & 10,000+ Live Channels" : "Ready in Apps  ·  Free Movies, TV & 10,000+ Live Channels"],
          ["AD BLOCKING (THIS TV)", adBlockOn ? ("Enabled (Default)  ·  " + Sys.DNS[dnsIdx][0] + " (" + Sys.DNS[dnsIdx][1] + ")") : "Off (Can be re-enabled anytime in Settings)"],
          ["PRIVACY & STORAGE", "Limit Ad Tracking: " + (limitTracking ? "On" : "Off") + "   ·   Block Voice Ads: " + (blockVoiceAds ? "On" : "Off")]
        ];

        for (let i = 0; i < rows.length; i++) {
          let ry = sy + 28 + i * 88;
          if (i > 0) {
            pF.setColor(aCol(OB_BORDER, a));
            c.drawRect(sx + 32, ry - 12, sx + sw - 32, ry - 10.5, pF);
          }
          v.text(c, rows[i][0], sx + 36, ry + 20, 13, v.tMono, (0xFF82828A|0), 0, .16);
          v.text(c, v.fit(rows[i][1], sw - 72, 23, v.tMed, 0), sx + 36, ry + 54, 23, v.tMed, (0xFFFFFFFF|0), 0, -.01);
        }

        drawButton(c, 626, 828, 210, 72, "←  Back", doneBtn == 0, a);
        drawButton(c, 860, 828, 434, 72, "Finish & Launch vanillaOS  →", doneBtn == 1, a);
      }
    function drawToggleRow(c, x, y, w, h, title, sub, on, focused, a) {
        r.set(x, y, x + w, y + h);
        pF.setColor(aCol(focused ? OB_TEXT : OB_SURFACE, a));
        c.drawRoundRect(r, 18, 18, pF);
        pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(focused ? 2.5 : 1.5);
        pS.setColor(aCol(focused ? OB_TEXT : OB_BORDER, a));
        c.drawRoundRect(r, 18, 18, pS);

        v.text(c, title, x + 32, y + 42, 25, v.tBold, focused ? (0xFF000000|0) : (0xFFFFFFFF|0), 0, -.015);
        v.text(c, v.fit(sub, w - 210, 17, v.tReg, 0), x + 32, y + 72, 17, v.tReg, focused ? (0xFF3A3A40|0) : (0xFF8C8C94|0), 0, 0);

        // Pure monochrome white/black pill toggle switch
        let swX = x + w - 104, swY = y + h / 2.0 - 18;
        r2.set(swX, swY, swX + 68, swY + 36);
        let track = focused ? (on ? (0xFF000000|0) : (0xFFD0D0D6|0)) : (on ? (0xFFFFFFFF|0) : (0xFF2A2A30|0));
        let knob = focused ? (on ? (0xFFFFFFFF|0) : (0xFF44444A|0)) : (on ? (0xFF000000|0) : (0xFF888890|0));
        pF.setColor(aCol(track, a));
        c.drawRoundRect(r2, 18, 18, pF);
        pF.setColor(aCol(knob, a));
        c.drawCircle(on ? swX + 49 : swX + 19, y + h / 2.0, 13.0, pF);
      }
    function drawButton(c, x, y, w, h, label, focused, a) {
        r.set(x, y, x + w, y + h);
        pF.setColor(aCol(focused ? OB_TEXT : OB_SURFACE, a));
        c.drawRoundRect(r, 16, 16, pF);
        pS.setStyle(Paint.Style.STROKE);
        pS.setStrokeWidth(focused ? 2.5 : 1.5);
        pS.setColor(aCol(focused ? OB_TEXT : OB_BORDER, a));
        c.drawRoundRect(r, 16, 16, pS);
        v.text(c, label, r.centerX(), r.centerY() + 8, 22, focused ? v.tBold : v.tMed, focused ? (0xFF000000|0) : OB_TEXT, 1, -.01);
      }
    Object.defineProperty(self, "v", {get: () => v, set: (v$) => { v = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "active", {get: () => active, set: (v$) => { active = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "closing", {get: () => closing, set: (v$) => { closing = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "testingLive", {get: () => testingLive, set: (v$) => { testingLive = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "step", {get: () => step, set: (v$) => { step = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "styleZone", {get: () => styleZone, set: (v$) => { styleZone = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "stylePicked", {get: () => stylePicked, set: (v$) => { stylePicked = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "styleBtn", {get: () => styleBtn, set: (v$) => { styleBtn = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "compassZone", {get: () => compassZone, set: (v$) => { compassZone = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "compassBtn", {get: () => compassBtn, set: (v$) => { compassBtn = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "privZone", {get: () => privZone, set: (v$) => { privZone = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "privRow", {get: () => privRow, set: (v$) => { privRow = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "privBtn", {get: () => privBtn, set: (v$) => { privBtn = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "doneBtn", {get: () => doneBtn, set: (v$) => { doneBtn = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pinCompassFirst", {get: () => pinCompassFirst, set: (v$) => { pinCompassFirst = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "adBlockOn", {get: () => adBlockOn, set: (v$) => { adBlockOn = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "dnsIdx", {get: () => dnsIdx, set: (v$) => { dnsIdx = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "limitTracking", {get: () => limitTracking, set: (v$) => { limitTracking = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "blockVoiceAds", {get: () => blockVoiceAds, set: (v$) => { blockVoiceAds = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "startMs", {get: () => startMs, set: (v$) => { startMs = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "stepMs", {get: () => stepMs, set: (v$) => { stepMs = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "alphaSp", {get: () => alphaSp, set: (v$) => { alphaSp = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "styleScroll", {get: () => styleScroll, set: (v$) => { styleScroll = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "testSp", {get: () => testSp, set: (v$) => { testSp = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "r", {get: () => r, set: (v$) => { r = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "r2", {get: () => r2, set: (v$) => { r2 = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pvRect", {get: () => pvRect, set: (v$) => { pvRect = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "clipPath", {get: () => clipPath, set: (v$) => { clipPath = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pF", {get: () => pF, set: (v$) => { pF = v$; }, enumerable: true, configurable: true});
    Object.defineProperty(self, "pS", {get: () => pS, set: (v$) => { pS = v$; }, enumerable: true, configurable: true});
    self.start = start;
    self.wantsBgm = wantsBgm;
    self.goStep = goStep;
    self.applyPreviewStyle = applyPreviewStyle;
    self.finish = finish;
    self.key = key;
    self.enterLiveTest = enterLiveTest;
    self.draw = draw;
    self.drawProgressBar = drawProgressBar;
    self.drawWelcome = drawWelcome;
    self.drawStyleStep = drawStyleStep;
    self.drawCompassStep = drawCompassStep;
    self.drawPrivacyStep = drawPrivacyStep;
    self.drawDoneStep = drawDoneStep;
    self.drawToggleRow = drawToggleRow;
    self.drawButton = drawButton;
    {
    v = view;
  }
    return self;
  }
  Object.defineProperty($S, "STEP_WELCOME", {get: () => STEP_WELCOME, set: (v$) => { STEP_WELCOME = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "STEP_STYLE", {get: () => STEP_STYLE, set: (v$) => { STEP_STYLE = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "STEP_COMPASS", {get: () => STEP_COMPASS, set: (v$) => { STEP_COMPASS = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "STEP_PRIVACY", {get: () => STEP_PRIVACY, set: (v$) => { STEP_PRIVACY = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "STEP_DONE", {get: () => STEP_DONE, set: (v$) => { STEP_DONE = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "STEP_COUNT", {get: () => STEP_COUNT, set: (v$) => { STEP_COUNT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_BG", {get: () => OB_BG, set: (v$) => { OB_BG = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_SURFACE", {get: () => OB_SURFACE, set: (v$) => { OB_SURFACE = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_SURFACE_ALT", {get: () => OB_SURFACE_ALT, set: (v$) => { OB_SURFACE_ALT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_BORDER", {get: () => OB_BORDER, set: (v$) => { OB_BORDER = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_BORDER_STRONG", {get: () => OB_BORDER_STRONG, set: (v$) => { OB_BORDER_STRONG = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_TEXT", {get: () => OB_TEXT, set: (v$) => { OB_TEXT = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_DIM", {get: () => OB_DIM, set: (v$) => { OB_DIM = v$; }, enumerable: true, configurable: true});
  Object.defineProperty($S, "OB_FAINT", {get: () => OB_FAINT, set: (v$) => { OB_FAINT = v$; }, enumerable: true, configurable: true});
  $S.aCol = aCol;
  const $SK = Object.keys($S);
  for (const k of $SK) Object.defineProperty(Onboarding, k, Object.getOwnPropertyDescriptor($S, k));
  return Onboarding;
})();
