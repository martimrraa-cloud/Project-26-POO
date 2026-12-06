package objects;
// obstaculo fixo que pode nao pode ser atravessado em empurrado
public class Wall extends StaticObject {

    public Wall(int x, int y,String nome) {
       super(x,y,nome);
    }


    @Override
    // a parede nunca pode ser atravessada
    public boolean isTransposable() {
        return false;
    }
    @Override
    public int getLayer(){
        return 1;
    } // camada 1, acima do chao
}
