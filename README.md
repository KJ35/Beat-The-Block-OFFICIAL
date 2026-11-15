# Beat-The-Block-OFFICIAL

My first 2D scroller game.

## Run on Windows

1. Install a JDK (not just a JRE) and make sure `java` and `javac` are available on `PATH`.
2. In VS Code, install the Extension Pack for Java and open this repository folder.
3. Open `2d Game -- Beat The Block\src\main\Main.java` and click **Run** above the `main` method. You can also select **Run Beat The Block** in Run and Debug.

The VS Code project settings configure the source and output folders so Java can find and compile the other game classes.

On the title screen, move the player with the configured keys, select **Start** to play, or open **Settings** and **Credits**. Settings for music volume, movement keys, and frame rate are saved between runs.

## Run the game tests

Install a JDK and Maven, then run this from the repository root in PowerShell:

```powershell
cd ".\2d Game -- Beat The Block"
mvn test-compile exec:java
```

The Java test runner and JUnit 5 tests are in `2d Game -- Beat The Block\testing`. The runner prints the test summary and failures to the console.
