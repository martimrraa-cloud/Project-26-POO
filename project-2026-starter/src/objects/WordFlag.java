package objects;

import Interfaces.SubjectObject;
import pt.iscte.poo.game.Enumerados.EntityElement;

public class WordFlag extends WordObject implements SubjectObject {
    public WordFlag(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
        public EntityElement getEntityElement() {
        return EntityElement.FLAG;
    }
}
