package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Rules;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Acid extends MovableObject implements Pushable, Collidable {

    public Acid(int x, int y, String nome) {
        super(x, y, nome);
    }

    //Dita o que acontece quando existe uma colisão com o acido, neste casocaso seje o baba, ele morre e o jogo acaba
    @Override
    public void onCollision(SimpleObject object) {
        if (object instanceof Baba) {
            Baba player = (Baba) object;
            player.dead("Caiste no ácido");
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
            System.out.println("Game Over. O Baba caiu no ácido.");
        }
        if (object instanceof Rock) {
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
        }
    }

    //
    @Override
    public boolean push(Direction direction) {

        Point2D nextPos = super.getPosition().plus((direction.asVector()));
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for (SimpleObject obj : objAtNext) {
            if (!obj.isTransposable()) { // verifica se é transponível
                if (obj instanceof Rock) {
                    GameEngine.getInstance().getCurrentRoom().removeObject(obj);
                    continue;
                }
                if (obj instanceof Pushable) {// é empurravel
                    if (!((Pushable) obj).push(direction)) { // efeito cadeia nos objs empurraveis
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }

        this.move(direction);
        return true;
    }


    @Override
    public boolean isTransposable() {
        return false;
    }

    @Override
    public int getLayer() {
        return 1;
    }
}

