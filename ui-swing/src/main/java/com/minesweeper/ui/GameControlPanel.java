package com.minesweeper.ui;

import com.minesweeper.core.BestTimesStore;
import com.minesweeper.core.GameConfig;
import com.minesweeper.core.GameState;
import com.minesweeper.core.MinesweeperGame;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.FlowLayout;
import java.util.function.Consumer;

public class GameControlPanel extends JPanel {

    private final JLabel timerLabel;
    private final JLabel bestTimeLabel;
    private final JLabel statusLabel;
    private final JLabel minesLabel;
    private final MinesweeperGame game;
    private final GameConfig config;
    private final Consumer<GameConfig> onStartCallback;
    private final Runnable onNewGameCallback;
    private final Timer updateTimer;
    private boolean saved;

    public GameControlPanel(MinesweeperGame game, GameConfig config,
                            Consumer<GameConfig> onStartCallback, Runnable onNewGameCallback) {
        this.game = game;
        this.config = config;
        this.onStartCallback = onStartCallback;
        this.onNewGameCallback = onNewGameCallback;
        this.saved = false;

        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));

        timerLabel = new JLabel("Time: 0.0s");

        double best = BestTimesStore.getInstance().get(config.fieldType(), config.difficulty());
        bestTimeLabel = new JLabel(best < 0 ? "Best: --" : "Best: " + best + "s");

        statusLabel = new JLabel("Status: " + game.getState());
        minesLabel = new JLabel("Mines: " + game.getTotalMines());

        updateTimer = new Timer(100, e -> update());

        JButton menuButton = new JButton("Menu");
        menuButton.addActionListener(e -> {
            updateTimer.stop();
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (frame != null) {
                frame.dispose();
            }
            StartWindow startWindow = new StartWindow(onStartCallback);
            startWindow.setVisible(true);
        });

        JButton newGameButton = new JButton("New Game");
        newGameButton.addActionListener(e -> onNewGameCallback.run());

        add(timerLabel);
        add(bestTimeLabel);
        add(statusLabel);
        add(minesLabel);
        add(newGameButton);
        add(menuButton);

        updateTimer.start();
    }

    private void update() {
        double elapsed = game.getElapsedSeconds();
        timerLabel.setText(String.format("Time: %.1fs", elapsed));
        statusLabel.setText("Status: " + game.getState());
        minesLabel.setText("Mines: " + game.getTotalMines()
                + " | Flags: " + game.getFlagCount());

        if (game.getState() == GameState.WON && !saved) {
            saved = true;
            updateTimer.stop();
            double finalTime = game.getElapsedSeconds();
            BestTimesStore.getInstance().save(
                    config.fieldType(), config.difficulty(), finalTime);
            double best = BestTimesStore.getInstance().get(
                    config.fieldType(), config.difficulty());
            bestTimeLabel.setText("Best: " + best + "s");
        }

        if (game.getState() == GameState.LOST) {
            updateTimer.stop();
        }
    }

    public void stopTimer() {
        updateTimer.stop();
    }
}