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

- **Primary user:** you. Single user, single device, PWA installed on your phone.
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

| Concern | Choice | Why |
|---|---|---|
| App type | **PWA** (installable, offline) | One codebase, runs on your phone, no app store |
| Framework | **React 19 + TypeScript + Vite** | Mature, fast dev loop |
| Styling | **Tailwind CSS** + headless UI primitives (Radix) | Quick, consistent, accessible |
| State | **Zustand** for UI/session state | Small, no boilerplate |
| Storage | **IndexedDB via Dexie.js** (+ `dexie-react-hooks` live queries) | Offline, handles thousands of set logs easily |
| Routing | **React Router** (or TanStack Router) | Standard |
| Charts | **Recharts** | Simple, sufficient |
| Skill tree | Custom SVG layout (tree is small); React Flow only if it grows | No heavy dependency |
| Offline | **vite-plugin-pwa** (Workbox) | Service worker + manifest |
| Validation | **Zod** schemas for seed data, import files, and DB migrations | Catches broken seed data at build time |
| Tests | **Vitest** (progression engine, schemas), **Playwright** (logger flows) | |
| Hosting | **GitHub Pages** via GitHub Actions | Free, the repo is already on GitHub |

Seed content (exercises, chains, skills, programs) lives as **typed TS/JSON files
in the repo** (`src/data/`). It is versioned with the app and validated by Zod in CI.
User data lives in IndexedDB and references seed data by stable string IDs
(e.g. `pull.ring-row.feet-elevated`).

## 5. Data model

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

// ----- user data (IndexedDB) -----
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
├─ src/
│  ├─ data/              # seed content (exercises, chains, skills, programs) + zod schemas
│  ├─ db/                # Dexie schema, migrations, repositories
│  ├─ engine/            # progression rules, PR/volume derivation, program scheduler (pure TS, unit tested)
│  ├─ features/
│  │  ├─ today/  workout/  library/  skills/  programs/  progress/  settings/
│  ├─ components/        # shared UI (Stepper, Timer, SetCard, Chart wrappers)
│  ├─ hooks/  lib/  styles/
│  └─ main.tsx
├─ tests/e2e/            # Playwright
├─ docs/
└─ .github/workflows/    # CI (typecheck, lint, test, validate data) + Pages deploy
```

## 8. Roadmap

| Milestone | Scope | Done when |
|---|---|---|
| **M0: Scaffold** | Vite + React + TS + Tailwind + PWA + Dexie, CI, Pages deploy | Empty app installs on your phone |
| **M1: Content** | Zod schemas; seed all exercises, chains, skills, programs from these docs | `npm run validate-data` passes, Library screen browsable |
| **M2: Logger** | Freestyle workout, set logging, rest/hold timers, ghost values, session summary | You can log a real workout end to end, offline |
| **M3: Programs** | Program activation, next-day scheduler, slot → chain resolution, auto-progression suggestions | Foundation program runs for 2 weeks without manual edits |
| **M4: Skills** | Skill tree UI, test mode, unlock logic, focus skills feeding skill blocks | Unlocking a node changes the next skill block |
| **M5: Progress** | PRs, charts, heatmap, balance check, body metrics | Charts show real data from M2–M4 |
| **M6: Polish** | Interval timers, warm-up generator, backup/restore, custom exercises, program editor, illustrations | Daily driver |

Suggested order inside M1: write the **engine and schemas first**, with tests on
progression rules. Most of the bugs in a tracker like this end up in "what's my
next exercise" logic.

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
- **Platform:** phone only.

**Open**
- **Current level:** a quick onboarding test (max push-ups, max pull-ups, max
  dips, hollow hold, squat, 1-min rope skips) to place you on each chain
  automatically. Proposed for M3.
