package lab6;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Locale;
import java.util.function.Supplier;

public class Main {

  static final Color BG = new Color(239, 243, 248), INK = new Color(25, 41, 60), BLUE = new Color(
      27, 95, 175);
  static final Color GRID = new Color(229, 235, 242);
  final LetterModel model = new LetterModel();
  Matrix4 matrix = Matrix4.identity();
  final View[] views = new View[4];
  final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"1", "2", "3", "4"}, 4) {
    @Override
    public boolean isCellEditable(int r, int c) {
      return false;
    }
  };
  final JLabel status = new JLabel("Исходная модель: 22 вершины, 33 ребра");
  final JFrame frame = new JFrame("Лабораторная работа 6 — трехмерная графика");
  final JSpinner[] move = triple(0, 0, 0), scale = triple(1, 1, 1), axis = triple(0, 1,
      0), point = triple(0, 0, 0);
  final JSpinner angle = number(45);
  final JTabbedPane tabs = new JTabbedPane();

  public Main() {
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setMinimumSize(new Dimension(990, 720));
    JPanel root = new JPanel(new BorderLayout(12, 12));
    root.setBorder(new EmptyBorder(15, 15, 12, 15));
    root.setBackground(BG);
    JPanel header = new JPanel(new BorderLayout());
    header.setOpaque(false);
    JLabel title = new JLabel("Трехмерная модель · буква К");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 25f));
    title.setForeground(INK);
    JLabel sub = new JLabel(
        "6a  /  Каркас     •     6b  /  Преобразования     •     6c  /  Проекции");
    sub.setForeground(new Color(80, 98, 120));
    JPanel heading = new JPanel(new BorderLayout());
    heading.setOpaque(false);
    heading.add(title, BorderLayout.NORTH);
    heading.add(sub, BorderLayout.SOUTH);
    header.add(heading, BorderLayout.WEST);
    JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 9));
    tools.setOpaque(false);
    tools.add(action("Вписать модель в окно", () -> {
      for (View v : views) {
        v.fit();
      }
    }));
    tools.add(action("Сбросить всё", () -> reset()));
    header.add(tools, BorderLayout.EAST);
    root.add(header, BorderLayout.NORTH);
    for (Projection p : Projection.values()) {
      views[p.ordinal()] = new View(p);
    }
    tabs.addTab("3D-модель", views[0]);
    JPanel projections = new JPanel(new GridLayout(1, 3, 7, 0));
    projections.setBackground(BG);
    for (int i = 1; i < 4; i++) {
      projections.add(views[i]);
    }
    tabs.addTab("Три ортографические проекции", projections);
    root.add(tabs, BorderLayout.CENTER);
    JScrollPane sidebar = new JScrollPane(controls(),
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    sidebar.setBorder(null);
    sidebar.setPreferredSize(new Dimension(365, 620));
    sidebar.getVerticalScrollBar().setUnitIncrement(16);
    root.add(sidebar, BorderLayout.EAST);
    status.setForeground(INK);
    status.setBorder(new EmptyBorder(2, 2, 2, 2));
    root.add(status, BorderLayout.SOUTH);
    frame.setContentPane(root);
    frame.setSize(1380, 820);
    frame.setLocationRelativeTo(null);
    refresh();
  }

  static JSpinner number(double value) {
    JSpinner s = new JSpinner(new SpinnerNumberModel(value, -1000000.0, 1000000.0, 0.1));
    s.setEditor(new JSpinner.NumberEditor(s, "0.######"));
    s.setPreferredSize(new Dimension(90, 27));
    return s;
  }

  static JSpinner[] triple(double x, double y, double z) {
    return new JSpinner[]{number(x), number(y), number(z)};
  }

  static double val(JSpinner s) {
    try {
      s.commitEdit();
    } catch (java.text.ParseException e) {
      throw new IllegalArgumentException("Введите корректное число");
    }
    double v = ((Number) s.getValue()).doubleValue();
    if (!Double.isFinite(v)) {
      throw new IllegalArgumentException("Введите конечное число");
    }
    return v;
  }

  static JPanel group(String name) {
    JPanel p = new JPanel();
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    p.setBackground(Color.WHITE);
    p.setAlignmentX(Component.LEFT_ALIGNMENT);
    p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(name),
        new EmptyBorder(3, 8, 7, 8)));
    return p;
  }

  static JPanel fields(String[] names, JSpinner[] inputs) {
    JPanel p = new JPanel(new GridLayout(2, names.length, 6, 2));
    p.setOpaque(false);
    p.setAlignmentX(Component.LEFT_ALIGNMENT);
    for (String name : names) {
      JLabel l = new JLabel(name);
      l.setForeground(INK);
      p.add(l);
    }
    for (JSpinner s : inputs) {
      p.add(s);
    }
    return p;
  }

  static JButton action(String title, Runnable run) {
    JButton b = new JButton(title);
    b.setAlignmentX(Component.LEFT_ALIGNMENT);
    b.setFocusPainted(false);
    b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 29));
    b.addActionListener(e -> run.run());
    return b;
  }

  JPanel controls() {
    JPanel p = new JPanel();
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    p.setBackground(BG);
    JPanel t = group("Перенос");
    t.add(fields(new String[]{"ΔX", "ΔY", "ΔZ"}, move));
    t.add(Box.createVerticalStrut(5));
    t.add(action("Выполнить перенос", () -> apply("Перенос",
        () -> Matrix4.translation(val(move[0]), val(move[1]), val(move[2])))));
    p.add(t);
    JPanel s = group("Масштабирование");
    s.add(fields(new String[]{"Sx", "Sy", "Sz"}, scale));
    s.add(Box.createVerticalStrut(5));
    s.add(action("Изменить масштаб", () -> apply("Масштабирование",
        () -> Matrix4.scale(val(scale[0]), val(scale[1]), val(scale[2])))));
    p.add(s);
    JPanel r = group("Вращение вокруг произвольной оси");
    r.add(new JLabel("Направляющий вектор оси"));
    r.add(fields(new String[]{"Ux", "Uy", "Uz"}, axis));
    r.add(Box.createVerticalStrut(4));
    r.add(new JLabel("Точка на оси P"));
    r.add(fields(new String[]{"Px", "Py", "Pz"}, point));
    r.add(Box.createVerticalStrut(4));
    r.add(fields(new String[]{"Угол, градусы"}, new JSpinner[]{angle}));
    r.add(Box.createVerticalStrut(5));
    r.add(action("Выполнить вращение", () -> apply("Вращение",
        () -> Matrix4.rotationAroundLine(val(axis[0]), val(axis[1]), val(axis[2]), val(point[0]),
            val(point[1]), val(point[2]), val(angle)))));
    p.add(r);
    JPanel m = group("Итоговая матрица M (4 × 4)");
    JTable table = new JTable(tableModel);
    table.setRowHeight(26);
    table.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
    table.setTableHeader(null);
    table.setEnabled(false);
    table.setForeground(INK);
    table.setGridColor(GRID);
    table.setPreferredScrollableViewportSize(new Dimension(310, 104));
    table.setPreferredSize(new Dimension(310, 104));
    table.setMinimumSize(new Dimension(0, 104));
    table.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
    table.setAlignmentX(Component.LEFT_ALIGNMENT);
    m.add(table);
    JLabel note = new JLabel(
        "<html>Столбец координат: p′ = M · p<br>Новое преобразование: M ← A · M</html>");
    note.setFont(note.getFont().deriveFont(11f));
    m.add(note);
    p.add(m);
    p.add(Box.createVerticalGlue());
    for (Component c : p.getComponents()) {
      if (c instanceof JPanel panel) {
        for (Component child : panel.getComponents()) {
          if (child instanceof JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
          }
        }
        Dimension d = panel.getPreferredSize();
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, d.height));
        panel.setMinimumSize(new Dimension(0, d.height));
      }
    }
    return p;
  }

  void apply(String name, Supplier<Matrix4> op) {
    try {
      Matrix4 next = op.get().multiply(matrix);
      for (double[] p : model.transformed(next)) {
        for (double a : p) {
          if (!Double.isFinite(a) || Math.abs(a) > 1e12) {
            throw new IllegalArgumentException("Координаты слишком велики");
          }
        }
      }
      matrix = next;
      status.setText(name + " выполнено · матрица и все проекции обновлены");
      refresh();
    } catch (IllegalArgumentException ex) {
      JOptionPane.showMessageDialog(frame, ex.getMessage(), "Некорректные параметры",
          JOptionPane.WARNING_MESSAGE);
    }
  }

  void reset() {
    matrix = Matrix4.identity();
    for (int i = 0; i < 3; i++) {
      move[i].setValue(0.0);
      scale[i].setValue(1.0);
      axis[i].setValue(i == 1 ? 1.0 : 0.0);
      point[i].setValue(0.0);
    }
    angle.setValue(45.0);
    for (View v : views) {
      v.resetView();
    }
    status.setText("Исходная модель восстановлена");
    refresh();
  }

  void refresh() {
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 4; j++) {
        double x = matrix.get(i, j);
        if (Math.abs(x) < 0.00005) {
          x = 0;
        }
        tableModel.setValueAt(Math.abs(x) >= 1000 ? String.format(Locale.ROOT, "%.2e", x)
            : String.format(Locale.ROOT, "%.4f", x), i, j);
      }
    }
    for (View v : views) {
      v.repaint();
    }
  }

  class View extends JPanel {

    final Projection mode;
    double yaw = .48, pitch = .30, zoom = 1, centerU = 0, centerV = 0;
    int lastX, lastY;
    boolean pan, pendingFit;

    View(Projection mode) {
      this.mode = mode;
      addComponentListener(new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
          if (pendingFit && getWidth() > 0 && getHeight() > 0) {
            fit();
          }
        }
      });
      setBackground(Color.WHITE);
      setBorder(BorderFactory.createLineBorder(new Color(210, 220, 232)));
      MouseAdapter mouse = new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
          lastX = e.getX();
          lastY = e.getY();
          pan = mode != Projection.SPACE || SwingUtilities.isRightMouseButton(e) || e.isShiftDown();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
          int dx = e.getX() - lastX, dy = e.getY() - lastY;
          lastX = e.getX();
          lastY = e.getY();
          if (pan) {
            centerU -= dx / pixels();
            centerV += dy / pixels();
          } else {
            yaw += dx * .009;
            pitch = Math.max(-1.55, Math.min(1.55, pitch + dy * .009));
          }
          repaint();
        }

        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {
          zoom = Math.max(1e-12,
              Math.min(200, zoom * Math.pow(1.12, -e.getPreciseWheelRotation())));
          repaint();
        }
      };
      addMouseListener(mouse);
      addMouseMotionListener(mouse);
      addMouseWheelListener(mouse);
    }

    void resetView() {
      pendingFit = false;
      yaw = .48;
      pitch = .30;
      zoom = 1;
      centerU = centerV = 0;
      repaint();
    }

    double base() {
      return Math.max(12, Math.min(getWidth(), getHeight()) * .125);
    }

    double pixels() {
      return base() * zoom;
    }

    double[] project(double[] p) {
      return mode.project(p, yaw, pitch);
    }

    double sx(double u) {
      return getWidth() / 2.0 + (u - centerU) * pixels();
    }

    double sy(double v) {
      return getHeight() / 2.0 - (v - centerV) * pixels();
    }

    void fit() {
      if (getWidth() <= 0 || getHeight() <= 0) {
        pendingFit = true;
        return;
      }
      pendingFit = false;
      double minU = 0, maxU = 0, minV = 0, maxV = 0;
      for (double[] p : model.transformed(matrix)) {
        double[] q = project(p);
        minU = Math.min(minU, q[0]);
        maxU = Math.max(maxU, q[0]);
        minV = Math.min(minV, q[1]);
        maxV = Math.max(maxV, q[1]);
      }
      centerU = (minU + maxU) / 2;
      centerV = (minV + maxV) / 2;
      double w = Math.max(100, getWidth() - 85), h = Math.max(100, getHeight() - 100);
      zoom = Math.min(w / Math.max(1, maxU - minU), h / Math.max(1, maxV - minV)) / base();
      repaint();
    }

    void line(Graphics2D g, double[] a, double[] b) {
      g.draw(new Line2D.Double(sx(a[0]), sy(a[1]), sx(b[0]), sy(b[1])));
    }

    @Override
    protected void paintComponent(Graphics gg) {
      super.paintComponent(gg);
      Graphics2D g = (Graphics2D) gg.create();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = getWidth(), h = getHeight();
      double step = Math.pow(10, Math.floor(Math.log10(38 / pixels())));
      while (step * pixels() < 25) {
        step *= 2;
      }
      g.setColor(GRID);
      g.setStroke(new BasicStroke(1));
      double originX = sx(0), originY = sy(0), spacing = step * pixels();
      for (double x = ((originX % spacing) + spacing) % spacing; x < w; x += spacing) {
        g.draw(new Line2D.Double(x, 0, x, h));
      }
      for (double y = ((originY % spacing) + spacing) % spacing; y < h; y += spacing) {
        g.draw(new Line2D.Double(0, y, w, y));
      }
      double extent = Math.max(5, Math.hypot(w, h) / pixels() + Math.hypot(centerU, centerV));
      Color[] colors = {new Color(190, 66, 61), new Color(37, 131, 84), new Color(63, 104, 197)};
      String[] names = {"X", "Y", "Z"};
      for (int i = 0; i < 3; i++) {
        double[] unit = new double[3];
        unit[i] = 1;
        double[] d = project(unit);
        double len = Math.hypot(d[0], d[1]);
        if (len < 1e-9) {
          continue;
        }
        g.setColor(colors[i]);
        g.setStroke(new BasicStroke(1.5f));
        line(g, new double[]{-d[0] * extent, -d[1] * extent},
            new double[]{d[0] * extent, d[1] * extent});
        double ox = sx(0), oy = sy(0), vx = d[0] / len, vy = -d[1] / len;
        double k = Math.min(w * .33, h * .33);
        double ax = ox + vx * k, ay = oy + vy * k;
        if (ax >= 15 && ax < w - 15 && ay >= 36 && ay < h - 35) {
          Path2D arrow = new Path2D.Double();
          arrow.moveTo(ax, ay);
          arrow.lineTo(ax - vx * 9 - vy * 4, ay - vy * 9 + vx * 4);
          arrow.lineTo(ax - vx * 9 + vy * 4, ay - vy * 9 - vx * 4);
          arrow.closePath();
          g.fill(arrow);
          g.drawString(names[i], (float) (ax + 8), (float) (ay - 7));
        }
      }
      g.setColor(INK);
      g.drawString("O", (float) (sx(0) + 5), (float) (sy(0) + 15));
      double[][] points = model.transformed(matrix);
      double[][] projected = new double[points.length][];
      for (int i = 0; i < points.length; i++) {
        projected[i] = project(points[i]);
      }
      g.setColor(BLUE);
      g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
      for (int[] edge : model.edges) {
        line(g, projected[edge[0]], projected[edge[1]]);
      }
      for (double[] p : projected) {
        g.fill(new Ellipse2D.Double(sx(p[0]) - 2.5, sy(p[1]) - 2.5, 5, 5));
      }
      g.setColor(new Color(255, 255, 255, 235));
      g.fillRoundRect(9, 9, Math.min(w - 18, 225), 46, 10, 10);
      g.setColor(INK);
      g.setFont(getFont().deriveFont(Font.BOLD, 14f));
      g.drawString(
          mode == Projection.SPACE ? "Каркасная модель · 3D" : mode.title + " · ортографическая",
          17, 27);
      g.setFont(getFont().deriveFont(11f));
      g.drawString(mode == Projection.SPACE ? "22 вершины / 33 ребра"
          : "Шаг сетки: " + String.format(Locale.ROOT, "%.4g", step), 17, 43);
      g.setColor(new Color(255, 255, 255, 240));
      g.fillRect(1, h - 25, w - 2, 24);
      g.setColor(new Color(80, 98, 120));
      g.drawString(
          mode == Projection.SPACE ? "ЛКМ: поворот вида  •  ПКМ: панорама  •  колесо: масштаб вида"
              : "Перетаскивание / колесо", 10, h - 9);
      g.dispose();
    }
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      } catch (Exception ignored) {
      }
      new Main().frame.setVisible(true);
    });
  }
}
