# GameOpt Android 5.3

Build: `gradle assembleDebug` (JDK 17, Android SDK 35, Gradle 8.9).

This project includes the GameOpt Control Desk panel, the existing optimization profiles and Low-End Lab, native device metrics, a foreground session service, and an optional floating overlay service.

The Free Fire FPS range is a heuristic estimate from available device metrics (screen refresh rate, RAM availability and thermal status). It is not an in-game FPS measurement and cannot guarantee performance. GameOpt's own FPS meter measures only the WebView interface.

The floating panel requires the user to grant Android's “Display over other apps” permission. Optional Free Fire foreground detection requires the user to grant “Usage access”; without it, the estimate still appears but the app cannot identify when Free Fire is in front. Background and overlay services show persistent notifications and can still be restricted by Android or the device manufacturer. The HTML profiles do not directly change Free Fire's internal graphics settings, GPU clocks, or system game-driver settings.


## V5.4 cinematic welcome
- First-launch cinematic welcome screen with neon gaming design.
- Existing V5.3 Android services and floating panel retained.
- Legacy GAMEOPT // COMBAT HUD section removed.
