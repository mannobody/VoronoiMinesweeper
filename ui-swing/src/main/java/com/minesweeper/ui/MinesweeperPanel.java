package com.minesweeper.ui;

import com.minesweeper.core.BoardRenderer;
import com.minesweeper.core.GameCell;
import com.minesweeper.core.GameState;
import com.minesweeper.core.MinesweeperGame;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;

public class MinesweeperPanel extends JPanel {

    private final MinesweeperGame game;
    private final BoardRenderer renderer;
    private final Runnable onUpdate;
    private final int fieldWidth;
    private final int fieldHeight;
    private int hoveredCellId = -1;
    private double scaleX = 1.0;
    private double scaleY = 1.0;
    private double offsetX = 0;
    private double offsetY = 0;

    public MinesweeperPanel(MinesweeperGame game, BoardRenderer renderer, Runnable onUpdate,
                            int fieldWidth, int fieldHeight) {
        this.game = game;
        this.renderer = renderer;
        this.onUpdate = onUpdate;
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;

        setBackground(Color.WHITE);
        renderer.buildCache(game.getBoard());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateTransform();
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoveredCellId = -1;
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int cellId = findCellAtMouse(e.getX(), e.getY());
                if (cellId != hoveredCellId) {
                    hoveredCellId = cellId;
                    repaint();
                }
            }
        });
    }

    private void updateTransform() {
        int panelW = getWidth();
        int panelH = getHeight();

        if (panelW <= 0 || panelH <= 0) {
            return;
        }

        scaleX = (double) panelW / fieldWidth;
        scaleY = (double) panelH / fieldHeight;

        double scale = Math.min(scaleX, scaleY);
        scaleX = scale;
        scaleY = scale;

        offsetX = (panelW - fieldWidth * scale) / 2.0;
        offsetY = (panelH - fieldHeight * scale) / 2.0;
    }

    private int findCellAtMouse(int mouseX, int mouseY) {
        double fieldX = (mouseX - offsetX) / scaleX;
        double fieldY = (mouseY - offsetY) / scaleY;

        return renderer.findCellAt(fieldX, fieldY, game.getBoard());
    }

    private void handleClick(MouseEvent e) {
        if (game.getState() == GameState.WON || game.getState() == GameState.LOST) {
            return;
        }

        int cellId = findCellAtMouse(e.getX(), e.getY());
        if (cellId == -1) {
            return;
        }

        GameCell cell = game.getBoard().getCell(cellId);

        if (e.getButton() == MouseEvent.BUTTON1) {
            if (cell != null && cell.isRevealed()) {
                game.chord(cellId);
            } else {
                game.reveal(cellId);
            }
        } else if (e.getButton() == MouseEvent.BUTTON3) {
            game.toggleFlag(cellId);
        }

        if (game.getState() == GameState.LOST) {
            game.revealAllMines();
        }

        if (onUpdate != null) {
            onUpdate.run();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        AffineTransform transform = AffineTransform.getTranslateInstance(offsetX, offsetY);
        transform.scale(scaleX, scaleY);
        g2.transform(transform);

        renderer.render(g2, game.getBoard());

        if (hoveredCellId >= 0) {
            renderer.highlightNeighbors(g2, game.getBoard(), hoveredCellId);
            renderer.highlightCell(g2, game.getBoard(), hoveredCellId);
        }
    }
}