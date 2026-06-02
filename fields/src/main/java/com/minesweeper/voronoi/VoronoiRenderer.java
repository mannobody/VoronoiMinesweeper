package com.minesweeper.voronoi;

import com.minesweeper.core.BoardRenderer;
import com.minesweeper.core.GameBoard;
import com.minesweeper.core.GameCell;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Polygon;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.Map;

public class VoronoiRenderer implements BoardRenderer {

    private int fieldWidth;
    private int fieldHeight;

    private static final Color[] SOFT_COLORS = {
        new Color(255, 230, 230),
        new Color(230, 255, 230),
        new Color(230, 230, 255),
        new Color(255, 255, 230),
        new Color(255, 230, 255),
        new Color(230, 255, 255),
        new Color(255, 240, 220),
        new Color(240, 255, 220),
        new Color(220, 240, 255),
        new Color(255, 220, 240),
        new Color(240, 220, 255),
        new Color(220, 255, 240),
        new Color(255, 245, 230),
        new Color(245, 230, 255),
        new Color(230, 255, 245),
        new Color(250, 240, 230)
    };

    private final Map<Integer, Path2D> shapeCache;
    private final Map<Integer, Color> colorCache;
    private final GeometryFactory geometryFactory;

    public VoronoiRenderer(int fieldWidth, int fieldHeight) {
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        this.shapeCache = new HashMap<>();
        this.colorCache = new HashMap<>();
        this.geometryFactory = new GeometryFactory();
    }

    @Override
    public void buildCache(GameBoard board) {
        shapeCache.clear();
        colorCache.clear();
        VoronoiGameBoard vBoard = (VoronoiGameBoard) board;
        for (int i = 0; i < vBoard.getTotalCells(); i++) {
            VoronoiCell cell = vBoard.getVoronoiCell(i);
            if (cell != null) {
                shapeCache.put(i, polygonToPath(cell.getPolygon()));
                colorCache.put(i, SOFT_COLORS[i % SOFT_COLORS.length]);
            }
        }
    }

    private Path2D polygonToPath(Polygon polygon) {
        Path2D path = new Path2D.Double();
        Coordinate[] coords = polygon.getExteriorRing().getCoordinates();
        for (int i = 0; i < coords.length; i++) {
            double x = coords[i].x;
            double y = fieldHeight - coords[i].y;
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.closePath();
        return path;
    }

    @Override
    public void render(Graphics2D g2, GameBoard board) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        VoronoiGameBoard vBoard = (VoronoiGameBoard) board;

        for (int i = 0; i < vBoard.getTotalCells(); i++) {
            VoronoiCell cell = vBoard.getVoronoiCell(i);
            Path2D path = shapeCache.get(i);
            Color cellColor = colorCache.get(i);
            if (cell == null || path == null) {
                continue;
            }
            drawCell(g2, cell, path, cellColor);
        }
    }

    private void drawCell(Graphics2D g2, VoronoiCell cell, Path2D path, Color baseColor) {
        if (cell.isRevealed()) {
            if (cell.isMine()) {
                g2.setColor(Color.RED);
            } else {
                g2.setColor(lighten(baseColor));
            }
        } else {
            g2.setColor(baseColor);
        }
        g2.fill(path);
        g2.setColor(Color.DARK_GRAY);
        g2.draw(path);

        if (cell.isFlagged()) {
            g2.setColor(Color.RED);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            int cx = (int) path.getBounds2D().getCenterX();
            int cy = (int) path.getBounds2D().getCenterY();
            g2.drawString("\u2691", cx - 6, cy + 5);
        }

        if (cell.isRevealed() && !cell.isMine() && cell.getAdjacentMinesCount() > 0) {
            g2.setColor(getNumberColor(cell.getAdjacentMinesCount()));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            int cx = (int) path.getBounds2D().getCenterX();
            int cy = (int) path.getBounds2D().getCenterY();
            g2.drawString(String.valueOf(cell.getAdjacentMinesCount()), cx - 3, cy + 4);
        }
    }

    private Color lighten(Color color) {
        int r = Math.min(255, color.getRed() + 30);
        int g = Math.min(255, color.getGreen() + 30);
        int b = Math.min(255, color.getBlue() + 30);
        return new Color(r, g, b);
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
        VoronoiGameBoard vBoard = (VoronoiGameBoard) board;
        Coordinate clickCoord = new Coordinate(x, fieldHeight - y);
        org.locationtech.jts.geom.Point point = geometryFactory.createPoint(clickCoord);

        for (int i = 0; i < vBoard.getTotalCells(); i++) {
            VoronoiCell cell = vBoard.getVoronoiCell(i);
            if (cell != null && cell.getPolygon().contains(point)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void highlightCell(Graphics2D g2, GameBoard board, int cellId) {
        if (cellId < 0) {
            return;
        }
        Path2D path = shapeCache.get(cellId);
        if (path != null) {
            g2.setColor(new Color(0, 0, 139, 100));
            g2.fill(path);
        }
    }

    @Override
    public void highlightNeighbors(Graphics2D g2, GameBoard board, int cellId) {
        if (cellId < 0) {
            return;
        }
        GameCell cell = board.getCell(cellId);
        if (cell == null) {
            return;
        }
        g2.setColor(new Color(70, 130, 180, 200));
        g2.setStroke(new java.awt.BasicStroke(3));
        for (GameCell neighbor : board.getNeighbors(cell)) {
            if (neighbor.isRevealed()) continue;
            Path2D path = shapeCache.get(neighbor.getId());
            if (path != null) {
                g2.draw(path);
            }
        }
        g2.setStroke(new java.awt.BasicStroke(1));
    }
}