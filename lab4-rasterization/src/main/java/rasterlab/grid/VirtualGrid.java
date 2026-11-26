package rasterlab.grid;

import rasterlab.engine.IRasterTarget;
import java.util.Arrays;

public class VirtualGrid implements IRasterTarget {
    private final int width;
    private final int height;
    private final int originX;
    private final int originY;
    private final double[][] pixels;

    public VirtualGrid(int width, int height) {
        this.width = width;
        this.height = height;
        this.originX = width / 2;
        this.originY = height / 2;
        this.pixels = new double[width][height];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getOriginX() {
        return originX;
    }

    public int getOriginY() {
        return originY;
    }

    public double getIntensity(int gx, int gy) {
        if (gx < 0 || gx >= width || gy < 0 || gy >= height) {
            return 0.0;
        }
        return pixels[gx][gy];
    }

    public long countActivePixels() {
        long count = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (pixels[x][y] > 0.0) {
                    count++;
                }
            }
        }
        return count;
    }

    public void clear() {
        for (int x = 0; x < width; x++) {
            Arrays.fill(pixels[x], 0.0);
        }
    }

    @Override
    public void setPixel(int x, int y, double intensity) {
        int gx = x + originX;
        int gy = originY - y;
        if (gx >= 0 && gx < width && gy >= 0 && gy < height) {
            double clamped = Math.max(0.0, Math.min(1.0, intensity));
            if (clamped > pixels[gx][gy]) {
                pixels[gx][gy] = clamped;
            }
        }
    }
}
