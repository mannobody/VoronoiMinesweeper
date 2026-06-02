package com.minesweeper.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MinesweeperGame {

    private static final Logger logger = LogManager.getLogger(MinesweeperGame.class);

    private final GameBoard board;
    private final int totalMines;
    private final Set<Integer> mineIds;
    private GameState state;
    private int revealedCount;
    private int flagCount;
    private long startTimeMs;

    public MinesweeperGame(GameBoard board, int totalMines) {
        this.board = board;
        this.totalMines = totalMines;
        this.mineIds = new HashSet<>();
        this.state = GameState.NOT_STARTED;
        this.revealedCount = 0;
        this.flagCount = 0;
    }

    public void startGame(int firstClickId) {
        if (state != GameState.NOT_STARTED) {
            return;
        }

        GameCell firstCell = board.getCell(firstClickId);
        Set<Integer> excludedIds = new HashSet<>();
        excludedIds.add(firstClickId);
        for (GameCell neighbor : board.getNeighbors(firstCell)) {
            excludedIds.add(neighbor.getId());
        }

        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < board.getTotalCells(); i++) {
            if (!excludedIds.contains(i)) {
                candidates.add(i);
            }
        }

        if (candidates.size() < totalMines) {
            for (int excludedId : excludedIds) {
                if (excludedId != firstClickId && candidates.size() < totalMines) {
                    candidates.add(excludedId);
                }
            }
            logger.warn("Not enough safe cells, some mines placed near first click");
        }

        Collections.shuffle(candidates, new Random());
        for (int i = 0; i < totalMines && i < candidates.size(); i++) {
            mineIds.add(candidates.get(i));
        }

        GameInitializer.initialize(board, mineIds);
        state = GameState.IN_PROGRESS;
        startTimeMs = System.currentTimeMillis();
        
        logger.info("Game started. {} mines placed. First click: {}", totalMines, firstClickId);
    }

    public void reveal(int cellId) {
        if (state == GameState.WON || state == GameState.LOST) {
            return;
        }

        if (state == GameState.NOT_STARTED) {
            startGame(cellId);
        }

        GameCell cell = board.getCell(cellId);
        if (cell == null || cell.isFlagged() || cell.isRevealed()) {
            return;
        }

        if (cell.isMine()) {
            cell.setRevealed(true);
            state = GameState.LOST;
            logger.info("Game lost. Mine at cell {}", cellId);
            return;
        }

        revealedCount += CellRevealer.reveal(board, cellId);
        checkWin();
    }

    public void toggleFlag(int cellId) {
        if (state != GameState.IN_PROGRESS) {
            return;
        }

        GameCell cell = board.getCell(cellId);
        if (cell == null || cell.isRevealed()) {
            return;
        }

        if (cell.isFlagged()) {
            cell.setFlagged(false);
            flagCount--;
        } else {
            cell.setFlagged(true);
            flagCount++;
        }
    }

    private void checkWin() {
        int totalCells = board.getTotalCells();
        if (revealedCount == totalCells - totalMines) {
            state = GameState.WON;
            logger.info("Game won. Revealed: {}/{}", revealedCount, totalCells);
        }
    }
    public void chord(int cellId) {
        if (state != GameState.IN_PROGRESS) {
            return;
        }

        GameCell cell = board.getCell(cellId);
        if (cell == null || !cell.isRevealed() || cell.getAdjacentMinesCount() == 0) {
            return;
        }

        int flaggedNeighbors = 0;
        Collection<GameCell> neighbors = board.getNeighbors(cell);
        for (GameCell neighbor : neighbors) {
            if (neighbor.isFlagged()) {
                flaggedNeighbors++;
            }
        }

        if (flaggedNeighbors != cell.getAdjacentMinesCount()) {
            return;
        }

        for (GameCell neighbor : neighbors) {
            if (!neighbor.isFlagged() && !neighbor.isRevealed()) {
                reveal(neighbor.getId());
            }
        }
    }

    public void startTimer() {
        startTimeMs = System.currentTimeMillis();
    }

    public double getElapsedSeconds() {
        if (state == GameState.NOT_STARTED) return 0;
        return (System.currentTimeMillis() - startTimeMs) / 1000.0;
    }

    public void revealAllMines() {
        CellRevealer.revealAllMines(board);
    }

    public GameState getState() {
        return state;
    }

    public int getRevealedCount() {
        return revealedCount;
    }

    public int getFlagCount() {
        return flagCount;
    }

    public int getTotalMines() {
        return totalMines;
    }

    public GameBoard getBoard() {
        return board;
    }

    public Collection<Integer> getMineIds() {
        return Collections.unmodifiableSet(mineIds);
    }
}