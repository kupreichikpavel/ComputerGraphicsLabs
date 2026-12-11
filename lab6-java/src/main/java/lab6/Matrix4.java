package lab6;

public final class Matrix4 {
    private final double[][] m;

    private Matrix4(double[][] m) { this.m = m; }

    public static Matrix4 identity() {
        return new Matrix4(new double[][] {{1,0,0,0},{0,1,0,0},{0,0,1,0},{0,0,0,1}});
    }

    public static Matrix4 translation(double x, double y, double z) {
        return new Matrix4(new double[][] {{1,0,0,x},{0,1,0,y},{0,0,1,z},{0,0,0,1}});
    }

    public static Matrix4 scale(double x, double y, double z) {
        return new Matrix4(new double[][] {{x,0,0,0},{0,y,0,0},{0,0,z,0},{0,0,0,1}});
    }

    public static Matrix4 rotation(double x, double y, double z, double degrees) {
        double n = Math.hypot(Math.hypot(x,y),z);
        if (n < 1e-12 || !Double.isFinite(n)) throw new IllegalArgumentException("Направление оси не должно быть нулевым");
        x /= n; y /= n; z /= n;
        double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a), t = 1-c;
        return new Matrix4(new double[][] {
            {c+x*x*t, x*y*t-z*s, x*z*t+y*s, 0},
            {y*x*t+z*s, c+y*y*t, y*z*t-x*s, 0},
            {z*x*t-y*s, z*y*t+x*s, c+z*z*t, 0},
            {0,0,0,1}
        });
    }

    public static Matrix4 rotationAroundLine(double x, double y, double z, double px, double py, double pz, double degrees) {
        return translation(px,py,pz).multiply(rotation(x,y,z,degrees)).multiply(translation(-px,-py,-pz));
    }

    public Matrix4 multiply(Matrix4 b) {
        double[][] r = new double[4][4];
        for (int i=0;i<4;i++) for (int j=0;j<4;j++) {
            for (int k=0;k<4;k++) r[i][j] += m[i][k]*b.m[k][j];
            if (!Double.isFinite(r[i][j])) throw new IllegalArgumentException("Слишком большие значения матрицы");
        }
        return new Matrix4(r);
    }

    public double[] transform(double[] p) {
        double[] r = new double[3];
        for (int i=0;i<3;i++) r[i] = m[i][0]*p[0]+m[i][1]*p[1]+m[i][2]*p[2]+m[i][3];
        return r;
    }

    public double get(int row, int col) { return m[row][col]; }
}
