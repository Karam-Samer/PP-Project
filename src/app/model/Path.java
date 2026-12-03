package app.model;

import java.util.Collections;
import java.util.List;

public class Path {
    private final List<Cell> cells;

    //---------------------------------constructors-------------------------------------

    public Path(){
        this.cells = Collections.emptyList();
    }

    public Path(List<Cell> cells){
        this.cells = (cells == null) ? Collections.emptyList() : List.copyOf(cells);
    }

    //---------------------------------getters and setters----------------------------------------

    public List<Cell> getCells(){
        return cells;
    }

    //---------------------------------methods----------------------------------------

    public boolean isEmpty(){
        return cells.isEmpty();
    }

    public int getLength(){
        return cells.size();
    }

    /**
     * Computes the cumulative traversal cost along the path (excluding the start cell).
     */
    public double getTotalCost(){
        if (cells.size() <= 1){
            return 0.0;
        }
        double total = 0.0;
        for (int i = 1; i < cells.size(); i++){
            total += cells.get(i).getCost();
        }
        return total;
    }

}//class Path