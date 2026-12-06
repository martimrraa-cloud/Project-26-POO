package objects;
//classe pai dos objetos nao moviveis
public abstract class StaticObject extends SimpleObject {


    public StaticObject(int x, int y, String nome){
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
