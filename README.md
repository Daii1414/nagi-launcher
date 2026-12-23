# Nagi Launcher (凪)

Nagi (凪, "calm sea") is a quiet, text-first Android launcher with a Japanese-first design.
It is a personal fork of [Minimo Launcher](https://github.com/VaibhavLakhera/minimo-launcher)
with a small study dashboard for [Naminori](https://naminori.fun) on the home screen.

<p align="center">
  <img src="docs/screen-home.png" alt="Nagi Launcher home screen" width="32%" />
</p>

## Download

Get the latest APK from [Releases](https://github.com/Daii1414/nagi-launcher/releases/latest).

- Android 8.0 or newer.
- Package name: `com.minimo.launcher`.
- Uninstall the original Minimo first. Nagi is signed with a different key, so Android cannot
  install it over the Play Store or F-Droid version. Uninstalling removes the old app data.

## What is different from Minimo

- **Japanese-first minimal home.** Big clock and date on the left, a thin divider, and a small
  right-aligned study stats column. English and Russian are supported too; the launcher language
  can be picked in settings.
- **Naminori study stats.** Up to 17 text metrics in the top-right corner: study time today,
  cards today, retention, day streak, daily quests, time goal, weekly rank, words learned, total
  time, new words this year, reading progress, deck progress, daily average and more. Every line
  can be turned on or off and dragged into any order in the **波乗り** settings tab.
  The stats come from the Naminori API. Your personal API token is stored only on the device.
- **Study heatmap widget.** An Anki Review Heatmap-style grid on the home screen with 4 styles
  (year grid, month strip, month calendar, text line), 6 color themes (Mono, Lime, Olive, Ice,
  Magenta, Flame), 3 cell shapes (rounded, square, circles), 3 grid sizes and a month label
  switch.
- **Day progress bar.** A thin capsule bar under the date shows how much of the day has passed.
  Choose short, medium or full width.
- **App usage time.** Each app on the home screen and in the app drawer can show how long it was
  used today, with a setting for the distance from the app name.
- **Small extras.** Russian and Japanese localization, extra date formats, a minimal settings
  layout.

## Build

Requirements: JDK 21 and Android SDK (compile SDK 37).

```bash
./gradlew :app:assembleFossRelease
```

The APK is written to `app/build/outputs/apk/foss/release/`.

## Credits

- Based on [Minimo Launcher](https://github.com/VaibhavLakhera/minimo-launcher) by Vaibhav
  Lakhera, MIT License.
- Naminori and its logo belong to their authors. This fork is not affiliated with Naminori.

## License

MIT. See [LICENSE](LICENSE).
Original work © 2024 Vaibhav Lakhera. Fork changes © 2026 Daii1414.
