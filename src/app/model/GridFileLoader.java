package app.model;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public final class GridFileLoader{

    public static Grid load(String filePath) throws IOException{

        if(filePath == null || filePath.isBlank()){
            throw new InvalidGridException("File path must not be empty.");
        }

        return load(Path.of(filePath));
    }

    public static Grid load(File file) throws IOException{

        if(file == null){
            throw new InvalidGridException("File must not be null.");
        }

        return load(file.toPath());
    }

    public static Grid load(Path path) throws IOException{

        if(path == null){
            throw new InvalidGridException("Path must not be null.");
        }

        if(!Files.exists(path) || !Files.isRegularFile(path)){
            throw new IOException("Cannot import file: file does not exist (" + path + ").");
        }

        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);

        if(!fileName.endsWith(".csv")){
            throw new InvalidGridException("Invalid file format: only .csv files are supported.");
        }

        String content = Files.readString(path, StandardCharsets.UTF_8);
        return parseCsv(content);
    }

    public static Grid parseCsv(String csvContent){
        
        if(csvContent == null || csvContent.isBlank()){
            throw new InvalidGridException("Invalid CSV file: file is empty.");
        }

        String cleaned = stripBom(csvContent);
        String[] rawLines = cleaned.split("\\R");
        List<String[]> rowsList = new ArrayList<>();

        for (String rawLine : rawLines){
            String line = rawLine.trim();
            if(line.isEmpty()) continue;
            String[] columns = line.split(",", -1);
            rowsList.add(columns);
        }

        if(rowsList.isEmpty()){
            throw new InvalidGridException("Invalid CSV file: no grid rows found.");
        }

        int rows = rowsList.size();
        int cols = rowsList.get(0).length;

        if(cols == 0){
            throw new InvalidGridException("Invalid CSV file: grid has 0 columns.");
        }

        Grid grid = new Grid(rows, cols);
        int startRow = -1;
        int startCol = -1;
        int goalRow = -1;
        int goalCol = -1;

        for (int r = 0; r < rows; r++){
            String[] columns = rowsList.get(r);

            if(columns.length != cols){
                throw new InvalidGridException(
                    "Invalid CSV file: row " + r + " has " + columns.length
                    + " columns, expected " + cols + "."
                );
            }

            for (int c = 0; c < cols; c++){
                CellToken parsed = parseToken(columns[c], r, c);

                if(parsed.state == Cell.CellState.START){

                    if(startRow != -1){
                        throw new InvalidGridException(
                            "Invalid CSV file: multiple START cells found at ("
                            + startRow + "," + startCol + ") and (" + r + "," + c + ")."
                        );
                    }

                    startRow = r;
                    startCol = c;
                } 
                else if(parsed.state == Cell.CellState.END){
                    if(goalRow != -1){
                        throw new InvalidGridException(
                            "Invalid CSV file: multiple GOAL/END cells found at ("
                            + goalRow + "," + goalCol + ") and (" + r + "," + c + ")."
                        );
                    }
                    goalRow = r;
                    goalCol = c;
                }

                Cell cell = grid.getCell(r, c);
                cell.setCellState(parsed.state);
                cell.setWeight(parsed.weight);
            }//for

        }//for

        if(startRow != -1){
            grid.setStartCell(startRow, startCol);
        }

        if(goalRow != -1){
            grid.setGoalCell(goalRow, goalCol);
        }

        return grid;
    }//parseCsv

    private static String stripBom(String text){

        if(!text.isEmpty() && text.charAt(0) == '\uFEFF'){
            return text.substring(1);
        }

        return text;
    }

    private static CellToken parseToken(String rawToken, int row, int col){
        String token = rawToken.trim();

        if(token.isEmpty()){
            throw new InvalidGridException("Invalid CSV cell: empty value at (" + row + "," + col + ").");
        }

        int colonIdx = token.indexOf(':');
        if(colonIdx > 0){
            String statePart = token.substring(0, colonIdx).trim();
            String weightPart = token.substring(colonIdx + 1).trim();
            Cell.CellState state = parseStateName(statePart, row, col);
            double weight = parseNumber(weightPart, row, col);

            if(state != Cell.CellState.BLOCKED && weight < 0.0){

                throw new InvalidGridException(
                    "Negative weight (" + weight + ") is not allowed at (" + row + "," + col + ")."
                );

            }

            return new CellToken(state, state == Cell.CellState.BLOCKED ? 1.0 : weight);
        }

        Double number = tryParseNumber(token);

        if(number != null){

            if(Double.isNaN(number) || Double.isInfinite(number)){
                throw new InvalidGridException("Invalid number at (" + row + "," + col + "): " + token);
            }

            if(number < 0.0){
                return new CellToken(Cell.CellState.BLOCKED, 1.0);
            }

            double weight = (number == 0.0) ? 1.0 : number;
            return new CellToken(Cell.CellState.EMPTY, weight);
        }

        Cell.CellState state = parseStateName(token, row, col);
        return new CellToken(state, 1.0);
    }

    private static Cell.CellState parseStateName(String raw, int row, int col){
        String upper = raw.trim().toUpperCase(Locale.ROOT);

        return switch (upper){
            case "S", "START" -> Cell.CellState.START;
            case "E", "END", "G", "GOAL" -> Cell.CellState.END;
            case "#", "X", "B", "BLOCK", "BLOCKED", "WALL" -> Cell.CellState.BLOCKED;
            case ".", "_", "EMPTY" -> Cell.CellState.EMPTY;
            default -> throw new InvalidGridException(
                "Invalid CSV cell value '" + raw + "' at (" + row + "," + col + ")."
            );

        };

    }

    private static double parseNumber(String text, int row, int col){

        try{
            double val = Double.parseDouble(text);
            if(Double.isNaN(val) || Double.isInfinite(val)){
                throw new InvalidGridException("Non-finite weight at (" + row + "," + col + ").");
            }
            return val;
        }
        catch(NumberFormatException e){
            throw new InvalidGridException("Invalid weight '" + text + "' at (" + row + "," + col + ").", e);
        }

    }

    private static Double tryParseNumber(String text){
        try{
            return Double.parseDouble(text);
        }
        catch(NumberFormatException ignored){
            return null;
        }
    }

    private record CellToken(Cell.CellState state, double weight){}

}//class GridFileLoader
