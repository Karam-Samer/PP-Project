package app.model;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Grid{
    private final int rows;
    private final int cols;
    private final Cell[][] cells;
    private Cell startCell = null;
    private Cell goalCell = null;

    //------------------------------Constructor------------------------------

    public Grid(int rows, int cols){
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];

        for(int r = 0; r < rows; r++){

            for(int c = 0; c < cols; c++){
                cells[r][c] = new Cell(r, c);
            }

        }

    }//Grid()

    public Grid(int rows, int cols, double defaultWeight){
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];

        for(int r = 0; r < rows; r++){

            for(int c = 0; c < cols; c++){
                cells[r][c] = new Cell(r, c, defaultWeight);
            }

        }

    }//Grid()

    public Grid(Cell[][] matrix){
        if(matrix == null || matrix.length == 0 || matrix[0] == null || matrix[0].length == 0){
            throw new InvalidGridException("Grid matrix must not be null or empty.");
        }

        this.rows = matrix.length;
        this.cols = matrix[0].length;
        this.cells = new Cell[rows][cols];

        Cell foundStart = null;
        Cell foundGoal = null;

        for(int r = 0; r < rows; r++){
            if(matrix[r] == null || matrix[r].length != cols){
                throw new InvalidGridException("Grid matrix must be rectangular (jagged row at index " + r + ").");
            }

            for(int c = 0; c < cols; c++){
                Cell src = matrix[r][c];
                Cell copy = (src == null)
                        ? new Cell(r, c, Cell.CellState.EMPTY, 1.0)
                        : new Cell(r, c, src.getCellState(), src.getCost());

                if(copy.getCellState() == Cell.CellState.START){
                    if(foundStart != null){
                        throw new InvalidGridException(
                                "Multiple START cells found at " + foundStart + " and " + copy + ".");
                    }
                    foundStart = copy;
                } else if(copy.getCellState() == Cell.CellState.END){
                    if(foundGoal != null){
                        throw new InvalidGridException(
                                "Multiple GOAL/END cells found at " + foundGoal + " and " + copy + ".");
                    }
                    foundGoal = copy;
                }

                cells[r][c] = copy;
            }
        }

        this.startCell = foundStart;
        this.goalCell = foundGoal;
    }//Grid()

    //------------------------------setters and getters------------------------------

    public int getRows(){
        return rows;
    }

    public int getCols(){
        return cols;
    }

    public Cell getCell(int row, int col){

        if(row < 0 || row >= rows || col < 0 || col >= cols){
            return null;
        }

        return cells[row][col];
    }

    public Cell getStartCell(){
        return startCell;
    }

    public Cell getGoalCell(){
        return goalCell;
    }

    public void setStartCell(int row, int col){
        Cell cell = getCell(row, col);

        if(cell == null){
            return;
        }

        if(cell.equals(goalCell)){
            goalCell = null;
        }

        if(
            startCell != null 
            && !startCell.equals(cell)
            && startCell.getCellState() == Cell.CellState.START
        ){
            startCell.setCellState(Cell.CellState.EMPTY);
        }

        startCell = cell;
        startCell.setCellState(Cell.CellState.START);
    }//setStartCell()

    public void setStartCell(Cell startCell){
        if(startCell != null){
            setStartCell(startCell.getRow(), startCell.getCol());
        }
    }   

    public void setGoalCell(int row, int col){
        Cell cell = getCell(row, col);

        if(cell == null){
            return;
        }

        if(cell.equals(startCell)){
            startCell = null;
        }

        if(
            goalCell != null 
            && !goalCell.equals(cell) 
            && goalCell.getCellState() == Cell.CellState.END
        ){
            goalCell.setCellState(Cell.CellState.EMPTY);
        }

        goalCell = cell;
        goalCell.setCellState(Cell.CellState.END);
    }//setGoalCell()

    public void setGoalCell(Cell goalCell){

        if(goalCell != null){
            setGoalCell(goalCell.getRow(), goalCell.getCol());
        }

    }

    //------------------------------methods------------------------------

    public static Grid fromFile(String filePath) throws IOException{
        return GridFileLoader.load(filePath);
    }

    public static Grid fromFile(File file) throws IOException{
        return GridFileLoader.load(file);
    }

    public static Grid fromFile(Path path) throws IOException{
        return GridFileLoader.load(path);
    }

    public void refreshStartGoal(){
        Cell foundStart = null;
        Cell foundGoal = null;

        for(int r = 0; r < rows; r++){

            for(int c = 0; c < cols; c++){
                Cell current = cells[r][c];
                Cell.CellState state = current.getCellState();

                if(state == Cell.CellState.START){

                    if(foundStart == null){
                        foundStart = current;
                    } 
                    else{
                        current.setCellState(Cell.CellState.EMPTY);
                    }

                }
                else if(state == Cell.CellState.END){

                    if(foundGoal == null){
                        foundGoal = current;
                    }
                    else{
                        current.setCellState(Cell.CellState.EMPTY);
                    }

                }

            }//for

        }//for

        this.startCell = foundStart;
        this.goalCell = foundGoal;
    } // refreshStartGoal()

    private void clearState(Cell.CellState targetState){

        for(int r = 0; r < rows; r++){

            for(int c = 0; c < cols; c++){

                if(cells[r][c].getCellState() == targetState){
                    cells[r][c].setCellState(Cell.CellState.EMPTY);
                }

            }

        }

    }//clearState()

    public List<Cell> getCellsByState(Cell.CellState state){
        List<Cell> matches = new ArrayList<>();

        if(state == null){
            return matches;
        }

        for(int r = 0; r < rows; r++){

            for(int c = 0; c < cols; c++){

                if(cells[r][c].getCellState() == state){
                    matches.add(cells[r][c]);
                }

            }

        }

        return matches;
    }//getCellsByState()

    public boolean isWalkable(Cell cell){

        if(cell == null){
            return false;
        }

        Cell target = getCell(cell.getRow(), cell.getCol());
        return (target != null) && (!target.isBlocked());
    }//isWalkable()

    public void setCellState(int row, int col, Cell.CellState state){
        Cell cell = getCell(row, col);

        if(cell != null){
            cell.setCellState(state);
        }

    }//setCellState()

    public void setCellWeight(int row, int col, double weight){
        Cell cell = getCell(row, col);

        if(cell != null){
            cell.setWeight(weight);
        }
    }

    public void setCell(int row, int col, Cell.CellState state, double weight){
        Cell cell = getCell(row, col);
        if(cell == null) return;

        if(state == Cell.CellState.START){
            setStartCell(row, col);
        } 
        else if(state == Cell.CellState.END){
            setGoalCell(row, col);
        } 
        else{

            if(cell.equals(startCell)){
                startCell = null;
            }
            if(cell.equals(goalCell)){
                goalCell = null;
            }

            cell.setCellState(state);
        }

        cell.setWeight(weight);
    }

    public void reset(){
        startCell = null;
        goalCell = null;

        for(int r = 0; r < rows; r++){

            for(int c = 0; c < cols; c++){
                cells[r][c].setCellState(Cell.CellState.EMPTY);
                cells[r][c].setWeight(1.0);
            }

        }

    }

    public Grid expanded(int extraRows, int extraCols){

        if(extraRows < 0 || extraCols < 0){
            throw new IllegalArgumentException("Extra rows and columns must be non-negative.");
        }

        return resized(rows + extraRows, cols + extraCols);
    }

    public Grid resized(int newRows, int newCols){

        if(newRows < 1 || newCols < 1){
            throw new IllegalArgumentException("Grid dimensions must be at least 1x1.");
        }

        Grid resized = new Grid(newRows, newCols);
        int copyRows = Math.min(rows, newRows);
        int copyCols = Math.min(cols, newCols);

        for(int r = 0; r < copyRows; r++){

            for(int c = 0; c < copyCols; c++){
                Cell src = cells[r][c];
                Cell.CellState state = src.getCellState();
                double weight = src.getCost();

                if(src.equals(startCell)){
                    resized.setStartCell(r, c);
                    resized.getCell(r, c).setWeight(weight);
                }
                else if(src.equals(goalCell)){
                    resized.setGoalCell(r, c);
                    resized.getCell(r, c).setWeight(weight);
                }
                else{
                    resized.getCell(r, c).setCellState(state);
                    resized.getCell(r, c).setWeight(weight);
                }

            }

        }

        return resized;
    }//resized()

    public List<Cell> getNeighbors(Cell cell){
        List<Cell> neighbors = new ArrayList<>();
        
        if(cell == null){
            return neighbors;
        }

        int[][] dirs = { 
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
        };

        for(int[] d : dirs){
            Cell next = getCell(cell.getRow() + d[0], cell.getCol() + d[1]);

            if(next != null){
                neighbors.add(next);
            }

        }

        return neighbors;
    }//getNeighbors()

}//class Grid


