package objects;

import Interfaces.SubjectObject;
import pt.iscte.poo.game.Enumerados.EntityElement;

public class WordRock extends WordObject implements SubjectObject {

    public WordRock(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public EntityElement getEntityElement() {
        return EntityElement.ROCK;
    }
}