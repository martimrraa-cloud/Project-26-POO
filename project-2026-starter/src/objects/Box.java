package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.EntityElement;
import pt.iscte.poo.game.Rules;
import java.util.List;

public class Box extends MovableObject implements Pushable, Collidable {
    public Box(int x, int y, String nome){
        super(x,y,nome);
    }
    @Override
    public boolean push(Direction direction){
        // verifica se existe uma rega que permita mover o objeto, se não houver n é movivel
        if(!hasRule(Rules.MOVE)){
            return false;
        }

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
        if (hasRule(Rules.STOP)) {
            return false;
        }
        if (hasRule(Rules.MOVE)) {
            return false;
        }
        return true;
    }
    @Override
    public int getLayer(){
        return 2; // acima do chão
    }

    public EntityElement getEntityElement() {
        return EntityElement.BOX;
    }


    @Override
    public void onCollision(SimpleObject object) {
        if(hasRule(Rules.WIN)){
            GameEngine.getInstance().nextLevel();
        }
    }

}
