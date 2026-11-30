# UI Prototype
<!-- Filled with /ui-prototype. Due Mon Nov 30. The clickable prototype is docs/prototype/index.html (open it in a browser). -->

**Open the prototype:** `docs/prototype/index.html` (Windows: `start docs\prototype\index.html`)

## Screens
| Screen | What's on it | Requirements |
|---|---|---|
| **Play tab** (main window) | 3×3 board in Cats (orange) / Dogs (blue) colors, status line ("Cats' turn: Kendra", "Cats win! Kendra wins.", "It's a draw!"), winning squares outlined, game info (mode, names, moves), scoreboard for the two current players, New Game button | F1, F2, F4, F5, F9, F11 |
| **New Game dialog** | Mode dropdown; in Vs Computer a "You play as: Cats / Dogs" dropdown; Cats and Dogs name boxes (the computer's box locks to "Computer"); red error line; Start / Cancel. Pops up when the app opens; notes an unfinished saved game if there is one | F3, F11, F10 |
| **"Are you sure?" dialog** | Shown when New Game is clicked mid-game; says the game will be thrown away and not recorded | F5 |
| **Results tab** | Player-name box + mode dropdown (All / Two Players / Vs Computer) filters, games table (Cats, Dogs, Mode, Result, Moves), Totals table (Player, Wins, Draws, Losses), Review button | F6, F7, F9 |
| **Review dialog** | Small board, Previous / Next, "Move 3 of 7", text move list with the current move highlighted | F8 |

## Navigation flow
- App opens → **New Game dialog** pops up → [Start] → Play tab (if the computer is Cats, it moves first) / [Cancel] → Play tab (keeps a saved unfinished game)
- Play tab → click a square → board + status update → (Vs Computer) computer answers → game ends → added to Results
- Play tab → [New Game] → if unfinished: **Are you sure?** → [Yes] → New Game dialog / [No] → keep playing
- Results tab → type a name / pick a mode → table filters → click a row → [Review] → **Review dialog** → [Previous] / [Next] → [Close]

## Errors and messages
Errors show as a **red line**: under the board on the Play tab, inside the New Game dialog, or under the Review button on the Results tab. (In Swing: a red `JLabel`.)

| When | Exact message |
|---|---|
| Click a square that's taken | That square is taken. Pick an empty square. |
| Click a square after the game ended | The game is over. Click New Game to play again. |
| Click the board before any game | Click New Game to start a game. |
| A name box is blank | Both players need a name. |
| A name contains `\|` | Names can't contain the \| character. |
| A human is named "Computer" (any capitals) | "Computer" is the computer player's name. Please pick a different name. |
| Same name twice (ignoring capitals) | The two players need different names. |
| Review with no game selected | Pick a game in the list first. |
| Filter matches nothing | No games match this filter. |
| No games yet | No games played yet. Finish a game and it shows up here. |

## Screenshots
![Play tab](images/prototype-play.png)
![Results tab](images/prototype-results.png)

## What I found clicking through
- **"The popups showed up all at once."** All three dialogs appeared on top of each other when the prototype opened. That was a bug in the prototype. Now only the New Game dialog pops up when the app opens. Design change: `MainWindow` opens the New Game dialog on start, and Cancel keeps a saved unfinished game.
- **"I wanted to be able to pick if you were either a dog or cat."** In Vs Computer the human was always Cats. Now the human picks Cats or Dogs, and Cats still move first, so the computer moves first if it's Cats. This changed the Vs Computer rule, F3 and checklist test #7 in the plan; `Arcade.checkNames` / `startNewGame` (new `humanSide` parameter) and a new `getComputerSide()` in the class design. Recorded as **D12** in `docs/decisions.md`.
- **"I wanted the results to be stored differently."** The prototype opened with made-up past games (including Computer games) that I never played, which looked like real history. Now it starts empty, and only games I finish show up. Sample games load only with a "Load sample games (for testing)" button. The real app will still ship a sample `data/records.txt` for the instructor, labeled as sample data in the README.
