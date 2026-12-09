/* vanillaOS Shared Web TV Shell — powers LG webOS, Samsung Tizen, and Desktop Browser previews */
(function () {
  const STYLES = [
    { key: "vanilla",       name: "vanillaOS",     sub: "Liquid Glass · Creamy Keyboard" },
    { key: "appletv",       name: "Apple TV",      sub: "tvOS Top Shelf · 3D Parallax" },
    { key: "wii",           name: "Wii Menu",      sub: "Classic 4×3 Channels · Wavy Dock" },
    { key: "carousel_flat", name: "Carousel Flat", sub: "Radial Icon Backdrop · Flat Dock" },
    { key: "carousel_3d",   name: "Carousel 3D",   sub: "Radial Icon Backdrop · 3D Wheel" },
    { key: "noir",          name: "Cinema Noir",   sub: "Editorial Dark · Gold Accent" },
    { key: "xmb",           name: "PS XMB",        sub: "CrossMediaBar · Silk Wave" },
    { key: "retro",         name: "Retro CRT",     sub: "Scanlines · Phosphor Green" },
    { key: "nordic",        name: "Nordic Mist",   sub: "Warm Sand · Terracotta" }
  ];

  const DEFAULT_APPS = [
    { id: "web:compassplate", label: "compassplate", sub: "Featured Web App", glyph: "◎", color: "#0e3b43", url: "https://play.wsgpolar.tech/beta/tv" },
    { id: "youtube",          label: "YouTube",      sub: "Video",            glyph: "▶", color: "#dc2626" },
    { id: "netflix",          label: "Netflix",      sub: "Streaming",        glyph: "N", color: "#b91c1c" },
    { id: "prime",            label: "Prime Video",  sub: "Streaming",        glyph: "P", color: "#0284c7" },
    { id: "disney",           label: "Disney+",      sub: "Streaming",        glyph: "D+", color: "#1d4ed8" },
    { id: "plex",             label: "Plex",         sub: "Media Server",     glyph: "▷", color: "#d97706" }
  ];

  const SIDEBAR_ITEMS = [
    { id: "home",   label: "Home" },
    { id: "styles", label: "Switch Style (9 Themes)" },
    { id: "cp",     label: "Open compassplate" },
    { id: "reload", label: "Reload Apps" }
  ];

  let apps = DEFAULT_APPS.slice();
  let styleKey = localStorage.getItem("vanilla_style") || "appletv";
  let focusZone = "dock"; // "dock" | "sidebar" | "modal"
  let dockIdx = 0;
  let sideIdx = 0;
  let modalIdx = Math.max(0, STYLES.findIndex((s) => s.key === styleKey));
  let toastTimer = null;

  // Lightweight Web Audio creamy/tvOS tactile click synthesizer
  let audioCtx = null;
  function playTick(kind) {
    try {
      const AC = window.AudioContext || window.webkitAudioContext;
      if (!AC) return;
      if (!audioCtx) audioCtx = new AC();
      const now = audioCtx.currentTime;
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      const filt = audioCtx.createBiquadFilter();
      filt.type = "lowpass";
      filt.frequency.value = styleKey === "retro" ? 1600 : styleKey === "appletv" ? 950 : 620;
      osc.type = styleKey === "retro" ? "square" : "triangle";
      osc.frequency.setValueAtTime(kind === "ok" ? 420 : kind === "back" ? 210 : 300, now);
      osc.frequency.exponentialRampToValueAtTime(kind === "ok" ? 180 : 120, now + 0.055);
      gain.gain.setValueAtTime(0.08, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.06);
      osc.connect(filt); filt.connect(gain); gain.connect(audioCtx.destination);
      osc.start(now); osc.stop(now + 0.065);
    } catch (_) {}
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 2200);
  }

  function applyStyle(key) {
    styleKey = key;
    document.body.setAttribute("data-style", key);
    localStorage.setItem("vanilla_style", key);
    const meta = STYLES.find((s) => s.key === key) || STYLES[0];
    document.getElementById("style-pill").textContent = meta.name.toUpperCase();
    renderDock();
  }

  function updateClock() {
    const d = new Date();
    const hh = String(d.getHours()).padStart(2, "0");
    const mm = String(d.getMinutes()).padStart(2, "0");
    const t = `${hh}:${mm}`;
    document.getElementById("clock").textContent = t;
    document.getElementById("side-clock").textContent = t;
    document.getElementById("date").textContent = d.toLocaleDateString(undefined, { weekday: "short", month: "short", day: "numeric" }).toUpperCase();
  }

  function renderDock() {
    const dock = document.getElementById("app-dock");
    dock.innerHTML = "";
    apps.forEach((app, i) => {
      const tile = document.createElement("div");
      tile.className = "app-tile" + (focusZone === "dock" && i === dockIdx ? " focused" : "");
      if (styleKey === "carousel_3d") {
        const diff = i - dockIdx;
        const rot = Math.max(-34, Math.min(34, -diff * 14));
        const yOff = Math.abs(diff) * Math.abs(diff) * 7;
        const sc = i === dockIdx ? 1.15 : Math.max(0.82, 1 - Math.abs(diff) * 0.08);
        tile.style.transform = `translateY(${yOff}px) rotateY(${rot}deg) scale(${sc})`;
      }
      tile.innerHTML = `
        <div class="tile-glyph" style="background:${app.color}">${app.glyph}</div>
        <div class="tile-name">${app.label}</div>
      `;
      tile.addEventListener("click", () => { dockIdx = i; renderDock(); launch(app); });
      dock.appendChild(tile);
    });

    const cur = apps[dockIdx] || apps[0];
    if (cur) {
      document.getElementById("hero-kicker").textContent = cur.url ? "FEATURED WEB APP" : "TOP SHELF";
      document.getElementById("hero-title").textContent = cur.label;
      document.getElementById("hero-meta").textContent = `${cur.sub} · Ready to launch`;
      document.getElementById("backdrop-glow").style.background =
        `radial-gradient(circle, ${cur.color}66 0%, ${cur.color}18 46%, transparent 72%)`;
    }
  }

  function renderSidebar() {
    const sb = document.getElementById("sidebar");
    sb.classList.toggle("hidden", focusZone !== "sidebar");
    const box = document.getElementById("side-items");
    box.innerHTML = "";
    SIDEBAR_ITEMS.forEach((it, i) => {
      const div = document.createElement("div");
      div.className = "side-item" + (focusZone === "sidebar" && i === sideIdx ? " focused" : "");
      div.textContent = it.label;
      box.appendChild(div);
    });
  }

  function renderStyleModal() {
    const modal = document.getElementById("style-modal");
    modal.classList.toggle("hidden", focusZone !== "modal");
    const grid = document.getElementById("style-grid");
    grid.innerHTML = "";
    STYLES.forEach((st, i) => {
      const card = document.createElement("div");
      card.className = "style-card" + (focusZone === "modal" && i === modalIdx ? " focused" : "");
      card.innerHTML = `<div class="sc-title">${st.name}${st.key === styleKey ? " ✓" : ""}</div><div class="sc-sub">${st.sub}</div>`;
      card.addEventListener("click", () => {
        applyStyle(st.key);
        focusZone = "dock";
        renderAll();
        showToast(`Style changed to ${st.name}`);
      });
      grid.appendChild(card);
    });
  }

  function renderAll() {
    renderDock();
    renderSidebar();
    renderStyleModal();
  }

  async function launch(app) {
    playTick("ok");
    if (window.VanillaPlatform && window.VanillaPlatform.launchApp) {
      const ok = await window.VanillaPlatform.launchApp(app);
      if (ok) return;
    }
    if (app.url) {
      window.location.href = app.url;
    } else {
      showToast(`Launching ${app.label}...`);
    }
  }

  function onKey(e) {
    const k = e.keyCode;
    const isLeft = k === 37, isUp = k === 38, isRight = k === 39, isDown = k === 40;
    const isOk = k === 13 || k === 32;
    const isBack = k === 27 || k === 8 || k === 461 || k === 10009; // Browser ESC + LG webOS 461 + Samsung Tizen 10009
    const isMenu = k === 77 || k === 403 || k === 404 || k === 457 || k === 10133;

    if (isMenu) {
      e.preventDefault();
      focusZone = focusZone === "modal" ? "dock" : "modal";
      modalIdx = Math.max(0, STYLES.findIndex((s) => s.key === styleKey));
      playTick("ok"); renderAll(); return;
    }

    if (focusZone === "modal") {
      e.preventDefault();
      if (isBack) { focusZone = "dock"; playTick("back"); }
      else if (isLeft && modalIdx > 0) { modalIdx--; playTick("tick"); }
      else if (isRight && modalIdx < STYLES.length - 1) { modalIdx++; playTick("tick"); }
      else if (isUp && modalIdx >= 3) { modalIdx -= 3; playTick("tick"); }
      else if (isDown && modalIdx + 3 < STYLES.length) { modalIdx += 3; playTick("tick"); }
      else if (isOk) {
        const chosen = STYLES[modalIdx];
        applyStyle(chosen.key);
        focusZone = "dock";
        playTick("ok");
        showToast(`Style changed to ${chosen.name}`);
      }
      renderAll(); return;
    }

    if (focusZone === "sidebar") {
      e.preventDefault();
      if (isBack || isRight) { focusZone = "dock"; playTick("back"); }
      else if (isUp && sideIdx > 0) { sideIdx--; playTick("tick"); }
      else if (isDown && sideIdx < SIDEBAR_ITEMS.length - 1) { sideIdx++; playTick("tick"); }
      else if (isOk) {
        const act = SIDEBAR_ITEMS[sideIdx].id;
        playTick("ok");
        if (act === "home") focusZone = "dock";
        else if (act === "styles") { focusZone = "modal"; modalIdx = Math.max(0, STYLES.findIndex((s) => s.key === styleKey)); }
        else if (act === "cp") launch(apps[0]);
        else if (act === "reload") { focusZone = "dock"; loadPlatformApps(); showToast("Apps refreshed"); }
      }
      renderAll(); return;
    }

    // Dock zone
    if (isLeft) {
      e.preventDefault();
      if (dockIdx > 0) { dockIdx--; playTick("tick"); }
      else { focusZone = "sidebar"; sideIdx = 0; playTick("ok"); }
      renderAll();
    } else if (isRight) {
      e.preventDefault();
      if (dockIdx < apps.length - 1) { dockIdx++; playTick("tick"); renderAll(); }
    } else if (isUp) {
      e.preventDefault();
      focusZone = "modal";
      modalIdx = Math.max(0, STYLES.findIndex((s) => s.key === styleKey));
      playTick("ok"); renderAll();
    } else if (isDown) {
      // no-op at dock; reserved for future rows
      e.preventDefault();
    } else if (isOk) {
      e.preventDefault();
      if (apps[dockIdx]) launch(apps[dockIdx]);
    } else if (isBack) {
      // On web preview allow browser back; on TV bridges this is consumed by platform.
      // no-op here so platform shells can handle exit.
    }
  }

  async function loadPlatformApps() {
    const plat = window.VanillaPlatform;
    document.getElementById("platform-badge").textContent = (plat && plat.name) ? plat.name.toUpperCase() : "WEB TV";
    if (plat && plat.listApps) {
      try {
        const list = await plat.listApps();
        if (Array.isArray(list) && list.length) {
          apps = list;
          dockIdx = Math.min(dockIdx, apps.length - 1);
        }
      } catch (_) {}
    }
    renderAll();
  }

  document.addEventListener("keydown", onKey);
  updateClock();
  setInterval(updateClock, 15000);
  applyStyle(styleKey);
  loadPlatformApps();
})();
