# CrossyNode

CSCI200 Final Project

**World**: Chicken-style character crossing a grid of lanes to reach a goal row.

**Grid:** 7 columns x 10 rows (70 nodes). Row 0 is the start row and row 0 is the goal. Nodes are named "r3,c4".

**Tile types and weights**: The weight is the danger of stepping onto that tile.

### Stage 1: Static**

| **Tile**  | Cost to step on |
| --------------- | --------------- |
| Grass           | 1               |
| Road (empty)    | 2               |
| Road with a car | DEATH_COST      |
| Water           | DEATH_COST      |
| Log             | 1               |
| Tree            | no edge         |
| Lilypad         | 1               |

### Final Stage: Turn-Based Map Updates**

Each turn, after the player moves, the world ticks:

1. Every car shifts one tile along its lane, and every log shifts along its river lane.
2. For each tile that changed, update the incoming edge weights (a car left, so the road tile drops from 1000 to 2, and the new tile jumps to 1000). This calls your normal `updateWeight`, which is exactly what the assignment requires for the event-triggered change.
3. If the player is standing on a log, the game carries them with it. That's game logic, not graph logic.
4. If the player's tile is now deadly (water, or a car), they die.

Since cars move predictably, you can make the weights smarter. Mark a tile dangerous if a car is there now  **or will be next turn** , so Dijkstra avoids stepping into a car's path.

### What each algorithm shows

* **DFS:** which tiles the player can reach at all (trees, or a river with no logs in range, can cut off regions).
* **BFS:** fewest hops to a coin or the goal. It ignores weights, so it may suggest a path through water. That's a good thing to demo, because it contrasts nicely with Dijkstra.
* **Dijkstra:** the safest route, with the total cost shown.

### Graph consistency

Since a tile's cost is the weight on all edges entering it, changing a tile means updating up to four incoming edges. Write a helper like `setTileCost(String tile, double cost)` that does this in one place. Every edge into a tile must carry that tile's cost.

Nodes are created only in the `World` class, so that no second `Node` object can exist for a position that already has one in the graph. Nodes are equal when their row and column match, so a duplicate at the same position would pass the graph's checks and be accepted by its methods, but it would not be the graph's own instance, and changes made through it would not appear in the graph. All other code retrieves existing nodes from `World` by position. (Unit tests may create nodes directly to build small test graphs.)

## How to Compile and Run

Requires: Java JDK (run `javac -version` to check). No external libraries.
Run all commands from the project root folder.

**Driver class:** `Main` (in `src/Main.java`)

1. Compile the program:
   `javac -d out src/*.java`
2. Run the program:
   `java -cp out Main`

## How to Run the Tests

1. Compile the program first (step 1 above).
2. Compile the tests:
   `javac -cp out -d out tests/*.java`
3. Run each test file:
   `java -cp out TestGraphStructure`
   `java -cp out TestTraversals`

## Files and Directories

- `src/` – source code
- `tests/` – unit tests
- `data/` – world/config files (list any your program loads)
