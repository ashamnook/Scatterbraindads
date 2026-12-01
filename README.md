# Scatterbraindads
A little helper tool for new dads who are always context switching and sometimes end up forgetting the things  they need to do or be mindful of about their babies.

**Parentoo** (formerly Dad Sidekick).

- Tap-through prototype of version 2 (planner and doer views, mood avatars; sample names): https://ashamnook.github.io/Scatterbraindads/ (source in `docs/index.html`, served by GitHub Pages from `main` › `/docs`)
- Product requirements: [PRD version 2](docs/PRD-v2.md) (current) and [PRD v1.1](docs/PRD.md)
- The Android code below is still the base version (single user). Version 2 features are next.

## Base version (0.1)

The first, smallest build from PRD v1.1. It runs on one Pixel and does four things:

1. **Voice capture.** Tap Record (in the app or on the home-screen widget), say what needs doing, e.g. "physio Thursday 3pm". Google's speech recogniser turns it into text; the app never records or keeps audio.
2. **Date pick-up.** Understands phrases like *tomorrow, tonight, Friday, next Thursday, by Friday, the 23rd, 15/12, 5th of January, this weekend, in 3 days, in 2 hours, 3pm, 2:30 p.m., 14:15, at 7, noon, tomorrow morning*. Anything it doesn't understand stays in the text; tap the item to fix it.
3. **Home screen.** What to do, by when, a tick to clear each item (with Undo), and one big Record button. Overdue items show a warning icon and the word "Overdue", not colour alone.
4. **One deadline alert a day at most.** Sent up to 24 hours before something is due, never between 9pm and 7am, never twice for the same item. If you add something close to its deadline, the alert comes halfway between adding it and the deadline, so you aren't pinged about what you said a minute ago.

Not in this build (coming one at a time, as agreed): sharing with your wife, calendar clash warning, Sunday rundown, read-aloud, supplies and Restock, habits.

## Install on your Pixel

1. Install **Android Studio** (free) on your computer: https://developer.android.com/studio
2. Unzip this folder. In Android Studio choose **File > Open** and pick the `DadSidekick` folder. Let it finish "Gradle sync" (first time takes a few minutes; accept any SDK download prompts).
3. On the Pixel, turn on developer mode: **Settings > About phone**, tap **Build number** seven times. Then **Settings > System > Developer options > USB debugging** on.
4. Plug the phone in, tap **Allow** on the phone, pick it in Android Studio's device menu and press the green **Run** button.
5. Allow notifications when the app asks.
6. Add the widget: long-press the home screen > **Widgets** > **Parentoo** > drag **Record** onto the screen.

To run the automated checks for the date reader, alert rules and labels: in Android Studio, right-click `app/src/test` > **Run 'Tests in app'** (or `./gradlew test`).

## What to try in the first few days

- Say a mix: "physio Thursday 3pm", "nappies by Friday", "call mum at 7", "charge the car tonight", "take the bins out". Are the titles and times right?
- Tick something off, then Undo. Tap an item and change its time.
- Use the widget from the home screen when something actually comes up during the day.
- Alert check: say "test alert in 2 hours". The alert should arrive in roughly one to two hours (not if that lands after 9pm).

Worth noting as you go: did you actually reach for it when something came up? What got misheard or mis-dated?

## Known limits

- Alerts are checked about once an hour, and Android's battery saving can delay them a little.
- English (UK) only. "3.30" with no am/pm isn't understood yet; fix it by tapping the item.
- The list lives only on this phone until the sharing step.

## Code map

- `parse/DateReader.kt`: turns spoken text into a title and due time (tests in `app/src/test`).
- `alerts/AlertPlanner.kt`: the one-a-day alert rules (tested); `AlertWorker.kt` runs them hourly.
- `data/Storage.kt`: on-phone storage behind an `ItemRepository` interface, so sharing can swap in a cloud version without touching the screens.
- `ui/HomeScreen.kt`: the home screen and edit dialog.
- `capture/`, `widget/`: the voice capture screen and home-screen widget.
