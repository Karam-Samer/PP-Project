package app.algorithms;

import app.model.Cell;
import app.model.Grid;
import app.model.Path;
import app.model.PathRequest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;


public class DijkstraPathFinder implements IPathFinder {

    private static final class NodeEntry implements Comparable<NodeEntry> {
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
    }//class NodeEntry

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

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

        double[] dist = new double[totalCells];
        int[] parent = new int[totalCells];
        boolean[] settled = new boolean[totalCells];

        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);

        PriorityQueue<NodeEntry> pq = new PriorityQueue<>();
        dist[startIdx] = 0.0;
        pq.add(new NodeEntry(startIdx, 0.0));

        while(!pq.isEmpty()){
            NodeEntry current = pq.poll();
            int u = current.index;

            if(settled[u] || current.cost > dist[u]){
                continue;
            }

            settled[u] = true;

            if(u == goalIdx){
                return buildPath(grid, cols, parent, startIdx, goalIdx);
            }

            int r = u / cols;
            int c = u % cols;
            double currentDist = dist[u];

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

                int v = nr * cols + nc;
                if(settled[v]){
                    continue;
                }

                double stepWeight = neighbor.getCost();

                if(Double.isNaN(stepWeight) || stepWeight < 0.0){
                    throw new IllegalArgumentException(
                        "Dijkstra requires non-negative cell weights, found "
                        + stepWeight
                        + " at "
                        + neighbor
                    );
                }

                double newCost = currentDist + stepWeight;

                if(newCost < dist[v]){
                    dist[v] = newCost;
                    parent[v] = u;
                    pq.add(new NodeEntry(v, newCost));
                }

            }//for

        }//while

        return new Path();
    }//findPath()

    private Path buildPath(Grid grid, int cols, int[] parent, int startIdx, int goalIdx){
        List<Cell> pathCells = new ArrayList<>();
        int current = goalIdx;

        while(current != -1){
            int r = current / cols;
            int c = current % cols;
            pathCells.add(grid.getCell(r, c));
            if(current == startIdx) break;
            current = parent[current];
        }

        Collections.reverse(pathCells);
        return new Path(pathCells);
    }//buildPath()

}//class DijkstraPathFinder
