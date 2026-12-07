
# BetterKeyNav

Utility tool that provides key bindings and other helpful interceptions to make pure keypad navigation in Android apps more feasible in today's touchscreen-driven world.
> **Beta:** this is a public beta. Expect some rough edges and potential instabilities, and expect settings to change between releases.

## Motivation
> *We are all born with the ultimate pointing device—our fingers—and*
> *iPhone uses them to create the most...*
> *- Steve Jobs*

With the recent anti-doom scrolling revolution and the rising amount of Android keypad phones coming out, I truly believe DPad navigation is one of the most helpful ways to break away from the habit of mindless scrolling, because as Steve Jobs implied, scrolling with our fingers is just too easy. Unfortunately, the reality is that most apps are not created with DPad users in mind. 

I hope with BetterKeyNav, we can start pushing for keypad navigation to be prioritized just as much as the touchscreen experience.

## Features
BetterKeyNav runs as an Accessibility Service to enable the following navigation features:

- 🏃 **Quick jump to elements**: press your Quick Jump key and every focusable element on screen gets a small
  hint label. Press on the corresponding hint key to jump straight to that element. Can also assign a modifier key to hold to click on the element right away.
  - **Hint style**: choose **Numbers** (0–9, 10 per page) or **Letters** (A–Z, up to 26 per page). The app
    asks you on first launch, and you can change it later in settings. Letters works best on a full QWERTY
    keyboard.
  - Use DPad left and right keys to flip through the pages of labels.
- 🔦 **Focus highlight**: draws a clear border around whatever has D-pad focus. Some phones (i.e. Titan Pocket) hide the normal focus ring, which makes D-pad navigation pretty much guesswork. You can limit it to (or exclude) specific apps.
- 🚫 **Touch lock**: long-press a key to block/unblock the touchscreen, turning your device closer to a traditional dumbphone.
- ✢ **D-pad remapping** *(needs Shizuku, see below)*: turn QWERTY keys into D-pad Up/Down/Left/Right/Select,
  for QWERTY phones like Titan series that don't have a real D-pad.
- ⌨️ **Input mode**: While you're typing in a text field, BetterKeyNav gets out of the way so keys type normally.Press Select/Enter on a field to start typing in it, and press Back (or move off the field) to go back to navigating.
- **Additional UI bindings**: Bind keys to pull down the notification shade or quick settings.

## Devices

It's meant for phones with a hardware keypad or QWERTY keyboard. I've tested it on the following devices:

- Unihertz Titan Pocket (Android 11)
- Unihertz Titan 2 (Android 16)
- Qin F21 running Dumbdroid (Android 14)

It should run on Android 8.1 and newer, but other devices are less tested, and the OEM skin can change how focus behaves.

## Install

1. Download the latest APK from [GitHub Releases](../../releases) and sideload it (or build it from source
   if you don't trust it). BetterKeyNav is not on Google Play.
2. Open the app and pick a hint style when it asks.
3. Tap the banner to open Accessibility settings, and turn on the BetterKeyNav service.
4. Back in the app, bind keys to whichever features you want.

### Verifying the APK

Release APKs from 0.3.0-beta on are signed with this certificate (SHA-256):

```
00:E2:51:7D:7D:B6:DD:6B:C7:A0:A4:90:4B:FA:EE:6F:74:2B:68:CE:7B:2C:73:AD:70:08:8B:32:0C:95:56:E8
```

## Shizuku (only needed for D-pad remapping)

To enable D-Pad remapping, BetterKeyNav uses [Shizuku](https://github.com/RikkaApps/Shizuku). **You only need Shizuku for D-pad remapping.** Every other feature works without it.

**Use Shizuku 13.5.4**, installed from [Shizuku's GitHub releases](https://github.com/RikkaApps/Shizuku/releases/tag/v13.5.4).

> ⚠️ **Shizuku 13.6.0 is known to break D-pad remapping on Android 16** (confirmed on the Titan 2): Shizuku
> fails to start BetterKeyNav's key service. The symptom is that **remapped keys silently do nothing**, with no
> error. If that happens, check your Shizuku version first. The Play Store version can auto-update you back
> to 13.6.0, so either install from GitHub or turn off auto-update for Shizuku.

## License

[MIT](LICENSE). You're free to use, modify and share it, including in closed-source projects, as long as
you keep the copyright and license notice.
