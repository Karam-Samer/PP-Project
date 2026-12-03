package app;

import app.algorithms.BFSPathFinder;
import app.algorithms.DijkstraPathFinder;
import app.gui.Window;
import app.model.Cell;
import app.model.Grid;
import app.model.Path;
import app.model.PathRequest;
import app.sequential.SequentialPathfindingEngine;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;


public class SequentialMain{

    public static void main(String[] args){
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            runCliDemo();
            return;
        }
        SwingUtilities.invokeLater(() -> Window.createWindow("Sequential"));
    }

    private static void runCliDemo() {
        Grid grid = createSampleWeightedGrid(50, 50);
        List<PathRequest> requests = buildBatchRequests(grid, 20);

        SequentialPathfindingEngine bfsEngine = new SequentialPathfindingEngine(new BFSPathFinder());
        long bfsStart = System.nanoTime();
        List<Path> bfsPaths = bfsEngine.findPaths(requests);
        double bfsMs = (System.nanoTime() - bfsStart) / 1_000_000.0;

        SequentialPathfindingEngine dijkstraEngine = new SequentialPathfindingEngine(new DijkstraPathFinder());
        long dijStart = System.nanoTime();
        List<Path> dijPaths = dijkstraEngine.findPaths(requests);
        double dijMs = (System.nanoTime() - dijStart) / 1_000_000.0;

        System.out.println("=== Sequential Pathfinding Run ===");
        System.out.printf("BFS (Sequential):      %d paths in %.3f ms (sample steps=%d)%n",
                bfsPaths.size(), bfsMs, bfsPaths.get(0).getLength());
        System.out.printf("Dijkstra (Sequential): %d paths in %.3f ms (sample steps=%d, cost=%.2f)%n",
                dijPaths.size(), dijMs, dijPaths.get(0).getLength(), dijPaths.get(0).getTotalCost());
    }

    static Grid createSampleWeightedGrid(int rows, int cols) {
        Grid grid = new Grid(rows, cols);
        for (int r = 1; r < rows - 1; r++) {
            for (int c = 1; c < cols - 1; c++) {
                if ((r + c) % 5 == 0) {
                    grid.getCell(r, c).setWeight(5.0);
                }
            }
        }
        for (int r = 5; r < rows - 5; r += 6) {
            grid.setCellState(r, cols / 2, Cell.CellState.BLOCKED);
        }
        return grid;
    }

    static List<PathRequest> buildBatchRequests(Grid grid, int count) {
        List<PathRequest> requests = new ArrayList<>(count);
        int maxRow = grid.getRows() - 1;
        int maxCol = grid.getCols() - 1;
        for (int i = 0; i < count; i++) {
            int col = i % grid.getCols();
            requests.add(new PathRequest(grid, 0, col, maxRow, maxCol - col));
        }
        return requests;
    }
}
