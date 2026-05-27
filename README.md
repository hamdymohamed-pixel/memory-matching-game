# Memory Matching Game - JavaFX Final Project

A JavaFX visual application for Programming II. The player logs in, plays a 4x4 memory matching game, and the application saves user accounts and personal high scores on the local drive.

## Required Features Covered
- Basic application functions: playable memory matching game, timer, score, moves, win/loss, restart.
- Authentication: user registration, login, and logout.
- File processing: user accounts and high scores are saved locally in `user.home/.memory-matching-game/users.dat`.
- Presentation and report: included in the final submission ZIP.

## How to Run in IntelliJ IDEA
1. Open IntelliJ IDEA.
2. Choose **Open** and select the `MemoryMatchingGame` folder.
3. Make sure JDK 17 or newer is selected.
4. Let IntelliJ load the Maven project.
5. Run this Maven command:
   ```bash
   mvn javafx:run
   ```

## How to Run from Terminal
Install Maven and JDK 17+.

```bash
mvn javafx:run
```

## Main Class
```text
demo.memory.MemoryApp
```

## Packages
```text
demo.memory
├── game          Game logic, timer state, scoring rules
├── model         Card, ScoreEntry, User
├── persistence   UserStore, PasswordHasher, ScoreStore
└── ui            LoginView, RegisterView, GameView
```

## Local Data File
```text
user.home/.memory-matching-game/users.dat
```

## Development Test
The non-JavaFX logic and persistence classes were compiled and tested with:

```bash
javac -encoding UTF-8 -d out-test $(find src/main/java/demo/memory/game src/main/java/demo/memory/model src/main/java/demo/memory/persistence -name "*.java") src/test/java/demo/memory/game/MemoryGameLogicTest.java
java -cp out-test demo.memory.game.MemoryGameLogicTest
```

Expected output:
```text
All Memory Matching Game tests passed.
```
