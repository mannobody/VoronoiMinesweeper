package com.minesweeper.ui;

import com.minesweeper.core.BoardRenderer;
import com.minesweeper.core.GameConfig;
import com.minesweeper.core.MinesweeperGame;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.Consumer;

public class MinesweeperFrame extends JFrame {

    private MinesweeperPanel panel;
    private MinesweeperGame game;
    private BoardRenderer renderer;
    private final GameConfig config;
    private final int fieldWidth;
    private final int fieldHeight;
    private final Consumer<GameConfig> onStart;

    public MinesweeperFrame(MinesweeperGame game, BoardRenderer renderer,
                            Consumer<GameConfig> onStart, Runnable onNewGame,
                            int fieldWidth, int fieldHeight, GameConfig config) {
        this.game = game;
        this.renderer = renderer;
        this.config = config;
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        this.onStart = onStart;

        setTitle("Minesweeper");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        GameControlPanel controlPanel = new GameControlPanel(game, config, onStart, onNewGame);
        panel = new MinesweeperPanel(game, renderer, null, fieldWidth, fieldHeight);

        add(controlPanel, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        setSize(fieldWidth + 20, fieldHeight + 80);
        setMinimumSize(new Dimension(400, 350));
        setLocationRelativeTo(null);
    }

    public void newGame(MinesweeperGame newGame, BoardRenderer newRenderer, GameConfig newConfig) {
        this.game = newGame;
        this.renderer = newRenderer;

        remove(panel);
        panel = new MinesweeperPanel(newGame, newRenderer, null, fieldWidth, fieldHeight);
        add(panel, BorderLayout.CENTER);

        GameControlPanel controlPanel = new GameControlPanel(newGame, newConfig, onStart,
                () -> SwingUtilities.getWindowAncestor(panel).dispose());
        add(controlPanel, BorderLayout.NORTH);

        revalidate();
        repaint();
    }

    public static void launch(MinesweeperGame game, BoardRenderer renderer,
                               Consumer<GameConfig> onStart, Runnable onNewGame,
                               int fieldWidth, int fieldHeight, GameConfig config) {
        SwingUtilities.invokeLater(() -> {
            new MinesweeperFrame(game, renderer, onStart, onNewGame,
                    fieldWidth, fieldHeight, config).setVisible(true);
        });
    }
}