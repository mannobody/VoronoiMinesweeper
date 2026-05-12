package com.minesweeper.core;

import java.util.Collection;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class GameInitializer {

    private static final Logger logger = LogManager.getLogger(GameInitializer.class);

    private GameInitializer() {
    }

    public static void placeMines(GameBoard board, Collection<Integer> mineIds) {
        logger.info("Placing {} mines", mineIds.size());
        for (int id : mineIds) {
            GameCell cell = board.getCell(id);
            if (cell != null) {
                cell.setMine(true);
            }
        }
    }

    public static void calculateAdjacentMines(GameBoard board) {
        logger.info("Calculating adjacent mines for {} cells", board.getTotalCells());
        for (int i = 0; i < board.getTotalCells(); i++) {
            GameCell cell = board.getCell(i);
            if (cell == null || cell.isMine()) {
                continue;
            }
            int count = 0;
            for (GameCell neighbor : board.getNeighbors(cell)) {
                if (neighbor.isMine()) {
                    count++;
                }
            }
            cell.setAdjacentMinesCount(count);
        }
    }

    public static void initialize(GameBoard board, Collection<Integer> mineIds) {
        placeMines(board, mineIds);
        calculateAdjacentMines(board);
    }
}