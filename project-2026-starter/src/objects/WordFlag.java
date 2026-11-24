package objects;

import pt.iscte.poo.game.EntityElement;

public class WordFlag extends WordObject implements SubjectObject {
    public WordFlag(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
        public EntityElement getEntityElement() {
        return EntityElement.FLAG;
    }
}
