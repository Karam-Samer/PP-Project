package app;

import app.algorithms.BFSPathFinder;
import app.algorithms.DijkstraPathFinder;
import app.algorithms.ParallelBFSPathFinder;
import app.algorithms.ParallelDijkstraPathFinder;
import app.gui.Window;
import app.model.Grid;
import app.model.Path;
import app.model.PathRequest;
import app.parallel.ParallelPathfindingEngine;

import javax.swing.SwingUtilities;
import java.util.List;

/**
 * Entry point for {@code make run p}. Launches the GUI by default (with Parallel mode selected),
 * or runs the parallel console demo if {@code --cli} is passed.
 */
public class ParallelMain {

    public static void main(String[] args) {
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            runCliDemo();
            return;
        }
        SwingUtilities.invokeLater(() -> Window.createWindow("Parallel"));
    }

    private static void runCliDemo() {
        int threads = Math.max(2, Runtime.getRuntime().availableProcessors());
        Grid grid = SequentialMain.createSampleWeightedGrid(50, 50);
        List<PathRequest> requests = SequentialMain.buildBatchRequests(grid, 20);

        ParallelPathfindingEngine bfsEngine = new ParallelPathfindingEngine(threads, new BFSPathFinder());
        long bfsStart = System.nanoTime();
        List<Path> bfsPaths = bfsEngine.findPaths(requests);
        double bfsMs = (System.nanoTime() - bfsStart) / 1_000_000.0;

        ParallelPathfindingEngine dijkstraEngine = new ParallelPathfindingEngine(threads, new DijkstraPathFinder());
        long dijStart = System.nanoTime();
        List<Path> dijPaths = dijkstraEngine.findPaths(requests);
        double dijMs = (System.nanoTime() - dijStart) / 1_000_000.0;

        PathRequest singleReq = new PathRequest(grid, 0, 0, grid.getRows() - 1, grid.getCols() - 1);
        Path parallelSingleBfs = new ParallelBFSPathFinder(threads).findPath(singleReq);
        Path parallelSingleDij = new ParallelDijkstraPathFinder(threads).findPath(singleReq);

        System.out.println("=== Parallel Pathfinding Run (" + threads + " threads) ===");
        System.out.printf("Batch BFS (Parallel):      %d paths in %.3f ms%n", bfsPaths.size(), bfsMs);
        System.out.printf("Batch Dijkstra (Parallel): %d paths in %.3f ms%n", dijPaths.size(), dijMs);
        System.out.printf("Single Parallel BFS steps=%d | Single Parallel Dijkstra steps=%d, cost=%.2f%n",
                parallelSingleBfs.getLength(), parallelSingleDij.getLength(), parallelSingleDij.getTotalCost());
    }
}
