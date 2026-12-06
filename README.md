# Parallel Pathfinding on a Grid

Project 6 is a Java 17 application for finding routes through a two-dimensional grid. It supports blocked cells, weighted cells, sequential searches, and parallel processing of independent path requests. A Swing visualizer shows the grid and selected path.

## Features

- BFS for the fewest moves when every move has equal cost.
- Dijkstra for the lowest total cost on grids with nonnegative cell weights.
- Multiple `PathRequest` objects using the same grid.
- Sequential processing and an `ExecutorService` batch engine using `Callable<Path>` and `Future<Path>`.
- Separate parallel BFS and Dijkstra implementations for a single route search.
- CSV map loading, GUI visualization, automated checks, and benchmark output.

## Design

| Component | Responsibility |
|---|---|
| `Grid`, `Cell` | Store the rectangular map, coordinates, start/goal, blocked cells, weights, and four-directional neighbors. |
| `PathRequest`, `Path` | Package a grid and endpoints; represent the resulting ordered cells and total cost. |
| `IPathFinder` | Common `findPath(PathRequest)` interface. |
| `BFSPathFinder` | Queue-based shortest route by number of moves on equal-cost grids. |
| `DijkstraPathFinder` | Priority-queue search for the minimum accumulated cell cost. |
| `SequentialPathfindingEngine` | Process requests one at a time. |
| `ParallelPathfindingEngine` | Submit one `Callable<Path>` per independent request to a fixed thread pool and collect results through `Future<Path>`. |
| `PathfindingExperiment` | Run batches and report median time, speedup, and throughput. |

The benchmark parallelizes **independent requests**. The GUI's parallel mode also offers parallel single-route implementations; its timings are separate from the batch benchmark.

## Visual examples

### BFS on an open grid

![BFS sequential path on an open 10 by 10 grid](figures/bfs_seq10x10.png)

### BFS and Dijkstra on a weighted grid

BFS minimizes the number of moves. On this 3 × 4 map it takes the direct route through two cells of weight 15, giving 3 moves and total cost 31.

![BFS on the weighted comparison grid](figures/bfs_seq3x4.png)

Dijkstra minimizes total cost. It takes a longer route around the expensive cells and returns total cost 7.

![Sequential Dijkstra on the weighted comparison grid](figures/dijkstra_seq3x4.png)

### Unreachable destination

![BFS reports no path when the start is isolated](figures/no_path_found.png)

### Console demonstration

The command-line demo processes 20 requests on the sample weighted/obstructed grid.

![Sequential and parallel console demo output](figures/reads.png)

## Automated test evidence

A local run of `ModelAndAlgorithmTest` reported **27 passed, 0 failed**. The checks cover cell/grid behavior, CSV validation, BFS and Dijkstra results, sequential/parallel agreement, randomized weighted grids, and GUI grid editing/resizing.

## Benchmark

The recorded benchmark uses BFS on an open, uniform-cost 100 × 100 grid. It tests request batches of 10, 50, and 100, with parallel pool sizes of 1, 2, 4, and 8. The code performs two warm-up batches and reports the median of seven measured runs. Speedup is `sequential median / parallel median`; throughput is `requests / elapsed seconds`.

Results below are from the team's local run on 6 December 2026 (Temurin JDK 17.0.21.1, Windows). The CPU model was not recorded.

| Requests | Method | Threads | Median (ms) | Speedup | Throughput (req/s) |
|---:|---|---:|---:|---:|---:|
| 10 | Sequential | 1 | 19.7179 | 1.0000× | 507.15 |
| 10 | Parallel | 1 | 24.9112 | 0.7915× | 401.43 |
| 10 | Parallel | 2 | 11.6589 | 1.6912× | 857.71 |
| 10 | Parallel | 4 | 10.3868 | 1.8984× | 962.76 |
| 10 | Parallel | 8 | 10.3171 | 1.9112× | 969.26 |
| 50 | Sequential | 1 | 90.3354 | 1.0000× | 553.49 |
| 50 | Parallel | 1 | 115.1092 | 0.7848× | 434.37 |
| 50 | Parallel | 2 | 84.4759 | 1.0694× | 591.88 |
| 50 | Parallel | 4 | 44.4199 | 2.0337× | 1,125.62 |
| 50 | Parallel | 8 | 51.9111 | 1.7402× | 963.19 |
| 100 | Sequential | 1 | 187.4172 | 1.0000× | 533.57 |
| 100 | Parallel | 1 | 186.5247 | 1.0048× | 536.12 |
| 100 | Parallel | 2 | 103.8816 | 1.8041× | 962.63 |
| 100 | Parallel | 4 | 73.3487 | 2.5552× | 1,363.35 |
| 100 | Parallel | 8 | 76.9154 | 2.4367× | 1,300.13 |

Best observed speedups were 1.91× for 10 requests with 8 threads, 2.03× for 50 requests with 4 threads, and 2.56× for 100 requests with 4 threads. The highest recorded throughput was 1,363.35 requests/second (100 requests, 4 threads). More threads did not always improve performance: 8 threads were slower than 4 for batches of 50 and 100.

![Speedup by thread count and batch size](figures/linechart.png)

<details>
<summary>Full CSV screenshot</summary>

![Benchmark CSV table](figures/table.png)

</details>

<details>
<summary>Per-batch console evidence</summary>

**10 requests**

![10-request benchmark output](figures/10req.png)

**50 requests**

![50-request benchmark output](figures/50req.png)

**100 requests**

![100-request benchmark output](figures/100req.png)

</details>

## Build and run

Requirements: JDK 17 or newer, GNU Make, and PowerShell 7 (`pwsh`) for the supplied Windows scripts.

```powershell
make build
make run s   # sequential GUI
make run p   # parallel GUI
make test ModelAndAlgorithmTest
```

The CLI demonstrations can be started from the project root with:

```powershell
java -cp dist app.SequentialMain --cli
java -cp dist app.ParallelMain --cli
```

## Limitations

The formal benchmark covers open, equal-cost grids and BFS only. The weighted GUI examples demonstrate Dijkstra separately; they are not part of the timing benchmark. Results are specific to one recorded machine/session, and the processor model was not captured.
