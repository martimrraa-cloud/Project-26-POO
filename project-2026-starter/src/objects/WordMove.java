package objects;

import Interfaces.PropertiesObject;
import pt.iscte.poo.game.Enumerados.Rules;

public class WordMove extends WordObject implements PropertiesObject {
    public WordMove(int x, int y, String nome) {
        super(x, y, nome);
    }
    @Override
    public Rules getRules() {
        return Rules.MOVE;
    }
}
