# Project Proposal
<!-- Fill with /proposal. Due date: see docs/reference/deliverables.md. Write in your own voice. -->

**Name:** Kendra Collins
**Project:** Arcade Game (Tic-tac-toe)
**App name:** Cats vs Dogs Tic-Tac-Toe <!-- placeholder: change if you want a different name/theme -->
**Repo link:** https://github.com/ken2252338/csc110-final-project

## My idea in two sentences
My app is a tic-tac-toe game for two friends sharing one laptop, or one player against the computer.
It keeps a record of every finished game so you can see who's winning, look back at a game's moves, and pick up an unfinished game later.

## My twist / theme
Instead of X and O, the players are **Cats vs Dogs**: each side has its own symbol and color on the board.
The theme only changes how it looks; the rules are normal tic-tac-toe.

## Requirements checklist
Official requirements for the Arcade Game (tic-tac-toe), from `docs/reference/project-ideas.md`:
- [ ] Correct rules and visible game state: legal moves only, alternating turns, row/column/diagonal wins, and draws
- [ ] Two modes: two local players **and** a computer opponent that makes legal moves (random is OK)
- [ ] Restarting a game without deleting past results
- [ ] A record of completed games: player names, mode, result, and move history
- [ ] Filter past results by player or by mode
- [ ] Review a past game's moves
- [ ] Calculated win/draw/loss totals, counting each completed game only once
- [ ] Save and reopen the unfinished game and past results, with everything needed to resume the next move
- [ ] Data stored in classes/objects and `ArrayList`s, and kept consistent when things change
- [ ] Bad input rejected with clear messages (e.g. clicking a taken square, blank player name)

## The 60-second demo I imagine
Two friends sit at one laptop and type their names. They play a game, and when someone gets three in a row
the app announces the winner and the scoreboard goes up by one. I open the results list, filter it to one player,
and click a game to review its moves. Then I start a new game, play a couple of moves, close the app, reopen it,
and the game is right where we left off.

## One stretch goal (if time allows)
A "smart" computer opponent that takes a winning move or blocks yours when it can, instead of picking a random square.

## My biggest worry
Understanding the Swing GUI code well enough to explain it, and explaining my code in the Q&A.
