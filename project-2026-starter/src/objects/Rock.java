package objects;

import pt.iscte.poo.game.EntityElement;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Rules;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import javax.lang.model.util.SimpleElementVisitor14;
import java.util.List;

public class Rock extends MovableObject implements Pushable {
    public Rock(int x, int y, String name) {
        super(x, y, name);
    }

    @Override
    public void move(Direction direct) {
        // Somar um vetor que corresponda à direção do movimento
        Point2D position = this.getPosition().plus(direct.asVector());
        //Criar uma lista que contenha os objetos de uma certa posição
        List<SimpleObject> Verify = GameEngine.getInstance().getCurrentRoom().getObjectAt(position);
        boolean canMove = true;
        //Para cada objeto verificar se este pode ser transposto
        for (SimpleObject image : Verify) {
            if (!image.isTransposable()) {
                canMove = false;
            }
        }
        //se sim mover
        if (canMove) {
            this.setPosition(position);
        }
    }
    @Override
    public boolean push(Direction direction){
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
        return true;
    }

    @Override
    public int getLayer() {
        return 2;
    }

    @Override
    public boolean isTransposable() {
        if (hasRule(Rules.STOP)) {
            return false;
        }
        if (hasRule(Rules.MOVE)) {
            return false;
        }
        return true;
    }
    public EntityElement getEntityElement() {
        return EntityElement.ROCK;
    }
}
