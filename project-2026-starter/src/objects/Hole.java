package objects;

import Interfaces.Collidable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.gui.ImageGUI;

public class Hole extends StaticObject implements Collidable {
    private boolean isClosed = false;

    public Hole(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    // buraco pode ser atravessado
    public boolean isTransposable() {
        return true;
    }

    @Override
    public int getLayer() {
        return 1; // Acima da terra
    }

    //caso haja colisao com um objeto normal apaga-o
    //em cado de baba mata e em caso de caixa tapa
    @Override
    public void onCollision(SimpleObject object) {
        if (isClosed) {
            return; // se ja esta tapado, não faz nada
        }
        if (object instanceof Box) {
            this.isClosed = true;
            GameEngine.getInstance().getCurrentRoom().removeObject(object); // remove a caixa
            GameEngine.getInstance().getCurrentRoom().removeObject(this);   // remove o buraco
            GameEngine.getInstance().getCurrentRoom().addObject(new Box_in_hole(getPosition().getX(), getPosition().getY(), "box-in-hole")); // adiciona o gif da caixa no buraco
        } else if (object instanceof Baba) {
            Baba player = (Baba) object;
            player.dead();
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
            ImageGUI.getInstance().showMessage("Morreste", "caiste no buraco");
            GameEngine.getInstance().restartLevel();
        } else {
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
        }
    }
}
