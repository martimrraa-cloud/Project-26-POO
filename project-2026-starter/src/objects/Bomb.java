package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Bomb extends MovableObject implements Pushable, Collidable {
    private int ticketsToExplode;
    private boolean isLit;

    public Bomb(int x, int y, String nome, int ticketsToExplode, boolean isLit) {
        super(x, y, nome);
        this.ticketsToExplode = ticketsToExplode;
        this.isLit = isLit;
    }

    public Bomb(int x, int y, String nome) {
        super(x, y, nome);
        this.ticketsToExplode = 10; //rebenta depois de 5 jogads
        this.isLit = false; // comeca apagado
    }

    // funcao para o ghost e o ghost + rock não acendam a bomba
    private static boolean ghostPushing = false;
    public static void setGhostPushing(boolean push){
        ghostPushing = push;
    }
    @Override
    public boolean push(Direction direction) {
        // so acende se n for o fantasma a empurrar
        if(!ghostPushing){
            this.toLight();
        }
        return slide(direction);
    }

    @Override
    public boolean isTransposable() {
        return false;
    }

    @Override
    public int getLayer() {
        return 2; // acima do chão
    }

    public void tick() {
        if (isLit) {
            ticketsToExplode--;
            if (ticketsToExplode <= 0) {
                explode();
            }
        }
    }

    private void explode() {
        Room room = GameEngine.getInstance().getCurrentRoom();
        List<Point2D> areaExplode = getPosition().getWideNeighbourhoodPoints();
        areaExplode.add(getPosition());

        for (Point2D pointTemp : areaExplode) {
            List<SimpleObject> tempObj = room.getObjectAt(pointTemp);
            for (SimpleObject obj : tempObj) {

                if (obj instanceof Wall) {
                    room.removeObject(obj);
                    room.addObject(new CrackedWall(pointTemp.getX(), pointTemp.getY(), "cracked-wall"));
                }
                else if (obj instanceof Baba) {
                    GameEngine.getInstance().getPlayer().dead();
                    ImageGUI.getInstance().showMessage("Explodiste", "voaste pelos ares");
                    GameEngine.getInstance().restartLevel();
                    return;
                }
                else if(obj instanceof Ghost){
                    GameEngine.getInstance().getCurrentRoom().removeObject(obj);
                }
                else if(obj instanceof Box || obj instanceof Rock || obj instanceof CrackedWall) {
                    room.removeObject(obj);
                }
            }
        }
        room.removeObject(this);
        GameEngine.getInstance().updateGUI();
    }
    public void toLight(){
        this.isLit = true;
    }

    @Override
    public void onCollision(SimpleObject object) {

    }

    @Override
    public String getName() {
        if (ticketsToExplode <=1) {
            return "bomb-explode";
        } else if (ticketsToExplode <= 2) {
            return "bomb-5";
        } else if (ticketsToExplode <= 4) {
            return "bomb-4";
        } else if (ticketsToExplode <= 6) {
            return "bomb-3";
        } else if (ticketsToExplode <= 8) {
            return "bomb-2";
        }
        return "bomb-1"; // cobre 9 e 10 (e evita devolver null)
    }
    public boolean pushSafely(Direction direction){
        return slide(direction);
    }
    private boolean slide(Direction direction){
        Point2D nextPos = super.getPosition().plus((direction.asVector()));
        List<SimpleObject> objAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        for (SimpleObject obj : objAtNext) {
            if (!obj.isTransposable()) { // verifica se é transponível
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
        this.Consequence(this, objAtNext);
        return true;
    }

}
