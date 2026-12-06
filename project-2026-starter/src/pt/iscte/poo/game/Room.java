package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Scanner;

import Interfaces.PropertiesObject;
import Interfaces.SubjectObject;
import objects.*;
import pt.iscte.poo.game.Enumerados.EntityElement;
import pt.iscte.poo.game.Enumerados.MapElement;
import pt.iscte.poo.game.Enumerados.Rules;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public class Room {

    private List<ImageTile> objects;
    private String roomName;
    private Baba player;
    //estrutura de dados sugerida por ia permite associar um objeto a uma regra, facilita a proibicao da existencia de duas regras simultaneas num objeto
    private Map<EntityElement, Rules> activeRules = new HashMap<>();
    private int width;
    private int height;

    //Mapa que permite guardar as regras e associas uma chave EntityElement a um valor Rules
    public Room() {
        objects = new ArrayList<>();

    }
    // altera o nome da sala
    private void setName(String name) {
        roomName = name;
    }
    // devolve o nome da sala
    public String getName() {
        return roomName;
    }
    // adiciona um objeto a sala
    public void addObject(ImageTile obj) {
        objects.add(obj);
    }
    // remove um objeto da sala
    public void removeObject(SimpleObject obj) {
        objects.remove(obj);
    }


    public List<ImageTile> getObjects() {
        return objects;
    }

    public Baba getPlayer() {
        return player;
    }

    //Percorre a lista objects que contem todos os objetos do mapa e devolve uma lista de SimpleObjects
    public List<SimpleObject> getObjectAt(Point2D p) {
        List<SimpleObject> ObjectsAt = new ArrayList<>();
        for (ImageTile obj : objects) {
            if (obj.getPosition().equals(p) && obj instanceof SimpleObject) {
                ObjectsAt.add((SimpleObject) obj);
            }
        }
        return ObjectsAt;
    }

    //lê com um scanner o ficheiro de texto room e cria uma sala consoante o seu conteudo
    //Tratamento de excecoes teve o auxilio de IA
    public static Room readRoom2(File f) throws FileNotFoundException {
        Room rooms = new Room();
        rooms.setName(f.getName());
        try (Scanner sc = new Scanner(f)) {
            if (!sc.hasNextLine()) {
                throw new IllegalArgumentException("O ficheiro está vazio" + f.getName());
            }
            String[] tempSize = sc.nextLine().trim().split(",");
            if (tempSize.length != 2) {
                throw new IllegalArgumentException("Dimenções invalidas" + f.getName());
            }
            int mapSizeX;
            int mapSizeY;

            try {
                mapSizeX = Integer.parseInt(tempSize[0].trim());
                mapSizeY = Integer.parseInt(tempSize[1].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Dimensões não numéricas em " + f.getName());
            }

            if (mapSizeX <= 0 || mapSizeY <= 0) {
                throw new IllegalArgumentException("As dimensões do mapa têm de ser positivas em " + f.getName());
            }

            rooms.width = mapSizeX;
            rooms.height = mapSizeY;
            for (int dy = 0; dy < mapSizeY; dy++) {
                for (int dx = 0; dx < mapSizeX; dx++) {
                    rooms.addObject(new Dirt(new Point2D(dx, dy)));
                }
            }
            int y = 0;
            while (y < mapSizeY) {
                if (!sc.hasNextLine()) {
                    throw new IllegalArgumentException(
                            "Faltam linhas na grelha de " + f.getName() + " (esperadas: " + mapSizeY + ", lidas: " + y + ")."
                    );
                }
                String linhaMapa = sc.nextLine();
                if (linhaMapa.length() != mapSizeX) {
                    throw new IllegalArgumentException(
                            "Largura inválida na linha " + y + " de " + f.getName() +
                                    " (esperado: " + mapSizeX + ", encontrado: " + linhaMapa.length() + ")."
                    );
                }
                for (int x = 0; x < mapSizeX; x++) {
                    Point2D point = new Point2D(x, y);
                    char objetoMapa = linhaMapa.charAt(x);

                    MapElement tipeElement = MapElement.forSymbol(objetoMapa);
                    if (tipeElement != null) {
                        rooms.addObject(tipeElement.create(point));
                    }
                }
                y++;
            }
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] vectorline = line.split(",");
                if (vectorline.length < 3) {
                    throw new IllegalArgumentException("Linha de entidade incompleta em " + f.getName() + ": " + line);
                }
                String nome = vectorline[0];
                EntityElement type = EntityElement.forName(nome);
                if(type == null) {
                    throw new IllegalArgumentException("Tipo de entidade desconhecida em " + f.getName() + ": " + line);
                }
                try {
                    int entX = Integer.parseInt(vectorline[1].trim());
                    int entY = Integer.parseInt(vectorline[2].trim());
                    if (entX < 0 || entX >= mapSizeX || entY < 0 || entY >= mapSizeY) {
                        throw new IllegalArgumentException("Coordenadas fora dos limites para '" + nome + "' em " + f.getName());
                    }
                    ImageTile xobj = type.create(vectorline);
                    rooms.addObject(xobj);
                    if (xobj instanceof Baba) {
                        rooms.player = (Baba) xobj; // cast para transformar a imagem num objeto
                    }
                }catch (NumberFormatException e){
                    throw new IllegalArgumentException("Coordenadas não numéricas na linha '" + line + "' em " + f.getName());
                }
            }

            if (rooms.player == null) {
                throw new IllegalArgumentException("O mapa " + f.getName() + " não contém nenhum jogador (Baba).");
            }
            return rooms;

        }
    }

    //verifica se existe uma frase (subject,is,propertie) valida e se sim adiciona a regra ao hashmap
    private void checkPhrase(Point2D positionSubject, Point2D positionPropertie) {
        SubjectObject subObj = null;
        PropertiesObject propObj = null;

        for (SimpleObject objTemp : getObjectAt(positionSubject)) {
            if (objTemp instanceof SubjectObject) {
                subObj = (SubjectObject) objTemp;
            }
        }

        for (SimpleObject objTemp : getObjectAt(positionPropertie)) {
            if (objTemp instanceof PropertiesObject) {
                propObj = (PropertiesObject) objTemp;
            }
        }

        if (propObj != null && subObj != null) {
            EntityElement element = subObj.getEntityElement();
            Rules newRules = propObj.getRules();


            if (activeRules.containsKey(element) && activeRules.get(element) != newRules) {
                GameEngine.getInstance().restartLevel();
                return;
            }
            activeRules.put(element, newRules);
        }
    }

    // verifica se dentro do Hashmap existe uma regra para aquele objeto
    public boolean hasRule(EntityElement type, Rules property) {
        return type != null && activeRules.get(type) == property;
    }

    //Apaga as regras ja existentes e adiciona novas
    public void updateRules() {
        activeRules.clear();
        for (ImageTile tileTemp : objects) {
            if (tileTemp instanceof WordIs) {
                Point2D posTemp = tileTemp.getPosition();
                checkPhrase(new Point2D(posTemp.getX() - 1, posTemp.getY()), new Point2D(posTemp.getX() + 1, posTemp.getY()));
                //Se a imageTile for a wordIs, verificar se existe alguma regra bem constituida e se sim adicionála ao mapa que contem as regras (checkFrase)
                checkPhrase(new Point2D(posTemp.getX(), posTemp.getY() - 1), new Point2D(posTemp.getX(), posTemp.getY() + 1));
            }
        }
    }

    //devolve true ou false consoante o facto do objeto na posição do player possuir uma regra win ou não
    public boolean isWin() {
        if (player == null) return false;
        for (SimpleObject obj : getObjectAt(player.getPosition())) {
            if (obj.hasRule(Rules.WIN)) {
                return true;
            }
        }
        return false;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}