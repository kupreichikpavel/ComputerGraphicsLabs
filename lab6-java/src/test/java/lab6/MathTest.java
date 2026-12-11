package lab6;

public class MathTest {
    static int checks;
    static void same(double[] actual, double... expected) {
        if(actual.length!=expected.length) throw new AssertionError("length");
        for(int i=0;i<actual.length;i++) if(!Double.isFinite(actual[i])||Math.abs(actual[i]-expected[i])>1e-9) throw new AssertionError("expected "+expected[i]+", got "+actual[i]);
        checks++;
    }
    public static void main(String[] args) {
        double[] p={1,2,3};
        same(Matrix4.identity().transform(p),1,2,3);
        same(Matrix4.translation(4,-2,1).transform(p),5,0,4);
        same(Matrix4.scale(2,3,4).transform(p),2,6,12);
        same(Matrix4.rotation(0,0,1,90).transform(new double[]{1,0,0}),0,1,0);
        same(Matrix4.rotation(0,1,0,90).transform(new double[]{1,0,0}),0,0,-1);
        same(Matrix4.rotation(1,1,1,120).transform(new double[]{1,0,0}),0,1,0);
        Matrix4 r=Matrix4.rotationAroundLine(0,0,2,1,1,0,90);
        same(r.transform(new double[]{2,1,0}),1,2,0);
        same(r.transform(new double[]{1,1,7}),1,1,7);
        same(Matrix4.translation(1,0,0).multiply(Matrix4.scale(2,2,2)).transform(p),3,4,6);
        same(Projection.XY.project(p,0,0),1,2);
        same(Projection.XZ.project(p,0,0),1,3);
        same(Projection.YZ.project(p,0,0),2,3);
        same(Projection.SPACE.project(p,0,0),1,2);
        boolean rejected=false;try{Matrix4.rotation(0,0,0,30);}catch(IllegalArgumentException ex){rejected=true;}
        if(!rejected)throw new AssertionError("zero axis"); checks++;
        LetterModel model=new LetterModel();
        if(model.vertices.length!=22||model.edges.length!=33)throw new AssertionError("model size");checks++;
        int[] degree=new int[22];for(int[] e:model.edges){degree[e[0]]++;degree[e[1]]++;}for(int d:degree)if(d!=3)throw new AssertionError("vertex degree");checks++;
        System.out.println("PASS: "+checks+" checks (model, transforms, arbitrary axis, projections, composition)");
    }
}
