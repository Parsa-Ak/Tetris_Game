### Tetris Group 1 - Game Architecture

## Design
The application has 2 primary purposes:

1) A game engine representing the current game state
2) A UI that can render the engine stage and assist in changing engine state

### Modules
The codebase is split into 3 Maven modules:

* `shared` - the game engine, AI, and model classes. No JavaFX dependency, so it can run inside the server.
* `client` - the JavaFX UI (controllers, FXML, canvas rendering, audio). Depends on `shared`.
* `server` - hosts the AI behind a plain TCP socket so the client can optionally delegate move calculations to a
  separate process instead of running the AI in-process. Depends on `shared`, no JavaFX.

Each player slot (`PlayerMode.HUMAN`, `.AI`, or `.EXTERNAL`) is configured independently in `TetrisConfiguration`.
`.AI` runs `AiPlayer` in-process; `.EXTERNAL` delegates to a running `AiServer` over a TCP socket via `AiClient`
(host/port also in `TetrisConfiguration`). This is decided per-player inside `PlayerRuntime`, so single- and
two-player games can mix human, local-AI and remote-AI slots freely.

### Design Patterns

* **Factory** - `TetronimoFactory.generate(TetronimoType)` is the single place that turns a `TetronimoType` into
  the concrete `Tetronimo` subclass (`IShape`, `OShape`, ...). `PieceQueue` uses it to spawn new pieces so no other
  code needs to know the type-to-class mapping.
* **Singleton** - `AppContext` holds the one shared `TetrisConfiguration`, `HighScores` and application path for the
  running client. It exposes them through static methods backed by a private, eagerly-created instance
  (`getInstance()`), so every controller reads/writes the same state without passing it around.
* **State** - `Game` delegates every piece action (`tick`/`moveLeft`/`moveRight`/`rotate`) and the `pause`/`resume`
  toggle to a `GameState` (package-private, in `engine`) instead of guarding each method with `isPaused`/`gameOver`
  booleans. `PlayingState` holds the real movement/locking logic; `PausedState`, `GameOverState` and
  `PausedGameOverState` are all-no-op variants. There are four states, not three, because `paused` and `gameOver`
  are independent in this game - calling `pause()` still has to make `isPaused()` true even after the game has
  ended, so game-over-while-paused needs its own state rather than being swallowed by `GameOverState`. `Game`'s
  public API (`pause()`, `resume()`, `isPaused()`, `isGameOver()`, `tick()`, `moveLeft()`, `moveRight()`, `rotate()`)
  is unchanged, so `TetrisController` gets this for free in both single- and two-player mode.
* **Command** - `TetrisController` maps each human player's movement keys to a `Command` (`MoveLeftCommand`,
  `MoveRightCommand`, `RotateCommand`, `SoftDropCommand`, all in `commands`) instead of branching on the key in a
  `switch`. `handleKeyPressed` looks up the command for the pressed key and calls `execute()`; each command already
  holds the `Game`/`PlayerRuntime` it needs to act on. A slot's keys are only bound when it's human-controlled, so
  stray input aimed at an AI slot is a no-op. Pause/sound/music are global (they can affect one or both games
  depending on mode) and stay direct method calls; key release (soft-drop off) does too, for the same reason it
  always has - it's a single line with no branching, so wrapping it in a command would add a class without
  removing any complexity.

### Persistence

`TetrisConfiguration` and `HighScores` are loaded from `config.json`/`highscores.json` (filenames in `Constants`)
on startup by `TetrisApplication`, via `ConfigReadService`/`HighScoreReadService`, and written back by
`ConfigSaveService`/`HighScoreSaveService` when they change. All four extend `BaseJsonService`, which does the
actual file I/O and Gson (de)serialisation so each service only supplies the type it's reading or writing.

### Scene Manager
I have decided to talk about the scene manager as a separate conversion piece.
It's role is to swap out the scene in a stage at runtime. Think of a stage like a window and the
scene is the contents of that window.

This means besides the splash and popups, we only ever have 1 window and depending on the actions of the user
the contents are swapped out when actions are performed.

### Tetris Controller
Okay, so if you have played the game you understand the basics. Now lets talk about how the heck this works!

* The controller initialises the game of an nxn grid
  * The game initialises the board of nxn 
* The controller initialises our GameCanvas 
  * This then sets up the brush for drawing
  * Draws the grids
  * Renders the current frame (locked pieces)
    * Loops through the board and if the cell is not empty
    * Get the colour of the piece that was locked
    * Draw a block of that colour
  * Renders the current piece (falling piece)
    * Loops through the current piece blocks
    * Loops through the game board
      * If the falling block is in a cell, draw a block of the given colour
* Controller starts the animation timer
  * Timer makes each frame >= the SOFT_DROP or NORMAL_TICK durations
  * If the duration has passed, tells the game to tick() and tells the canvas to render
* Controller waits for keyboard binding
  * If a keypress event is raised, the controller handles it by passing that to the game


## Packages

### Controller (client)
The package contains all the controllers for the user interface. Because we have adopted an MVC architecture, 
these classes hold the controller part of the UI. The view is located in the FXML in the resources directory.

* `TetrisController` drives the tetris screen in both single- and two-player mode (`TetrisConfiguration.extendedMode()`
  decides which, once, in `initialize()`), delegating the actual tick/AI-steering/sound logic to `PlayerRuntime`
  (one runtime per player) instead of duplicating it. It binds movement keys via the `Command` family (Command
  pattern - see above).
* `MainController`, `ConfigController`, `HighScoresController`, `NameEntryController` and `QuitGameController`
  back the menu, settings, high-score, name-entry and quit-confirmation screens respectively.

### Engine (shared)
The game engine is split across:

* `Board` - the playing grid. It holds information about what blocks have been placed into the board.
* `Game` - the game play and the falling tetronimo. It is the main way the UI interacts with the game. Its
  playing/paused/game-over behaviour is implemented via the `GameState` family (State pattern - see above).
* `PieceQueue` - the source of upcoming pieces (built via the `TetronimoFactory`). One queue can hand out a
  `Lane` per game, so two games (two-player mode) see the identical piece sequence without being coupled to
  each other's pace.

### Net (shared) / Server
`AiClient` (client-side) and `AiServer` (its own module) talk over a plain TCP socket, one newline-delimited JSON
`MoveRequest`/`MoveResponse` per AI query - this is what backs `PlayerMode.EXTERNAL`. `PieceSnapshot` and
`AiNetDefaults` (default host/port) are shared between both ends.

### Services (shared)
`BaseJsonService` does the actual file read/write and Gson (de)serialisation; `ConfigReadService`,
`ConfigSaveService`, `HighScoreReadService` and `HighScoreSaveService` extend it to load/save
`TetrisConfiguration` and `HighScores` respectively.

### Enums
`TetronimoType` determines the type of the tetronimo. It is also used as an identifier to place a block into the
engine grid, so the number at that position determines the colour of the block for the UI to draw. `PlayerMode`
(`HUMAN`/`AI`/`EXTERNAL`) selects how each player slot is controlled. `PieceColor` and `SoundEvent` are
toolkit-independent identifiers mapped to a JavaFX `Color`/sound clip by `PieceColors`/`AudioEngine` in `client`.

### Model
Models serve as state within the game. The biggest of these is the `Tetronimo` class, which handles rotation and
the blocks that make up the shape. `TetrisConfiguration` and `HighScores` are the two pieces of state persisted
to disk (see Persistence, above).

## UI
This package holds the class GameCanvas. This class was created so that we could extend the normal JavaFX canvas
with all our block drawing routines and make the UI view/controller cleaner with just user actions.

## Util 
`AppContext` (Singleton, see above), `SceneManager` (swaps the FXML scene shown in the app's one `Stage`),
`AudioEngine`, `PieceColors` and `TetronimoFactory` (shared, Factory - see above).

### Resources
This is where our views (fxml) for the UI live

## Game & Engine Visualisation

To visualise how the game looks in memory think of an excel spreadsheet with rows & columns

The game initialises the board as empty (Board::EMPTY_CELL is -1):

|ROW/COL|0|1|2|3|4|5|
|--|-|-|-|-|-|-|
| A|-1|-1|-1|-1|-1|-1|-1|
| B|-1|-1|-1|-1|-1|-1|-1|
| C|-1|-1|-1|-1|-1|-1|-1|
| D|-1|-1|-1|-1|-1|-1|-1|
| E|-1|-1|-1|-1|-1|-1|-1|

Now lets visual an I shape generated and dropping


|ROW/COL|0|1| 2 | 3 |4|5|
|--|-|-|-|-|-|-|
| A|-1|-1| 0 | 0 |-1|-1|-1|
| B|-1|-1| -1 | -1 |-1|-1|-1|
| C|-1|-1| -1 | -1 |-1|-1|-1|
| D|-1|-1| -1 | -1 |-1|-1|-1|
| E|-1|-1| -1 | -1 |-1|-1|-1|

See the 0's moving down? The reason it's zero is I is the first value in the Enum

|ROW/COL|0|1| 2  | 3  |4|5|
|--|-|-|----|----|-|-|
| A|-1|-1| -1 | -1 |-1|-1|-1|
| B|-1|-1| 0  | 0  |-1|-1|-1|
| C|-1|-1| -1 | -1 |-1|-1|-1|
| D|-1|-1| -1 | -1 |-1|-1|-1|
| E|-1|-1| -1 | -1 |-1|-1|-1|

The user rotates the I Shape to be vertical

|ROW/COL|0|1| 2  | 3  |4|5|
|--|-|-|----|----|-|-|
| A|-1|-1| -1 | -1 |-1|-1|-1|
| B|-1|-1| -1 | -1 |-1|-1|-1|
| C|-1|-1| 0  | -1 |-1|-1|-1|
| D|-1|-1| 0  | -1 |-1|-1|-1|
| E|-1|-1| -1 | -1 |-1|-1|-1|

Now, if you open any of the *Shape classes, you will see a contructor that has a 2d-matrix. This is the initial
coordinates of the blocks. The 0 means an empty block and the 1 means a filled block.

These vary from 2x2 to 4x4 pieces lets look at the S Shape:

```
public SShape() {
    this(new int[][] {
        {0, 1, 1},
        {1, 1, 0},
        {0, 0, 0}
    });
}
```

Can you see the S shape in your head with the 1's? Now, Try to visualise how the rotation works by imagining it 
turning in a clockwise direction.