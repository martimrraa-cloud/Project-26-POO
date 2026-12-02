package objects;

//Substitui Wall quando esta é explodida por uma bomba
//é transposable
public class CrackedWall extends StaticObject{
    public CrackedWall(int x, int y, String nome) {
        super(x,y,nome);
    }
    @Override
    public boolean isTransposable() {
        return true;
    }
}
