package com.minesweeper.app;

import com.minesweeper.core.BoardRenderer;
import com.minesweeper.core.GameBoard;
import com.minesweeper.core.GameConfig;
import com.minesweeper.core.MinesweeperGame;
import com.minesweeper.ui.MinesweeperFrame;
import com.minesweeper.ui.StartWindow;
import com.minesweeper.voronoi.VoronoiBoardFactory;
import com.minesweeper.voronoi.VoronoiRenderer;
import com.minesweeper.square.SquareBoardFactory;
import com.minesweeper.square.SquareRenderer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.SwingUtilities;

public class App {

    private static final Logger logger = LogManager.getLogger(App.class);

    private static MinesweeperFrame frame;

    public static void main(String[] args) {
        logger.info("Starting Minesweeper");
        SwingUtilities.invokeLater(() -> {
            StartWindow startWindow = new StartWindow(App::startGame);
            startWindow.setVisible(true);
        });
    }

    private static void startGame(GameConfig config) {
        logger.info("Starting game with config: {}", config);

        int width = config.width();
        int height = config.height();
        int w = width > 0 ? width : 800;
        int h = height > 0 ? height : 600;

        GameBoard board;
        BoardRenderer renderer;

        switch (config.fieldType()) {
            case VORONOI -> {
                board = VoronoiBoardFactory.createBoard(width, height, config.siteCount(), config.mineCount());
                renderer = new VoronoiRenderer(width, height);
            }
            case SQUARE -> {
                board = SquareBoardFactory.createBoard(config.rows(), config.cols(), config.mineCount());
                renderer = new SquareRenderer(w, h);
            }
            default -> throw new IllegalStateException("Unknown field type: " + config.fieldType());
        }

        MinesweeperGame game = new MinesweeperGame(board, config.mineCount());

        if (frame != null) {
            frame.dispose();
        }

        frame = new MinesweeperFrame(game, renderer, App::startGame, () -> startGame(config), w, h, config);
        frame.setVisible(true);
    }
}