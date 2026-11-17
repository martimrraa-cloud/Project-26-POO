package pt.iscte.poo.game;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.Scanner;

import objects.*;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Room {

    private List<ImageTile> objects;
    private String roomName;
    private Baba player;
    private Map<EntityElement, Set<Rules>> activeRules = new HashMap<>();
//Mapa que permite guardar as regras e associas uma chave EntityElement a um valor Rules
    public Room() {
        objects = new ArrayList<>();
    }

    private void setName(String name) {
        roomName = name;
    }

    public String getName() {
        return roomName;
    }

    public void addObject(ImageTile obj) {
        objects.add(obj);
    }

    public List<ImageTile> getObjects() {
        return objects;
    }

//    public static Room readRoom(File f) {
//        Room r = new Room();
//        r.setName(f.getName());
//
//        for (int i = 0; i <= 10; i++) {
//            ImageTile dirt = new Dirt(new Point2D(i, i));
//            r.addObject(dirt);
//            ImageTile dirt2 = new Dirt(new Point2D(10 - i, i));
//            r.addObject(dirt2);
//        }
//        String nome = "Baba";

    /// /        Baba baba = new Baba(new Point2D(5, 5), nome);
//        r.addObject(baba);
//
//        r.player = baba;
//        return r;
//    }
    public Baba getPlayer() {
        return player;
    }

    public List<SimpleObject> getObjectAt(Point2D p) {
        List<SimpleObject> ObjectsAt = new ArrayList<>();
        for (ImageTile obj : objects) {
            if (obj.getPosition().equals(p) && obj instanceof SimpleObject) {
                ObjectsAt.add((SimpleObject) obj);
            }
        }
        return ObjectsAt;
    }

    public static Room readRoom2(File f) {
        Room rooms = new Room();
        try {
            Scanner sc = new Scanner(f);
            String[] tempSIze = sc.nextLine().split(",");
            int mapSizeX = Integer.parseInt(tempSIze[0]);
            int mapSizeY = Integer.parseInt(tempSIze[1]);
            for (int dy = 0; dy < mapSizeY; dy++) {
                for (int dx = 0; dx < mapSizeX; dx++) {
                    rooms.addObject(new Dirt(new Point2D(dx, dy)));
                }
            }
            int y = 0;
            while (y < mapSizeY) {
                String linhaMapa = sc.nextLine();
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
                String nome = vectorline[0];
                int px = Integer.parseInt(vectorline[1]);
                int py = Integer.parseInt(vectorline[2]);
                Point2D point = new Point2D(px, py);
                switch (nome) {
                    case "baba":
                        Direction direcao = Direction.RIGHT;
                        String nomeImagem = "baba-r";
                        switch (vectorline[3]) {
                            case "u":
                                direcao = Direction.UP;
                                nomeImagem = "baba-u";
                                break;
                            case "d":
                                direcao = Direction.DOWN;
                                nomeImagem = "baba-d";
                                break;
                            case "l":
                                direcao = Direction.LEFT;
                                nomeImagem = "baba-l";
                                break;
                            case "r":
                                direcao = Direction.RIGHT;
                                nomeImagem = "baba-r";
                                break;
                        }
                        Baba baba = new Baba(point, nomeImagem, direcao);
                        rooms.addObject(baba);
                        rooms.player = baba;
                        break;
                    case "box":
                        rooms.addObject(new Box(px, py, "box"));
                        break;
                    case "rock":
                        rooms.addObject(new Rock(px, py, "rock"));
                        break;
                    case "flag":
                        rooms.addObject(new Flag(px, py, "flag"));
                        break;
                    case "bomb":
                        rooms.addObject(new Bomb(px, py, "bomb"));
                        break;
                    case "word-is":
                        rooms.addObject(new WordIs(px, py, "wordBaba"));
                        break;
                    case "word-box":
                        rooms.addObject(new WordBox(px, py, "wordBox"));
                        break;
                    case "word-move":
                        rooms.addObject(new WordMove(px, py, "wordMove"));
                        break;
                    case "word-stop":
                        rooms.addObject(new WordMove(px, py, "wordStop"));
                        break;
                    case "word-win":
                        rooms.addObject(new WordMove(px, py, "wordWin"));
                        break;
                }
            }
            sc.close();
            rooms.setName(f.getName());
            rooms.updateRules();
            return rooms;

        } catch (Exception e) {
            System.out.println("Erro ao ler o ficheiro: " + e.getMessage());
        }
        return null;
    }
//verifica se existe uma frase (subject,is,propertie) valida e se sim adiciona a regra ao hashset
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
            activeRules.computeIfAbsent(subObj.getEntityElement(), k -> new HashSet<>())
                    .add(propObj.getRules());
        }
    }

    public boolean hasRule(EntityElement type, Rules property) {
        if (type == null) return false;
        Set<Rules> props = activeRules.get(type);
        return props != null && props.contains(property);
    }
//Apaga as regras ja existentes e adiciona novas
    public void updateRules(){
        activeRules.clear();
        for(ImageTile tileTemp: objects){
            if(tileTemp instanceof WordIs){
                Point2D posTemp = tileTemp.getPosition();
                checkPhrase(new Point2D(posTemp.getX()-1, posTemp.getY()), new Point2D(posTemp.getX()+1, posTemp.getY()));
                //Se a imageTile for a wordIs, verificar se existe alguma regra bem constituida e se sim adicionála ao mapa que contem as regras (checkFrase)
                checkPhrase(new Point2D(posTemp.getX(), posTemp.getY()-1), new Point2D(posTemp.getX(), posTemp.getY()+1));
            }
        }
    }
}