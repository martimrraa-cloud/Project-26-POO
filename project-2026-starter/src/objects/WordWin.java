package objects;

import Interfaces.PropertiesObject;
import pt.iscte.poo.game.Enumerados.Rules;

public class WordWin extends WordObject implements PropertiesObject {
    public WordWin(int x,int y,String nome){
        super(x,y,nome);
    }

    @Override
    public Rules getRules() {
        return Rules.WIN;
    }
}
