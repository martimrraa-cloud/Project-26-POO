package objects;

public class CrackedWall extends StaticObject{
    public CrackedWall(int x, int y, String nome) {
        super(x,y,nome);
    }
    @Override
    public boolean isTransposable() {
        return true;
    }
}
