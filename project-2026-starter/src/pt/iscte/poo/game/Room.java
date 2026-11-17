package pt.iscte.poo.game;

import java.io.File;
import java.util.ArrayList;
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
////        Baba baba = new Baba(new Point2D(5, 5), nome);
//        r.addObject(baba);
//
//        r.player = baba;
//        return r;
//    }

    public Baba getPlayer() {
        return player;
    }

    public List<SimpleObject> getObjectAt (Point2D p) {
        List<SimpleObject> ObjectsAt = new ArrayList<>();
        for (ImageTile obj : objects) {
            if(obj.getPosition().equals(p)&& obj instanceof SimpleObject) {
                ObjectsAt.add((SimpleObject)obj);
            }
        }
        return ObjectsAt;
    }

    public  static Room readRoom2 (File f) {
        Room rooms = new Room();
        try {
            Scanner sc = new Scanner(f);
            String[] tempSIze = sc.nextLine().split(",");
            int mapSizeX = Integer.parseInt(tempSIze[0]);
            int mapSizeY = Integer.parseInt(tempSIze[1]);
            int y = 0;
            while (y < mapSizeY) {
                String linhaMapa = sc.nextLine();
                for (int x = 0; x < mapSizeX; x++) {
                    Point2D point = new Point2D(x, y);
                    char objetoMapa = linhaMapa.charAt(x);
                    switch (objetoMapa) {
                        case 'X':
                            String Wall = "wall";
                            rooms.addObject(new Wall(point.getX(), point.getY(), Wall));
                            break;
                        case 'x':
                            String crackedWall = "cracked-wall";
                            rooms.addObject(new CrackedWall(point.getX(), point.getY(), crackedWall));
                            break;
                        case 'g':
                            String grass = "grass";
                            rooms.addObject(new Grass(point.getX(), point.getY(), grass));
                            break;
                        case 'H':
                            String Hole = "hole";
                            rooms.addObject(new Hole(point.getX(), point.getY(), Hole));
                            break;
                        case ' ':
                            break;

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
//                    case "flag":
//                        rooms.addObject(new Flag(px,py, "Flag"));
//                        break;
//                    case "bomb":
//                        rooms.addObject(new Bomb(px,py, "Bomb"));
//                        break;

//                    case "Wordis":
//                        rooms.addObject(new WordIs(point, "WordBaba"));
//                        break;
//                    case "WordBox":
//                        rooms.addObject(new WordBox(point, "WordIs"));
//                        break;
//                    case "WordMove":
//                        rooms.addObject(new WordMove(point, "WordWin"));
//                        break;
                }
            }
                sc.close();
                return rooms;

            }catch(Exception e){
                System.out.println("Erro ao ler o ficheiro: " + e.getMessage());
            }
            return null;
        }
    }
