package objects;

import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public abstract class MovableObject extends SimpleObject {
    public MovableObject(int x, int y, String nome) {
        super(x,y,nome);
    }

   public void move(Direction direct){
       Point2D position = this.getPosition().plus(direct.asVector());
       super.setPosition(position);
   }

}
