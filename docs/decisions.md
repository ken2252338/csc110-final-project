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
**Decided:** The results list has a player-name box and a mode dropdown (All / Two Players / Vs Computer) that work at the same time. A game matches the name if either player has it.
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
