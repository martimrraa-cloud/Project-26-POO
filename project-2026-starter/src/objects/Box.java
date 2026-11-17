package objects;

import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Box extends MovableObject implements Pushable {
    public Box(int x, int y, String nome){
        super(x,y,nome);
    }
    @Override
    public boolean push(Direction direction){
        this.move(direction); // poderá sofrer alterações
        return true;
    }
    @Override
    public void move(Direction direction){
        Point2D newPos = super.getPosition().plus(direction.asVector());
        super.setPosition(newPos);
    }
    @Override
    public boolean isTransposable(){
        return false;
    }
    @Override
    public int getLayer(){
        return 2; // acima do chão
    }

}
