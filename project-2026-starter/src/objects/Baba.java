package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.List;
import java.util.Random;

public class Baba extends MovableObject implements ImageTile {


    private Direction direction;

    public Baba(Point2D position, String nome,Direction direction) {
        super(position.getX(), position.getY(), nome);
        this.direction = direction;
    }

    @Override
    public String getName() {
        if (this.direction == null) {
            return "baba-r";
        }

        switch (this.direction) {
            case UP:
                return "baba-u";
            case DOWN:
                return "baba-d";
            case LEFT:
                return "baba-l";
            default:
                return "baba-r";
        }
    }


    @Override
    public int getLayer() {
        return 25;
    }

    public void move(Direction d) {
        this.direction = d;
        Point2D nextPosition = super.getPosition().plus(d.asVector());

        List<SimpleObject> pointObjects = GameEngine.getInstance().getCurrentRoom().getObjectAt(nextPosition);
        boolean canMove = true;
        for(SimpleObject obj1 : pointObjects){
            if(!obj1.isTransposable()){
                if(obj1 instanceof Pushable){
                    Pushable pushable = (Pushable) obj1; // fazer a truncagem para transformar obj1 em pushable
                    if(!pushable.push(d)){ // se não avançar é porque bateu numa parede
                        canMove = false;
                        break;
                    }
                }
                canMove = false;
                break;
            }
        }
        if(canMove){
            super.setPosition(nextPosition);
        }


    }
    @Override
    public boolean isTransposable() {
        return false;
    }
}
