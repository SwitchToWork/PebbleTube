# PebbleTube

A YouTube client in the Pebble design language.

Pebble is not a colour scheme, it is a way of using one. A page is a wash of something, cards sit
on it as flat white (or near-black) slabs with a wide radius and no shadow, and everything inside
them is either ink, muted ink, or a hairline. The accent is used sparingly and always as a *fill*:
a switch, the chosen tab, a primary button. That is the whole system.

PebbleTube is that system applied to a full YouTube client — watch, search, subscribe, playlists,
Shorts, downloads, and the player.

## Where it comes from

PebbleTube is a fork of [Flow](https://github.com/Flow-Tube/Flow), a feature-rich YouTube and YouTube
Music client for Android built with Jetpack Compose. The Pebble design language comes from
[Auris](https://github.com/SwitchToWork/Auris) (its `pebblify` branch), where it was drawn for a
music player.

Both are GPL-3.0, and so is this. See [License](License) and [NOTICE](NOTICE).

## What changed from Flow

- **Package and identity** — `com.pebblify.youtube`, launcher label `PebbleTube`, new mark.
- **A design system, not a skin** — `ui/pebble/` holds Pebble's palette, type scale, dimensions,
  components and icon set, ported from Auris.
- **The theme states Pebble in Material's roles** — `ui/theme/PebbleTheme.kt` maps Pebble's page,
  card, panel, ink, muted ink, hairline and accent onto Material's colour roles, its three radii
  onto Material's five shape slots, and its type scale onto Material's fifteen text styles. Every
  screen in the app reads those roles, so every screen comes out in Pebble.
- **Pebble is the default palette** (`ThemeMode.SAGE`, shown in the picker as *Pebble*). The rest
  of Flow's catalogue is still there, and a non-Pebble palette still gets a Pebble palette derived
  from it, so Pebble components work under any of them.
- **The app's own face** — OneGitSans ships as the default family, one variable file carrying every
  weight the type scale asks for.
- **The app's own icons** — 969 Material icon call sites replaced with the Pebble set across 330
  files, and every remaining glyph moved to its filled cut, so the app draws at one weight. The
  few that stay Material are drawn in the same family the Pebble set comes from.
- **Pebble Pitch** — true black is the same palette with the page at #000: the page is the panel and
  a card is the smallest lift that still reads as a slab.
- **Pill navigation** — the bottom bar is one floating slab with a pill per tab and the accent's
  wash behind the chosen one.
- **Slabs and pills** — a feed card is one flat card holding its picture and its text; every chip
  and button that is not a card is a pill.
- **The page wash** — routes paint a vertical gradient rather than a flat fill, which is what lets
  a card be a flat slab with no shadow and still read as sitting on something.
- **Frosted glass** — Kyant's backdrop engine is vendored as source (`ui/components/backdrop`,
  Apache 2.0). The page is recorded once; the chrome floating over it is glass: the nav slab blurs
  the feed behind it, and sheets, the mini player and the snackbar wear the same frost.

## Building

Same as Flow: JDK 17+, the Android SDK, and

```sh
./gradlew :app:assembleDebug
```

## Status

The design system, theme and glass engine are in place and the shared chrome (navigation, top bars,
page background, grouped rows, cards, sheets, mini player) is rebuilt in Pebble. Screens that were not rebuilt by
hand still inherit all of it through the theme — they are Pebble in colour, type, radius and
component shape, but their layouts are Flow's. Rebuilding the remaining screens one at a time is
the work that is left.
