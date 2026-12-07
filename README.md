# BetterKeyNav

A hobby project I made because navigating Android with a D-pad or a hardware keyboard kinda sucks.

> **Alpha:** this is an early public alpha. Expect rough edges, and expect settings to change between releases.

## What it does

BetterKeyNav runs as an Accessibility Service and adds key bindings that make keyboard/D-pad navigation less
annoying. Everything is opt-in: bind a key to a feature in the app and it starts working.

- **Jump to first / last element**: skip straight to the first or last focusable thing on screen instead of
  tabbing around forever.
- **Quick Jump**: press your Quick Jump key and every focusable or tappable element on screen gets a small
  hint label.
  Type a hint to jump focus straight to that element. If there are more targets than fit on one page, D-pad
  left/right flips between pages. Back (or the Quick Jump key again) cancels.
  - **Hint style**: choose **Numbers** (0–9, 10 per page) or **Letters** (A–Z, up to 26 per page). The app
    asks you on first launch, and you can change it later in settings. Letters works best on a full QWERTY
    keyboard.
  - In Letters mode, letters you've remapped to D-pad keys (see below) are left out of the hints, so they keep
    working as D-pad keys, e.g. for flipping pages.
- **Click mode**: while Quick Jump is open, hold your Click mode modifier key (you choose which key) and the
  indicator switches to "Click mode". Typing a hint while holding it *clicks* the element instead of just
  focusing it. Holding the key before you press Quick Jump starts straight in Click mode. Things that can be
  tapped but not focused (like quick settings tiles) are labelled too; without the modifier, picking one moves
  focus to the nearest focusable thing around it.
- **Focus highlight**: draws a clear border around whatever has D-pad focus. Some phones hide the normal
  focus ring, which makes D-pad navigation pretty much guesswork. You can limit it to (or exclude) specific
  apps.
- **Touch lock**: long-press a key to block/unblock the touchscreen, handy for stopping a phone in your pocket
  from tapping things. A short press still does whatever the key normally does. You can choose which apps it
  applies to.
- **Open notifications / quick settings**: bind keys to pull down the notification shade or quick settings.
  Quick Jump and Click mode work in there too.
- **D-pad remapping** *(needs Shizuku, see below)*: turn ordinary keys into D-pad Up/Down/Left/Right/Select,
  for keyboard phones that don't have a real D-pad.

While you're typing in a text field, BetterKeyNav gets out of the way so keys type normally. Press
Select/Enter on a field to start typing in it, and press Back (or move off the field) to go back to
navigating.

There's also some per-app stuff baked in for a handful of apps I personally use (Google Maps, Google Messages,
Thunderbird).

## Devices

It's meant for phones with a hardware keypad or QWERTY keyboard. I mainly test it on a **Unihertz Titan 2
(Android 16)**. It should run on Android 8.1 and newer, but other devices are less tested, and the OEM skin
can change how focus behaves.

## Install

1. Download the latest APK from [GitHub Releases](../../releases) and sideload it (or build it from source
   if you don't trust it). BetterKeyNav is not on Google Play.
2. Open the app and pick a hint style when it asks.
3. Tap the banner to open Accessibility settings, and turn on the BetterKeyNav service.
4. Back in the app, bind keys to whichever features you want.

### Verifying the APK

Release APKs from 0.3.0-alpha on are signed with this certificate (SHA-256):

```
00:E2:51:7D:7D:B6:DD:6B:C7:A0:A4:90:4B:FA:EE:6F:74:2B:68:CE:7B:2C:73:AD:70:08:8B:32:0C:95:56:E8
```

Check a download with [AppVerifier](https://github.com/soupslurpr/AppVerifier), or on a computer with
`apksigner verify --print-certs BetterKeyNav-<version>.apk`. If the fingerprint doesn't match, don't
install it. After the first install, Android itself refuses any update that isn't signed with the same key.

Earlier releases (0.1.0 and 0.2.0-alpha) were signed with a debug key, so uninstall those once before
installing a signed release.

## Shizuku (only needed for D-pad remapping)

Android doesn't let an accessibility service send D-pad key presses to other apps. To do that, BetterKeyNav
uses [Shizuku](https://github.com/RikkaApps/Shizuku). **You only need Shizuku for D-pad remapping.** Every
other feature works without it.

**Use Shizuku 13.5.4**, installed from
[Shizuku's GitHub releases](https://github.com/RikkaApps/Shizuku/releases/tag/v13.5.4).

> ⚠️ **Shizuku 13.6.0 is known to break D-pad remapping on Android 16** (confirmed on the Titan 2): Shizuku
> fails to start BetterKeyNav's key service. The symptom is that **remapped keys silently do nothing**, with no
> error. If that happens, check your Shizuku version first. The Play Store version can auto-update you back
> to 13.6.0, so either install from GitHub or turn off auto-update for Shizuku.

Setup:

1. Install Shizuku 13.5.4 and start it, either:
   - **Wireless debugging** (Android 11+): follow the pairing steps in the Shizuku app, or
   - **USB/adb** from a computer:
     `adb shell sh /storage/emulated/0/Android/data/moe.shizuku.privileged.api/start.sh`
2. In BetterKeyNav, under D-pad remapping, tap **Grant** and allow BetterKeyNav in the Shizuku prompt.
3. Bind your D-pad keys and turn on **Enable D-pad remapping**.

Without root, Shizuku stops when the phone reboots, so you'll need to start it again after every reboot.

## Known issues (alpha)

- Mostly tested on one device (Titan 2, Android 16). Other phones and OEM skins may behave differently.
- D-pad remapping depends on Shizuku. See the 13.6.0 warning above.
- Some apps have weird focus behavior that makes Quick Jump or first/last jump less useful in them.
- Settings can change between alpha releases. For example, the old standalone Click mode key is now a
  modifier you hold during Quick Jump, so you'll need to bind it again.

## Disclaimer

This is purely a personal project I work on in my spare time. I'm not looking to add support for specific apps
on request — feel free to fork away!

## License

[GPL-3.0](LICENSE). You're free to use, modify and share it; if you distribute a modified version, it has to
stay open source under the same license.
