package objects;

import pt.iscte.poo.game.EntityElement;
import pt.iscte.poo.utils.Point2D;

public abstract class SubjectObject extends WordObject {
    public SubjectObject(Point2D point, String name) {
        super(point.getX(), point.getY(), name);
    }

    public abstract EntityElement getEntity();
}
