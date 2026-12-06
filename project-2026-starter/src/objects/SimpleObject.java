package objects;

import Interfaces.Collidable;
import pt.iscte.poo.game.Enumerados.EntityElement;
import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Enumerados.Rules;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

import java.util.List;
//classe pai de todos os objetos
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

    // faz com que caso exista um objeto Collidable na lista, ativa a sua consequencia
    public void Consequence(SimpleObject consequence, List<SimpleObject> objAtNext) {
        for (SimpleObject obj : objAtNext) {
            if (obj instanceof Collidable) {
                ((Collidable) obj).onCollision(consequence);
            }
        }
    }

    // verifica se existe alguma regra associada a certo elemento
    public boolean hasRule(Rules rule) {
        EntityElement type = getEntityElement();
        if (type == null) return false;
        return GameEngine.getInstance().getCurrentRoom().hasRule(type, rule);
    }

    //verifica se a posicao dada está dentro das fronteiras do mapa
    public boolean isWithinFronteir(Point2D point) {
        Room room = GameEngine.getInstance().getCurrentRoom();
        return point.getX() < room.getWidth() && point.getY() < room.getHeight() && point.getX() >= 0 && point.getY() >= 0;
    }

    public abstract boolean isTransposable();

}
