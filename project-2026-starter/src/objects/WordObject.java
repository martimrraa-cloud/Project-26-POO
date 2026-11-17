package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public abstract class WordObject extends SimpleObject implements Pushable {
    public WordObject(int x, int y, String nome){
        super(x,y,nome);
    }
    @Override
    public boolean isTransposable() {
        return false;
    }
    public int getLayer(){
        return 2;
    }
    @Override
    public boolean push(Direction direction) {
        this.move(direction);
        return true;
    }
    public void move(Direction direction){
        Point2D newPos = super.getPosition().plus(direction.asVector());
        List<SimpleObject> objList = GameEngine.getInstance().getCurrentRoom().getObjectAt(newPos);
        boolean canMove = true;
        for(SimpleObject xobj : objList){
            if(!xobj.isTransposable()){
                canMove = false;
            }
        }
        if(canMove){
            super.setPosition(newPos);
        }
    }
}

