package objects;

import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

// classe pai de objetos moviveis
public abstract class MovableObject extends SimpleObject {
    public MovableObject(int x, int y, String nome) {
        super(x, y, nome);
    }

    //move objeto
    public void move(Direction direct) {
        Point2D position = this.getPosition().plus(direct.asVector());
        super.setPosition(position);
    }

}
