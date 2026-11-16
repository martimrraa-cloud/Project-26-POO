package pt.iscte.poo.game;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import objects.*;
import pt.iscte.poo.gui.ImageTile;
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

    public static Room readRoom(File f) {
        Room r = new Room();
        r.setName(f.getName());

        for (int i = 0; i <= 10; i++) {
            ImageTile dirt = new Dirt(new Point2D(i, i));
            r.addObject(dirt);
            ImageTile dirt2 = new Dirt(new Point2D(10 - i, i));
            r.addObject(dirt2);
        }
        String nome = "Baba";
        Baba baba = new Baba(new Point2D(5, 5), nome);
        r.addObject(baba);

        r.player = baba;
        return r;
    }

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

    public Room readRoom2 (File f) {
        try{
            Scanner sc = new Scanner(f);
            String[] tempSIze = sc.nextLine().split(",");
            int mapSizeX=Integer.parseInt(tempSIze[0]);
            int mapSizeY=Integer.parseInt(tempSIze[1]);
            int y = 0;
            while(y <= mapSizeY) {
                for (int x = 0; x< mapSizeX; x++) {
                    Point2D point = new Point2D(x,y);
                    String linhaMapa =  sc.nextLine();
                    char objetoMapa = linhaMapa.charAt(x);
                    switch (objetoMapa) {
                        case 'X':
                            String Wall = "X";
                            this.objects.add(new Wall(point.getX(), point.getY(), Wall));
                            break;
                        case 'x':
                            String crackedWall = "x";
                            this.objects.add(new CrackedWall(point.getX(), point.getY(),crackedWall));
                            break;
                        case 'g':
                            String grass = "g";
                            this.objects.add(new Grass(point.getX(), point.getY(),grass ));
                            break;
                        case 'H':
                            String Hole = "H";
                            this.objects.add(new Hole(point.getX(), point.getY(),Hole ));
                            break;
                        case ' ':
                            break;

                    }
                }
                y++;
            }
            sc.close();
        }catch(Exception e){
            System.out.println("Erro ao ler o ficheiro: " + e.getMessage());
        }
        return null;
    }

}