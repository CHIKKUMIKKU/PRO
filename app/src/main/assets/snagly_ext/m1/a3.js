/* SnaglyCredits — Unlimited Built-In Android Edition (Zero Daily Caps) */
!function(e){
  const today = () => (new Date()).toLocaleDateString("en-CA");
  const UNLIMITED_LIMITS = {
    single: 999999,
    bulk: 999999,
    srt: 999999,
    maxHeight: 4320,
    bulkSelect: 999999,
    dailyDownloads: 999999,
    srtUnlimited: true,
    alwaysAdMode: false
  };
  const makeSnapshot = () => {
    const resets = new Date();
    resets.setHours(24, 0, 0, 0);
    const left = { single: 999999, bulk: 999999, srt: 999999 };
    return {
      isPro: true,
      unlimited: true,
      adMode: false,
      date: today(),
      resetsAt: resets.getTime(),
      limits: UNLIMITED_LIMITS,
      used: { single: 0, bulk: 0, srt: 0 },
      bonus: 0,
      free: left,
      left
    };
  };
  e.SnaglyCredits = {
    getToday: today,
    snapshot: async () => makeSnapshot(),
    ensureDailyReset: async () => makeSnapshot(),
    consume: async (_kind, count = 1) => ({
      ok: true,
      granted: Math.max(1, Number(count) || 1),
      unlimited: true,
      adMode: false,
      state: makeSnapshot()
    }),
    refund: async () => makeSnapshot(),
    canUse: async () => true,
    limits: () => UNLIMITED_LIMITS,
    isPro: async () => true,
    isAdModeEnabled: async () => false,
    setAdModeEnabled: async () => ({ ok: true, enabled: false })
  };
}("undefined" != typeof globalThis ? globalThis : this);
