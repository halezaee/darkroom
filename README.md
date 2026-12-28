# Dark Room

On-device film photo editor for Android. Everything runs on the phone in a WebGL develop engine; nothing is uploaded.

**Download:** [latest APK](https://github.com/halezaee/darkroom/releases/latest/download/DarkRoom.apk)

## Features
- 43 film looks: Cinema, Fuji, Kodak, Food, Dreamy, Sunny, Flash, Spares, plus your own presets (Mine)
- Tools: Exposure, Brightness, Brilliance, Contrast, Highlights, Shadows, Black Point, Temp, Tint, Saturation, Vibrance, Fade, Glow, Clarity, Sharpen, Grain, Vignette, Light Leak, Split Tone
- Light Leak: old-camera light streaks in six colours (Amber, Red, Rose, Prism, Sun, Cool), with amount, position, width and edge
- Masks: Linear, Radial and Brush, up to 4 per photo
- Edit up to 9 photos at once, apply to all, save all, drafts
- Follows the phone's auto-rotate setting; landscape layout
- Adaptive icon (no white box on the home screen or splash screen)

## Layout
- `app/index.html`: the whole app (HTML, CSS, JS, GLSL)
- `android/`: manifest, theme, adaptive icon and other resources
- `tools/classes.dex`, `tools/build.sh`: the WebView shell and the APK build
- `icon/`: icon source

© Hale Irwin
