package pt.iscte.poo.game;

import java.io.File;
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
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public class Room {

    private List<ImageTile> objects;
    private String roomName;
    private Baba player;
    private Map<EntityElement, Rules> activeRules = new HashMap<>();
    private int width;
    private int height;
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
    public void removeObject(SimpleObject obj) {
        objects.remove(obj);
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

    //       Baba baba = new Baba(new Point2D(5, 5), nome);
//        r.addObject(baba);
//
//        r.player = baba;
//        return r;
//    }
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
    public  static Room readRoom2 (File f) {
        Room rooms = new Room();
        rooms.setName(f.getName());
        try {
            Scanner sc = new Scanner(f);
            String[] tempSIze = sc.nextLine().split(",");
            int mapSizeX = Integer.parseInt(tempSIze[0]);
            int mapSizeY = Integer.parseInt(tempSIze[1]);
            rooms.width = mapSizeX;
            rooms.height = mapSizeY;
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

                EntityElement type = EntityElement.forName(nome);
                if(type != null){
                    ImageTile xobj = type.create(vectorline);
                    rooms.addObject(xobj);
                    if(xobj instanceof Baba){
                        rooms.player = (Baba) xobj; // cast para transformar a imagem num objeto
                    }
                }
            }
            sc.close();
            return rooms;

        }catch(Exception e){
            System.out.println("Erro ao ler o ficheiro: " + e.getMessage());
        }
        return null;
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


            if (activeRules.containsKey(element) && activeRules.get(element) != newRules){
                GameEngine.getInstance().restartLevel();
                return;
            }
            activeRules.put(element,newRules);
        }
    }
    // verifica se dentro do Hashmap existe uma regra para aquele objeto
    public boolean hasRule(EntityElement type, Rules property) {
       return type != null && activeRules.get(type) == property;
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
    //devolve true ou false consoante o facto do objeto na posição do player possuir uma regra win ou não
    public boolean isWin(){
        if (player == null) return false;
        for (SimpleObject obj : getObjectAt(player.getPosition())) {
            if (obj.hasRule(Rules.WIN)) {
                return true;
            }
        }
        return false;
        }
        //funcao para usar no ghost porque estava a sair da grelha cm o isWithinBounds
        public boolean inInside(Point2D p){
        return p.getX() >= 0 && p.getX() < width && p.getY() >= 0 && p.getY() < height;
        }
}