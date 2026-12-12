<div align="center">

<br/>

<img src="Logo.png" alt="PebbleTube app icon" width="160" />

# PebbleTube

### A YouTube client for Android, in the Pebble design language

<br/>

[![Latest release](https://img.shields.io/github/v/release/SwitchToWork/PebbleTube?style=for-the-badge&labelColor=0d1117)](https://github.com/SwitchToWork/PebbleTube/releases)
[![License](https://img.shields.io/github/license/SwitchToWork/PebbleTube?style=for-the-badge&labelColor=0d1117)](https://github.com/SwitchToWork/PebbleTube/blob/main/License)

<br/>

[**Features**](#features) · [**Install**](#install) · [**Build**](#build) · [**Credits**](#credits)

---

</div>

## Features

- **Watch everything** — video, Shorts, music, playlists and downloads, with no account needed to start.
- **Tabs that fit you** — Home, Shorts, Music, Subscriptions and Library, reorderable and switchable.
- **Profiles** — several people, each with their own feed, history and subscriptions.
- **Linked devices** — keep two devices in step over your own Wi-Fi or a WebDAV folder.
- **A real player** — picture-in-picture, background audio, captions, speed, and a mini player that
  docks above the navigation.
- **Small things that matter** — Last.fm scrobbling, lyrics that follow playback, local media, and a
  settings tree you can search.

## The design

Pebble is not a colour scheme, it is a way of using one. A page is a wash of something, cards sit on
it as flat slabs with a wide radius and no shadow, and the accent is used sparingly and always as a
*fill*. That is the whole system, and it is applied to every screen.

- One icon set of 1,114 glyphs, at one weight throughout.
- One font, OneGit Sans, in five weights.
- Light, dark and pitch-black palettes.
- Twenty-eight launcher icons: twelve hues in two fields, plus Black, Mono and Mono Dark.
- Glass chrome over the page, through Kyant's backdrop engine.

## What's new in PebbleTube

**New**

- A design system of its own: Pebble's palette, type scale, radii and 1,114-glyph icon set, applied
  to every screen rather than painted on top of one.
- Its own identity — package, launcher label, mark, splash, notification icon and TV banner.
- Twenty-eight launcher icons: twelve hues in two fields, plus Black, Mono and Mono Dark.
- Colour from artwork, off by default: the page takes the colour of what is playing.
- A changelog you can read in the app, under Settings → About.

**Improved**

- The navigation is one travelling highlight, hidden on Shorts and on scroll, with a drag to switch
  tabs — no second bar, no duplicated chrome.
- Shorts runs edge to edge, with a rail that folds away and stays folded for the rest of the feed.
- The channel's sections and its sort row use the same chips, so the page reads as one design.
- Page titles step down in size rather than truncating.
- Rebranded end to end: strings in 36 locales, the theme name, the bundled changelog, the About page.

## Install

Download the APK from the [releases page](https://github.com/SwitchToWork/PebbleTube/releases) and
open it. Android will ask you to allow installs from this source the first time.

## Build

JDK 17+, the Android SDK, then:

```sh
./gradlew :app:assembleDebug
```

## Credits

**PebbleTube** — by **BonkerUnkil (Bonki)**, age 20. Prompt engineering, Android debugging, UI/UX
design. Owned by **MockUpToAlive**. Telegram: [@WorkFluentlySupport](https://t.me/WorkFluentlySupport).

**Flow** — the client this is forked from, by **Flow | A-EDev**
([Flow-Tube/Flow](https://github.com/Flow-Tube/Flow)). Every feature under the design is theirs; the
app would not exist without it.

**Auris** — the Pebble design language, by **Convx Project**
([SwitchToWork/Auris](https://github.com/SwitchToWork/Auris)).

**Material Symbols** — the icon set, by **Google LLC**
([material-design-icons](https://github.com/google/material-design-icons)).

**Kyant's backdrop** — the glass engine, by **Kyant0** ([Kyant0/backdrop](https://github.com/Kyant0/backdrop)).

All of it is free software; this is too. See [License](License) and [NOTICE](NOTICE).
