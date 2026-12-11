package by.bsu.clipping;

import java.util.*;

import static by.bsu.clipping.Geometry.*;

public class Benchmark {

  public static List<S> generate(int n, double spread) {
    Random random = new Random(42);
    List<S> out = new ArrayList<>(n);
    for (int i = 0; i < n; i++) {
      double x = (random.nextDouble() - .5) * spread, y = (random.nextDouble() - .5) * spread;
      out.add(
          new S(x, y, x + (random.nextDouble() - .5) * 20, y + (random.nextDouble() - .5) * 20));
    }
    return out;
  }

  public static String run() {
    StringBuilder s = new StringBuilder("density,depth,build_ms,query_ms,checked,visible\n");
    for (double spread : new double[]{200, 500, 1000}) {
      List<S> lines = generate(500000, spread);
      for (int depth : new int[]{0, 3, 6, 9}) {
        long start = System.nanoTime();
        QuadTree tree = new QuadTree(lines, depth);
        double build = (System.nanoTime() - start) / 1e6;
        double[] times = new double[15];
        long checked = 0, visible = 0;
        for (int j = -5; j < 15; j++) {
          R w = new R(-15 + j, -15, 15 + j, 15);
          Stats c = new Stats();
          long t = System.nanoTime();
          long k = tree.query(w, v -> {
           if (liang(v, w, c) != null) {
            c.accepted++;
           }
          });
          double ms = (System.nanoTime() - t) / 1e6;
          if (j >= 0) {
            times[j] = ms;
            checked += k;
            visible += c.accepted;
          }
        }
        Arrays.sort(times);
        s.append(String.format(Locale.ROOT, "%.0f,%d,%.3f,%.3f,%d,%d%n",
            500000 / (spread * spread) * 10000, depth, build, times[7], checked / 15,
            visible / 15));
      }
    }
    return s.toString();
  }

  public static void main(String[] args) {
    System.out.print(run());
  }
}
