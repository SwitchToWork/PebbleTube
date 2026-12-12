# PebbleTube — changelog

PebbleTube is a fork of [Flow](https://github.com/Flow-Tube/Flow) (Copyright © 2025-2026 Flow | A-EDev,
GPL-3.0), dressed in the [Pebble](https://github.com/SwitchToWork/Auris) design language
(Copyright © 2026 Convx Project, GPL-3.0). The features below are inherited from Flow unless a line
says otherwise; the design, the identity and the icon set are PebbleTube's own.

The in-app changelog reads `app/src/main/assets/changelog/`. This file mirrors it for the repo.

---

## 1.0.0 — 2026-12-12

First release.

### The app

- A full YouTube client: watch, search, subscribe, playlists, downloads, and Shorts.
- Home, Shorts, Music, Subscriptions and Library as tabs you can reorder, rename and switch off.
- Profiles, so several people can keep their own feed, history and subscriptions in one app.
- Linked devices, over your own Wi-Fi or a WebDAV folder.
- Last.fm scrobbling, a lyrics view that follows playback, local media, and a settings tree with search.
- Picture-in-picture, background audio, and a mini player that docks above the navigation.

### The design

- **Pebble, as a system rather than a skin.** A washed page, flat slabs with a wide radius and no
  shadow, ink and muted ink, and an accent used only as a fill — a switch, the chosen tab, a primary
  button.
- **One icon set.** 1,114 glyphs drawn from Material Symbols, at one weight throughout.
- **One font.** OneGit Sans, in five weights.
- **Three palettes.** Light, dark and pitch black.
- **Twenty-eight launcher icons.** Twelve hues in two fields, plus Pebble Black, Pebble Mono and
  Pebble Mono Dark.
- **Colour from artwork**, off by default: the page takes the colour of what is playing.

### This release's work

- The launcher icon, splash, notification icon and TV banner all draw the same pebble mark.
- The navigation is one travelling highlight, hidden on Shorts and on scroll, with a drag to switch tabs.
- Shorts runs edge to edge, with a rail that folds away and stays folded for the feed.
- The channel's sections and its sort row use the same chips.
- Page titles step down in size rather than truncating.
- Settings → About carries the developer, the Telegram contact and the owner, with no Reddit row.

---

## Credits

| Project | Author | Licence |
|---|---|---|
| Flow — the client this is forked from | Flow \| A-EDev | GPL-3.0 |
| Auris — the Pebble design language | Convx Project | GPL-3.0 |
| Material Symbols — the icon set | Google LLC | Apache-2.0 |
| Kyant's backdrop — the glass engine | Kyant0 | Apache-2.0 |

PebbleTube is free software under the GNU General Public License v3.0. See [License](License) and
[NOTICE](NOTICE).
