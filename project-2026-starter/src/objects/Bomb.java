package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Bomb extends MovableObject implements Pushable{
    private int ticketsToExplode;
    private boolean isLit;

    public Bomb(int x,int y, String nome, int ticketsToExplode, boolean isLit){
        super(x,y,nome);
        this.ticketsToExplode = ticketsToExplode;
        this.isLit= isLit;
    }
    public Bomb(int x, int y, String nome){
        super(x, y, nome);
        this.ticketsToExplode = 5; //rebenta depois de 5 jogads
        this.isLit = false; // comeca apagado
    }
    @Override
    public void move(Direction direct){
        Point2D position = this.getPosition().plus(direct.asVector());

    }
    @Override
    public boolean push(Direction direction){
        return false;// mudar isto!
    }
    @Override
    public boolean isTransposable(){
        return false;
    }
    @Override
    public int getLayer(){
        return 2; // acima do chão
    }
    public void tick(){
        if(isLit){
            ticketsToExplode--;
            if (ticketsToExplode <= 0){
                explode();
            }
        }
    }
    private void explode(){
        System.out.println("A BOMBA explodiu " + getPosition() + " explodiu!");
        // ir buscar os objetos à volta para os destruir
        GameEngine.getInstance().getCurrentRoom().removeObject(this);
        // e remover bomba da sala!
    }
}
