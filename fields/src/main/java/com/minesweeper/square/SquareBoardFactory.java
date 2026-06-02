package com.minesweeper.square;

import com.minesweeper.core.GameBoard;

public final class SquareBoardFactory {

    private SquareBoardFactory() {}

    public static GameBoard createBoard(int rows, int cols, int mineCount) {
        return new SquareGameBoard(rows, cols, mineCount);
    }
}