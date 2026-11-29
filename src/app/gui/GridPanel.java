package app.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

import app.model.*;

public class GridPanel extends JPanel{

    private final Grid grid;
    private final int cellSize;
    private Path currentPath;
    private boolean showGrid = true;
    private boolean editingEnabled = true;

    //--------------------------------------Constructor--------------------------------------

    public GridPanel(Grid grid, int cellSize){
        this.grid = grid;
        this.cellSize = cellSize;
        setPreferredSize(new Dimension(grid.getCols() * cellSize, grid.getRows() * cellSize));
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e){
                if(!editingEnabled){
                    return;
                }

                int col = e.getX() / cellSize;
                int row = e.getY() / cellSize;
                Cell clicked = grid.getCell(row, col);

                if(clicked == null){
                    return;
                }

                boolean isLeft = SwingUtilities.isLeftMouseButton(e);
                boolean isRight = SwingUtilities.isRightMouseButton(e);
                boolean shiftDown = e.isShiftDown();

                if(shiftDown && isRight){
                    grid.setStartCell(row, col);
                }
                else if(shiftDown && isLeft){
                    grid.setGoalCell(row, col);
                }
                else if(isRight){
                    cellToEmpty(clicked);
                }
                else if(isLeft){
                    clicked.setCellState(Cell.CellState.BLOCKED);
                }

                repaint();
            } // mousePressed()

        }); // mouseListener()

    }//Constructor()

    //--------------------------------------getters and setters--------------------------------------

    public void setStart(Cell start){
        this.grid.setStartCell(start);
        repaint();
    }

    public void setGoal(Cell goal){
        this.grid.setGoalCell(goal);
        repaint();
    }

    public void setPath(Path path){
        this.currentPath = path;
        repaint();
    }

    public Cell getStart(){ 
        return this.grid.getStartCell(); 
    }

    public Cell getGoal(){ 
        return this.grid.getGoalCell(); 
    }

    public Grid getGrid(){ 
        return grid; 
    }

    public void setEditingEnabled(boolean enabled){
        this.editingEnabled = enabled;
    }

    //--------------------------------------methods--------------------------------------

    //helper method
    private void cellToEmpty(Cell cell){

        if(cell == null){
            return;
        }

        if(cell.equals(grid.getStartCell())){
            grid.setCellState(cell.getRow(), cell.getCol(), Cell.CellState.EMPTY);
            grid.refreshStartGoal();
        }
        else if(cell.equals(grid.getGoalCell())){
            grid.setCellState(cell.getRow(), cell.getCol(), Cell.CellState.EMPTY);
            grid.refreshStartGoal();
        }
        else{
            cell.setCellState(Cell.CellState.EMPTY);
        }

    }//cellToEmpty()

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        Cell start = grid.getStartCell();
        Cell goal = grid.getGoalCell();

        Set<Cell> pathCells = new HashSet<>();

        if(currentPath != null){
            pathCells.addAll(currentPath.getCells());
        }

        for(int r = 0; r < grid.getRows(); r++){

            for(int c = 0; c < grid.getCols(); c++){

                Cell cell = grid.getCell(r, c);

                int x = c * cellSize;
                int y = r * cellSize;

                // Determine cell color
                if(cell.equals(start)){
                    g2.setColor(new Color(231, 76, 60)); // Start : Red
                }
                else if(cell.equals(goal)){
                    g2.setColor(new Color(46, 204, 113)); // Goal : Green
                }
                else if(!grid.isWalkable(cell)){
                    g2.setColor(Color.DARK_GRAY); // Obstacle : Dark Gray
                }
                else if(pathCells.contains(cell)){
                    g2.setColor(new Color(52, 152, 219)); // Path : sky blue
                }
                else{
                    g2.setColor(Color.WHITE); // Empty : White
                }

                g2.fillRect(x, y, cellSize, cellSize);

                if(showGrid){
                    g2.setColor(Color.LIGHT_GRAY);
                    g2.drawRect(x, y, cellSize, cellSize);
                }

            }//for

        }//for

        g2.dispose();
    }//paintComponent()

}//class GridPanel
