# PebbleTube

A YouTube client for Android, in the Pebble design language.

Pebble is not a colour scheme, it is a way of using one. A page is a wash of something, cards sit on
it as flat slabs with a wide radius and no shadow, and everything inside them is either ink, muted
ink, or a hairline. The accent is used sparingly and always as a *fill*: a switch, the chosen tab, a
primary button. That is the whole system, and it is applied to every screen in the app.

## What it does

- Watch, search, subscribe, keep playlists, download, and scroll Shorts.
- Home, Shorts, Music, Subscriptions and Library as tabs you can reorder, rename and switch off.
- Profiles: several people can each keep their own feed, history and subscriptions in one app.
- Linked devices, over your own Wi-Fi or a WebDAV folder.
- Picture-in-picture, background audio, and a mini player that docks above the navigation.
- Last.fm scrobbling, lyrics that follow playback, local media, and settings you can search.

## The design

- **One palette.** A washed page, flat slabs, ink and muted ink, and an accent used only as a fill.
  Light, dark and pitch black.
- **One icon set.** 1,114 glyphs drawn from Material Symbols, at one weight throughout.
- **One font.** OneGit Sans, in five weights.
- **Twenty-eight launcher icons.** Twelve hues in two fields, plus Pebble Black, Pebble Mono and
  Pebble Mono Dark.
- **Glass.** The nav slab, sheets and the mini player blur the page behind them, through a vendored
  copy of Kyant's backdrop engine.
- **Colour from artwork**, off by default: the page takes the colour of what is playing.

## Installing

Download the APK from the releases page and open it. Android will ask you to allow installs from
this source the first time.

## Building

JDK 17+, the Android SDK, then:

```sh
./gradlew :app:assembleDebug
```

CI builds a minified APK on every push to `main` and uploads it as an artifact.

## Where it comes from

PebbleTube is a fork of [Flow](https://github.com/Flow-Tube/Flow), a feature-rich YouTube and YouTube
Music client for Android built with Jetpack Compose. The Pebble design language comes from
[Auris](https://github.com/SwitchToWork/Auris) (its `pebblify` branch), where it was drawn for a music
player.

Both are GPL-3.0, and so is this. See [License](License) and [NOTICE](NOTICE).

| Project | Author | Licence |
|---|---|---|
| [Flow](https://github.com/Flow-Tube/Flow) — the client this is forked from | Flow \| A-EDev | GPL-3.0 |
| [Auris](https://github.com/SwitchToWork/Auris) — the Pebble design language | Convx Project | GPL-3.0 |
| [Material Symbols](https://github.com/google/material-design-icons) — the icon set | Google LLC | Apache-2.0 |
| [Kyant's backdrop](https://github.com/Kyant0/backdrop) — the glass engine | Kyant0 | Apache-2.0 |

## What this fork changed

- **Package and identity** — `com.pebblify.youtube`, launcher label `PebbleTube`, its own mark,
  splash, notification icon and TV banner.
- **A design system, not a skin** — `ui/pebble/` holds Pebble's palette, type scale, dimensions,
  components and icon set, ported from Auris.
- **The theme states Pebble in Material's roles** — `ui/theme/PebbleTheme.kt` maps Pebble's page,
  card, panel, ink, muted ink, hairline and accent onto Material's colour roles, its three radii onto
  Material's five shape slots, and its type scale onto Material's fifteen text styles.
- **The app's own face and icons** — OneGit Sans as the default family; every Material icon call site
  replaced with the Pebble set.
- **Rebranded end to end** — strings in 36 locales, the theme name, the splash, the notification
  icon, the TV banner, the bundled changelog.

## Licence

PebbleTube is free software: you can redistribute it and modify it under the terms of the GNU General
Public License as published by the Free Software Foundation, either version 3 of the Licence, or (at
your option) any later version. See [License](License).
