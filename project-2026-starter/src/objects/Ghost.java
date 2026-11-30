package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Ghost extends MovableObject implements Collidable {
    public Ghost(int x, int y, String nome) {
        super(x, y, nome);
    }

    public void move(Direction direction) {
        Point2D nextPos = super.getPosition().plus(direction.asVector());
        List<SimpleObject> objectsAtNext = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPos);
        // não deixa sair fora dos limites da grelha
        if (!ImageGUI.getInstance().isWithinBounds(nextPos)) {
            return;
        }
        // 1º ciclo valida primeiro se o caminho está livre e empurra objetos antes de mover o fantasma
        // evita que o fantasma mate o Baba ou o buraco se estiver
        for (SimpleObject obj : objectsAtNext) {
            // não passa pela caixa se boxisstop
            if (obj instanceof Box && !obj.isTransposable()) {
                return;
            }
            // empurra os objetos sem acender a bomba e morrer no acido
            if (obj instanceof Pushable && !(obj instanceof Box)) {
                if (!((Pushable) obj).push(direction)) {
                    return; // bateu em algu nao movivel
                } else if (obj instanceof Box && obj.isTransposable()) {
                    // se Box não é Stop mas é Pushable Box is Push empurra
                    if (obj instanceof Pushable && !((Pushable) obj).push(direction)) {
                        return;
                    }
                }
            }
        }
            super.setPosition(nextPos);

        for(SimpleObject obj : objectsAtNext){
            if(obj instanceof Baba){
                ((Baba) obj).dead("morreste para o fantasma");
            } else if(obj instanceof  Flag){
                Baba player = GameEngine.getInstance().getPlayer();
                if(player != null){
                    player.dead("o fantasm tocou na bandeira");
                }
            } else if(obj instanceof Hole){
                ((Hole) obj).onCollision(this);
            }
            else if(obj instanceof Portal){
                ((Portal) obj).onCollision(this);
            }
        }
}

        @Override
        public boolean isTransposable () {
            return true;
        }

        @Override
        public int getLayer () {
            return 3;
        }

        @Override
        public void onCollision (SimpleObject object){
            if (object instanceof Baba) {
                ((Baba) object).dead("Bateste no fantasma, morreste");

            }
        }
    }

