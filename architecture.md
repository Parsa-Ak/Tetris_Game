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

The client picks between running the AI in-process (`AiMode.LOCAL`) or delegating to a running server
(`AiMode.REMOTE`, via `AiClient` talking to the server's `AiServer`) based on `TetrisConfiguration`.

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

### Controller
The package contains all the controllers for the user interface. Because we have adopted an MVC architecture, 
these classes hold the controller part of the UI. The view is located in the FXML in the resources directory.

### Engine
The game engine is split into 2 distinct files:

* Game
* Engine

The engine is responsible for the playing grid. It holds information about what blocks have been placed into the board

The Game is responsible for the game play and the falling tetronimo. It is the main way the UI interacts with the game.

### Enums
We have a single enum TetronimoType. This is used to determine the type of the tetronimo. 
It is also used as an identifier to place a block into the engine grid. This allows us to then use the number
at that position to determine the colour of the block. The UI can then draw a block of that colour 

### Model
Models are used as classes to serve as state within the game. The biggest of these being the Tetronimo class
This is what handles rotation and the blocks that make up the shape

## UI
This package holds the class GameCanvas. This class was created so that we could extend the normal JavaFX canvas
with all our block drawing routines and make the UI view/controller cleaner with just user actions.

## Util 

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