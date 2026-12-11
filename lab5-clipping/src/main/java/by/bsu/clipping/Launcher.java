package by.bsu.clipping;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;

import static by.bsu.clipping.Geometry.*;

public class Launcher {

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new Launcher().open());
  }

  private List<S> lines = new ArrayList<>(
      List.of(new S(-28, -20, 28, 20), new S(-30, 12, 25, 12), new S(-20, 25, 20, 25),
          new S(-15, -15, -15, 15), new S(15, 15, 15, 15), new S(-25, 10, 20, -25)));
  private R window = new R(-15, -15, 15, 15);
  private List<List<P>> subject = List.of(
      List.of(new P(-28, -22), new P(28, -22), new P(28, 22), new P(7, 22), new P(7, -17),
          new P(-7, -17), new P(-7, 22), new P(-28, 22)),
      List.of(new P(-13, -5), new P(-9, -5), new P(-9, 5), new P(-13, 5)));
  private QuadTree tree = new QuadTree(lines, 6);
  private final JComboBox<String> algorithm = new JComboBox<>(
      new String[]{"Сазерленд — Коэн", "Лианг — Барски", "Сайрус — Бек", "Многоугольники (Area)"});
  private final JCheckBox index = new JCheckBox("Quadtree", true);
  private final JLabel status = new JLabel(" ");
  private final Canvas canvas = new Canvas();
  private final JTextField bounds = new JTextField("-15 -15 15 15");
  private final JTextArea results = new JTextArea();
  private final Plot plot = new Plot();
  private final JButton stress = new JButton("500 000 отрезков");
  private List<P> normalizedCutter = List.of(
      new P(0.15, 0),
      new P(0.85, 0),
      new P(1, 0.6),
      new P(0.5, 1),
      new P(0, 0.6));

  private List<P> cutter() {
    return normalizedCutter.stream().map(p -> new P(window.l() + p.x() * (window.r() - window.l()),
        window.b() + p.y() * (window.t() - window.b()))).toList();
  }

  private void open() {
    JFrame f = new JFrame("Лабораторная 5 — Вариант 10");
    f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    f.setSize(1180, 800);
    f.setLocationRelativeTo(null);
    JTabbedPane tabs = new JTabbedPane();
    JPanel main = new JPanel(new BorderLayout(8, 8));
    main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    JPanel controls = new JPanel();
    controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
    controls.setPreferredSize(new Dimension(245, 600));
    controls.add(new JLabel("Алгоритм"));
    controls.add(algorithm);
    controls.add(Box.createVerticalStrut(12));
    controls.add(new JLabel("Окно: xmin ymin xmax ymax"));
    controls.add(bounds);
    bounds.setMaximumSize(new Dimension(400, 30));
    button(controls, "Применить окно", () -> guard(() -> {
      try (Scanner sc = new Scanner(bounds.getText()).useLocale(Locale.US)) {
        window = new R(sc.nextDouble(), sc.nextDouble(), sc.nextDouble(), sc.nextDouble());
        canvas.repaint();
      }
    }));
    button(controls, "Выпуклый отсекатель", () -> guard(() -> {
      String v = JOptionPane.showInputDialog(f, "Вершины в порядке обхода: x y ...",
          "-15 -15 15 -15 18 5 0 18 -18 5");
      if (v == null) {
        return;
      }
      List<P> ring = new ArrayList<>();
      try (Scanner sc = new Scanner(v).useLocale(Locale.US)) {
        while (sc.hasNext()) {
          ring.add(new P(sc.nextDouble(), sc.nextDouble()));
        }
      }
      validateConvex(ring);
      double l = ring.stream().mapToDouble(P::x).min().orElseThrow(), r = ring.stream()
          .mapToDouble(P::x).max().orElseThrow(), b = ring.stream().mapToDouble(P::y).min()
          .orElseThrow(), t = ring.stream().mapToDouble(P::y).max().orElseThrow();
      normalizedCutter = ring.stream().map(p -> new P((p.x() - l) / (r - l), (p.y() - b) / (t - b)))
          .toList();
      window = new R(l, b, r, t);
      sync();
      algorithm.setSelectedIndex(2);
      canvas.repaint();
    }));
    button(controls, "Загрузить отрезки", () -> load(f));
    button(controls, "Добавить отрезок", () -> guard(() -> {
      String v = JOptionPane.showInputDialog(f, "x1 y1 x2 y2", "-20 0 20 0");
      if (v == null) {
        return;
      }
      try (Scanner sc = new Scanner(v).useLocale(Locale.US)) {
        List<S> copy = new ArrayList<>(lines);
        copy.add(new S(sc.nextDouble(), sc.nextDouble(), sc.nextDouble(), sc.nextDouble()));
        setLines(copy);
      }
    }));
    button(controls, "Ввести контуры", () -> guard(() -> {
      String v = JOptionPane.showInputDialog(f, "Контуры: x y x y ... ; следующий контур",
          "-20 -20 20 -20 20 20 -20 20; -5 -5 5 -5 5 5 -5 5");
      if (v == null) {
        return;
      }
      List<List<P>> rings = new ArrayList<>();
      for (String r : v.split(";")) {
        List<P> ring = new ArrayList<>();
        try (Scanner sc = new Scanner(r).useLocale(Locale.US)) {
          while (sc.hasNext()) {
            ring.add(new P(sc.nextDouble(), sc.nextDouble()));
          }
        }
        if (ring.size() < 3) {
          throw new IllegalArgumentException("Минимум 3 вершины");
        }
        rings.add(ring);
      }
      subject = rings;
      algorithm.setSelectedIndex(3);
      canvas.repaint();
    }));
    button(controls, "Сравнить операции", () -> compare(f));
    controls.add(stress);
    stress.addActionListener(e -> {
      stress.setEnabled(false);
      new SwingWorker<List<S>, Void>() {
        protected List<S> doInBackground() {
          return Benchmark.generate(500000, 500);
        }

        protected void done() {
          try {
            setLines(get());
          } catch (Exception ex) {
            guard(() -> {
              throw new RuntimeException(ex);
            });
          } finally {
            stress.setEnabled(true);
          }
        }
      }.execute();
    });
    controls.add(index);
    controls.add(new JLabel("Синие — исходные"));
    controls.add(new JLabel("Зелёные — видимые"));
    controls.add(new JLabel("Красное — окно"));
    controls.add(new JLabel("ЛКМ: двигать окно"));
    controls.add(new JLabel("ПКМ: двигать конец отрезка"));
    controls.add(new JLabel("Shift+колесо: размер окна"));
    controls.add(new JLabel("Колесо: масштаб"));
    controls.add(Box.createVerticalGlue());
    algorithm.addActionListener(e -> canvas.repaint());
    index.addActionListener(e -> canvas.repaint());
    main.add(controls, BorderLayout.WEST);
    main.add(canvas);
    main.add(status, BorderLayout.SOUTH);
    tabs.add("Отсечение", main);
    JPanel bench = new JPanel(new BorderLayout());
    JButton run = new JButton("Запустить бенчмарк");
    run.addActionListener(e -> {
      run.setEnabled(false);
      results.setText("Выполняется…");
      new SwingWorker<String, Void>() {
        protected String doInBackground() {
          return Benchmark.run();
        }

        protected void done() {
          try {
            String v = get();
            results.setText(v);
            plot.data = v;
            plot.repaint();
          } catch (Exception ex) {
            results.setText(ex.toString());
          } finally {
            run.setEnabled(true);
          }
        }
      }.execute();
    });
    results.setEditable(false);
    JButton save = new JButton("Сохранить CSV");
    save.addActionListener(e -> guard(() -> {
      JFileChooser ch = new JFileChooser();
      if (ch.showSaveDialog(f) == JFileChooser.APPROVE_OPTION) {
        Files.writeString(ch.getSelectedFile().toPath(), results.getText());
      }
    }));
    JPanel top = new JPanel();
    top.add(run);
    top.add(save);
    bench.add(top, BorderLayout.NORTH);
    bench.add(plot);
    results.setRows(8);
    bench.add(new JScrollPane(results), BorderLayout.SOUTH);
    tabs.add("Производительность", bench);
    f.add(tabs);
    f.setVisible(true);
  }

  interface Action {

    void run() throws Exception;
  }

  private void guard(Action a) {
    try {
      a.run();
    } catch (Exception ex) {
      JOptionPane.showMessageDialog(canvas, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void button(JPanel p, String title, Runnable r) {
    JButton b = new JButton(title);
    b.addActionListener(e -> r.run());
    p.add(b);
  }

  private void setLines(List<S> v) {
    lines = v;
    tree = new QuadTree(v, 6);
    canvas.repaint();
  }

  private void load(JFrame f) {
    JFileChooser ch = new JFileChooser();
    if (ch.showOpenDialog(f) != JFileChooser.APPROVE_OPTION) {
      return;
    }
    guard(() -> {
      try (Scanner sc = new Scanner(ch.getSelectedFile()).useLocale(Locale.US)) {
        int n = sc.nextInt();
        if (n < 0 || n > 1000000) {
          throw new IllegalArgumentException("Число отрезков 0..1000000");
        }
        List<S> v = new ArrayList<>();
        for (int i = 0; i < n; i++) {
          v.add(new S(sc.nextDouble(), sc.nextDouble(), sc.nextDouble(), sc.nextDouble()));
        }
        R w = new R(sc.nextDouble(), sc.nextDouble(), sc.nextDouble(), sc.nextDouble());
        window = w;
        sync();
        setLines(v);
      }
    });
  }

  private void sync() {
    bounds.setText(
        String.format(Locale.US, "%.3f %.3f %.3f %.3f", window.l(), window.b(), window.r(),
            window.t()));
  }

  private void compare(JFrame f) {
    Stats a = new Stats(), b = new Stats();
    for (S v : lines) {
      if (cohen(v, window, a) != null) {
        a.accepted++;
      }
      if (liang(v, window, b) != null) {
        b.accepted++;
      }
    }
    JOptionPane.showMessageDialog(f,
        "Сазерленд — Коэн: умножения " + a.mul + ", деления " + a.div + ", видимых " + a.accepted
            + "\nЛианг — Барски: умножения " + b.mul + ", деления " + b.div + ", видимых "
            + b.accepted);
  }

  private class Canvas extends JPanel {

    double scale = 11;
    Point last;
    int drag = -1;
    boolean endpoint;

    Canvas() {
      setBackground(Color.WHITE);
      MouseAdapter m = new MouseAdapter() {
        public void mousePressed(MouseEvent e) {
          last = e.getPoint();
          drag = -1;
          if (SwingUtilities.isRightMouseButton(e) && lines.size() < 10000) {
            double best = 15;
            for (int i = 0; i < lines.size(); i++) {
              S s = lines.get(i);
              for (boolean end : new boolean[]{false, true}) {
                P p = end ? s.b() : s.a();
                double d = Point.distance(px(p.x()), py(p.y()), e.getX(), e.getY());
                if (d < best) {
                  best = d;
                  drag = i;
                  endpoint = end;
                }
              }
            }
          }
        }

        public void mouseDragged(MouseEvent e) {
          if (last == null) {
            return;
          }
          double dx = (e.getX() - last.x) / scale, dy = -(e.getY() - last.y) / scale;
          if (drag >= 0) {
            S s = lines.get(drag);
            P p = endpoint ? s.b() : s.a();
            P q = new P(p.x() + dx, p.y() + dy);
            lines.set(drag, endpoint ? new S(s.a(), q) : new S(q, s.b()));
            tree = new QuadTree(lines, 6);
          } else if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
            window = new R(window.l() + dx, window.b() + dy, window.r() + dx, window.t() + dy);
            sync();
          }
          last = e.getPoint();
          repaint();
        }

        public void mouseWheelMoved(MouseWheelEvent e) {
          double factor = Math.pow(1.12, -e.getPreciseWheelRotation());
          if (e.isShiftDown()) {
            double x = (window.l() + window.r()) / 2, y =
                (window.b() + window.t()) / 2, h = Math.max(.01,
                Math.min(1e5, (window.r() - window.l()) / 2 * factor)), v = Math.max(.01,
                Math.min(1e5, (window.t() - window.b()) / 2 * factor));
            window = new R(x - h, y - v, x + h, y + v);
            sync();
          } else {
            scale = Math.max(.1, Math.min(150, scale * factor));
          }
          repaint();
        }
      };
      addMouseListener(m);
      addMouseMotionListener(m);
      addMouseWheelListener(m);
    }

    double px(double x) {
      return getWidth() / 2.0 + x * scale;
    }

    double py(double y) {
      return getHeight() / 2.0 - y * scale;
    }

    void draw(Graphics2D g, S s) {
      if (Math.hypot(s.a().x() - s.b().x(), s.a().y() - s.b().y()) <= EPS) {
        g.fill(new Ellipse2D.Double(px(s.a().x()) - 3, py(s.a().y()) - 3, 6, 6));
      } else {
        g.draw(new Line2D.Double(px(s.a().x()), py(s.a().y()), px(s.b().x()), py(s.b().y())));
      }
    }

    protected void paintComponent(Graphics raw) {
      super.paintComponent(raw);
      long time = System.nanoTime();
      Graphics2D g = (Graphics2D) raw.create();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      double step = Math.pow(10, Math.ceil(Math.log10(35 / scale)));
      g.setColor(new Color(225, 230, 238));
      for (double x = 0; x < getWidth() / 2.0 / scale; x += step) {
        for (double v : new double[]{x, -x}) {
          g.draw(new Line2D.Double(px(v), 0, px(v), getHeight()));
          g.drawString(String.format(Locale.US, "%.1f", v), (float) px(v) + 2, (float) py(0) + 15);
        }
      }
      for (double y = step; y < getHeight() / 2.0 / scale; y += step) {
        for (double v : new double[]{y, -y}) {
          g.draw(new Line2D.Double(0, py(v), getWidth(), py(v)));
          g.drawString(String.format(Locale.US, "%.1f", v), (float) px(0) + 4, (float) py(v) - 3);
        }
      }
      g.setColor(Color.GRAY);
      g.draw(new Line2D.Double(0, py(0), getWidth(), py(0)));
      g.draw(new Line2D.Double(px(0), 0, px(0), getHeight()));
      g.drawString("X", getWidth() - 15, (float) py(0) - 5);
      g.drawString("Y", (float) px(0) + 5, 15);
      g.setColor(new Color(200, 45, 45));
      g.setStroke(new BasicStroke(2));
      int mode = algorithm.getSelectedIndex();
      if (mode >= 2) {
        AffineTransform ct = new AffineTransform(scale, 0, 0, -scale, px(0), py(0));
        g.draw(ct.createTransformedShape(polygon(List.of(cutter()))));
      } else {
        g.draw(new Rectangle2D.Double(px(window.l()), py(window.t()),
            (window.r() - window.l()) * scale, (window.t() - window.b()) * scale));
      }
      Stats stats = new Stats();
      long visited = 0;
      if (mode == 3) {
        AffineTransform transform = new AffineTransform(scale, 0, 0, -scale, px(0), py(0));
        g.setColor(new Color(75, 115, 180));
        g.draw(transform.createTransformedShape(polygon(subject)));
        Area a = clipPolygon(subject, List.of(cutter()));
        Shape shape = transform.createTransformedShape(a);
        g.setColor(new Color(40, 160, 95, 85));
        g.fill(shape);
        g.setColor(new Color(20, 130, 70));
        g.draw(shape);
      } else {
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(90, 130, 190, 100));
        int stride = Math.max(1, lines.size() / 3000);
        for (int i = 0; i < lines.size(); i += stride) {
          draw(g, lines.get(i));
        }
        g.setColor(new Color(15, 145, 80));
        g.setStroke(new BasicStroke(2));
        java.util.function.Consumer<S> clip = s -> {
          if (reject(s, window)) {
            stats.rejected++;
            return;
          }
          S v = switch (mode) {
            case 0 -> cohen(s, window, stats);
            case 1 -> liang(s, window, stats);
            default -> cyrus(s, cutter(), stats);
          };
          if (v != null) {
            stats.accepted++;
            draw(g, v);
          }
        };
        if (index.isSelected()) {
          visited = tree.query(window, clip);
        } else {
          visited = lines.size();
          lines.forEach(clip);
        }
      }
      g.dispose();
      status.setText(String.format(Locale.US,
          "Всего: %,d | Проверено: %,d | Видимых: %,d | ×: %,d  ÷: %,d | Кадр: %.2f мс%s",
          lines.size(), visited, stats.accepted, stats.mul, stats.div,
          (System.nanoTime() - time) / 1e6, lines.size() > 3000 ? " | Исходные: выборка" : ""));
    }
  }

  private class Plot extends JPanel {

    String data = "";

    protected void paintComponent(Graphics raw) {
      super.paintComponent(raw);
      Graphics2D g = (Graphics2D) raw.create();
      int x = 65, y = 45, w = getWidth() - 100, h = getHeight() - 100;
      if (w < 10 || h < 10) {
        g.dispose();
        return;
      }
      g.drawString("Медианное время запроса (мс) / глубина дерева", x, 20);
      g.drawLine(x, y, x, y + h);
      g.drawLine(x, y + h, x + w, y + h);
      if (!data.isBlank()) {
        Map<Integer, List<double[]>> groups = new LinkedHashMap<>();
        double max = .001;
        for (String line : data.split("\n")) {
          try {
            String[] a = line.split(",");
            int density = Integer.parseInt(a[0]);
            double d = Double.parseDouble(a[1]), v = Double.parseDouble(a[3]);
            groups.computeIfAbsent(density, k -> new ArrayList<>()).add(new double[]{d, v});
            max = Math.max(max, v);
          } catch (Exception ignored) {
          }
        }
        Color[] colors = {new Color(30, 100, 200), new Color(200, 80, 40), new Color(20, 150, 90)};
        for (int i = 0; i <= 4; i++) {
          int yy = y + h - i * h / 4;
          g.setColor(Color.GRAY);
          g.drawString(String.format(Locale.US, "%.2f", max * i / 4), 5, yy);
        }
        for (int d : new int[]{0, 3, 6, 9}) {
          g.drawString("" + d, x + d * w / 9, y + h + 20);
        }
        int k = 0;
        for (var entry : groups.entrySet()) {
          g.setColor(colors[k % 3]);
          g.drawString("Плотность " + entry.getKey(), x + 150 * k, y - 10);
          k++;
          int lx = -1, ly = 0;
          for (double[] p : entry.getValue()) {
            int xx = x + (int) (p[0] * w / 9), yy = y + h - (int) (p[1] * h / max);
            if (lx >= 0) {
              g.drawLine(lx, ly, xx, yy);
            }
            g.fillOval(xx - 3, yy - 3, 6, 6);
            lx = xx;
            ly = yy;
          }
        }
      }
      g.dispose();
    }
  }
}
