package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Egg extends MovableObject implements Pushable, Collidable {
    private int ticketsToHatch;
    private Direction currentDirection;

    public Egg(int x, int y, String nome, int ticketsToExplode) {
        super(x, y, nome);
        this.ticketsToHatch = ticketsToExplode;
        this.currentDirection = Direction.RIGHT;

    }
    public Egg(int x, int y, String nome) {
        this(x, y, nome, 10);

    }
    private boolean isTouched;
    public void tick(){
        if(isTouched) {
            if(!hasHatched()) {
                ticketsToHatch--;
//        } else {
//            //função para andar
            }
        }
    }
    @Override
    public void move(Direction direction) {
        Point2D nextPos = super.getPosition().plus(direction.asVector());
        List<SimpleObject> objectsAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);

        for (SimpleObject obj : objectsAtNext) {
            if (obj instanceof Baba) {
                ((Baba) obj).dead("Comeste o cogumelo venenosos");
                super.setPosition(nextPos);
                return;
            }
            if (!obj.isTransposable()) {
                this.currentDirection = this.currentDirection.opposite();
                return;
            }
        }

        super.setPosition(nextPos);
    }
    // verifica se eclodiu
    private boolean hasHatched() {
        return ticketsToHatch <= 1;
    }

    @Override
    public boolean push(Direction direction) {
        this.isTouched = true;
        if (hasHatched()) {
            Baba player = GameEngine.getInstance().getPlayer();
            if (player != null) {
                player.dead("Comeste o cogumelo venenoso!");
            }
            return false;
        }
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
        return true;
    }

    @Override
    public boolean isTransposable() {
        return false;
    }

    @Override
    public int getLayer() {
        return 3;
    }

    @Override
    public void onCollision(SimpleObject object) {
        if ( hasHatched() && object instanceof Baba) {
            ((Baba) object).dead("Comeste o cogumelo venenoso");

        }
    }
    @Override
    public String getName() {
        if (ticketsToHatch <=1) {
            return "npc-2";
        } else if (ticketsToHatch <= 2) {
            return "egg-5";
        } else if (ticketsToHatch <= 4) {
            return "egg-4";
        } else if (ticketsToHatch <= 6) {
            return "egg-3";
        } else if (ticketsToHatch <= 8) {
            return "egg-2";
        }
        return "egg-1"; // cobre 9 e 10 (e evita devolver null)
    }

}
