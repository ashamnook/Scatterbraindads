# Dad Sidekick — PRD v1.1

1 December 2026 · Status: agreed for build

_v1.1: home screen simplified to to-dos, due times, clashes and one big record button._

## 1. Summary
A calm, Android-first sidekick for first-time dads in the UK. Both parents capture things by voice into one shared list. It reads his Google Calendar, sends a Sunday rundown of the week, and otherwise stays quiet except for one pre-deadline alert. It tracks baby supplies (with a one-tap restock link to Amazon or Ocado) and his own habits, so nothing quietly runs out.

## 2. User and problem
- **Primary user:** a first-time dad in London or the wider UK with a baby aged 0–12 months. He works full time and wants to be a dependable partner and dad without dropping work, gym or physio.
- **Secondary user:** his partner, who adds to the same shared list.
- **Problem:** things slip because he's tired, overloaded with notifications, and requests are scattered across work Outlook, Google Calendar, texts and things said in passing. He often remembers at the last minute, when it's too late to act. Examples: running out of nappies, a physio appointment that can no longer be cancelled, the car not charged, skipped showers or workouts.
- **What it isn't:** another noisy to-do app. **Fewer interruptions is a core goal.**

## 3. Main user journey
**Home screen: dead simple.** Very few options up front. It shows only:
- **What to do:** open items from the shared list and calendar, with a tick to clear each one.
- **By when:** the due time or deadline for each item.
- **Whether it clashes:** a clear warning (icon and text, not colour alone) when an item overlaps something in his calendar, e.g. "Clashes with Team call, 2:30–3:30pm".
- **A big record button** at the bottom, in thumb reach.

Everything else (Sunday rundown, full list, supplies, habits, settings) sits behind a single menu.

1. **Setup (under 3 minutes):** connect Google Calendar, invite his partner, set two or three supply cycles (nappies, wipes, formula), each optionally linked to a saved product in Amazon or Ocado, and two or three habits with targets (e.g. gym 3x a week, physio exercises 5x a week).
2. **Capture, during the week:** a one-tap home screen widget records a voice note. It's transcribed and becomes an item, picking up a date if one is spoken ("physio Thursday 3pm"). His partner adds items the same way, and both see everything.
3. **Prompted capture:** when something looks like it has a deadline (a new calendar event, or a spoken "by Friday"), it asks for a cancellation or reminder date.
4. **Sunday rundown:** one summary covering the week's events, items with deadlines, supplies due to run out, and a habit check-in against targets. Each item has a done/snooze button, and the rundown can be read aloud.
5. **Pre-deadline alert:** at most one a day, only for items with a real deadline, sent in time to act.
6. **Restock:** when a supply is due, a Restock button opens the saved product in the Amazon or Ocado app, or adds it to the shared shopping list. He confirms and pays in the shop's app, then taps "bought" to reset the cycle.

## 4. Smallest useful release (v1)
- Minimal home screen: what to do, by when, clash warnings, one big record button; everything else behind one menu
- Clash check of each item against Google Calendar
- Android app with a voice capture widget, speech to text, and a basic date extractor
- Shared two-person household list
- Read-only Google Calendar access
- Sunday rundown (in-app screen plus one notification), with done/snooze buttons and read-aloud
- Pre-deadline alerts, capped at one a day
- Supply cycles set manually, with a Restock button that deep-links to a saved Amazon or Ocado product or the shared shopping list
- Habit tracking against targets he sets, ticked off from the rundown
- Accessibility basics (section 6)

## 5. Left out of v1
- iPhone (planned later)
- Outlook or work calendar, and email integration
- Wake word, always-listening mode, or Google Assistant integration
- Automatic detection of slipping (phone sensors, location, screen time)
- Automatic or in-app ordering; Ocado integration beyond links; anything that stores shop logins or payment details
- Feed or sleep tracking, AI chat
- Gamification or streaks that create guilt
- Support for more than two caregivers per household

## 6. Accessibility
- **One-handed use by default:** primary actions in thumb reach, tap targets of at least 48dp, no gestures that need two hands.
- **Voice in, audio out:** capture by voice; the rundown and alerts can be read aloud.
- **Accents and languages:** good recognition across UK regional accents, plus selected languages spoken in the UK (candidates: Urdu, Punjabi, Bengali, Polish, Arabic; final list still to be decided).
- **Readable when tired:** works with system font scaling, high contrast and TalkBack, with plain, short wording.
- **Quiet by design:** respects Do Not Disturb; no alerts at night except deadlines he has opted into.

## 7. Assumptions we can't prove yet
1. Dads will actually use voice capture at the moment a thing comes up.
2. A home screen showing only to-dos, due times and clashes is enough day to day, with the rest found through the menu when needed.
3. His partner will add things, and it won't feel like a chore list handed to him.
4. A Sunday rundown plus at most one alert a day catches most of what gets dropped.
5. Supply cycles set by hand are accurate enough to be useful.
6. Google Calendar covers enough of his life without work Outlook.
7. **Both parents are on Android.** Sharing depends on this; an iPhone partner is locked out until iPhone support or a web fallback exists.
8. Speech recognition is good enough across UK accents and the chosen languages.
9. Dads will pay, or it can be funded another way (business model still to be decided).
10. The examples so far are imagined scenarios, not from dads whose babies are already here.
11. Opening the product in the shop's app is enough; dads won't need true one-tap ordering to keep using it.

## 8. Privacy
Voice recordings, family routines and health habits like physio are personal data under UK GDPR. Delete audio once transcribed, store data in the UK or EU, keep the shared list visible only to the two of them, and make it easy to delete the whole account. Never store shop logins or payment details.

## 9. How we'll measure success
- **Before building:** 5–8 interviews with UK dads whose babies are 0–12 months old, ideally with partners, to check assumptions 1–5, 10 and 11.
- **Pilot:** about 10 Android households for 4 weeks.
- **Success signals:**
  - Households still opening the Sunday rundown in week 4 (starting target: 60%)
  - Items captured per household per week, and the share added by the partner
  - Share of items with a deadline marked done before the deadline
  - Share of supply alerts that lead to a restock tap
  - Things dropped each week, self-reported at the start and at week 4 (aim: down)
  - Notification load: average alerts a day stays at or under 1
  - Qualitative: does he feel calmer, and does it feel nagging to him or to his partner?
- **Accessibility test:** complete each core task one-handed while holding a weighted object; speech recognition test across several accents and languages.

## 10. Open questions
- Should the rundown come on Sunday morning or evening, and can it be changed?
- How to handle a partner on an iPhone before iPhone support exists (see assumption 7)?
- Which languages go in v1?
- Name and tone: a supportive teammate or a productivity tool?
- Business model, including affiliate income from restock links.
- Whether to pursue an Amazon or Ocado partnership for real ordering later.
- With the home screen this minimal, where does the deadline prompt (step 3) appear: straight after a recording, or not at all?

---
Prototype: https://claude.ai/artifact/VXkruKJ6gHxLQNbXB5mUtW
