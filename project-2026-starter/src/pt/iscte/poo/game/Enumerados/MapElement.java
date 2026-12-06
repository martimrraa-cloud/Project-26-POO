package pt.iscte.poo.game.Enumerados;
import objects.CrackedWall;
import objects.Grass;
import objects.Hole;
import objects.Wall;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

//Enumerado que associa os caracteres da grelha dos ficheiros de mapa às imagens
public enum MapElement {
    WALL('X') {
        @Override
        public ImageTile create(Point2D p) { return new Wall(p.getX(), p.getY(), "wall"); }
    },
    CRACKED_WALL('x') {
        @Override
        public ImageTile create(Point2D p) { return new CrackedWall(p.getX(), p.getY(), "cracked-wall"); }
    },
    GRASS('g') {
        @Override
        public ImageTile create(Point2D p) { return new Grass(p.getX(), p.getY(), "grass"); }
    },
    HOLE('H') {
        @Override
        public ImageTile create(Point2D p) { return new Hole(p.getX(), p.getY(), "hole"); }
    };

    private final char symbol;
    MapElement(char symbol) {
        this.symbol = symbol;
    }
    //Procura o elemento de mapa correspondente ao símbolo lido do ficheiro.
    public static MapElement forSymbol(char symbol) {
        for (MapElement e : values()) {
            if (e.symbol == symbol) {
                return e;
            }
        }
        return null;
    }
    public abstract ImageTile create(Point2D p);
}
