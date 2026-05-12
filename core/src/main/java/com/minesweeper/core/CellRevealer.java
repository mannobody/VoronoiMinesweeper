package com.minesweeper.core;

import java.util.ArrayDeque;
import java.util.Deque;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CellRevealer {

    private static final Logger logger = LogManager.getLogger(CellRevealer.class);

    private CellRevealer() {
    }

    public static int reveal(GameBoard board, int cellId) {
        GameCell cell = board.getCell(cellId);
        if (cell == null || cell.isRevealed() || cell.isFlagged()) {
            return 0;
        }

        if (cell.isMine()) {
            cell.setRevealed(true);
            logger.debug("Mine hit at cell {}", cellId);
            return 1;
        }

        int revealedCount = floodFill(board, cell);
        logger.debug("Revealed {} cells starting from {}", revealedCount, cellId);
        return revealedCount;
    }

    private static int floodFill(GameBoard board, GameCell startCell) {
        Deque<GameCell> stack = new ArrayDeque<>();
        stack.push(startCell);
        int revealedCount = 0;

        while (!stack.isEmpty()) {
            GameCell cell = stack.pop();

            if (cell.isRevealed() || cell.isFlagged() || cell.isMine()) {
                continue;
            }

            cell.setRevealed(true);
            revealedCount++;

            if (cell.getAdjacentMinesCount() == 0) {
                for (GameCell neighbor : board.getNeighbors(cell)) {
                    if (!neighbor.isRevealed() && !neighbor.isFlagged() && !neighbor.isMine()) {
                        stack.push(neighbor);
                    }
                }
            }
        }

        return revealedCount;
    }

    public static void revealAllMines(GameBoard board) {
        for (int i = 0; i < board.getTotalCells(); i++) {
            GameCell cell = board.getCell(i);
            if (cell != null && cell.isMine()) {
                cell.setRevealed(true);
            }
        }
    }
}