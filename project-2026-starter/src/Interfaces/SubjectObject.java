package Interfaces;

import pt.iscte.poo.game.Enumerados.EntityElement;
//interface dos objetos que podem ser sujeito de uma regra ( box, rock,flag)
public interface SubjectObject  {
    //devolve a entidade onde se aplica
    EntityElement getEntityElement();
}
