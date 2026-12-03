package app.algorithms;

import app.model.Cell;
import app.model.Grid;
import app.model.Path;
import app.model.PathRequest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.ReentrantLock;


public class ParallelDijkstraPathFinder implements IPathFinder{

    //--------------------------------------------classes----------------------------------------

    private static final class NodeEntry implements Comparable<NodeEntry>{
        final int index;
        final double cost;

        NodeEntry(int index, double cost){
            this.index = index;
            this.cost = cost;
        }

        @Override
        public int compareTo(NodeEntry other){
            return Double.compare(this.cost, other.cost);
        }

    }//class nodeEntry

    private static final class SearchState{
        final Grid grid;
        final int rows;
        final int cols;
        final int startIdx;
        final int goalIdx;

        final double[] distF;
        final double[] distB;
        final int[] parentF;
        final int[] nextB;
        final boolean[] settledF;
        final boolean[] settledB;

        final PriorityQueue<NodeEntry> pqF = new PriorityQueue<>();
        final PriorityQueue<NodeEntry> pqB = new PriorityQueue<>();
        final ReentrantLock lock = new ReentrantLock();

        double bestCost = Double.POSITIVE_INFINITY;
        int meetNode = -1;
        boolean forwardDone = false;
        boolean backwardDone = false;

        //----------------------------------------constructor----------------------------------------

        SearchState(Grid grid, int rows, int cols, int startIdx, int goalIdx){
            this.grid = grid;
            this.rows = rows;
            this.cols = cols;
            this.startIdx = startIdx;
            this.goalIdx = goalIdx;

            int total = rows * cols;
            this.distF = new double[total];
            this.distB = new double[total];
            this.parentF = new int[total];
            this.nextB = new int[total];
            this.settledF = new boolean[total];
            this.settledB = new boolean[total];

            Arrays.fill(distF, Double.POSITIVE_INFINITY);
            Arrays.fill(distB, Double.POSITIVE_INFINITY);
            Arrays.fill(parentF, -1);
            Arrays.fill(nextB, -1);

            distF[startIdx] = 0.0;
            distB[goalIdx] = 0.0;
            pqF.add(new NodeEntry(startIdx, 0.0));
            pqB.add(new NodeEntry(goalIdx, 0.0));
        }//constructor

        //-----------------------------------------methods-----------------------------------------

        boolean isDone(){

            if(forwardDone && backwardDone){
                return true;
            }

            if(Double.isInfinite(bestCost)){
                return pqF.isEmpty() || pqB.isEmpty();
            }

            double minF = pqF.isEmpty() ? Double.POSITIVE_INFINITY : pqF.peek().cost;
            double minB = pqB.isEmpty() ? Double.POSITIVE_INFINITY : pqB.peek().cost;
            return minF + minB >= bestCost;
        }//isDone

    }//class searchState

    //---------------------------------------Variables------------------------------

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};
    private final int numThreads;

    //---------------------------Constructors-------------------------------------------

    public ParallelDijkstraPathFinder(){
        this(Math.max(2, Runtime.getRuntime().availableProcessors()));
    }

    public ParallelDijkstraPathFinder(int numThreads){

        if(numThreads < 1){
            throw new IllegalArgumentException("numThreads must be at least 1");
        }

        this.numThreads = numThreads;
    }

    //---------------------------------------getters---------------------------------------

    public int getNumThreads(){
        return numThreads;
    }

    //-------------------------------------------methods-------------------------------------------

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

        if(start == null || goal == null || !grid.isWalkable(start) || !grid.isWalkable(goal)){
            return new Path();
        }

        if(start.equals(goal)){
            return new Path(List.of(start));
        }

        if(numThreads == 1){
            return new DijkstraPathFinder().findPath(request);
        }

        int rows = grid.getRows();
        int cols = grid.getCols();
        int startIdx = start.getRow() * cols + start.getCol();
        int goalIdx = goal.getRow() * cols + goal.getCol();

        SearchState state = new SearchState(grid, rows, cols, startIdx, goalIdx);
        ExecutorService threadPool = Executors.newFixedThreadPool(2);

        try {
            Callable<Void> forwardWorker = () -> {
                runWorker(state, true);
                return null;
            };
            Callable<Void> backwardWorker = () -> {
                runWorker(state, false);
                return null;
            };

            Future<Void> forwardFuture = threadPool.submit(forwardWorker);
            Future<Void> backwardFuture = threadPool.submit(backwardWorker);

            forwardFuture.get();
            backwardFuture.get();
        } 
        catch(InterruptedException e){
            Thread.currentThread().interrupt();
            throw new RuntimeException("Parallel Dijkstra was interrupted", e);
        } 
        catch(ExecutionException e){
            if(e.getCause() instanceof RuntimeException re){
                throw re;
            }
            throw new RuntimeException("Parallel Dijkstra worker failed", e);
        }
        finally {
            threadPool.shutdown();
        }

        if(state.meetNode == -1 || Double.isInfinite(state.bestCost)){
            return new Path();
        }
        return reconstructPath(state);
    }

    private void runWorker(SearchState state, boolean forward){
        PriorityQueue<NodeEntry> pq = forward ? state.pqF : state.pqB;
        boolean[] settled = forward ? state.settledF : state.settledB;
        double[] myDist = forward ? state.distF : state.distB;
        double[] otherDist = forward ? state.distB : state.distF;
        int[] link = forward ? state.parentF : state.nextB;

        while (true){
            state.lock.lock();
            try {
                if(state.isDone()){
                    markDone(state, forward);
                    return;
                }

                NodeEntry current = pollNext(pq, settled, myDist);
                if(current == null){
                    markDone(state, forward);
                    return;
                }

                int u = current.index;
                settled[u] = true;
                updateMeeting(state, u);

                int r = u / state.cols;
                int c = u % state.cols;
                Cell uCell = state.grid.getCell(r, c);
                double baseDist = myDist[u];

                for (int d = 0; d < 4; d++){
                    int nr = r + DR[d];
                    int nc = c + DC[d];
                    if(nr < 0 || nr >= state.rows || nc < 0 || nc >= state.cols){
                        continue;
                    }

                    Cell neighbor = state.grid.getCell(nr, nc);
                    if(neighbor == null || neighbor.isBlocked()){
                        continue;
                    }

                    int v = nr * state.cols + nc;
                    if(settled[v]){
                        continue;
                    }

                    // Entering v in forward search costs neighbor.getCost();
                    // stepping backward from u to v represents forward edge v -> u (cost = uCell.getCost()).
                    double stepWeight = forward ? neighbor.getCost() : uCell.getCost();
                    if(Double.isNaN(stepWeight) || stepWeight < 0.0){
                        throw new IllegalArgumentException(
                                "Dijkstra requires non-negative cell weights, found: " + stepWeight);
                    }

                    double newDist = baseDist + stepWeight;
                    if(newDist < myDist[v]){
                        myDist[v] = newDist;
                        link[v] = u;
                        pq.add(new NodeEntry(v, newDist));

                        if(otherDist[v] < Double.POSITIVE_INFINITY){
                            double candidate = newDist + otherDist[v];
                            if(candidate < state.bestCost){
                                state.bestCost = candidate;
                                state.meetNode = v;
                            }
                        }
                    }
                }
            } finally {
                state.lock.unlock();
            }
        }
    }

    private void markDone(SearchState state, boolean forward){
        if(forward){
            state.forwardDone = true;
        } else {
            state.backwardDone = true;
        }
    }

    private void updateMeeting(SearchState state, int node){
        if(state.distF[node] < Double.POSITIVE_INFINITY && state.distB[node] < Double.POSITIVE_INFINITY){
            double candidate = state.distF[node] + state.distB[node];
            if(candidate < state.bestCost){
                state.bestCost = candidate;
                state.meetNode = node;
            }
        }
    }

    private NodeEntry pollNext(PriorityQueue<NodeEntry> pq, boolean[] settled, double[] dist){
        while (!pq.isEmpty()){
            NodeEntry entry = pq.poll();
            if(!settled[entry.index] && entry.cost <= dist[entry.index]){
                return entry;
            }
        }
        return null;
    }

    private Path reconstructPath(SearchState state){
        List<Cell> prefix = new ArrayList<>();
        int cur = state.meetNode;

        while (cur != -1){
            prefix.add(state.grid.getCell(cur / state.cols, cur % state.cols));
            if(cur == state.startIdx) break;
            cur = state.parentF[cur];
        }

        List<Cell> result = new ArrayList<>(prefix.size());

        for (int i = prefix.size() - 1; i >= 0; i--){
            result.add(prefix.get(i));
        }

        cur = state.nextB[state.meetNode];

        while (cur != -1){
            result.add(state.grid.getCell(cur / state.cols, cur % state.cols));
            if(cur == state.goalIdx) break;
            cur = state.nextB[cur];
        }

        return new Path(result);
    }//reconstructPath()

}//ParallelDijkstraPathFinder
