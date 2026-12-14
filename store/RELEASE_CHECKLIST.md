# Tomatree 1.0 - Google Play release checklist

Ready artifact: `~/Documents/Tomatree-release/tomatree-1.0-2.aab` (applicationId `uz.toshmatov.focus`, versionName 1.0, **versionCode 2**; the older `tomatree-1.0-1.aab` is superseded, do not upload it; minSdk 24, targetSdk 37; already signed with your release key). Never commit the keystore or its passwords; this repo ignores `*.jks` / `*.keystore` already.

Legend: [YOU] = only you can do it in the Console / account. [DONE] = prepared in this repo.

## 0. Before you start (technical facts checked)
- [DONE] Target API: targetSdk 37. Play requires new apps and updates to target a recent API level (one level below the newest, updated every Aug 31). 37 is above the requirement.
- [DONE] 64-bit: the AAB ships `arm64-v8a` and `x86_64` libraries (plus 32-bit); compliant.
- [DONE] 16 KB page size: the native libraries in the AAB have 0x4000 segment alignment (checked); compliant with the 16 KB requirement.
- [DONE] No `INTERNET` permission, no ads/analytics SDK (see DATA_SAFETY.md).
- Release build has `isMinifyEnabled = false`, so there is no R8 `mapping.txt` to upload. If you turn R8 on later, the mapping is bundled inside the AAB automatically (Console shows "deobfuscation file uploaded").
- Native debug symbols: the AAB holds two small AndroidX `.so` libraries. The Console may show "contains native code, no debug symbols" as a non-blocking warning. To silence it later: in `androidApp/build.gradle.kts` add `ndk { debugSymbolLevel = "SYMBOL_TABLE" }` to the release build type and rebuild (not done; it would change the AAB).
- [DONE] versionCode 2 build fixes the audit items: unused overlay and battery-optimisation permissions removed, usage-access disclosure dialog added, fresh installs start empty, statistics labels localised, in-app privacy policy link (see `PERMISSIONS_AUDIT.md` section 0).

## 1. Host the privacy policy (do this first; Console needs the URL)
1. [YOU] Push this branch / merge to `main`.
2. [YOU] GitHub repo > Settings > Pages > Source: "Deploy from a branch" > Branch `main`, folder `/docs` > Save.
3. [YOU] After 1-2 minutes open `https://atoshmatov.github.io/focusapp/privacy/` and confirm it loads in Uzbek, Russian and English. (If the repo name or user differs, adjust the URL.) Make sure the repo is public, or Pages is enabled for it.
4. Use that URL in the Console (App content > Privacy policy) and in the store listing.

## 2. Developer account
1. [YOU] Play Console developer account (one-time fee). Personal accounts created after 13 Nov 2023 also need identity verification (ID, address, phone, email) and, before production, the closed-test requirement in section 6.
2. [YOU] Set the public developer name/contact: email appears on the listing. Use an address you are happy to publish.

## 3. Create the app
1. [YOU] Console > Create app: name `Tomatree: Focus & Habits` (default language Uzbek (uz) or English; the listing texts are in `store/listing/`), App (not game), Free (cannot be changed to paid later), accept declarations.
2. [YOU] Package name is fixed by your first upload: `uz.toshmatov.focus`. It can never change.
3. [YOU] Dashboard > "Set up your app": work through every task. Texts are ready:
   - Privacy policy URL -> `APP_CONTENT.md` #1
   - Ads: No; App access: all available; Content rating -> `CONTENT_RATING.md`; Target audience 13+ -> `APP_CONTENT.md`; Data safety -> `DATA_SAFETY.md`
   - Category Productivity and tags, contact details -> `APP_CONTENT.md`
   - Declarations from `PERMISSIONS_AUDIT.md`: exact alarm, full-screen intent, foreground service (needs a video link), and anything you kept.
4. [YOU] Main store listing (Grow > Store presence > Main store listing): paste texts from `store/listing/uz.md` (default), add translations `ru.md`, `en.md` (Manage translations). Upload `store/graphics/app-icon-512.png`, `feature-graphic-1024x500.png`, phone screenshots `store/graphics/screenshots/uz/01..08`.
   - Check lengths in the Console counters: name 30, short description 80, full 4000 (files are within the limits).

## 4. Play App Signing (strongly recommended)
1. [YOU] Keep "Play App Signing" enabled (default for new apps; mandatory for AAB). Google keeps the real app-signing key; the keystore that signed your AAB becomes the **upload key**.
2. [YOU] Back up the upload keystore and passwords in two safe places (password manager plus an offline copy). If you lose the upload key you can ask Google to reset it, but it takes days; if you lose a non-Play-signed key the app is gone.
3. After the first upload, Console > Release > Setup > App signing shows the SHA-1/SHA-256 certificates; you need them only if you add Google sign-in/Maps (not used).

## 5. Internal testing (first upload)
1. [YOU] Testing > Internal testing > Create new release > upload `tomatree-1.0-2.aab` (Console reads versionCode 2). Release name e.g. `1.0 (2)`. Paste "What's new" from `store/listing/*.md`.
2. [YOU] Testers tab: create an email list (up to 100 people), include your own Google account; copy the opt-in link and install from Play on a real phone.
3. Internal tests are available within minutes and skip most review. Use them to verify: install, first launch, notification permission prompt, exact-alarm screen, sound service notification, backup export/import, widgets.
4. [YOU] Pre-launch report: after the first upload to internal or closed testing, Console > Testing > Pre-launch report runs the app automatically on Firebase Test Lab devices (screenshots, crashes, ANRs, accessibility, security, performance). Read it before promoting to production. The app needs no login, so nothing to configure.

## 6. Closed testing (required for new personal accounts)
- Rule: a personal developer account created after 13 Nov 2023 must run a **closed test with a minimum number of testers who stay opted-in for 14 continuous days** before it can apply for production access. You wrote 20 testers; Google lowered the minimum to 12 in late 2024. Read the exact number on the Console "Production access" page, and recruit 20 to be safe because testers who drop out reset the count.
- Organisation accounts (with a D-U-N-S number) are exempt.
1. [YOU] Testing > Closed testing > Create track (or use "Alpha") > upload the same AAB (or a newer one) > Testers: Google Group or email list with 12-20+ real people > Save and publish. Closed tracks go through Google review (usually hours to a few days).
2. [YOU] Testers open the opt-in link, **accept**, and install from Play. They must stay opted in for 14 days; ask them to open the app a few times.
3. [YOU] After 14 days the Console unlocks "Apply for production" (Dashboard > "Apply for production"). Answer the short questionnaire (how you tested, feedback you incorporated). Review takes up to about 7 days.
4. [YOU] Then Production > Create release > pick the already-uploaded build (or upload) > Review > Roll out (use a staged rollout, e.g. 20 %, for the first release).

## 7. versionCode / versionName rules
- `versionCode` must be a strictly increasing integer for every AAB you upload to ANY track of this app. You can never reuse or lower it. Console rejects an upload with an existing code.
- Current build: versionCode `2`, versionName `1.0`. Next upload after that (any change to the app or manifest): versionCode `3` or higher, versionName e.g. `1.0.1`. Edit `androidApp/build.gradle.kts` (`versionCode`, `versionName`), rebuild the signed AAB, upload.
- If you promote the same build from internal -> closed -> production you do NOT rebuild; the same versionCode moves between tracks.
- Keep the rule: one versionCode = one binary. Never overwrite `tomatree-1.0-1.aab`; name new builds `tomatree-<name>-<code>.aab`.

## 8. Before pressing "Send for review" (production or closed)
- All App content tasks show a green tick (Console Dashboard).
- Foreground service declaration has a working video URL (unlisted YouTube link is fine).
- Full-screen-intent and exact-alarm declarations are submitted.
- Data safety says "No data collected" and the policy URL loads.
- Screenshots: phone set uploaded (2 minimum, 8 maximum), feature graphic and icon uploaded.
- Countries/regions: choose where to publish (Uzbekistan and any others you want).
- Test on a real device from the Play internal link, not only `adb install`.
- Compare the AAB's permission list in Console (Release > App bundle explorer > Manifest) with PERMISSIONS_AUDIT.md.

## 9. After release
- Watch Android vitals (crashes/ANRs) and the pre-launch report. Reply to reviews.
- For updates: bump versionCode, upload to internal first, then promote.
- If Play rejects with a policy message, the typical suspects in this app are in this order: battery-optimization permission, full-screen intent, SYSTEM_ALERT_WINDOW (unused), PACKAGE_USAGE_STATS disclosure.

## What you must do by hand (short list)
1. Enable GitHub Pages for `/docs` and confirm the privacy URL.
2. Create/verify the Play developer account and the app.
3. Decide the permission changes from `PERMISSIONS_AUDIT.md` (remove SYSTEM_ALERT_WINDOW; replace/remove battery-optimization; decide on usage-access feature) and, if you change anything, rebuild with versionCode 2.
4. Record the foreground-service video and submit the declarations (exact alarm, full-screen intent, foreground service).
5. Upload the AAB to internal testing, test, then run the 14-day closed test with enough testers, then apply for production.
6. Paste the listing text, upload graphics/screenshots, finish App content forms.
7. Back up the upload keystore and passwords.
- Marketing screenshots: `store/graphics/marketing/en/` (re-render: `bash store/graphics/marketing/src/render.sh`).
