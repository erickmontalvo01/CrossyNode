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
