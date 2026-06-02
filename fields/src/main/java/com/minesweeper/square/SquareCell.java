package com.minesweeper.square;

import com.minesweeper.core.GameCell;

public class SquareCell implements GameCell {

    private final int id;
    private final int row;
    private final int col;
    private boolean mine;
    private boolean revealed;
    private boolean flagged;
    private int adjacentMinesCount;

    public SquareCell(int id, int row, int col) {
        this.id = id;
        this.row = row;
        this.col = col;
    }

    @Override
    public int getId() { return id; }

    @Override
    public boolean isMine() { return mine; }

    @Override
    public void setMine(boolean mine) { this.mine = mine; }

    @Override
    public boolean isRevealed() { return revealed; }

    @Override
    public void setRevealed(boolean revealed) { this.revealed = revealed; }

    @Override
    public boolean isFlagged() { return flagged; }

    @Override
    public void setFlagged(boolean flagged) { this.flagged = flagged; }

    @Override
    public int getAdjacentMinesCount() { return adjacentMinesCount; }

    @Override
    public void setAdjacentMinesCount(int count) { this.adjacentMinesCount = count; }

    public int getRow() { return row; }
    public int getCol() { return col; }
}