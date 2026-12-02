package objects;

import pt.iscte.poo.game.EntityElement;

public class WordRock extends WordObject implements SubjectObject {

    public WordRock(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public EntityElement getEntityElement() {
        return EntityElement.ROCK;
    }
}