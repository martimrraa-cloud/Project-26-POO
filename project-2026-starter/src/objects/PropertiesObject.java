package objects;

import pt.iscte.poo.game.Rules;
import pt.iscte.poo.utils.Point2D;

public abstract class PropertiesObject extends WordObject {
    public PropertiesObject(Point2D p, String name) {
        super(p.getX(), p.getY(), name);
    }

    public abstract Rules getRules();
}
