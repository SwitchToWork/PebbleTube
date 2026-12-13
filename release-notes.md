## PebbleTube 1.0.3

Everything since 1.0.1, plus a first pass at signing in.

### New

- **Sign in to YouTube.** Settings → System → Account opens Google's own login page and keeps the
  session it leaves behind. Likes, subscriptions and history follow the account instead of the
  device. Sign out from the same page.
- **What's New, once per build.** The first launch after an update opens a page with the real
  switches for what changed — not a list. Try a feature there and it stays on.
- **Classic design** (Appearance). One switch puts the app back in 1.0.1's language: flat rows, no
  rounded containers.
- **Google Sans Flex** joins the font choices.
- **Adaptive player size** is a switch again, off by default.

### Better

- Every chip row — Home, Search, Channel, Library, History, Explore, Music, Subscriptions — sits in
  the same card, at the same gutter.
- The watch page: comments are their own container again, and the page's sections stack in order.
- Each comment is its own slab with a seam, so a thread reads as a list.
- Shorts grids use the page gutter; Shorts posters take the card corner.
- The channel's two chip rows have air between them and inside their cards.
- The seek bar stops inside the player's corners.
- The player's back control is a chevron again; the top bar's arrow is bare.

### Fixed

- The comment preview drew outside its card — its text was unconstrained and its emoji were drawn
  in a separate layer.
- The Subscriptions tab icon was drawn outside its own box, so it showed as nothing.
- The channel card lost its picture when it scrolled out of view and back.

### Notes

- The APK is signed with the debug key, so it installs over earlier builds of the same key.
- Sign-in uses the web session, not the official API. Google can change it; brand-channel switching
  is not in this build yet.
