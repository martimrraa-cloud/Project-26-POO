package objects;

public class Hole extends StaticObject implements Collidable{
    public Hole(int x, int y, String nome){
        super(x,y,nome);
    }

    @Override
    public boolean isTransposable() {
        return super.isTransposable();
    }
    @Override
    public void onCollision(SimpleObject object){
        if(object instanceof Box){
            //tapar buraco
        }
        if(object instanceof Baba){

        }
    }
}
