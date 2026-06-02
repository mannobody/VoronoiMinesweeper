package com.minesweeper.square;

import com.minesweeper.core.BoardRenderer;
import com.minesweeper.core.GameBoard;
import com.minesweeper.core.GameCell;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Map;

public class SquareRenderer implements BoardRenderer {

    private final int fieldWidth;
    private final int fieldHeight;
    private int rows;
    private int cols;
    private double cellW;
    private double cellH;
    private final Map<Integer, Rectangle2D> shapeCache;

    private static final Color[] SOFT_COLORS = {
        new Color(200, 230, 200), new Color(230, 200, 200), new Color(200, 200, 230),
        new Color(230, 230, 200), new Color(230, 200, 230), new Color(200, 230, 230),
        new Color(220, 240, 210), new Color(210, 220, 240), new Color(240, 210, 220)
    };

    public SquareRenderer(int fieldWidth, int fieldHeight) {
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        this.shapeCache = new HashMap<>();
    }

    @Override
    public void buildCache(GameBoard board) {
        shapeCache.clear();
        SquareGameBoard sb = (SquareGameBoard) board;
        rows = sb.getRows();
        cols = sb.getCols();
        cellW = (double) fieldWidth / cols;
        cellH = (double) fieldHeight / rows;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int id = r * cols + c;
                double x = c * cellW;
                double y = fieldHeight - (r + 1) * cellH;
                shapeCache.put(id, new Rectangle2D.Double(x, y, cellW, cellH));
            }
        }
    }

    @Override
    public void render(Graphics2D g2, GameBoard board) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        SquareGameBoard sb = (SquareGameBoard) board;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int id = r * cols + c;
                SquareCell cell = (SquareCell) sb.getCell(id);
                Rectangle2D rect = shapeCache.get(id);
                if (cell == null || rect == null) continue;
                drawCell(g2, cell, rect, SOFT_COLORS[id % SOFT_COLORS.length]);
            }
        }
    }

    private void drawCell(Graphics2D g2, SquareCell cell, Rectangle2D rect, Color baseColor) {
        if (cell.isRevealed()) {
            g2.setColor(cell.isMine() ? Color.RED : lighten(baseColor));
        } else {
            g2.setColor(baseColor);
        }
        g2.fill(rect);
        g2.setColor(Color.DARK_GRAY);
        g2.draw(rect);

        if (cell.isFlagged()) {
            g2.setColor(Color.RED);
            g2.setFont(new Font("SansSerif", Font.BOLD, (int) (cellH * 0.5)));
            int cx = (int) (rect.getCenterX() - cellW * 0.15);
            int cy = (int) (rect.getCenterY() + cellH * 0.15);
            g2.drawString("\u2691", cx, cy);
        }

        if (cell.isRevealed() && !cell.isMine() && cell.getAdjacentMinesCount() > 0) {
            g2.setColor(getNumberColor(cell.getAdjacentMinesCount()));
            g2.setFont(new Font("SansSerif", Font.BOLD, (int) (cellH * 0.5)));
            int cx = (int) (rect.getCenterX() - cellW * 0.1);
            int cy = (int) (rect.getCenterY() + cellH * 0.15);
            g2.drawString(String.valueOf(cell.getAdjacentMinesCount()), cx, cy);
        }
    }

    private Color lighten(Color c) {
        return new Color(
            Math.min(255, c.getRed() + 30),
            Math.min(255, c.getGreen() + 30),
            Math.min(255, c.getBlue() + 30)
        );
    }

    private Color getNumberColor(int count) {
        switch (count) {
            case 1: return Color.BLUE;
            case 2: return new Color(0, 128, 0);
            case 3: return Color.RED;
            case 4: return new Color(0, 0, 128);
            case 5: return new Color(128, 0, 0);
            case 6: return new Color(0, 128, 128);
            case 7: return Color.BLACK;
            case 8: return Color.GRAY;
            default: return Color.BLACK;
        }
    }

    @Override
    public int findCellAt(double x, double y, GameBoard board) {
        int col = (int) (x / cellW);
        int row = (int) ((fieldHeight - y) / cellH);
        if (col < 0 || col >= cols || row < 0 || row >= rows) return -1;
        return row * cols + col;
    }

    @Override
    public void highlightCell(Graphics2D g2, GameBoard board, int cellId) {
        Rectangle2D rect = shapeCache.get(cellId);
        if (rect != null) {
            g2.setColor(new Color(0, 0, 139, 100));
            g2.fill(rect);
        }
    }

    @Override
    public void highlightNeighbors(Graphics2D g2, GameBoard board, int cellId) {
        GameCell cell = board.getCell(cellId);
        if (cell == null) return;

        g2.setColor(new Color(70, 130, 180, 200));
        g2.setStroke(new BasicStroke(3));
        for (GameCell neighbor : board.getNeighbors(cell)) {
            if (neighbor.isRevealed()) continue;
            Rectangle2D rect = shapeCache.get(neighbor.getId());
            if (rect != null) g2.draw(rect);
        }
        g2.setStroke(new BasicStroke(1));
    }
}