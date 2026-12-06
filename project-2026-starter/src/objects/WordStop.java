package objects;

import Interfaces.PropertiesObject;
import pt.iscte.poo.game.Enumerados.Rules;
// propriedade que torna o objeto nao empurravel
public class WordStop extends WordObject implements PropertiesObject {
    //  cria a palavra na posicao x,y
    public WordStop(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public Rules getRules() {
        return Rules.STOP;
    }
}

