package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Portal extends StaticObject implements Collidable {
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
    //define a colisao
    // faz com que se houver um objeto movivel a frente do portal este se mova e se a saida estiver tapada o portal é inutilizado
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
            if(!(obj instanceof Baba)) {
               Room room = GameEngine.getInstance().getCurrentRoom();
               List<SimpleObject> objInDirection = room.getObjectAt(finalPos.plus(room.getPlayer().getDirection().asVector()));
               boolean canGo = true;
               boolean hasObjectInFront = false;
               Pushable objectInFront = null;
               for (SimpleObject objtemp : objInDirection){
                   if(objtemp instanceof StaticObject){
                       canGo = false;
                   }
                   if(objtemp instanceof Pushable){
                       hasObjectInFront = true;
                       objectInFront = (Pushable) objtemp;
                   }
               }

                if(canGo){
                    if(hasObjectInFront){
                        Point2D futurePushPosition = finalPos.plus(room.getPlayer().getDirection().asVector()).plus(room.getPlayer().getDirection().asVector());
                        List<SimpleObject> listFuturePushPosition = room.getObjectAt(futurePushPosition);
                        for (SimpleObject xobj : objInDirection){
                            if(!xobj.isTransposable()){
                                return;
                            }
                        }
                        objectInFront.push(room.getPlayer().getDirection());
                    }
                    obj.setPosition(finalPos.plus(room.getPlayer().getDirection().asVector()));
                    return;
                }

            }
            obj.setPosition(finalPos);
        }
    }
    //encontra a posicao do portal de saida
    private Portal findOtherPortal() {
        for (ImageTile tile : GameEngine.getInstance().getCurrentRoom().getObjects()) {
            if (tile instanceof  Portal && tile != this){
                return (Portal) tile;
            }
        }
        return null;
    }
}
