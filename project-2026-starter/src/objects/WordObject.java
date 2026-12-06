package objects;

import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;
// classe pai de todos os objetos palavra
public class WordObject extends SimpleObject implements Pushable {

    public WordObject(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public boolean isTransposable() {
        return false;
    }

    @Override
    public int getLayer() {
        return 5;
    }
// push generico com a adicao da verificacao de que se o proximo objeto tambem for uma palavra este nao pode ser empurrado
    @Override
    public boolean push(Direction direction) {
        Point2D nextPos = super.getPosition().plus(direction.asVector());
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for (SimpleObject obj : objAtNext) {
            if (obj instanceof WordObject) {
                return false;
            }
            if (!obj.isTransposable()) {
                if (obj instanceof Pushable) {
                    if (!((Pushable) obj).push(direction)) {
                        return false; // O objeto à frente bateu numa parede
                    }
                } else {
                    return false; // Bateu numa parede ou obstáculo fixo
                }
            }
        }
        super.setPosition(nextPos);
        this.Consequence(this, objAtNext);
        return true;
    }
}
