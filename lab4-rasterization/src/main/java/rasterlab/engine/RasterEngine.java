package rasterlab.engine;

import java.util.ArrayList;
import java.util.List;

public final class RasterEngine {

    private RasterEngine() {
    }

    public static void stepLine(int x0, int y0, int x1, int y1, IRasterTarget target) {
        stepLineCore(x0, y0, x1, y1, target, null);
    }

    public static StepLog stepLineWithLog(int x0, int y0, int x1, int y1, IRasterTarget target) {
        return stepLineCore(x0, y0, x1, y1, target, new ArrayList<>());
    }

    private static StepLog stepLineCore(int x0, int y0, int x1, int y1, IRasterTarget target, List<String> log) {
        int dx = x1 - x0;
        int dy = y1 - y0;

        if (dx == 0 && dy == 0) {
            target.setPixel(x0, y0, 1.0);
            if (log != null) log.add(String.format("Точка (%d, %d)", x0, y0));
            return log == null ? null : new StepLog("Пошаговый алгоритм", log);
        }

        if (Math.abs(dx) >= Math.abs(dy)) {
            int startX = Math.min(x0, x1);
            int endX = Math.max(x0, x1);
            double k = (double) dy / dx;
            double b = y0 - k * x0;
            if (log != null) log.add(String.format("|dx| >= |dy|: k = %.4f, b = %.4f, x in [%d..%d]", k, b, startX, endX));
            for (int x = startX; x <= endX; x++) {
                double yExact = k * x + b;
                int y = (int) Math.round(yExact);
                target.setPixel(x, y, 1.0);
                if (log != null && log.size() < 30) {
                    if (log != null) log.add(String.format("x=%d -> y=%.3f -> (%d, %d)", x, yExact, x, y));
                }
            }
        } else {
            int startY = Math.min(y0, y1);
            int endY = Math.max(y0, y1);
            double invK = (double) dx / dy;
            double bInv = x0 - invK * y0;
            if (log != null) log.add(String.format("|dy| > |dx|: dx/dy = %.4f, b' = %.4f, y in [%d..%d]", invK, bInv, startY, endY));
            for (int y = startY; y <= endY; y++) {
                double xExact = invK * y + bInv;
                int x = (int) Math.round(xExact);
                target.setPixel(x, y, 1.0);
                if (log != null && log.size() < 30) {
                    if (log != null) log.add(String.format("y=%d -> x=%.3f -> (%d, %d)", y, xExact, x, y));
                }
            }
        }
        return log == null ? null : new StepLog("Пошаговый алгоритм", log);
    }

    public static void ddaLine(int x0, int y0, int x1, int y1, IRasterTarget target) {
        ddaLineCore(x0, y0, x1, y1, target, null);
    }

    public static StepLog ddaLineWithLog(int x0, int y0, int x1, int y1, IRasterTarget target) {
        return ddaLineCore(x0, y0, x1, y1, target, new ArrayList<>());
    }

    private static StepLog ddaLineCore(int x0, int y0, int x1, int y1, IRasterTarget target, List<String> log) {
        int dx = x1 - x0;
        int dy = y1 - y0;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));

        if (steps == 0) {
            target.setPixel(x0, y0, 1.0);
            if (log != null) log.add(String.format("steps=0 -> (%d, %d)", x0, y0));
            return log == null ? null : new StepLog("Алгоритм ЦДА (DDA)", log);
        }

        double xInc = (double) dx / steps;
        double yInc = (double) dy / steps;
        double x = x0;
        double y = y0;

        if (log != null) log.add(String.format("steps=%d, xInc=%.4f, yInc=%.4f", steps, xInc, yInc));
        for (int i = 0; i <= steps; i++) {
            int px = (int) Math.round(x);
            int py = (int) Math.round(y);
            target.setPixel(px, py, 1.0);
            if (log != null && log.size() < 30) {
                if (log != null) log.add(String.format("i=%d: (%.3f, %.3f) -> (%d, %d)", i, x, y, px, py));
            }
            x += xInc;
            y += yInc;
        }
        return log == null ? null : new StepLog("Алгоритм ЦДА (DDA)", log);
    }

    public static void bresenhamLine(int x0, int y0, int x1, int y1, IRasterTarget target) {
        bresenhamLineCore(x0, y0, x1, y1, target, null);
    }

    public static StepLog bresenhamLineWithLog(int x0, int y0, int x1, int y1, IRasterTarget target) {
        return bresenhamLineCore(x0, y0, x1, y1, target, new ArrayList<>());
    }

    private static StepLog bresenhamLineCore(int x0, int y0, int x1, int y1, IRasterTarget target, List<String> log) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;

        int x = x0;
        int y = y0;
        boolean steep = dy > dx;

        if (!steep) {
            int err = 2 * dy - dx;
            if (log != null) log.add(String.format("|dx|>=|dy|: dx=%d, dy=%d, sx=%d, sy=%d, err0=%d", dx, dy, sx, sy, err));
            while (true) {
                target.setPixel(x, y, 1.0);
                if (log != null && log.size() < 30) {
                    if (log != null) log.add(String.format("(%d, %d), err=%d", x, y, err));
                }
                if (x == x1) {
                    break;
                }
                if (err >= 0) {
                    y += sy;
                    err -= 2 * dx;
                }
                err += 2 * dy;
                x += sx;
            }
        } else {
            int err = 2 * dx - dy;
            if (log != null) log.add(String.format("|dy|>|dx|: dx=%d, dy=%d, sx=%d, sy=%d, err0=%d", dx, dy, sx, sy, err));
            while (true) {
                target.setPixel(x, y, 1.0);
                if (log != null && log.size() < 30) {
                    if (log != null) log.add(String.format("(%d, %d), err=%d", x, y, err));
                }
                if (y == y1) {
                    break;
                }
                if (err >= 0) {
                    x += sx;
                    err -= 2 * dy;
                }
                err += 2 * dx;
                y += sy;
            }
        }
        return log == null ? null : new StepLog("Брезенхем (отрезок)", log);
    }

    public static void bresenhamCircle(int cx, int cy, int r, IRasterTarget target) {
        bresenhamCircleCore(cx, cy, r, target, null);
    }

    public static StepLog bresenhamCircleWithLog(int cx, int cy, int r, IRasterTarget target) {
        return bresenhamCircleCore(cx, cy, r, target, new ArrayList<>());
    }

    private static StepLog bresenhamCircleCore(int cx, int cy, int r, IRasterTarget target, List<String> log) {
        if (r < 0) {
            return log == null ? null : new StepLog("Брезенхем (окружность)", log);
        }

        int x = 0;
        int y = r;
        int d = 3 - 2 * r;
        if (log != null) log.add(String.format("Центр=(%d, %d), R=%d, d0=%d", cx, cy, r, d));

        while (x <= y) {
            plotCircleOctants(cx, cy, x, y, target);
            if (log != null && log.size() < 30) {
                if (log != null) log.add(String.format("x=%d, y=%d, d=%d", x, y, d));
            }
            if (d < 0) {
                d = d + 4 * x + 6;
            } else {
                d = d + 4 * (x - y) + 10;
                y--;
            }
            x++;
        }
        return log == null ? null : new StepLog("Брезенхем (окружность)", log);
    }

    private static void plotCircleOctants(int cx, int cy, int x, int y, IRasterTarget target) {
        target.setPixel(cx + x, cy + y, 1.0);
        target.setPixel(cx - x, cy + y, 1.0);
        target.setPixel(cx + x, cy - y, 1.0);
        target.setPixel(cx - x, cy - y, 1.0);
        target.setPixel(cx + y, cy + x, 1.0);
        target.setPixel(cx - y, cy + x, 1.0);
        target.setPixel(cx + y, cy - x, 1.0);
        target.setPixel(cx - y, cy - x, 1.0);
    }

    public static void wuLine(int x0, int y0, int x1, int y1, IRasterTarget target) {
        wuLineCore(x0, y0, x1, y1, target, null);
    }

    public static StepLog wuLineWithLog(int x0, int y0, int x1, int y1, IRasterTarget target) {
        return wuLineCore(x0, y0, x1, y1, target, new ArrayList<>());
    }

    private static StepLog wuLineCore(int x0, int y0, int x1, int y1, IRasterTarget target, List<String> log) {
        if (x0 == x1 && y0 == y1) {
            target.setPixel(x0, y0, 1);
            if (log != null) log.add("Одна точка");
            return log == null ? null : new StepLog("Алгоритм Ву", log);
        }
        boolean steep = Math.abs(y1 - y0) > Math.abs(x1 - x0);

        double ax0 = x0;
        double ay0 = y0;
        double ax1 = x1;
        double ay1 = y1;

        if (steep) {
            double tmp = ax0;
            ax0 = ay0;
            ay0 = tmp;
            tmp = ax1;
            ax1 = ay1;
            ay1 = tmp;
        }
        if (ax0 > ax1) {
            double tmp = ax0;
            ax0 = ax1;
            ax1 = tmp;
            tmp = ay0;
            ay0 = ay1;
            ay1 = tmp;
        }

        double dx = ax1 - ax0;
        double dy = ay1 - ay0;
        double gradient = (dx == 0.0) ? 1.0 : dy / dx;

        int xend = (int) Math.round(ax0);
        double yend = ay0 + gradient * (xend - ax0);
        double xgap = rfpart(ax0 + 0.5);
        int xpxl1 = xend;
        int ypxl1 = ipart(yend);

        if (steep) {
            target.setPixel(ypxl1, xpxl1, rfpart(yend) * xgap);
            target.setPixel(ypxl1 + 1, xpxl1, fpart(yend) * xgap);
        } else {
            target.setPixel(xpxl1, ypxl1, rfpart(yend) * xgap);
            target.setPixel(xpxl1, ypxl1 + 1, fpart(yend) * xgap);
        }

        double intery = yend + gradient;

        xend = (int) Math.round(ax1);
        yend = ay1 + gradient * (xend - ax1);
        xgap = fpart(ax1 + 0.5);
        int xpxl2 = xend;
        int ypxl2 = ipart(yend);

        if (log != null) log.add(String.format("steep=%b, grad=%.4f, xpxl=[%d..%d]", steep, gradient, xpxl1, xpxl2));

        for (int x = xpxl1 + 1; x < xpxl2; x++) {
            int yFloor = ipart(intery);
            double frac = fpart(intery);
            double invFrac = rfpart(intery);
            if (steep) {
                target.setPixel(yFloor, x, invFrac);
                target.setPixel(yFloor + 1, x, frac);
            } else {
                target.setPixel(x, yFloor, invFrac);
                target.setPixel(x, yFloor + 1, frac);
            }
            if (log != null && log.size() < 30) {
                if (log != null) log.add(String.format("x=%d, intery=%.3f -> a0=%.2f, a1=%.2f", x, intery, invFrac, frac));
            }
            intery += gradient;
        }

        if (steep) {
            target.setPixel(ypxl2, xpxl2, rfpart(yend) * xgap);
            target.setPixel(ypxl2 + 1, xpxl2, fpart(yend) * xgap);
        } else {
            target.setPixel(xpxl2, ypxl2, rfpart(yend) * xgap);
            target.setPixel(xpxl2, ypxl2 + 1, fpart(yend) * xgap);
        }
        return log == null ? null : new StepLog("Алгоритм Ву (сглаживание)", log);
    }

    private static int ipart(double x) {
        return (int) Math.floor(x);
    }

    private static double fpart(double x) {
        return x - Math.floor(x);
    }

    private static double rfpart(double x) {
        return 1.0 - fpart(x);
    }

    public static void castlePittewayConic(int x0, int y0, int x1, int y1, int x2, int y2, IRasterTarget target) {
        castlePittewayConicCore(x0, y0, x1, y1, x2, y2, target, null);
    }

    public static StepLog castlePittewayConicWithLog(int x0, int y0, int x1, int y1, int x2, int y2, IRasterTarget target) {
        return castlePittewayConicCore(x0, y0, x1, y1, x2, y2, target, new ArrayList<>());
    }

    private static StepLog castlePittewayConicCore(int x0, int y0, int x1, int y1, int x2, int y2, IRasterTarget target, List<String> log) {
        int steps = Math.max(Math.abs(x2 - x0), Math.abs(y2 - y0)) * 2;
        steps = Math.max(steps, 16);

        long ax = (long) x0 - 2L * x1 + x2;
        long bx = 2L * (x1 - x0) * steps;
        long cx = (long) x0 * steps * steps;

        long ay = (long) y0 - 2L * y1 + y2;
        long by = 2L * (y1 - y0) * steps;
        long cy = (long) y0 * steps * steps;

        long denom = (long) steps * steps;
        long halfDenom = denom / 2;

        long curX = cx;
        long dx1 = ax + bx;
        long dx2 = 2L * ax;

        long curY = cy;
        long dy1 = ay + by;
        long dy2 = 2L * ay;

        if (log != null) log.add(String.format("steps=%d, ax=%d, ay=%d", steps, ax, ay));

        int prevX = Integer.MIN_VALUE;
        int prevY = Integer.MIN_VALUE;

        for (int i = 0; i <= steps; i++) {
            int px = (int) ((curX + (curX >= 0 ? halfDenom : -halfDenom)) / denom);
            int py = (int) ((curY + (curY >= 0 ? halfDenom : -halfDenom)) / denom);

            if (px != prevX || py != prevY) {
                if (prevX != Integer.MIN_VALUE) {
                    bresenhamLine(prevX, prevY, px, py, target);
                } else {
                    target.setPixel(px, py, 1.0);
                }
                if (log != null && log.size() < 30) {
                    if (log != null) log.add(String.format("i=%d: curX=%d, curY=%d -> (%d, %d)", i, curX, curY, px, py));
                }
                prevX = px;
                prevY = py;
            }

            curX += dx1;
            dx1 += dx2;
            curY += dy1;
            dy1 += dy2;
        }
        return log == null ? null : new StepLog("Квадратичная кривая Безье (конечные разности)", log);
    }
}
