package objects;

public class Grass extends StaticObject {

    public Grass(int x, int y,String nome) {
        super(x, y,nome);
    }
    @Override
    public boolean isTransposable() {
        return true; // O Baba pode pisar a relva!
    }
    @Override
    public int getLayer() {
        return 1; // Fica acima da terra 0, mas abaixo dos objetos 2
    }
}
