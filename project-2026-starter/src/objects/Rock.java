package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import javax.lang.model.util.SimpleElementVisitor14;
import java.util.List;

public class Rock extends MovableObject implements Pushable {
    public Rock(int x, int y, String name) {
        super(x, y, name);
    }

    @Override
    public void move(Direction direct) {
        // Somar um vetor que corresponda à direção do movimento
        Point2D position = this.getPosition().plus(direct.asVector());
        //Criar uma lista que contenha os objetos de uma certa posição
        List<SimpleObject> Verify = GameEngine.getInstance().getCurrentRoom().getObjectAt(position);
        boolean canMove = true;
        //Para cada objeto verificar se este pode ser transposto
        for (SimpleObject image : Verify) {
            if (!image.isTransposable()) {
                canMove = false;
            }
        }
        //se sim mover
        if (canMove) {
            this.setPosition(position);
        }
    }
    @Override
    public boolean push(Direction direction){
        return true; // Não está certo!!!!!!!!!!
    }

    @Override
    public int getLayer() {
        //Nao está certo
        return 0;
    }

    @Override
    public boolean isTransposable() {
        //Nao está certo
        return false;
    }
}
