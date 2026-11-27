/**
 * NetMirror TMDB proxy (Cloudflare Worker).
 *
 * The Android app calls   https://<worker>.workers.dev/3/<tmdb-path>?<query>
 * and this Worker forwards it to https://api.themoviedb.org/3/<tmdb-path>?<query>
 * after attaching the TMDB key, which lives only in the Worker secret TMDB_API_KEY.
 * The key is never shipped inside the APK.
 */

const TMDB_ORIGIN = "https://api.themoviedb.org";

/** How long Cloudflare's edge keeps a successful TMDB response (seconds). */
function cacheTtlFor(path) {
  if (path.startsWith("/3/search/")) return 600; // 10 min
  if (path.startsWith("/3/trending/")) return 1800; // 30 min
  return 3600; // 1 hour for popular / top_rated / discover / details
}

function json(body, status, extraHeaders = {}) {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      ...extraHeaders,
    },
  });
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (url.pathname === "/" || url.pathname === "/health") {
      return json({ ok: true, service: "netmirror-tmdb-proxy" }, 200);
    }
    if (request.method !== "GET" && request.method !== "HEAD") {
      return json({ status_message: "Method not allowed" }, 405, { Allow: "GET, HEAD" });
    }
    if (!url.pathname.startsWith("/3/")) {
      return json({ status_message: "Not found" }, 404);
    }
    if (!env.TMDB_API_KEY) {
      return json({ status_message: "Proxy is missing the TMDB_API_KEY secret" }, 500);
    }

    const upstream = new URL(url.pathname + url.search, TMDB_ORIGIN);
    // Never pass through a key sent by a client; always use the Worker's own secret.
    upstream.searchParams.delete("api_key");
    upstream.searchParams.set("api_key", env.TMDB_API_KEY);

    const ttl = cacheTtlFor(url.pathname);
    let res;
    try {
      res = await fetch(upstream.toString(), {
        method: request.method,
        headers: { Accept: "application/json" },
        cf: {
          cacheEverything: true,
          cacheTtlByStatus: { "200-299": ttl, "404": 60, "500-599": 0 },
        },
      });
    } catch (err) {
      return json({ status_message: "Could not reach TMDB" }, 502);
    }

    const out = new Response(res.body, res);
    out.headers.delete("Set-Cookie");
    out.headers.set("Cache-Control", res.ok ? `public, max-age=${ttl}` : "no-store");
    return out;
  },
};
