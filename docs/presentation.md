# final build presentation guide

## title slide

papa's ziplineria  
project 3: designing for change  
hooriah, vihaan, edward, vincent  
https://github.com/HooriahJ/CS2114_Project3

## slide 2: the playable game

- inspect a rider, check safety rules, and make a decision.
- two linked fifo lines. priority riders go first.
- real priority passes must be verified before acceptance.
- correct decisions add 5 points. mistakes use the selected difficulty penalty.

demo setup: compile the game, then run `java -cp bin ziplineGame.Main --demo`.

## slide 3: system diagram

```mermaid
flowchart TD
    Main["Main: startup and demo fixtures"] --> Settings["GameSettings: limits and penalties"]
    Main --> View["MainGame: input and display"]
    Main --> Controller["GameController: game rules and day state"]
    View -->|"commands and read-only results"| Controller
    Controller --> Settings
    Controller --> Regular["Queue: regular fifo"]
    Controller --> Priority["PriorityQueue: priority fifo"]
    Controller --> Player["Player: rating"]
    Regular --> Rider["Rider: identity, items, and pass state"]
    Priority --> Rider
```

the view never receives a queue or player reference. the controller exposes the information needed to display progress and the summary.

## slide 4: what changed

| stage | change | reason |
| --- | --- | --- |
| original game | one rider line and accept/reject scoring | establish the core game |
| d4 | priority line, pass checks, and queue-order penalties | add the planned change feature |
| d5 | easy/normal/hard, finite days, and a final summary | give the game a clear endpoint and adjustable challenge |

the priority feature works. the final build also reaches the difficulty stretch goal. timer pressure, rush periods, and a graphical view are outside scope.

## slide 5: where separation helped

- `DifficultyControllerTest` checks score changes without reading console input.
- `DayControllerTest` checks arrivals and completion without starting the view.
- adding the summary required read-only controller results, not a second set of counters in the view.
- `MainTest` then checks the complete path from launch options to displayed results.

## slide 6: design tradeoffs

the priority feature needed more than another queue: it added selected-line state, pass verification, and a priority-first rule. a revised diagram should show those responsibilities in the controller.

small display features still need controller getters, which adds code. that cost keeps scoring and completion out of the menu. both queue types currently repeat the linked-node structure; a shared interface would be a useful later cleanup.

## slide 7: verification

- 91 passing tests across ten classes on jdk 17 with compatible course jars.
- every difficulty reaches its exact arrival limit and finishes after the last rider.
- empty selections, invalid input, repeated scoring, and early exits have checks.
- the scripted demo has an independently checked final score of 20.0.

run the suite before presenting. show the actual result instead of treating this saved count as evidence of a later version.

## live demo: three minutes

use normal difficulty. each number below is one menu entry.

| time | input | result |
| --- | --- | --- |
| 0:00–0:20 | `hello`, `-1`, `999999999999999` | input rejected; score stays 5 |
| 0:20–0:40 | `11`, then `8`, `9` | demo arrivals are full; drew served out of order, score -5 |
| 0:40–1:10 | `7`, `1`, `2`, `6`, `9` | avery meets the 48-inch boundary; verify and accept, score 0 |
| 1:10–1:40 | `7`, `6`, `10`, then `7`, `6`, `10` | reject the fake and missing passes, score 10 |
| 1:40–2:05 | `8`, `3`, `4`, `9` | remove ellis's phone and accept, score 15 |
| 2:05–2:30 | `8`, `2`, `10` | reject frankie at 47 inches; day finishes |
| 2:30–3:00 | show summary and test output | 6 served; 5 correct; 1 incorrect; 83.3%; final score 20 |

no exit command is needed after the sixth rider. the game ends automatically.

## suggested speaking split

hooriah: game overview and rider data. vihaan: controller and rule checks. edward: priority integration and demo. vincent: difficulty, day boundaries, tests, and summary.

this is a rehearsal plan, not a claim that the team has presented it. the assignment description and rubric give different timing language; confirm the slot with the instructor. keep the live demo within three minutes.

## before the group submits

- turn this outline into the group's slide deck; keep the public repo link on the title slide.
- add the team's own account for the remaining reflection section in the assignment.
- have every member review their contribution entry and speak.
- each member completes their individual writeup.
- upload the deck as a pdf or pptx. code and writeups stay in the repo.
