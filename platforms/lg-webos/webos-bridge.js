/* LG webOS Luna Service Bridge for vanillaOS Web Shell */
window.VanillaPlatform = {
  name: "LG webOS",

  async listApps() {
    const defaults = [
      { id: "web:compassplate", label: "compassplate", sub: "Featured Web App", glyph: "◎", color: "#0e3b43", url: "https://play.wsgpolar.tech/beta/tv" },
      { id: "youtube.leanback.v4", label: "YouTube", sub: "LG webOS App", glyph: "▶", color: "#dc2626" },
      { id: "netflix", label: "Netflix", sub: "LG webOS App", glyph: "N", color: "#b91c1c" },
      { id: "amazon", label: "Prime Video", sub: "LG webOS App", glyph: "P", color: "#0284c7" },
      { id: "com.disney.disneyplus-prod", label: "Disney+", sub: "LG webOS App", glyph: "D+", color: "#1d4ed8" },
      { id: "cdp-30", label: "Plex", sub: "Media Server", glyph: "▷", color: "#d97706" },
      { id: "com.webos.app.hdmi1", label: "HDMI 1", sub: "TV Input", glyph: "H1", color: "#334155" },
      { id: "com.webos.app.hdmi2", label: "HDMI 2", sub: "TV Input", glyph: "H2", color: "#334155" }
    ];

    if (window.webOS && window.webOS.service) {
      return new Promise((resolve) => {
        try {
          window.webOS.service.request("luna://com.webos.applicationManager", {
            method: "listLaunchPoints",
            parameters: {},
            onSuccess: (res) => {
              const pts = (res && res.launchPoints) || [];
              if (!pts.length) { resolve(defaults); return; }
              const mapped = [defaults[0]];
              for (const lp of pts) {
                if (!lp.id || lp.id === "com.joshclark.vanillaos" || !lp.title) continue;
                mapped.push({
                  id: lp.id,
                  label: lp.title,
                  sub: "LG webOS App",
                  glyph: lp.title.slice(0, 2).toUpperCase(),
                  color: lp.iconColor || "#1e293b"
                });
              }
              resolve(mapped.slice(0, 24));
            },
            onFailure: () => resolve(defaults)
          });
        } catch (_) { resolve(defaults); }
      });
    }
    return defaults;
  },

  async launchApp(app) {
    if (app.url) {
      window.location.href = app.url;
      return true;
    }
    if (window.webOS && window.webOS.service) {
      return new Promise((resolve) => {
        window.webOS.service.request("luna://com.webos.applicationManager", {
          method: "launch",
          parameters: { id: app.id },
          onSuccess: () => resolve(true),
          onFailure: () => resolve(false)
        });
      });
    }
    return false;
  }
};
