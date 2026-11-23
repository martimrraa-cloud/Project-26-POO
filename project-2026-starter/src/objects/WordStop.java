package objects;

import pt.iscte.poo.game.Rules;

public class WordStop extends WordObject implements PropertiesObject {
    public WordStop(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public Rules getRules() {
        return Rules.STOP;
    }
}

