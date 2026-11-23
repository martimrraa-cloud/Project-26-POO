package objects;

import pt.iscte.poo.game.EntityElement;

public class WordBox extends WordObject implements SubjectObject {

    public WordBox(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public EntityElement getEntityElement() {
        return EntityElement.BOX;
    }
}
