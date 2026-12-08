# Yogi Akshar

*Akshar (अक्षर) = letter.* A small, offline app for children learning the Nepali alphabet:
see the letter, hear it, draw it with a finger, then play "find the letter".
Big colourful tiles, no accounts, no ads, and **no permissions at all**.

## What it does

- **स्वर** – the 13 vowels, **व्यञ्जन** – the 36 consonants, **अंक** – the numbers ० to १०.
- Tap a tile to open the letter: how it is said (`ka`), and a word that uses it
  (कलम · kalam · pen).
- **Draw over the letter** – the letter is shown large and pale, and the child traces it with a finger.
  *Wipe* clears the drawing.
- **Hear** – the phone's own reading voice says the letter and the word (Nepali voice if the phone
  has one, otherwise Hindi).
- **खेल (game)** – "Find this letter": four big tiles, tap the right one. A star for every letter
  found on the first try. Wrong answers just fade out; nothing is lost.
- *Back* / *Next* walk through the letters in order.

## What it does not do

- It does not check whether the drawing is right; tracing is free practice.
- No recorded human voice: speech depends on the phone's text-to-speech. If the phone has no
  Nepali or Hindi voice the app says so and everything else still works
  (add one in Settings → Text-to-speech).
- No matras / barakhari, no English alphabet, no accounts or progress per child.

## Install

Download `YogiAkshar.apk` from the [latest release](../../releases/latest), or use Yogi Store.
Every build is signed with the same key, so a new version installs over the old one.

## Build

GitHub Actions builds a release APK on every push (`.github/workflows/build.yml`) and publishes it
as release `v<run number>`. Kotlin, views built in code, minSdk 21, target 34, shrunk with R8.

`make_icons.py` redraws the launcher icon (needs Pillow and a Devanagari font).
