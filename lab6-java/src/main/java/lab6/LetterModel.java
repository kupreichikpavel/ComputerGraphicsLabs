package lab6;

public final class LetterModel {
    private static final double[][] OUTLINE = {
        {-1.8,-2.5}, {-0.8,-2.5}, {-0.8,-0.65}, {0.95,-2.5}, {2.25,-2.5},
        {0.10,0.12}, {2.10,2.5}, {0.85,2.5}, {-0.8,0.65}, {-0.8,2.5}, {-1.8,2.5}
    };
    public final double[][] vertices;
    public final int[][] edges;
    public LetterModel() {
        int n = OUTLINE.length;
        vertices = new double[2*n][3];
        edges = new int[3*n][2];
        for (int i=0;i<n;i++) {
            vertices[i] = new double[]{OUTLINE[i][0], OUTLINE[i][1], -0.5};
            vertices[i+n] = new double[]{OUTLINE[i][0], OUTLINE[i][1], 0.5};
            int j = (i+1)%n;
            edges[i] = new int[]{i,j};
            edges[i+n] = new int[]{i+n,j+n};
            edges[i+2*n] = new int[]{i,i+n};
        }
    }
    public double[][] transformed(Matrix4 m) {
        double[][] result = new double[vertices.length][];
        for (int i=0;i<vertices.length;i++) result[i] = m.transform(vertices[i]);
        return result;
    }
}
