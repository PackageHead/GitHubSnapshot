# GitHub Organization Snapshot — Frontend

A small Vue 3 + Vite frontend for visualizing GitHub organization data and repository statistics.

Badges / status
- Framework: Vue 3 (Composition API)
- UI: Vuetify 3
- i18n: Vue I18n

Table of Contents
- [Quick Start](#quick-start)
- [Available Scripts](#available-scripts)
- [Configuration](#configuration)
- [Features](#features)
- [Project Structure](#project-structure)
- [Localization](#localization)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)

Quick Start
1. Install dependencies:
   npm install
2. Start dev server:
   npm run dev
3. Open the app:
   http://localhost:5173

Available Scripts
- npm run dev — start development server (Vite)
- npm run build — create production build
- npm run preview — preview production build locally
- npm run lint — (if configured) run linters

Configuration
- API proxy (vite.config.js)
  Example:
  ```js
  // vite.config.js
  server: {
    proxy: {
      '/api': 'http://localhost:8080'
    }
  }
  ```
- Environment variables
  - Use a .env file or Vite conventions (VITE_*) if you need to override endpoints or feature flags.

Features
- Organization overview and top repositories
- Sort repositories by stars or last update
- Responsive UI using Vuetify 3
- Multi-language support (English, Polish, Russian) with Vue I18n
- Real-time data fetching from the backend API
- Localized error handling messages

Project Structure (high level)
- src/
  - main.ts — app bootstrap
  - App.vue — root component
  - views/ — page-level views
  - i18n/ — translations and i18n setup
  - plugins/ — Vuetify and other plugin setup
- vite.config.js — dev/build config

Localization
- Translations live in src/i18n (en, pl, ru)
- Vue I18n is used for runtime locale switching
- UI strings and error messages are localized; add new keys in the relevant locale files and update the i18n index.

Troubleshooting
- 404s or CORS: ensure backend is running and proxy (or CORS) is correctly configured.
- Blank page after build: check console for missing environment variables or incorrect base path.
- Network errors: verify /api endpoints and backend health.

Contributing
1. Fork the repo and create a feature branch:
   git checkout -b feature/YourFeature
2. Commit and push:
   git commit -m "Add feature"
   git push origin feature/YourFeature
3. Create a Pull Request with a concise description and testing steps.

Contact / Backend
- This frontend expects a running backend API that exposes organization and repository endpoints (see backend docs).
