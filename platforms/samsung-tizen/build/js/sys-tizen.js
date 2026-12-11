/* vanillaOS for Samsung Tizen — Sys: the device layer (apps, launching, network info).
 * Same function names as Sys in Support.java so the generated UI code calls it unchanged. */
'use strict';

var WebAppActivity = { 'class': 'web' }, InputActivity = { 'class': 'input' };

var Sys = (function () {
  var S = {};
  S.STOCK = [];
  S.OTA = []; S.ALEXA = []; S.METRICS = [];
  S.DNS = [['Off', ''], ['AdGuard', 'dns.adguard-dns.com'], ['Mullvad', 'adblock.dns.mullvad.net'], ['Control D', 'x-oisd.freedns.controld.com']];
  S.COMPASSPLATE_PKG = 'web:compassplate';
  S.COMPASSPLATE_URL = 'https://play.wsgpolar.tech/beta/tv';
  // Samsung app ids for the same favourites the Fire TV build pins
  S.FAVS = [S.COMPASSPLATE_PKG, '3201907018807', '111299001912', '3201910019365', '3201901017640', '3202301029760',
    '3201601007625', '3201807016597', '3201512006963', '3201606009684'];
  var MOCK = [
    ['3201907018807', 'Netflix', 0xFFE50914, 'N'], ['111299001912', 'YouTube', 0xFFFF0033, '▶'], ['3201910019365', 'Prime Video', 0xFF1A98FF, 'prime'],
    ['3201901017640', 'Disney+', 0xFF0E2A6E, 'D+'], ['3202301029760', 'Max', 0xFF002BE7, 'max'], ['3201601007625', 'Hulu', 0xFF1CE783, 'hulu'],
    ['3201807016597', 'Apple TV', 0xFF111111, 'tv'], ['3201512006963', 'Plex', 0xFFE5A00D, '▸'], ['3201606009684', 'Spotify', 0xFF1DB954, '♫'],
    ['org.tizen.browser', 'Internet', 0xFF3D63F5, '◎'], ['3201710015037', 'Samsung TV Plus', 0xFF1428A0, '+'], ['org.tizen.gallery', 'Gallery', 0xFF7E57C2, '▣']
  ];

  var cache = [];
  var onTizen = !!(window.tizen && tizen.application);

  function usageMap() { try { return JSON.parse(_store.getItem('vanilla:$usage') || '{}'); } catch (e) { return {}; } }
  function noteUsed(pkg) { var m = usageMap(); m[pkg] = Date.now(); try { _store.setItem('vanilla:$usage', JSON.stringify(m)); } catch (e) {} }

  function mockIcon(label, color, glyph) {
    var b = new Bitmap(192, 192), x = b.ctx();
    var g = x.createLinearGradient(0, 0, 0, 192); g.addColorStop(0, css(color)); g.addColorStop(1, css(Gfx_shade(color, 0.72)));
    x.fillStyle = g; x.fillRect(0, 0, 192, 192);
    x.fillStyle = '#fff'; x.textAlign = 'center'; x.textBaseline = 'middle';
    x.font = (glyph.length > 2 ? '800 54px' : '800 92px') + ' Roboto, sans-serif';
    x.fillText(glyph, 96, 100);
    return b;
  }
  function Gfx_shade(c, k) { return (0xFF000000 | (Math.round(((c >> 16) & 255) * k) << 16) | (Math.round(((c >> 8) & 255) * k) << 8) | Math.round((c & 255) * k)) >>> 0; }

  function webApps() {
    var cp = new Item();
    cp.kind = 0; cp.id = cp.pkg = S.COMPASSPLATE_PKG; cp.label = 'compassplate'; cp.url = S.COMPASSPLATE_URL;
    cp.tv = true; cp.anim = true; cp.accent = 0xFF29DFEB | 0;
    cp.icon = Gfx.compassIcon(CTX);
    return [cp];
  }
  function finishItem(it) {
    it.wiiCard = null; it.blur = null; it.radBlur = null; it.shader = null; it.iconSh = null; it.bigSh = null;
    try { it.accent = Gfx.dominantColor(it.icon); } catch (e) {}
  }

  /** Loads the TV's app list (and icons) before the UI starts. */
  S.loadApps = function () {
    return new Promise(function (resolve) {
      var out = webApps(), pending = [];
      function done() {
        out.sort(function (a, b) { return a.url ? -1 : b.url ? 1 : a.label.compareToIgnoreCase(b.label); });
        cache = out; resolve(out);
      }
      function addIcon(it, url) {
        pending.push(new Promise(function (res) {
          it.icon = Bitmap.fromUrl(url, function (b) { if (!b) it.icon = null; else finishItem(it); res(); if (window.VanillaHost) VanillaHost.wake(); });
        }));
      }
      if (!onTizen) {
        MOCK.forEach(function (m) { var it = new Item(); it.id = it.pkg = m[0]; it.label = m[1]; it.tv = true; it.icon = mockIcon(m[1], m[2], m[3]); it.accent = m[2] | 0; out.push(it); });
        done(); return;
      }
      try {
        tizen.application.getAppsInfo(function (list) {
          var self = tizen.application.getAppInfo ? (function () { try { return tizen.application.getAppInfo().id; } catch (e) { return ''; } })() : '';
          (list || []).forEach(function (a) {
            if (!a.show || a.id === self || /vanillaOS/i.test(a.id)) return;
            var it = new Item(); it.id = it.pkg = a.id; it.label = a.name || a.id; it.tv = true; it.sys = /^(org\.tizen|com\.samsung)/.test(a.id);
            if (a.iconPath) addIcon(it, a.iconPath.indexOf('://') > 0 ? a.iconPath : 'file://' + a.iconPath);
            out.push(it);
          });
          Promise.race([Promise.all(pending), new Promise(function (r) { setTimeout(r, 2500); })]).then(done);
        }, function () { done(); });
      } catch (e) { done(); }
    });
  };
  S.apps = function () { return cache.slice(); };
  S.webApps = function () { return webApps(); };
  S.inputs = function () { return []; };
  S.usage = function () { var m = new JMap(), u = usageMap(); Object.keys(u).forEach(function (k) { m.put(k, u[k]); }); return m; };
  S.bigBanner = function () { return null; };
  S.thumb = function () { return null; };
  S.recents = function (c) { var u = usageMap(); return Object.keys(u).sort(function (a, b) { return u[b] - u[a]; }).slice(0, 9).map(function (p) { var it = cache.find(function (i) { return i.pkg === p; }); return [p, it ? it.label : p, S.ago(Date.now() - u[p])]; }); };
  S.label = function (pm, p) { var it = cache.find(function (i) { return i.pkg === p; }); return it ? it.label : p; };
  S.isStock = function () { return false; };
  S.state = function () { return -1; };
  S.group = function () { return 'Not on Samsung TV'; };
  S.canWrite = function () { return false; };
  S.dnsHost = function () { return ''; };
  S.dnsName = function (c) {
    var h = Prefs.b(c, 'adblock_on', true) ? Prefs.s(c, 'adblock_provider', S.DNS[1][1]) : '';
    for (var i = 0; i < S.DNS.length; i++) if (S.DNS[i][1] === h) return S.DNS[i][0];
    return h.length === 0 ? 'Off' : h;
  };
  S.dnsProviderName = function (host) { for (var i = 0; i < S.DNS.length; i++) if (S.DNS[i][1] === host) return S.DNS[i][0]; return !host ? 'Off' : host; };
  S.setDns = function (c, host) { Prefs.put(c, 'adblock_on', !!host); if (host) Prefs.put(c, 'adblock_provider', host); return false; };
  S.applySavedPrivacy = function () {};
  S.adLimited = function (c) { return Prefs.b(c, 'limit_ad_tracking', true); };
  S.setAdLimited = function (c, on) { Prefs.put(c, 'limit_ad_tracking', on); return true; };
  S.svcEnabled = function () { return false; };
  S.enableSvc = function () {};
  S.ambientOn = function () { return false; };
  S.setAmbient = function () { return false; };
  S.ip = function () { var n = TizenInfo.wifi && TizenInfo.wifi.ipAddress ? TizenInfo.wifi : TizenInfo.eth; return n && n.ipAddress ? n.ipAddress : 'Unknown'; };
  S.gateway = function () { var n = TizenInfo.wifi && TizenInfo.wifi.ipAddress ? TizenInfo.wifi : TizenInfo.eth; return n ? ((n.gateway || '?') + ' / ' + (n.dns || '?')) : '?'; };
  S.freeMemory = function () { return 0; };
  S.ago = function (ms) { var m = Math.floor(ms / 60000); return m < 1 ? 'now' : m < 60 ? m + ' min ago' : m < 1440 ? Math.floor(m / 60) + ' h ago' : Math.floor(m / 1440) + ' d ago'; };

  function openUrl(url) {
    if (onTizen && window.tizen && tizen.ApplicationControl) {
      try {
        tizen.application.launchAppControl(new tizen.ApplicationControl('http://tizen.org/appcontrol/operation/view', url), null, function () {}, function () { location.href = url; });
        return true;
      } catch (e) {}
    }
    window.open(url, '_blank');
    return true;
  }
  function launchId(id) {
    if (!onTizen) { console.log('[vanillaOS] launch', id); return true; }
    try { tizen.application.launch(id, function () {}, function (e) { console.warn('launch failed', id, e && e.message); if (window.VanillaHost) VanillaHost.toast("Couldn't open that app"); }); return true; }
    catch (e) { return false; }
  }
  S.launch = function (c, it) {
    noteUsed(it.pkg);
    if (it.url != null) return openUrl(it.url);
    return launchId(it.pkg);
  };
  S.openPkg = function (c, pkg) { if (pkg === S.COMPASSPLATE_PKG) return openUrl(S.COMPASSPLATE_URL); noteUsed(pkg); return launchId(pkg); };
  S.startIntent = function (i) {
    if (!i) return false;
    if (i.cls === 'web' && i.extras.url) return openUrl(i.extras.url);
    if (i.pkg) return launchId(i.pkg);
    return false;
  };
  S.start = function (c, i) { return S.startIntent(i); };
  S.hideApp = function () { try { tizen.application.getCurrentApplication().hide(); } catch (e) {} };
  S.stockHome = function () { S.hideApp(); return true; };
  S.fireSettings = function () { return false; };

  /** network + device info for Settings */
  S.loadInfo = function () {
    if (!(window.tizen && tizen.systeminfo)) return;
    var props = { WIFI_NETWORK: 'wifi', ETHERNET_NETWORK: 'eth', NETWORK: 'net', BUILD: 'build', MEMORY: 'mem', STORAGE: 'storage' };
    Object.keys(props).forEach(function (p) {
      try {
        tizen.systeminfo.getPropertyValue(p, function (v) { TizenInfo[props[p]] = v; }, function () {});
        if (p === 'WIFI_NETWORK' || p === 'ETHERNET_NETWORK' || p === 'NETWORK') tizen.systeminfo.addPropertyValueChangeListener(p, function (v) { TizenInfo[props[p]] = v; });
      } catch (e) {}
    });
  };
  return S;
})();
