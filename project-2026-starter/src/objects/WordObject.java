package objects;

import pt.iscte.poo.utils.Direction;

public class WordObject extends SimpleObject implements Pushable{

   public WordObject(int x, int y, String nome){
       super(x,y,nome);
   }

    @Override
    public boolean isTransposable() {
        return false;
    }
    @Override
    public int getLayer() {
        return 5;
    }
    @Override
    public boolean push (Direction direction) {
       return false; // Nao está certo
    }
}
