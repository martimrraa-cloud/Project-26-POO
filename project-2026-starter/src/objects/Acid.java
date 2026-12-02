package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Rules;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Acid extends MovableObject implements Pushable, Collidable {

    public Acid(int x, int y, String nome) {
        super(x, y, nome);
    }

    //
    @Override
    public void onCollision(SimpleObject object) {
        if(object instanceof Baba){
            Baba player = (Baba) object;
            player.dead();
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
            ImageGUI.getInstance().showMessage("Morreste", "estás frito");
            GameEngine.getInstance().restartLevel();
        }
        if(object instanceof Rock){
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
        }
    }


    @Override
    public boolean push(Direction direction) {

        Point2D nextPos = super.getPosition().plus((direction.asVector()));
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for (SimpleObject obj : objAtNext) {
            if (!obj.isTransposable()) { // verifica se é transponível
                if(obj instanceof Rock){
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

