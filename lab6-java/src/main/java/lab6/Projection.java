package lab6;

public enum Projection {
    SPACE("3D"), XY("Oxy"), XZ("Oxz"), YZ("Oyz");
    public final String title;
    Projection(String title) { this.title = title; }
    public double[] project(double[] p, double yaw, double pitch) {
        double x=p[0], y=p[1], z=p[2];
        return switch (this) {
            case XY -> new double[]{x,y};
            case XZ -> new double[]{x,z};
            case YZ -> new double[]{y,z};
            case SPACE -> {
                double u = Math.cos(yaw)*x + Math.sin(yaw)*z;
                double depth = -Math.sin(yaw)*x + Math.cos(yaw)*z;
                yield new double[]{u, Math.cos(pitch)*y - Math.sin(pitch)*depth};
            }
        };
    }
}
