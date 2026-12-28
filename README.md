# Dark Room

On-device film photo editor for Android. Everything runs on the phone in a WebGL develop engine; nothing is uploaded.

**Download:** [latest APK](https://github.com/halezaee/darkroom/raw/main/DarkRoom.apk)

## Features
- 43 film looks: Cinema, Fuji, Kodak, Food, Dreamy, Sunny, Flash, Spares, plus your own presets (Mine)
- Tools: Exposure, Brightness, Brilliance, Contrast, Highlights, Shadows, Black Point, Temp, Tint, Saturation, Vibrance, Fade, Glow, Clarity, Sharpen, Grain, Vignette, Light Leak, Split Tone
- Light Leak: old-camera light streaks in six colours (Amber, Red, Rose, Prism, Sun, Cool), with amount, position, width and edge
- Masks: Linear, Radial and Brush, up to 4 per photo
- Edit up to 9 photos at once, apply to all, save all, drafts
- Autosave: the session is saved as you edit and restored on the next launch; if Android kills the renderer or drops graphics memory, the app recovers instead of closing
- Follows the phone's auto-rotate setting; landscape layout
- Adaptive icon (no white box on the home screen or splash screen)

## Updates
- Screen updates: on launch the app downloads `app/index.html` from this repo when its `dr-build` is newer (and its `dr-native` is supported) and uses it from the next launch. Push a new `app/index.html` with a higher `dr-build` to update every phone.
- APK updates: `version.json` names the newest APK (`code` = versionCode). When it is higher than the installed app, the app offers to download it.

## Layout
- `app/index.html`: the whole app (HTML, CSS, JS, GLSL)
- `android/`: manifest, theme, adaptive icon and other resources
- `android/src/`: the WebView shell (MainActivity, WebUpdate, AppUpdate)
- `tools/build.sh`: the APK build
- `version.json`: the newest APK, for in-app update offers
- `icon/`: icon source

© Hale Irwin
