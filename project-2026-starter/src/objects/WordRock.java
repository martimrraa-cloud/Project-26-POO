package objects;

import Interfaces.SubjectObject;
import pt.iscte.poo.game.Enumerados.EntityElement;
// propriedade que torna o sujeito empurravel
public class WordRock extends WordObject implements SubjectObject {
    //  cria a palavra na posicao x,y
    public WordRock(int x, int y, String nome) {
        super(x, y, nome);
    }

    @Override
    public EntityElement getEntityElement() {
        return EntityElement.ROCK;
    }
}