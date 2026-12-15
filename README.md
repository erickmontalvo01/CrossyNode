
# Crossy Node

**One chicken. Countless paths.**

*CSCI 200 Final Project | Developed by Erick Montalvo and Gabe Nathe*

## Overview

Crossy Node is a Crossy Road inspired, pixel-art adventure game developed in Java. Players navigate a turn-based changing world, avoid obstacles, cross rivers, collect coins, and attempt to reach the goal.

Unlike a traditional crossing game, Crossy Node represents its world as a weighted graph, incorporating graph traversal and pathfinding algorithms directly into gameplay.

The project demonstrates the practical application of data structures, graph theory, object-oriented programming, algorithm design, and graphical user interface development.

## Features

### Gameplay

- Randomly generated 25 × 9 world containing 225 nodes
- Dynamic roads, rivers, and grass environments
- Moving cars and logs
- Trees and lily pads
- Collectible coins
- Player movement and collision detection
- Scrolling camera system
- Victory and game-over conditions

### Graph Algorithms

- Depth-First Search (DFS)
- Breadth-First Search (BFS)
- Dijkstra's algorithm
- Time-aware pathfinding
- Dynamic graph weights
- World connectivity validation
- Interactive path visualization

### Graphical User Interface

- Custom pixel-art graphics
- Animated terrain and environmental objects
- Chicken idle, hopping, collision, splash, and victory animations
- Main menu
- How to Play screen
- Credits screen
- Pause menu
- Coin HUD
- Game-over and victory results screens
- Custom fonts and interactive buttons

## How to Play

Guide the chicken from the starting tile to the goal at the opposite end of the world.

Avoid moving cars and dangerous water tiles, navigate around trees, use logs and lily pads to cross rivers, and collect coins along the way.

| Key | Action                           |
| --- | -------------------------------- |
| ↑  | Move forward                     |
| ↓  | Move backward                    |
| ←  | Move left                        |
| →  | Move right                       |
| B   | Toggle BFS pathfinding hint      |
| D   | Toggle Dijkstra pathfinding hint |
| R   | Restart                          |
| ESC | Pause or resume                  |

BFS hints are highlighted in yellow, while Dijkstra hints are highlighted in red.

## Graph Representation

The game world is represented as a weighted grid graph.

Each tile corresponds to a vertex, represented by the `Node` class. Connections between neighboring tiles are represented by `Edge` objects.

The `Graph` class maintains an adjacency map and a coordinate-based node lookup.

Each node contains information about its:

- Row and column
- Terrain type
- Tile object
- Traversal cost
- Coin availability

Edge weights are determined by the cost of their destination nodes, allowing traversal costs to change dynamically as objects move throughout the world.

### Tile Costs

| Tile or Object | Traversal Cost |
| -------------- | -------------- |
| Grass          | 1              |
| Start / Goal   | 1              |
| Empty Road     | 2              |
| Log            | 1              |
| Lily Pad       | 1              |
| Car            | 1000           |
| Open Water     | 1000           |
| Tree           | Blocked        |

Trees are excluded from safe traversal. Cars and unsupported river tiles represent deadly destinations.

## Algorithms

### Depth-First Search

DFS explores graph connectivity and assists with validating generated worlds.

It determines whether a currently safe connection exists between the start and goal positions and assists with identifying tiles for environmental object placement.

### Breadth-First Search

BFS explores neighboring states using a FIFO queue.

The objective is to identify a route requiring the fewest moves among the modeled safe transitions.

The calculated route can be displayed directly on the game board.

### Dijkstra's Algorithm

Dijkstra's algorithm uses a priority queue to explore states according to their accumulated traversal costs.

Unlike BFS, Dijkstra considers tile weights rather than only the number of moves, allowing it to favor lower-cost routes.

### Time-Aware Pathfinding

Traditional pathfinding assumes that the environment remains unchanged while a player follows a route.

Crossy Node extends this approach by representing search states using both the player's position and the positions of moving cars.

During the search, future car positions are simulated to avoid destinations that are predicted to become dangerous.

This allows BFS and Dijkstra to consider environmental changes when generating paths.

River predictions are currently simplified, so pathfinding hints provide guidance rather than guaranteeing a completely safe crossing.

## Software Architecture

| Class                   | Responsibility                                    |
| ----------------------- | ------------------------------------------------- |
| `Node`                | Represents a tile in the graph                    |
| `Edge`                | Represents a weighted connection between nodes    |
| `Graph`               | Manages graph structure and adjacency             |
| `World`               | Controls gameplay rules and environmental changes |
| `WorldBuilder`        | Generates randomized worlds                       |
| `Player`              | Maintains player position, status, and coins      |
| `Traversals`          | Implements traditional graph algorithms           |
| `TimeAwareTraversals` | Implements predictive pathfinding                 |
| `SearchState`         | Represents player and car positions during search |
| `Main`                | Launches the application                          |
| `MyFrame`             | Manages screen navigation                         |
| `GamePanel`           | Handles gameplay rendering, input, and animations |
| `MenuPanel`           | Displays the main menu                            |
| `PausePanel`          | Displays pause controls                           |
| `InstructionsPanel`   | Displays gameplay instructions                    |
| `CreditsPanel`        | Displays project credits                          |
| `MyButton`            | Provides reusable custom buttons                  |

The graphical interface is developed using Java Swing and Java 2D. Gameplay logic is maintained separately from graphical rendering.

Swing timers manage environmental animation, player animation, and moving logs. CardLayout provides navigation between application screens.

## Installation and Execution

### Requirements

- Java Development Kit (JDK 17 or newer recommended)
- Java Swing-compatible desktop environment
- Git or a local copy of the repository

### Clone the Repository

```bash
git clone https://github.com/erickmontalvo01/CrossyNode.git
cd CrossyNode
```

Authorized GitHub access is required while the repository is private.

### Compile

```bash
javac -d out src/*.java
```

### Run

```bash
java -cp out Main
```

All commands should be executed from the project root so that image and font assets can be located correctly.

No external libraries are required to run the game.

## Testing

Crossy Node includes automated JUnit tests covering:

- Node behavior
- Edge behavior
- Graph structure
- Depth-First Search
- Breadth-First Search
- Dijkstra's algorithm
- Static world behavior

### Compile the Tests

```bash
javac -cp "lib/*" -d out src/*.java tests/*.java
```

### Run the Tests

```bash
java -jar lib/junit-platform-console-standalone-1.14.4.jar execute --class-path out --scan-class-path
```

Tests can also be executed through a Java-enabled IDE.

## Project Structure

```text
CrossyNode/
├── src/
│   ├── Node.java
│   ├── Edge.java
│   ├── Graph.java
│   ├── World.java
│   ├── WorldBuilder.java
│   ├── Player.java
│   ├── Traversals.java
│   ├── TimeAwareTraversals.java
│   ├── SearchState.java
│   └── GUI classes
├── tests/
├── images/
│   ├── menu/
│   ├── terrain/
│   ├── objects/
│   └── player/
├── fonts/
├── lib/
└── README.md
```

## Technologies Used

- Java
- Java Swing
- Java 2D
- JUnit
- Git
- GitHub
- Object-Oriented Programming
- Graph Theory

## Future Improvements

- Background music and sound effects
- Animated menu backgrounds
- Complete world regeneration and reset functionality
- More precise time-aware river predictions
- Expanded dynamic-world testing
- Additional levels and gameplay mechanics

## Developers

**Erick Montalvo**

**Gabe Nathe**

Developed as a final project for CSCI 200.

---

Thank you for playing Crossy Node!
