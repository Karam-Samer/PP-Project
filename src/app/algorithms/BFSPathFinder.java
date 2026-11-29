package app.algorithms;

import app.model.Cell;
import app.model.Grid;
import app.model.Path;
import app.model.PathRequest;

import java.util.*;

public class BFSPathFinder implements IPathFinder{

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

        Queue<Cell> queue = new ArrayDeque<>();
        Set<Cell> visited = new HashSet<>();
        Map<Cell, Cell> parentMap = new HashMap<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()){
            Cell current = queue.poll();

            if(current.equals(goal)){
                return buildPath(parentMap, start, goal);
            }

            for (Cell neighbor : grid.getNeighbors(current)){

                if(grid.isWalkable(neighbor) && !visited.contains(neighbor)){
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.add(neighbor);
                }

            }

        }//while

        return new Path();
    }//findPath()

    private Path buildPath(Map<Cell, Cell> parentMap, Cell start, Cell goal){
        List<Cell> pathCells = new ArrayList<>();
        Cell current = goal;

        while (current != null){
            pathCells.add(current);

            if(current.equals(start)){
                break;
            }

            current = parentMap.get(current);
        }

        Collections.reverse(pathCells);
        return new Path(pathCells);
    }//buildPath()

}//class BFSPathFinder