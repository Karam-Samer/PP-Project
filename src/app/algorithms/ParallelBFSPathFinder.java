package app.algorithms;

import app.model.Cell;
import app.model.Grid;
import app.model.Path;
import app.model.PathRequest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicIntegerArray;


public class ParallelBFSPathFinder implements IPathFinder{

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};
    private static final int PARALLEL_THRESHOLD = 4;
    private final int numThreads;

    //---------------------------------------Constructor---------------------------------------

    public ParallelBFSPathFinder(){
        this(Math.max(2, Runtime.getRuntime().availableProcessors()));
    }

    public ParallelBFSPathFinder(int numThreads){

        if(numThreads < 1){
            throw new IllegalArgumentException("numThreads must be at least 1");
        }

        this.numThreads = numThreads;
    }

    //---------------------------------------getter we el setters---------------------------------------

    public int getNumThreads(){
        return numThreads;
    }

    //---------------------------------------methods---------------------------------------

    @Override
    public Path findPath(PathRequest request){

        if(request == null){
            return new Path();
        }

        Grid grid = request.getGrid();
        Cell reqStart = request.getStart();
        Cell reqGoal = request.getGoal();

        if(grid == null || reqStart == null || reqGoal == null){
            return new Path();
        }

        Cell start = grid.getCell(reqStart.getRow(), reqStart.getCol());
        Cell goal = grid.getCell(reqGoal.getRow(), reqGoal.getCol());

        if(
            start == null 
            || goal == null 
            || !grid.isWalkable(start) 
            || !grid.isWalkable(goal)
        ){
            return new Path();
        }

        if(start.equals(goal)){
            return new Path(List.of(start));
        }

        int rows = grid.getRows();
        int cols = grid.getCols();
        int totalCells = rows * cols;
        int startIdx = start.getRow() * cols + start.getCol();
        int goalIdx = goal.getRow() * cols + goal.getCol();

        AtomicIntegerArray visited = new AtomicIntegerArray(totalCells);
        int[] parent = new int[totalCells];
        Arrays.fill(parent, -1);

        visited.set(startIdx, 1);
        List<Integer> frontier = new ArrayList<>();
        frontier.add(startIdx);

        AtomicBoolean goalFound = new AtomicBoolean(false);
        ExecutorService threadPool = Executors.newFixedThreadPool(numThreads);

        try{

            while(!frontier.isEmpty() && !goalFound.get()){

                if(numThreads == 1 || frontier.size() < PARALLEL_THRESHOLD){
                    frontier = expandRange(grid, rows, cols, goalIdx, frontier,
                            0, frontier.size(), visited, parent, goalFound);
                    continue;
                }

                int workerCount = Math.min(numThreads, frontier.size());
                int chunkSize = (frontier.size() + workerCount - 1) / workerCount;
                List<Future<List<Integer>>> futures = new ArrayList<>(workerCount);
                final List<Integer> currentLevel = frontier;

                for(int w = 0; w < workerCount; w++){
                    int from = w * chunkSize;
                    int to = Math.min(currentLevel.size(), from + chunkSize);
                    if(from >= to){
                        break;
                    }

                    Callable<List<Integer>> worker = () -> expandRange(
                        grid, rows, cols, goalIdx, currentLevel,
                        from, to, visited, parent, goalFound
                    );

                    futures.add(threadPool.submit(worker));
                }

                List<Integer> nextLevel = new ArrayList<>();

                for(Future<List<Integer>> future : futures){
                    nextLevel.addAll(future.get());
                }

                frontier = nextLevel;
            }//while

        }
        catch (InterruptedException e){
            Thread.currentThread().interrupt();
            throw new RuntimeException("Parallel BFS was interrupted", e);
        }
        catch (ExecutionException e){
            throw new RuntimeException("Parallel BFS worker failed", e);
        }
        finally{
            threadPool.shutdown();
        }

        if(!goalFound.get()){
            return new Path();
        }

        return buildPath(grid, cols, parent, startIdx, goalIdx);
    }//findPath()

    private List<Integer> expandRange(
        Grid grid,
        int rows,
        int cols,
        int goalIdx,
        List<Integer> frontier,
        int from,
        int to,
        AtomicIntegerArray visited,
        int[] parent,
        AtomicBoolean goalFound
    ){
        List<Integer> localNext = new ArrayList<>();

        for(int i = from; i < to && !goalFound.get(); i++){
            int current = frontier.get(i);
            int r = current / cols;
            int c = current % cols;

            for(int d = 0; d < 4; d++){
                int nr = r + DR[d];
                int nc = c + DC[d];

                if(nr < 0 || nr >= rows || nc < 0 || nc >= cols){
                    continue;
                }

                Cell neighbor = grid.getCell(nr, nc);

                if(neighbor == null || neighbor.isBlocked()){
                    continue;
                }

                int next = nr * cols + nc;
                if(visited.compareAndSet(next, 0, 1)){
                    parent[next] = current;

                    if(next == goalIdx){
                        goalFound.set(true);
                        return localNext;
                    }

                    localNext.add(next);
                }

            }//for

        }//for

        return localNext;
    }//expandRange()

    private Path buildPath(Grid grid, int cols, int[] parent, int startIdx, int goalIdx){
        List<Cell> pathCells = new ArrayList<>();
        int current = goalIdx;

        while(current != -1){
            pathCells.add(grid.getCell(current / cols, current % cols));

            if(current == startIdx){
                break;
            }

            current = parent[current];
        }

        Collections.reverse(pathCells);
        return new Path(pathCells);
    }//buildPath()

}//ParallelBFSPathFinder
