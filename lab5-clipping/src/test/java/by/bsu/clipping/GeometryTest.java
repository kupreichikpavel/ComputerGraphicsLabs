package by.bsu.clipping;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static by.bsu.clipping.Geometry.*;

import java.util.*;

class GeometryTest {

  @Test
  void boundaryCases() {
    R w = new R(-1, -1, 1, 1);
    List<P> p = List.of(new P(-1, -1), new P(1, -1), new P(1, 1), new P(-1, 1));
    for (S s : List.of(new S(-2, 1, 2, 1), new S(1, 1, 1, 1), new S(-2, -2, 2, 2),
        new S(2, 2, 3, 3), new S(-2, 2, 2, 2))) {
      S a = cohen(s, w, new Stats()), b = liang(s, w, new Stats()), c = cyrus(s, p, new Stats());
      assertEquals(a == null, b == null);
      assertEquals(a == null, c == null);
      if (a != null) {
        assertEquals(a.a().x(), b.a().x(), EPS);
        assertEquals(a.b().y(), c.b().y(), EPS);
      }
    }
  }

  @Test
  void triangle() {
    List<P> p = List.of(new P(0, 0), new P(4, 0), new P(0, 4));
    validateConvex(p);
    S s = cyrus(new S(-1, 1, 5, 1), p, new Stats());
    assertEquals(0, s.a().x(), EPS);
    assertEquals(3, s.b().x(), EPS);
  }

  @Test
  void index() {
    var lines = Benchmark.generate(10000, 100);
    R w = new R(-10, -10, 10, 10);
    var expected = lines.stream().filter(s -> s.bounds().intersects(w)).toList();
    var actual = new ArrayList<S>();
    new QuadTree(lines, 6).query(w, actual::add);
    assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    assertEquals(expected.size(), actual.size());
  }
}
