package com.minesweeper.core;

import java.util.Collection;

public interface GameBoard {

    GameCell getCell(int id);

    Collection<GameCell> getNeighbors(GameCell cell);

    int getTotalCells();

    int getTotalMines();
}