package test;

import app.algorithms.BFSPathFinder;
import app.algorithms.DijkstraPathFinder;
import app.algorithms.IPathFinder;
import app.algorithms.ParallelBFSPathFinder;
import app.algorithms.ParallelDijkstraPathFinder;
import app.gui.GridPanel;
import app.model.Cell;
import app.model.Grid;
import app.model.GridFileLoader;
import app.model.InvalidGridException;
import app.model.Path;
import app.model.PathRequest;
import app.parallel.ParallelPathfindingEngine;
import app.sequential.SequentialPathfindingEngine;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ModelAndAlgorithmTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("=== Running Model, CSV Loader, Dijkstra, Sequential & Parallel Unit Tests ===");

        testCellConstructorOverloads();
        testGridExpandedPreservesCells();
        testLoadCsvMaps();
        testRejectNonCsvAndMissingFile();
        testRejectMultipleStarts();
        testRejectMultipleGoals();
        testRejectJaggedAndInvalidCsv();
        testDijkstraVsBfsOnWeightedGrid();
        testParallelAlgorithmsMatchSequential();
        testSequentialAndParallelEngines();
        testRandomizedGridsEquivalence();
        testGridPanelEditingAfterImportAndResize();

        System.out.printf("=== Summary: %d passed, %d failed ===%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void testCellConstructorOverloads() {
        Cell weighted = new Cell(2, 3, 7.5);
        assertTrue(weighted.getRow() == 2 && weighted.getCol() == 3
                && weighted.getCost() == 7.5 && weighted.getWeight() == 7.5
                && weighted.getCellState() == Cell.CellState.EMPTY,
                "Cell(row, col, cost) overload");

        Cell stated = new Cell(1, 4, Cell.CellState.BLOCKED);
        assertTrue(stated.isBlocked() && stated.getCost() == 1.0,
                "Cell(row, col, state) overload");

        Cell full = new Cell(0, 0, Cell.CellState.START, 3.25);
        assertTrue(full.getCellState() == Cell.CellState.START && full.getCost() == 3.25,
                "Cell(row, col, state, cost) overload");

        boolean threw = false;
        try {
            new Cell(0, 0, -2.0);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue(threw, "Cell rejects negative weight in constructor");
    }

    private static void testGridExpandedPreservesCells() {
        Grid grid = new Grid(4, 4);
        grid.setStartCell(0, 0);
        grid.setGoalCell(3, 3);
        grid.setCellState(1, 2, Cell.CellState.BLOCKED);
        grid.setCellWeight(2, 1, 6.0);

        Grid expanded = grid.expanded(2, 3);
        assertTrue(expanded.getRows() == 6 && expanded.getCols() == 7
                && expanded.getStartCell().equals(new Cell(0, 0))
                && expanded.getGoalCell().equals(new Cell(3, 3))
                && expanded.getCell(1, 2).isBlocked()
                && expanded.getCell(2, 1).getCost() == 6.0,
                "Grid.expanded() preserves dimensions, start/goal, walls, and weights");
    }

    private static void testLoadCsvMaps() throws IOException {
        Grid maze = Grid.fromFile("resources/maps/weighted_maze.csv");
        assertTrue(maze.getRows() == 8 && maze.getCols() == 10
                && maze.getStartCell().equals(new Cell(0, 0))
                && maze.getGoalCell().equals(new Cell(7, 9))
                && maze.getCell(0, 2).getCost() == 10.0
                && maze.getCell(0, 5).isBlocked(),
                "Load resources/maps/weighted_maze.csv");

        Grid comparison = Grid.fromFile("resources/maps/weighted_comparison.csv");
        assertTrue(comparison.getRows() == 3 && comparison.getCols() == 4
                && comparison.getStartCell().equals(new Cell(0, 0))
                && comparison.getGoalCell().equals(new Cell(0, 3))
                && comparison.getCell(0, 1).getCost() == 15.0
                && comparison.getCell(1, 1).isBlocked(),
                "Load resources/maps/weighted_comparison.csv");

        Grid simple = Grid.fromFile("resources/maps/simple_matrix.csv");
        assertTrue(simple.getRows() == 5 && simple.getCols() == 6
                && simple.getStartCell().equals(new Cell(0, 0))
                && simple.getGoalCell().equals(new Cell(4, 5))
                && simple.getCell(0, 2).getCost() == 8.0
                && simple.getCell(0, 4).isBlocked(),
                "Load resources/maps/simple_matrix.csv");

        Grid spaced = GridFileLoader.parseCsv("S , 15, 15, G \n 1 , # , # , 1 \n 1 , 1 , 1 , 1 ");
        assertTrue(spaced.getRows() == 3 && spaced.getCols() == 4
                && spaced.getStartCell().equals(new Cell(0, 0))
                && spaced.getGoalCell().equals(new Cell(0, 3))
                && spaced.getCell(0, 1).getCost() == 15.0
                && spaced.getCell(1, 1).isBlocked(),
                "Trim spaces around CSV cell values");
    }

    private static void testRejectNonCsvAndMissingFile() {
        boolean rejectedJson = false;
        try {
            Grid.fromFile("pom.xml");
        } catch (InvalidGridException e) {
            rejectedJson = e.getMessage().toLowerCase().contains(".csv");
        } catch (IOException ignored) {
        }
        assertTrue(rejectedJson, "Reject non-CSV file");

        boolean rejectedMissing = false;
        try {
            Grid.fromFile("resources/maps/does_not_exist.csv");
        } catch (IOException e) {
            rejectedMissing = true;
        }
        assertTrue(rejectedMissing, "Throw IOException when CSV file does not exist");
    }

    private static void testRejectMultipleStarts() {
        boolean threw = false;
        try {
            GridFileLoader.parseCsv("S,1,1\n1,S,E\n");
        } catch (InvalidGridException e) {
            threw = e.getMessage().toLowerCase().contains("multiple start");
        }
        assertTrue(threw, "Reject CSV with multiple START cells");
    }

    private static void testRejectMultipleGoals() {
        boolean threw = false;
        try {
            GridFileLoader.parseCsv("S,1,G\n1,E,1\n");
        } catch (InvalidGridException e) {
            threw = e.getMessage().toLowerCase().contains("multiple goal");
        }
        assertTrue(threw, "Reject CSV with multiple GOAL/END cells");
    }

    private static void testRejectJaggedAndInvalidCsv() {
        boolean threwJagged = false;
        try {
            GridFileLoader.parseCsv("S,1,G\n1,1\n");
        } catch (InvalidGridException e) {
            threwJagged = true;
        }
        assertTrue(threwJagged, "Reject jagged CSV matrix");

        boolean threwEmptyCell = false;
        try {
            GridFileLoader.parseCsv("S,,G\n1,1,1\n");
        } catch (InvalidGridException e) {
            threwEmptyCell = true;
        }
        assertTrue(threwEmptyCell, "Reject empty CSV cell");

        boolean threwUnknown = false;
        try {
            GridFileLoader.parseCsv("S,INVALID,E");
        } catch (InvalidGridException e) {
            threwUnknown = true;
        }
        assertTrue(threwUnknown, "Reject unrecognized CSV cell token");
    }

    private static void testDijkstraVsBfsOnWeightedGrid() throws IOException {
        Grid grid = Grid.fromFile("resources/maps/weighted_comparison.csv");
        PathRequest req = new PathRequest(grid);

        Path bfsPath = new BFSPathFinder().findPath(req);
        Path dijPath = new DijkstraPathFinder().findPath(req);

        assertTrue(!bfsPath.isEmpty() && !dijPath.isEmpty(), "Both BFS and Dijkstra find paths");
        assertTrue(bfsPath.getLength() <= dijPath.getLength(),
                "BFS finds fewest-hop path (len=" + bfsPath.getLength() + ")");
        assertTrue(dijPath.getTotalCost() < bfsPath.getTotalCost(),
                "Dijkstra finds cheaper weighted path (" + dijPath.getTotalCost() + " < " + bfsPath.getTotalCost() + ")");
        assertTrue(Math.abs(dijPath.getTotalCost() - 7.0) < 1e-6,
                "Dijkstra exact optimal cost on weighted_comparison.csv = 7.0");
    }

    private static void testParallelAlgorithmsMatchSequential() throws IOException {
        Grid grid = Grid.fromFile("resources/maps/weighted_maze.csv");
        PathRequest req = new PathRequest(grid);

        Path seqBfs = new BFSPathFinder().findPath(req);
        Path parBfs = new ParallelBFSPathFinder(4).findPath(req);
        assertTrue(seqBfs.getLength() == parBfs.getLength() && !parBfs.isEmpty(),
                "ParallelBFS matches BFS shortest step count (" + seqBfs.getLength() + ")");

        Path seqDij = new DijkstraPathFinder().findPath(req);
        Path parDij = new ParallelDijkstraPathFinder(4).findPath(req);
        assertTrue(!parDij.isEmpty() && Math.abs(seqDij.getTotalCost() - parDij.getTotalCost()) < 1e-6,
                "ParallelDijkstra matches Dijkstra optimal cost (" + seqDij.getTotalCost() + ")");
    }

    private static void testSequentialAndParallelEngines() throws IOException {
        Grid grid = Grid.fromFile("resources/maps/weighted_maze.csv");
        List<PathRequest> requests = new ArrayList<>();
        requests.add(new PathRequest(grid, 0, 0, 7, 9));
        requests.add(new PathRequest(grid, 0, 0, 2, 4));
        requests.add(new PathRequest(grid, 4, 0, 7, 9));

        SequentialPathfindingEngine seqEngine = new SequentialPathfindingEngine(new DijkstraPathFinder());
        ParallelPathfindingEngine parEngine = new ParallelPathfindingEngine(4, new DijkstraPathFinder());

        List<Path> seqPaths = seqEngine.findPaths(requests);
        List<Path> parPaths = parEngine.findPaths(requests);

        boolean allMatch = seqPaths.size() == parPaths.size();
        for (int i = 0; i < seqPaths.size() && allMatch; i++) {
            if (Math.abs(seqPaths.get(i).getTotalCost() - parPaths.get(i).getTotalCost()) > 1e-6) {
                allMatch = false;
            }
        }
        assertTrue(allMatch, "SequentialPathfindingEngine and ParallelPathfindingEngine produce identical costs");
    }

    private static void testRandomizedGridsEquivalence() {
        Random rng = new Random(42);
        IPathFinder seqBfs = new BFSPathFinder();
        IPathFinder parBfs = new ParallelBFSPathFinder(4);
        IPathFinder seqDij = new DijkstraPathFinder();
        IPathFinder parDij = new ParallelDijkstraPathFinder(4);

        boolean allMatched = true;
        for (int trial = 0; trial < 20; trial++) {
            Grid grid = new Grid(25, 25);
            for (int r = 0; r < 25; r++) {
                for (int c = 0; c < 25; c++) {
                    if ((r == 0 && c == 0) || (r == 24 && c == 24)) {
                        continue;
                    }
                    double roll = rng.nextDouble();
                    if (roll < 0.22) {
                        grid.setCellState(r, c, Cell.CellState.BLOCKED);
                    } else {
                        grid.setCellWeight(r, c, 1 + rng.nextInt(9));
                    }
                }
            }
            PathRequest req = new PathRequest(grid, 0, 0, 24, 24);
            Path sb = seqBfs.findPath(req);
            Path pb = parBfs.findPath(req);
            Path sd = seqDij.findPath(req);
            Path pd = parDij.findPath(req);

            if (sb.getLength() != pb.getLength()) {
                allMatched = false;
                break;
            }
            if (sd.isEmpty() != pd.isEmpty() || Math.abs(sd.getTotalCost() - pd.getTotalCost()) > 1e-6) {
                allMatched = false;
                break;
            }
        }
        assertTrue(allMatched, "20 randomized 25x25 weighted grids: Parallel BFS & Dijkstra match Sequential");
    }

    private static void testGridPanelEditingAfterImportAndResize() throws IOException {
        GridPanel panel = new GridPanel(new Grid(10, 10), 44);
        Grid imported = Grid.fromFile("resources/maps/weighted_comparison.csv");
        panel.setGrid(imported);

        int cellSize = 48; // 520 / max(3, 4) clamped to 48
        int xCol1 = cellSize + 10;
        int yRow2 = 2 * cellSize + 10;

        MouseEvent leftBlock = new MouseEvent(
                panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                InputEvent.BUTTON1_DOWN_MASK, xCol1, yRow2, 1, false, MouseEvent.BUTTON1);
        panel.getMouseListeners()[0].mousePressed(leftBlock);
        assertTrue(panel.getGrid().getCell(2, 1).isBlocked(),
                "Left-click blocks cell (2,1) after CSV import");

        MouseEvent rightClear = new MouseEvent(
                panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                InputEvent.BUTTON3_DOWN_MASK, xCol1, yRow2, 1, false, MouseEvent.BUTTON3);
        panel.getMouseListeners()[0].mousePressed(rightClear);
        assertTrue(!panel.getGrid().getCell(2, 1).isBlocked(),
                "Right-click clears cell (2,1) after CSV import");

        Grid resized = panel.getGrid().resized(5, 6);
        panel.setGrid(resized);
        MouseEvent blockNewCell = new MouseEvent(
                panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                InputEvent.BUTTON1_DOWN_MASK, 5 * cellSize + 10, 4 * cellSize + 10, 1, false, MouseEvent.BUTTON1);
        panel.getMouseListeners()[0].mousePressed(blockNewCell);
        assertTrue(panel.getGrid().getCell(4, 5).isBlocked(),
                "Left-click blocks newly resized cell (4,5) after manual resize");
    }
}
