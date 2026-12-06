package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.Enumerados.EntityElement;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Enumerados.Rules;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Rock extends MovableObject implements Pushable, Collidable {
    public Rock(int x, int y, String name) {
        super(x, y, name);
    }


    @Override
    public boolean push(Direction direction) {
        // a pedra empuurra se cumprir a regra
        if (!hasRule(Rules.MOVE)) {
            return false;
        }
        Point2D nextPos = super.getPosition().plus((direction.asVector()));
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for (SimpleObject obj : objAtNext) {
            if (!obj.isTransposable()) { // verifica se é transponível
                // Se for acido, a pedra nao o empurra: avanca para cima dele
                if (obj instanceof Acid) {
                    continue;
                }
                if (obj instanceof Pushable) { // é empurravel
                    if (!((Pushable) obj).push(direction)) { // efeito cadeia nos objs empurraveis
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }
        this.move(direction);
        // Verifica colisoes na nova posicao (ex: Acid ou Portal)
        this.Consequence(this, objAtNext);
        return true;
    }

    @Override
    public int getLayer() {
        return 2;
    }
// so é se houver regra para tal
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
// devolve entidade rock
    public EntityElement getEntityElement() {
        return EntityElement.ROCK;
    }
// caso haja a regra win proximo nivel
    @Override
    public void onCollision(SimpleObject object) {
        if (object instanceof Baba) {
            if (hasRule(Rules.WIN)) {
                GameEngine.getInstance().nextLevel();
            }
        }
    }
}
