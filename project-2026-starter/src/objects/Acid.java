package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Acid extends MovableObject implements Pushable, Collidable {

    public Acid(int x, int y, String nome) {
        super(x, y, nome);
    }

    //Dita o que acontece quando existe uma colisao com o acido, neste casocaso seje o baba, ele morre e o jogo acaba, caso seja Rock apaga o objeto
    @Override
    public void onCollision(SimpleObject object) {
        if (object instanceof Baba) {
            Baba player = (Baba) object;
            player.dead();
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
            ImageGUI.getInstance().showMessage("Morreste", "estás frito");
            GameEngine.getInstance().restartLevel();
        }
        if (object instanceof Rock) {
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
        }
    }

    //push genérico com a adicao da verificacao de que se o objeto presente na posicao futura for uma Rock, esta e apagada
    @Override
    public boolean push(Direction direction) {

        Point2D nextPos = super.getPosition().plus((direction.asVector()));
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for (SimpleObject obj : objAtNext) {
            if (!obj.isTransposable()) { // verifica se e transponivel
                if (obj instanceof Rock) {
                    GameEngine.getInstance().getCurrentRoom().removeObject(obj);
                    continue; // permite saltar para a proxima iteracao do ciclo ignorando as verificacoes seguintes
                }
                if (obj instanceof Pushable) {// e empurravel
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
    // o acido nao pode ser atravessado
    public boolean isTransposable() {
        return false;
    }

    @Override
    public int getLayer() {
        return 1;
    } // acima do chao
}

