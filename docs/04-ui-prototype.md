# UI Prototype
<!-- Filled with /ui-prototype. Due Mon Nov 30. The clickable prototype is docs/prototype/index.html (open it in a browser). -->

**Open the prototype:** `docs/prototype/index.html` (Windows: `start docs\prototype\index.html`)

## Screens
| Screen | What's on it | Requirements |
|---|---|---|
| **Main window** | Green-field theme. Tabs **Play** and **Statistics**, **Menu** button in the top right | — |
| **Play tab** | Big 3×3 board: taken squares show an orange tabby cat or a doberman picture, empty squares are blank (no numbers). Status line ("Cats turn: Kendra", "It's a draw!"), winning squares outlined. Small side boxes: Level at the top (one per human player: name, "Level 2" + progress bar; D22), Game (mode, names, moves, **Play Again**, **Save Game** / **Resume Game**), Scoreboard (current mode only). The sitting cat and dog also show on the Statistics tab (not the Store) | F1, F2, F4, F5, F9, F11, F12, F13 |
| **Game-over messages** | Big text over the board that fades in and out by itself in 3 seconds: "You Win!" (Vs Computer) or "Kendra, You Win!" (Two Players) with confetti; "Draw!" in gray-brown (both modes); "You Lose!" under a rain cloud when the computer wins. Play Again flashes until a new game starts | F15 |
| **New Game dialog (Menu)** | Step 1: "How do you want to play?" Two Players / Vs Computer / Cancel. Step 2: the chosen mode, "You play as: Cats / Dogs" in Vs Computer, Cats and Dogs name boxes with a drop-down of saved names (the computer's box locks to "Computer"), the player's computer level, red error line, Back / Start / Cancel. Pops up when the app opens | F3, F10, F11, F14 |
| **"Are you sure?" dialog** | Shown when Menu or Play Again is clicked mid-game; says the game will be thrown away and not recorded | F5 |
| **Statistics tab → Game Results** | Player-name box + mode dropdown filters, games table (Cats, Dogs, Mode, Result, Moves), Review button, Load sample games (prototype only) | F6, F7 |
| **Statistics tab → Player Totals** | Two tables side by side: Two Players totals and Vs Computer totals (Player, Wins, Draws, Losses) | F9 |
| **Review dialog** | Small board (not clickable), Previous / Next, "Move 3 of 7", text move list with the current move highlighted, Close (no ✕) | F8 |

## Navigation flow
- App opens → **New Game dialog** step 1 → pick a mode → step 2 → [Start] → Play tab (if the computer is Cats, it moves first) / [Back] → step 1 / [Cancel] → Play tab (keeps a saved unfinished game)
- Play tab → click a square → board + status update → (Vs Computer) computer answers → game ends → "You Win!" / "Draw!" / "You Lose!" → added to Statistics
- Play tab → [Save Game] → board clears, button becomes [Resume Game] → New Game dialog → [Resume saved game] → same game back
- Play tab → [Play Again] → if unfinished: **Are you sure?** → same players and mode, fresh board
- [Menu] → if unfinished: **Are you sure?** → New Game dialog step 1
- Statistics → Game Results → type a name / pick a mode → table filters → click a row → [Review] → **Review dialog** → [Previous] / [Next] → [Close]
- Statistics → Player Totals → read the two tables

## Errors and messages
Errors show as a **red line**: under the board on the Play tab, inside the New Game dialog, or under the Review button on Game Results. (In Swing: a red `JLabel`.)

| When | Exact message |
|---|---|
| Click a square that's taken | That square is taken. Pick an empty square. |
| Click a square after the game ended | The game is over. Click Play Again, or Menu to change players. |
| Click the board before any game | Click Menu to start a game. (Play Again before any game opens the New Game dialog instead.) |
| A name box is blank | Both players need a name. |
| A name contains `\|` | Names can't contain the \| character. |
| A human is named "Computer" (any capitals) | "Computer" is the computer player's name. Please pick a different name. |
| Same name twice (ignoring capitals) | The two players need different names. |
| Review with no game selected | Pick a game in the list first. |
| Filter matches nothing | No games match this filter. |
| No games yet | No games played yet. Finish a game and it shows up here. |

## Screenshots
Retaken Nov 30 after the fifth round below (sample games loaded plus three extra Kendra wins; Kendra bought the Siamese and the Top Hat).
![Play tab](images/prototype-play.png)
![Statistics tab](images/prototype-results.png)
![Store tab](images/prototype-store.png)

## What I found clicking through
- **"The popups showed up all at once."** All three dialogs appeared on top of each other when the prototype opened. That was a bug in the prototype. Now only the New Game dialog pops up when the app opens. Design change: `MainWindow` opens the New Game dialog on start, and Cancel keeps a saved unfinished game.
- **"I wanted to be able to pick if you were either a dog or cat."** In Vs Computer the human was always Cats. Now the human picks Cats or Dogs, and Cats still move first, so the computer moves first if it's Cats. This changed the Vs Computer rule, F3 and checklist test #7 in the plan; `Arcade.checkNames` / `startNewGame` (new `humanSide` parameter) and a new `getComputerSide()` in the class design. Recorded as **D12** in `docs/decisions.md`.
- **"I wanted the results to be stored differently."** The prototype opened with made-up past games (including Computer games) that I never played, which looked like real history. Now it starts empty, and only games I finish show up. Sample games load only with a "Load sample games (for testing)" button. The real app will still ship a sample `data/records.txt` for the instructor, labeled as sample data in the README.

### Second round (Nov 30)
- **The first popup should only ask the mode.** New Game is now two steps: mode first, then names. → **D13**, F3.
- **No numbers on the squares**, and **pictures instead of the words Cats/Dogs** (orange tabby, doberman). The plain look was boring; a bright theme clashed, so I chose a green-field theme. Board bigger, side boxes smaller. → **D18**, F13 (needs `images/cat.png`, `images/dog.png`).
- **The computer should get harder as a player beats it.** Five levels per player, 10 / 13 / 15 / 15 net wins to move up, losses subtract progress, levels never drop, shown as a progress bar in its own box. → **D15**, F12, new `PlayerLevel` class.
- **Keep scores separate for Two Players and Vs Computer**, but one name = one player whether Cats or Dogs. → **D16**, `calculateTotals(mode)`.
- **New Game → "Menu" in the top right, plus "Play Again"** to keep the same mode and players. → **D14**, F5, `Arcade.playAgain`.
- **"You Win!" with confetti, fading by itself** instead of an OK box. → **D20**, F15 (confetti/fade are Could).
- **Suggest saved names while typing**, ignoring capitals. → **D19**, F14, `Arcade.knownNames`.
- **Review: no ✕, board not clickable**, and **Results → Statistics with Game Results / Player Totals tabs**. → **D17**, F7–F9.

### Third round (Nov 30): title and Store
- **Title is just "Tic-Tac-Toe", big, with paw prints for the hyphens.** I tried letters with ears and furry letters and didn't like either.
- **Coins and a Store tab** (+5 coins per win; 5 cat avatars, 5 dog avatars at 10 coins, 5 hats at 5 coins; Buy / Wear / Take off; hats show on the avatars on the board). Big "Who's shopping?" box (type a name or pick from the ▼ list, Computer always first; D22), then Dogs / Cats / Hats sections, each on one row; owned items say "Already Purchased" and can't be bought again. Any saved player can shop, even with no game started ("Go to Store" in the New Game dialog). → **D21**, F16 (Could).
- **The ✕ on pop-ups works**, the fake window buttons are gone, and **Play Again with no game** opens the New Game dialog.

### Fourth round (Nov 30): polish, Computer looks, levels
- Statistics name search and the name suggestions narrow as you type ("starts with", ignoring capitals); suggestions only appear once you type. → D6, D19.
- Coins show in the Play tab's Scoreboard; Store top bar fits on one line; bigger Flower Crown.
- A bouncing ball with a dotted trail next to the title, and a full-body cat and dog sitting in the Play tab's bottom-right corner (Could items).
- The Store has a **Computer** choice: everything free, anyone can change its look. The Store **can't be opened during a game** (red note that fades away). The board and the sitting pets only change looks when a **new game starts**. → D21.
- **10 wins for every level**, a **"Level Up!"** message like "You Win!", and **+5 bonus coins** per level. → D15, D21.
- Status line reads "Cats turn: Kendra" (no apostrophe).
- Considered and kept: coins for Two Players wins too, and Review showing each player's current look.

### Fifth round (Nov 30): game over, Save Game, contrast
- **Play Again flashes** gold while the game is over, so it's clear what to do next. → D23, F15.
- **"Draw!"** (neutral gray-brown, no confetti, both modes) and **"You Lose!"** (slate blue under a rain cloud with falling rain) fade in and out like "You Win!". → D23, F15 (rain is Could).
- **Save Game** pauses the game and clears the board; the button then reads **Resume Game**, which opens the Menu popup with "Resume saved game". It comes back with the same players, names, moves and looks. One saved game at a time; the Store stays locked while a game is saved. → D23, F17 (Could), `Arcade.saveGame` / `resumeSavedGame`, `data/saved.txt`.
- **More contrast:** the cream backgrounds (window, tabs, dialogs) are darker, greens unchanged. The blue boxes behind Store pictures became a **deep sage** square, so white, gray and black items stand out; the Husky changed to light gray to stand out on it.
