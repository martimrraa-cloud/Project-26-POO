package objects;

import pt.iscte.poo.game.EntityElement;
import pt.iscte.poo.game.Rules;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Flag extends MovableObject implements SubjectObject{
    public Flag(int x, int y, String nome) {
        super(x, y, nome);
    }
    public boolean push(Direction direction){
        return false;
    }
    @Override
    public void move(Direction direction){
        Point2D newPos = super.getPosition().plus(direction.asVector());
    }
    @Override
    public boolean isTransposable(){
        // Se tiver STOP, bloqueia sempre!
        if (hasRule(Rules.STOP)) {
            return false;
        }
        // Se tiver MOVE, é empurrável (não deixa passar por cima sem empurrar)
        if (hasRule(Rules.MOVE)) {
            return false;
        }
        // Caso contrário (ex: Flag normal, ou qualquer objeto com WIN), é transponível!
        return true;
    }
    @Override
    public int getLayer(){
        return 2; // acima do chão
    }
    @Override
    public EntityElement getEntityElement() {
        return EntityElement.FLAG;
    }
}

