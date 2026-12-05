# Project Plan
<!-- Filled with /project-plan. Due Mon Nov 30. -->

**Project:** Cats vs Dogs Tic-Tac-Toe (Arcade Game) · **Feature freeze:** Mon Dec 7 · **Final + demo:** Wed Dec 9

## Requirements → features
<!-- Every official requirement maps to at least one feature. -->
| Requirement (official) | Feature(s) | Priority |
|---|---|---|
| Correct rules + visible game state: legal moves, alternating turns, row/column/diagonal wins, draws | F1 Board & rules, F2 Play screen | Must |
| Two modes: two local players or a computer opponent making legal moves | F3 New-game setup, F4 Computer opponent | Must |
| Restart without deleting past results | F5 New Game / restart | Must |
| Record of completed games: player names, mode, result, move history | F6 Game records | Must |
| Filter results by player or mode | F7 Results list + filters | Must |
| Review a game's moves | F8 Review a game | Must |
| Calculated win/draw/loss totals, each completed game counted once | F9 Totals | Must |
| Save and reopen the unfinished game and past results, with everything needed to resume | F10 Save & load | Must |
| Data in classes/objects and `ArrayList`s, kept consistent when things change | F1, F6, F9, F10 (one manager class owns the lists) | Must |
| Bad input rejected with clear messages | F11 Input checks & messages | Must |

## Rules I decided
<!-- Full reasons are in docs/decisions.md. -->
- **Board:** 3×3. A move is legal only on an empty square while the game is not over. (rules)
- **Turns:** Cats always move first (D1), then sides alternate.
- **Win:** three of one side in a row, column, or diagonal. **Draw:** all 9 squares full and no win.
- **Results:** Cats win, Dogs win, or draw.
- **Vs Computer:** the human picks Cats or Dogs; the computer plays the other side, named "Computer", and picks a random empty square (D3, D12). Cats still move first, so if the computer is Cats it moves as soon as the game starts.
- **Restart:** New Game during an unfinished game asks "Are you sure?" and throws the game away. It is **not** recorded (D2).
- **Recording:** a game record is added exactly once, at the moment the game ends.
- **Totals:** for each player name: wins, draws, losses, calculated from the game records (never stored separately, so they can't drift or double-count). The Computer has totals too.
- **Names:** trimmed and matched ignoring capitals. Blank names, two identical names, and a human named "Computer" are rejected (D5).
- **Filter:** player name box AND mode dropdown (All / Two Players / Vs Computer), used together. A game matches a name if either player has it (D6).
- **Review:** empty board + Previous / Next buttons that replay moves, plus a text move list (D7).
- **Saving:** automatic after every move and when a game ends (D4). Plain text files in `data/`, fields split by `|`.
- **Missing or empty save file:** the app starts with no history and no current game (no crash).

## Features by priority
### Must (needed for requirements)
- [x] F1 Board & rules: legal-move check, whose turn, win check (8 lines), draw check
- [x] F2 Play screen: 3×3 clickable board in Cats/Dogs colors, "Cats turn: Kendra" status, win/draw message
- [x] F3 New-game setup (Menu): step 1 choose mode, step 2 enter names, and in Vs Computer choose Cats or Dogs (D13)
- [x] F4 Computer opponent: random legal move right after the human moves
- [x] F5 Menu + Play Again, with "Are you sure?" if the current game is unfinished (D14)
- [x] F6 Game records: names, mode, result, move list, added once when a game ends
- [x] F7 Statistics → Game Results list with player-name + mode filters (D17)
- [x] F8 Review a past game: step through moves with Previous / Next, plus text move list (Close only, board not clickable)
- [x] F9 Statistics → Player Totals: wins / draws / losses per player, separately per mode (D16)
- [x] F10 Save & load: current game (names, mode, moves so far) and all game records; sample data file in `data/`
- [x] F11 Input checks with clear messages: taken square, blank / duplicate / "Computer" name, move after game over
### Should (makes it good)
- [x] Highlight the three winning squares
- [x] Scoreboard (totals for the current mode) always visible on the main screen
- [x] F12 Player levels 1–5 (games in both modes count), smart computer moves by chance, a Level box with progress bar per human player (D15, D22)
- [x] F13 Cat / dog pictures on the squares, green theme, bigger board (D18)
- [x] F14 Name suggestions from saved names (editable `JComboBox`, D19)
- [x] F15 Game-over messages that hide themselves after 3 seconds: "You Win!", "Draw!" (both modes), "You Lose!" (vs the computer); Play Again flashes while the game is over (D20, D23)
### Could (stretch)
- [x] Confetti and fade-out on the win message (D20); rain cloud on "You Lose!" (D23)
- [ ] Play Again swaps sides
- [x] Bouncing ball next to the title; sitting cat and dog in the Play tab corner
- [x] F16 Coins (+5 per win, +5 per level-up) and Store (Computer's look changeable for free, closed during a game): buy / wear / take off cat & dog avatars (10) and hats (5), hats drawn on avatars, saved in `data/players.txt` (D21)
- [x] F17 Save Game / Resume Game: pause one game (same players, moves and looks), resume it from the Menu or the Resume Game button; Store locked while a game is saved; `data/saved.txt` (D23)

## Build order
<!-- Models + rules first, then UI wiring, then save/load, then polish. -->
| When | Build | Done? |
|---|---|---|
| by Mon Nov 30 | Plan, class design, clickable HTML prototype | ☐ |
| Mon Nov 30 – Tue Dec 1 | F1 board & rules (+ tests), F11 name checks (+ tests) | ☐ |
| Tue Dec 1 – Wed Dec 2 | F2 play screen + F3 setup: two people can play a full game | ☐ |
| Wed Dec 2 – Thu Dec 3 | F4 computer opponent, F5 restart, F6 game records (+ test: recorded once) | ☐ |
| Thu Dec 3 – Fri Dec 4 | F9 totals (+ tests), F7 results list + filters (+ test) | ☐ |
| Sat Dec 5 – Sun Dec 6 | F10 save & load (+ round-trip test), sample data; F8 review | ☐ |
| Sun Dec 6 – Mon Dec 7 | Should items, only once every Must item works: F12 levels (+ tests), F14 suggestions (+ test), F13 pictures, F15 win message | ☐ |
| Mon Dec 7 | **Feature freeze.** Run the full checklist below. Should items only if all Must items pass. Could items (F16 Store, F17 Save Game, confetti/rain) only if time is left | ☐ |
| Dec 7 – Dec 9 | Bug fixes, fresh-download test, write-up, concept map, slides, demo practice | ☐ |

## Risks
| Risk | What I'll do about it |
|---|---|
| Swing code is hard to understand and explain (my biggest worry) | Keep all rules in model classes; use `/explain-it` on each UI class right after it's built |
| Save/load bugs lose data or crash on startup | Build it in one focused step with a round-trip test; handle a missing file by starting fresh |
| Running out of Claude usage | One feature per chat, `/checkpoint` then `/clear` after each |
| Falling behind before Dec 7 | Do Must features in order; F8 can fall back to a text-only move list; skip Should/Could |
| App doesn't compile from a fresh download | Clone the repo into a new folder and run `bash run.sh` before Dec 9 |

## Manual test checklist
<!-- These are also demo steps and how the instructor tests. -->
| # | Do this | Expect this | Pass? |
|---|---|---|---|
| 1 | Start a Two Players game; Cats play top row (Dogs play elsewhere) | Turns alternate Cats/Dogs; "Cats win!" after the 3rd Cat in the row | ✅ Dec 4 |
| 2 | Win on a column, then on a diagonal | Win detected each time | ✅ Dec 4 |
| 3 | Fill the board with no three in a row | "It's a draw" | ✅ Dec 4 |
| 4 | Click a square that's already taken | Message "That square is taken"; turn doesn't change | ✅ Dec 4 |
| 5 | Click a square after the game is over | Message that the game is over; board doesn't change | ✅ Dec 4 |
| 6 | Start a game with a blank name, then with two identical names, then with the name "Computer" | Each one is rejected with a clear message | ✅ Dec 4 |
| 7 | Start a Vs Computer game as Cats and make a move; then start one as Dogs | As Cats: Computer (Dogs) answers on an empty square. As Dogs: Computer (Cats) moves first | ✅ Dec 4 |
| 8 | Finish 2 games, then click New Game | Board clears; both games still in the results list | ✅ Dec 4 |
| 9 | Click New Game mid-game, confirm | Game is thrown away; results list and totals unchanged | ✅ Dec 4 |
| 10 | Open results; filter by a player name, then by mode, then both | Only matching games are shown | ✅ Dec 4 |
| 11 | Pick a game and click Review; press Next / Previous | Moves replay in order on the board; move list matches | ✅ Dec 4 |
| 12 | Check totals after a known set of games | Wins/draws/losses match by hand; each game counted once | ✅ Dec 4 |
| 13 | Play 2 moves, close the app, reopen | Same board, same names, same player's turn; history still there | ✅ Dec 4 |
| 14 | Delete/rename the save file, start the app | App starts with empty history, no crash | ✅ Dec 4 |
| 15 | Fresh download of the repo, run `bash run.sh` | Compiles and opens with the sample data | ✅ Dec 4 |
| 16 | Statistics → click **Load sample games** twice (added Dec 4, D27) | Red message "The sample games are already loaded."; game count and Player Totals don't change | ✅ Dec 4 (run by Claude on the real window with a copy of `data/`: 23 games, Kendra 20 coins, 6 W / 2 D / 2 L before and after both clicks) |

**Manual test run, Dec 4:** all 15 rows above passed, plus the extra checks for the Should/Could features:
title and bouncing ball, game-over pop-ups (win confetti, Draw!, You Lose! rain cloud), Save Game / Resume,
Store locked during a game and while a game is saved, Store buy / Not Enough Coins / wear / take off with looks shown in the next game,
and a "Level Up!" pop-up. The fresh clone (row 15) passed all 23 automated tests.
