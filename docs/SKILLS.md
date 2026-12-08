# Skill Trees

Each skill is a chain of **nodes**. A node unlocks when you meet its **criteria**
with clean form (straight arms where required, no banana back, controlled entry
and exit). Criteria are defaults and can be edited in the app.

**Default criteria conventions**
- Static holds: **3 sets × target seconds**, logged in one session.
- Dynamic moves: **3 sets × target reps**.
- "Clean" is a checkbox you tick yourself when testing. Only clean attempts count
  toward unlocks.
- After an unlock, the app schedules a **re-test in 8 weeks** to confirm you kept it.

**Skill tiers** (used for the Skills screen layout)
- 🟢 **Foundation:** reachable within 1–3 months of consistent training.
- 🟡 **Intermediate:** 3–12 months.
- 🔴 **Advanced:** 1–3+ years.
- ⚫ **Elite:** long-term goals; shown but de-emphasised.

```
                ┌──────────── Foundation ─────────────┐
 Support hold ─ L-sit ─ Crow ─ Wall handstand ─ 10 pull-ups ─ 20 push-ups ─ Pistol ─ Rope
      │          │        │          │              │              │                   │
   Ring dips   V-sit  Elbow lever  Freestanding HS  Front lever   One-arm push-up   Double-unders
      │                  │          │              │
  RTO support         Planche     HSPU       Back lever · One-arm pull-up
```

---

## 🟢 Handstand `skill.handstand`
**Equipment:** mat, wall, parallettes (later nodes).
**Prerequisites:** pike push-up 3×8, hollow hold 3×30s, wrist prep routine.

| # | Node | Criteria | Key drills |
|---|---|---|---|
| 1 | Wall plank (feet on wall, body at 45°) | 3×30s | Hollow hold, wrist prep |
| 2 | Chest-to-wall handstand | 3×30s | Shoulder shrug in handstand |
| 3 | Chest-to-wall, toe pulls / shoulder taps | 3×5 taps/side | Finger-pressure balance |
| 4 | Back-to-wall heel pulls (balance off wall) | 3×5s off wall | Kick-up practice |
| 5 | Kick-up to handstand + bail (cartwheel out) | 10 controlled kick-ups | **Learn the bail first** |
| 6 | Freestanding handstand | 3×10s | |
| 7 | Freestanding handstand | 3×30s | Line drills, pancake/pike stretch |
| 8 | Parallette handstand | 3×20s | |
| 9 | Tuck press / straddle press to handstand | 3×1 | Compression line, pancake |

Kick up away from furniture, and make sure you have room to cartwheel out to
either side before attempting node 5.

## 🟡 Handstand Push-up `skill.hspu`
**Prerequisites:** chest-to-wall handstand (node 2), pike push-up 3×10.

| # | Node | Criteria |
|---|---|---|
| 1 | Wall pike push-up (feet on wall, L-shape) | 3×10 |
| 2 | Wall HSPU negative (5s) | 3×5 |
| 3 | Wall HSPU, partial range (to a stacked pad) | 3×5 |
| 4 | Wall HSPU, full range (head to mat) | 3×5 |
| 5 | Deficit wall HSPU (on parallettes) | 3×5 |
| 6 | Freestanding HSPU | 3×3 |
| 7 | Freestanding deficit HSPU on parallettes | 3×3 |

---

## 🟢 L-sit → V-sit `skill.lsit`
**Equipment:** parallettes, mat, rings.

| # | Node | Criteria | Key drills |
|---|---|---|---|
| 1 | Parallette support hold | 3×30s | Shoulder depression |
| 2 | Foot-supported L-sit | 3×20s | |
| 3 | Tuck L-sit | 3×15s | Compression lifts |
| 4 | One-leg L-sit (alternate) | 3×10s/side | Pike stretch |
| 5 | L-sit | 3×10s | |
| 6 | L-sit | 3×30s | |
| 7 | Ring L-sit | 3×15s | Ring support hold |
| 8 | V-sit (45°) | 3×5s | Active pike compression |
| 9 | V-sit (feet near face) | 3×5s | |
| 10 | ⚫ Manna progression | — | Long-term goal, shown only |

## 🟢 Crow → Elbow Lever `skill.crow`
**Equipment:** mat, parallettes. A good first balance skill and a planche-lean primer.

| # | Node | Criteria |
|---|---|---|
| 1 | Frog stand (knees on elbows) | 3×20s |
| 2 | Crow pose (knees on triceps, arms straighter) | 3×20s |
| 3 | Elbow lever, one-leg tucked | 3×10s |
| 4 | Elbow lever (parallettes) | 3×15s |
| 5 | Elbow lever, one hand | 3×5s/side |

---

## 🚫 Muscle-ups (bar and rings): not available
A doorway bar has no room above it, and rings hung from it don't give enough
headroom for the transition. The app hides both muscle-up trees. The strength
behind them is still trained: chest-to-bar pull-ups, explosive ring pull-ups,
false-grip work and deep ring dips are in the exercise library. If you mount a
free-standing bar or hang the rings from a beam later, turning on `bar_clearance`
brings back:
- **Bar:** chest-to-bar → explosive pull-up → kipping swing → straight-bar dip →
  negative → kipping MU → strict MU (3×1 → 3×5)
- **Rings:** false-grip hang → false-grip pull-up → transition drill → deep dip →
  negative → ring MU (3×1 → 3×5)

---

## 🟡 Front Lever `skill.front-lever`
**Equipment:** bar or rings. The doorway works: your body extends through it.
**Prerequisites:** 8 pull-ups, hollow hold 3×30s.
**Rule of thumb:** progress at **3×10–15s** for a static node and train
**front lever rows** at the node below the one you're holding.

| # | Node | Criteria | Key drills |
|---|---|---|---|
| 1 | Hanging scap pull / active hang | 3×10 | |
| 2 | Tuck front lever | 3×15s | Tuck FL rows, hollow body |
| 3 | Advanced tuck (back flat, hips at 90°) | 3×15s | Adv tuck rows, FL raises |
| 4 | One-leg front lever (alternating) | 3×10s/side | Negatives from inverted hang |
| 5 | Straddle front lever | 3×10s | Pancake mobility |
| 6 | Half-lay (knees bent, hips open) | 3×8s | |
| 7 | Full front lever | 3×5s | |
| 8 | Full front lever | 3×15s | |
| 9 | ⚫ Front lever pull-ups | — | |

## 🟡 Back Lever `skill.back-lever`
**Equipment:** rings. Your legs need to pass through the doorway, so rings
(hanging lower than the bar) work better than the bar itself.
**Prerequisites:** skin the cat 3×3, German hang 3×20s. Train shoulder extension
mobility; biceps tendons need a gradual build-up.

| # | Node | Criteria |
|---|---|---|
| 1 | Skin the cat (controlled) | 3×5 |
| 2 | German hang | 3×30s |
| 3 | Tuck back lever | 3×15s |
| 4 | Advanced tuck back lever | 3×15s |
| 5 | One-leg back lever | 3×10s/side |
| 6 | Straddle back lever | 3×10s |
| 7 | Half-lay back lever | 3×10s |
| 8 | Full back lever | 3×10s |

## 🔴 Planche `skill.planche`
**Equipment:** parallettes (strongly recommended: easier on the wrists), mat, rings later.
**Prerequisites:** 30 push-ups, 10 dips, crow 3×20s, wrist conditioning.
**Straight arms always.** Bent-arm "planches" don't count toward unlocks.

| # | Node | Criteria | Key drills |
|---|---|---|---|
| 1 | Planche lean (shoulders ahead of hands) | 3×30s | Pseudo-planche push-ups |
| 2 | Frog stand → tuck planche attempts | 3×10s frog | |
| 3 | Tuck planche | 3×10s | Planche leans with max lean |
| 4 | Advanced tuck planche (flat back) | 3×10s | Tuck planche push-ups |
| 5 | One-leg / half-straddle planche | 3×8s | |
| 6 | Straddle planche | 3×8s | Pancake mobility |
| 7 | Full planche | 3×5s | |
| 8 | ⚫ Planche push-ups / ring planche | — | |

---

## 🔴 One-arm Pull-up `skill.oapu`
**Prerequisites:** 15 pull-ups, archer pull-up 3×5/side, one-arm hang 3×20s/side.

| # | Node | Criteria |
|---|---|---|
| 1 | One-arm active hang | 3×15s/side |
| 2 | Archer pull-up | 3×5/side |
| 3 | Typewriter pull-up | 3×3/side |
| 4 | Assisted OAP (ring in other hand, at chest height) | 3×3/side |
| 5 | Assisted OAP (ring at waist height) | 3×3/side |
| 6 | One-arm flexed hang (top) | 3×10s/side |
| 7 | One-arm negative (5s) | 3×3/side |
| 8 | One-arm chin-up | 1/side |
| 9 | One-arm chin-up | 3×3/side |

## 🟡 One-arm Push-up `skill.oapush`
**Prerequisites:** 25 push-ups, archer push-up 3×8/side.

| # | Node | Criteria |
|---|---|---|
| 1 | Incline OA push-up (ring high) | 3×8/side |
| 2 | Incline OA push-up (ring low) | 3×8/side |
| 3 | One-arm negative | 3×5/side |
| 4 | One-arm push-up (wide stance) | 3×5/side |
| 5 | One-arm push-up (feet together) | 3×5/side |

---

## 🟢 Pistol Squat `skill.pistol`
| # | Node | Criteria |
|---|---|---|
| 1 | Deep squat hold | 3×60s |
| 2 | Cossack squat | 3×8/side |
| 3 | Ring-assisted pistol | 3×8/side |
| 4 | Pistol to stacked parallettes | 3×5/side |
| 5 | Pistol squat | 3×5/side |
| 6 | Pistol squat | 3×10/side |
| 7 | Shrimp squat | 3×5/side |

## 🟢 Bridge `skill.bridge`
| # | Node | Criteria |
|---|---|---|
| 1 | Glute bridge hold | 3×30s |
| 2 | Table-top (reverse tabletop) | 3×30s |
| 3 | Head bridge (supported) | 3×15s |
| 4 | Full bridge (wheel), bent arms → straight | 3×15s |
| 5 | Full bridge, straight arms and legs | 3×30s |
| 6 | Wall walk down to bridge | 3×3 |

## 🟢 Jump Rope `skill.rope`
**Equipment:** skipping rope.

| # | Node | Criteria |
|---|---|---|
| 1 | Basic bounce | 3×60s, no misses |
| 2 | Alternate-foot step | 3×60s |
| 3 | Continuous skipping | 10 min non-stop |
| 4 | Criss-cross | 3×10 |
| 5 | Double-under | 10 singles in a row |
| 6 | Double-unders | 30 unbroken |
| 7 | Double-unders | 100 unbroken |
| 8 | ⚫ Triple-under | 5 unbroken |

## 🟡 Ring Support Line `skill.ring-support`
Foundation for ring strength (and, far down the line, the iron cross).

| # | Node | Criteria |
|---|---|---|
| 1 | Ring support hold (rings in) | 3×30s |
| 2 | RTO support hold (rings turned out 45°+) | 3×30s |
| 3 | Ring dip | 3×10 |
| 4 | RTO ring dip | 3×8 |
| 5 | Ring L-sit | 3×15s |
| 6 | ⚫ Iron cross progressions | — |

---

## 🚫 Not available with your setup (hidden)

| Skill | Needs | Nodes (if you get the gear) |
|---|---|---|
| **Muscle-up (bar/rings)** | room above the bar (`bar_clearance`) | see above |
| **Dragon flag** `skill.dragonflag` | something to grip behind your head | tuck dragon flag hold → negative → one-leg → straddle → full (3×5) |
| **Nordic curl** `skill.nordic` | anchor for heels | partial negatives → full negatives (5s) → hip-hinge assisted → full nordic |
| **Human flag** `skill.flag` | vertical pole / wall bars | Listed as a ⚫ hidden goal |

## Suggested starting focus

Pick **two focus skills** at a time: one **push/balance** skill and one **pull**
skill. Examples:
- Beginner: **L-sit** + **Crow**, then **Handstand** + **Front lever (tuck)**
- Intermediate: **Handstand** + **Front lever**, or **Planche** + **One-arm push-up**
- Any time, alongside both: **Jump rope** (it's cardio, so it doesn't compete with strength skills)
