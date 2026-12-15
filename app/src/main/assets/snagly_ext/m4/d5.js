
(function (g) {
  "use strict";
  const MP4_RE = /\.(mp4|m4v|mov)$/i;

  const MAX_FULL_FILE_BYTES = 1.5 * 1024 * 1024 * 1024;

  function isMp4Like(file, name) {
    const n = String(name || (file && file.name) || "");
    return MP4_RE.test(n) || /mp4|quicktime/i.test((file && file.type) || "");
  }

  async function preTrim(file, clip, onStatus) {
    if (!file || !clip || !(clip.end > clip.start)) return null;
    if (typeof Muxer === "undefined" || (!Muxer.trimMp4WithRangesMeta && !Muxer.trimMp4WithRanges)) return null;
    const size = file.size || 0;
    let read = 0;
    const say = (t) => { try { onStatus && onStatus(t); } catch {} };
    say("Reading clip…");
    const fetchRange = async (start, end, onBytes) => {
      const s = Math.max(0, Math.floor(start || 0));
      const e = Math.min(size - 1, Number.isFinite(end) ? Math.floor(end) : size - 1);
      if (e < s) return { buf: new Uint8Array(0), fullResponse: false, totalSize: size };
      const buf = new Uint8Array(await file.slice(s, e + 1).arrayBuffer());
      read += buf.byteLength;
      try { onBytes && onBytes(buf.byteLength); } catch {}
      say("Reading clip… " + (read / 1048576).toFixed(1) + " MB");
      return { buf, fullResponse: false, totalSize: size };
    };
    let E = null;
    if (Muxer.trimMp4WithRangesMeta) {
      E = await Muxer.trimMp4WithRangesMeta(fetchRange, size, clip.start, clip.end, () => {});
    } else {
      const b = await Muxer.trimMp4WithRanges(fetchRange, size, clip.start, clip.end, () => {});
      E = b ? { bytes: b, actualStartSec: clip.start, preserveTimestamps: false } : null;
    }
    let A = E && E.bytes;
    if (!A || !A.byteLength) return null;

    let L = !!E.preserveTimestamps;
    let T = L ? 0 : Math.max(0, Number(E.actualStartSec) || 0);
    if (L) {
      try {
        const r = Muxer.rebaseTrimmedFmp4Meta
          ? Muxer.rebaseTrimmedFmp4Meta(A)
          : (Muxer.rebaseTrimmedFmp4 ? { bytes: Muxer.rebaseTrimmedFmp4(A), actualStartSec: Number(E.actualStartSec) || clip.start } : null);
        if (r && r.bytes && r.bytes.byteLength) {
          A = r.bytes;
          const a = Number(r.actualStartSec);
          T = Number.isFinite(a) ? Math.max(0, a) : Math.max(0, Number(E.actualStartSec) || clip.start);
          L = false;
        }
      } catch {}
    }
    const k = L ? 0 : Math.max(0, clip.start - T);
    const relEnd = Math.max(k + 0.5, L ? Math.max(0.5, clip.end - clip.start) : clip.end - T);
    const base = String((file && file.name) || "clip").replace(/\.[^.]+$/, "") || "clip";
    const out = new File([A], base + "_clip.mp4", { type: "video/mp4" });
    return { file: out, clip: { start: k, end: relEnd, label: clip.label || "" }, bytesRead: read };
  }

  async function stageToOpfs(file, onStatus) {
    const ext = file && file.name && /\.([a-z0-9]{2,5})$/i.test(file.name) ? "." + RegExp.$1.toLowerCase() : ".mp4";
    const key = "studio_" + Date.now() + "_" + Math.random().toString(36).slice(2, 7) + ext;
    const root = await navigator.storage.getDirectory();
    const dir = await root.getDirectoryHandle("tmp", { create: true });
    const fh = await dir.getFileHandle(key, { create: true });
    const w = await fh.createWritable();
    const total = file.size || 0, CH = 8 * 1024 * 1024;
    try {
      for (let off = 0; off < total; off += CH) {
        await w.write(await file.slice(off, Math.min(total, off + CH)).arrayBuffer());
        if (onStatus && total > CH) onStatus("Preparing video… " + Math.min(100, Math.round(((off + CH) / total) * 100)) + "%");
      }
      await w.close();
    } catch (err) {
      try { await w.abort(); } catch {}
      try { await dir.removeEntry(key); } catch {}
      throw err;
    }
    return key;
  }

  async function prepare(file, clip, name, onStatus) {
    if (file && clip && isMp4Like(file, name)) {
      try {
        const r = await preTrim(file, clip, onStatus);
        if (r) {
          if (r.file.size > MAX_FULL_FILE_BYTES) {
            const e = new Error("STUDIO_TOO_LARGE");
            e.code = "STUDIO_TOO_LARGE";
            throw e;
          }
          return { file: r.file, clip: r.clip, preTrimmed: true };
        }
      } catch (err) {
        if (err && (err.name === "AbortError" || err.code === "STUDIO_TOO_LARGE")) throw err;
        console.warn("[Snagly] Studio range pre-trim failed:", err && err.message);
      }
    }
    if (file && file.size > MAX_FULL_FILE_BYTES) {
      const e = new Error("STUDIO_TOO_LARGE");
      e.code = "STUDIO_TOO_LARGE";
      throw e;
    }
    return { file, clip, preTrimmed: false };
  }

  g.SnaglyStudioPrep = { prepare, preTrim, stageToOpfs, isMp4Like, MAX_FULL_FILE_BYTES };
})(typeof globalThis !== "undefined" ? globalThis : this);
