# CrossyNode

CSCI200 Final Project

**World**: Chicken-style character crossing a grid of lanes to reach a goal row.

**Grid:** 7 columns x 10 rows (70 nodes). Row 0 is the start row and row 0 is the goal. Nodes are named "r3,c4".

**Tile types and weights**: The weight is the danger of stepping onto that tile.

**Stage 1: Static**

| **Tile**  | Cost to step on |
| --------------- | --------------- |
| Grass           | 1               |
| Road (empty)    | 2               |
| Road with a car | DEATH_COST      |
| Water           | DEATH_COST      |
| Log             | 1               |
| Tree            | no edge         |
| Lilypad         | 1               |

**Final Stage: Turn-Based Map updates**

Each turn, after the player moves, the world ticks:

1. Every car shifts one tile along its lane, and every log shifts along its river lane.
2. For each tile that changed, update the incoming edge weights (a car left, so the road tile drops from 1000 to 2, and the new tile jumps to 1000). This calls your normal `updateWeight`, which is exactly what the assignment requires for the event-triggered change.
3. If the player is standing on a log, the game carries them with it. That's game logic, not graph logic.
4. If the player's tile is now deadly (water, or a car), they die.

Since cars move predictably, you can make the weights smarter. Mark a tile dangerous if a car is there now  **or will be next turn** , so Dijkstra avoids stepping into a car's path.
