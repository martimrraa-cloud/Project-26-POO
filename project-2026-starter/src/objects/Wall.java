package objects;

public class Wall extends StaticObject {

    public Wall(int x, int y,String nome) {
       super(x,y,nome);
    }


    @Override
    public boolean isTransposable() {
        return false;
    }
    @Override
    public int getLayer(){
        return 1;
    }
}
