package objects;

import Interfaces.PropertiesObject;
import pt.iscte.poo.game.Enumerados.Rules;

public class WordStop extends WordObject implements PropertiesObject {
    public WordStop(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public Rules getRules() {
        return Rules.STOP;
    }
}

