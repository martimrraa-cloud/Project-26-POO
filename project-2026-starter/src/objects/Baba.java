package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Baba extends MovableObject implements ImageTile {


    private Direction direction;
    private boolean alive = true;

    public Baba(Point2D position, String nome, Direction direction) {
        super(position.getX(), position.getY(), nome);
        this.direction = direction;
    }

    // permite a mudança do atributo name exigido pela classe abstrata SimpleObject que por sua vês faz com que a imagem utilizada para o objeto mude
    @Override
    public String getName() {
        if (this.direction == null) {
            return "baba-r";
        }

        switch (this.direction) {
            case UP:
                return "baba-u";
            case DOWN:
                return "baba-d";
            case LEFT:
                return "baba-l";
            default:
                return "baba-r";
        }
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean alive() {
        return alive;
    }

    //mata o baba
    public void dead() {
        if (this.alive) {
            this.alive = false;
            GameEngine.getInstance().getCurrentRoom().removeObject(this);
        }
    }


    @Override
    public int getLayer() {
        return 25;
    }

    //define o movimento do baba, faz as verificacoes necessaria quanto às regras do jogo (nao empurrar paredes e objetos estaticos, morrer no veneno,...)
    //se foi possivel mover verifica se existe algum objeto que tenha uma consequencia associada, se sim, ativa-a
    public void move(Direction d) {

        this.direction = d;
        Point2D nextPosition = super.getPosition().plus(d.asVector());
        if (this.isWithinFronteir(nextPosition)) {

            List<SimpleObject> pointObjects = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPosition);
            for (SimpleObject obj1 : pointObjects) {
                if (!obj1.isTransposable()) {
                    //se o baba tocar no ácido, não empurra, continua o que de seguida ativa o onCollision que o mata
                    if (obj1 instanceof Acid) {
                        continue;
                    }
                    if (obj1 instanceof Pushable) {
                        if (!((Pushable) obj1).push(direction)) { // se não avançar é porque bateu numa parede
                            return;
                        }
                        // se for bomb acende o rastilho
                        if (obj1 instanceof Bomb) {
                            ((Bomb) obj1).toLight();
                        }

                        } else {
                            return; // baba n anda
                        }
                }
            }
            // se o caminho estiver livre ou conseguiu empurrar
            super.setPosition(nextPosition);
            List<SimpleObject> actualPos = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPosition);
            for (SimpleObject xobj : actualPos) {
                if (xobj instanceof Collidable) {
                    Collidable danger = (Collidable) xobj;
                    danger.onCollision(this); // this refere-se ao Baba
                }
            }
        }
    }

    @Override
    public boolean isTransposable() {
        return false;
    }
}
