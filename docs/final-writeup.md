# Final Write-up
<!-- Assembled with /final-writeup. Due Wed Dec 9. Sections marked (YOU) must be in your own words. -->

**Name:** Kendra Collins · **Project:** Arcade Game — Cats vs Dogs Tic-Tac-Toe ·
**Repo:** https://github.com/ken2252338/csc110-final-project

## 1. Overview
Cats vs Dogs Tic-Tac-Toe is a Java Swing desktop game for two friends sharing one laptop, or one player against
the computer. Instead of X and O, the two sides are Cats and Dogs, shown with cat and dog pictures. The app
remembers every finished game: you can see each player's wins, draws and losses, filter the past games by player
or mode, and replay any game move by move. Players can also pause a game and come back to it, earn coins to buy new
looks in a Store, and level up, which makes the computer play smarter.

## 2. Requirements and how I met them
Official requirements for the Arcade Game (tic-tac-toe) from `docs/reference/project-ideas.md`.
Test numbers (#1–#15) refer to the manual checklist in `docs/02-project-plan.md`.

| Requirement | How it's met | How to test it |
|---|---|---|
| Correct rules and visible game state: legal moves, alternating turns, row/column/diagonal wins, draws | `Game.tryMove()` refuses illegal moves and switches turns; `Board.getWinningLine()` checks all 8 lines; a full board with no winner is a draw. The Play tab shows whose turn it is and highlights the winning line. | Play a game: turns alternate, a row/column/diagonal wins, a full board says Draw (#1–#3). JUnit: `GameTest.catsWinOnDiagonal`, `fullBoardWithNoWinnerIsDraw` |
| Two modes: two local players **or** a computer opponent that makes legal moves | Menu → Two Players or Vs Computer. `ComputerPlayer` only picks empty squares: random at level 1, smarter at higher levels (win → block → center → corner). | Start a Vs Computer game as Cats, then as Dogs: the computer always answers on an empty square, and moves first when it is Cats (#7). JUnit: `ArcadeTest.computerMovesFirstWhenItIsCatsAndAnswersEachHumanMove`, `ComputerPlayerTest` |
| Restart without deleting past results | **Play Again** and **Menu → New Game** start a fresh board; the history list is never cleared. An unfinished game asks "Are you sure?" and is not recorded. | Finish 2 games, start a new one: both are still in Statistics (#8, #9). JUnit: `ArcadeTest.abandonedGameIsNotRecorded` |
| Record of completed games: player names, mode, result, move history | When a game ends, `Game.toRecord()` makes a `GameRecord` (names, mode, result, list of `Move`s), and `Arcade` adds it to `records` exactly once. | Statistics → Game Results shows each game with its players, mode, result and number of moves. JUnit: `ArcadeTest.finishedGameIsRecordedExactlyOnce` |
| Filter past results by player or mode | The name box and mode dropdown on Statistics → Game Results work together (`Arcade.filterRecords()` → `GameRecord.matches()`). | Type a name, then pick a mode, then both: only matching games show (#10). JUnit: `GameRecordTest.filterNeedsNameStartAndMode` |
| Review a game's moves | Select a game → **Review selected game**. Previous / Next replay it on a board using `GameRecord.boardAfter(n)`, next to a text move list. | Review a game and step through it with Next / Previous (#11). JUnit: `GameRecordTest.boardAfterReplaysOnlyThatManyMoves` |
| Calculated win/draw/loss totals, each game counted once | `Arcade.calculateTotals(mode)` counts totals fresh from the records every time; nothing is stored, so a game can't be counted twice. Shown in Statistics → Player Totals and the scoreboard. | Compare Player Totals with the games by hand (#12). JUnit: `ArcadeTest.totalsCountOnlyGamesOfThatMode`, `GameRecordTest.resultIsWinForWinnerAndLossForOther` |
| Save and reopen the unfinished game and past results | `GameStore` saves to `data/` after every move: `records.txt`, `current.txt`, `saved.txt`, `players.txt`. On start, the unfinished game is rebuilt by replaying its moves. **Save Game** also pauses one game to resume later. | Play 2 moves, close the app, reopen: same board, names and turn (#13). Delete the files: the app starts fresh, no crash (#14). JUnit: `GameStoreTest.saveThenLoadKeepsHistoryCurrentGameAndStore`, `missingFilesStartFresh`, `ArcadeTest.saveGameNeedsAMoveThenResumesTheSameGame` |
| Data in classes/objects and `ArrayList`s, kept consistent | One manager class, `Arcade`, owns the `ArrayList`s of records, profiles and Store items; the windows only call `Arcade` methods. Totals, levels and coins are calculated from the records, so they always agree. | Covered by all the tests above. JUnit: `ArcadeTest.buyNeedsEnoughCoinsAndOnlyChangesThatPlayer` |
| Bad input rejected with clear messages | `Arcade.checkNames()` rejects blank names, two identical names, a human named "Computer" and names with `\|`. `Game.tryMove()` rejects a taken square and moves after the game is over. The Store says "Not Enough Coins". | Click a taken square; click after the game ends; try a blank, duplicate, or "Computer" name (#4–#6). JUnit: `ArcadeTest.rejectsBlankAndDuplicateNames`, `rejectsHumanNamedComputer`, `GameTest.rejectsTakenSquare` |

## 3. Architecture
Full design, class diagram and save-file format: [`docs/03-class-design.md`](03-class-design.md).

The code is split into three layers:
- **Model classes** (plain Java, no Swing, all tested): `Move`, `Board`, `Game`, `GameRecord`, `PlayerTotals`,
  `PlayerLevel`, `ShopItem`, `PlayerProfile`, `ComputerPlayer`, and the manager **`Arcade`**. Every rule lives here.
- **Save/load:** `GameStore` turns an `Arcade` into text files in `data/` (one record per line, fields split by `|`)
  and back again.
- **UI classes** (Swing): `MainWindow` with `PlayPanel`, `StatisticsPanel` and `StorePanel` tabs, the pop-ups
  `SetupDialog` and `ReviewDialog`, plus `BoardPanel`, `TitlePanel`, `PetsPanel`, `Overlay`, `Theme` and `Pictures`.
  They only show things and pass clicks to `Arcade`.

**What changed from the original design:** the Store (F16) and Save Game (F17) were added near the end, so
`Arcade` gained three fields (`savedGame`, `profiles`, `catalog`) and a bigger loading constructor. `findTotals` became
public so the scoreboard can use it. I updated the design doc to match (see "Changes from the original design" at the
end of it). Everything else (the class names, which class owns which rule, the file format) matches the code.

## 4. How to run
Requires Java 21 or newer. No other installs.
- **Windows:** double-click `run.bat` (or `bash run.sh` in Git Bash)
- **Mac / Linux:** open Terminal in this folder → `bash run.sh`
- **Tests:** `test.bat` on Windows, or `bash test.sh`
- **Sample data:** `data/records.txt` ships with 23 finished games between Kendra, Sam, Priya, Marcus and the
  Computer, and `data/players.txt` has 5 Store profiles, so Statistics, Player Totals and the Store have data right away.
  `current.txt` and `saved.txt` start empty (no unfinished game). The Statistics tab also has a
  **Load sample games** button that adds 7 example games. They are already in the shipped history, so clicking it says "The sample games are already loaded." and adds nothing twice.

## 5. Testing
**Automated (JUnit):** 24 tests, all passing (`bash test.sh`, Dec 4). They test the model rules only, not the windows.

| Test class | Tests | What they check |
|---|---|---|
| `GameTest` | `rejectsTakenSquare`, `catsWinOnDiagonal`, `fullBoardWithNoWinnerIsDraw` | Basic game rules |
| `ArcadeTest` | `rejectsBlankAndDuplicateNames`, `rejectsHumanNamedComputer`, `vsComputerNamesTheOtherSideComputer`, `computerMovesFirstWhenItIsCatsAndAnswersEachHumanMove`, `finishedGameIsRecordedExactlyOnce`, `abandonedGameIsNotRecorded`, `totalsCountOnlyGamesOfThatMode`, `saveGameNeedsAMoveThenResumesTheSameGame`, `buyNeedsEnoughCoinsAndOnlyChangesThatPlayer`, `knownNamesListsEachNameOnceWithoutComputer`, `sampleGamesAreOnlyAddedOnce` | Name checks, the computer's turn, recording, totals, Save Game, Store, sample games added only once |
| `GameRecordTest` | `filterNeedsNameStartAndMode`, `resultIsWinForWinnerAndLossForOther`, `boardAfterReplaysOnlyThatManyMoves` | Filtering, win/loss per player, Review replay |
| `ComputerPlayerTest` | `smartMoveTakesTheWin`, `smartMoveBlocksTheOtherSide` | The computer's smart moves |
| `PlayerLevelTest` | `tenWinsLevelUpAndProgressStartsAgain`, `lossNeverGoesBelowZeroAndDrawChangesNothing` | Levels |
| `GameStoreTest` | `saveThenLoadKeepsHistoryCurrentGameAndStore`, `missingFilesStartFresh` | Save/load round trip; missing files |
| `SetupCheckTest` | `junitRuns` | JUnit is set up correctly |

**Manual testing (Dec 4):** all 16 rows of the checklist in `docs/02-project-plan.md` passed, including a fresh
download of the repo (#15). The extra checks for the Should/Could features also passed: title and bouncing ball,
game-over pop-ups (You Win! with confetti, Draw!, You Lose! with a rain cloud), Save Game / Resume, the Store locking
during a game, buy / Not Enough Coins / wear / take off, and the Level Up! pop-up. Rows 1–15 were run by me;
row 16 (Load sample games clicked twice, added after the bug fix) was run by Claude on the real window using a copy of
the save files.

**Final checks (Dec 4):** all 24 tests pass; the app compiles from an empty folder; the shipped `data/` files load
(23 games, 5 profiles).

## 6. Known issues / not finished
- **"Play Again swaps sides"** (a Could item) was not built. Play Again keeps the same players on the same sides.
- **Winning against a friend also makes the computer harder**, because one level counts games from both modes (D22).
  This was a design choice, but players might not expect it.
- **Only one game can be paused** with Save Game. Saving another replaces the first (D23).
- The **windows (Swing) have no automated tests**; they were checked by hand with the manual checklist.
- Pop-up windows use normal Windows title bars, not the green ones from the prototype (D26).
- The app was tested on Windows. `run.sh` is the Mac way to run it, but it was not tried on a Mac.

## 7. Concept connections
Full map: [`docs/concept-map.md`](concept-map.md). My top 3:
1. **Arrays.** The 2D array in `Board.getWinningLine()` stores the 8 possible winning combinations, so the game can
   check whether a player has three cats or three dogs in a row.
2. **If/else statements.** `Game.tryMove()` and `Game.updateResult()` use conditionals to decide whether a move is
   allowed and whether someone has won or drawn, so the game follows the rules.
3. **Loops.** A for-each loop in `getWinningLine()` checks every winning combination without repeating the same code
   8 times, which keeps the code short and organized.

## 8. How I steered Claude
Throughout this project, there were multiple times when I wanted to change something that Claude had suggested. One of the first things I wanted to change was the appearance of the game. I did not like the original bright color scheme and wanted something simpler with softer greens. I also wanted the actual game to look as close to my prototype as possible, including all of the pictures and smaller details I had spent time adding.

Another thing I wanted to change was the leveling system. Claude originally suggested that players could go down a level, but I did not want players to lose the progress they had already made. I also wanted each player to have one level regardless of which game mode they were playing.

I also wanted to fix the issue with loading sample games more than once. This was causing the players' statistics and coins to increase when they should not have. I wanted to make sure this was fixed rather than just listing it as a known issue.

## 9. What I learned
Throughout this project, I learned more about how arrays, loops, and if/else statements can all work together in a program. Seeing how these concepts were used in an actual game helped me better understand why we use them. For example, the game uses a 2D array to store all of the possible winning combinations and a loop to check those combinations.

I did not realize how much went into creating a game as simple as tic-tac-toe. There were a lot of smaller things that needed to be considered, especially when it came to saving each player's information, keeping track of their coins, and making sure their statistics were accurate.

I also learned that although AI is helpful when writing code, it does not always understand exactly what I want. There were multiple times when I had to be more specific about what I wanted or go back and test something to make sure it was working correctly.

## 10. With one more week I would...
If I had one more week to work on this project, I would like to expand the store and add more options for players to customize their cats and dogs. I would also like to add more rewards that players could unlock as they level up. I think this would give players more of a reason to continue playing rather than just playing a normal game of tic-tac-toe.

## Notes: "In my words" explanations (YOU, optional, from /explain-it)
