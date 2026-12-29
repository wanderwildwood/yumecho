# Privacy

Last updated 29 December 2026.

Dream Log records you in bed, turns what you say into words, and keeps both on the phone. It
never sends any of it anywhere unless you ask. There are two exceptions, both yours to make.
"Keep dreams in Memo" hands the words, not the recordings, to Memo on the same phone, which
keeps and syncs them as it does your other notes. "Nextcloud", under Settings, sends the words,
not the recordings, to your own Nextcloud server, and only after you sign in to it and turn
sending on.

The app goes online for two things only, and only if you ask: to download the listening model
for a language other than English (a download; nothing goes up), and to send the words of your
dreams to the Nextcloud you signed in to. With English and Nextcloud left off (the defaults) the
app never opens a connection at all.

That is the whole policy. The rest of this page is the evidence for it, because a privacy
policy that cannot be checked is just a promise.

## What it asks for

`app/src/main/AndroidManifest.xml` declares:

```
android.permission.RECORD_AUDIO
android.permission.INTERNET
android.permission.FOREGROUND_SERVICE
android.permission.VIBRATE
android.permission.WAKE_LOCK
```

The microphone is the only one that touches anything of yours. It is used only while a
recording is running: from the press of a volume key to the next press, or to twenty seconds of
quiet, or to five minutes at the longest. Armed and waiting, the app is listening for the
volume key, not to the room.

The speech recognition is whisper.cpp, running on the phone's own processor. It is not a
service. The English model is packed inside the app.

`INTERNET` is there for the other languages, since Dream Log 0.1.5, and, since 0.1.18, for the
Nextcloud sending described below. Choosing a language in the
settings downloads Whisper's multilingual model, about 60 MB, from Hugging Face, at an address
pinned to one fixed version of the file (`hearing/Speech.kt`). It is a plain download: the
request carries nothing of yours, and the app keeps the file only if its SHA-256 matches the one
written in the app. The download is `hearing/Speech.kt`, using `HttpURLConnection`; the Nextcloud
code is the `cloud/` folder, using OkHttp. Those are the only two places that touch the network.
Choosing English again deletes the file.

## What is stored, and where

Two files per dream, in the app's own private storage:

```
files/dreams/20260926-031204.wav   the recording
files/dreams/20260926-031204.txt   what the phone heard in it
```

The file name is when the recording began. A recording still being made, or a backup being
read back in, sits in a working file or folder beside them until it is done.

Beside the dreams, in the app's private preferences: if the setting below is on, a list of which
dreams have been handed to Memo and under what name; if Nextcloud sending is used, the sign-in
described further down and a record of which dreams were sent there and under what name; the
chosen language, with its downloaded model in `files/speech`; how many times each recording still
waiting for its words has been tried; the dark mode choice; and, for the DuraSpeed hint, your
word that Dream Log is allowed there and when DuraSpeed last stopped it. No account, no log of
when the app was armed.

Deleting a dream deletes both files. Uninstalling the app deletes all of them.

`android:allowBackup="false"` is set, so none of it goes to a cloud backup.

**Save a backup** (Settings) writes every dream, its recording and its words, to one zip file you choose through the phone's own file picker, and only when you ask. **Restore from a backup** reads such a file the same way, checks all of it first, and only then adds the dreams that are not on the phone yet.

## Saving the words to a file

"Save the words to a file", at the foot of the log, writes every dream's words into one text
file, in a place you choose with the phone's own save screen: Downloads, say, so you can copy it
to a computer. It holds what was heard and when, but not the recordings. Once saved, that file
is outside the app, and deleting a dream or uninstalling the app does not delete it. The app
writes it only when you press the row, and it needs no permission to do it, because you pick
the place yourself.

## Keeping dreams in Memo

"Keep dreams in Memo" is off until you turn it on. On, each dream's words,
with its night, time and length, are handed to Memo, another app of mine on the same phone, as
a note in its `Dreams` folder. The recordings are not. From there they are Memo's to keep: if
Memo syncs to a Nextcloud or a folder, the words go there too, and deleting a dream in Dream
Log deletes its note. Turning the setting off leaves the notes already made where they are.

Dream Log hands them over through Memo's own provider on the phone, not over a network, and
Memo accepts them only from the released Dream Log; Dream Log, for its part, sends nothing until
the app answering is Memo itself, known by its package name and signing certificate.

## What the app can see of other apps

None of these is a permission. The manifest's `<queries>` lets the app see, on the phone:

- **Memo** (`com.wanderwildwood.oboegaki`), for "Keep dreams in Memo" above.
- **Home** (`com.wanderwildwood.iori`), whose dark mode switch the app follows when Home is
  installed: it reads that one on/off answer from Home's provider. If you choose "Use the
  phone's Nextcloud account", it also asks Home which Nextcloud account it is signed in to, and
  for that account's app password when it sends (see Your own Nextcloud). Nothing else.
- **Files (Cabinet)** (`com.wanderwildwood.tana`), which, when installed, answers "save a file"
  and "open a file" for backup, restore and export with its own screens.
- **Browsers**, so a web address (the About's links) opens in a real browser.
- **DuraSpeed** (`com.mediatek.duraspeed`), the Kompakt's background manager, only to know
  whether it is there; the app also reads DuraSpeed's own on/off switch from the phone's system
  settings, to word the hint in Settings. Neither is sent anywhere.
- **Apps that act on selected text**, such as the Dictionary, so the menu over a dream's words
  can offer them.

## Sending the words to your Nextcloud

Off until you open Settings > Nextcloud, sign in, and turn on "Send dreams to Nextcloud".
Signing in alone sends nothing.

- **What goes:** each dream's words with its night, time and length, as a Markdown file named
  for when the recording began (`Dream Log/2026-10-05 0712.md`, the folder is yours to rename).
  Never a recording. Nothing else is sent: no device id, no log of when the app was armed.
- **Where:** only the server address you typed, over https. A plain `http://` address is
  refused, and Android blocks unencrypted traffic for this app as a whole. Nothing goes to the
  app's maker or anyone else.
- **Signing in:** Nextcloud's own login page in the browser (Login Flow v2). Your Nextcloud
  password is never typed into the app; Nextcloud hands the phone an app password of its own,
  which you can revoke in Nextcloud's security settings. A phone with no browser can be given
  an app password by hand.
- **Or Home's account:** if Home (the launcher) is signed in to Nextcloud and lists this app,
  "Use the phone's Nextcloud account" uses that account instead. Only Home itself is asked: the
  app first checks that the answering app is Home by its package name and the certificate it is
  signed with (`cloud/HomeAccount.kt`). The app keeps only which account it chose and nothing of
  the password, which it asks Home for again on each start, before each send and when Home says
  it changed, and holds in memory only. When Home signs out, or is removed, this app is signed
  out too and sends nothing.
- **Kept on the phone:** the server, login name and app password, in the app's private
  preferences, with the password sealed (AES-GCM) by a key in the Android Keystore that cannot
  be exported and is not backed up (`cloud/Secrets.kt`). If that key is lost the app behaves as
  signed out. `android:allowBackup="false"` keeps all of it out of cloud backups.
- **Kept on the server:** the files are ordinary text, readable by anyone who can open that
  Nextcloud account, and as protected as the rest of that account is. They are not encrypted by
  the app, so that a notes app, a text editor or a new phone can read them.
- **Deleting:** with sending on, deleting a dream deletes its copy on the server. Turning
  sending off, or signing out, leaves the copies already there. Signing out also deletes the
  app password on the server, when it is one this app made for itself. With "Use the phone's
  Nextcloud account" the password is Home's: "Stop using it" lets the account go here, deletes
  nothing on the server and leaves Home signed in; and choosing Home's account deletes the app
  password this app had made for itself before.
- **Calls:** `PROPFIND`, `MKCOL`, `PUT` and `DELETE` on `remote.php/dav/files/<you>/<folder>/`,
  and Login Flow v2's `index.php/login/v2` and `ocs/v2.php/core/apppassword`.

## Reading the app's own stops

On a Kompakt, Settings can show a hint about DuraSpeed, the phone's background manager. To tell
whether the system has stopped the app since you said it was switched on, the app reads its own
exit history from Android (`ActivityManager`). That stays on the phone and is never sent.

## Links in About

"Feed the llamas" in About opens a donation page (square.link) in your browser, only when you
press it. The app sends nothing there and learns nothing about whether you went; if you give,
the payment is handled on that page by Square.

## No analytics, ads or crash reporting

No analytics, no advertising, no crash reporting. The only outside service is the Hugging Face
model download above; Nextcloud is your own server. The dependencies are AndroidX, OkHttp (for the Nextcloud calls) and Jetpack
Compose, Mudita's [MMD](https://github.com/mudita/MMD) design system, and whisper.cpp, which
is compiled into the app from source in this repository.

## Verifying this yourself

You do not have to take any of it on trust:

- The source is at <https://github.com/wanderwildwood/yumecho> and each release is tagged.
- `grep uses-permission app/src/main/AndroidManifest.xml` returns the lines above.
- Any APK can be checked with `aapt dump permissions` or by opening it as a zip. It will also
  list `com.wanderwildwood.yumecho.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which AndroidX
  adds to every app that listens for a system broadcast. It is the app's own, and no other app
  can hold it.

<!-- shared-about privacy section -->
## Who we are

Dream Log is made by wander wildwood, an independent developer: one person, not a company. wander wildwood is the data controller for anything the app itself handles, and that is very little. What you put in Dream Log stays on your phone. The only things that go out are the requests described above: the download of a speech model from Hugging Face, which carries nothing of yours, and, only if you turn on Nextcloud sending, the words of your dreams sent to your own Nextcloud server. Nothing is sent to the developer, so the developer holds no data about you.

## How to contact us

Write to email@wanderthe.dev about your data, this policy or anything else. The same address is in the app, under About.

## Your rights

If you are in the EU, the EEA or the UK, the GDPR gives you the right to:

- see the personal data held about you (access)
- have it corrected (rectification) or deleted (erasure)
- limit how it is used (restriction)
- object to its use (objection)
- get a copy to take elsewhere (portability)
- withdraw your consent at any time, where something rests on it
- complain to a data protection supervisory authority, for example the one where you live

Similar laws elsewhere, such as the CCPA in California, give you the right to know, delete and correct, and to opt out of the sale or sharing of your data. Nothing from Dream Log is sold or shared.

Since Dream Log keeps what it stores only on your phone, you can exercise most of these rights yourself: delete a dream in the app (with Nextcloud sending on, its copy on your server goes too), save every dream to one file with Save a backup, clear the app's data in Android's settings, or uninstall the app, which deletes all of it. For anything you cannot do yourself, write to the address above.

Dream Log connects to Hugging Face, only to download a speech model. Hugging Face is separate from this app and from its developer, and what it receives (an ordinary download request: your address on the internet and the time) is covered by its own privacy policy, <https://huggingface.co/privacy>; ask Hugging Face about what it holds.
If you point Dream Log at a server of your own, what that server keeps is yours to manage.
<!-- /shared-about privacy section -->

<!-- shared-about legal section -->
## Legal basis (EU / EEA and UK)

The app gives the developer no personal data, so the developer needs no legal basis for it under the GDPR. What the app does on this phone, it does for you and for your own use. When it contacts a service or a server, it does so to provide a feature you use (Article 6(1)(b) GDPR).
<!-- /shared-about legal section -->

## Changes

If this ever stops being true, this file changes in the same commit as the code that changed
it, and the release notes will say so plainly.
