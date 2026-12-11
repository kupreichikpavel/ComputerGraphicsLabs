package by.bsu.clipping;

import java.util.*;
import java.awt.geom.*;

public final class Geometry {

  public static final double EPS = 1e-7;

  public record P(double x, double y) {

    public P {
     if (!Double.isFinite(x) || !Double.isFinite(y)) {
      throw new IllegalArgumentException("Non-finite coordinate");
     }
    }
  }

  public record S(P a, P b) {

    public S(double x, double y, double u, double v) {
      this(new P(x, y), new P(u, v));
    }

    public R bounds() {
      return new R(Math.min(a.x, b.x), Math.min(a.y, b.y), Math.max(a.x, b.x), Math.max(a.y, b.y));
    }
  }

  public record R(double l, double b, double r, double t) {

    public R {
     if (!Double.isFinite(l) || !Double.isFinite(b) || !Double.isFinite(r) || !Double.isFinite(t)
         || l > r || b > t) {
      throw new IllegalArgumentException("Invalid rectangle");
     }
    }

    public boolean intersects(R q) {
      return l <= q.r + EPS && r >= q.l - EPS && b <= q.t + EPS && t >= q.b - EPS;
    }

    public boolean contains(R q) {
      return l <= q.l && r >= q.r && b <= q.b && t >= q.t;
    }

    public boolean contains(P p) {
      return mask(p, this) == 0;
    }
  }

  public static class Stats {

    public long mul, div, accepted, rejected;

    public double m(double a, double b) {
      mul++;
      return a * b;
    }

    public double d(double a, double b) {
      div++;
      return a / b;
    }
  }

  public static int mask(P p, R w) {
    return (p.x < w.l - EPS ? 1 : p.x > w.r + EPS ? 2 : 0) | (p.y < w.b - EPS ? 4
        : p.y > w.t + EPS ? 8 : 0);
  }

  public static boolean reject(S s, R w) {
    return (mask(s.a, w) & mask(s.b, w)) != 0;
  }

  public static S cohen(S s, R w, Stats c) {
    P a = s.a, b = s.b;
    for (int i = 0; i < 16; i++) {
      int x = mask(a, w), y = mask(b, w);
     if ((x | y) == 0) {
      return new S(a, b);
     }
     if ((x & y) != 0) {
      return null;
     }
      int k = x != 0 ? x : y;
      double dx = b.x - a.x, dy = b.y - a.y;
      P p;
      if ((k & 12) != 0) {
        double v = (k & 8) != 0 ? w.t : w.b;
       if (Math.abs(dy) <= EPS) {
        return null;
       }
        p = new P(a.x + c.d(c.m(dx, v - a.y), dy), v);
      } else {
        double u = (k & 2) != 0 ? w.r : w.l;
       if (Math.abs(dx) <= EPS) {
        return null;
       }
        p = new P(u, a.y + c.d(c.m(dy, u - a.x), dx));
      }
     if (x != 0) {
      a = p;
     } else {
      b = p;
     }
    }
    return null;
  }

  public static S liang(S s, R w, Stats c) {
    double dx = s.b.x - s.a.x, dy = s.b.y - s.a.y;
    double[] p = {-dx, dx, -dy, dy}, q = {s.a.x - w.l, w.r - s.a.x, s.a.y - w.b, w.t - s.a.y};
    double lo = 0, hi = 1;
    for (int i = 0; i < 4; i++) {
      if (Math.abs(p[i]) <= EPS) {
       if (q[i] < -EPS) {
        return null;
       }
        continue;
      }
      double z = c.d(q[i], p[i]);
     if (p[i] < 0) {
      lo = Math.max(lo, z);
     } else {
      hi = Math.min(hi, z);
     }
     if (lo > hi + EPS / Math.max(1, Math.max(Math.abs(dx), Math.abs(dy)))) {
      return null;
     }
    }
    return new S(s.a.x + c.m(lo, dx), s.a.y + c.m(lo, dy), s.a.x + c.m(hi, dx),
        s.a.y + c.m(hi, dy));
  }

  public static void validateConvex(List<P> poly) {
   if (poly.size() < 3) {
    throw new IllegalArgumentException("Минимум три вершины");
   }
    double sign = 0;
    for (int i = 0; i < poly.size(); i++) {
      P a = poly.get(i), b = poly.get((i + 1) % poly.size());
      double dx = b.x - a.x, dy = b.y - a.y;
     if (Math.hypot(dx, dy) <= EPS) {
      throw new IllegalArgumentException("Совпадающие вершины");
     }
      for (int j = 0; j < poly.size(); j++) {
        P p = poly.get(j);
        double cross = (dx * (p.y - a.y) - dy * (p.x - a.x)) / Math.hypot(dx, dy);
       if (Math.abs(cross) <= EPS) {
        continue;
       }
       if (sign == 0) {
        sign = Math.signum(cross);
       } else if (sign * cross < -EPS) {
        throw new IllegalArgumentException("Нужен выпуклый многоугольник в порядке обхода");
       }
      }
    }
   if (sign == 0) {
    throw new IllegalArgumentException("Вырожденный многоугольник");
   }
  }

  public static S cyrus(S s, List<P> poly, Stats c) {
    double area = 0;
    for (int i = 0; i < poly.size(); i++) {
      P a = poly.get(i), b = poly.get((i + 1) % poly.size());
      area += a.x * b.y - a.y * b.x;
    }
   if (Math.abs(area) <= EPS) {
    throw new IllegalArgumentException("Degenerate clip polygon");
   }
    double sign = Math.signum(area), lo = 0, hi = 1, dx = s.b.x - s.a.x, dy = s.b.y - s.a.y;
    for (int i = 0; i < poly.size(); i++) {
      P a = poly.get(i), b = poly.get((i + 1) % poly.size());
      double nx = sign * (a.y - b.y), ny = sign * (b.x - a.x);
      double v = c.m(nx, s.a.x - a.x) + c.m(ny, s.a.y - a.y), d = c.m(nx, dx) + c.m(ny, dy);
      if (Math.abs(d) <= EPS) {
       if (v < -EPS) {
        return null;
       }
        continue;
      }
      double z = c.d(-v, d);
     if (d > 0) {
      lo = Math.max(lo, z);
     } else {
      hi = Math.min(hi, z);
     }
     if (lo > hi + EPS) {
      return null;
     }
    }
    return new S(s.a.x + c.m(lo, dx), s.a.y + c.m(lo, dy), s.a.x + c.m(hi, dx),
        s.a.y + c.m(hi, dy));
  }

  public static Path2D polygon(List<List<P>> rings) {
    Path2D p = new Path2D.Double(Path2D.WIND_EVEN_ODD);
    for (List<P> ring : rings) {
     if (ring.size() < 3) {
      continue;
     }
      p.moveTo(ring.getFirst().x, ring.getFirst().y);
     for (P v : ring.subList(1, ring.size())) {
      p.lineTo(v.x, v.y);
     }
      p.closePath();
    }
    return p;
  }

  public static Area clipPolygon(List<List<P>> subject, List<List<P>> cutter) {
    Area a = new Area(polygon(subject));
    a.intersect(new Area(polygon(cutter)));
    return a;
  }
}
