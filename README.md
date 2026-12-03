# papa's ziplineria

project 3, deliverable 5: final build and presentation

manage two zipline lines. inspect riders, remove items, check passes, and accept or reject each rider. the priority line goes first. both lines use linked fifo queues with constant-time enqueue, dequeue, peek, and size.

## compile and run

use a jdk from java 8 through 17. the game has no external dependencies.

```sh
javac -d bin src/ziplineGame/*.java
java -cp bin ziplineGame.Main
java -cp bin ziplineGame.Main --difficulty easy
java -cp bin ziplineGame.Main --difficulty hard
java -cp bin ziplineGame.Main --demo
```

in eclipse, import the repo as an existing project and run `ziplineGame.Main` as a java application. put optional launch flags in the program arguments field. `--demo` and `--difficulty` can appear in either order. unknown, incomplete, or repeated options print usage and exit.

| difficulty | riders per day | correct decision | incorrect decision |
| --- | --- | --- | --- |
| easy | 6 | +5 | -5 |
| normal, default | 10 | +5 | -10 |
| hard | 15 | +5 | -15 |

all modes keep the same height, item, ban, pass, and priority-order rules. the demo always has six preloaded riders; difficulty still controls its mistake penalty.

## play a day

| choices | action |
| --- | --- |
| 1, 2, 3 | inspect the selected rider's name, height, or items |
| 4 | remove carried items |
| 5 | read the ban list |
| 6 | verify the selected priority pass |
| 7, 8 | select the front priority or regular rider |
| 9, 10 | accept or reject the selected rider |
| 11 | add an arrival while the day has room |
| 12 | exit early |

select a rider before inspecting or deciding. priority riders need a real, verified pass. all riders must be at least 48 inches tall, carry no items, and stay off the ban list. serving a regular rider while priority riders wait loses points for either acceptance or rejection.

the normal game starts with one arrival. use choice 11 for the remaining arrivals. preloaded demo riders already count toward the limit. an empty line before the limit does not end the day. after the limit is reached, finish both lines to see the day summary: riders served, correct and incorrect decisions, accuracy, and final rating. exiting early or reaching the end of input reports partial progress instead of claiming completion.

## tests

**91 tests pass on jdk 17 with the course `student.TestCase` library and junit 4.10.** all ten test classes run. use the compatible course jars together; a newer junit jar can reject the course library's static timeout rule before tests start.

in eclipse, import the course `CS2-Support` project into the same workspace, then run the entire `test` package as junit tests. `.classpath` already references that support project.

windows powershell, from the repo root:

```powershell
./scripts/test.ps1 -Support 'C:/path/to/CS2-Support' -Jdk 'C:/path/to/jdk-17'
```

macos/linux:

```sh
CS2_SUPPORT="/path/to/CS2-Support" ./scripts/test.sh
```

both scripts need `student.jar` and compatible junit dependencies in the support folder. `JAVA_HOME` can supply the jdk path. they compile into a temporary folder, run the full suite, return failure for a compile/test error, and clean up the output. dependencies and compiled classes stay out of git.

| test file | coverage |
| --- | --- |
| `QueueTest.java`, `PriorityQueueTest.java` | fifo order, null inputs, draining/reuse, and size after successful or rejected operations |
| `RiderTest.java`, `PlayerTest.java` | rider validation, pass state, carried items, and finite ratings |
| `GameControllerTest.java` | height boundary, bans, selection, scoring once, startup, invalid input, and dependency checks |
| `PriorityControllerTest.java` | real/fake/missing passes, priority-first penalties, returning visits, and verification |
| `DifficultyControllerTest.java` | penalties in every mode, invalid settings, and hard-mode queue-order penalties |
| `DayControllerTest.java` | all three day limits, preloaded riders, final arrival, final rider, partial days, stats, and duplicate actions |
| `MainGameTest.java` | input recovery, inspection, decisions, arrival feedback, partial summaries, and shared input ownership |
| `MainTest.java` | startup, launch flags, difficulty integration, and the full six-rider demo with a checked final score |

## design and final changes

`Main` assembles the models, settings, controller, and console view. `MainGame` reads commands and displays results. `GameController` owns selection, eligibility, scoring, arrivals, and day completion. `Queue` and `PriorityQueue` store riders; `Rider` holds visit data; `Player` holds the rating. immutable `GameSettings` holds day length and mistake penalties.

the d4 change feature is the separate priority line and pass checks. the final build adds difficulty selection, finite days, queue counts, and a summary. these follow the remaining-work plan in the d4 readme. the controller calculates every result; the view does not keep its own score, rider list, or completion counter.

one design tradeoff remains: the two linked queues share similar code. keeping their existing public types made this update smaller, but a shared queue interface would reduce duplication in a future version. arrivals remain manual. a timer, rush periods, and a graphical view are outside the final build.

## demo

run `--demo` for fixed riders in this order:

| line | riders | checks |
| --- | --- | --- |
| priority | avery, blake, casey | real pass at 48 inches, fake pass, missing pass |
| regular | drew, ellis, frankie | eligible rider, removable phone, height of 47 inches |

use the [presentation guide](docs/presentation.md) for the timed demo and system diagram. the automated full-demo test intentionally serves drew out of order, then handles the other five riders correctly: **6 served, 5 correct, 1 incorrect, 83.3% accuracy, final rating 20.0** on normal difficulty.

## contribution table

one row per class and test file. earlier contributions are retained. final-build additions are listed explicitly.

| file | contributors | work |
| --- | --- | --- |
| `GameController.java` | vihaan, edward, vincent | vihaan: original controller; edward: priority integration; vincent: d4 validation, scoring and visit fixes; d5 difficulty penalties, arrival limits, completion, and decision stats |
| `MainGame.java` | vincent, edward | initial console and controller connection; edward: priority menu; vincent: input fixes, d5 progress/summary display, arrival-limit feedback, and shared-input fix |
| `Player.java` | edward, vincent | edward: rating model; vincent: finite-rating validation |
| `Rider.java` | hooriah, vincent, edward | hooriah and vincent: original model/integration; edward: passes; vincent: identity and item validation |
| `Queue.java` | hooriah, vincent | original linked fifo and integration; vincent: d5 constant-time size tracking |
| `PriorityQueue.java` | vincent, edward | priority-line implementation; vincent: d5 constant-time size tracking |
| `Main.java` | edward, vincent | edward: entry point; vincent: fixed demo, launch validation, and d5 difficulty options |
| `GameSettings.java` | vincent | d5 immutable difficulty presets, penalties, and fixed-scenario day limits |
| `GameControllerTest.java` | vihaan, edward, vincent | original controller tests and priority revisions; vincent: d4 validation, startup, selection, and duplicate-scoring regressions |
| `PriorityControllerTest.java` | vincent | model-only pass, queue-order, safety, startup, and returning-visit tests |
| `MainGameTest.java` | vincent, edward | input regressions and priority updates; vincent: d4 action coverage and d5 arrival-limit, summary, and input-ownership tests |
| `MainTest.java` | vincent | startup and demo tests; d5 difficulty flags, malformed options, and complete-demo score checks |
| `PlayerTest.java` | edward, vincent | edward: original rating tests; vincent: invalid numeric ratings |
| `RiderTest.java` | vincent, edward | rider tests and priority additions; vincent: identity, blank-item, and missing-pass cases |
| `QueueTest.java` | edward, vincent | edward: original tests; vincent: fifo/reuse regressions and d5 size tracking |
| `PriorityQueueTest.java` | hooriah, vihaan, vincent | earlier priority tests; vincent: fifo/reuse regressions and d5 size tracking |
| `DifficultyControllerTest.java` | vincent | d5 scoring in each mode, invalid settings, and priority penalties |
| `DayControllerTest.java` | vincent | d5 day boundaries, preloaded limits, summary counters, and full-day checks |

vincent also added the test scripts and updated the run instructions, final-build docs, and demo guide. individual reflections belong in `writeups/`.

## GenAI Note

**GenAI was used to help write code, and verify that our test cases tested every case.**
