## Project state

Basic game has been created and is usable. Scoring and level control not working as expected

## Commands

Build everything (parent `pom.xml` builds `shared`, `client`, `server` in dependency order):
```
mvnw clean install
```

Run the client (uses the `javafx-maven-plugin` default-cli execution configured in `client/pom.xml`):
```
mvnw -pl client javafx:run
```

Or to suppress the splash screen:
```
mvnw -pl client javafx:run "-Djavafx.args=--no-splash"
```

Run the AI server (listens on port 5050 by default; only needed if `client`'s `config.json` sets `"aiMode": "REMOTE"`):
```
mvnw -pl server exec:java
```

Run tests for everything, or a single module:
```
mvnw test
mvnw -pl shared test
mvnw -pl client test
```

Run a single test class:
```
mvnw test -Dtest=ClassName
```

There is no linter configured in this project.

## Architecture

- 3-module Maven project: `shared` (engine/AI/model, no javafx), `client` (JavaFX UI, depends on `shared`), `server` (hosts `AiPlayer` behind a TCP socket, depends on `shared`, no javafx).
- Plain classpath modules — no JPMS (`module-info.java`) and no jlink packaging.
- Standard Maven layout per module: `src/main/java` for code, `client/src/main/resources` for FXML views, both rooted at package `com.example.oosdtetrisgroup1`.
- `Launcher.java` (in `client`) is the actual `main()` entry point (calls `Application.launch`) — it exists separately from `TetrisApplication` for JavaFX classpath reasons; keep this split when adding new entry points.
- `TetrisApplication.start()` loads FXML via `FXMLLoader` and wires it into the `Stage`/`Scene`. Controllers (e.g. `TetrisController`) bind to FXML via `@FXML` fields/methods and are referenced from FXML with `fx:controller`. Follow this FXML+controller pairing pattern for new screens rather than building the UI in Java code.
- The AI can run `LOCAL` (in-process `AiPlayer`, default) or `REMOTE` (client's `AiClient` talks to a running `server`'s `AiServer` over a socket, newline-delimited JSON via Gson) — set via the `aiMode`/`aiServerHost`/`aiServerPort` fields in `config.json` (no UI for this yet).
- Java/Maven compiler target is Java 25 (parent `pom.xml` `maven-compiler-plugin` config).

## Game Design

The principle it built around a 2d matrix making a grid of rows and columns. When a shape is  locked into place, it's value from the tetronimoshape num 
is used with 1 added to it as we count zero as an empty square. 

The engine uses this board to determine if a piece can be inserted into the required row/column or if the piece is moved to far left or right within the 
bounds of the playing grid.

The UI is an MV* architecture using FXML for the view and a backing controller for the code-behind for that view to function.
The scene manager is used to swap out the view in the windows as the application dictates to change between menus or playing functionality.

