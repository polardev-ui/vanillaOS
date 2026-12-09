/* Samsung Tizen TV Bridge for vanillaOS Web Shell */
(function () {
  try {
    if (window.tizen && tizen.tvinputdevice) {
      ["ColorF0Red", "ColorF1Green", "Tools", "MediaRewind", "MediaFastForward"].forEach((k) => {
        try { tizen.tvinputdevice.registerKey(k); } catch (_) {}
      });
    }
  } catch (_) {}

  window.VanillaPlatform = {
    name: "Samsung Tizen",

    async listApps() {
      const defaults = [
        { id: "web:compassplate", label: "compassplate", sub: "Featured Web App", glyph: "◎", color: "#0e3b43", url: "https://play.wsgpolar.tech/beta/tv" },
        { id: "111299001912", label: "YouTube", sub: "Tizen App", glyph: "▶", color: "#dc2626" },
        { id: "3201907018807", label: "Netflix", sub: "Tizen App", glyph: "N", color: "#b91c1c" },
        { id: "3201910019365", label: "Prime Video", sub: "Tizen App", glyph: "P", color: "#0284c7" },
        { id: "3201901017640", label: "Disney+", sub: "Tizen App", glyph: "D+", color: "#1d4ed8" },
        { id: "3201512006963", label: "Plex", sub: "Media Server", glyph: "▷", color: "#d97706" },
        { id: "3201606009684", label: "Spotify", sub: "Music", glyph: "♫", color: "#16a34a" }
      ];

      if (window.tizen && tizen.application && tizen.application.getAppsInfo) {
        return new Promise((resolve) => {
          tizen.application.getAppsInfo(
            (list) => {
              if (!list || !list.length) { resolve(defaults); return; }
              const out = [defaults[0]];
              for (const app of list) {
                if (!app.show || app.id === "vanillaOS1.Home") continue;
                out.push({
                  id: app.id,
                  label: app.name || app.id,
                  sub: "Samsung Tizen App",
                  glyph: (app.name || "TV").slice(0, 2).toUpperCase(),
                  color: "#1e293b"
                });
              }
              resolve(out.length > 1 ? out.slice(0, 24) : defaults);
            },
            () => resolve(defaults)
          );
        });
      }
      return defaults;
    },

    async launchApp(app) {
      if (app.url) {
        window.location.href = app.url;
        return true;
      }
      if (window.tizen && tizen.application) {
        return new Promise((resolve) => {
          try {
            tizen.application.launch(app.id, () => resolve(true), () => resolve(false));
          } catch (_) { resolve(false); }
        });
      }
      return false;
    }
  };
})();
