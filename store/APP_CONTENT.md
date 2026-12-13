# Play Console - App content declarations (Tomatree 1.0)

Play Console > Policy and programs > App content. Answer these in this order.

## 1. Privacy policy
`https://atoshmatov.github.io/focusapp/privacy/` (host `docs/privacy/index.html` through GitHub Pages: repo Settings > Pages > Source "Deploy from a branch" > `main` / `/docs`). The page must be public, not behind a login, and not a PDF.

## 2. Ads
**No, my app does not contain ads.** (No ad SDK; no INTERNET permission.)

## 3. App access
**All functionality is available without special access** (no login, no account). Reviewers need nothing else.
Optional note for reviewers: "The optional app-protection feature needs the user to enable Usage access in system settings; the rest of the app works without it." Add this if you keep PACKAGE_USAGE_STATS.

## 4. Content rating
See `CONTENT_RATING.md`. Expected: IARC 3+.

## 5. Target audience and content
- Recommended target age groups: **13-15, 16-17, 18 and over** (select 13+ and up). Do NOT tick any group under 13.
- Reason: it is a general productivity app (study/work focus, habits). The target audience is students and adults. Not selecting under-13 avoids the Play Families Policy (extra requirements: certified SDKs, teacher-approved programme, and so on) which does not fit this app.
- "Does the app appeal to children?" -> **No.** The mahalla city-builder uses illustrated buildings and trees, which is calm and non-childish, but it is not a cartoon character game. If Play flags "appeals to children", answer honestly; the visual style is illustrative, not aimed at kids.
- Why not 18+: nothing in the app is adult-only, and 18+ would needlessly narrow discovery.

## 6. News app
**No**, this is not a news app.

## 7. COVID-19 contact tracing and status apps
**No.**

## 8. Data safety
See `DATA_SAFETY.md` (No data collected, no data shared).

## 9. Government apps
**No.**

## 10. Financial features
**No** financial features (no payments, loans, banking, crypto).

## 11. Health
Play now asks about health features ("Health apps" declaration). Habit and focus tracking is **not** a health-condition or medical feature, and the app does not use Health Connect.
- Does your app have any health features? Choose **No** unless you add medical/health-condition features. The habit icon set has health-style icons (water, run, sleep), but they are just labels for the user's own habits. If the form pushes you to describe it, choose "Activity and fitness / Wellbeing: habit tracking" only if "none" is not offered.

## 12. Advertising ID
Declare **No** (the app does not use the advertising ID; no `com.google.android.gms.permission.AD_ID` in the merged manifest). Confirm in Console > App content > Advertising ID.

## 13. Exact alarm, full-screen intent, foreground service declarations
These are asked in separate forms because the manifest requests them. See `PERMISSIONS_AUDIT.md` for the ready English texts. Do them BEFORE the first review submission; otherwise the release is blocked.

## Store settings (Grow > Store presence > Store settings)
- **App category:** Application > **Productivity**.
- **Tags** (pick up to 5 from the Console list that match; names change, choose the closest): *Productivity*, *Time management / Timer*, *To-do list*, *Habit tracker*, *Self-improvement / Personal development*, *Study / Education tools*.
- **Contact details:** website (optional, can leave empty or use the Pages site), the developer contact email (shown publicly on the listing, so use one you are happy to publish), phone optional.
- **External marketing:** leave enabled unless you do not want Google to promote the app outside Play.

## Main store listing assets
- App icon: `store/graphics/app-icon-512.png`
- Feature graphic: `store/graphics/feature-graphic-1024x500.png`
- Phone screenshots (Uzbek, default language): `store/graphics/screenshots/uz/01..08` (09 and 10 are extra dark-mode shots; Play accepts 2-8 phone screenshots, so upload up to 8)
- Russian / English listings: upload `store/graphics/screenshots/ru/01-dashboard.png` and `.../en/01-dashboard.png` only if you add translated listings; they need at least 2 screenshots each, so reuse the Uzbek set for the other two languages or take more shots. You may leave localized screenshots empty (Play falls back to the default language).
- 7-inch/10-inch tablet screenshots: optional; add them later if you want the "Recommended for tablets" treatment.
