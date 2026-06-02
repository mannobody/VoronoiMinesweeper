package com.minesweeper.core;

import java.awt.Graphics2D;

public interface BoardRenderer {

    void buildCache(GameBoard board);

    void render(Graphics2D g2, GameBoard board);

    int findCellAt(double x, double y, GameBoard board);

    void highlightCell(Graphics2D g2, GameBoard board, int cellId);

    void highlightNeighbors(Graphics2D g2, GameBoard board, int cellId);
}