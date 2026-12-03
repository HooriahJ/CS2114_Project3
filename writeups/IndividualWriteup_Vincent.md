# vincent ji: individual reflection draft

## changes from the earlier plan

the game grew from one rider line into two lines with different rules. adding the priority queue meant checking real, fake, and missing passes, then penalizing service in the wrong order. the final build also adds the difficulty selection and day completion described in our d4 plan. easy, normal, and hard change the number of arrivals and the mistake penalty. a day now ends after its arrival limit is reached and both lines are cleared. timer pressure and rush periods stayed outside the final scope.

## separation of concerns

separation of concerns means deciding which class owns each rule and each piece of state. putting code in different files is only the first step. in this game, the view should ask for a decision and display the result, while the controller decides whether that action was correct. the queues own rider order, the player owns the rating, and the settings hold the difficulty values. keeping one owner for each value avoids separate counters or scores drifting apart.

## where the separation paid off

the final day tests can fill both queues, serve riders, and check completion without typing into a console. difficulty tests can check the exact penalty without depending on displayed text. that makes it easier to tell whether a failure belongs to a rule or to the menu. the summary uses the controller's actual totals, so the view does not need to recalculate accuracy or guess whether a day finished.

## what the priority feature revealed

the priority feature showed that a second queue changes selection and eligibility as well as storage. a revised diagram should make the selected rider, selected line, and pass verification more visible. the difficult boundary is deciding when an action changes state: inspecting or selecting should not score, a decision should score once, and a completed day should not admit another rider. the final tests check those boundaries directly. both queue classes still repeat similar linked-node code; a shared queue interface would be a useful future improvement.

## where the extra structure cost time

a small display change can require a controller getter, a view update, and a test. that is more work than putting every operation in one menu method. the benefit is that the menu stays focused on input and output. for the final build, immutable settings and read-only progress methods kept the added structure small. the controller handles day limits and scoring, and the console handles how those results appear.
