package objects;

import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Flag extends MovableObject{
    public Flag(int x, int y, String nome) {
        super(x, y, nome);
    }
    public boolean push(Direction direction){
        return false;
    }
    @Override
    public void move(Direction direction){
        Point2D newPos = super.getPosition().plus(direction.asVector());
    }
    @Override
    public boolean isTransposable(){
        return true;
    }
    @Override
    public int getLayer(){
        return 2; // acima do chão
    }
}

