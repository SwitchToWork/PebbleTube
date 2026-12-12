# PebbleTube — changelog

Everything that has shipped in PebbleTube. The app reads the same notes from
`app/src/main/assets/changelog/`, under Settings → About → Changelog.

---

## 1.0.1 — 2026-12-12

The first update since release: everything below arrived after 1.0.0.

### New

- **An update panel.** When a build is waiting, a sheet rises over the feed with the version, three
  lines of what changed, and three answers: What's new, Remind me, Download and install.
- **The support channel, in the app.** About and the last setup step show the Telegram channel's own
  picture, its name and its live member count, with a Join button.
- **The developer, in the setup.** Portrait, name, age and role, what they build with, and Star,
  Follow and Join — collapsed behind a "More details" arrow so it never blocks the finish button.
- **Pebble Mono Dark.** The white mark on the ink field, alongside the other launcher icons.

### Better

- **Search suggestions are slabs.** They were bare list rows, edge to edge and touching; each is a
  rounded card with page showing between rows.
- **The search field is a pill.** It was a 28dp corner, which at that height reads as a rectangle.
- **Shorts runs edge to edge**, under the gesture bar, with no band of empty page below it.
- **Hiding the Shorts rail lasts** for the rest of the feed instead of returning on every swipe.
- **The minimise chevron** comes from the app's own icon set and sits on the video with nothing behind it.
- **The channel's sections** use the same chips as the sort row beneath them.

### Fixed

- **The channel card kept losing its picture** when it scrolled out of view and back.
- **Page titles step down in size** rather than truncating to "Subscriptio…".
- **Reddit removed** from About: there is no account behind it.
- **Support and donations removed** from Settings.

## 1.0.0 — 2026-12-12

The first release.

### What it is

A YouTube client for Android: video, Shorts, music, playlists, downloads and local media, with no
account needed to start.

### Watching

- Watch, search, subscribe, and save to playlists.
- Shorts with a rail that folds away, and stays folded for the rest of the feed.
- Picture-in-picture, background audio, and a mini player that docks above the navigation.
- Captions, playback speed, quality and codec selection, gesture seeking.

### The app

- Home, Shorts, Music, Subscriptions and Library as tabs you can reorder and switch off.
- Profiles: several people, each with their own feed, history and subscriptions.
- Linked devices over your own Wi-Fi or a WebDAV folder.
- Last.fm scrobbling, lyrics that follow playback, and a settings tree you can search.

### The design

- **One palette.** A washed page, flat slabs with a wide radius and no shadow, ink and muted ink, and
  an accent used only as a fill. Light, dark and pitch black.
- **One icon set.** 1,114 glyphs, at one weight throughout.
- **One font.** OneGit Sans, in five weights.
- **Twenty-eight launcher icons.** Twelve hues in two fields, plus Pebble Black, Pebble Mono and
  Pebble Mono Dark.
- **Glass.** The navigation slab, sheets and the mini player blur the page behind them.
- **Colour from artwork**, off by default: the page takes the colour of what is playing.

### First-release fixes

- The launcher icon, splash, notification icon and TV banner all draw the same mark.
- The navigation is one travelling highlight — no second bar, no duplicated chrome.
- Shorts runs edge to edge, with no band of empty page below it.
- The channel's sections and its sort row use the same chips.
- Page titles step down in size rather than truncating.

---

## Credits

PebbleTube is built on other people's work, and says so.

- **Flow** — the client this is forked from. Copyright © 2025-2026 Flow | A-EDev, GPL-3.0.
  [Flow-Tube/Flow](https://github.com/Flow-Tube/Flow)
- **Auris** — the Pebble design language. Copyright © 2026 Convx Project, GPL-3.0.
  [SwitchToWork/Auris](https://github.com/SwitchToWork/Auris)
- **Material Symbols** — the icon set. Copyright © Google LLC, Apache-2.0.
  [google/material-design-icons](https://github.com/google/material-design-icons)
- **Kyant's backdrop** — the glass engine. Copyright © 2025 Kyant0, Apache-2.0.
  [Kyant0/backdrop](https://github.com/Kyant0/backdrop)

PebbleTube itself is Copyright © 2026 MockUpToAlive, written by **BonkerUnkil (Bonki)**, and is free
software under GPL-3.0. See [License](License) and [NOTICE](NOTICE).
