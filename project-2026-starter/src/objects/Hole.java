package objects;

import pt.iscte.poo.game.GameEngine;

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
            player.dead("Caiste no buraco, morreste");
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
            System.out.println("Game Over. O Baba caiu no buraco.");
        }
        if (object instanceof Ghost){
            GameEngine.getInstance().getCurrentRoom().removeObject(object);
        }
    }
}
