/* Snagly Popup Controller — Wired Directly to Existing Extension Storage & Android Native Bridge */
(() => {
  const elFound = document.getElementById("foundBadge");
  const elAutoAll = document.getElementById("toggleAutoAll");
  const elThisSite = document.getElementById("toggleThisSite");
  const elRemember = document.getElementById("checkRememberSite");
  const elBulk = document.getElementById("toggleBulkSelect");
  const elQuality = document.getElementById("selectTargetQuality");
  const elFallbackBtn = document.getElementById("btnQualityFallback");
  const elHelper = document.getElementById("fallbackHelperText");

  const QUALITY_LADDER = ["2160", "1440", "1080", "720", "480", "360"];
  const QUALITY_LABELS = {
    best: "Best Available",
    "2160": "2160p (4K)",
    "1440": "1440p",
    "1080": "1080p",
    "720": "720p",
    "480": "480p",
    "360": "360p"
  };

  let activeTabId = -1;
  let activeUrl = "";
  let activeHost = "";
  let activeOrigin = "";
  let fallbackOrder = "lower-first";

  function parseHostAndOrigin(rawUrl) {
    try {
      const u = new URL(rawUrl);
      if (!/^https?:$/i.test(u.protocol)) return { host: "", origin: "" };
      return {
        host: u.hostname.replace(/^www\./i, "").toLowerCase(),
        origin: u.origin
      };
    } catch {
      return { host: "", origin: "" };
    }
  }

  function updateFallbackHelper(targetQuality, order) {
    const q = String(targetQuality || "1080");
    const isHigher = order === "higher-first";
    elFallbackBtn.textContent = isHigher ? "↑ Higher first" : "↓ Lower first";

    if (q === "best") {
      elHelper.textContent = isHigher
        ? "Always picks the highest resolution stream available"
        : "Picks highest available, stepping down smoothly if needed";
      return;
    }

    const idx = QUALITY_LADDER.indexOf(q);
    const label = QUALITY_LABELS[q] || q + "p";
    const nextLower = idx >= 0 && idx < QUALITY_LADDER.length - 1 ? QUALITY_LABELS[QUALITY_LADDER[idx + 1]] : null;
    const nextHigher = idx > 0 ? QUALITY_LABELS[QUALITY_LADDER[idx - 1]] : null;

    if (!isHigher) {
      elHelper.textContent = nextLower
        ? `If ${label} is unavailable, picks ${nextLower} first or higher`
        : `If ${label} is unavailable, picks lower first or higher`;
    } else {
      elHelper.textContent = nextHigher
        ? `If ${label} is unavailable, picks ${nextHigher} first or lower`
        : `If ${label} is unavailable, picks higher first or lower`;
    }
  }

  function renderFoundCount(count) {
    const n = Math.max(0, Number(count) || 0);
    elFound.textContent = `${n} found`;
    elFound.classList.toggle("has-videos", n > 0);
  }

  function reportPopupHeight() {
    try {
      const card = document.getElementById("snaglyPopupCard");
      const h = Math.ceil((card ? card.getBoundingClientRect().height : document.documentElement.scrollHeight) + 2);
      if (window.__snaglyNative && typeof window.__snaglyNative.setPopupHeight === "function") {
        window.__snaglyNative.setPopupHeight(h);
      }
    } catch {}
  }

  async function resolveActiveTab() {
    if (window.__snaglyNative && typeof window.__snaglyNative.getActiveTabJson === "function") {
      try {
        const info = JSON.parse(window.__snaglyNative.getActiveTabJson() || "{}");
        activeTabId = Number.isInteger(info.tabId) ? info.tabId : 1;
        activeUrl = String(info.url || "");
        const parsed = parseHostAndOrigin(activeUrl);
        activeHost = parsed.host;
        activeOrigin = parsed.origin;
        renderFoundCount(info.foundCount || 0);
        return;
      } catch {}
    }

    try {
      const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
      if (tab) {
        activeTabId = tab.id ?? -1;
        activeUrl = tab.url || "";
        const parsed = parseHostAndOrigin(activeUrl);
        activeHost = parsed.host;
        activeOrigin = parsed.origin;
        if (activeTabId >= 0 && chrome.storage?.session) {
          const vKey = "v_" + activeTabId;
          const sess = await chrome.storage.session.get(vKey).catch(() => ({}));
          const vids = Array.isArray(sess[vKey]) ? sess[vKey] : [];
          renderFoundCount(vids.length);
        }
      }
    } catch {}
  }

  async function syncFromStorage() {
    const data = await chrome.storage.local.get([
      "snagly_auto_detect_all",
      "site_detect_overrides",
      "rememberedSites",
      "remembered_sites",
      "bulk_sites",
      "bulk_settings"
    ]).catch(() => ({}));

    const autoDetectAll = data.snagly_auto_detect_all !== false;
    const overrides = data.site_detect_overrides || {};
    const rememberedArr = Array.isArray(data.rememberedSites) ? data.rememberedSites : [];
    const rememberedOrigins = data.remembered_sites || {};
    const bulkSites = data.bulk_sites || {};
    const bulkSettings = data.bulk_settings || {};

    const isRemembered = !!(activeHost && (rememberedArr.includes(activeHost) || (activeOrigin && rememberedOrigins[activeOrigin])));
    const siteEnabled = activeHost
      ? (activeHost in overrides ? !!overrides[activeHost] : (isRemembered || autoDetectAll))
      : autoDetectAll;
    const bulkEnabled = !!(activeOrigin && bulkSites[activeOrigin]);
    const targetQuality = String(bulkSettings.quality ?? "1080");
    fallbackOrder = bulkSettings.fallbackOrder === "higher-first" ? "higher-first" : "lower-first";

    elAutoAll.checked = autoDetectAll;
    elThisSite.checked = siteEnabled;
    elRemember.checked = isRemembered;
    elRemember.disabled = !activeHost;
    elThisSite.disabled = !activeHost;
    elBulk.checked = bulkEnabled;
    elBulk.disabled = !activeOrigin;
    elQuality.value = QUALITY_LABELS[targetQuality] ? targetQuality : "1080";
    updateFallbackHelper(elQuality.value, fallbackOrder);

    reportPopupHeight();
  }

  async function notifyActiveTabState() {
    try {
      if (activeTabId >= 0 && chrome.tabs?.sendMessage) {
        chrome.tabs.sendMessage(activeTabId, { type: "snagly:streamsUpdated" }).catch(() => {});
      }
    } catch {}
    try {
      if (window.__snaglyNative && typeof window.__snaglyNative.notifyStateChanged === "function") {
        window.__snaglyNative.notifyStateChanged();
      }
    } catch {}
  }

  // Control 1: Auto Detect All Sites
  elAutoAll.addEventListener("change", async () => {
    const enabled = !!elAutoAll.checked;
    const { site_detect_overrides: overrides = {}, rememberedSites = [] } =
      await chrome.storage.local.get(["site_detect_overrides", "rememberedSites"]).catch(() => ({}));
    await chrome.storage.local.set({ snagly_auto_detect_all: enabled });
    if (activeHost && !(activeHost in overrides) && !rememberedSites.includes(activeHost)) {
      elThisSite.checked = enabled;
    }
    await notifyActiveTabState();
  });

  // Control 2: Detect Video on This Site
  elThisSite.addEventListener("change", async () => {
    if (!activeHost) return;
    const enabled = !!elThisSite.checked;
    const { site_detect_overrides: overrides = {}, remembered_sites: remMap = {} } =
      await chrome.storage.local.get(["site_detect_overrides", "remembered_sites"]).catch(() => ({}));
    overrides[activeHost] = enabled;
    if (enabled && activeOrigin) {
      remMap[activeOrigin] = true;
    } else if (!enabled && activeOrigin && !elRemember.checked) {
      delete remMap[activeOrigin];
    }
    await chrome.storage.local.set({
      site_detect_overrides: overrides,
      remembered_sites: remMap
    });
    await notifyActiveTabState();
  });

  // Control 2 Sub-row: Remember this site
  elRemember.addEventListener("change", async () => {
    if (!activeHost) return;
    const remember = !!elRemember.checked;
    const {
      rememberedSites = [],
      remembered_sites: remMap = {},
      site_detect_overrides: overrides = {}
    } = await chrome.storage.local.get(["rememberedSites", "remembered_sites", "site_detect_overrides"]).catch(() => ({}));

    const nextSet = new Set(Array.isArray(rememberedSites) ? rememberedSites : []);
    if (remember) {
      nextSet.add(activeHost);
      if (activeOrigin) remMap[activeOrigin] = true;
      overrides[activeHost] = true;
      elThisSite.checked = true;
    } else {
      nextSet.delete(activeHost);
      if (activeOrigin) delete remMap[activeOrigin];
    }

    await chrome.storage.local.set({
      rememberedSites: Array.from(nextSet),
      remembered_sites: remMap,
      site_detect_overrides: overrides
    });
    await notifyActiveTabState();
  });

  // Control 3: Bulk Select
  elBulk.addEventListener("change", async () => {
    if (!activeOrigin) return;
    const enabled = !!elBulk.checked;
    const { bulk_sites: bulkSites = {} } = await chrome.storage.local.get("bulk_sites").catch(() => ({}));
    bulkSites[activeOrigin] = enabled;
    await chrome.storage.local.set({ bulk_sites: bulkSites });

    if (enabled && activeTabId >= 0 && chrome.scripting?.executeScript) {
      chrome.scripting.executeScript({ target: { tabId: activeTabId }, files: ["m1/a8.js", "m8/h5.js"] }).catch(() => {});
    }
    if (window.__snaglyNative && typeof window.__snaglyNative.setBulkSelectForActiveTab === "function") {
      window.__snaglyNative.setBulkSelectForActiveTab(activeOrigin, enabled);
    }
    await notifyActiveTabState();
  });

  // Control 4: Target Quality
  elQuality.addEventListener("change", async () => {
    const val = elQuality.value === "best" ? "best" : Number(elQuality.value) || 1080;
    const { bulk_settings: bs = {} } = await chrome.storage.local.get("bulk_settings").catch(() => ({}));
    await chrome.storage.local.set({
      bulk_settings: { ...bs, quality: val, fallbackOrder }
    });
    updateFallbackHelper(elQuality.value, fallbackOrder);
    reportPopupHeight();
    await notifyActiveTabState();
  });

  // Control 5: Quality Fallback
  elFallbackBtn.addEventListener("click", async () => {
    fallbackOrder = fallbackOrder === "lower-first" ? "higher-first" : "lower-first";
    const { bulk_settings: bs = {} } = await chrome.storage.local.get("bulk_settings").catch(() => ({}));
    await chrome.storage.local.set({
      bulk_settings: { ...bs, fallbackOrder }
    });
    updateFallbackHelper(elQuality.value, fallbackOrder);
    reportPopupHeight();
    await notifyActiveTabState();
  });

  // Live storage listener so popup stays synced when bulk dock changes quality/fallback or closes
  try {
    chrome.storage.onChanged.addListener((_changes, area) => {
      if (area === "local") syncFromStorage();
    });
  } catch {}

  // Android native push callback for live detected video counts
  window.__snaglyPopupRefresh = (foundCount) => {
    if (typeof foundCount === "number") renderFoundCount(foundCount);
    syncFromStorage();
  };

  (async () => {
    await resolveActiveTab();
    await syncFromStorage();
    setTimeout(reportPopupHeight, 60);
  })();
})();
