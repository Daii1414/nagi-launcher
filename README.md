<div align="center">

# 凪 Nagi Launcher

**A quiet, Japanese-first Android launcher.**
A big clock, your day at a glance, and your Naminori study stats on one calm, text-only home screen.

[![Release](https://img.shields.io/github/v/release/Daii1414/nagi-launcher?style=for-the-badge&label=release&color=F08A2C)](https://github.com/Daii1414/nagi-launcher/releases/latest)
[![License](https://img.shields.io/badge/license-MIT-3DA639?style=for-the-badge)](LICENSE)
[![Android](https://img.shields.io/badge/android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#download)
[![Kotlin](https://img.shields.io/badge/kotlin-jetpack%20compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#build-from-source)

<a href="https://github.com/Daii1414/nagi-launcher/releases/latest"><img src="docs/screen-home.png" width="300" alt="Nagi Launcher home screen" /></a>

**[Download APK](https://github.com/Daii1414/nagi-launcher/releases/latest)** &nbsp;·&nbsp; [Features](#features) &nbsp;·&nbsp; [Screenshots](#screenshots) &nbsp;·&nbsp; [Naminori setup](#naminori-setup) &nbsp;·&nbsp; [Build](#build-from-source)

</div>

> 凪 (*nagi*) means "calm sea" in Japanese — the lull between the waves.
> Nagi is the quiet home screen; [Naminori](https://naminori.fun) (波乗り, "riding waves") is the study app it keeps score with.

Nagi Launcher is a personal fork of [Minimo Launcher](https://github.com/VaibhavLakhera/minimo-launcher) 1.39.0. It keeps Minimo's text-first, distraction-free idea and adds a Japanese-first home screen with a small study dashboard for Naminori in the top-right corner.

## Features

### Home screen

- **Clock and date block** on the left: large time, date, and a day progress line with a thin capsule bar.
- **Day progress bar** with three lengths: short (120 dp), medium (200 dp) and full width.
- **Info line** under the bar: battery level, screen time today, and current weather with icon and temperature (Open-Meteo, location from the phone or set in weather settings).
- **Top-right study stats**: a small right-aligned column of Naminori numbers, separated from the clock by a thin vertical divider.
- **Text-only app list** below, with optional today's usage time next to each app name.
- **Naminori heatmap widget** under the header: study activity by day, in several styles and colors.

### Naminori study dashboard

Up to **17 metrics** from your Naminori account, right on the home screen. Each line can be turned on or off and dragged into any order in the **波乗り** settings tab. The tab also shows a live preview of the column and a reset button.

| Line | Name | What it shows |
|:---:|:---|:---|
| 今日 | Today | Study time today |
| カード | Cards | Cards reviewed today vs daily goal (`0/30`) |
| 保持率 | Retention | Share of correct reviews: today, else 7 days, else 30 days |
| 連続 | Streak | Current day streak |
| 単語 | Words | Words learned in total |
| 復習 | Due | Cards waiting for review |
| 今年 | Year | Cards reviewed this year |
| 累計 | Total | Total study time |
| 目標 | Goal | Progress to the 1000-hour goal |
| 順位 | Rank | Weekly leaderboard rank (`125/462`) |
| クエスト | Quests | Daily quests completed (`1/3`) |
| 時間目標 | Time goal | Today's study time vs your daily time goal, in % |
| 最高 | Best | Best day streak |
| 新単語 | New words | New words learned this year |
| 読書 | Reading | Progress in the book you are reading, in % |
| デッキ | Deck | Learned cards / all cards across all decks |
| 平均 | Average | Average study time per day |

The default set is five lines: 今日, カード, 保持率, 連続 and 単語.

Stats are loaded from the naminori.fun API. Your personal API token (starts with `nmn_`) is stored only in the launcher's private app storage and is sent only to naminori.fun to load your stats. It is not in this repository.

### Study heatmap widget

A study grid on the home screen, inspired by the Review Heatmap add-on for Anki:

- **4 styles**: year grid (a column per week, a cell per day, by cards), month strip (one row for the current month), month calendar (the current month as a calendar, with the month total in the header), and a text line.
- **6 color themes**: Mono, Lime, Olive, Ice, Magenta, Flame. Each theme has 6 shades: empty day plus 5 levels.
- **3 cell shapes**: rounded, square, circles.
- **3 grid sizes** for the year grid: compact, normal, large.
- **Month labels** switch for the year grid.

### Personalisation

- **Language picker** inside settings: Japanese, English, Russian.
- **App usage time**: show how long each app was used today on the home screen and in the app drawer, with a slider for the distance from the app name.
- **Minimo core**: app drawer with instant search and A–Z scroller, folders, hidden and favourite apps, launch delay, gestures (double-tap to lock, swipe, back to open the drawer), icon packs, custom fonts, light / dark / AMOLED / Material You themes, 12/24-hour clock, date formats, notification dots and hideable status and navigation bars.

## Screenshots

All screenshots are from the v1.0.0 build on a Redmi Note 9 Pro with the Japanese UI.

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/screen-home.png" width="240" alt="Home screen with Naminori stats and Flame heatmap" /><br /><sub><b>Home</b><br />Top-right stats and Flame year heatmap</sub></td>
    <td align="center" width="33%"><img src="docs/naminori-settings.png" width="240" alt="Naminori settings screen" /><br /><sub><b>Naminori settings</b><br />Widget style, heatmap colors, cell shape and size</sub></td>
    <td align="center" width="33%"><img src="docs/naminori-stats-list.png" width="240" alt="Top-right stats list with preview and switches" /><br /><sub><b>Top-right stats</b><br />Live preview, switches and drag handles</sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/naminori-stats-list-2.png" width="240" alt="Remaining stats lines and the reset button" /><br /><sub><b>All 17 lines</b><br />The remaining lines and the reset button</sub></td>
    <td align="center" width="33%"><img src="docs/customisation-day.png" width="240" alt="Day progress settings" /><br /><sub><b>Day progress</b><br />Show switch and bar length: short, medium, full width</sub></td>
    <td align="center" width="33%"><img src="docs/customisation-usage.png" width="240" alt="App usage time settings" /><br /><sub><b>App usage time</b><br />Switch and the distance slider for the time label</sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/heatmap-lime.png" width="240" alt="Year grid with Lime theme, circles and large cells" /><br /><sub><b>Year grid · Lime</b><br />Circle cells, large size</sub></td>
    <td align="center" width="33%"><img src="docs/heatmap-month.png" width="240" alt="Month calendar with Ice theme" /><br /><sub><b>Month calendar · Ice</b><br />The current month as a calendar</sub></td>
    <td align="center" width="33%"><img src="docs/heatmap-strip.png" width="240" alt="Month strip with Magenta theme" /><br /><sub><b>Month strip · Magenta</b><br />One row for the current month</sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/app-drawer.png" width="240" alt="App drawer with search and usage time" /><br /><sub><b>App drawer</b><br />Instant search and today's usage time</sub></td>
    <td align="center" width="33%"><img src="docs/settings-menu.png" width="240" alt="Settings menu" /><br /><sub><b>Settings</b><br />Short and clean</sub></td>
    <td align="center" width="33%"></td>
  </tr>
</table>

## Download

Get the latest APK from **[Releases](https://github.com/Daii1414/nagi-launcher/releases/latest)**: `Nagi-1.0.0.apk` (3.7 MB).

- Android 8.0 or newer (minSdk 26, targetSdk 37).
- Package name: `com.minimo.launcher`.
- Version 1.0.0 (183).

### Install

1. Download the APK to your phone.
2. **Uninstall the original Minimo Launcher first.** Nagi is signed with a different key, so Android cannot install it over the Play Store or F-Droid version. Uninstalling removes the old app data.
3. Open the APK and install it. Allow installs from your browser or file manager if Android asks.
4. Open Nagi and set it as the default home app.

## Naminori setup

1. Get your Naminori API token on [naminori.fun](https://naminori.fun). The token starts with `nmn_`.
2. Long-press an empty spot on the home screen and open **波乗り**.
3. Turn on 「波乗りを表示」 and paste the token into 「波乗り API トークン」.
4. Pick the widget style and, for the heatmap, the colors, cell shape, size and month labels.
5. Scroll to 「右上の統計」: switch lines on or off, and drag the handle on the left to change the order.

## Build from source

Requirements: JDK 21 and Android SDK with platform 37.

```bash
git clone https://github.com/Daii1414/nagi-launcher.git
cd nagi-launcher
./gradlew :app:assembleFossRelease
```

The APK is written to `app/build/outputs/apk/foss/release/app-foss-release-unsigned.apk`. The release build is unsigned; sign it with your own key before installing:

```bash
zipalign -f -p 4 app-foss-release-unsigned.apk aligned.apk
apksigner sign --ks your.keystore --out Nagi.apk aligned.apk
```

For a debug build, use `./gradlew :app:assembleFossDebug`.

## Project layout

| Path | What is inside |
|:---|:---|
| `app/src/main/java/com/minimo/launcher/data/naminori/` | Naminori API client, data model, stat list, heatmap themes and styles |
| `app/src/main/java/com/minimo/launcher/ui/home/components/NaminoriStatsColumn.kt` | Top-right stats column |
| `app/src/main/java/com/minimo/launcher/ui/home/components/NaminoriWidget.kt` | Naminori heatmap widget |
| `app/src/main/java/com/minimo/launcher/ui/home/components/HomeBody.kt` | Home screen layout |
| `app/src/main/java/com/minimo/launcher/ui/components/DayProgressView.kt` | Day progress bar |
| `app/src/main/java/com/minimo/launcher/ui/settings/naminori/` | 波乗り settings screen |
| `app/src/main/res/values-ja/`, `values-ru/` | Japanese and Russian translations |

## Tech stack

- Kotlin, Coroutines, Flow and Jetpack Compose
- Hilt, Room, DataStore, Navigation
- minSdk 26, targetSdk 37
- Open-Meteo for weather (no API key)

## Credits

- Based on [Minimo Launcher](https://github.com/VaibhavLakhera/minimo-launcher) by Vaibhav Lakhera, MIT License.
- Naminori and its logo belong to their authors. This fork is not affiliated with Naminori.
- Weather data by [Open-Meteo](https://open-meteo.com).

## License

MIT. See [LICENSE](LICENSE).
Original work © 2024 Vaibhav Lakhera. Fork changes © 2026 Daii1414.
