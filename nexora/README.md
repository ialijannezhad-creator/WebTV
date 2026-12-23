# Nexora 2.0 for Android

Nexora is a portrait-first entertainment hub with a local Android WebView host.

## Nexora 2.0
- Unified entertainment dashboard for featured streaming destinations
- Search and category filters
- Local favorites and custom website shortcuts
- New browser launch page with URL and web search input
- Local recent-website history (up to 8 entries)
- Native in-app browser controls: Back, Reload and Nexora Home
- Persian and English interface
- Dark cinematic interface, optimized for a lightweight WebView experience
- No Firebase or app backend

## Build
Run `gradle assembleDebug` from this folder, or use the GitHub Actions workflow. The workflow publishes the APK as the `Nexora-debug` artifact.

Package: `com.ilya.nexora`  
Version: `2.0.0`  
Minimum Android: 6.0 (API 23)  
Target SDK: 35

Note: Website playback, sign-in, DRM and embedded media support depend on each provider and the Android System WebView. Nexora provides access to third-party websites and does not host their content.
