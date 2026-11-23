package objects;

import pt.iscte.poo.game.EntityElement;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.game.Rules;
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

    public EntityElement getEntityElement() {
        return null;
    }
// protected define nivel de acesso ao metodo, permite que classes no mesmo pacote e todas as suclasses que herdam dela acesso ao metodo
// sugestão de AI
    public boolean hasRule(Rules rule) {
        EntityElement type = getEntityElement();
        if (type == null) return false;
        return GameEngine.getInstance().getCurrentRoom().hasRule(type, rule);
    }
    public abstract boolean isTransposable();

}
