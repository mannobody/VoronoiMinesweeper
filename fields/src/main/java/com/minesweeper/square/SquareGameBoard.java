package com.minesweeper.square;

import com.minesweeper.core.GameBoard;
import com.minesweeper.core.GameCell;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class SquareGameBoard implements GameBoard {

    private final SquareCell[] cells;
    private final int rows;
    private final int cols;
    private final int totalMines;

    public SquareGameBoard(int rows, int cols, int totalMines) {
        this.rows = rows;
        this.cols = cols;
        this.totalMines = totalMines;
        this.cells = new SquareCell[rows * cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int id = r * cols + c;
                cells[id] = new SquareCell(id, r, c);
            }
        }
    }

    @Override
    public GameCell getCell(int id) {
        if (id < 0 || id >= cells.length) return null;
        return cells[id];
    }

    @Override
    public Collection<GameCell> getNeighbors(GameCell cell) {
        SquareCell sq = (SquareCell) cell;
        List<GameCell> neighbors = new ArrayList<>();
        int r = sq.getRow();
        int c = sq.getCol();

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr;
                int nc = c + dc;
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                    neighbors.add(cells[nr * cols + nc]);
                }
            }
        }
        return neighbors;
    }

    @Override
    public int getTotalCells() { return cells.length; }

    @Override
    public int getTotalMines() { return totalMines; }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
}