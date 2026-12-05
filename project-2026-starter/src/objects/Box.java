package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Enumerados.EntityElement;
import pt.iscte.poo.game.Enumerados.Rules;
import java.util.List;

public class Box extends MovableObject implements Pushable, Collidable {
    public Box(int x, int y, String nome){
        super(x,y,nome);
    }

    //faz as verificacoes necessarias para que a caixa possa ou nao mover, se sim fa-lo atualizando a sua a sua posicao e de seguida ativa a funcao onCollision do objeto afetado caso seje o caso de tal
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
        this.Consequence(this, objAtNext);

        return true;
    }

    //só é transposable se nao houver regras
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

    //consequencia de vitoria caso exista a regra Win valida
    @Override
    public void onCollision(SimpleObject object) {
        if (object instanceof Baba) {
            if (hasRule(Rules.WIN)) {
                GameEngine.getInstance().nextLevel();
            }
        }
    }

}
