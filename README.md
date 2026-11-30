# Streak with Stakes

A Java command-line study tracker that makes you commit to a real consequence before the week starts, then holds you to it.

## The Problem

When students try to build a study habit, they often start strong and then fall off after missing a few days. Regular trackers only record that a day was missed, so skipping costs nothing. Consistent studying leads to better grades, and better grades open the door to better opportunities, so the habit is worth protecting.

Streak with Stakes fixes the "skipping is free" problem: before the week begins, you set a daily study goal, how many days you're allowed to miss, and a personal consequence. The tool tracks your daily check-ins and tells you when you're at your limit and when the consequence has been triggered.

## How It Works

You run one command at a time from the terminal:

- `commit` sets this week's rule (daily goal, allowed misses, consequence) and saves it to `data/commitment.csv`. The week starts on the day you commit.
- `done` checks you in for today by adding today's date to `data/checkins.csv`. A second check-in on the same day is blocked.
- `status` loads both files and shows your current streak, your longest streak, how many days you've missed this week, and one of: how many misses you have left, a warning that you're at your limit, or a message that the commitment is broken and the consequence is triggered.

A day only counts as a miss once it's over, so today never counts against you, and days before you made the commitment don't count either. If a data file is damaged, the program prints a message explaining how to fix it instead of crashing.

The code is split into four classes:

| File | Responsibility |
|---|---|
| `StreakWithStakes.java` | Reads the command, validates input, and prints results |
| `Storage.java` | Reads and writes the two CSV files |
| `StreakCalculator.java` | Streak, longest streak, and miss-count math |
| `Commitment.java` | Holds one week's rule |

![Streak with Stakes flowchart](docs/system_diagram.png)

*Diagram shows the original plan. The final code also validates `commit` input, checks that a commitment exists before `done`, shows the longest streak, and shows a message when a week is completed.*

## Tech Stack

- **Language:** Java (17 or newer)
- **Libraries:** `java.time` for date calculations and `java.nio.file` for reading and writing files, both from the Java standard library
- **Testing:** JUnit 5
- **Data storage:** CSV files in `data/` (`commitment.csv` for the weekly rule, `checkins.csv` for one date per check-in)
- **Data sources:** None; all input comes from the terminal
- **Tools:** Git, GitHub, and the terminal

## Setup and Running

Requires Java 17 or newer (check with `java -version`).

```bash
git clone https://github.com/dhruvm20/streaks-with-stakes.git
cd streaks-with-stakes
javac -d out src/*.java
java -cp out StreakWithStakes help
```

### Commands

```bash
java -cp out StreakWithStakes commit <minutesPerDay> <allowedMisses> "<consequence>"
java -cp out StreakWithStakes done
java -cp out StreakWithStakes status
java -cp out StreakWithStakes help
```

Put the consequence in quotes so spaces stay part of it. Allowed misses must be between 0 and 6.

### Example

Setting a commitment, checking in, and trying to check in twice:

```
$ java -cp out StreakWithStakes commit 30 2 "No Netflix this weekend"
Commitment saved for the week starting 2026-11-28:
  Study 30 min/day, up to 2 missed day(s).
  If you break it: No Netflix this weekend

$ java -cp out StreakWithStakes done
Checked in for 2026-11-28. Nice work.

$ java -cp out StreakWithStakes done
You already checked in today (2026-11-28).

$ java -cp out StreakWithStakes status
Week starting 2026-11-28: 30 min/day, 2 miss(es) allowed. Consequence: No Netflix this weekend
Current streak: 1 day
Longest streak: 1 day(s)
Misses this week: 0 of 2 allowed
You can miss 2 more day(s) this week.
```

Later in a week where too many days were missed:

```
$ java -cp out StreakWithStakes status
Week starting 2026-11-23: 30 min/day, 2 miss(es) allowed. Consequence: No Netflix this weekend
Current streak: 0 days
Longest streak: 1 day(s)
You haven't checked in today yet.
Misses this week: 3 of 2 allowed
COMMITMENT BROKEN. You missed 3 days, but only 2 were allowed.
Consequence triggered: No Netflix this weekend
```

Invalid input gets a clear message instead of a crash:

```
$ java -cp out StreakWithStakes commit abc 2 "No Netflix"
Daily goal and allowed misses must be whole numbers, like: commit 30 2 "No Netflix"
```

## Running the Tests

Download JUnit once, then compile and run the tests:

```bash
mkdir -p lib
curl -L -o lib/junit-platform-console-standalone.jar https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar
javac -d out src/*.java
javac -d out -cp out:lib/junit-platform-console-standalone.jar tests/*.java
java -jar lib/junit-platform-console-standalone.jar execute --class-path out --scan-class-path
```

The 14 tests cover streak and miss-count edge cases: no check-ins, checking in today vs. not yet, gaps, check-ins before the week started, the end of the week, and the longest streak.

## Roadmap

- [x] Set up repo, folder structure, and README
- [x] Read command from terminal and print usage for invalid input
- [x] `commit` saves the weekly rule to commitment.csv
- [x] `done` saves today's date to checkins.csv
- [x] Load saved data at startup and block duplicate check-ins
- [x] Calculate and display the current streak
- [x] Count misses and display weekly status
- [x] Show limit warning and broken-commitment message
- [x] Handle missing or bad files, and add JUnit tests
- [x] Feature: show longest streak in status (built on feature/longest-streak branch)

## Future Plans

- Track multiple habits
- Send a daily reminder to study
- Keep history across weeks
- Show monthly stats

## Eisenhower Matrix

[View the Eisenhower Matrix](docs/Eisenhower_Matrix_Streak_with_Stakes.pdf)

## Demo

[Video walkthrough](https://www.youtube.com/watch?v=xDO7dqOqxZs)
