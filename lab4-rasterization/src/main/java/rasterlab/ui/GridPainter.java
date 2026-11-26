package rasterlab.ui;

import rasterlab.grid.VirtualGrid;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

public class GridPainter extends JPanel {
    private VirtualGrid grid;
    private int cellSize = 10;
    private boolean showGrid = true;
    private boolean showAxes = true;
    private BiConsumer<Integer, Integer> onCoordSelected;

    public GridPainter(VirtualGrid grid) {
        this.grid = grid;
        setBackground(Color.WHITE);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                emitCoord(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                emitCoord(e.getX(), e.getY());
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    private void emitCoord(int mouseX, int mouseY) {
        if (onCoordSelected == null) {
            return;
        }
        int gx = mouseX / cellSize;
        int gy = mouseY / cellSize;
        int mathX = gx - grid.getOriginX();
        int mathY = grid.getOriginY() - gy;
        onCoordSelected.accept(mathX, mathY);
    }

    public void setGrid(VirtualGrid grid) {
        this.grid = grid;
        revalidate();
        repaint();
    }

    public void setCellSize(int cellSize) {
        this.cellSize = Math.max(4, Math.min(48, cellSize));
        revalidate();
        repaint();
    }

    public void setShowGrid(boolean showGrid) {
        this.showGrid = showGrid;
        repaint();
    }

    public void setShowAxes(boolean showAxes) {
        this.showAxes = showAxes;
        repaint();
    }

    public void setOnCoordSelected(BiConsumer<Integer, Integer> onCoordSelected) {
        this.onCoordSelected = onCoordSelected;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(grid.getWidth() * cellSize, grid.getHeight() * cellSize);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = grid.getWidth();
        int h = grid.getHeight();
        int ox = grid.getOriginX();
        int oy = grid.getOriginY();

        for (int gx = 0; gx < w; gx++) {
            for (int gy = 0; gy < h; gy++) {
                double intensity = grid.getIntensity(gx, gy);
                if (intensity > 0.0) {
                    int alpha = (int) Math.round(intensity * 255.0);
                    g2.setColor(new Color(30, 95, 215, alpha));
                    g2.fillRect(gx * cellSize, gy * cellSize, cellSize, cellSize);
                }
            }
        }

        if (showGrid && cellSize >= 6) {
            g2.setColor(new Color(225, 228, 234));
            for (int gx = 0; gx <= w; gx++) {
                int px = gx * cellSize;
                g2.drawLine(px, 0, px, h * cellSize);
            }
            for (int gy = 0; gy <= h; gy++) {
                int py = gy * cellSize;
                g2.drawLine(0, py, w * cellSize, py);
            }
        }

        if (showAxes) {
            int axisX = ox * cellSize + cellSize / 2;
            int axisY = oy * cellSize + cellSize / 2;
            g2.setColor(new Color(200, 45, 45));
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawLine(0, axisY, w * cellSize, axisY);
            g2.drawLine(axisX, 0, axisX, h * cellSize);
            g2.setStroke(new BasicStroke(1.0f));

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.setColor(new Color(60, 65, 75));

            int stepLabel = cellSize < 12 ? 10 : 5;
            for (int gx = ox % stepLabel; gx < w; gx += stepLabel) {
                int val = gx - ox;
                if (val == 0) {
                    continue;
                }
                int px = gx * cellSize + cellSize / 2;
                g2.drawLine(px, axisY - 3, px, axisY + 3);
                g2.drawString(Integer.toString(val), px + 2, Math.min(getHeight() - 4, axisY + 14));
            }
            for (int gy = oy % stepLabel; gy < h; gy += stepLabel) {
                int val = oy - gy;
                if (val == 0) {
                    continue;
                }
                int py = gy * cellSize + cellSize / 2;
                g2.drawLine(axisX - 3, py, axisX + 3, py);
                g2.drawString(Integer.toString(val), Math.min(getWidth() - 24, axisX + 6), py - 2);
            }
            g2.drawString("(0,0)", axisX + 5, axisY + 13);
            g2.drawString("X", w * cellSize - 16, axisY - 6);
            g2.drawString("Y", axisX + 6, 14);
        }
    }
}
