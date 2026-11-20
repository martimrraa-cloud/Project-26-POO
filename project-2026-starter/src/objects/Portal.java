package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Portal extends StaticObject implements Collidable{
    public Portal(int x,int y, String nome){
        super(x,y,nome);
    }
    @Override
    public boolean isTransposable(){
        return true;
    }
    @Override
    public int getLayer() {
        return 1; // acima da terra, mas abaixo do Baba
    }
    public void onCollision(SimpleObject obj) {
        Portal destination = findOtherPortal();
        if (destination != null) {
            Point2D finalPos = destination.getPosition();
            // verifica se a saida não esta bloqueada
            List<SimpleObject> objOut = GameEngine.getInstance().getCurrentRoom().getObjectAt(finalPos);
            for(SimpleObject xobj : objOut){
                if(!xobj.isTransposable()){
                    return; // teletransporte bloqueado
                }
            }
            obj.setPosition(finalPos);
        }
    }
    private Portal findOtherPortal() {
        for (ImageTile tile : GameEngine.getInstance().getCurrentRoom().getObjects()) {
            if (tile instanceof  Portal && tile != this){
                return (Portal) tile;
            }
        }
        return null;
    }
}
