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
        this.ticketsToExplode = 10; //rebenta depois de 10 jogads
        this.isLit = false; // comeca apagado
    }


    @Override
    // empurra a bomba sem acender
    public boolean push(Direction direction) {

        return slide(direction);
    }
    // a bomba n pode ser atravessada
    @Override
    public boolean isTransposable() {
        return false;
    }

    @Override
    public int getLayer() {
        return 2; // acima do chão
    }
    // chama o tick que diminui o contador e explode
    public void tick() {
        if (isLit) {
            ticketsToExplode--;
            if (ticketsToExplode <= 0) {
                explode();
            }
        }
    }
    // destroi os objetos a volta paredes passam a parede rachada, o baba morre e o nivel recomeca,
    // os restantes objetos  sao removidos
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
                else if (!(obj instanceof Hole)){
                    GameEngine.getInstance().getCurrentRoom().removeObject(obj);
                }
            }
        }
        room.removeObject(this);
        GameEngine.getInstance().updateGUI();
    }
    // acende o rastilho
    public void toLight(){
        this.isLit = true;
    }
    // a bomba nao tem efeito quando outro objeto lhe toca
    @Override
    public void onCollision(SimpleObject object) {

    }
    // devolve a imagem da bomba consoante os ticks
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
        return "bomb-1"; // evita devolver null
    }
    //move a bomba na posicao dada e empurra em cadeia os objetos a frente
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
