# Parallel Pathfinding on a Grid

A Java 17 project demonstrating shortest-path search on a two-dimensional grid and parallel processing of independent path requests.

## Features

- Grid model with walkable cells, blocked cells, start and goal positions, and optional cell weights
- Breadth-first search (BFS) for shortest paths when each move has equal cost
- Dijkstra's algorithm for minimum-cost paths with nonnegative cell weights
- Sequential and parallel batch engines
- Parallel request execution with Java `ExecutorService` and `Callable` tasks
- Swing interface for visualizing paths
- CSV grid loading, sample grids, and tests
- Benchmark measurements saved in `resources/CSV/pathfinding_results.csv`

## Requirements

- Java Development Kit (JDK) 17 or newer, including `java` and `javac`
- Windows PowerShell for the provided scripts
- GNU Make is optional; the project also includes PowerShell build scripts

Check the Java installation in PowerShell:

```powershell
java -version
javac -version
```

If either command is not recognized, install a JDK 17+ and reopen PowerShell before continuing.

## Build on Windows

Open PowerShell in the project root (the directory containing this README and `pom.xml`), then run:

```powershell
.\tools\ps1\build.ps1
```

The script compiles application code into the `dist` directory.

## Run the application

Launch the sequential-mode GUI:

```powershell
java -cp dist app.SequentialMain
```

Launch the parallel-mode GUI:

```powershell
java -cp dist app.ParallelMain
```

Run the console demonstrations instead of opening the GUI:

```powershell
java -cp dist app.SequentialMain --cli
java -cp dist app.ParallelMain --cli
```

The console demos process a sample batch of 20 requests on a 50 × 50 weighted/obstructed grid. They print example timings and path information. These demo timings are not the same experiment as the batch benchmark CSV.

## Algorithms

### BFS

`BFSPathFinder` uses a queue to explore four-directional neighbors (up, down, left, right). It tracks visited cells and parent links, then reconstructs a shortest path. BFS minimizes the number of moves when all moves have equal cost.

### Dijkstra

`DijkstraPathFinder` uses a priority queue to expand the cell with the lowest known accumulated cost. It supports different cell weights and requires nonnegative weights. Both algorithms return an empty `Path` if the goal cannot be reached.

## Parallel request processing

`ParallelPathfindingEngine` submits each independent `PathRequest` as a task to a fixed-size `ExecutorService` pool. It collects completed paths in request order and shuts down the pool after processing the batch. Parallelism is across requests; an individual BFS or Dijkstra search is not split across threads.

## Benchmark results

The included benchmark file reports median elapsed time, speedup, and throughput for batches of 10, 50, and 100 requests and thread counts of 1, 2, 4, and 8. The experiment code creates an open 100 × 100 grid and uses BFS. For a batch size N, request i goes from `(0, i)` to `(99, 99 - i)`. It performs two warm-up passes and takes the median of seven timed runs for each configuration.

| Requests | Sequential (ms) | Parallel 1 thread (ms) | 2 threads (ms) | 4 threads (ms) | 8 threads (ms) |
|---:|---:|---:|---:|---:|---:|
| 10 | 38.2072 | 25.7449 | 17.2291 | 13.1289 | 21.2139 |
| 50 | 150.5534 | 155.9586 | 87.2963 | 55.7264 | 45.1605 |
| 100 | 200.6963 | 239.1646 | 124.0407 | 87.3508 | 83.6217 |

The best recorded speedup was approximately 3.33× for 50 requests with 8 threads. Parallel speedups depend on batch size, thread count, computer, and runtime conditions. The provided benchmark uses uniform, unobstructed routes, so it does not establish performance on obstacle-heavy or weighted maps. Refer to the CSV for exact speedup and throughput values.

### Re-running the benchmark

`PathfindingExperiment` is implemented in `src/app/experiment/PathfindingExperiment.java`; its launcher is `src/test/Experiment.java`. The supplied PowerShell build script compiles application sources only, so it does not build that test launcher. The repository includes a Maven `pom.xml` with JUnit for test dependencies, but the README's normal build and run flow uses the PowerShell script (or Make), not Maven. The committed CSV is the experiment output included with this project.

## Project structure

```text
src/app/model/        Grid, Cell, Path, PathRequest, CSV loader
src/app/algorithms/   BFS, Dijkstra, and pathfinder interfaces
src/app/sequential/   Sequential batch engine
src/app/parallel/     ExecutorService batch engine
src/app/experiment/   Benchmark implementation
src/app/gui/          Swing visualization
src/app/              Sequential and parallel entry points
src/test/             Tests and experiment launcher
resources/CSV/        Benchmark output
resources/maps/       Example grid maps
```

## Tests

Tests are under `src/test`. The project includes JUnit 5 in `pom.xml`. The provided scripts include `tools/ps1/test.ps1`; check that script's usage for the supported test invocation. The README's `make test <filename>` shortcut requires GNU Make.

## Team

Project 6: Parallel Pathfinding on Grid. Update this section with the full team member names and course details before submission.
