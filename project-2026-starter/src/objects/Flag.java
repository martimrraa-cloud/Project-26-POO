package objects;

import Interfaces.Pushable;
import Interfaces.SubjectObject;
import pt.iscte.poo.game.Enumerados.EntityElement;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Enumerados.Rules;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Flag extends MovableObject implements SubjectObject, Pushable {
    public Flag(int x, int y, String nome) {
        super(x, y, nome);
    }

    //só é transposable se nao houver regras
    @Override
    public boolean isTransposable(){
        // Se tiver STOP, bloqueia sempre!
        if (hasRule(Rules.STOP)) {
            return false;
        }
        // Se tiver MOVE, é empurrável (não deixa passar por cima sem empurrar)
        if (hasRule(Rules.MOVE)) {
            return false;
        }
        // Caso contrário (ex: Flag normal, ou qualquer objeto com WIN), é transponível!
        return true;
    }
    @Override
    public int getLayer(){
        return 2; // acima do chão
    }
    @Override
    public EntityElement getEntityElement() {
        return EntityElement.FLAG;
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
                if(obj instanceof Pushable){ // é empurravel
                    if(!((Pushable) obj).push(direction)){ // efeito cadeia nos objs empurraveis
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        this.move(direction);// a caixa anda
        this.Consequence(this, objAtNext);
        return true;
    }
}

