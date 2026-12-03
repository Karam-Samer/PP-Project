package app.gui;

import app.algorithms.BFSPathFinder;
import app.algorithms.DijkstraPathFinder;
import app.algorithms.IPathFinder;
import app.algorithms.IPathfindingEngine;
import app.algorithms.ParallelBFSPathFinder;
import app.algorithms.ParallelDijkstraPathFinder;
import app.model.Cell;
import app.model.Grid;
import app.model.Path;
import app.model.PathRequest;
import app.parallel.ParallelPathfindingEngine;
import app.sequential.SequentialPathfindingEngine;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.io.File;


public class Window{
    
    //-------------------------------------------constant colors-------------------------------------------

    private static final Color HEADER_BG = new Color(15, 23, 42);
    private static final Color SURFACE_BG = new Color(241, 245, 249);
    private static final Color FOOTER_BG = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(203, 213, 225);

    //-------------------------------------------methods-------------------------------------------

    public static void createWindow(){
        createWindow("Sequential");
    }

    public static void createWindow(String defaultMode){
        JFrame frame = new JFrame("Parallel Pathfinding Visualizer");
        frame.setIconImage(new ImageIcon("resources/imgs/cpu2.png").getImage());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        Grid initialGrid = new Grid(10, 10);
        initialGrid.setStartCell(0, 0);
        initialGrid.setGoalCell(9, 9);
        GridPanel gridPanel = new GridPanel(initialGrid, 44);

        JLabel statusLabel = new JLabel("Ready — Import a CSV file or click cells to edit the grid.");
        statusLabel.setForeground(new Color(226, 232, 240));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        ModernButton addFileBtn = new ModernButton(
                "Add CSV File",
                new Color(37, 99, 235),
                new Color(59, 130, 246),
                new Color(29, 78, 216)
        );

        ModernButton editToggleBtn = new ModernButton(
                "Edit: ON",
                new Color(14, 116, 144),
                new Color(6, 182, 212),
                new Color(21, 94, 117)
        );

        ModernButton resizeGridBtn = new ModernButton(
                "Resize Grid",
                new Color(124, 58, 237),
                new Color(139, 92, 246),
                new Color(109, 40, 217)
        );

        JTextField rowsField = styleSizeField(String.valueOf(initialGrid.getRows()));
        JTextField colsField = styleSizeField(String.valueOf(initialGrid.getCols()));

        ModernButton startBtn = new ModernButton(
                "Start Pathfinding",
                new Color(16, 185, 129),
                new Color(52, 211, 153),
                new Color(5, 150, 105)
        );

        ModernButton clearPathBtn = new ModernButton(
                "Clear Path",
                new Color(71, 85, 105),
                new Color(100, 116, 139),
                new Color(51, 65, 85)
        );

        ModernButton resetBtn = new ModernButton(
                "Reset Grid",
                new Color(220, 38, 38),
                new Color(239, 68, 68),
                new Color(185, 28, 28)
        );

        JComboBox<String> algorithmCombo = styleComboBox(new String[]{"BFS", "Dijkstra"});
        JComboBox<String> modeCombo = styleComboBox(new String[]{"Sequential", "Parallel"});
        
        if("Parallel".equalsIgnoreCase(defaultMode)){
            modeCombo.setSelectedItem("Parallel");
        }
        else{
            modeCombo.setSelectedItem("Sequential");
        }

        JPanel topBar = new JPanel();
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));
        topBar.setBackground(HEADER_BG);
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JPanel fileAndGridRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        fileAndGridRow.setOpaque(false);
        fileAndGridRow.add(addFileBtn);
        fileAndGridRow.add(editToggleBtn);
        fileAndGridRow.add(createToolbarLabel("Rows:"));
        fileAndGridRow.add(rowsField);
        fileAndGridRow.add(createToolbarLabel("Cols:"));
        fileAndGridRow.add(colsField);
        fileAndGridRow.add(resizeGridBtn);
        fileAndGridRow.add(clearPathBtn);
        fileAndGridRow.add(resetBtn);

        JPanel runRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        runRow.setOpaque(false);
        runRow.add(createToolbarLabel("Algorithm:"));
        runRow.add(algorithmCombo);
        runRow.add(createToolbarLabel("Mode:"));
        runRow.add(modeCombo);
        runRow.add(startBtn);

        topBar.add(fileAndGridRow);
        topBar.add(runRow);

        JPanel gridWrapper = new JPanel(new GridBagLayout());
        gridWrapper.setBackground(SURFACE_BG);
        gridWrapper.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        gridWrapper.add(gridPanel);

        JScrollPane scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(SURFACE_BG);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(FOOTER_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        statusRow.setOpaque(false);
        statusRow.add(statusLabel);

        JPanel legendRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        legendRow.setOpaque(false);
        legendRow.add(createLegendItem("Start", new Color(231, 76, 60)));
        legendRow.add(createLegendItem("Goal", new Color(46, 204, 113)));
        legendRow.add(createLegendItem("Blocked", Color.DARK_GRAY));
        legendRow.add(createLegendItem("Weighted", new Color(255, 190, 110)));
        legendRow.add(createLegendItem("Path", new Color(52, 152, 219)));

        JLabel hintLabel = new JLabel(
            "  |  Left: Block  |  Right: Empty  |  Ctrl+Click: Weight  |  Shift+Right: Start  |  Shift+Left: Goal"
        );

        hintLabel.setForeground(TEXT_MUTED);
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        legendRow.add(hintLabel);

        footer.add(statusRow);
        footer.add(Box.createVerticalStrut(2));
        footer.add(legendRow);

        addFileBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            File mapsDir = new File("resources/maps");
            chooser.setCurrentDirectory(mapsDir.isDirectory() ? mapsDir : new File("."));
            chooser.setDialogTitle("Select CSV Grid Matrix File");
            chooser.setAcceptAllFileFilterUsed(false);
            chooser.setFileFilter(new FileNameExtensionFilter("CSV Grid Files (*.csv)", "csv"));

            if(chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION){
                File selected = chooser.getSelectedFile();

                try {
                    Grid loaded = Grid.fromFile(selected);
                    gridPanel.setGrid(loaded);
                    gridPanel.setEditingEnabled(true);
                    editToggleBtn.setText("Edit: ON");

                    editToggleBtn.setColors(
                            new Color(14, 116, 144),
                            new Color(6, 182, 212),
                            new Color(21, 94, 117)
                    );
                    rowsField.setText(String.valueOf(loaded.getRows()));
                    colsField.setText(String.valueOf(loaded.getCols()));
                    gridWrapper.revalidate();
                    gridWrapper.repaint();
                    scrollPane.revalidate();
                    scrollPane.repaint();

                    statusLabel.setText(String.format(
                            "Loaded '%s' (%dx%d) — Ready to edit or run pathfinding.",
                            selected.getName(),
                            loaded.getRows(),
                            loaded.getCols()
                    ));

                }//try
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                            frame,
                            "Cannot import CSV file:\n" + ex.getMessage(),
                            "Invalid CSV File",
                            JOptionPane.ERROR_MESSAGE
                    );
                    statusLabel.setText("Cannot import file: " + ex.getMessage());
                }

            }//if

        });//addFileBtn.addActionListener()

        editToggleBtn.addActionListener(e -> {
            boolean newState = !gridPanel.isEditingEnabled();
            gridPanel.setEditingEnabled(newState);

            if(newState){
                editToggleBtn.setText("Edit: ON");

                editToggleBtn.setColors(
                        new Color(14, 116, 144),
                        new Color(6, 182, 212),
                        new Color(21, 94, 117)
                );

                statusLabel.setText("Grid editing enabled.");
            }
            else{
                editToggleBtn.setText("Edit: OFF");

                editToggleBtn.setColors(
                        new Color(100, 116, 139),
                        new Color(148, 163, 184),
                        new Color(71, 85, 105)
                );

                statusLabel.setText("Grid editing disabled (locked).");
            }

        });//editToggleBtn.addActionListener()

        resizeGridBtn.addActionListener(e -> {
            try {
                int newRows = Integer.parseInt(rowsField.getText().trim());
                int newCols = Integer.parseInt(colsField.getText().trim());

                if(newRows < 1 || newCols < 1 || newRows > 200 || newCols > 200){
                    throw new IllegalArgumentException("Rows and Cols must be between 1 and 200.");
                }

                Grid resized = gridPanel.getGrid().resized(newRows, newCols);
                gridPanel.setGrid(resized);
                gridWrapper.revalidate();
                gridWrapper.repaint();
                scrollPane.revalidate();
                scrollPane.repaint();
                statusLabel.setText(String.format(
                    "Grid resized to %dx%d (existing cells preserved).",
                    resized.getRows(), resized.getCols())
                );
            }
            catch(NumberFormatException ex){

                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter valid integer numbers for Rows and Cols.",
                    "Invalid Grid Size",
                    JOptionPane.ERROR_MESSAGE
                );

            }
            catch(IllegalArgumentException ex){

                JOptionPane.showMessageDialog(
                    frame,
                    ex.getMessage(),
                    "Invalid Grid Size",
                    JOptionPane.ERROR_MESSAGE
                );

            }

        });//resizeGridBtn.addActionListener()

        startBtn.addActionListener(e -> {
            Grid currentGrid = gridPanel.getGrid();
            Cell start = currentGrid.getStartCell();
            Cell goal = currentGrid.getGoalCell();

            if(start == null || goal == null){

                JOptionPane.showMessageDialog(
                    frame,
                    "Please set both Start (Shift+Right Click) and Goal (Shift+Left Click) cells first.",
                    "Missing Start or Goal",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            String algo = (String) algorithmCombo.getSelectedItem();
            String mode = (String) modeCombo.getSelectedItem();
            boolean isDijkstra = "Dijkstra".equals(algo);
            boolean isParallel = "Parallel".equals(mode);
            int threads = Math.max(2, Runtime.getRuntime().availableProcessors());
            boolean wasEditable = gridPanel.isEditingEnabled();

            startBtn.setEnabled(false);
            addFileBtn.setEnabled(false);
            resizeGridBtn.setEnabled(false);
            editToggleBtn.setEnabled(false);
            gridPanel.setEditingEnabled(false);
            statusLabel.setText("Running " + algo + " (" + mode + ")...");

            SwingWorker<PathResult, Void> worker = new SwingWorker<>(){

                @Override
                protected PathResult doInBackground(){
                    IPathFinder finder;

                    if(isParallel){
                        finder = isDijkstra
                            ? new ParallelDijkstraPathFinder(threads)
                            : new ParallelBFSPathFinder(threads);
                    }
                    else{
                        finder = isDijkstra
                            ? new DijkstraPathFinder()
                            : new BFSPathFinder();
                    }

                    IPathfindingEngine engine = isParallel
                            ? new ParallelPathfindingEngine(threads, finder)
                            : new SequentialPathfindingEngine(finder);

                    PathRequest request = new PathRequest(currentGrid, start, goal);
                    long t0 = System.nanoTime();
                    Path path = engine.findPath(request);
                    double elapsedMs = (System.nanoTime() - t0) / 1_000_000.0;
                    return new PathResult(path, elapsedMs);
                }

                @Override
                protected void done(){

                    try {
                        PathResult result = get();
                        Path path = result.path;
                        gridPanel.setPath(path);
                        String modeInfo = isParallel ? ("Parallel, " + threads + " threads") : "Sequential";

                        if(path.isEmpty()){
                            statusLabel.setText(String.format(
                                    "%s (%s): No path found in %.3f ms.",
                                    algo, modeInfo, result.elapsedMs));
                        }
                        else{
                            statusLabel.setText(String.format(
                                "%s (%s): Path found! Steps = %d | Total Weight = %.2f | Time = %.3f ms",
                                algo, modeInfo, path.getLength(), path.getTotalCost(), result.elapsedMs
                            ));
                        }

                    }
                    catch(Exception ex){
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        
                        JOptionPane.showMessageDialog(
                            frame,
                            cause.getMessage(),
                            "Pathfinding Error",
                            JOptionPane.ERROR_MESSAGE
                        );

                        statusLabel.setText("Error: " + cause.getMessage());
                    }
                    finally{
                        startBtn.setEnabled(true);
                        addFileBtn.setEnabled(true);
                        resizeGridBtn.setEnabled(true);
                        editToggleBtn.setEnabled(true);
                        gridPanel.setEditingEnabled(wasEditable);
                    }
                    
                }//done()

            };//SwingWorker

            worker.execute();
        });//startBtn.addActionListener()

        clearPathBtn.addActionListener(e -> {
            gridPanel.setPath(null);
            statusLabel.setText("Path cleared.");
        });

        resetBtn.addActionListener(e -> {
            gridPanel.getGrid().reset();
            gridPanel.setPath(null);
            gridPanel.repaint();
            statusLabel.setText("Grid reset. Use Shift+Right for Start and Shift+Left for Goal.");
        });

        frame.add(topBar, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(footer, BorderLayout.SOUTH);

        frame.setMinimumSize(new Dimension(860, 680));
        frame.setSize(960, 740);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }//constructer

    //-------------------------------------------helper methods-------------------------------------------

    private static JTextField styleSizeField(String initialText){
        JTextField field = new JTextField(initialText, 3);
        field.setFont(new Font("Segoe UI", Font.BOLD, 12));
        field.setBackground(new Color(30, 41, 59));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setHorizontalAlignment(SwingConstants.CENTER);

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));

        return field;
    }//styleSizeField()

    private static JComboBox<String> styleComboBox(String[] items){
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        combo.setBackground(new Color(30, 41, 59));
        combo.setForeground(Color.WHITE);
        combo.setFocusable(false);
        return combo;
    }//styleComboBox()

    private static JLabel createToolbarLabel(String text){
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }//createToolbarLabel()

    private static JPanel createLegendItem(String text, Color swatchColor){
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        item.setOpaque(false);

        JPanel swatch = new JPanel();
        swatch.setBackground(swatchColor);
        swatch.setPreferredSize(new Dimension(12, 12));
        swatch.setBorder(BorderFactory.createLineBorder(new Color(148, 163, 184)));

        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setForeground(new Color(226, 232, 240));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        item.add(swatch);
        item.add(label);
        return item;
    }//createLegendItem()

    private record PathResult(Path path, double elapsedMs){}

}//class Window
