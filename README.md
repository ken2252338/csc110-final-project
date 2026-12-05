# Cats vs Dogs Tic-Tac-Toe

A Java Swing tic-tac-toe game where Cats play Dogs, against a friend on the same laptop or against the computer,
with saved history, statistics, game replays and a Store.

![Screenshot of the Play tab](docs/images/screenshot.png)

## How to run
Requires Java 21 or newer. No other installs.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh` (24 JUnit tests)

Sample data ships in `data/`: 23 finished games and 5 player profiles, so Statistics and the Store have data right away.

## Features
- **Two modes:** Two Players on one laptop, or Vs Computer (you choose Cats or Dogs; Cats always go first)
- **Correct rules:** legal moves only, alternating turns, row / column / diagonal wins and draws, with the winning line highlighted
- **Computer opponent** that gets smarter as you level up (win → block → center → corner)
- **Statistics:** every finished game recorded once, filtered by player name and mode, plus win/draw/loss totals per mode
- **Review:** replay any past game move by move
- **Saving:** saves automatically after every move; close the app and continue the unfinished game later. **Save Game** pauses one game to resume from the Menu
- **Levels 1–5, coins and a Store:** buy and wear cat/dog avatars and hats
- **Clear messages** for bad input: taken squares, blank or duplicate names, not enough coins
- Animated title, confetti on "You Win!", a rain cloud on "You Lose!"

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md)
- [Decisions](docs/decisions.md) · [Glossary](docs/glossary.md) · [Study guide](docs/study-guide.md)

Built for CSC110 by Kendra Collins, with Claude Code as a pair programmer.
