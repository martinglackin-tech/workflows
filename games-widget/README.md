# Games Widget

A one-row Android home-screen widget with three buttons:

| Button | Opens |
|---|---|
| Boreen | https://boreen.co.uk/ |
| Wordle | https://www.nytimes.com/games/wordle/index.html |
| Crossword | https://www.theguardian.com/crosswords/series/quick (latest Guardian quick crosswords) |

- **Opens in Vivaldi** (stable, or Snapshot if that's what is installed). If Vivaldi isn't installed, it uses your default browser.
- **Material You**: on Android 12+ the background and the three buttons take their colours from your wallpaper (primary, secondary and tertiary tones) and switch with light/dark mode. Older Android gets a fixed green palette.
- **One row high**, 4 cells wide by default; it stretches sideways only.

## Install

1. On the phone, download `GamesWidget.apk` from this folder (or from the
   *Build Games Widget APK* run under the repo's Actions tab).
2. Open it and allow "install unknown apps" for your browser when asked.
3. Long-press the home screen → Widgets → **Games Widget → Daily games**.

## Change the links

Edit the `URL_*` constants in
`app/src/main/java/uk/glackin/gameswidget/GamesWidgetProvider.java`, and the
button labels in `app/src/main/res/values/strings.xml`.

## Build

`gradle assembleDebug` (Gradle 8.9+, JDK 17+, Android SDK 35). The GitHub
workflow does this on every push to `games-widget/`.

Note: each Actions build is signed with a fresh debug key, so to install a
newer build over an older one, uninstall the old one first.
