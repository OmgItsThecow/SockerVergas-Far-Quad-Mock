# SockerVerg@s Far Quad Mock

A perfectly original parody kingdom. Definitely not about anyone else.

Open the app and you are greeted by the castle ring patio of Duloc-ish,
where a banner drops in bearing His Tininess's decree:

> "Many of your code done here will be trivial when I relaunch it in the
> future, but improved."
>
> — Lord Far-Quad, definitely not anyone else

Tap anywhere for another decree.

## Build

Native Android, Kotlin, single custom-drawn `View` — no Compose, no
dependencies beyond the Android SDK.

```bash
./gradlew assembleDebug
```

(Or open the project in Android Studio and hit Run.)

## Disclaimer

Lord Far-Quad is an original parody character. Any resemblance to
short-statured fictional lords or social-network founders is purely
coincidental and, frankly, legally convenient.

## Royal decrees

Tap to cycle. Highlights include:

> "Many of you will starve to death... But it's a sacrifice I'm willing to make."
>
> — Lord Far Quad, stamping **SACRIFICE ACCEPTED** over his fading peasants

## Welcome song

On launch the app plays the kingdom's welcome song — an original track
by the author, shipped base64-encoded in
`app/src/main/assets/welcome_song.b64` and decoded on first play.
Long-pressing the patio replays it.
