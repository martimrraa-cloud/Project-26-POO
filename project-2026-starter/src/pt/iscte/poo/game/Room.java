package pt.iscte.poo.game;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import objects.Baba;
import objects.Dirt;
import objects.SimpleObject;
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

        Baba baba = new Baba(new Point2D(5, 5));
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
            int counter = 1;
            while(counter <= mapSizeY) {
                for (int i = 0; i< mapSizeX; i++) {
                    String linhaMapa =  sc.nextLine();
                    char objetoMapa = linhaMapa.charAt(i);
                    switch (objetoMapa) {
                        case 'X':
                            this.objects.add(new Wall(poit2d));
                            break;
                        case 'x':
                            this.objects.add(new CrackedWall(point2d));
                            break;
                        case 'g':
                            this.objects.add(new Grass(point2d));
                            break;
                        case 'H':
                            this.objects.add(new Hole(point2d));
                            break;
                        case ' ':
                            this.objects.add(new )

                    }
                }
            }
        }catch(Exception e){

        }
    }

}