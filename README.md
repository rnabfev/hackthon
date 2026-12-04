# DebugProject_7 — Sports Scheduler

A Java console application and JUnit 4 test suite for managing sports games, players, and day-wise schedules (`schedular` package).

---

## Project Structure

```text
DebugProject_7/
├── src/
│   ├── schedular/
│   │   ├── DayAlreadyScheduledException.java
│   │   ├── DaySchedule.java
│   │   ├── Game.java
│   │   ├── GameAlreadyExistsException.java
│   │   ├── InvalidGameException.java
│   │   ├── Player.java
│   │   ├── PlayerAlreadyExistsException.java
│   │   ├── Schedular.java
│   │   ├── SchedularClient.java
│   │   └── UserInput.java
│   └── test/
│       ├── TestAddGame.java
│       └── TestDispalyMethods.java
└── bin/
```

---

## Debugging Report & Full Changelog

### 1. `src/schedular/Game.java`
* **Missing `hashCode()`:** `HashSet<Game>` and `HashMap<Game, ...>` did not treat games with the same `gameName` (even with different `noOfPlayers`) as equal, allowing duplicate games to be stored.
* **Unsafe `equals(Object)`:** Performed an unchecked cast `(Game) o` and called `gameName.equals(...)` without `instanceof` or `null` checks.
* **Fixes applied:**
  * Implemented `hashCode()` based on `gameName`.
  * Updated `equals(Object)` with reference equality, `instanceof Game`, and `null`-safe `gameName` comparison.

### 2. `src/schedular/Player.java`
* **Raw `Comparable` compilation error:** Declared `implements Comparable` while implementing `compareTo(Player p)` instead of `compareTo(Object)`, breaking compilation of `Player.java` and `Collections.binarySearch(players, p)` in `Schedular.java`.
* **Missing constructor:** `Schedular.displayPlayerwiseSchedule` calls `new Player(name)`, which did not exist.
* **Constructor parameter-shadowing bug:** `Player(String playerName, ArrayList<Game> games)` executed `playerName = playerName;` and `games = games;`, leaving `this.playerName` as `null` and `this.games` empty.
* **Missing `equals(Object)` and `hashCode()`:** `HashSet<Player>` uniqueness and `players.contains(new Player(name))` failed (the previously commented-out `equals` checked games instead of `playerName`).
* **Fixes applied:**
  * Updated class signature to `implements Comparable<Player>`.
  * Added `public Player(String playerName)`.
  * Fixed `Player(String, ArrayList<Game>)` to assign `this.playerName = playerName` and `this.games = games` (when non-null).
  * Implemented `hashCode()` and `equals(Object)` based on `playerName`, and made `compareTo(Player)` `null`-safe.

### 3. `src/schedular/DaySchedule.java`
* **Missing `equals(Object)` and `hashCode()`:** `days.contains(new DaySchedule(name))` in `Schedular.displayDaywiseSchedule` always returned `false`, and `HashSet<DaySchedule>` could not deduplicate days by `dayName`.
* **Unsafe `compareTo(DaySchedule)`:** Assumed `dayName` was always non-null.
* **Fixes applied:**
  * Implemented `hashCode()` and `equals(Object)` based on `dayName`.
  * Made `compareTo(DaySchedule)` `null`-safe.

### 4. `src/schedular/InvalidGameException.java`
* **Restricted constructor visibility:** Constructor `InvalidGameException(String)` was package-private.
* **Fix applied:** Changed constructor visibility to `public`.

### 5. `src/schedular/Schedular.java`
* **Uninitialized `gamePlayerMap`:** Field was left `null`, causing `NullPointerException` in `addPlayer`, `displayGamewiseSchedule`, and `displayDaywiseSchedule`.
* **`addGame` ignored duplicates:** Did not check `!games.add(g)` to throw `GameAlreadyExistsException`, and returned `null`.
* **`addSchedule` terminated JVM & dropped state:**
  * Called `System.exit(1)` when a game was missing instead of throwing `InvalidGameException`.
  * Created a `TreeSet<DaySchedule>` when `gameDayMap.get(g)` was `null`, but never put it back into `gameDayMap` or added `d` to it.
  * Never added `d` to `days` or `dayNameScheduleMap` (leaving `days` empty and causing `NullPointerException` on `getDayNameScheduleMap().get(...)`).
* **`addPlayer` corrupted state & skipped uniqueness:**
  * Added the player to `players` *before* throwing `InvalidGameException` for unknown games.
  * Had its `players.add(p)` / `PlayerAlreadyExistsException` check commented out, so valid players were never stored and duplicate players were never rejected.
  * Created a `TreeSet<Player>` when `gamePlayerMap.get(g)` was `null`, but never put it into `gamePlayerMap` or added `p` to it.
  * Allowed duplicate `Game` entries in a player's `games` list when the same game appeared multiple times in `gameNames`.
* **`displayGamewiseSchedule` printed `"null"`:** When `g == null`, appended `g + " is not part of the Schedule."` instead of `gameName`.
* **Null/missing-entry formatting & lookup safety:** `searchDay`, `searchGame`, `displayPlayerwiseSchedule`, and `displayDaywiseSchedule` lacked null guards for keys and unscheduled/unassigned maps.
* **Fixes applied:**
  * Initialized `gamePlayerMap = new HashMap<Game, TreeSet<Player>>()`.
  * Updated `addGame` to throw `GameAlreadyExistsException` when `!games.add(g)` and return `"SUCCESS"`.
  * Rewrote `addSchedule` to validate all `gameNames` before mutating state (throwing `InvalidGameException` on unknown games), throw `DayAlreadyScheduledException` if no new games were added, and update `days`, `dayNameScheduleMap`, and `gameDayMap`.
  * Rewrote `addPlayer` to check `PlayerAlreadyExistsException` upfront, validate all games before mutating state, deduplicate `playerGames`, add the player to `players`, and populate `gamePlayerMap`.
  * Fixed `displayGamewiseSchedule` to report `gameName` when a game is missing and added a leading newline before `"No player plays this game..."`.
  * Added `null`-safe key comparisons in `searchDay` and `searchGame`, and fallback text in `displayPlayerwiseSchedule` (`"no scheduled days"`) and `displayDaywiseSchedule` (`"no players"`) when maps have no entries for a game.

### 6. `src/schedular/SchedularClient.java`
* **Loop variable reuse bug:** `acceptPlayerDetails` reused the outer loop variable `i` in the inner game loop (`for (i = 0; i < nog; i++)`), corrupting outer iteration when adding multiple players.
* **Negative array size crash:** Entering a negative count for games per day or games per player caused `NegativeArraySizeException` at `new String[nog]`.
* **Exit status:** Menu option `7` exited with `System.exit(1)` instead of `0`.
* **Fixes applied:**
  * Changed the inner loop counter in `acceptPlayerDetails` to `int j`.
  * Extracted `readNonNegativeInt()` and used it for game counts in `acceptDayDetails` and `acceptPlayerDetails`.
  * Changed menu option `7` to `System.exit(0)`.

### 7. `src/schedular/UserInput.java`
* **Scanner lifecycle & input buffering bug:** Created a new `Scanner(System.in)` on every call (and inside the `getInt()` retry loop), discarding buffered/piped input and leaving unread tokens/newlines on invalid input.
* **Fixes applied:**
  * Replaced per-call `Scanner` instances with a shared `private static final Scanner sc = new Scanner(System.in)`.
  * Updated `getInt()` to read via `Integer.parseInt(sc.nextLine().trim())` and catch `NumberFormatException`.

---

## How to Build & Run

### Compile and Run the CLI Application
```powershell
javac -d DebugProject_7\bin DebugProject_7\src\schedular\*.java
java -cp DebugProject_7\bin schedular.SchedularClient
```

### Compile and Run the JUnit 4 Tests
*(Replace the `junit4.jar` path below with the location of JUnit 4 on your system if different.)*

```powershell
javac -Xlint:unchecked -cp "C:\Program Files\Android\Android Studio\lib\junit4.jar" -d DebugProject_7\bin DebugProject_7\src\schedular\*.java DebugProject_7\src\test\*.java
java -cp "DebugProject_7\bin;C:\Program Files\Android\Android Studio\lib\junit4.jar" org.junit.runner.JUnitCore test.TestAddGame test.TestDispalyMethods
```

---

## Verification Results

* **Compiler:** `javac -Xlint:unchecked` succeeded with **0 errors and 0 warnings**.
* **JUnit 4 Suite (`test.TestAddGame`, `test.TestDispalyMethods`):** **OK (13 tests)**.
  * Note: `TestAddGame.java` was kept unchanged (`testUniqueNotByNOPAddGame` is `@Ignore`d, and `testAddPlayerUniquenessWithSameGame` / `testAddPlayerUniquenessWithDifferentGames` are unannotated methods, also verified separately via `jshell`).
* **CLI End-to-End Flow:** Verified `schedular.SchedularClient` with piped input for invalid integer recovery, negative-count guard, adding games/players/schedules, displaying gamewise/playerwise/daywise schedules (both existing and non-existing), and exiting with code `0`.

