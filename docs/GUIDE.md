# 夢帳 yumechō — Dream Log

Arm it before you sleep. If you wake from a dream, press a volume key without looking and say
what you saw. In the morning it is written down. Built for the
[Mudita Kompakt](https://mudita.com/products/kompakt/) and its E Ink screen.

*Yumechō* is 夢帳, a dream notebook: the one kept by the bed, which nobody can find a pen for
at four in the morning.

Not a fork. Written from scratch in Kotlin and Jetpack Compose, using Mudita's own
[MMD](https://github.com/mudita/MMD) design system, with speech recognition by
[whisper.cpp](https://github.com/ggml-org/whisper.cpp) running on the phone itself.

| | |
|---|---|
| ![The log](../screenshots/1-log.png) | ![Armed for the night](../screenshots/2-armed.png) |
| ![One dream](../screenshots/3-dream.png) | ![What it does with what it hears](../screenshots/4-about.png) |

## How long the words take

On a Kompakt, a minute of speech takes about half a minute to write down.

## How it works

- **Armed**, it waits with the screen off and the phone locked. Nothing lights the screen and
  nothing unlocks it.
- **A volume key** starts a recording: one buzz. Press again and it stops: two buzzes. If you
  say your dream and fall back asleep, it stops by itself after twenty seconds of quiet. One
  long buzz means nothing was recorded: the microphone would not start, or failed at once.
- **Afterwards**, while you sleep, the phone listens to the recording and writes down what it
  heard. A recording with nothing in it louder than the room is marked as nothing said rather
  than handed to the recognizer, which, given silence, invents a polite "Thank you."
- **In the morning** the log shows each night's dreams, and each one keeps its recording. The
  phone mishears, especially someone half asleep, and the recording is the real one.
- It disarms itself after twelve hours, or, if a dream is being recorded then, as soon as it ends.
- **To write them up**, "Save the words to a file" at the foot of the log saves every dream in
  one Markdown file, oldest night first, to copy to a computer. The recordings stay on the
  phone.

- **Kept in Memo**, if you turn on "Keep dreams in Memo" behind the cog: each dream's words
  also become a Markdown note in a `Dreams` folder of [Memo](https://github.com/wanderwildwood/oboegaki),
  named for when the recording began ("Dreams/2026-10-05 0712.md"), so they sync wherever
  Memo syncs, turn up in its search, and open in any Markdown editor. A deleted dream's note is
  deleted too. The recordings are not copied. Memo takes them only from the released Dream
  Log, and Dream Log asks Memo before it turns the setting on. Before every send it checks that
  the app answering is Memo itself, by its package name and the certificate it is signed with,
  and sends nothing otherwise.
- **Kept in your Nextcloud**, if you sign in under Settings > Nextcloud and turn on sending: the
  words of each dream (never the recordings) are saved as Markdown files in a folder of your own
  Nextcloud, over https. Sign-in is Nextcloud's own page (Login Flow v2); the app password it hands
  over is sealed with the Android Keystore. Off by default. A deleted dream's copy is deleted too.
  If Home, the launcher, is signed in to Nextcloud, "Use the phone's Nextcloud account" uses
  its account instead, with no sign-in here; when Home signs out, Dream Log stops sending.
- **The words can be looked up.** A dream's words are selectable, and the menu over them has
  Define, from the Dictionary, behind its ⋮.

Settings holds those two switches, the Nextcloud sign-in, the language dreams are heard in,
Dark mode, and **Save a backup** and **Restore from a backup**: every recording and its words in
one file, put where you choose and brought back on this phone or a new one.

### Why a volume key

It is the one button you can find in the dark without looking, and the only one Android lets an
app hear with the screen off. While armed, the app tells Android it is playing to a remote
speaker whose volume it looks after (it plays nothing), so the volume keys come to it instead
of moving any of the phone's volumes. Ringer, notification and media volumes are never touched,
and it works the same with the phone set to ring, vibrate or silent.

## Permissions

`RECORD_AUDIO`, to record. `FOREGROUND_SERVICE`, `WAKE_LOCK` and `VIBRATE` keep it listening
for the key through the night and give the buzzes. The recognition runs on the phone, and
nothing it hears leaves it.
`INTERNET`, only to download the listening model for a language other than English, when one
is chosen in the settings, and to send the words of dreams to your own Nextcloud, if you turn that on;
with neither, the app never goes online. With "Keep dreams in Memo" on, the
words are handed to Memo on the same phone, and Memo syncs them if it has been set up to. The details, and how to check them
rather than take them on trust, are in [PRIVACY.md](../PRIVACY.md).

## Size

Almost all of the APK is the speech model, `ggml-base.en-q5_1` (57 MB, English only).
Choosing another language in the settings (Czech, Danish, Dutch, Finnish, French, German,
Italian, Norwegian, Polish, Portuguese, Spanish, Swedish) downloads the multilingual
`ggml-base-q5_1` (60 MB) once; choosing English again deletes it. On a
Kompakt it wrote 55 seconds of speech down in 28, with punctuation. The smaller `tiny.en` was
quicker on a short clip but left out the punctuation, and a dream is hard enough to read back
already.

## Building

```
sh models/fetch.sh        # downloads the model and checks it by hash
./gradlew assembleDebug
```

A release build is signed only when a key is present in `signing/`. There is no fallback key:
without one, `assembleRelease` produces an unsigned APK that will not install anywhere.

## Contributing

Issues and pull requests are welcome.

## Getting it, and keeping it

Download <https://github.com/wanderwildwood/yumecho/releases/latest/download/yumecho.apk>
and sideload it. That address always points at the newest release, and every release
publishes a `.sha256` beside the APK if you would rather check than trust.

For updates without doing this by hand, add this repository to
[Obtainium](https://github.com/ImranR98/Obtainium):

    https://github.com/wanderwildwood/yumecho

Questions, ideas, or just saying hello: the wander the dev Discord, <https://discord.gg/UMW8yJg7dQ>

## License

GNU General Public License v3.0 only. Copyright wander wildwood.

Bundled, under their own licenses:

- [whisper.cpp](https://github.com/ggml-org/whisper.cpp) v1.9.4, MIT, in
  `app/src/main/cpp/whisper.cpp`, trimmed to the parts an Android CPU build compiles
- OpenAI's [Whisper](https://github.com/openai/whisper) model, MIT, as converted by the
  whisper.cpp project
- Icons from [Material Symbols](https://fonts.google.com/icons), Apache 2.0
