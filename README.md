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

## Install

Download the APK from the [releases page](https://github.com/SwitchToWork/PebbleTube/releases) and
open it. Android will ask you to allow installs from this source the first time.

## Build

JDK 17+, the Android SDK, then:

```sh
./gradlew :app:assembleDebug
```

## Credits

PebbleTube is a fork of [Flow](https://github.com/Flow-Tube/Flow) by **Flow | A-EDev**, and wears the
design language of [Auris](https://github.com/SwitchToWork/Auris) by **Convx Project**. Icons come
from Google's [Material Symbols](https://github.com/google/material-design-icons), and the glass
engine from [Kyant's backdrop](https://github.com/Kyant0/backdrop).

All three are free software; this is too. See [License](License) and [NOTICE](NOTICE).
