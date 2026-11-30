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
