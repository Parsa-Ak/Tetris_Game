## Project state

Basic game has been created and is usable. Scoring and level control not working as expected

## Commands

Build:
```
mvnw compile
```

Run the app (uses the `javafx-maven-plugin` default-cli execution configured in `pom.xml`):
```
mvnw clean javafx:run
```

Or to suppress the splash screen:
```
mvnw clean javafx:run "-Djavafx.args=--no-splash"
```

Build a self-contained runnable image (bundles JRE + JavaFX via jlink — needed because `java -jar` does NOT work on the plain `mvn package` jar: it has no manifest Main-Class and JavaFX isn't on the classpath):
```
mvnw clean javafx:jlink
target\app\bin\app.bat
```

Run tests (JUnit 5 / Jupiter is on the test classpath, but no test sources exist yet):
```
mvnw test
```

Run a single test class:
```
mvnw test -Dtest=ClassName
```

There is no linter configured in this project.

## Architecture

- Standard Maven layout: `src/main/java` for code, `src/main/resources` for FXML views, both rooted at package `com.example.oosdtetrisgroup1`.
- This is a modular JavaFX app (`src/main/java/module-info.java`) — any new package that needs FXML reflection access must be `opens ... to javafx.fxml`, and any new package with public API used outside the module must be `exports`.
- `Launcher.java` is the actual `main()` entry point (calls `Application.launch`) — it exists separately from `TetrisApplication` because launching an `Application` subclass directly from a fat/modular jar has classpath issues; keep this split when adding new entry points.
- `HelloApplication.start()` loads FXML via `FXMLLoader` and wires it into the `Stage`/`Scene`. Controllers (e.g. `TetrisController`) bind to FXML via `@FXML` fields/methods and are referenced from FXML with `fx:controller`. Follow this FXML+controller pairing pattern for new screens (e.g. a Tetris board view) rather than building the UI in Java code.
- Java/Maven compiler target is Java 25 (`pom.xml` `maven-compiler-plugin` config).

## Game Design

The principle it built around a 2d matrix making a grid of rows and columns. When a shape is  locked into place, it's value from the tetronimoshape num 
is used with 1 added to it as we count zero as an empty square. 

The engine uses this board to determine if a piece can be inserted into the required row/column or if the piece is moved to far left or right within the 
bounds of the playing grid.

The UI is an MV* architecture using FXML for the view and a backing controller for the code-behind for that view to function.
The scene manager is used to swap out the view in the windows as the application dictates to change between menus or playing functionality.

