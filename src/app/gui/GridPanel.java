package app.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

import app.model.*;

public class GridPanel extends JPanel{

    private Grid grid;
    private int cellSize;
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
                handleMousePressed(e);
            }
        }); // mouseListener()

    }//Constructor()

    private void handleMousePressed(MouseEvent e){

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
        boolean ctrlDown = e.isControlDown();

        if(ctrlDown && isLeft){
            promptAndSetWeight(clicked);
        }
        else if(shiftDown && isRight){
            grid.setStartCell(row, col);
        }
        else if(shiftDown && isLeft){
            grid.setGoalCell(row, col);
        }
        else if(isRight){
            cellToEmpty(clicked);
        }
        else if(isLeft){

            boolean wasEndpoint = (
                clicked.equals(grid.getStartCell())
                || clicked.equals(grid.getGoalCell())
            );

            clicked.setCellState(Cell.CellState.BLOCKED);

            if(wasEndpoint){
                grid.refreshStartGoal();
            }

        }

        repaint();
    }//handleMousePressed()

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

    public void setGrid(Grid newGrid){
        if(newGrid == null){
            return;
        }
        this.grid = newGrid;
        this.currentPath = null;
        int maxDim = Math.max(newGrid.getRows(), newGrid.getCols());
        this.cellSize = Math.max(14, Math.min(48, 520 / Math.max(1, maxDim)));
        Dimension size = new Dimension(newGrid.getCols() * cellSize, newGrid.getRows() * cellSize);
        setPreferredSize(size);
        setMinimumSize(size);
        revalidate();
        repaint();
    }

    public void setEditingEnabled(boolean enabled){
        this.editingEnabled = enabled;
    }

    public boolean isEditingEnabled(){
        return editingEnabled;
    }

    //--------------------------------------methods--------------------------------------

    //helper method
    private void promptAndSetWeight(Cell cell){
        if(cell == null){
            return;
        }
        if(cell.isBlocked()){
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot set weight on a blocked cell. Right-click to make it empty first.",
                    "Blocked Cell",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        if(cell.equals(grid.getStartCell()) || cell.equals(grid.getGoalCell())){
            JOptionPane.showMessageDialog(
                    this,
                    "Ctrl+Click an empty cell to set its weight.",
                    "Empty Cell Required",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String currentVal = (cell.getCost() == Math.rint(cell.getCost()))
                ? String.valueOf((long) cell.getCost())
                : String.valueOf(cell.getCost());

        String input = JOptionPane.showInputDialog(
                this,
                "Enter weight (>= 0) for cell " + cell + ":",
                currentVal
        );
        if(input == null){
            return;
        }

        try{
            double weight = Double.parseDouble(input.trim());
            cell.setWeight(weight);
        } catch(IllegalArgumentException ex){
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid non-negative number.",
                    "Invalid Weight",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//promptAndSetWeight()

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
            cell.setWeight(1.0);
        }

    }//cellToEmpty()

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Cell start = grid.getStartCell();
        Cell goal = grid.getGoalCell();

        Set<Cell> pathCells = new HashSet<>();

        if(currentPath != null){
            pathCells.addAll(currentPath.getCells());
        }

        Font labelFont = new Font("Segoe UI", Font.BOLD, Math.max(9, cellSize / 3));
        g2.setFont(labelFont);

        for(int r = 0; r < grid.getRows(); r++){

            for(int c = 0; c < grid.getCols(); c++){

                Cell cell = grid.getCell(r, c);

                int x = c * cellSize;
                int y = r * cellSize;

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
                else if(cell.getCost() > 1.0){
                    int shade = Math.min(180, (int) (cell.getCost() * 16));
                    g2.setColor(new Color(255, Math.max(120, 245 - shade), Math.max(60, 205 - shade))); // weight : reddish(weight)
                }
                else{
                    g2.setColor(Color.WHITE); // Empty : White
                }

                g2.fillRect(x, y, cellSize, cellSize);

                if(showGrid){
                    g2.setColor(Color.LIGHT_GRAY);
                    g2.drawRect(x, y, cellSize, cellSize);
                }

                if(cellSize >= 20){
                    String label = null;
                    Color textColor = new Color(55, 65, 81);
                    if(cell.equals(start)){
                        label = "S";
                        textColor = Color.WHITE;
                    }
                    else if(cell.equals(goal)){
                        label = "G";
                        textColor = Color.WHITE;
                    }
                    else if(grid.isWalkable(cell) && cell.getCost() != 1.0){
                        double cost = cell.getCost();
                        label = (cost == Math.rint(cost))
                            ? String.valueOf((long) cost)
                            : String.format("%.1f", cost);
                        if(pathCells.contains(cell)){
                            textColor = Color.WHITE;
                        }
                    }

                    if(label != null){
                        FontMetrics fm = g2.getFontMetrics();
                        int tx = x + (cellSize - fm.stringWidth(label)) / 2;
                        int ty = y + (cellSize + fm.getAscent() - fm.getDescent()) / 2;
                        g2.setColor(textColor);
                        g2.drawString(label, tx, ty);
                    }

                }//if

            }//for

        }//for

        g2.dispose();
    }//paintComponent()

}//class GridPanel
