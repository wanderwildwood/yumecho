<img src="screenshots/icon-512.png" width="96" alt="">

# Dream Log

Set it before you sleep. If you wake from a dream, press a volume key and say what you saw; it is written down for you. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 12 or later.

| | | | |
|---|---|---|---|
| ![The log](screenshots/1-log.png) | ![Armed for the night](screenshots/2-armed.png) | ![One dream](screenshots/3-dream.png) | ![What it does with what it hears](screenshots/4-about.png) |

## Features

- **No looking:** one buzz starts recording, two stop it, with the screen off and locked.
- **Written down:** the phone turns speech into text by itself.
- **Recordings kept:** each dream keeps its audio.
- **Languages:** English built in; others can be downloaded.
- **Save and back up:** words to a text file, or everything to one backup file.
- **Sync:** optionally send the words to [Memo](https://github.com/wanderwildwood/oboegaki) or your own Nextcloud.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Good to know

- The phone mishears, especially someone half asleep. The recording is the real one.
- On a Kompakt, a minute of speech takes about half a minute to write down.
- Another language needs a one-time 60 MB download.

## Install

Download [yumecho.apk](https://github.com/wanderwildwood/yumecho/releases/latest/download/yumecho.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

Recordings stay on the phone, and there is no account, no ads and no tracking. It goes online only to download a language or to send dream words to your own Nextcloud, if you ask. The full list is in the [privacy policy](PRIVACY.md).

## Building

```
sh models/fetch.sh
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned.

## Credits and license

Speech recognition is [whisper.cpp](https://github.com/ggml-org/whisper.cpp) (MIT) with OpenAI's [Whisper](https://github.com/openai/whisper) model (MIT). Interface with Mudita's [MMD](https://github.com/mudita/MMD), icons from [Material Symbols](https://fonts.google.com/icons) (Apache 2.0).

[GPL-3.0-only](LICENSE). Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
