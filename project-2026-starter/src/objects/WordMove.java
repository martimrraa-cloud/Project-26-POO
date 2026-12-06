package objects;

import Interfaces.PropertiesObject;
import pt.iscte.poo.game.Enumerados.Rules;
// propriedade que torna o sujeito empurravel
public class WordMove extends WordObject implements PropertiesObject {
    //  cria a palavra na posicao x,y
    public WordMove(int x, int y, String nome) {
        super(x, y, nome);
    }
    @Override
    public Rules getRules() {
        return Rules.MOVE;
    }
}
