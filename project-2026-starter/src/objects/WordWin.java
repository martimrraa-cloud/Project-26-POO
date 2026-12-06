package objects;

import Interfaces.PropertiesObject;
import pt.iscte.poo.game.Enumerados.Rules;
// propriedade que faz o objeto ser win
public class WordWin extends WordObject implements PropertiesObject {
    //  cria a palavra na posicao x,y
    public WordWin(int x,int y,String nome){
        super(x,y,nome);
    }

    @Override
    public Rules getRules() {
        return Rules.WIN;
    }
}
