package objects;

public class Hole extends StaticObject implements Collidable{
    public Hole(int x, int y, String nome){
        super(x,y,nome);
    }

    @Override
    public boolean isTransposable() {
        return true;
    }
    @Override
    public int getLayer() {
        return 1; // Acima da terra
    }
    @Override
    public void onCollision(SimpleObject object){
        if(object instanceof Box){
            //tapar buraco
        }
        if(object instanceof Baba){
            // Baba morre
        }
    }
}
