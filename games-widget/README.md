# Games Widget

A one-row Android home-screen widget with three buttons:

| Button | Opens |
|---|---|
| Boreen | https://boreen.co.uk/ |
| Wordle | https://www.nytimes.com/games/wordle/index.html |
| Crossword | today's Guardian quick crossword (https://www.theguardian.com/crosswords/quick/<number>) |

- **Opens in Vivaldi as a Custom Tab**: the game fills the screen under a thin bar with a close button, without Vivaldi's address bar, tabs or toolbar, and keeps your Vivaldi logins and saved progress. If Vivaldi isn't installed, it uses your default browser.
- **Material You**: on Android 12+ the background and the three buttons take their colours from your wallpaper (all three buttons share one tone) and switch with light/dark mode. Older Android gets a fixed green palette.
- **One row high**: a slim pill like the Google search bar, centred in its cell; it stretches sideways only.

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

## Today's crossword

Each tap goes through a small invisible activity (`OpenGameActivity`) that
works out the address at that moment, so the Crossword button always opens
today's Guardian quick crossword (Saturday's on a Sunday). The number is
counted from No 17,656 on Mon 7 Dec 2026, one puzzle every Monday to
Saturday, none on Christmas Day. If the Guardian skips another day, change
`QUICK_REF_DATE` / `QUICK_REF_NO` in `OpenGameActivity.java`.
