# Marketing screenshots (Google Play)

Device-mockup slides: headline + gradient background + the app's real screens inside a generic phone frame (no vendor branding).

Re-render (English set -> `en/`, 1080x1920 PNG):

    bash store/graphics/marketing/src/render.sh

Other languages: `LANGS="en ru" bash store/graphics/marketing/src/render.sh` (needs real app screens in `store/graphics/screenshots/<lang>/`; titles for uz/ru are already in `src/slides.js`).

- `src/slides.js` - slide data (titles, which screen, phone position/rotation).
- `src/index.html` + `src/style.css` - one template. Needs Google Chrome (macOS path in `render.sh`).
- Source screens: `store/graphics/screenshots/en/01..10` (real app, English UI).
