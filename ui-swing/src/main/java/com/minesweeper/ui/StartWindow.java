package com.minesweeper.ui;

import com.minesweeper.core.BestTimesStore;
import com.minesweeper.core.Difficulty;
import com.minesweeper.core.FieldType;
import com.minesweeper.core.GameConfig;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public class StartWindow extends JFrame {

    private final JComboBox<Difficulty> difficultyCombo;
    private final JComboBox<FieldType> fieldTypeCombo;
    private final JLabel bestTimeLabel;
    private final Consumer<GameConfig> onStart;

    public StartWindow(Consumer<GameConfig> onStart) {
        this.onStart = onStart;

        setTitle("Minesweeper Setup");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        difficultyCombo = new JComboBox<>(Difficulty.values());
        fieldTypeCombo = new JComboBox<>(FieldType.values());

        bestTimeLabel = new JLabel();

        JButton startButton = new JButton("Start Game");
        startButton.addActionListener(e -> onStartGame());

        difficultyCombo.addItemListener(e -> updateBestTime());
        fieldTypeCombo.addItemListener(e -> updateBestTime());

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Difficulty:"), gbc);

        gbc.gridx = 1;
        panel.add(difficultyCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Field Type:"), gbc);

        gbc.gridx = 1;
        panel.add(fieldTypeCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Best Time:"), gbc);

        gbc.gridx = 1;
        panel.add(bestTimeLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(startButton, gbc);

        add(panel);
        pack();
        setLocationRelativeTo(null);

        updateBestTime();
    }

    private void updateBestTime() {
        Difficulty difficulty = (Difficulty) difficultyCombo.getSelectedItem();
        FieldType fieldType = (FieldType) fieldTypeCombo.getSelectedItem();

        double best = BestTimesStore.getInstance().get(fieldType, difficulty);
        bestTimeLabel.setText(best < 0 ? "--" : best + "s");
    }

    private void onStartGame() {
        Difficulty difficulty = (Difficulty) difficultyCombo.getSelectedItem();
        FieldType fieldType = (FieldType) fieldTypeCombo.getSelectedItem();

        GameConfig config = GameConfig.create(difficulty, fieldType);
        onStart.accept(config);
        dispose();
    }
}