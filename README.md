# gymbro

A home calisthenics tracker built for one setup:

- **Doorway pull-up bar** (sticks out a little; no room to get over it, so no muscle-ups)
- **Gymnastic rings** (hung from the doorway bar)
- **Low parallettes**
- **Mat**
- **Skipping rope** (cardio)
- **Free wall space** (handstands)

Not available: a bench, or anything to hook your feet under.
It's a **phone-only** app.

It logs workouts, runs goal-based programs, and helps you learn calisthenics skills
step by step, from your first tuck to the full skill.

## Features
- **Today:** your next workout filled in at your level, focus skills, this week's progress
- **Workout logger:** reps or hold time per set, a rest timer that starts on its own, a 3-2-1 hold timer, last session's numbers as hints, swap to an easier or harder variation, screen stays on
- **Your workouts:** build your own (e.g. Push A, Pull A, Legs A…). Each line either follows your level on a progression, is a fixed exercise, or is one of your focus skills, with your own sets, rep or hold range and rest. Workouts rotate in the order you set. Gymbro suggests the next step on a progression once you hit the top of the range two workouts in a row. Any past workout can be saved as one of yours
- **Home screen widget:** during a workout it shows the current exercise and set; adjust the number with − / + and tap Log. Otherwise it shows what's up next, the days you trained this week and your streak, with a Start button. Long-press your home screen → Widgets → Gymbro to add it
- **Skills:** 13 skill trees (handstand, HSPU, L-sit → V-sit, crow → elbow lever, front lever, back lever, planche, one-arm pull-up, one-arm push-up, pistol, bridge, jump rope, ring support) with a goal for every step. Star two focus skills and they show up in your workouts
- **Library:** over 220 exercises, all doable with your gear, with how-to cues and your history
- **Progress:** workouts per week, week streak, push/pull balance, personal bests, full history
- **Interval timer:** jump rope rounds, Tabata, EMOM; save a run as a workout
- Starting-level test, backup export/import (⋮ menu on Today). Everything stays on the phone

## Install on your phone
Every push to `main` builds an APK with GitHub Actions.
1. On your phone, open the repository on GitHub → **Releases** → the newest **Gymbro build N**.
2. Download `gymbro-N.apk` and open it. Allow installing from your browser if Android asks.
3. A newer build installs over the old one and keeps your data.

The signing key (`app/gymbro.keystore`) is in the repository so every build can update the previous one.
Because this repository is public, anyone could sign an app with that key. Only install Gymbro APKs from this
repository's Releases page, or make the repository private.

## Build it yourself
Needs JDK 17+ and the Android SDK (platform 35). Then:

```bash
./gradlew testDebugUnitTest assembleRelease
```

The APK is at `app/build/outputs/apk/release/app-release.apk`.

## Code
| Path | What's in it |
|---|---|
| `app/src/main/java/app/gymbro/Catalog.kt` | Exercises and progression chains |
| `app/src/main/java/app/gymbro/Skills.kt` | Skill trees and their goals |
| `app/src/main/java/app/gymbro/Programs.kt` | Your workouts (data model) |
| `app/src/main/java/app/gymbro/widget/` | Home screen widget |
| `app/src/main/java/app/gymbro/Model.kt` | Saved data, progression rules, stats |
| `app/src/main/java/app/gymbro/ui/` | Jetpack Compose screens |

## Planning docs

| Doc | What's in it |
|---|---|
| [docs/PLAN.md](docs/PLAN.md) | Product scope, features, tech stack, data model, roadmap |
| [docs/EXERCISES.md](docs/EXERCISES.md) | The full exercise library for this equipment, grouped by movement pattern |
| [docs/SKILLS.md](docs/SKILLS.md) | Skill trees with every progression step and its unlock criteria |
| [docs/PROGRAMS.md](docs/PROGRAMS.md) | Workout plans for each goal: foundation, strength, hypertrophy, skills, conditioning, endurance, mobility |

