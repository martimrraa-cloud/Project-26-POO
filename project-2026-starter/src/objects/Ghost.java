package objects;

import Interfaces.Collidable;
import Interfaces.Pushable;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Enumerados.Rules;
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
        if (ImageGUI.getInstance().isWithinBounds(nextPos)) {


            // 1 ciclo valida se hover um boxIsStop nao mexe
            // evita que o fantasma mate o Baba ou o buraco se estiver
            for (SimpleObject obj : objectsAtNext) {
                // não passa pela caixa se boxisstop
                if (obj instanceof Box && obj.hasRule(Rules.STOP)) {
                    return;
                }
            }
            Bomb.setGhostPushing(true); // é o fantasma a empurrar
            // 2 empurra os objetos sem acender a bomba e sem morre no acido
            for (SimpleObject obj : objectsAtNext) {
                if (obj instanceof Bomb) {
                    // anda mas n acende
                    if (!((Bomb) obj).pushSafely(direction)) {
                        Bomb.setGhostPushing(false); // desliga a bomba antes do return
                        return;
                    }
                    // este else-if garante que as coisas so são empurradas uma vez
                } else if (obj instanceof Pushable && !obj.isTransposable()) {
                    // predra word acid etc
                    if (!((Pushable) obj).push(direction)) {
                        Bomb.setGhostPushing(false); // desliga a bomba antes do return
                        return;
                    }
                }
            }
            Bomb.setGhostPushing(false);
            // o fantasma finalmenteee avança
            super.setPosition(nextPos);

            // 3 interações na nova posicao,baba->mata, Flag->mata etc....
            for (SimpleObject obj : objectsAtNext) {
                if (obj instanceof Baba) {
                    ((Baba) obj).dead();
                    ImageGUI.getInstance().showMessage("Morreste", "foste comido");
                    GameEngine.getInstance().restartLevel();
                } else if (obj instanceof Flag) {
                    Baba player = GameEngine.getInstance().getPlayer();
                    if (player != null) {
                        player.dead();
                        ImageGUI.getInstance().showMessage("Morreste", "caiste no buraco");
                        GameEngine.getInstance().restartLevel();
                    }
                } else if (obj instanceof Hole) {
                    ((Hole) obj).onCollision(this);
                } else if (obj instanceof Portal) {
                    ((Portal) obj).onCollision(this);
                }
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
                ((Baba) object).dead();
                ImageGUI.getInstance().showMessage("Morreste", "foste comido");
                GameEngine.getInstance().restartLevel();

            }
        }
    }

