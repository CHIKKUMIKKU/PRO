/* Snagly Android WebView Chrome-API Compatibility Shim
 * Bridges chrome.storage, chrome.runtime, and chrome.tabs directly to
 * Kotlin SnaglyExtensionBridge (@JavascriptInterface window.__snaglyNative)
 * while leaving all original Snagly detection scripts untouched.
 */
(() => {
  if (window.__snaglyShimReady) return;
  window.__snaglyShimReady = true;

  const hasNative = () =>
    typeof window.__snaglyNative !== "undefined" && window.__snaglyNative !== null;

  // If running in real Chrome extension context (not Android WebView), keep native chrome.* APIs untouched
  if (typeof chrome !== "undefined" && chrome.runtime && chrome.runtime.id && !hasNative()) {
    return;
  }

  const storageListeners = new Set();
  const messageListeners = new Set();
  const memoryStore = {};
  const sessionStore = {};

  function readLocalStore() {
    if (hasNative() && typeof window.__snaglyNative.getStorageAllJson === "function") {
      try {
        return JSON.parse(window.__snaglyNative.getStorageAllJson() || "{}");
      } catch {}
    }
    return { ...memoryStore };
  }

  function writeLocalStore(patch) {
    const prev = readLocalStore();
    const changes = {};
    for (const [k, v] of Object.entries(patch || {})) {
      changes[k] = { oldValue: prev[k], newValue: v };
      memoryStore[k] = v;
    }
    if (hasNative() && typeof window.__snaglyNative.setStoragePatchJson === "function") {
      try {
        window.__snaglyNative.setStoragePatchJson(JSON.stringify(patch || {}));
      } catch {}
    }
    dispatchStorageChanged(changes, "local");
  }

  function dispatchStorageChanged(changes, area = "local") {
    for (const fn of storageListeners) {
      try {
        fn(changes, area);
      } catch {}
    }
  }

  window.__snaglyDispatchStorageChanged = (changesJson, area = "local") => {
    try {
      const parsed = typeof changesJson === "string" ? JSON.parse(changesJson) : changesJson;
      dispatchStorageChanged(parsed || {}, area);
    } catch {}
  };

  window.__snaglyDispatchRuntimeMessage = (msgJson) => {
    try {
      const msg = typeof msgJson === "string" ? JSON.parse(msgJson) : msgJson;
      for (const fn of messageListeners) {
        try {
          fn(msg, { id: "snagly-android-builtin" }, () => {});
        } catch {}
      }
    } catch {}
  };

  function pickKeys(store, keys) {
    if (keys == null) return { ...store };
    if (typeof keys === "string") return { [keys]: store[keys] };
    if (Array.isArray(keys)) {
      const out = {};
      for (const k of keys) out[k] = store[k];
      return out;
    }
    if (typeof keys === "object") {
      const out = {};
      for (const [k, defVal] of Object.entries(keys)) {
        out[k] = k in store ? store[k] : defVal;
      }
      return out;
    }
    return { ...store };
  }

  window.chrome = window.chrome || {};
  window.chrome.storage = {
    local: {
      get: (keys, cb) => {
        const res = pickKeys(readLocalStore(), keys);
        if (typeof cb === "function") cb(res);
        return Promise.resolve(res);
      },
      set: (items, cb) => {
        writeLocalStore(items || {});
        if (typeof cb === "function") cb();
        return Promise.resolve();
      },
      remove: (keys, cb) => {
        const arr = Array.isArray(keys) ? keys : [keys];
        const prev = readLocalStore();
        const changes = {};
        for (const k of arr) {
          changes[k] = { oldValue: prev[k], newValue: undefined };
          delete memoryStore[k];
        }
        if (hasNative() && typeof window.__snaglyNative.removeStorageKeysJson === "function") {
          try {
            window.__snaglyNative.removeStorageKeysJson(JSON.stringify(arr));
          } catch {}
        }
        dispatchStorageChanged(changes, "local");
        if (typeof cb === "function") cb();
        return Promise.resolve();
      }
    },
    session: {
      get: (keys, cb) => {
        const res = pickKeys(sessionStore, keys);
        if (typeof cb === "function") cb(res);
        return Promise.resolve(res);
      },
      set: (items, cb) => {
        Object.assign(sessionStore, items || {});
        if (typeof cb === "function") cb();
        return Promise.resolve();
      },
      remove: (keys, cb) => {
        const arr = Array.isArray(keys) ? keys : [keys];
        for (const k of arr) delete sessionStore[k];
        if (typeof cb === "function") cb();
        return Promise.resolve();
      }
    },
    onChanged: {
      addListener: (fn) => storageListeners.add(fn),
      removeListener: (fn) => storageListeners.delete(fn)
    }
  };

  window.chrome.runtime = {
    id: "snagly-android-builtin",
    lastError: null,
    getURL: (path) => "file:///android_asset/snagly_ext/" + String(path || "").replace(/^\/+/, ""),
    onMessage: {
      addListener: (fn) => messageListeners.add(fn),
      removeListener: (fn) => messageListeners.delete(fn)
    },
    sendMessage: (msg, cb) => {
      const done = (resp) => {
        if (typeof cb === "function") {
          try { cb(resp); } catch {}
        }
        return Promise.resolve(resp);
      };
      if (hasNative() && typeof window.__snaglyNative.handleMessage === "function") {
        try {
          const raw = window.__snaglyNative.handleMessage(JSON.stringify(msg || {}));
          const parsed = raw ? JSON.parse(raw) : { ok: true };
          return done(parsed);
        } catch (err) {
          return done({ ok: false, error: String(err?.message || err) });
        }
      }
      return done({ ok: true });
    }
  };

  window.chrome.tabs = {
    query: async () => {
      if (hasNative() && typeof window.__snaglyNative.getActiveTabJson === "function") {
        try {
          const t = JSON.parse(window.__snaglyNative.getActiveTabJson() || "{}");
          return [{ id: t.tabId ?? 1, url: t.url || location.href, active: true }];
        } catch {}
      }
      return [{ id: 1, url: location.href, active: true }];
    },
    sendMessage: async (_tabId, msg) => {
      window.__snaglyDispatchRuntimeMessage(msg);
      return { ok: true };
    }
  };
})();
