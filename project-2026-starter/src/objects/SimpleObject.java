package objects;

import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public abstract class SimpleObject implements ImageTile {
    private Point2D position;
    private String name;


    public SimpleObject(int x, int y, String name) {
        this.position = new Point2D(x, y);
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Point2D getPosition() {
        return this.position;
    }

    public void setPosition(Point2D position) {
        this.position = position;
    }

    public abstract boolean isTransposable();

}
