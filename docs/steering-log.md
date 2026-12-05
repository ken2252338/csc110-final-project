# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-11-29 — Setup + proposal
- **Goal:** Get my computer and GitHub repo set up, and write my project proposal.
- **What I asked for:** Install Java, Git, and the GitHub CLI and check that the app runs. Then `/setup-repo` to publish my repo, and `/proposal` to pick my project.
- **How I steered / corrected Claude:** I chose tic-tac-toe out of the six ideas. In the proposal questions I picked the "two friends at one laptop" demo, a custom-symbol theme, and the smart-computer stretch goal. For my worry I combined two answers (understanding Swing and explaining my code in Q&A) instead of picking one. I didn't reject or correct any of Claude's work this time.
- **What I learned:** What Git, GitHub, and a commit are. The 3-command save loop (`git add .` → `git commit -m` → `git push`). Tic-tac-toe needs *both* modes: two players and vs computer.
- **Next:** Check the proposal's placeholder theme and name ("Cats vs Dogs"), which Claude filled in. Then `/project-plan`, which is due Mon Nov 30 with the class design and UI prototype.

## 2026-11-29 — Project plan
- **Goal:** Turn my proposal into a project plan (`docs/02-project-plan.md`) that covers every official requirement.
- **What I asked for:** `/project-plan`. Claude drafted 11 features and asked me two rounds of questions about the rules.
- **How I steered / corrected Claude:** I decided the open rules: Cats always go first, an abandoned game isn't recorded, in Vs Computer mode the human is Cats against "Computer", the app auto-saves after every move, names ignore spaces and capitals, the filters for name and mode work together, and you review a game with Previous/Next. I also approved the Must/Should/Could priorities. Each time I chose Claude's recommended option and didn't change any of its suggestions.
- **What I learned:** Every requirement has to map to a feature. Rules the requirements leave open have to be decided and written down (`docs/decisions.md`). Calculating totals from the records, instead of storing a separate count, means a game can't be counted twice.
- **Next:** `/class-design`, then `/ui-prototype`. Both are due Mon Nov 30.

## 2026-11-29 — Class design
- **Goal:** Design my classes and save-file format (`docs/03-class-design.md`).
- **What I asked for:** `/class-design`. Claude drafted 6 model classes (`Move`, `Board`, `Game`, `GameRecord`, `PlayerTotals`, `ComputerPlayer`), a manager (`Arcade`), a file store (`GameStore`) and the UI classes.
- **How I steered / corrected Claude:** I made 4 decisions: methods return a `String` error message, squares are numbered 0–8, totals use the first spelling of a name, and there are two save files. Claude then made 4 choices on its own (no `|` in names, `current.txt` empty after a game ends, `playMove` also makes the computer's move, loading replays the moves). I reviewed and approved all of them. I picked Claude's recommendation every time and didn't reject anything.
- **What I learned:** The manager class (`Arcade`) owns the current game *and* the history, and every rule goes through it. I first said `PlayerTotals` "stores" the counts, and Claude corrected me: totals are *calculated* from the records every time, so they're never saved and can't drift.
- **Next:** `/ui-prototype` (due Mon Nov 30 along with the plan and this design).

## 2026-11-29 — UI prototype
- **Goal:** Build a clickable HTML prototype of my app and use it to find problems before writing any Swing code (`docs/prototype/index.html`, `docs/04-ui-prototype.md`).
- **What I asked for:** `/ui-prototype`. I accepted Claude's screen list and 3 recommendations: the Play tab opens first, errors show as a red line, and totals appear on both tabs. Then I clicked through the prototype.
- **How I steered / corrected Claude:**
  - **I caught a bug:** too many popups showed when the prototype opened, and the Review dialog was stuck on screen. I said only the New Game dialog should pop up at the start.
  - **I changed a rule:** I asked to pick Cats or Dogs in Vs Computer mode, and chose to keep "Cats always move first." That replaced part of D3 with D12 and changed `Arcade.startNewGame`/`checkNames` in the class design.
  - **I questioned the history:** I noticed past games I had never played, including Computer games. Claude explained they were fake sample data and changed the prototype to start empty, with a "Load sample games" button.
  - Finally, I asked Claude to verify that all Nov 30 files were present and that the screenshot links worked.
- **What I learned:**
  - A prototype is a cheap draft for finding problems early. Changing one rule (picking a side) touches the plan, the class design and decisions.
  - Claude corrected my answer about `SetupDialog`. The rule belongs in `Arcade` (the model) so it's separate from the UI and can be tested. `SetupDialog` only shows the boxes and passes the input along.
- **Next:** `/build-feature` F1 board & rules (+ tests).

## 2026-11-30 — UI prototype, second round
- **Goal:** Make the clickable prototype match the game I actually want, then update the design docs.
- **What I asked for:** About 14 changes:
  - New Game asks only the mode first.
  - No numbers on the squares, and cat/doberman pictures instead of words.
  - A new color scheme.
  - A computer that gets harder as each player beats it.
  - Scores kept separate per mode but combined across Cats/Dogs.
  - A Menu button in the top right, plus Play Again.
  - "You Win!" with confetti that fades by itself.
  - A Computer Level box with a progress bar.
  - Name suggestions while typing.
  - A Review board with no ✕ and no clickable squares.
  - Results renamed to Statistics, with Game Results / Player Totals tabs.
  - A bigger board.
- **How I steered / corrected Claude:**
  - I rejected Claude's bright color scheme ("hideous") and asked for a calm green-field theme instead.
  - I replaced Claude's simple "level = number of wins, max 5" plan with my own rule: 10/13/15/15 wins per level, with losses subtracting.
  - Claude asked three questions about that rule. I chose "never drop a level" instead of Claude's recommended "can drop".
  - I turned the win box with an OK button into a message that fades by itself.
  - I turned the "4/13" fraction into a progress bar in its own box.
- **What I learned:** The level and totals can be *calculated* from the saved games instead of being saved, so the file format didn't change. Some things that are easy in a web page (confetti, fading, suggestions while typing) are hard in Swing, so they're Should or Could items. Ready-made Swing parts like `JProgressBar` and `JTabbedPane` make other features easy.
- **Next:** Retake the prototype screenshots, then `/build-feature` F1 (board & rules + tests).

## 2026-11-30 — Title, coins and Store (prototype)
- **Goal:** Finish the title, then design and try out a coin and avatar store in the prototype.
- **What I asked for:**
  - A big "Tic-Tac-Toe" title made of animals.
  - Coins for wins, and a store for cat/dog avatars and hats, with each player's coins and items kept separate. I wrote a detailed spec for this.
  - A big "Who's shopping?" bar and Dogs / Cats / Hats sections, with "Already Purchased" on owned items.
  - Working ✕ buttons on the pop-ups, and the store open without playing a game.
  - Play Again opens the mode choice when no game exists.
  - The fake window buttons removed.
  - 5 cats, 5 dogs and 5 hats.
  - New screenshots, and moving the deliverable tag to this version.
- **How I steered / corrected Claude:**
  - I rejected two title designs: letters with ears ("weird"), then furry letters. I kept only the paw-print hyphens, which I liked.
  - Claude pointed out that my store spec described saved player profiles that didn't exist yet, since totals are calculated from game records. I agreed to calculate coins the same way: 5 × wins minus purchases.
  - I changed the store layout from Claude's side box and table to three stacked sections.
  - I widened who can shop from "only the current game's players" to every saved player, knowing it works on trust with no passwords.
- **What I learned:** Keeping coins as earned minus spent, instead of a stored number, means a win can't pay twice and a player's coins can't drift. Each store rule takes the player's name, so one player's purchase can't touch another player's coins.
- **Next:** `/build-feature` F1 (board & rules + tests).

## 2026-11-30 — Prototype polish, Computer looks, levels
- **Goal:** Polish the prototype and finish the store and level rules.
- **What I asked for:**
  - "Starts with" name search on Statistics, and name suggestions only while typing.
  - Claude's small fixes (Store top bar on one line, bigger Flower Crown, coins on the Play tab).
  - A bouncing ball with a dotted trail by the title, and a sitting cat and dog in the corner.
  - A Computer section in the Store.
  - No Store during a game, with a red note that fades away.
  - 10 wins per level, a "Level Up!" message, and +5 coins per level-up.
  - No apostrophe in "Cats turn".
- **How I steered / corrected Claude:**
  - Claude first made the sitting pets update the moment someone changed avatars in the Store. I changed that: the pets and the board only change when a **new** game starts.
  - I replaced my own 10/13/15/15 level targets with 10 for every level.
  - Claude suggested paying coins only for wins against the computer (to stop friends farming coins) and saving each game's looks for Review. I decided to keep both as they are.
- **What I learned:** Saving the players' looks once when a game starts (instead of reading them every time the board is drawn) is what keeps a game's pictures from changing halfway through. A level-up bonus can also be calculated from the records, because levels never go down.
- **Next:** Stop adding prototype features and start the Java version: `/build-feature` F1 (board & rules + tests). Feature freeze is Mon Dec 7.

## 2026-11-30 — Prototype polish: levels, pets, Store
- **Goal:** Polish the prototype screens before building the Java app.
- **What I asked for:** Level box at the top called just "Level" (only the level + bar); two Level boxes in Two Players that count wins/losses/draws like Vs Computer, stored per name; the sitting cat/dog on every tab except Store; Store items on one row with more contrast behind them; "Free" for the Computer; more Dalmatian spots; a "Who's shopping?" box I can type in or pick from, with Computer always on top.
- **How I steered / corrected Claude:** Claude asked whether Two Players should have a separate level; I chose ONE shared level per name instead of its recommended separate levels. I also added that the Level Up! message should name who leveled up, in both modes.
- **What I learned:** A rule change (shared level) has to be written in decisions.md (D22) and the class design, not just the prototype.
- **Next:** Click through the updated prototype, then start building the Java app with /build-feature.

## 2026-11-30 — Prototype: game-over popups, Save Game, theme contrast
- **Goal:** Make the end of a game clearer, let players pause a game, and improve contrast.
- **What I asked for:**
  - Play Again flashes when the game is over.
  - No blue boxes behind Store items.
  - Darker creams and whites with the same greens.
  - "Draw!" and "You Lose!" (with a rain cloud) popups that fade like "You Win!".
  - A Save Game button that later turns into Resume Game.
  - The Husky in the Gray Tabby's light gray.
- **How I steered / corrected Claude:**
  - When Claude asked how resuming should work, I said a resumed game must come back with the original players, names and their data.
  - I rejected Claude's suggestion to open the Store while a game is saved; it stays locked.
  - After the blue boxes were removed, I said white items were now hard to see and asked for a better, non-flashy background (deep sage).
  - I spotted that the Husky still blended in on the new background.
- **What I learned:** A new button like Save Game changes the class design (`Arcade.savedGame`, `data/saved.txt`), not just the screen, so it goes into decisions.md (D23).
- **Next:** Stop changing the prototype and start the Java app with `/build-feature` F1 (board & rules + tests).

## 2026-12-04 — F1 Board & rules
- **Goal:** Start the Java app with the game rules (no window yet).
- **What I asked for:** I asked Claude what the next steps were. It gave me a squeezed schedule for the 3 days before feature freeze. I then started F1 with `/build-feature` and approved Claude's mini-plan with "go".
- **How I steered / corrected Claude:** No corrections this time. I approved the plan as written, including leaving `toRecord()` until F6.
- **What I learned:** Writing the tests first and watching them fail shows that they really test something. `Game` decides whose turn it is from the number of moves (even = Cats).
- **Next:** F2 play screen + F3 New Game setup, so two people can play a full game.

## 2026-12-04 — F2–F17: the full game, built to match the prototype
- **Goal:** Turn the rules from F1 into the whole playable game, looking and working like my HTML prototype.
- **What I asked for:**
  - F2 play screen + F3 setup (approved Claude's mini-plan with "go"), then had Claude open the game.
  - Then: build every remaining feature in the plan, run the tests after each one, keep the code CSC110-level,
    only stop to ask when really necessary, and give me one final manual test checklist.
  - While Claude was working: make the game match my prototype as closely as possible, with my own
    pictures (avatars, hats, pets, backgrounds, pop-ups), never plain text, emojis or generic replacements,
    and every button working. If any images were missing, tell me which files you need.
- **How I steered / corrected Claude:**
  - I changed the plan from "one feature per chat" to "build everything, stop only when necessary".
  - I insisted on my original art. Claude found it was SVG code inside the prototype and converted
    those exact drawings to PNGs instead of redrawing them (D24).
  - After playing, I asked for 4 fixes: no "Cat"/"Dog" hover labels on the board, small red
    "Not Enough Coins" under an item I can't afford, no little white "..." box after Save Game, and name
    suggestions that match what I type, with a typed name still joined to the saved name.
  - I chose to ship my own test games and Store purchases as the sample data in `data/`.
- **What I learned:** BoardPanel only shows the board and passes clicks on; the rules live in the model
  (Arcade → Game.tryMove), which is why they can be tested without the window.
- **Next:** Run the full manual checklist, use /explain-it on Arcade, PlayPanel and MainWindow, then /final-writeup.

## 2026-12-04 — Manual testing (20 steps) and requirements check
- **Goal:** Prove the finished game works before feature freeze, and check it against the assignment.
- **What I asked for:** Guide me step by step: run the automated tests, then walk me through the 20 manual
  tests one at a time and record Pass/Fail, then check the requirements, the fresh clone, and the submission files.
  I said not to add features or make big changes unless something was broken.
- **How I steered / corrected Claude:**
  - I set the pace: one test at a time, with me reporting each result.
  - When Claude's check of the save files didn't match my report for the Store test, I went back,
    finished the game and redid the purchase, and the save file then showed it.
  - I ran the fresh-download clone myself after Claude's own clone command was blocked.
  - I chose to ship the sample data without the unfinished test game.
- **What I learned:** The save files in `data/` show exactly what the game did, which makes them a way to
  check a test. The Store stays locked until a game is finished, so the purchase couldn't happen before that.
- **Next:** Study guide for every class, then /final-writeup (concept map + write-up), then /demo-prep.

## 2026-12-04 — Study guide for the model classes
- **Goal:** Be able to explain every model class for the demo Q&A and write-up.
- **What I asked for:** "Make my study guide" (the next step from my last log entry).
- **How I steered / corrected Claude:**
  - Claude offered all 24 classes or the model classes only; I chose the 11 model classes
    to save usage, leaving the UI classes for later if needed.
  - Partway through, I asked what else is left before the deadline, and Claude listed the
    remaining deliverables (concept map, write-up, demo script, slides PDF, final tag).
- **What I learned:** Totals are calculated from the game records, not saved.
- **Next:** /final-writeup (concept map + write-up), then /demo-prep and slides. Due Wed Dec 9.

## 2026-12-04 — Concept map, final write-up draft, README
- **Goal:** Connect the CSC110 concepts to my code and draft the factual parts of the final write-up.
- **What I asked for:** `/final-writeup`. After the concept map, I asked Claude to continue with Part 2 (write-up,
  README, design doc updates, final checks) and to add any missing `// BEYOND CSC110:` comments, with simple,
  beginner-level explanations so I can present them.
- **How I steered / corrected Claude:**
  - I picked my own top 3 concepts (arrays, if/else, loops) and wrote why they matter in my own words, instead of
    taking Claude's suggested rows (the computer's strategy, the filtered list).
  - I asked for the missing BEYOND CSC110 comments. Claude found 13 unmarked spots (mostly button lambdas, plus
    `Random` and `static final`) and added comments only, no code changes.
  - Claude reported a bug it found while writing Known issues: "Load sample games" adds the same 7 games again every
    click. I decided it should be fixed, not just listed.
- **What I learned:** The class design had drifted: `Arcade` gained fields for the Store and Save Game that the design
  doc didn't list, so we updated the doc. Totals and coins come from the records, so duplicate records change them too.
- **Next:** Fix the Load sample games duplicates, write sections 8–10, screenshot, `/demo-prep`, final checkpoint.

## 2026-12-04 — Fix Load sample games duplicates, README screenshot
- **Goal:** Fix the duplicate sample games bug and get a real screenshot of the game for the README.
- **What I asked for:** Fix Load sample games so clicking it again can't duplicate records or raise totals and coins,
  re-run the tests, and capture a screenshot of the actual running game automatically, without changing my saved data.
- **How I steered / corrected Claude:**
  - I answered both check-yourself questions myself (what `getWinner()` returns with no winner; why
    `isSameGameAs()` compares `moves.size()` before the loop).
  - I asked Claude to take the screenshot itself instead of me doing it by hand, and to keep my original sample data
    safe. Claude ran the real window on a copy of `data/` in a scratch folder, so `data/` never changed.
  - I said not to change the game's look or remove any features.
- **What I learned:** Writing the test first (`sampleGamesAreOnlyAddedOnce`) showed the bug before the fix: totals and
  coins are calculated from the records, so a duplicate record changes them too.
- **Next:** Write sections 8–10 of the write-up, `/demo-prep`, final review, final checkpoint with the `final` tag.

## 2026-12-04 — Demo prep, manual test 16, presentation materials
- **Goal:** Get everything ready to build my slides, and save my work before stopping for the night.
- **What I asked for:** Run manual test 16 on the real game with a copy of my data; the demo script, slide content and
  practice questions; screenshots of every screen plus the prototype; exact code snippets; save-file examples; an
  architecture diagram; all of it in one ZIP on my Desktop. Then a checkpoint without the final tag.
- **How I steered / corrected Claude:**
  - I said to finish the submission materials first and save the remaining practice questions for later.
  - I told Claude not to mark a manual test as passed unless it was really verified. Test 16 was run by Claude on the
    real window (copied data), and the checklist says so.
  - I said not to create the `final` tag until my reflections and slides PDF are done, and not to change any game
    features or my original files (the 15→16 checklist fix was made only after I asked).
  - I'm building the PowerPoint myself.
- **What I learned:** The exact path of a click: `BoardPanel` → `MainWindow.squareClicked` → `Arcade.playMove` →
  `moveAndRecord` → `Game.tryMove`, then save and redraw.
- **Next:** Write sections 8–10, add `docs/slides.pdf`, finish the 5 practice questions, final checkpoint with the `final` tag.

## 2026-12-04 — My reflections (write-up sections 8–10)
- I wrote sections 8–10 of the final write-up myself and sent them to Claude, which only fixed grammar (2 small changes, listed for me) and placed them in `docs/final-writeup.md`. Next: slides PDF, practice questions, final checkpoint.

## 2026-12-04 — Practice Q&A and Q&A study guide
- I answered all 6 practice questions, got scores and tips, then rewrote my answers. Claude checked them against the code and my steering log and corrected one sentence in #6: I ran the fresh-download test myself; Claude re-checked it after the last fix. Saved as `docs/qa-study-guide.md` with method names and line numbers. Next: slides PDF, rehearse the demo, final checkpoint.
