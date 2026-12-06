package objects;
// elemento decorativo do mapa que pode ser pisado
public class Grass extends StaticObject {

    public Grass(int x, int y,String nome) {
        super(x, y,nome);
    }
    @Override

    public boolean isTransposable() {
        return true; // a relva pode ser atravessada por qualquer objeto
    }
    @Override
    public int getLayer() {
        return 1; // Fica acima da terra 0, mas abaixo dos objetos 2
    }
}
