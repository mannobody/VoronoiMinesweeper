package com.minesweeper.voronoi;

import com.minesweeper.core.GameCell;
import org.locationtech.jts.geom.Polygon;

public class VoronoiCell implements GameCell {

    private final int id;
    private final Polygon polygon;
    private boolean mine;
    private boolean revealed;
    private boolean flagged;
    private int adjacentMinesCount;

    public VoronoiCell(int id, Polygon polygon) {
        this.id = id;
        this.polygon = polygon;
        this.mine = false;
        this.revealed = false;
        this.flagged = false;
        this.adjacentMinesCount = 0;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public boolean isMine() {
        return mine;
    }

    @Override
    public void setMine(boolean mine) {
        this.mine = mine;
    }

    @Override
    public boolean isRevealed() {
        return revealed;
    }

    @Override
    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
    }

    @Override
    public boolean isFlagged() {
        return flagged;
    }

    @Override
    public void setFlagged(boolean flagged) {
        this.flagged = flagged;
    }

    @Override
    public int getAdjacentMinesCount() {
        return adjacentMinesCount;
    }

    @Override
    public void setAdjacentMinesCount(int count) {
        this.adjacentMinesCount = count;
    }

    public Polygon getPolygon() {
        return polygon;
    }
}