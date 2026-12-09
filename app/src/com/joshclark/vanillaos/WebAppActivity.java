package com.joshclark.vanillaos;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.FrameLayout;
import java.util.Locale;

/** Fullscreen chromeless WebView host that runs a web app like an installed Fire TV PWA,
 *  with automatic + toggleable D-pad virtual cursor mode for embedded video players. */
public class WebAppActivity extends Activity {
  FrameLayout root, fsBox;
  WebView web;
  Splash splash;
  CursorOverlay cursor;
  View customView;
  WebChromeClient.CustomViewCallback customCb;
  String url, label, topLevelPlayerUrl;
  boolean hasError, loaded, playerOpen, cursorMode;
  final Handler ui = new Handler(Looper.getMainLooper());

  // D-pad smooth cursor movement state
  int dirX, dirY;
  long moveStartMs;
  boolean moving;
  final Runnable moveTick = new Runnable() {
    @Override public void run() {
      if (!moving || !cursorMode || (dirX == 0 && dirY == 0)) { moving = false; return; }
      long held = SystemClock.uptimeMillis() - moveStartMs;
      float speed = Math.min(28f, 9f + held * 0.032f);
      float sc = Math.max(0.5f, root.getWidth() / 1920f);
      cursor.moveBy(dirX * speed * sc, dirY * speed * sc);
      sendHover(cursor.cx, cursor.cy);
      ui.postDelayed(this, 16);
    }
  };

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    immersive();

    root = new FrameLayout(this);
    root.setBackgroundColor(Color.BLACK);

    web = new WebView(this);
    web.setBackgroundColor(Color.BLACK);
    web.setFocusable(true);
    web.setFocusableInTouchMode(true);
    web.setOverScrollMode(View.OVER_SCROLL_NEVER);
    web.setVerticalScrollBarEnabled(false);
    web.setHorizontalScrollBarEnabled(false);
    // Important: do NOT force LAYER_TYPE_HARDWARE on the WebView. On Fire TV
    // (Amazon WebView/Chromium) that can black out HTML5 video surfaces while audio plays.

    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setUseWideViewPort(true);
    s.setLoadWithOverviewMode(true);
    s.setSupportZoom(false);
    s.setBuiltInZoomControls(false);
    s.setDisplayZoomControls(false);
    s.setCacheMode(WebSettings.LOAD_DEFAULT);
    s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
    s.setJavaScriptCanOpenWindowsAutomatically(false);
    s.setSupportMultipleWindows(true);
    s.setAllowFileAccess(false);
    String ua = s.getUserAgentString();
    if (ua != null) s.setUserAgentString(ua.replace("; wv)", ")").replace("Version/4.0 ", ""));

    CookieManager cm = CookieManager.getInstance();
    cm.setAcceptCookie(true);
    cm.setAcceptThirdPartyCookies(web, true);

    web.addJavascriptInterface(new Bridge(), "__vanilla");

    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
        Uri u = req != null ? req.getUrl() : null;
        boolean main = req == null || req.isForMainFrame();
        boolean block = !isAllowedNav(u, main);
        if (!block && main) topLevelPlayerUrl = isCinesrc(u) ? u.toString() : null;
        return block;
      }
      @SuppressWarnings("deprecation")
      @Override public boolean shouldOverrideUrlLoading(WebView v, String u) {
        Uri uri = u != null ? Uri.parse(u) : null;
        boolean block = !isAllowedNav(uri, true);
        if (!block) topLevelPlayerUrl = isCinesrc(uri) ? u : null;
        return block;
      }
      @Override public void onPageStarted(WebView v, String u, Bitmap fav) {
        hasError = false;
        boolean topPlayer = topLevelPlayerUrl != null && topLevelPlayerUrl.equals(u);
        playerOpen = topPlayer;
        if (!topPlayer && cursorMode) setCursorMode(false, false);
        // Don't auto-show cursor overlay on top-level player: overlays can black out video on Fire TV.
        if (topPlayer && cursorMode) setCursorMode(false, false);
        if (!loaded) splash.setState(0, null);
      }
      @Override public void onPageFinished(WebView v, String u) {
        CookieManager.getInstance().flush();
        installPlayerObserver();
        installCompassplateFixes();
        if (!hasError) {
          loaded = true;
          splash.hide();
          web.requestFocus();
        }
      }
      @Override public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
        if (req != null && req.isForMainFrame()) {
          hasError = true;
          String msg = err != null && err.getDescription() != null ? err.getDescription().toString() : "Network error";
          splash.setState(2, msg);
        }
      }
    });

    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
        return false; // Block all popups and target="_blank" external links
      }
      @Override public void onProgressChanged(WebView v, int p) {
        splash.setProgress(p);
        if (p >= 90 && !hasError) {
          loaded = true;
          splash.hide();
        }
      }
      @Override public void onShowCustomView(View view, CustomViewCallback cb) {
        if (customView != null) { cb.onCustomViewHidden(); return; }
        customView = view;
        customCb = cb;
        fsBox = new FrameLayout(WebAppActivity.this);
        fsBox.setBackgroundColor(Color.BLACK);
        fsBox.addView(view, new FrameLayout.LayoutParams(-1, -1));
        root.addView(fsBox, new FrameLayout.LayoutParams(-1, -1));
        cursor.bringToFront();
        immersive();
      }
      @Override public void onHideCustomView() {
        exitFullscreen();
      }
      @Override public void onPermissionRequest(PermissionRequest req) {
        if (req != null) req.grant(req.getResources());
      }
    });

    root.addView(web, new FrameLayout.LayoutParams(-1, -1));
    splash = new Splash();
    root.addView(splash, new FrameLayout.LayoutParams(-1, -1));
    cursor = new CursorOverlay();
    root.addView(cursor, new FrameLayout.LayoutParams(-1, -1));
    cursor.setVisibility(View.GONE); // keep off the composition path unless active (prevents WebView video black-screen on some GPUs)
    setContentView(root);

    open(getIntent());
  }

  final class Bridge {
    @JavascriptInterface public void onPlayerState(final boolean open) {
      ui.post(() -> {
        playerOpen = open;
        setCursorMode(open, true);
      });
    }
    @JavascriptInterface public void openPlayerUrl(final String playerUrl) {
      ui.post(() -> {
        if (playerUrl == null) return;
        Uri u = Uri.parse(playerUrl);
        String host = u.getHost();
        if (host == null) return;
        host = host.toLowerCase(Locale.US);
        boolean ok = "cinesrc.st".equals(host) || host.endsWith(".cinesrc.st");
        if (!ok) return;
        // Amazon WebView on Fire TV can decode but fail to composite cinesrc video
        // (audio/subtitles play, video black). Open externally in browser as fallback.
        if (isAmazonWebView()) {
          try {
            Intent i = new Intent(Intent.ACTION_VIEW, u);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            // Close the in-page player shell so we don't leave a black overlay behind.
            if (web != null) web.evaluateJavascript("try{if(typeof closePlayer==='function')closePlayer();}catch(e){}", null);
            return;
          } catch (Throwable t) { /* fall through to top-level WebView */ }
        }
        if (topLevelPlayerUrl != null && topLevelPlayerUrl.equals(playerUrl)) return;
        topLevelPlayerUrl = playerUrl;
        playerOpen = true;
        if (web != null) web.loadUrl(playerUrl);
      });
    }
  }

  void installPlayerObserver() {
    if (web == null) return;
    String js = "(function(){"
      + "var el=document.getElementById('tvPlayer');"
      + "var frame=document.getElementById('tvPlayerFrame');"
      + "if(el&&!el.__vObs){el.__vObs=1;"
      + "var report=function(){"
      + "var open=el.classList.contains('open');"
      + "try{window.__vanilla.onPlayerState(open);}catch(e){}"
      + "if(open&&frame){var u=(frame.getAttribute('src')||frame.src||'');"
      + "if(u.indexOf('cinesrc.st/embed/')!==-1){try{window.__vanilla.openPlayerUrl(u);}catch(e){}}}"
      + "};"
      + "new MutationObserver(report).observe(el,{attributes:true,attributeFilter:['class']});"
      + "if(frame){new MutationObserver(function(){if(el.classList.contains('open'))report();}).observe(frame,{attributes:true,attributeFilter:['src']});}"
      + "report();}"
      + "})();";
    web.evaluateJavascript(js, null);
  }

  /** Performance/compat tweaks for compassplate on Fire TV WebView. */
  void installCompassplateFixes() {
    if (web == null) return;
    String js = "(function(){"
      + "if(window.__vanillaFixes)return;window.__vanillaFixes=1;"
      + "try{var st=document.createElement('style');st.textContent='*{animation:none!important;transition:none!important;scroll-behavior:auto!important;backdrop-filter:none!important;-webkit-backdrop-filter:none!important;text-shadow:none!important;box-shadow:none!important;} .skeleton{display:none!important;}';document.head.appendChild(st);}catch(e){}"
      + "try{document.querySelectorAll('img').forEach(function(i){if(!i.loading)i.loading='lazy';i.decoding='async';});}catch(e){}"
      + "})();";
    web.evaluateJavascript(js, null);
  }

  void setCursorMode(boolean on, boolean showHint) {
    if (cursorMode == on) return;
    cursorMode = on;
    stopMove();
    if (on) {
      cursor.setVisibility(View.VISIBLE);
      cursor.center();
      cursor.wake();
      sendHover(cursor.cx, cursor.cy);
      if (showHint) cursor.showPill("CURSOR MODE  ·  OK CLICK  ·  MENU TOGGLE");
    } else {
      cursor.hideCursor();
      if (showHint) {
        cursor.setVisibility(View.VISIBLE);
        cursor.showPill("D-PAD MODE");
      } else {
        cursor.setVisibility(View.GONE);
      }
    }
    cursor.bringToFront();
    cursor.invalidate();
  }

  void stopMove() {
    moving = false;
    dirX = 0;
    dirY = 0;
    ui.removeCallbacks(moveTick);
  }

  View activeTarget() {
    return fsBox != null ? fsBox : web;
  }

  void sendHover(float x, float y) {
    View t = activeTarget();
    if (t == null) return;
    long now = SystemClock.uptimeMillis();
    MotionEvent hv = MotionEvent.obtain(now, now, MotionEvent.ACTION_HOVER_MOVE, x, y, 0);
    hv.setSource(InputDevice.SOURCE_MOUSE);
    t.dispatchGenericMotionEvent(hv);
    hv.recycle();
  }

  void sendClick(float x, float y) {
    View t = activeTarget();
    if (t == null) return;
    cursor.pulseClick();
    long now = SystemClock.uptimeMillis();
    MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
    down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
    t.dispatchTouchEvent(down);
    down.recycle();
    MotionEvent up = MotionEvent.obtain(now, now + 40, MotionEvent.ACTION_UP, x, y, 0);
    up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
    t.dispatchTouchEvent(up);
    up.recycle();
  }

  static boolean isCinesrc(Uri u) {
    if (u == null) return false;
    String host = u.getHost();
    if (host == null) return false;
    host = host.toLowerCase(Locale.US);
    String path = u.getPath() == null ? "" : u.getPath();
    return ("cinesrc.st".equals(host) || host.endsWith(".cinesrc.st")) && path.startsWith("/embed/");
  }

  static boolean isAmazonWebView() {
    try {
      String pkg = WebView.getCurrentWebViewPackage() != null ? WebView.getCurrentWebViewPackage().packageName : "";
      if (pkg != null && pkg.toLowerCase(Locale.US).contains("amazon")) return true;
    } catch (Throwable t) {}
    return Build.MANUFACTURER != null && Build.MANUFACTURER.toLowerCase(Locale.US).contains("amazon");
  }

  /** Allow only compassplate TV web app routes (plus Spotify OAuth and embedded movie/trailer iframes). */
  static boolean isAllowedNav(Uri u, boolean mainFrame) {
    if (u == null) return false;
    String sch = u.getScheme();
    if (!("http".equalsIgnoreCase(sch) || "https".equalsIgnoreCase(sch))) return false;
    String host = u.getHost();
    if (host == null) return false;
    host = host.toLowerCase(Locale.US);
    String path = u.getPath() == null ? "" : u.getPath();
    if (mainFrame) {
      if ("play.wsgpolar.tech".equals(host)) return path.equals("/beta/tv") || path.startsWith("/beta/tv/");
      if ("accounts.spotify.com".equals(host)) return true;
      if (isCinesrc(u)) return true;
      return false;
    }
    if ("play.wsgpolar.tech".equals(host)) return true;
    if ("cinesrc.st".equals(host) || host.endsWith(".cinesrc.st")) return true;
    if (("www.youtube.com".equals(host) || "youtube.com".equals(host) || "www.youtube-nocookie.com".equals(host)) && path.startsWith("/embed/")) return true;
    return false;
  }

  void immersive() {
    getWindow().getDecorView().setSystemUiVisibility(
      View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        | View.SYSTEM_UI_FLAG_FULLSCREEN
        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
  }

  @Override public void onWindowFocusChanged(boolean hasFocus) {
    super.onWindowFocusChanged(hasFocus);
    if (hasFocus) {
      immersive();
      if (web != null && customView == null) web.requestFocus();
    }
  }

  @Override protected void onNewIntent(Intent i) {
    super.onNewIntent(i);
    setIntent(i);
    open(i);
  }

  void open(Intent i) {
    String u = i != null ? i.getStringExtra("url") : null;
    String l = i != null ? i.getStringExtra("label") : null;
    if (u == null || u.isEmpty()) u = Sys.COMPASSPLATE_URL;
    if (l == null || l.isEmpty()) l = "compassplate";
    boolean changed = !u.equals(url);
    url = u;
    label = l;
    if (changed || !loaded || hasError) {
      loaded = false;
      hasError = false;
      playerOpen = false;
      if (cursorMode) setCursorMode(false, false);
      splash.show(label);
      web.loadUrl(url);
    }
    web.requestFocus();
  }

  void exitFullscreen() {
    if (customView == null) return;
    if (fsBox != null) { root.removeView(fsBox); fsBox = null; }
    customView = null;
    if (customCb != null) { try { customCb.onCustomViewHidden(); } catch (Throwable t) {} customCb = null; }
    immersive();
    web.requestFocus();
  }

  @Override public boolean dispatchKeyEvent(KeyEvent e) {
    int k = e.getKeyCode();
    boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
    boolean up = e.getAction() == KeyEvent.ACTION_UP;
    boolean back = k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE || k == KeyEvent.KEYCODE_BUTTON_B;
    boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;

    if (hasError) {
      if (ok) {
        if (up) { hasError = false; loaded = false; splash.show(label); web.loadUrl(url); }
        return true;
      }
      if (back) {
        if (up) finish();
        return true;
      }
      return true;
    }

    // Menu button toggles virtual cursor mode on/off anywhere in the web app
    if (k == KeyEvent.KEYCODE_MENU) {
      if (up) setCursorMode(!cursorMode, true);
      return true;
    }

    if (back) {
      if (up) {
        stopMove();
        if (customView != null) {
          exitFullscreen();
        } else if (topLevelPlayerUrl != null) {
          topLevelPlayerUrl = null;
          playerOpen = false;
          setCursorMode(false, false);
          if (url != null) web.loadUrl(url); else finish();
        } else if (playerOpen) {
          web.evaluateJavascript("var b=document.getElementById('tvPlayerCloseBtn');if(b)b.click();", null);
          playerOpen = false;
          setCursorMode(false, false);
        } else if (cursorMode) {
          setCursorMode(false, true);
        } else if (web.canGoBack()) {
          web.goBack();
        } else {
          finish();
        }
      }
      return true;
    }

    if (cursorMode) {
      int dx = k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : 0;
      int dy = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : 0;
      if (dx != 0 || dy != 0) {
        if (down) {
          cursor.wake();
          if (e.getRepeatCount() == 0) {
            dirX = dx; dirY = dy; moveStartMs = SystemClock.uptimeMillis();
            float sc = Math.max(0.5f, root.getWidth() / 1920f);
            cursor.moveBy(dx * 14f * sc, dy * 14f * sc);
            sendHover(cursor.cx, cursor.cy);
            if (!moving) { moving = true; ui.removeCallbacks(moveTick); ui.postDelayed(moveTick, 16); }
          }
        } else if (up) {
          if (dx != 0 && dirX == dx) dirX = 0;
          if (dy != 0 && dirY == dy) dirY = 0;
          if (dirX == 0 && dirY == 0) stopMove();
        }
        return true;
      }
      if (ok) {
        if (up) {
          cursor.wake();
          sendClick(cursor.cx, cursor.cy);
        }
        return true;
      }
      // Hardware Play/Pause button clicks the center of the video player
      if (k == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || k == KeyEvent.KEYCODE_MEDIA_PLAY || k == KeyEvent.KEYCODE_MEDIA_PAUSE) {
        if (up) sendClick(root.getWidth() * 0.5f, root.getHeight() * 0.5f);
        return true;
      }
    }

    return super.dispatchKeyEvent(e);
  }

  @Override protected void onResume() {
    super.onResume();
    if (web != null) { web.onResume(); web.resumeTimers(); web.requestFocus(); }
    immersive();
  }

  @Override protected void onPause() {
    stopMove();
    if (web != null) web.onPause();
    CookieManager.getInstance().flush();
    super.onPause();
  }

  @Override protected void onDestroy() {
    stopMove();
    exitFullscreen();
    if (web != null) {
      web.stopLoading();
      root.removeView(web);
      web.destroy();
      web = null;
    }
    super.onDestroy();
  }

  /** Virtual pointer ring + mode hint pill drawn above the WebView (and fullscreen video). */
  final class CursorOverlay extends View {
    final Paint pF = new Paint(Paint.ANTI_ALIAS_FLAG), pS = new Paint(Paint.ANTI_ALIAS_FLAG), pT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    final RectF r = new RectF();
    final Typeface tMono = Typeface.MONOSPACE;
    float cx = -1, cy = -1;
    final Spring vis = new Spring(0, 220, 24, .004f), click = new Spring(0, 320, 20, .004f), pillA = new Spring(0, 200, 24, .004f);
    String pillText = "";
    long last;
    final Runnable idleHide = () -> { vis.set(0); invalidate(); };
    final Runnable pillHide = () -> { pillA.set(0); invalidate(); postDelayed(() -> {
      if (!cursorMode && vis.x <= 0.01f && pillA.x <= 0.01f) setVisibility(View.GONE);
    }, 320); };

    CursorOverlay() {
      super(WebAppActivity.this);
      setFocusable(false);
      setClickable(false);
    }

    void center() {
      int w = getWidth() > 0 ? getWidth() : root.getWidth();
      int h = getHeight() > 0 ? getHeight() : root.getHeight();
      cx = (w > 0 ? w : 1920) * 0.5f;
      cy = (h > 0 ? h : 1080) * 0.5f;
    }

    void moveBy(float dx, float dy) {
      if (cx < 0 || cy < 0) center();
      int w = getWidth() > 0 ? getWidth() : 1920;
      int h = getHeight() > 0 ? getHeight() : 1080;
      cx = Math.max(8, Math.min(w - 8, cx + dx));
      cy = Math.max(8, Math.min(h - 8, cy + dy));
      wake();
    }

    void wake() {
      if (!cursorMode) return;
      vis.set(1);
      removeCallbacks(idleHide);
      postDelayed(idleHide, 4200);
      invalidate();
    }

    void hideCursor() {
      removeCallbacks(idleHide);
      vis.set(0);
      invalidate();
      // If no pill is animating, drop the overlay from the view tree to avoid
      // forcing software/hardware composition over WebView video surfaces.
      post(() -> {
        if (!cursorMode && vis.x <= 0.01f && pillA.x <= 0.01f) setVisibility(View.GONE);
      });
    }

    void pulseClick() {
      click.snap(1);
      click.set(0);
      invalidate();
    }

    void showPill(String txt) {
      pillText = txt;
      pillA.set(1);
      removeCallbacks(pillHide);
      postDelayed(pillHide, 2800);
      invalidate();
    }

    @Override protected void onDraw(Canvas c) {
      long now = SystemClock.uptimeMillis();
      float dt = last == 0 ? .016f : Math.min(.05f, (now - last) / 1000f);
      last = now;
      boolean an = vis.step(dt) | click.step(dt) | pillA.step(dt);
      float sc = Math.max(0.5f, getWidth() / 1920f);

      float va = Math.max(0, Math.min(1, vis.x));
      if (va > .01f && cx >= 0 && cy >= 0) {
        float cl = Math.max(0, Math.min(1, click.x));
        float rad = (18f - 4f * cl) * sc;
        int a = (int) (255 * va);

        // Click ripple
        if (cl > .02f) {
          pS.setStyle(Paint.Style.STROKE);
          pS.setStrokeWidth(3f * sc);
          pS.setColor(((int) (200 * cl * va) << 24) | 0x29DFEB);
          c.drawCircle(cx, cy, (18f + (1f - cl) * 26f) * sc, pS);
        }
        // Dark halo for contrast on bright video frames
        pS.setStyle(Paint.Style.STROKE);
        pS.setStrokeWidth(6f * sc);
        pS.setColor(((int) (150 * va) << 24) | 0x000000);
        c.drawCircle(cx, cy, rad, pS);
        // Translucent glass fill
        pF.setColor(((int) (75 * va) << 24) | 0x29DFEB);
        c.drawCircle(cx, cy, rad, pF);
        // Crisp white ring + cyan center dot
        pS.setStrokeWidth(3f * sc);
        pS.setColor((a << 24) | 0xFFFFFF);
        c.drawCircle(cx, cy, rad, pS);
        pF.setColor((a << 24) | 0x29DFEB);
        c.drawCircle(cx, cy, 4f * sc, pF);
      }

      float pa = Math.max(0, Math.min(1, pillA.x));
      if (pa > .01f && !pillText.isEmpty()) {
        c.save(); c.scale(sc, sc);
        pT.setTypeface(tMono); pT.setTextSize(16); pT.setLetterSpacing(.18f); pT.setTextAlign(Paint.Align.CENTER);
        float tw = pT.measureText(pillText) + 56;
        float top = 28 - (1 - pa) * 20;
        r.set(960 - tw / 2, top, 960 + tw / 2, top + 46);
        pF.setColor(((int) (215 * pa) << 24) | 0x0E1413);
        c.drawRoundRect(r, 23, 23, pF);
        pS.setStyle(Paint.Style.STROKE); pS.setStrokeWidth(1.5f);
        pS.setColor(((int) (140 * pa) << 24) | 0x29DFEB);
        c.drawRoundRect(r, 23, 23, pS);
        pT.setColor(((int) (245 * pa) << 24) | 0xFFFFFF);
        c.drawText(pillText, 960, r.centerY() + 6, pT);
        c.restore();
      }

      if (an) postInvalidateOnAnimation();
      else last = 0;
    }
  }

  /** Minimal PWA splash & offline error overlay with the animated compassplate icon. */
  final class Splash extends View {
    final Paint pB = new Paint(Paint.ANTI_ALIAS_FLAG), pF = new Paint(Paint.ANTI_ALIAS_FLAG), pT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    final RectF r = new RectF();
    final Typeface tBold = Gfx.font(800), tMed = Gfx.font(500), tMono = Typeface.MONOSPACE;
    final Spring alpha = new Spring(1, 180, 24, .004f);
    final Bitmap icon;
    String title = "compassplate", errMsg = "";
    int state = 0, prog = 0; // 0 loading, 1 hidden, 2 error
    long last;

    Splash() {
      super(WebAppActivity.this);
      icon = Gfx.compassIcon(WebAppActivity.this);
    }

    void show(String t) {
      title = t; errMsg = ""; state = 0; prog = 12;
      alpha.snap(1); setVisibility(VISIBLE); invalidate();
    }

    void setProgress(int p) {
      if (p > prog) prog = p;
      if (state == 0) invalidate();
    }

    void setState(int st, String msg) {
      state = st; errMsg = msg == null ? "" : msg;
      if (st == 2) { alpha.set(1); setVisibility(VISIBLE); }
      invalidate();
    }

    void hide() {
      if (state == 2) return;
      state = 1; alpha.set(0); invalidate();
    }

    @Override protected void onDraw(Canvas c) {
      long now = SystemClock.uptimeMillis();
      float dt = last == 0 ? .016f : Math.min(.05f, (now - last) / 1000f);
      last = now;
      boolean an = alpha.step(dt);
      float a = Math.max(0, Math.min(1, alpha.x));
      if (state == 1 && a < .01f) { setVisibility(GONE); last = 0; return; }

      float sc = getWidth() / 1920f;
      int ia = (int) (255 * a);
      c.save(); c.scale(sc, sc);

      pF.setColor((ia << 24) | 0x070C0B);
      c.drawRect(0, 0, 1920, 1080, pF);

      r.set(960 - 76, 400 - 76, 960 + 76, 400 + 76);
      Gfx.drawCompass(WebAppActivity.this, c, icon, r, pB, null, ia, now, Prefs.b(WebAppActivity.this, "reduced", false));

      pT.setTextAlign(Paint.Align.CENTER);
      pT.setTypeface(tBold); pT.setTextSize(54); pT.setLetterSpacing(-.03f);
      pT.setColor((ia << 24) | 0xF5F5F5);
      c.drawText(title, 960, 548, pT);

      if (state == 2) {
        pT.setTypeface(tMed); pT.setTextSize(26); pT.setLetterSpacing(0);
        pT.setColor(((int) (ia * .7f) << 24) | 0xFFFFFF);
        c.drawText("Couldn\u2019t load " + title + (errMsg.isEmpty() ? "" : "  \u00b7  " + errMsg), 960, 606, pT);
        pT.setTypeface(tMono); pT.setTextSize(16); pT.setLetterSpacing(.24f);
        pT.setColor(((int) (ia * .55f) << 24) | 0x29DFEB);
        c.drawText("OK  RETRY       BACK  HOME", 960, 668, pT);
      } else {
        float bw = 260, bx = 960 - bw / 2, by = 592;
        pF.setColor(((int) (ia * .16f) << 24) | 0xFFFFFF);
        r.set(bx, by, bx + bw, by + 5); c.drawRoundRect(r, 3, 3, pF);
        float fill = Math.max(.12f, prog / 100f);
        pF.setColor((ia << 24) | 0x29DFEB);
        r.set(bx, by, bx + bw * fill, by + 5); c.drawRoundRect(r, 3, 3, pF);
      }

      c.restore();
      if (an || state == 0 || (state == 2 && !Prefs.b(WebAppActivity.this, "reduced", false))) postInvalidateOnAnimation();
      else last = 0;
    }
  }
}
