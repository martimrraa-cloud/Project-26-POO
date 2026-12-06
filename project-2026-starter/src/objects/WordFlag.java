package objects;

import Interfaces.SubjectObject;
import pt.iscte.poo.game.Enumerados.EntityElement;
// sujeito das regras
public class WordFlag extends WordObject implements SubjectObject {
    //  cria a palavra na posicao x,y
    public WordFlag(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
        public EntityElement getEntityElement() {
        return EntityElement.FLAG;
    }
}
