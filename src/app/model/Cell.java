package app.model;

import java.util.Objects;

public class Cell{

    public enum CellState{
        EMPTY,
        BLOCKED,
        START,
        END
    }

    private final int row;
    private final int col;
    private CellState state;
    private double cost = 1.0;

    //------------------------------Constructor------------------------------

    public Cell(int row, int col){
        this.row = row;
        this.col = col;
    }

    public Cell(int row, int col, double cost){
        this(row, col, CellState.EMPTY, cost);
    }

    public Cell(int row, int col, CellState state){
        this(row, col, state, 1.0);
    }

    public Cell(int row, int col, CellState state, double cost){
        validateWeight(cost);
        this.row = row;
        this.col = col;
        this.state = (state == null) ? CellState.EMPTY : state;
        this.cost = cost;
    }

    //------------------------------setters and getters------------------------------

    public int getRow(){
        return row;
    }

    public int getCol(){
        return col;
    }

    public double getCost(){
        return cost;
    }

    public double getWeight(){
        return cost;
    }

    public CellState getCellState(){
        return state;
    }

    public void setCellState(CellState state){
        this.state = state;
    }

    public void setCost(double cost){
        this.cost = cost;
    }

    public void setWeight(double weight){
        validateWeight(weight);
        this.cost = weight;
    }

    private static void validateWeight(double weight){
        if (Double.isNaN(weight) || Double.isInfinite(weight) || weight < 0.0){
            throw new IllegalArgumentException("Cell weight must be non-negative and finite, got: " + weight);
        }
    }

    //------------------------------methods------------------------------

    public void setBlocked(boolean blocked){
        this.state = blocked ? CellState.BLOCKED : CellState.EMPTY;
    }

    public boolean isBlocked(){
        return (state == CellState.BLOCKED);
    }

    @Override
    public boolean equals(Object o){
        if (this == o){
            return true;
        }

        if (!(o instanceof Cell)){
            return false;
        }

        Cell other = (Cell) o;
        return (row == other.row) && (col == other.col);
    }//equals()

    @Override
    public int hashCode(){
        return Objects.hash(row, col);
    }

    @Override
    public String toString(){
        return "(" + row + "," + col + ")";
    }

}//class Cell

