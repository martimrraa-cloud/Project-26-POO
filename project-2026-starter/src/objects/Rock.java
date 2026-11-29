package objects;

import pt.iscte.poo.game.EntityElement;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;
import java.util.List;

public class Rock extends MovableObject implements Pushable {
    public Rock(int x, int y, String name) {
        super(x, y, name);
    }


    @Override
    public boolean push(Direction direction){
//        if(!hasRule(Rules.MOVE)){
//            return false;
//        }
        Point2D nextPos = super.getPosition().plus((direction.asVector()));
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for(SimpleObject obj : objAtNext){
            if(!obj.isTransposable()){ // verifica se é transponível
                // Se for acido, a pedra nao o empurra: avanca para cima dele
                if (obj instanceof Acid) {
                    continue;
                }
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
        // Verifica colisoes na nova posicao (ex: Acid ou Portal)
        for (SimpleObject obj : objAtNext) {
            if (obj instanceof Collidable) {
                ((Collidable) obj).onCollision(this);
            }
        }
        return true;
    }

    @Override
    public int getLayer() {
        return 2;
    }

    @Override
    public boolean isTransposable() {
//        if (hasRule(Rules.STOP)) {
//            return false;
//        }
//        if (hasRule(Rules.MOVE)) {
//            return false;
//        }
        return false;
    }
    public EntityElement getEntityElement() {
        return EntityElement.ROCK;
    }
}
