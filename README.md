# Orvix Android Project

See `ORVIX_README_BN.md` for setup, features, and deployment notes.

This is a separate project with application ID `app.orvix.securebackup`.

## Worker deployment
See `ORVIX_API_INTEGRATION_BN.md` and `cloudflare-worker/schema.sql`. The Android client currently has a placeholder Worker URL in `OrvixWorkerClient.kt`; replace it with your deployed `https://<subdomain>.workers.dev` URL before building the APK.
