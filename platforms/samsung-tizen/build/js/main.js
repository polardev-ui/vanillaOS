/* vanillaOS for Samsung Tizen — host: canvas, frame loop, remote keys, lifecycle. Plays the role of MainActivity. */
'use strict';

(function () {
  var cv = document.getElementById('screen');
  var view = null, canvas = null, frameQueued = false, scale = 1, started = false;

  function size() {
    var w = window.innerWidth || 1920, h = window.innerHeight || 1080;
    var fit = Math.min(w / 1920, h / 1080);
    var dpr = Math.min(window.devicePixelRatio || 1, 2);
    var pw = Math.round(1920 * fit * dpr), ph = Math.round(1080 * fit * dpr);
    if (cv.width !== pw || cv.height !== ph) { cv.width = pw; cv.height = ph; }
    cv.style.width = Math.round(1920 * fit) + 'px'; cv.style.height = Math.round(1080 * fit) + 'px';
    scale = pw / 1920;
    if (view) view.onSizeChanged(pw, ph, 0, 0);
  }

  function frame() {
    frameQueued = false;
    if (!view) return;
    try {
      canvas.begin(1);
      view.onDraw(canvas);
    } catch (e) { showError(e); }
  }

  var errShown = 0;
  function showError(e) {
    console.error(e);
    if (errShown++ > 3) return;
    var d = document.getElementById('err');
    d.style.display = 'block';
    d.textContent += (e && (e.stack || e.message) || String(e)).split('\n').slice(0, 4).join('\n') + '\n';
  }
  window.addEventListener('error', function (ev) { showError(ev.error || ev.message); });
  window.addEventListener('unhandledrejection', function (ev) { showError(ev.reason); });

  window.VanillaHost = {
    wake: function () { if (!frameQueued && view) { frameQueued = true; requestAnimationFrame(frame); } },
    toast: function (s) { if (view) view.say(s); },
    prefsChanged: function () {},
    get view() { return view; }
  };

  // ---------------------------------------------------------------- remote keys -> Android key codes
  var TIZEN_KEYS = ['MediaPlayPause', 'MediaPlay', 'MediaPause', 'MediaRewind', 'MediaFastForward', 'ColorF0Red', 'ColorF1Green',
    'ColorF2Yellow', 'ColorF3Blue', 'Info', 'Tools', 'ChannelUp', 'ChannelDown', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'];
  var tizenCodes = {};
  try {
    if (window.tizen && tizen.tvinputdevice) {
      TIZEN_KEYS.forEach(function (k) { try { tizen.tvinputdevice.registerKey(k); } catch (e) {} });
      tizen.tvinputdevice.getSupportedKeys().forEach(function (k) { tizenCodes[k.code] = k.name; });
    }
  } catch (e) {}
  var K = KeyEvent;
  function mapKey(ev) {
    var c = ev.keyCode, n = tizenCodes[c];
    switch (c) {
      case 37: return K.KEYCODE_DPAD_LEFT;
      case 38: return K.KEYCODE_DPAD_UP;
      case 39: return K.KEYCODE_DPAD_RIGHT;
      case 40: return K.KEYCODE_DPAD_DOWN;
      case 13: case 32: return K.KEYCODE_DPAD_CENTER;
      case 10009: case 27: case 8: return K.KEYCODE_BACK;
      case 10182: return K.KEYCODE_HOME;
      case 77: case 403: case 10135: case 457: return K.KEYCODE_MENU; // M, red, Tools, Info
      case 404: return K.KEYCODE_SETTINGS; // green
      case 10252: case 415: case 19: return K.KEYCODE_MEDIA_PLAY_PAUSE;
      case 412: return K.KEYCODE_MEDIA_REWIND;
      case 417: return K.KEYCODE_MEDIA_FAST_FORWARD;
      case 427: return K.KEYCODE_CHANNEL_UP;
      case 428: return K.KEYCODE_CHANNEL_DOWN;
    }
    if (c >= 48 && c <= 57 && !n) return K['KEYCODE_' + (c - 48)];
    if (n && /^\d$/.test(n)) return K['KEYCODE_' + n];
    return -1;
  }
  var lastKey = 0, repeat = 0;
  document.addEventListener('keydown', function (ev) {
    AudioOut.get(); MediaPlayer.retry();
    var k = mapKey(ev);
    if (k < 0 || !view) return;
    ev.preventDefault();
    repeat = (k === lastKey && ev.repeat) ? repeat + 1 : 0; lastKey = k;
    var t = SystemClock.uptimeMillis();
    var ke = { getKeyCode: function () { return k; }, getRepeatCount: function () { return repeat; }, getAction: function () { return 0; },
      isLongPress: function () { return repeat > 12; }, getEventTime: function () { return t; }, getDownTime: function () { return t; } };
    try {
      view.key(k, ke);
    } catch (e) { showError(e); }
    VanillaHost.wake();
  });
  document.addEventListener('keyup', function () { lastKey = 0; repeat = 0; });

  // ---------------------------------------------------------------- lifecycle
  document.addEventListener('visibilitychange', function () {
    if (!view) return;
    if (document.hidden) view.paused(); else { view.resumed(); VanillaHost.wake(); }
  });
  window.addEventListener('resize', function () { size(); VanillaHost.wake(); });

  function boot() {
    if (started) return; started = true;
    Sys.loadInfo();
    var params = new URLSearchParams(location.search);
    if (params.get('reset') === '1') { try { Object.keys(localStorage).forEach(function (k) { if (k.indexOf('vanilla') === 0 || k.indexOf('settings') === 0) localStorage.removeItem(k); }); } catch (e) {} }
    if (params.get('still') === '1') { Prefs.put(CTX, 'reduced', true); Prefs.put(CTX, 'intro', false); } // test aid: no motion
    if (params.get('style')) { var st = Style.KEYS.indexOf(params.get('style')); if (st >= 0) { Style.set(CTX, st); Prefs.put(CTX, 'onboarding_done', true); } }
    Sys.loadApps().then(function () {
      canvas = new Canvas(cv, 1);
      try {
        view = new VanillaView(CTX);
        size();
        view.resumed();
        var open = params.get('open') || (location.hash || '').slice(1);
        if (open === 'onboarding' && view.onboarding) view.onboarding.start();
        else if (open === 'settings') view.openSettings();
        else if (open === 'cc') view.openCC();
      } catch (e) { showError(e); }
      VanillaHost.wake();
    });
  }

  size();
  var fontsReady = (document.fonts && document.fonts.load) ? Promise.all(['300', '400', '500', '800'].map(function (w) { return document.fonts.load(w + ' 20px Roboto'); }).concat([document.fonts.load('20px DroidSansMono')])) : Promise.resolve();
  Promise.race([fontsReady, new Promise(function (r) { setTimeout(r, 1500); })]).then(boot, boot);
})();
