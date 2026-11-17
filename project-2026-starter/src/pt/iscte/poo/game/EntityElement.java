package pt.iscte.poo.game;
import objects.*;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public enum EntityElement {
    BABA("baba") {
        @Override
        public ImageTile create(String[] data) {
            int px = Integer.parseInt(data[1]);
            int py = Integer.parseInt(data[2]);
            Point2D point = new Point2D(px, py);
            Direction direcao = Direction.RIGHT;
            String nomeImagem = "baba-r";

            if (data.length > 3) {
                switch (data[3]) {
                    case "u": direcao = Direction.UP; nomeImagem = "baba-u"; break;
                    case "d": direcao = Direction.DOWN; nomeImagem = "baba-d"; break;
                    case "l": direcao = Direction.LEFT; nomeImagem = "baba-l"; break;
                    case "r": direcao = Direction.RIGHT; nomeImagem = "baba-r"; break;
                }
            }
            return new Baba(point, nomeImagem, direcao);
        }
    },




    private final String name;

    EntityElement(String name) {
        this.name = name;
    }

    public static EntityElement forName(String name) {
        for (EntityElement e : values()) {
            if (e.name.equals(name)) {
                return e;
            }
        }
        return null;
    }

    public abstract ImageTile create(String[] data);
}
