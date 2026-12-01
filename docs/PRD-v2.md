# Parentoo — PRD version 2

1 December 2026 · Live version: [Parentoo — PRD version 2](https://claude.ai/artifact/BXaEUgGfy83dx4RYMrspwN) (this public copy uses sample names: Sam plans, Alex does, baby Rowan)

## What changed from v1.1

Version 2 turns a solo to-do app into a two-person loop: Sam feeds tasks and know-how in, and the sidekick turns them into well-timed, gentle nudges for Alex.

- **Two views, not one.** Sam's View is the dashboard where things go in. Alex's View (Your View) is the calm list where things get done.
- **Sharing is the heart of version 2**, not a later step. Both phones are Pixels, so iPhone is out of scope entirely.
- **Urgency drives the reminders.** Sam sets Whenever, Soon or Urgent, and the sidekick plans the nudges from that.
- **Two-way questions.** Alex can ask "Which brand?" or "How many?" and Sam answers in one tap.
- **New:** a Need to know list, mood avatars for Alex, Sam and Rowan, four categories, and a light, playful, gender-neutral look.
- **Carried over from v1.1:** voice capture, the date reader, the one-tap widget, quiet hours and the one-alert-a-day spirit for Alex.

## Summary

Parentoo is an Android app for new parents: one partner (Sam) holds the mental load and drops tasks and details in by voice or text; the other (Alex) gets them as calm, well-timed nudges with everything he needs to act, and a single tap tells Sam it's done. The sidekick in the middle reads Alex's calendar, groups small jobs, rewrites terse notes into friendly prompts, and escalates only as far as Sam's urgency allows. Three mood avatars (Alex, Sam and baby Rowan) make the state of the household visible at a glance and nudge toward the next useful action, Duolingo-style.

## Users and problem

| User | Who | What they need |
| --- | --- | --- |
| **Sam** (the planner) | The parent who knows exactly what needs doing | Get things out of her head fast, trust they'll be handled, and stop chasing |
| **Alex** (the doer) | The parent who wants to help but context-switches all day | A short, clear list, the details to act without asking, and no nagging |
| **Rowan** (the baby, 0–12 months) | The reason for most of the list | Fed, changed, sleeping, seen by the health visitor on time |

**The problem:** Sam carries the household's to-do list in her head and in scattered messages. Alex misses things because requests arrive mid-meeting, lack the detail he needs ("which nappies?"), or come too late to act. Both end up frustrated: she feels like a nag, he feels like he's failing.

**What it isn't:** a chore chart or a way to monitor a partner. The tone is teammates, never manager and employee. The roles are not tied to gender: any couple can use either view.

## Sam's View (the dashboard)

Sam's View is where things go in and where she sees they're handled. Top to bottom:

1. **Heading and mood avatars**: "Sam's View", then a swipeable row for Alex, Sam (shown as "You") and Rowan.
2. **At a glance**: three counters: with Alex, done, questions.
3. **Alex's asking**: his open questions, each with one-tap replies (e.g. "The usual one", "Two packs"). She can also type or speak a reply.
4. **With Alex**: everything she's sent that isn't done, showing its urgency, due date, category and what the sidekick has planned ("Nudged at 9:10am · again 2h before").
5. **Done**: what Alex has finished, so she can let it go.
6. **Need to know**: standing details the sidekick attaches to his nudges: nappy brand and size, unscented water wipes, formula, the health visitor's number.
7. **Add for Alex**: a big button. She speaks or types the task, picks an urgency, and sees in plain words what the sidekick will do with it before it goes.

**What she doesn't see:** Alex's snoozes, or his own private items (e.g. "Book Sam a massage"). She sees what's with him, what's done and his questions.

## The sidekick (urgency, nudges, questions)

The sidekick turns what Sam sets into reminders for Alex, so she never has to chase.

| Urgency (Sam sets) | What the sidekick does for Alex |
| --- | --- |
| **Whenever** | Adds it to his Sunday rundown. No pings. |
| **Soon** | One nudge, timed for a free gap in his calendar. |
| **Urgent** | A nudge now (outside quiet hours), then one more before the deadline if it isn't done. |

**How it words things:** Sam can type "NAPPIES!!"; Alex gets "Nappies (Pampers, size 3) are running low. Restock from Ocado?" Details from Need to know are added automatically.

**How it times things:** it reads Alex's Google Calendar so nudges land between meetings, groups small jobs ("On your way home: nappies, card for your mum"), and never nudges between 9pm and 7am unless Sam marked it urgent and he's opted in.

**The question loop:**

1. Sam adds "Nappies", urgent, due today.
2. Alex gets a nudge with the size and brand.
3. He taps "How many?". Sam sees "Alex's asking" and taps "Two packs".
4. Alex's item now shows "Sam says: Two packs".
5. He ticks it. It moves to Done on both phones and the nudges stop.

**What Sam hears back:** a notification when something's done ("One less thing for you to hold") or when Alex has a question. The only other time she hears from Parentoo:

**When an urgent item misses its deadline:** Parentoo prompts Sam straight away, e.g. "Nappies wasn't done by today. Want to move the deadline, take it yourself, or nudge Alex again?" Each option is one tap. Alex gets one last calm nudge only if she picks it.

## Alex's View (Your View)

Alex's View is short, calm and one-handed: today's things, the details to act, and one tap to finish. Top to bottom:

1. **Heading and mood avatars**: "Your View", then Alex ("You"), Sam and Rowan.
2. **Progress**: e.g. "1 of 7 done · 6 to go", with a bar. "All done. Legend." when clear.
3. **Filters**: All, Rowan, Sam, Me, Others.
4. **The list**: each item shows its title, category, due time or overdue warning, and for Sam's items "From Sam · urgent · Pampers, size 3" or her latest answer ("Sam says: Two packs").
5. **Item details**: the Need to know detail, the question thread as chat bubbles, quick "Ask Sam" questions (Which brand? How many? By when exactly? Can it wait?), and Mark done.
6. **Done**: everything he's ticked off, with Undo, and "Sam's been told" on her items.
7. **Record**: a big button and a one-tap home-screen widget for his own items, with dates picked up from speech ("physio Thursday 3pm").

Ticking an item off shows "Nice one!" with Undo, and tells Sam straight away.

## Mood avatars

Three Tamagotchi-style avatars sit under each heading and react to what's still open, like Duolingo's owl: they make the household's state visible and nudge toward the next useful action. Swipe through Alex, Sam and Rowan.

| Avatar | Moods | What sets the mood |
| --- | --- | --- |
| **Sam** | Worried, Tired, Happy | Worried: anything urgent or overdue is still with Alex. Tired: two or more things waiting, none urgent. Happy: little or nothing left with him. |
| **Alex** | Overwhelmed, Irritable, Happy | Overwhelmed: five or more things open. Irritable: three or four open, or something overdue. Happy: two or fewer and nothing overdue. |
| **Rowan** | Hungry, Cranky, Sleepy, Happy | Hungry: a feeding task is open. Cranky: nappies, wipes, or anything overdue. Sleepy: a nap or bedtime task. Happy: nothing open for him. Priority when several apply: hungry, cranky, sleepy. |

**Each card has:** a drawn face that changes with the mood (e.g. tears when cranky, a "z z" when sleepy, a gentle hop when happy), a speech bubble ("Feed me!", "Running on empty", "Smashing it"), and one action button.

**Actions:** in Alex's View the button goes straight to the fix ("Help Rowan: Nappies", "Do the next one: …"). In Sam's View it's "Ask Alex to help" or "Give Alex a nudge".

**Tone:** moods nudge, never shame. Movement is small and stops for anyone with reduced motion turned on.

## Categories, colours and visual style

The look is light, playful and pastel, with colours tied to roles rather than gender so any couple can use it.

| Category | Shown as | Colour | Icon |
| --- | --- | --- | --- |
| Baby | Rowan | Sunshine yellow | Pram |
| Partner | Sam (in Alex's View), "you" (in Sam's View) | Lavender | Heart |
| Me | Me (Alex's View), Alex (Sam's View) | Sky blue | Person |
| Others | Others | Mint | Group |

- **Urgency colours:** Whenever is soft stone, Soon is amber, Urgent is soft coral. None reuses a category colour.
- **Views:** Sam's side is lavender, Alex's side is teal, Rowan is yellow.
- **Type:** Fredoka (rounded) for headings, Nunito for everything else (in the prototype; the app uses the phone's standard font until the next build).
- **Layout:** white cards with soft shadows on warm cream, generous spacing, a pastel bubble icon on every task.
- **Readability:** every pastel carries a darker text colour; tags and warnings use words and icons, never colour alone.
- **Logo:** two grown-ups and a baby, in teal, lavender and sunshine, on cream. Used for the app icon, Android's launch screen, and a one-second branded screen ("You think it, Parentoo handles it.") each time the app starts.

## Version 2 scope

Version 2 is two linked Android phones running both views; everything else waits.

**In version 2:**

- Shared list between two Google accounts, linked by an invite (Firebase, data stored in the EU)
- Sam's View: add by voice or text, urgency, With Alex, Done, Need to know, replies to questions
- Alex's View: list, filters, item details, Ask Sam, Done with Undo, Record button and widget
- The sidekick: urgency-based nudges, Need to know details in nudges, quiet hours 9pm to 7am
- **Sunday rundown** for Alex: one notification and screen each Sunday with the week ahead, every "Whenever" item, anything overdue, and done/snooze on each line. Sam sees a short "this week" summary of what's planned.
- Google Calendar (read-only) for Alex, so nudges land in free gaps
- Mood avatars for Alex, Sam and Rowan
- Four categories with the colour and icon scheme above
- Already built in the base version: voice capture, the UK date reader, the widget, the alert rules

**Left out of version 2:**

- iPhone or a web version (both phones are Pixels)
- Supplies with Restock links, and habit tracking
- Read-aloud
- Languages other than UK English
- Alex passing tasks to Sam (he can ask questions, not assign)
- More than two adults per household

## Build status

The Android app (version 0.2) now runs the version 2 design on one phone; sharing between two phones is the next step.

| Area | Status |
| --- | --- |
| First launch | Asks for the planner's, doer's and baby's names; kept on the phone only |
| View switch | "View as Sam / Alex" at the top, so the whole loop can be tested on one phone |
| Sam's View | Built: add by voice or text, urgency, category, With Alex, Done, questions, missed-deadline choices, editable Need to know |
| Alex's View | Built: progress, filters, task details with Ask, tick with Undo, Done, Record, type instead of speak, home-screen widget |
| Nudges | Built: Whenever none, Soon once, Urgent now and 2 hours before; 3 a day; quiet 9pm to 7am; planner prompted on a missed urgent deadline |
| Mood avatars | Built, with the moods in this PRD; still when the phone's animations are off |
| Logo and splash | Built: Parentoo logo as the app icon, launch screen, and a one-second branded screen with the tagline |
| Accessibility | Review done and fixes made (see Accessibility below); to be checked with TalkBack and Accessibility Scanner |
| Product page | Built: [ashamnook.github.io/Scatterbraindads](https://ashamnook.github.io/Scatterbraindads/) explains the problem, how it works, features, moods, values and status, with prototype screenshots; sample names only |
| Prototype | Tap-through version at [/prototype/](https://ashamnook.github.io/Scatterbraindads/prototype/), linked from the product page, with sample names |

**Next:**

1. Sharing between two Pixels (Firebase, data in the EU), replacing the one-phone view switch.
2. Sunday rundown screen.
3. Calendar-aware nudge timing (read-only Google Calendar).
4. Rounded fonts in the app (the prototype uses Fredoka and Nunito; the app uses the phone's standard font for now).

## Accessibility and privacy

**Accessibility:**

- One-handed by default: main buttons in thumb reach, every tap target at least 48dp.
- Voice in for both partners, and typing always available as well (including for Alex next to Record).
- Works with system font scaling, TalkBack and high contrast; plain, short wording. Big buttons grow with large text instead of clipping.
- Colour is never the only signal: categories, urgency and overdue all carry words and icons. Text contrast is at least 4.5:1; control outlines and tick circles at least 3:1.
- TalkBack: each task reads in full (title, due, overdue, category, the planner's answer); titles are headings; sheets announce themselves and keep focus inside; choices act as radio buttons or tabs, actions as plain buttons; each mood card reads as one sentence.
- Avatar movement stops when the phone's animations are off.
- Quiet by design: respects Do Not Disturb and quiet hours; undo is offered after ticking or adding.

**Privacy:**

- Voice is turned into text by Android's speech recogniser; the app never stores audio.
- The shared list is visible only to the two linked accounts. Data is stored in the EU under UK GDPR.
- Sam doesn't see Alex's snoozes or private items; he sees only what she sends.
- Need to know entries may include phone numbers; they stay inside the household.
- Names are entered on first launch and stay on the phone; none are built into the code. This public copy and the web prototype use sample names (Sam, Alex, Rowan).
- One-tap delete of the whole household account. No shop logins or payment details are ever stored.

## Assumptions, success measures and open questions

**Assumptions we can't prove yet:**

1. The planner will add tasks if adding takes under 10 seconds.
2. The doer responds better to timed, detailed nudges than to messages.
3. Hiding snoozes keeps it supportive, and the planner still feels informed.
4. One-tap questions and answers cut the back-and-forth.
5. Mood avatars motivate without causing guilt or tension.
6. Three urgency levels are enough to plan reminders well.
7. Google Calendar alone shows enough of the doer's day.

**How we'll measure success** (pilot: about 10 couples, both on Android, 4 weeks):

- Share of urgent items done before their deadline
- Average time from "added" to "done", by urgency
- Questions per item, and how quickly they're answered
- Nudges per day for the doer stays at 3 or fewer
- Planner check-in: "I trust it's handled" (1–5), at the start and week 4
- Both partners say it feels supportive, not nagging

**Open questions:**

- [ ] Should the planner be able to see snoozes if both partners opt in?
- [ ] Should the doer be able to pass tasks back to the planner in a later version?
- [x] Decided: when an urgent item misses its deadline, Parentoo prompts the planner.
- [ ] Should avatar moods ever appear on the home-screen widget, as Duolingo does?
- [x] Name: the app is now called Parentoo (was Dad Sidekick), so it works for any couple.
- [ ] Business model, including affiliate income from restock links later.
