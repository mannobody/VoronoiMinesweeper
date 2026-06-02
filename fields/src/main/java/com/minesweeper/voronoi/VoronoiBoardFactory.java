package com.minesweeper.voronoi;

import com.minesweeper.core.GameBoard;
import com.minesweeper.core.GameCell;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.triangulate.VoronoiDiagramBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class VoronoiBoardFactory {

    private static final Logger logger = LogManager.getLogger(VoronoiBoardFactory.class);
    private static final int LLOYD_ITERATIONS = 5;

    private VoronoiBoardFactory() {
    }

    public static GameBoard createBoard(int width, int height, int siteCount, int mineCount) {
        logger.info("Creating Voronoi board: {}x{}, sites={}, mines={}", width, height, siteCount, mineCount);

        List<Coordinate> sites = generateSites(width, height, siteCount);
        sites = relaxLloyd(sites, width, height, LLOYD_ITERATIONS);
        List<Polygon> polygons = buildVoronoi(sites, width, height);
        List<VoronoiCell> cells = createCells(polygons);
        Map<Integer, List<GameCell>> neighbors = buildNeighbors(cells);

        logger.info("Board created: {} cells", cells.size());
        return new VoronoiGameBoard(cells, neighbors, mineCount);
    }

    private static List<Coordinate> generateSites(int width, int height, int count) {
        Random random = new Random();
        List<Coordinate> sites = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double x = random.nextDouble() * width;
            double y = random.nextDouble() * height;
            sites.add(new Coordinate(x, y));
        }
        logger.debug("Generated {} random sites", count);
        return sites;
    }

    private static List<Coordinate> relaxLloyd(List<Coordinate> sites, int width, int height, int iterations) {
        logger.debug("Applying Lloyd relaxation: {} iterations", iterations);
        List<Coordinate> currentSites = new ArrayList<>(sites);

        for (int iter = 0; iter < iterations; iter++) {
            List<Polygon> polygons = buildVoronoi(currentSites, width, height);
            List<Coordinate> newSites = new ArrayList<>();

            for (Polygon polygon : polygons) {
                Point centroid = polygon.getCentroid();
                double cx = Math.clamp(centroid.getX(), 0, width);
                double cy = Math.clamp(centroid.getY(), 0, height);
                newSites.add(new Coordinate(cx, cy));
            }

            if (newSites.size() < currentSites.size()) {
                Random random = new Random();
                while (newSites.size() < currentSites.size()) {
                    newSites.add(new Coordinate(random.nextDouble() * width, random.nextDouble() * height));
                }
            }

            currentSites = newSites;
            logger.debug("Lloyd iteration {}: {} polygons", iter + 1, polygons.size());
        }

        return currentSites;
    }

    private static List<Polygon> buildVoronoi(List<Coordinate> sites, int width, int height) {
        VoronoiDiagramBuilder builder = new VoronoiDiagramBuilder();
        builder.setSites(sites);
        builder.setClipEnvelope(new Envelope(0, width, 0, height));

        GeometryFactory geometryFactory = new GeometryFactory();
        Geometry diagram = builder.getDiagram(geometryFactory);

        List<Polygon> polygons = new ArrayList<>();
        for (int i = 0; i < diagram.getNumGeometries(); i++) {
            Geometry geom = diagram.getGeometryN(i);
            if (geom instanceof Polygon) {
                polygons.add((Polygon) geom);
            }
        }

        logger.debug("Built {} Voronoi polygons", polygons.size());
        return polygons;
    }

    private static List<VoronoiCell> createCells(List<Polygon> polygons) {
        List<VoronoiCell> cells = new ArrayList<>();
        for (int i = 0; i < polygons.size(); i++) {
            cells.add(new VoronoiCell(i, polygons.get(i)));
        }
        return cells;
    }

    private static Map<Integer, List<GameCell>> buildNeighbors(List<VoronoiCell> cells) {
        Map<Integer, List<GameCell>> neighborMap = new HashMap<>();

        for (VoronoiCell cell : cells) {
            neighborMap.put(cell.getId(), new ArrayList<>());
        }

        for (int i = 0; i < cells.size(); i++) {
            VoronoiCell a = cells.get(i);
            for (int j = i + 1; j < cells.size(); j++) {
                VoronoiCell b = cells.get(j);
                if (areNeighbors(a.getPolygon(), b.getPolygon())) {
                    neighborMap.get(a.getId()).add(b);
                    neighborMap.get(b.getId()).add(a);
                }
            }
        }

        logger.debug("Built neighbor relationships");
        return neighborMap;
    }

    private static boolean areNeighbors(Polygon a, Polygon b) {
        try {
            Geometry intersection = a.intersection(b);
            return intersection.getDimension() == 1;
        } catch (Exception e) {
            return false;
        }
    }
}