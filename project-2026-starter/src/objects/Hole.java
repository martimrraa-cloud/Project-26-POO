package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.gui.ImageTile;

import java.util.Objects;

public class Hole extends StaticObject implements Collidable{
    private boolean isClosed = false;
    public Hole(int x, int y, String nome){
        super(x,y,nome);
    }

    @Override
    public boolean isTransposable() {
        return true;
    }
    @Override
    public int getLayer() {
        return 1; // Acima da terra
    }
    @Override
    public void onCollision(SimpleObject object){
        if (isClosed) {
            return; // se ja esta tapado, não faz nada
        }
        if(object instanceof Box){
            this.isClosed = true;
            GameEngine.getInstance().getCurrentRoom().removeObject(object); // remove a caixa
            GameEngine.getInstance().getCurrentRoom().removeObject(this);   // remove o buraco
            GameEngine.getInstance().getCurrentRoom().addObject(new Box_in_hole(getPosition().getX(),getPosition().getY(), "box-in-hole")); // adiciona o gif da caixa no buraco
        }
        if(object instanceof Baba){
            Baba player = (Baba) object;
            player.dead();
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
            ImageGUI.getInstance().showMessage("Morreste", "caiste no buraco");
            GameEngine.getInstance().restartLevel();
        }
        if (object instanceof Ghost){
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
        }
    }
}
