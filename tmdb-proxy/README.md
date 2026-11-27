# NetMirror TMDB proxy (Cloudflare Worker)

```
Android app ──► https://netmirror-tmdb.<subdomain>.workers.dev/3/...  ──► https://api.themoviedb.org/3/...
                 (Cloudflare Worker, adds api_key, caches at the edge)
```

The TMDB key lives only in Cloudflare as the Worker secret `TMDB_API_KEY`. The APK no longer contains it.
GitHub Actions (`.github/workflows/deploy-tmdb-proxy.yml`) deploys the Worker on every push that touches `tmdb-proxy/`.

## One-time setup

1. **Cloudflare**: sign up / log in at dash.cloudflare.com.
   - Workers & Pages → note your **Account ID**.
   - My Profile → API Tokens → Create Token → template **Edit Cloudflare Workers** → copy the token.
2. **GitHub**: push the NetMirror project (this folder's parent) to a GitHub repo.
   Repo → Settings → Secrets and variables → Actions → New repository secret, add:
   - `CLOUDFLARE_API_TOKEN`: the token from step 1
   - `CLOUDFLARE_ACCOUNT_ID`: the Account ID from step 1
   - `TMDB_API_KEY`: your TMDB v3 API key
3. **Deploy**: push to `main`/`master`, or run the workflow by hand from the Actions tab.
   The log prints the Worker URL, e.g. `https://netmirror-tmdb.<subdomain>.workers.dev`.
4. **Check it**: open `https://netmirror-tmdb.<subdomain>.workers.dev/3/trending/movie/day` in a browser. You should get TMDB JSON.
5. **App**: in `NetMirror/local.properties` add
   ```
   TMDB_PROXY_URL=https://netmirror-tmdb.<subdomain>.workers.dev
   ```
   then rebuild. Gradle appends `/3/` automatically. `TMDB_API_KEY` in `local.properties` is no longer used by the app.

## Edge cache

The Worker asks Cloudflare to cache successful TMDB responses (via `fetch(..., { cf: { cacheTtlByStatus } })`).
On a plain `*.workers.dev` URL Cloudflare may skip this cache; routing the Worker through a custom domain makes it reliable.
Either way the app still works, just with more calls going to TMDB.

| Path            | Cached for |
|-----------------|------------|
| `/3/search/*`   | 10 min     |
| `/3/trending/*` | 30 min     |
| everything else | 1 hour     |

Change these in `cacheTtlFor()` in `src/index.js`.
