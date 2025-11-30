package functions;
import java.io.*;

public class FunctionPoint implements Serializable, Externalizable{
    private static final long serialVersionUID = 1L;
    private double x;
    private double y;

    public FunctionPoint(double x, double y){
        this.x=x;
        this.y=y;
    }

    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }

    public void setX(double value) {
        this.x = value;
    }
    public void setY(double value){
        this.y=value;
    }

    public FunctionPoint(FunctionPoint point){
        this(point.getX(), point.getY());
    }

    public FunctionPoint(){
        this(0,0);
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeDouble(x);
        out.writeDouble(y);
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        x = in.readDouble();
        y = in.readDouble();
    }
}
