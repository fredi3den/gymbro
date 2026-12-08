# gymbro: Product & Technical Plan

## 1. Vision

A home calisthenics tracker that knows **your equipment** (doorway pull-up bar,
rings, low parallettes, mat, skipping rope, a free wall) and **your level**. It answers three questions every time you train:

1. **What should I do today?** It picks a program day and fills it with the right
   variation for your level.
2. **How did it go?** Logging is fast: reps, hold time, RPE and rest timers, with one
   thumb mid-set.
3. **Am I getting better?** It tracks PRs, progression levels and skill-tree unlocks,
   and charts volume over time.

### Design principles
- **Progressions, not exercises.** Calisthenics gets harder by changing leverage,
  not by adding plates. A program slot says *"Horizontal Pull, 3×8–12"*. The app fills
  in your current step (for example *Ring Row, feet elevated*) and promotes you when
  you meet the criteria.
- **Offline-first and private.** All data stays on the device. You export a backup
  yourself.
- **Mid-workout UX.** Large tap targets, the rest timer starts automatically,
  last session's numbers show as a ghost, and the screen stays awake.
- **Equipment-aware.** Exercises are tagged with the equipment they need. If you
  don't have something (a wall, a bench, an anchor), the app hides or substitutes
  those exercises.

## 2. Users & scope

- **Primary user:** you. Single user, single device, Android app installed on your phone.
- **Phone only.** Layouts are designed for a portrait phone screen (one column,
  bottom tab bar, thumb-reachable controls). No desktop or tablet layout is planned.
- **Out of scope for v1:** accounts, cloud sync, social features, nutrition, video
  analysis.
- **Later, maybe:** optional sync (e.g. Supabase), Apple Health / Google Fit export,
  recording your own form videos per attempt.

## 3. Feature set

### 3.1 Exercise library
- About 150 exercises (see [EXERCISES.md](EXERCISES.md)), grouped by **movement
  pattern**: horizontal push, vertical push, vertical pull, horizontal pull, core,
  legs, mobility/prehab.
- Each exercise has: name, pattern, primary/secondary muscles, equipment, difficulty
  (1–10), metric type (`reps`, `time`, `reps_per_side`, `time_per_side`), cues,
  common mistakes, and links to the **easier** and **harder** steps.
- Filters: pattern, equipment, muscle, difficulty, "can do now" (≤ current level + 1).
- Favourites and custom exercises (user-created, same schema).

### 3.2 Workout logger
- Start from a program day, a template, or empty (freestyle).
- Per set: reps or seconds, optional RPE (6–10), L/R split for unilateral moves,
  a "failed / partial" flag, and a note.
- **Ghost values:** the last session's numbers for the same exercise appear as
  placeholders. One tap repeats them.
- **Rest timer:** starts automatically after a set is logged. Defaults per block,
  with vibration and sound at 10s and at 0.
- **Hold timer** for isometrics: a 3-2-1 voice countdown, then it counts up, and
  you tap to stop. The time is logged automatically.
- Supersets and circuits (blocks with `rounds` instead of `sets`).
- Swap an exercise mid-session (easier/harder variation, one tap).
- Session summary: duration, total reps, total hold time, PRs hit, progressions earned.

### 3.3 Programs (see [PROGRAMS.md](PROGRAMS.md))
- Built-in programs for each goal: **Foundation, Strength, Hypertrophy, Skill
  Focus, Conditioning/Fat-loss, Endurance (pull-up/push-up numbers), Mobility.**
- A program is made of: weeks → days → blocks → slots. A slot references a
  **progression chain** (or one fixed exercise) plus a prescription (sets ×
  rep range or hold range, rest, tempo, RPE target).
- Scheduling: pick training days per week. The app suggests the next day in order
  and does not lock it to a weekday, so a skipped Monday doesn't break the week.
- Deload weeks (built in every 4–6 weeks, or triggered by stalls).
- Program editor: duplicate a built-in program and tweak it.

### 3.4 Auto-progression engine
**Double progression** is the default rule for each slot:
1. Work inside the rep range (e.g. 3×5–8).
2. When **every** working set reaches the top of the range at RPE ≤ 9, in
   **2 consecutive sessions**, suggest the next harder variation.
3. On the next step, start at the bottom of the range.
4. If performance drops below the bottom of the range for 2 sessions, suggest
   regressing.

For holds, the same rule applies with seconds (e.g. 3×10–20s). Suggestions are
always shown and confirmed by you, never applied silently. Every rule is a
data-driven object, so programs can override it.

### 3.5 Skill trees (see [SKILLS.md](SKILLS.md))
- Visual tree per skill: Handstand, Handstand Push-up, Planche, Front Lever,
  Back Lever, L-sit → V-sit, One-arm Pull-up, One-arm Push-up, Pistol Squat,
  Elbow Lever / Crow, Bridge, Ring Support line, Jump Rope.
- Not possible with this setup, so hidden: Muscle-up (bar and rings; no clearance
  above a doorway bar), Dragon Flag and Nordic Curl (no anchor), Human Flag (no pole).
- Each node has: **unlock criteria** (e.g. *3×15s clean tuck front lever*),
  prerequisites (a node can depend on nodes in other trees, e.g. Front lever
  needs 8 strict pull-ups + a 30s hollow hold), cues, common mistakes, and recommended
  drills.
- Node states: 🔒 locked → 🟡 in progress → ✅ achieved (with date, plus a
  re-test reminder after 8 weeks).
- **Skill test mode:** log attempts (best hold, clean/not clean). Hitting the
  criteria unlocks the next node, with a small celebration.
- **Skill practice block:** any program can include "Skill practice (10–15 min)".
  It pulls your 1–2 **focus skills** at their current node.

### 3.6 Progress & analytics
- PR board: max reps, longest hold, and highest progression level per chain.
- Charts: per exercise (best set, volume), weekly volume per movement pattern,
  hold-time trends, session frequency.
- Calendar heatmap and streaks (with a "rest days count" option, so streaks don't
  push overtraining).
- **Balance check:** push vs pull volume ratio, with a warning if it drifts past
  1.5:1.
- Body metrics (optional): bodyweight, measurements, progress photos (stored
  locally).

### 3.7 Utilities
- Interval timers: EMOM, AMRAP, Tabata, custom work/rest. Also a **jump rope
  timer** (rounds of work/rest with a beep, and optional skip counting by tapping
  or by an estimated rate).
- Warm-up generator: wrist + shoulder + scapula prep, adapted to the day's patterns.
- Equipment profile: toggle what you have. Your defaults: ✅ doorway bar, rings,
  parallettes, mat, wall, jump rope · ❌ free-standing bar, bench, foot anchor,
  band, weight vest. Exercises needing missing gear are hidden, so the profile
  still works if you buy something later.
- Settings: units, default rest, sounds, theme, keep screen awake.
- Backup: export/import JSON, plus CSV export of the log.

## 4. Tech stack

Built the same way as budgit: a native Android app.

| Concern | Choice | Why |
|---|---|---|
| App type | **Native Android** (Kotlin, min SDK 26, target 35) | Runs on your phone, no app store needed |
| UI | **Jetpack Compose** + Material 3, Nunito font | Same look and feel as budgit |
| State | `AndroidViewModel` + `StateFlow` | Simple, no extra libraries |
| Storage | One JSON file (`kotlinx.serialization`, `AtomicFile`) in app storage | Offline, easy backup/restore |
| Content | Exercises, chains, skills and programs as Kotlin data in the app | Versioned with the code, checked by unit tests |
| Tests | JUnit: content consistency + progression rules | Runs in CI before every build |
| Build & release | GitHub Actions builds a signed APK on every push to `main` and publishes it as a release | Download and install from your phone |

User data references content by stable string IDs (e.g. `pull.pullup`).

## 5. Data model

The first sketch below was written for a web app. The real model is in
`app/src/main/java/app/gymbro/Model.kt` and follows the same ideas.

```ts
type Pattern = 'h_push' | 'v_push' | 'v_pull' | 'h_pull' | 'core' | 'legs' | 'mobility';
type Equipment = 'bar' | 'bar_clearance' | 'rings' | 'parallettes' | 'mat' | 'floor'
               | 'wall' | 'rope' | 'bench' | 'anchor' | 'band' | 'vest';
// 'bar' = any pull-up bar (yours is a doorway bar).
// 'bar_clearance' = room above/around the bar (muscle-ups, straight-bar dips, kipping).
// Your profile: bar, rings, parallettes, mat, floor, wall, rope.
type Metric = 'reps' | 'time' | 'reps_per_side' | 'time_per_side';

interface Exercise {
  id: string;                 // 'push.pushup.archer'
  name: string;
  pattern: Pattern;
  muscles: { primary: string[]; secondary: string[] };
  equipment: Equipment[];     // all required
  difficulty: number;         // 1–10
  metric: Metric;
  chainId?: string;           // progression chain it belongs to
  chainOrder?: number;
  cues: string[];
  mistakes: string[];
  mediaUrl?: string;          // later: illustration / gif
  isCustom?: boolean;
}

interface ProgressionChain {   // ordered list of exercises for one pattern
  id: string;                 // 'chain.h_pull'
  name: string;
  steps: string[];            // exercise ids, easiest → hardest
}

interface SkillNode {
  id: string;                 // 'skill.front-lever.adv-tuck'
  skillId: string;            // 'skill.front-lever'
  exerciseId: string;
  order: number;
  prerequisites: string[];    // node ids, may cross skills
  criteria: { metric: 'reps' | 'time'; sets: number; target: number; clean: boolean };
  drills: string[];           // exercise ids for accessory work
}

interface Program {
  id: string; name: string; goal: Goal; level: 'beginner' | 'intermediate' | 'advanced';
  daysPerWeek: number; weeks: number; deloadEvery?: number;
  days: ProgramDay[];
}
interface ProgramDay { id: string; name: string; blocks: Block[] }
interface Block {
  type: 'warmup' | 'skill' | 'strength' | 'superset' | 'circuit' | 'emom' | 'amrap' | 'cooldown';
  rounds?: number; durationMin?: number; restSec: number;
  slots: Slot[];
}
interface Slot {
  chainId?: string; exerciseId?: string;  // one of the two
  focusSkill?: boolean;                   // pull from the user's focus skill
  sets: number; range: [number, number];  // reps or seconds
  rpe?: number; tempo?: string;           // '3-1-1-0'
}

// ----- user data (saved on the phone) -----
interface Session { id; startedAt; endedAt?; programId?; dayId?; notes?; bodyweight? }
interface SetLog {
  id; sessionId; exerciseId; blockIndex; setIndex;
  reps?: number; seconds?: number; side?: 'L' | 'R';
  rpe?: number; failed?: boolean; note?: string; loggedAt;
}
interface ChainLevel  { chainId; currentExerciseId; since }
interface SkillProgress { nodeId; state: 'locked' | 'in_progress' | 'achieved'; achievedAt?; bestValue? }
interface UserSettings { equipment: Equipment[]; focusSkills: string[]; activeProgramId?; units; ... }
interface BodyMetric { date; weightKg?; waistCm?; photoBlobId? }
```

PRs, volume and streaks are **derived** from `SetLog` (computed and cached), not
stored, so they can't drift out of sync.

## 6. Screens

1. **Today**: next program day, focus skills, streak, a "Start" button.
2. **Active workout**: block list, the current set card (ghost values, +/- steppers,
   hold timer), rest timer overlay, swap/skip.
3. **Library**: search and filter, then exercise detail (cues, mistakes, easier/harder,
   your history).
4. **Skills**: grid of skill trees → tree view → node detail (criteria, drills,
   attempts, "Test now").
5. **Programs**: browse by goal → program detail → activate; editor.
6. **Progress**: PRs, charts, calendar, balance check, body metrics.
7. **Settings**: equipment profile, timers, backup/restore.

Bottom tab bar: **Today · Skills · Library · Progress · More**.

## 7. Project structure

```
gymbro/
├─ app/src/main/java/app/gymbro/
│  ├─ Catalog.kt        # exercises + progression chains
│  ├─ Skills.kt         # skill trees
│  ├─ Programs.kt       # programs + quick sessions
│  ├─ Model.kt          # saved data, progression rules, stats (pure Kotlin)
│  ├─ Repository.kt     # JSON file storage + backup
│  ├─ GymViewModel.kt
│  └─ ui/               # Compose screens: Today, Workout, Plan, Skills, Library, Progress, Timer
├─ app/src/test/        # unit tests
├─ docs/
└─ .github/workflows/   # build + release APK
```

## 8. Roadmap

| Milestone | Scope | Status |
|---|---|---|
| **v1** | Library, chains, skills, programs, workout logger with rest/hold timers, auto-progression, skill tests, progress, interval timer, level test, backup | ✅ Built |
| **Next** | Custom exercises, program editor, warm-up generator, body metrics, exercise illustrations, re-test reminders for skills | Planned |

## 9. Decisions & open questions

**Decided**
- **Bar:** doorway bar that sticks out a little. No muscle-ups, straight-bar dips,
  kipping or side-to-side leg swings (windshield wipers would hit the frame).
  Front lever, rows, hangs and skin the cat work, because the body moves through
  the doorway, not sideways.
- **Wall:** yes. Wall handstand, wall HSPU, wall sit and tibialis raises are enabled.
- **Foot anchor:** no. Nordic curls and dragon flags are hidden. Hamstrings are
  trained with ring curls and single-leg hip thrusts instead.
- **Skipping rope:** yes. Added as a cardio chain (see EXERCISES §7) and used in
  warm-ups and conditioning.
- **Platform:** phone only, native Android app built like budgit.

- **Current level:** a quick test (max push-ups, pull-ups, dips, hollow hold,
  squats) places you on each chain. Every level can be fine-tuned in the Plan tab.
