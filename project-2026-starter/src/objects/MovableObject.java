package objects;

import pt.iscte.poo.utils.Direction;

public abstract class MovableObject extends SimpleObject {
    private int x;
    private int y;

    public MovableObject(int x, int y, String nome) {
        super(x,y,nome);
    }

public abstract void move(Direction direct);

}
