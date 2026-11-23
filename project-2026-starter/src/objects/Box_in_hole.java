package objects;

public class Box_in_hole extends SimpleObject {
    public Box_in_hole(int x, int y, String name){
        super(x,y,name);
    }
    @Override
    public boolean isTransposable(){
        return true;
    }
    @Override
    public int getLayer(){
        return 1;
    }
}
