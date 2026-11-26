package rasterlab;

import org.junit.jupiter.api.Test;
import rasterlab.engine.RasterEngine;
import rasterlab.grid.VirtualGrid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RasterEngineTest {

    @Test
    void testAllOctantsLineEndpoints() {
        int[][] targets = {
                {10, 4}, {4, 10}, {-4, 10}, {-10, 4},
                {-10, -4}, {-4, -10}, {4, -10}, {10, -4}
        };
        for (int[] t : targets) {
            VirtualGrid grid = new VirtualGrid(41, 41);
            RasterEngine.bresenhamLine(0, 0, t[0], t[1], grid);
            assertEquals(1.0, grid.getIntensity(grid.getOriginX(), grid.getOriginY()));
            assertEquals(1.0, grid.getIntensity(grid.getOriginX() + t[0], grid.getOriginY() - t[1]));
        }
    }

    @Test
    void testCircleSymmetry() {
        VirtualGrid grid = new VirtualGrid(41, 41);
        RasterEngine.bresenhamCircle(0, 0, 8, grid);
        assertEquals(1.0, grid.getIntensity(grid.getOriginX() + 8, grid.getOriginY()));
        assertEquals(1.0, grid.getIntensity(grid.getOriginX() - 8, grid.getOriginY()));
        assertEquals(1.0, grid.getIntensity(grid.getOriginX(), grid.getOriginY() + 8));
        assertEquals(1.0, grid.getIntensity(grid.getOriginX(), grid.getOriginY() - 8));
    }

    @Test
    void testWuAntiAliasingFractionalIntensity() {
        VirtualGrid grid = new VirtualGrid(41, 41);
        RasterEngine.wuLine(0, 0, 12, 5, grid);
        boolean hasPartial = false;
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                double val = grid.getIntensity(x, y);
                if (val > 0.0 && val < 1.0) {
                    hasPartial = true;
                    break;
                }
            }
        }
        assertTrue(hasPartial);
    }
}
