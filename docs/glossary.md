# Glossary
<!-- Your project's own words, agreed once so you and Claude mean the same thing. Claude adds terms
during /grill-me. Format:

**Term**: one or two sentences saying what it IS.
_Avoid_: other words that mean the same thing (so we always use one name).
-->

**Side**: Cats or Dogs. Each player plays one side; Cats always move first.
_Avoid_: X/O, team, symbol (when you mean the side).

**Mode**: How a game is played: "Two Players" (two people on one laptop) or "Vs Computer" (one person against the computer).
_Avoid_: type, game type.

**Move**: One square claimed by one side, numbered in order (move 1, move 2, ...). The list of moves is the game's move history.
_Avoid_: turn (a turn is *whose* move it is), step.

**Current game**: The one game being played right now. It may be unfinished, and it is saved so it can be resumed.
_Avoid_: active game, session.

**Game record**: A finished game kept in the history: both player names, mode, result, and its full move list.
_Avoid_: match, result (on its own), log.

**Result**: How a finished game ended: Cats win, Dogs win, or draw.
_Avoid_: outcome, score.

**Square**: One of the 9 board spaces, numbered 0–8 in code (left to right, top to bottom). The board shows no numbers; the Review move list shows 1–9.
_Avoid_: cell, spot, tile.

**Arcade**: The manager class that owns the current game and the list of game records and enforces the app-wide rules.
_Avoid_: GameManager, controller.

**Totals**: Each player's count of wins, draws, and losses **for one mode**, calculated from the game records (each record counted once).
_Avoid_: score, stats, standings.

**Statistics**: The tab holding Game Results (the list of game records) and Player Totals. "Statistics" is only the tab's name; the numbers themselves are "totals".
_Avoid_: results tab, stats page.

**Level**: A player's level, 1 to 5, calculated from all their games in both modes (D22). It also sets how hard the computer plays against them: 1 = random, 5 = always smart.
_Avoid_: difficulty, rank.

**Level progress**: Wins minus losses against the computer since the player's last level-up (never below 0). Shown as a progress bar.
_Avoid_: XP, points, score.

**Play Again**: Start a new game with the same players, sides and mode.
_Avoid_: rematch, restart.

**Menu**: The top-right button that opens the New Game dialog (choose mode, then names).
_Avoid_: New Game button (old name).
