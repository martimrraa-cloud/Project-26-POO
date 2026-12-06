package Interfaces;

import pt.iscte.poo.utils.Direction;
// interface dos objetos que podem ser empurrados
public interface Pushable {
    // tenta empurrar o objeto na direcao dada, devolve true conseguiu
    public boolean push(Direction direction);
}
