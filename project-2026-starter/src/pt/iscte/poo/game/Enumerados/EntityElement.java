package pt.iscte.poo.game.Enumerados;
import objects.*;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;
// entidades que aparecem no  ficheiro da sala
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
    PORTAL("portal") {
        @Override
        public ImageTile create(String[] data) {
            return new Portal(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "portal");
        }
    },
    BOX("box") {
        @Override
        public ImageTile create(String[] data) {
            return new Box(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "box");
        }
    },
    ROCK("rock") {
        @Override
        public ImageTile create(String[] data) {
            return new Rock(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "rock");
        }
    },
    FLAG("flag"){
        @Override
        public ImageTile create(String[] data){
            return new Flag(Integer.parseInt(data[1]),Integer.parseInt(data[2]), "flag");
        }
    },
    BOMB("bomb") {
        @Override
        public ImageTile create(String[] data) {
            return new Bomb(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "bomb");
        }
    },
    WORD_IS("wordIs") {
        @Override
        public ImageTile create(String[] data) {
            return new WordIs(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "word-is");
        }
    },
    WORD_BOX("wordBox") {
        @Override
        public ImageTile create(String[] data) {
            return new WordBox(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "word-box");
        }
    },
    WORD_ROCK("wordRock") {
        @Override
        public ImageTile create(String[] data) {
            return new WordRock(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "word-rock");
        }
    },
    WORD_MOVE("wordMove") {
        @Override
        public ImageTile create(String[] data) {
            return new WordMove(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "word-move");
        }
    },
    WORD_STOP("wordStop") {
        @Override
        public ImageTile create(String[] data) {
            return new WordStop(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "word-stop");
        }
    },
    WORD_WIN("wordWin") {
        @Override
        public ImageTile create(String[] data) {
            return new WordWin(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "word-win");
        }
    },
    WORD_FLAG("wordFlag"){
        @Override
        public ImageTile create(String[] data) {
            return new WordFlag(Integer.parseInt(data[1]), Integer.parseInt(data[2]),"word-flag");
        }
    },
    EGG("egg"){
        @Override
        public ImageTile create(String[] data) {
            return new Egg(Integer.parseInt(data[1]), Integer.parseInt(data[2]),"egg-1");
        }
    },
    Ghost("ghost") {
        @Override
        public ImageTile create(String[] data) {
            return new Ghost(Integer.parseInt(data[1]), Integer.parseInt(data[2]), "ghost");
        }
    },

    Acid("piscina_veneno"){
        @Override
        public ImageTile create(String[] data) {
            return new Acid(Integer.parseInt(data[1]), Integer.parseInt(data[2]),"piscina_veneno");
        }
    };


    private final String name;
    // guarda o nome que identifica a entidade no ficheiro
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
    // cria o objeto desta entidade
    public abstract ImageTile create(String[] data);
}
