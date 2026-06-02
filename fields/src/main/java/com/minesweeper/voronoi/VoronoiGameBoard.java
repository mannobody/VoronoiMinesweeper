package com.minesweeper.voronoi;

import com.minesweeper.core.GameBoard;
import com.minesweeper.core.GameCell;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class VoronoiGameBoard implements GameBoard {

    private final List<VoronoiCell> cells;
    private final Map<Integer, List<GameCell>> neighbors;
    private final int totalMines;

    public VoronoiGameBoard(List<VoronoiCell> cells, Map<Integer, List<GameCell>> neighbors, int totalMines) {
        this.cells = new ArrayList<>(cells);
        this.neighbors = neighbors;
        this.totalMines = totalMines;
    }

    @Override
    public GameCell getCell(int id) {
        if (id < 0 || id >= cells.size()) {
            return null;
        }
        return cells.get(id);
    }

    @Override
    public Collection<GameCell> getNeighbors(GameCell cell) {
        List<GameCell> neighborList = neighbors.get(cell.getId());
        if (neighborList == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(neighborList);
    }

    @Override
    public int getTotalCells() {
        return cells.size();
    }

    @Override
    public int getTotalMines() {
        return totalMines;
    }

    public VoronoiCell getVoronoiCell(int id) {
        if (id < 0 || id >= cells.size()) {
            return null;
        }
        return cells.get(id);
    }
}