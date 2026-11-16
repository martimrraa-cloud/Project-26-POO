package objects;

public class Wall extends StaticObject {

    public Wall(int x, int y,String nome) {
       super(x,y,nome);
    }


    @Override
    public boolean isTransposable() {
        return false;  // não está certo
    }
    @Override
    public int getLayer(){
        return 0;  // não está certo
    }
}
