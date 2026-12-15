/* SnaglyLicense — Unlocked Built-In Android Edition (Zero Paywalls) */
!function(e){
  const UNLOCKED = { key: "SNAGLY-ANDROID-BUILT-IN", instanceId: "android-local", valid: true, checkedAt: Date.now(), activatedAt: Date.now() };
  e.SnaglyLicense = {
    get: async () => UNLOCKED,
    isPro: async () => true,
    activate: async () => ({ ok: true, license: UNLOCKED }),
    recheck: async () => UNLOCKED,
    deactivate: async () => ({ ok: true }),
    active: () => true,
    info: async () => ({ state: "active", masked: "BUILT-IN", checkedAt: Date.now(), activatedAt: Date.now() })
  };
}("undefined" != typeof globalThis ? globalThis : this);
