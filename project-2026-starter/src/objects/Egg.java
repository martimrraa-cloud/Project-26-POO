package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.ArrayList;
import java.util.List;

public class Egg extends MovableObject implements Pushable, Collidable {
    private int ticketsToHatch;
    private Direction currentDirection;
    private boolean isTouched;


    public Egg(int x, int y, String nome, int ticketsToExplode) {
        super(x, y, nome);
        this.ticketsToHatch = ticketsToExplode;
        this.currentDirection = Direction.RIGHT;
        this.isTouched = (ticketsToExplode <= 1);

    }

    public Egg(int x, int y, String nome) {
        this(x, y, nome, 10);

    }

    //diminui uma unidade o ticketsToHatch ou chama persue() dependendo do retorno de isTouched
    public void tick() {
        if (isTouched) {
            if (!hasHatched()) {
                ticketsToHatch--;
            } else {
                persue();
            }
        }
    }
    //move o egg e caso mova para a mesma posicao que o baba mata-o
    @Override
    public void move(Direction direction) {
        Point2D nextPos = super.getPosition().plus(direction.asVector());
        List<SimpleObject> objectsAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);

        for (SimpleObject obj : objectsAtNext) {
            if (obj instanceof Baba) {
                this.onCollision(obj);
                return;
            }
            if (!obj.isTransposable()) {
                this.currentDirection = this.currentDirection.opposite();
                return;
            }
        }

        super.setPosition(nextPos);
        this.Consequence(this, objectsAtNext);
    }
    //logica do movimento do fantasme do pacman implementada com ajuda de ai
    //calcula e movimenta o egg para a posicao mais proxima do baba
    public void persue() {
        Room room = GameEngine.getInstance().getCurrentRoom();
        Baba player = room.getPlayer();
        List<Point2D> allArea = getPosition().getNeighbourhoodPoints();
        List<Point2D> areaPossible = new ArrayList<>();

        for (Point2D p : allArea) {
            Direction directionToMove = this.getPosition().directionTo(p);
            List<SimpleObject> objetosAt = room.getObjectAt(p);
            if(this.isValidPosition(p, objetosAt)) {
                areaPossible.add(p);
            }

        }
        if(areaPossible.isEmpty() && currentDirection != null) {
            Point2D ReversePosition = getPosition().plus(currentDirection.opposite().asVector());
            if(isValidPosition(ReversePosition,room.getObjectAt(ReversePosition))) {
                areaPossible.add(ReversePosition);
            }
        }
        if(areaPossible.isEmpty()) {
            return;
        }
        Point2D pointToMove = areaPossible.get(0);
        //distancia inicial tem de ser maior que todas as distancias possiveis
        int distance = Integer.MAX_VALUE;
        for (Point2D p : areaPossible) {
            int tempDistance = p.distanceTo(player.getPosition());
            if (tempDistance < distance) {
                pointToMove = p;
                distance = tempDistance;
            }
        }

        Direction directionToMove = this.getPosition().directionTo(pointToMove);
        this.currentDirection = directionToMove;
        this.move(directionToMove);

    }

    //verifica se a uma posicao é valida (é tranmotavel)
    public boolean isValidPosition(Point2D pos, List<SimpleObject> objAt) {
        if (!ImageGUI.getInstance().isWithinBounds(pos)) {
            return false;
        }
        for (SimpleObject obj : objAt) {
            if (obj instanceof Baba) {
                continue;
            }
            if (!obj.isTransposable()) {
                return false;
            }
            if (obj instanceof Hole) {
                return false;
            }

        }
        return true;

    }

    // verifica se eclodiu
    private boolean hasHatched() {
        return ticketsToHatch <= 1;
    }

    @Override
    // ao ser empurrado o ovo comeca a contar se ja eclodiu segue o movimento do baba e se lhe tocar mata
    public boolean push(Direction direction) {
        this.isTouched = true;
        if (hasHatched()) {
            Baba player = GameEngine.getInstance().getPlayer();
            if (player != null) {
                this.onCollision(player);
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
    // ovo nao pode ser atravessado
    public boolean isTransposable() {
        return false;
    }

    @Override
    // acima dos objetos normais
    public int getLayer() {
        return 3;
    }

    @Override
    // se eclodiu ao tocar no baba mata-o
    public void onCollision(SimpleObject object) {
        if (hasHatched() && object instanceof Baba) {
            ((Baba) object).dead();
            ImageGUI.getInstance().showMessage("Morreste", "foste comido");
            GameEngine.getInstance().restartLevel();

        }
    }

    @Override
    // devolve a imagem consoante o numero de ticks do ovo
    public String getName() {
        if (ticketsToHatch <= 1) {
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
        return "egg-1"; //  evita devolver null
    }

}
