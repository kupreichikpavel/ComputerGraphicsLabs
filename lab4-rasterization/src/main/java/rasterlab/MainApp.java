package rasterlab;

import rasterlab.engine.RasterEngine;
import rasterlab.engine.StepLog;
import rasterlab.grid.VirtualGrid;
import rasterlab.ui.BenchmarkPanel;
import rasterlab.ui.GridPainter;
import javax.swing.*;
import java.awt.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            JFrame frame = new JFrame("Лабораторная работа 4 — Базовые растровые алгоритмы");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 780);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Растеризация и сетка", createRasterTab());
            tabs.addTab("Бенчмарк и графики", new BenchmarkPanel());

            frame.add(tabs);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static JPanel createRasterTab() {
        VirtualGrid grid = new VirtualGrid(81, 61);
        GridPainter painter = new GridPainter(grid);

        JComboBox<String> algoBox = new JComboBox<>(new String[]{
                "Пошаговый алгоритм",
                "Алгоритм ЦДА (DDA)",
                "Брезенхем (отрезок)",
                "Брезенхем (окружность)",
                "Алгоритм Ву (сглаживание)",
                "Квадратичная кривая Безье"
        });

        JTextField x0Field = new JTextField("-20", 4);
        JTextField y0Field = new JTextField("-10", 4);
        JTextField x1Field = new JTextField("25", 4);
        JTextField y1Field = new JTextField("18", 4);
        JTextField rOrCtrlField = new JTextField("16", 5);
        JTextField x2Field = new JTextField("20",4), y2Field = new JTextField("-12",4);
        JCheckBox accumulate = new JCheckBox("Накопление фигур");
        JLabel status = new JLabel("Готово");

        JSlider zoomSlider = new JSlider(6, 36, 10);
        zoomSlider.addChangeListener(e -> painter.setCellSize(zoomSlider.getValue()));

        JCheckBox gridBox = new JCheckBox("Сетка", true);
        gridBox.addActionListener(e -> painter.setShowGrid(gridBox.isSelected()));

        JCheckBox axesBox = new JCheckBox("Оси и подписи", true);
        axesBox.addActionListener(e -> painter.setShowAxes(axesBox.isSelected()));

        JTextArea logArea = new JTextArea(18, 34);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JButton drawBtn = new JButton("Построить");
        JButton fanBtn = new JButton("Веер (8 октантов)");
        JButton clearBtn = new JButton("Очистить");

        painter.setOnCoordSelected((mx, my) -> {
            if (algoBox.getSelectedIndex()==3) { x0Field.setText(Integer.toString(mx)); y0Field.setText(Integer.toString(my)); } else { x1Field.setText(Integer.toString(mx)); y1Field.setText(Integer.toString(my)); }
        });

        Runnable renderSelected = () -> {
            try {
                int x0 = Integer.parseInt(x0Field.getText().trim());
                int y0 = Integer.parseInt(y0Field.getText().trim());
                String algo = (String) algoBox.getSelectedItem();
                boolean circle = algo.equals("Брезенхем (окружность)");
                int x1 = circle ? 0 : Integer.parseInt(x1Field.getText().trim());
                int y1 = circle ? 0 : Integer.parseInt(y1Field.getText().trim());
                int rOrCtrl = circle ? Integer.parseInt(rOrCtrlField.getText().trim()) : 0;
                boolean curve = algo.equals("Квадратичная кривая Безье");
                int x2 = curve ? Integer.parseInt(x2Field.getText().trim()) : 0;
                int y2 = curve ? Integer.parseInt(y2Field.getText().trim()) : 0;
                if (Math.abs((long)x0)>40 || Math.abs((long)y0)>30 || Math.abs((long)x1)>40 || Math.abs((long)y1)>30 || Math.abs((long)x2)>40 || Math.abs((long)y2)>30 || rOrCtrl<0 || rOrCtrl>30) throw new NumberFormatException();
                if (!accumulate.isSelected()) grid.clear();
                StepLog log = switch (algo) {
                    case "Пошаговый алгоритм" -> RasterEngine.stepLineWithLog(x0, y0, x1, y1, grid);
                    case "Алгоритм ЦДА (DDA)" -> RasterEngine.ddaLineWithLog(x0, y0, x1, y1, grid);
                    case "Брезенхем (отрезок)" -> RasterEngine.bresenhamLineWithLog(x0, y0, x1, y1, grid);
                    case "Брезенхем (окружность)" -> RasterEngine.bresenhamCircleWithLog(x0, y0, Math.abs(rOrCtrl), grid);
                    case "Алгоритм Ву (сглаживание)" -> RasterEngine.wuLineWithLog(x0, y0, x1, y1, grid);
                    case "Квадратичная кривая Безье" ->
                            RasterEngine.castlePittewayConicWithLog(x0, y0, x1, y1, x2, y2, grid);
                    default -> RasterEngine.bresenhamLineWithLog(x0, y0, x1, y1, grid);
                };

                StringBuilder sb = new StringBuilder("=== " + log.title() + " ===\n");
                for (String line : log.steps()) {
                    sb.append(line).append('\n');
                }
                logArea.setText(sb.toString());
                status.setText("Закрашено пикселей: " + grid.countActivePixels());
                painter.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Введите целые координаты: X от -40 до 40, Y от -30 до 30, R от 0 до 30.", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
            }
        };

        drawBtn.addActionListener(e -> renderSelected.run());
        fanBtn.addActionListener(e -> {
            grid.clear();
            int cx = 0;
            int cy = 0;
            int len = 22;
            String algo = (String) algoBox.getSelectedItem();
            double[][] dirs = {
                    {1, 0}, {1, 0.5}, {1, 1}, {0.5, 1},
                    {0, 1}, {-0.5, 1}, {-1, 1}, {-1, 0.5},
                    {-1, 0}, {-1, -0.5}, {-1, -1}, {-0.5, -1},
                    {0, -1}, {0.5, -1}, {1, -1}, {1, -0.5}
            };
            for (double[] d : dirs) {
                int ex = cx + (int) Math.round(d[0] * len);
                int ey = cy + (int) Math.round(d[1] * len);
                if ("Алгоритм ЦДА (DDA)".equals(algo)) {
                    RasterEngine.ddaLine(cx, cy, ex, ey, grid);
                } else if ("Пошаговый алгоритм".equals(algo)) {
                    RasterEngine.stepLine(cx, cy, ex, ey, grid);
                } else if ("Алгоритм Ву (сглаживание)".equals(algo)) {
                    RasterEngine.wuLine(cx, cy, ex, ey, grid);
                } else {
                    RasterEngine.bresenhamLine(cx, cy, ex, ey, grid);
                }
            }
            status.setText("Веер: " + grid.countActivePixels() + " пикселей");
            logArea.setText("Веер: 16 направлений, все 8 октантов.");
            painter.repaint();
        });

        clearBtn.addActionListener(e -> {
            grid.clear();
            logArea.setText("");
            status.setText("Растр очищен");
            painter.repaint();
        });

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        controls.setPreferredSize(new Dimension(275, 500));
        JLabel heading = new JLabel("Параметры растеризации");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
        controls.add(heading); controls.add(Box.createVerticalStrut(12));
        controls.add(algoBox);
        algoBox.setMaximumSize(new Dimension(260, 34));
        JPanel start = fields("Начало / центр", x0Field, y0Field);
        JPanel end = fields("Конец / контрольная точка", x1Field, y1Field);
        JPanel third = fields("Конец кривой", x2Field, y2Field);
        JPanel radius = new JPanel(new FlowLayout(FlowLayout.LEFT)); radius.add(new JLabel("Радиус R")); radius.add(rOrCtrlField);
        controls.add(start); controls.add(end); controls.add(third); controls.add(radius);
        Runnable update = () -> {
            boolean c = algoBox.getSelectedIndex()==3, b = algoBox.getSelectedIndex()==5;
            end.setVisible(!c); radius.setVisible(c); third.setVisible(b); fanBtn.setEnabled(!c && !b);
            controls.revalidate(); controls.repaint();
        };
        algoBox.addActionListener(e -> update.run()); update.run();
        for (JButton button : new JButton[]{drawBtn, fanBtn, clearBtn}) {
            button.setAlignmentX(Component.LEFT_ALIGNMENT); button.setMaximumSize(new Dimension(260,34));
            controls.add(Box.createVerticalStrut(5)); controls.add(button);
        }
        controls.add(Box.createVerticalStrut(18)); controls.add(new JLabel("Масштаб пикселя")); controls.add(zoomSlider);
        controls.add(gridBox); controls.add(axesBox); controls.add(accumulate);
        controls.add(Box.createVerticalGlue());
        controls.add(new JLabel("Щелчок по сетке — конечная точка"));
        JPanel main = new JPanel(new BorderLayout(8,8));
        main.add(controls, BorderLayout.WEST);
        JScrollPane canvas = new JScrollPane(painter);
        JPanel center = new JPanel(new BorderLayout()); center.add(canvas); center.add(status,BorderLayout.SOUTH);
        JPanel logs = new JPanel(new BorderLayout()); logs.setBorder(BorderFactory.createTitledBorder("Сопроводительные вычисления"));
        logs.add(new JScrollPane(logArea)); logs.setPreferredSize(new Dimension(340,500));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,center,logs); split.setResizeWeight(.72);
        main.add(split, BorderLayout.CENTER);
        renderSelected.run();
        return main;
    }
    private static JPanel fields(String title, JTextField x, JTextField y) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(new JLabel("X")); p.add(x); p.add(new JLabel("Y")); p.add(y);
        p.setMaximumSize(new Dimension(270,65)); return p;
    }
}
