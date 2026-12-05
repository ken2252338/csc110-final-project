# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: Cats always move first
**Decided:** In every game, the Cats player makes the first move.
**Why:** Simplest rule to code, test, and explain (like X always going first in classic tic-tac-toe).
**Other options:** Alternate who goes first each game; pick randomly.

## D2: A game abandoned with New Game is not recorded
**Decided:** Clicking New Game during an unfinished game asks "Are you sure?" and then throws that game away. Only completed games (win or draw) go in the history.
**Why:** The requirement asks for a record of *completed* games, and counting abandoned games would make win/draw/loss totals confusing.
**Other options:** Record it as "abandoned."

## D3: In Vs Computer mode the human is Cats and the computer is "Computer"
**Decided:** The human always plays Cats (so moves first). The computer plays Dogs under the name "Computer", and its results count in the totals like any player.
**Why:** One fixed setup means fewer cases to handle, and the Computer's record makes the stats more interesting.
**Other options:** Let the human pick a side; leave the Computer out of totals.
**Update:** the "human is always Cats" part was replaced by D12.

## D4: Auto-save after every move and every finished game
**Decided:** The app saves to `data/` automatically after each move and when a game ends. No Save button.
**Why:** Nothing is lost if the app crashes or is closed, and the "close and reopen" demo works without remembering to click Save.
**Other options:** A Save button; save only when the window closes.

## D5: Player names are trimmed and matched ignoring capitals
**Decided:** Names have extra spaces removed and are compared ignoring upper/lower case ("kendra" = "Kendra "). Blank names are rejected, both players can't share a name, and a human can't use the name "Computer".
**Why:** Otherwise one typo in capitals would split a player's record into two and make the totals wrong.
**Other options:** Exact-match names.

## D6: Results filter = player name AND mode, together
**Decided:** The results list has a player-name box and a mode dropdown (All / Two Players / Vs Computer) that work at the same time. A game matches the name if either player's name starts with what's typed, ignoring capitals ("ke" finds Kendra), so the list narrows as you type. Name suggestions (D19) also appear only once you start typing.
**Why:** Covers both "filter by player" and "filter by mode" from the requirement with one simple loop.
**Other options:** Only one filter at a time.

## D7: Review a game by stepping through moves on the board
**Decided:** Reviewing a past game shows an empty board with Previous / Next buttons that replay the moves one at a time, plus a text list of the moves.
**Why:** Reuses the board drawing and is clear in the demo. Fallback if time runs short: text list only.
**Other options:** Text list only.

## D8: Model methods report problems by returning a String message
**Decided:** Methods that can fail (like `tryMove`, `startNewGame`) return `""` when everything is OK, or an error message (e.g. "That square is taken") for the UI to show.
**Why:** We haven't learned exceptions yet, and keeping the message text in the model means it can be tested.
**Other options:** Return true/false and ask for the message with a second method.

## D9: Squares are numbered 0–8 in code and in the save file
**Decided:** Squares are 0–8, left to right and top to bottom, matching the array indexes. The move list on screen adds 1, so people see 1–9.
**Why:** Arrays start at 0, so this causes fewer off-by-one bugs.
**Other options:** 1–9 everywhere; row + column.

## D10: Totals show the first spelling of a player's name
**Decided:** If "Kendra" and "kendra" both appear in the records, their totals are combined and shown under whichever spelling appears first.
**Why:** It's the simplest find-or-create loop: keep the first `PlayerTotals` made for that name.
**Other options:** Most recent spelling; all lowercase.

## D11: Two save files, and only the moves are saved
**Decided:** `data/records.txt` holds one finished game per line and `data/current.txt` holds the unfinished game (empty if there isn't one). Each game is saved as its names, mode, result and move list. The board isn't saved: loading replays the moves. Names can't contain `|`, since that character separates the fields.
**Why:** One line format per file keeps the load code simple. Rebuilding the board by replaying moves uses the same rules as playing, so a loaded game can't end up in an impossible state.
**Other options:** One file with `RECORD|`/`CURRENT|` line prefixes; save the board squares too.

## D12: In Vs Computer the human picks Cats or Dogs
**Decided:** The New Game dialog lets the human choose to play Cats or Dogs against the computer. The computer gets the other side and the name "Computer". Cats still always move first (D1), so if the human picks Dogs, the computer makes the first move as soon as the game starts.
**Why:** Players wanted to choose their side (found while clicking through the prototype). Keeping "Cats first" means turn order and the save format don't change.
**Other options:** Human always Cats (old D3); whoever is human moves first (would break D1 and need "who started" saved).

## D13: New Game asks for the mode first, then names
**Decided:** The New Game dialog has two steps. Step 1 only asks "How do you want to play?" (Two Players / Vs Computer). Step 2 asks for names (and Cats or Dogs in Vs Computer) and has a Back button.
**Why:** The student wanted the very first choice to be the mode, so the name boxes make sense for the chosen mode.
**Other options:** One dialog with a mode dropdown (old prototype).

## D14: "Menu" button top right, plus "Play Again"
**Decided:** The New Game button became **Menu** (top right of the window, opens the D13 dialog). A new **Play Again** button starts a fresh game with the same players, sides and mode, no dialog. Both ask "Are you sure?" if the current game is unfinished (D2 still applies).
**Why:** Players usually want a rematch; Menu is only needed to change players or mode.
**Other options:** Swap sides on Play Again (not chosen yet; Cats still first, D1).

## D15: The computer gets harder per player (5 levels)
**Decided:** Each human player has a computer level, 1 to 5, starting at 1. Against the computer a win is +1 progress, a loss is −1 (never below 0), a draw is 0. Reaching the target moves up a level and progress restarts at 0: **10 for every level** (`WINS_NEEDED = {0, 10, 10, 10, 10}`; changed from 10/13/15/15). Leveling up shows a "Level Up!" message like "You Win!" (right after it) and earns 5 bonus coins. Levels never go down. Level 1 = random moves; each level adds a 25% chance of a smart move (win, else block, else center, else a corner); level 5 is always smart. The level is **calculated by replaying the player's Vs Computer records in order**, so nothing new is saved. **Update (D22):** the level now counts games from both modes.
**Why:** Keeps winning interesting. Calculating from records (like totals) means the save format doesn't change and the level can't get out of sync.
**Other options:** Losses can drop a level (rejected); draws count +1 (rejected); unbeatable minimax at level 5 (too far beyond CSC110 to explain).

## D16: Totals are kept separately per mode
**Decided:** Wins/draws/losses are calculated separately for Two Players and Vs Computer. Within a mode, one name = one player whether they played Cats or Dogs (names matched ignoring capitals, D5).
**Why:** Beating a friend and beating the computer are different achievements; mixing them hides both.
**Other options:** One combined total (old design).

## D17: Statistics tab with two inner tabs
**Decided:** The Results tab is renamed **Statistics** and holds two inner tabs: **Game Results** (filters, games list, Review) and **Player Totals** (Two Players totals and Vs Computer totals tables). The Review dialog has no ✕ (Close only) and its board can't be clicked.
**Why:** The page was crowded; splitting it gives the games list and totals room. In Swing it's a `JTabbedPane` inside a `JTabbedPane`.
**Other options:** Everything on one page (old prototype).

## D18: Look and feel: green-field theme, pet pictures, bigger board
**Decided:** A calm green/cream color scheme. Taken squares show a picture (orange tabby cat, doberman dog) instead of text; empty squares show nothing (no numbers). The board is bigger and the side boxes smaller. The real app loads `cat.png` and `dog.png` from a new `images/` folder with `ImageIcon`.
**Why:** The student found the plain look boring and the bright theme clashing. Pictures are clearer than words on the board.
**Other options:** Text "Cat"/"Dog" on the squares (fallback if images cause trouble).
**Note:** `images/` is a new top-level folder next to `src/`, `test/`, `data/`. This is the only change to the layout rule.

## D19: Name suggestions while typing
**Decided:** The name boxes suggest names that already have saved games (any mode), matched by the start of the name ignoring capitals, never "Computer". Picking one uses the saved spelling. In Swing: an editable `JComboBox` filled from `Arcade.knownNames()`.
**Why:** Avoids typos that would split a player's totals and level (D5, D15).
**Other options:** Live-filtering popup like the prototype (harder in Swing).

## D20: Win message, extra polish is optional
**Decided:** When a human wins, "You Win!" (Vs Computer) or "<name>, You Win!" (Two Players) appears over the board and disappears after 3 seconds on its own. No message when the computer wins or on a draw. Confetti and the fade are **Could** items; the basic version is a label hidden by a Swing `Timer`. The Computer Level box shows a `JProgressBar` instead of a "4/13" fraction.
**Why:** Fun feedback without an OK click; confetti/fade need custom drawing that is hard to explain, so they come last.
**Other options:** A `JOptionPane` with an OK button (simplest fallback).

## D21: Coins and an avatar/hat store, with coins calculated, not stored
**Decided:** Every win (any mode, either side) earns that player 5 coins. A player's coins = 5 × their wins + 5 × levels gained against the computer − the prices of the items they bought, **calculated** from `records.txt` plus their profile, like totals (D16) and levels (D15). Each player has a `PlayerProfile`: items bought, a cat avatar, a dog avatar, and a hat (option 1: the board shows the avatar for the side they play). Free defaults: Orange Tabby and Doberman. Avatars cost 10, hats 5. Buy / Wear / Take off live in `Arcade` and only touch the named player's profile. The Store tab's "Who's shopping?" dropdown lists the current game's humans first, then every other saved player, so players can shop without starting a game (the New Game dialog has a "Go to Store" button). **Update:** this replaced "only the current game's players"; with no passwords, anyone at the laptop can pick any name (honor system).
**Update 2:** "Computer" is also in the dropdown: it owns every item for free (it never buys), and anyone can change its avatars and hat. The Store **can't be opened while a game is in progress**: a red note ("You can't access the Store until you finish this game.") shows for about 4 seconds and fades away. The board and the sitting cat and dog in the Play tab's bottom-right corner use the two players' looks **saved when the game starts**; Store changes only appear once a new game starts. Profiles are saved in `data/players.txt` (missing line = defaults, so old saves still load). **Could** priority.
**Why:** Calculating coins means a win can't pay twice and coins can't drift. One name = one profile (ignoring capitals, D5) keeps players separate. Limiting shoppers to the current game's players is the simplest protection without passwords.
**Other options:** Store a coin number per player (can drift); one avatar only (wrong picture when playing the other side); PINs (more work).

## D22: One shared level per player, counted from both modes
**Decided:** A player's level (D15) now counts **all** their games, Two Players and Vs Computer, with the same rules (win +1, loss −1 not below 0, draw 0, 10 to level up). The same level still sets how smart the computer plays. The Play tab shows a **Level** box at the top of the side panel for each human player (one in Vs Computer, two in Two Players): name, "Level N" and the progress bar. A level-up in either mode gives +5 coins and a "<name>, Level Up!" message. Also from this round: the sitting cat and dog show on the Statistics tab too (not the Store), and the Store's "Who's shopping?" box can be typed in or picked from (editable `JComboBox`), with Computer always first in the list.
**Why:** The student wants Two Players games to count toward progress too, and one level per name is simpler than two.
**Other options:** A separate level per mode (rejected: the student preferred one shared level). Note: winning against a friend now also makes the computer play smarter.

## D23: Save Game (one paused game), game-over popups, flashing Play Again, darker theme
**Decided:** A **Save Game** button on the Play tab pauses the current game: it is put aside and the board clears. Only **one** saved game exists; saving again replaces it. The Menu (New Game) dialog shows "Resume saved game" with its players, and resuming brings back the **same players, names, moves, levels-at-start and looks**. You can't save before the first move or while the computer is thinking. The **Store stays locked** while a game is saved (same red note). Game-over popups now cover every ending and fade in/out like "You Win!": **"Draw!"** in neutral gray-brown with no confetti (both modes), and **"You Lose!"** in slate blue under a rain cloud with falling rain (Vs Computer, computer wins). **Play Again flashes** gold while the game is over. Theme: greens unchanged; the cream backgrounds (window, tab bar, dialogs) are darker so the light boards, cards and boxes stand out. The blue boxes behind store pictures are gone.
**Why:** The student wants to pause a game and come back to it, and clearer feedback when a game ends.
**Other options:** Several saved games in a list (more to build); a Resume button on the Play tab (the student chose the Menu dialog); letting the Store open while a game is saved (rejected by the student).
**Update:** While a game is saved and no other game is being played, the Save Game button reads **Resume Game** and opens the same Menu popup with "Resume saved game". Store pictures sit on a deep sage square (`#5f7d68`) so white, gray and black items stand out.

## D24: The prototype's own drawings are the game's pictures
**Decided:** The prototype draws every picture in SVG code (10 avatars, 5 hats, the sitting bodies, the paw, the rain cloud). Chrome was used once to turn exactly those drawings into PNG files in `images/` (`face_<id>.png`, `hat_<id>.png`, `body_<id>.png`, `paw.png`, `cloud.png`). Java puts them together the same way the prototype did (`Pictures.drawAvatar`: face shrunk to 80% under a hat; sitting pet = body + head). The bouncing ball uses 61 points measured along the prototype's bounce path (`TitlePanel.BALL_X/BALL_Y`).
**Why:** The student wants the game to look like their prototype, with their own art and no replacements. Swing can't show SVG without an outside library, and libraries aren't allowed.
**Other options:** Redraw the art in Java code (it would not be the student's art); add an SVG library (against the rules).

## D25: The computer's move is a separate Arcade method, played half a second later
**Decided:** `Arcade.playMove` plays only the human's move. `Arcade.isComputersTurn()` / `playComputerMove()` play the computer's reply, and `MainWindow` calls them from a 0.5-second `Timer`, like the prototype. `playMove` refuses clicks while it's the computer's turn.
**Why:** The prototype shows the human's piece first, then the computer "thinks". The rule (which square, when) still lives in the model and is tested.

## D26: Build every planned feature (Must, Should and Could) to match the prototype
**Decided:** At the student's request, after F2/F3 the rest of the plan was built in one go: all Must and Should features, and the Could features shown in the prototype (Store with coins, Save Game, confetti / rain cloud, sitting pets, bouncing ball, "Load sample games" button). `GameStore` takes a folder name (`"data"` in the app) so the save/load test uses its own folder and never touches real saves. Extra UI classes: `Theme` (colors/fonts), `Pictures`, `TitlePanel`, `PetsPanel`, `PlayPanel`, `StorePanel`, `Overlay` (pop-ups and fading notes drawn on the window's glass pane).
**Why:** The student asked for a finished game that looks and works like the prototype, without stopping for approval at each feature.
**Not copied exactly:** dialog title bars are normal Windows title bars (not the prototype's green ones). Name boxes filter their drop-down list as you type (only saved names starting with the typed letters), and a name typed without picking is still matched to the saved name ignoring capitals (`Arcade.startNewGame`). Whole names only: "Sam" never turns into "Samantha".

## D27: Load sample games never adds the same game twice
**Decided:** `Arcade.addSampleRecords()` skips a sample game if the exact same game (players, mode, result, squares in order) is already in the history, checked with `GameRecord.isSameGameAs`. If nothing new was added, the Statistics tab shows "The sample games are already loaded." in its red message line.
**Why:** Found while writing Known issues: every click added the 7 games again, and because totals, levels and coins are calculated from the records, those went up too. The student chose to fix it instead of just listing it.
**Other options:** Remember a "samples loaded" flag (it would also need saving, more code); remove the button (the student didn't want features removed).
