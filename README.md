# Waste Collection Route Optimizer (Accra)

CS213 Object Oriented Programming, Ashesi University. Group 9.

A Java Swing desktop app that plans waste collection routes across Accra. It reads a city map, a set of bins and a fleet of trucks from a CSV file, works out which zones need a pickup, and assigns each truck a route that respects its capacity. The map shows the routes in colour, and the results can be saved to a file.

## What it does

- Loads a scenario (zones, roads, bins, depot, trucks) from a CSV file.
- Colours each zone by how full its bins are: green (low), yellow (medium), red (needs pickup).
- **Optimize Routes** sends each truck, largest first, to the nearest zones it can still fit, then back to the depot. Roads are followed using Dijkstra's shortest path.
- Shows each route's trucks, zones, kilograms collected, distance and cost, plus any zones still waiting for a truck.
- **Save Routes** writes the plan to a CSV file.

## How to run

You need JDK 11 or newer. Run all commands from the project root, because the app reads `data/sample_accra.csv` by relative path.

**Mac / Linux**

```
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out gui.MainApp
```

**Windows (Command Prompt)**

```
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out gui.MainApp
```

**VS Code:** open the project folder itself (the one containing `src`, `data` and `test`) and run `MainApp`. If you open a parent folder, the other classes won't compile.

## Using the app

| Button | What it does |
|---|---|
| Optimize Routes | Plans routes for the current bins and draws them on the map |
| Reset Bins | Empties every bin and clears the routes |
| Load File | Loads another scenario CSV |
| Save Routes | Saves the last plan to a CSV (run Optimize Routes first) |

The panel on the right lists the fleet and the planned routes. The line at the bottom shows how much waste is waiting.

## Project structure

```
Waste-Management-OOP-Project-G9/
├── data/
│   └── sample_accra.csv        Sample scenario: 10 zones, 19 bins, 5 trucks
│
├── src/
│   ├── model/                  The things in the city
│   │   ├── Collectable.java        Interface: anything with waste to collect
│   │   ├── Bin.java                A single bin (capacity, current kg)
│   │   ├── Zone.java               An area of the city that owns its bins
│   │   ├── Truck.java              Abstract parent of all trucks
│   │   ├── CompactorTruck.java
│   │   ├── TipperTruck.java
│   │   └── RecyclingTruck.java
│   │
│   ├── logic/                  Planning and file handling
│   │   ├── CityMap.java            Road graph and shortest paths (Dijkstra)
│   │   ├── Depot.java              Where the trucks start and finish
│   │   ├── Route.java              One truck's list of stops
│   │   ├── RouteOptimizer.java     Assigns zones to trucks
│   │   ├── Scenario.java           A loaded map plus its depot
│   │   ├── MapFileManager.java     Loads scenarios and saves routes
│   │   ├── RoutingException.java
│   │   └── InvalidDataException.java
│   │
│   └── gui/                    The Swing window
│       ├── MainApp.java            Window, buttons and text panels
│       └── MapPanel.java           Draws the map and routes
│
└── test/
    └── logic/                  JUnit tests
        ├── CityMapTest.java
        ├── RouteOptimizerTest.java
        └── MapFileManagerTest.java
```
## OOP concepts used

- **Abstraction and inheritance:** `Truck` is abstract. `CompactorTruck`, `TipperTruck` and `RecyclingTruck` extend it.   