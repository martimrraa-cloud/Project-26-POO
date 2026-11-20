package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Box extends MovableObject implements Pushable {
    public Box(int x, int y, String nome){
        super(x,y,nome);
    }
    @Override
    public boolean push(Direction direction){
        Point2D nextPos = super.getPosition().plus((direction.asVector()));
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for(SimpleObject obj : objAtNext){
            if(!obj.isTransposable()){ // verifica se é transponível
                if(obj instanceof Pushable){ // é empurravel
                    if(!((Pushable) obj).push(direction)){ // efeito cadeia nos objs empurraveis
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        this.move(direction); // a caixa anda
        for (SimpleObject obj : objAtNext) { // verifica se caiu no buraco
            if (obj instanceof Collidable) {
                ((Collidable) obj).onCollision(this);
            }
        }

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
