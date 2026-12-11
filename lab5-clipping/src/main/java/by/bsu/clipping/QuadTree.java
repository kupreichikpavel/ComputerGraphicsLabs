package by.bsu.clipping;

import java.util.*;
import java.util.function.Consumer;

import static by.bsu.clipping.Geometry.*;

public final class QuadTree {

  private final Node root;
  private final int depth;

  private record Entry(S s, R box) {

  }

  private static final class Node {

    final R box;
    final List<Entry> items = new ArrayList<>();
    Node[] children;

    Node(R box) {
      this.box = box;
    }
  }

  public QuadTree(List<S> lines, int depth) {
    this.depth = depth;
    double l = -1, b = -1, r = 1, t = 1;
    for (S s : lines) {
      R q = s.bounds();
      l = Math.min(l, q.l());
      b = Math.min(b, q.b());
      r = Math.max(r, q.r());
      t = Math.max(t, q.t());
    }
    root = new Node(new R(l, b, r, t));
    for (S s : lines) {
      insert(root, new Entry(s, s.bounds()), 0);
    }
  }

  private void insert(Node n, Entry e, int d) {
    if (d < depth) {
      double x = (n.box.l() + n.box.r()) / 2, y = (n.box.b() + n.box.t()) / 2;
      R[] boxes = {new R(n.box.l(), n.box.b(), x, y), new R(x, n.box.b(), n.box.r(), y),
          new R(n.box.l(), y, x, n.box.t()), new R(x, y, n.box.r(), n.box.t())};
      for (int i = 0; i < 4; i++) {
        if (boxes[i].contains(e.box)) {
          if (n.children == null) {
            n.children = new Node[4];
          }
          if (n.children[i] == null) {
            n.children[i] = new Node(boxes[i]);
          }
          insert(n.children[i], e, d + 1);
          return;
        }
      }
    }
    n.items.add(e);
  }

  public long query(R w, Consumer<S> out) {
    return query(root, w, out);
  }

  private long query(Node n, R w, Consumer<S> out) {
    if (!n.box.intersects(w)) {
      return 0;
    }
    long visited = n.items.size();
    for (Entry e : n.items) {
      if (e.box.intersects(w)) {
        out.accept(e.s);
      }
    }
    if (n.children != null) {
      for (Node k : n.children) {
        if (k != null) {
          visited += query(k, w, out);
        }
      }
    }
    return visited;
  }
}
