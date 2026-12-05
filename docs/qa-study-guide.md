# Q&A Study Guide
<!-- My practice answers for the Q&A (15 points), checked against the code on 2026-12-04.
     The answers are in my own words. Line numbers match the files in src/ and test/. -->

**How the Q&A works:** about 3 minutes, about 3 questions: one about **my code**, one about **my design**, one about
**working with Claude**. Answer in under 30 seconds each, and point at the code when I can.
**Have open in VS Code:** `src/Game.java`, `src/Board.java`, `src/Arcade.java`.

---

## Area 1: My code

### 1. Walk me through what happens when a player clicks an empty square.
**My answer:** When a player clicks a square, the board button calls MainWindow, which calls Arcade.playMove(), which then
calls Game.tryMove(). The program checks if the move is allowed. If it is, the player's cat or dog is placed on the board.
The program then checks for a win or draw, saves the game, and updates the screen. A finished game is only recorded once.

**Know these:**
| Step | Where | What it does |
|---|---|---|
| 1 | `BoardPanel.java:50` | The square's button calls `window.squareClicked(square)` |
| 2 | `MainWindow.squareClicked()`, line 223 | Calls `arcade.playMove(square)` and shows any error message |
| 3 | `Arcade.playMove()`, line 126 | Refuses if no game has started or it's the computer's turn; otherwise calls `moveAndRecord()` |
| 4 | `Arcade.moveAndRecord()`, line 155 | Calls `tryMove()`; if that move ended the game, adds it to `records` (line 158), once |
| 5 | `Game.tryMove()`, line 50 | **Decides:** game over? not 0–8? square taken (line 57)? Otherwise `board.place()` (line 61), add a `Move`, `updateResult()` |
| 6 | `MainWindow.afterMove()`, line 238 | `saveAll()` saves to `data/`, `refreshAll()` redraws, then the game-over pop-up or the computer's turn |

**Simple idea:** the window only passes the click along. The model classes decide everything.

### 2. Why is the `squares` array in `Board` private? How do other classes change it?
**My answer:** The array is private so other classes cannot directly change the board. They have to use methods like place()
to make changes. The tryMove() method checks isEmpty() before placing a piece to make sure two pieces cannot be placed in
the same square.

**Know these:**
- `Board.java:4`: `private String[] squares;` (each square is `""`, `"Cats"` or `"Dogs"`)
- `Board.isEmpty()` line 17 · `Board.place()` line 22
- `Game.java:57`: `if (!board.isEmpty(square))`, the check that happens **before** `place()` on line 61
- The word for this: **encapsulation** (private data + public methods)

---

## Area 2: My design

### 3. Why are win/draw/loss totals calculated instead of saved?
**My answer:** The totals are calculated from the saved game history to make sure the statistics are accurate and each game
is counted exactly once. If the totals were saved separately, they could become different from what is actually in the
game history. This also helps keep the players' coins and levels accurate.

**Know these:**
- `Arcade.calculateTotals(mode)` line 233: loops over the records and counts them fresh every time
- `Arcade.calculateLevel()` line 264 and `Arcade.getCoins()` line 372 work the same way
- Totals are **separate per mode** (decision D16): beating a friend ≠ beating the computer
- Real example: the duplicate sample games bug made totals and coins go up, which proves they come from the records (D27)
- Test: `ArcadeTest.totalsCountOnlyGamesOfThatMode` (line 82)

### 4. What happens if someone clicks New Game in the middle of a game?
**My answer:** The program asks the player if they are sure they want to start a new game. If they choose to continue, the
unfinished game is discarded and does not count toward their wins, losses, or draws. If they want to continue the game
later, they can use the Save Game button instead.

**Know these:**
- Decision **D2**: only *completed* games go in the history, because the requirement asks for a record of completed games
- `MainWindow.confirmThrowAway()` line 154 shows "Are you sure?", but only if at least one move was made
  (`Arcade.hasUnfinishedGame()`, comment on `Arcade.java:186`)
- `Arcade.saveGame()` line 194: Save Game needs at least one move and can't be used while the computer is thinking
- Tests: `ArcadeTest.abandonedGameIsNotRecorded` (line 72), `saveGameNeedsAMoveThenResumesTheSameGame` (line 94)

---

## Area 3: Working with Claude

### 5. Tell me about a time Claude was wrong or you changed its direction. How did you notice?
**My answer:** When I was testing the Store, I noticed that what Claude was telling me about the save file did not match what
I was seeing in the game. I went back into the game, finished playing, and redid the purchase. We then checked the save
file again and confirmed that the purchase was saved correctly. This showed me why it was important to actually test the
game instead of just relying on what Claude was telling me.

**Know these:**
- This matches the steering log (Dec 4, "Manual testing" entry)
- **Why it happened:** the Store is locked while a game is in progress, so the purchase couldn't happen until the game
  was finished
- `data/players.txt` is the save file that shows Store purchases, e.g. `Kendra|golden,blackcat,crown,...|blackcat|golden|crown`
- Backup stories if asked for another: rejecting the bright color scheme; "never drop a level"; insisting on my own art;
  deciding the sample-games bug had to be fixed

### 6. How did you check that the code Claude wrote actually works?
**My answer:** I played the game myself and went through the testing checklist to make sure the different features worked
correctly. If something was not working, I would ask Claude to fix it and test it again. I also ran a fresh copy from
GitHub to make sure the game would work when my instructor downloaded it, and Claude checked it again after the last bug
fix. All 24 automated tests and 16 checklist tests passed.

**Know these:**
- Manual checklist: `docs/02-project-plan.md`. I ran rows 1–15; Claude ran row 16 (Load sample games twice) on the
  real window with a copy of my data
- Automated: 24 JUnit tests in `test/` (`bash test.sh`). For new rules, the test was written first and seen failing, e.g.
  `ArcadeTest.sampleGamesAreOnlyAddedOnce` (line 128)
- The save files in `data/` show exactly what the game did, so I can check a test by reading them

---

## Quick reference: the most important methods
| Method | File:line | One sentence |
|---|---|---|
| `tryMove(int square)` | `Game.java:50` | Refuses illegal moves; otherwise places the piece and checks for a win/draw |
| `updateResult()` | `Game.java:67` | if / else if: Cats win, Dogs win, or a full board = draw |
| `getWinningLine()` | `Board.java:45` | 2D array of the 8 winning lines (line 46) + for-each loop (line 51) |
| `playMove(int square)` | `Arcade.java:126` | The human's move; refused during the computer's turn |
| `calculateTotals(mode)` | `Arcade.java:233` | Counts wins/draws/losses from the records |
| `startNewGame(...)` | `Arcade.java:85` | Checks the names, then makes a new `Game` |
| `save()` / `load()` | `GameStore.java:20` / `:75` | Writes / reads the text files in `data/` |
| `lineToGame(...)` | `GameStore.java:140` | Rebuilds an unfinished game by replaying its moves with `tryMove` |

## If I get stuck
Say what I *do* know and where I'd look: *"I'm not sure, but that rule lives in `Arcade`, and I'd check `startNewGame`."*
That's better than guessing.
