# PebbleTube — changelog

Everything that has shipped in PebbleTube. The app reads the same notes from
`app/src/main/assets/changelog/`, under Settings → About → Changelog.

---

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
