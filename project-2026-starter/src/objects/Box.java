package objects;

import pt.iscte.poo.utils.Direction;

public class Box extends MovableObject implements Pushable {
    public Box(int x, int y, String nome){
        super(x,y,nome);
    }
    @Override
    public boolean push(Direction direction){
        return true; // Não está certooooooo!!!!!!!!
    }
    @Override
    public void move(Direction direction){
        // Não está certooooooo!!!!!!!!
    }
    @Override
    public boolean isTransposable(){
        return true; // Não está certooooooo!!!!!!!!
    }
    @Override
    public int getLayer(){
        return 0; // Não está certooooooo!!!!!!!!
    }
}
