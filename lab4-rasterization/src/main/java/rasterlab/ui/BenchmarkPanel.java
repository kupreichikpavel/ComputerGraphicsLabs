package rasterlab.ui;

import rasterlab.engine.RasterEngine;
import rasterlab.grid.VirtualGrid;
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class BenchmarkPanel extends JPanel {
    private final JTextArea summaryArea = new JTextArea(7, 50);
    private final ChartCanvas chartCanvas = new ChartCanvas();

    private final int[] counts = {5_000, 20_000, 50_000, 100_000};
    private double[] ddaTimesMs;
    private double[] bresenhamTimesMs;
    private double[] wuTimesMs;

    private final int[] lengths = {10, 30, 70, 120};
    private double[] ddaLenTimesMs;
    private double[] bresLenTimesMs;

    public BenchmarkPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton runBtn = new JButton("Запустить стресс-тест (100 000 отрезков + 50 000 окружностей)");
        runBtn.addActionListener(e -> {
            runBtn.setEnabled(false);
            summaryArea.setText("Выполняется стресс-тест…");
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() { runBenchmark(); return null; }
                protected void done() { runBtn.setEnabled(true); try { get(); } catch (Exception ex) { summaryArea.setText(ex.toString()); } }
            }.execute();
        });

        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.add(runBtn, BorderLayout.NORTH);
        topPanel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(chartCanvas, BorderLayout.CENTER);
    }

    private void runBenchmark() {
        Random rnd = new Random(42);
        VirtualGrid benchGrid = new VirtualGrid(400, 400);

        int totalSegments = 100_000;
        int[][] segs = new int[totalSegments][4];
        for (int i = 0; i < totalSegments; i++) {
            int major = 2 + rnd.nextInt(148), minor = 1 + rnd.nextInt(major - 1);
            int oct = i % 8;
            segs[i][2] = (oct % 4 == 0 || oct % 4 == 3 ? major : minor) * (oct >= 2 && oct <= 5 ? -1 : 1);
            segs[i][3] = (oct % 4 == 0 || oct % 4 == 3 ? minor : major) * (oct >= 4 ? -1 : 1);
        }

        int totalCircles = 50_000;
        int[][] circles = new int[totalCircles][3];
        for (int i = 0; i < totalCircles; i++) {
            circles[i][0] = rnd.nextInt(240) - 120;
            circles[i][1] = rnd.nextInt(240) - 120;
            circles[i][2] = 2 + rnd.nextInt(60);
        }

        for (int i = 0; i < 10000; i++) {
            int[] a = segs[i];
            RasterEngine.ddaLine(a[0],a[1],a[2],a[3],benchGrid);
            RasterEngine.bresenhamLine(a[0],a[1],a[2],a[3],benchGrid);
            RasterEngine.wuLine(a[0],a[1],a[2],a[3],benchGrid);
            int[] c = circles[i]; RasterEngine.bresenhamCircle(c[0],c[1],c[2],benchGrid);
        }
        benchGrid.clear();
        long t0 = System.nanoTime();
        for (int i = 0; i < totalSegments; i++) {
            RasterEngine.ddaLine(segs[i][0], segs[i][1], segs[i][2], segs[i][3], benchGrid);
        }
        long ddaSegNs = System.nanoTime() - t0;

        benchGrid.clear();
        t0 = System.nanoTime();
        for (int i = 0; i < totalSegments; i++) {
            RasterEngine.bresenhamLine(segs[i][0], segs[i][1], segs[i][2], segs[i][3], benchGrid);
        }
        long bresSegNs = System.nanoTime() - t0;

        benchGrid.clear();
        t0 = System.nanoTime();
        for (int i = 0; i < totalSegments; i++) {
            RasterEngine.wuLine(segs[i][0], segs[i][1], segs[i][2], segs[i][3], benchGrid);
        }
        long wuSegNs = System.nanoTime() - t0;

        benchGrid.clear();
        t0 = System.nanoTime();
        for (int i = 0; i < totalCircles; i++) {
            RasterEngine.bresenhamCircle(circles[i][0], circles[i][1], circles[i][2], benchGrid);
        }
        long circleNs = System.nanoTime() - t0;

        ddaTimesMs = new double[counts.length];
        bresenhamTimesMs = new double[counts.length];
        wuTimesMs = new double[counts.length];
        for (int idx = 0; idx < counts.length; idx++) {
            int n = counts[idx];
            benchGrid.clear();
            long s1 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                RasterEngine.ddaLine(segs[i][0], segs[i][1], segs[i][2], segs[i][3], benchGrid);
            }
            ddaTimesMs[idx] = (System.nanoTime() - s1) / 1_000_000.0;

            benchGrid.clear();
            long s2 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                RasterEngine.bresenhamLine(segs[i][0], segs[i][1], segs[i][2], segs[i][3], benchGrid);
            }
            bresenhamTimesMs[idx] = (System.nanoTime() - s2) / 1_000_000.0;

            benchGrid.clear();
            long s3 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                RasterEngine.wuLine(segs[i][0], segs[i][1], segs[i][2], segs[i][3], benchGrid);
            }
            wuTimesMs[idx] = (System.nanoTime() - s3) / 1_000_000.0;
        }

        ddaLenTimesMs = new double[lengths.length];
        bresLenTimesMs = new double[lengths.length];
        for (int idx = 0; idx < lengths.length; idx++) {
            int len = lengths[idx];
            benchGrid.clear();
            long s1 = System.nanoTime();
            for (int i = 0; i < 20_000; i++) {
                RasterEngine.ddaLine(-len / 2, -len / 3, len / 2, len / 3, benchGrid);
            }
            ddaLenTimesMs[idx] = (System.nanoTime() - s1) / 1_000_000.0;

            benchGrid.clear();
            long s2 = System.nanoTime();
            for (int i = 0; i < 20_000; i++) {
                RasterEngine.bresenhamLine(-len / 2, -len / 3, len / 2, len / 3, benchGrid);
            }
            bresLenTimesMs[idx] = (System.nanoTime() - s2) / 1_000_000.0;
        }

        SwingUtilities.invokeLater(() -> { summaryArea.setText(String.format(
                "Стресс-тест 100 000 отрезков (виртуальный растр, без UI):%n" +
                "  ЦДА (DDA):        %.2f мс%n" +
                "  Брезенхем:        %.2f мс%n" +
                "  Ву (Anti-alias):  %.2f мс%n" +
                "Стресс-тест 50 000 окружностей (Брезенхем): %.2f мс",
                ddaSegNs / 1_000_000.0,
                bresSegNs / 1_000_000.0,
                wuSegNs / 1_000_000.0,
                circleNs / 1_000_000.0
        ));
        chartCanvas.repaint(); });
    }

    private class ChartCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int midY = getHeight() / 2;
            drawSeriesChart(g2, 40, 20, getWidth() - 80, midY - 35,
                    "Время (мс) от количества отрезков", counts, ddaTimesMs, bresenhamTimesMs, wuTimesMs);
            drawSeriesChart(g2, 40, midY + 15, getWidth() - 80, getHeight() - midY - 35,
                    "Время (мс) от длины отрезка (20 000 шт.)", lengths, ddaLenTimesMs, bresLenTimesMs, null);
        }

        private void drawSeriesChart(Graphics2D g2, int x, int y, int w, int h,
                                     String title, int[] xVals, double[] s1, double[] s2, double[] s3) {
            if (w <= 60 || h <= 40) {
                return;
            }
            g2.setColor(Color.WHITE);
            g2.fillRect(x, y, w, h);
            g2.setColor(Color.GRAY);
            g2.drawRect(x, y, w, h);
            g2.setColor(Color.BLACK);
            g2.drawString(title, x + 10, y + 16);

            if (s1 == null || s2 == null) {
                return;
            }

            double maxVal = 1.0;
            for (double v : s1) {
                maxVal = Math.max(maxVal, v);
            }
            for (double v : s2) {
                maxVal = Math.max(maxVal, v);
            }
            if (s3 != null) {
                for (double v : s3) {
                    maxVal = Math.max(maxVal, v);
                }
            }

            int plotX = x + 45;
            int plotY = y + 28;
            int plotW = w - 65;
            int plotH = h - 48;
            if (plotW <= 10 || plotH <= 10) {
                return;
            }

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(plotX, plotY + plotH, plotX + plotW, plotY + plotH);
            g2.drawLine(plotX, plotY, plotX, plotY + plotH);

            for (int tick=0; tick<=4; tick++) {
                int yy=plotY+plotH-tick*plotH/4;
                g2.setColor(new Color(225,228,234)); g2.drawLine(plotX,yy,plotX+plotW,yy);
                g2.setColor(Color.DARK_GRAY); g2.drawString(String.format("%.1f",maxVal*tick/4),plotX-42,yy+4);
            }
            plotLine(g2, plotX, plotY, plotW, plotH, xVals, s1, maxVal, new Color(210, 50, 50), "DDA");
            plotLine(g2, plotX, plotY, plotW, plotH, xVals, s2, maxVal, new Color(30, 110, 210), "Bresenham");
            if (s3 != null) {
                plotLine(g2, plotX, plotY, plotW, plotH, xVals, s3, maxVal, new Color(35, 155, 85), "Wu");
            }

            for (int i = 0; i < xVals.length; i++) {
                int px = plotX + (int) ((double) xVals[i] / xVals[xVals.length - 1] * plotW);
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(Integer.toString(xVals[i]), px - 12, plotY + plotH + 14);
            }
        }

        private void plotLine(Graphics2D g2, int px, int py, int pw, int ph,
                              int[] xVals, double[] vals, double maxVal, Color color, String label) {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            for (int i = 0; i < vals.length - 1; i++) {
                int x1 = px + (int) ((double) xVals[i] / xVals[xVals.length - 1] * pw);
                int y1 = py + ph - (int) ((vals[i] / maxVal) * ph);
                int x2 = px + (int) ((double) xVals[i+1] / xVals[xVals.length - 1] * pw);
                int y2 = py + ph - (int) ((vals[i + 1] / maxVal) * ph);
                g2.drawLine(x1, y1, x2, y2);
                g2.fillOval(x1 - 3, y1 - 3, 6, 6);
            }
            int lastX = px + pw;
            int lastY = py + ph - (int) ((vals[vals.length - 1] / maxVal) * ph);
            g2.fillOval(lastX - 3, lastY - 3, 6, 6);
            g2.drawString(label, lastX - 45, Math.max(py + 12, lastY - 6));
            g2.setStroke(new BasicStroke(1f));
        }
    }
}
