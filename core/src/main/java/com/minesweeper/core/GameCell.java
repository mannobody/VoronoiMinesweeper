package com.minesweeper.core;

public interface GameCell {

    int getId();

    boolean isMine();
    void setMine(boolean mine);

    boolean isRevealed();
    void setRevealed(boolean revealed);

    boolean isFlagged();
    void setFlagged(boolean flagged);

    int getAdjacentMinesCount();
    void setAdjacentMinesCount(int count);
}