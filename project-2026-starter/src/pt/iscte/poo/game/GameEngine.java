package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import objects.Baba;
import objects.Bomb;
import objects.Egg;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;

public class GameEngine implements Observer {

    private static GameEngine INSTANCE = new GameEngine();
    private static final String ROOMS_DIRECTORY = "rooms";

    private Room currentRoom;
    private int lastTickProcessed = 0;
    private int plays = 0;
    private int currentLevel = 0;
    private boolean gameEnd = false;
    private String deathMessage = null;
    public void updateStatus() {
        if (currentRoom != null) {
            if (deathMessage != null) {
                ImageGUI.getInstance().setStatusMessage(deathMessage + " | Carrega em 'R' para reiniciar.");
            } else {
                String level = currentRoom.getName().replace(".txt", "");
                String message = "Nível: " + level + " | Jogadas: " + plays;
                ImageGUI.getInstance().setStatusMessage(message);
            }
        }
    }

    private GameEngine() {
        currentRoom = Room.readRoom2(new File(ROOMS_DIRECTORY + "/room0.txt"));
        currentRoom.updateRules();
        updateStatus();
        updateGUI();
    }

    public static GameEngine getInstance() {
        return INSTANCE;
    }

    @Override
    public void update(Observed source) {

        if (ImageGUI.getInstance().wasKeyPressed()) {
            int k = ImageGUI.getInstance().keyPressed(); // carregou em alguma tecla

            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN) { // devolve o codigo numerico
                Direction d = Direction.directionFor(k);
                Baba player = getPlayer();
                if (player != null && player.alive()) {
                    player.move(d);
                    currentRoom.updateRules();
                    plays++;
                    updateStatus();
                    updateGUI();
                    if (currentRoom.isWin()) {
                        nextLevel();
                    }
                }

            } else if (k == KeyEvent.VK_R) { // verifica se a tecla r foi usada
                restartLevel();
            }
        }


        startBomb();
        ImageGUI.getInstance().update();
    }

    private void processTick() {
        lastTickProcessed++;
        if (currentRoom != null) {
            List<ImageTile> objects = new ArrayList<>(currentRoom.getObjects());
            for (ImageTile obj : objects) {
                if (obj instanceof Bomb) {
                    ((Bomb) obj).tick(); // reduz o contador
                }
                else if(obj instanceof Egg){
                    ((Egg) obj).tick();
                }
            }
        }
    }

    public void startBomb() {
        int t = ImageGUI.getInstance().getTicks();
        while (lastTickProcessed < t) {
            processTick();
        }

    }

    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI.getInstance().clearImages();
            ImageGUI.getInstance().addImages(currentRoom.getObjects());
        }
    }


    public Baba getPlayer() {
        return currentRoom.getPlayer();
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void restartLevel() {
        if (currentRoom != null) {
            currentRoom = Room.readRoom2(new File(ROOMS_DIRECTORY + "/" + currentRoom.getName()));
            currentRoom.updateRules();
            plays = 0;
            deathMessage = null;
            updateStatus();
            updateGUI();
        }
    }

    public void nextLevel() {
        currentLevel++;
        File nextFile = new File((ROOMS_DIRECTORY + "/room" + currentLevel + ".txt"));
        if (!nextFile.exists()) {
            gameEnd = true;
            ImageGUI.getInstance().setStatusMessage(("Vitoria, Ganhaste és um campeão!!!!!!!!!!!!!!!111111111111111"));
            return;
        }
        ImageGUI.getInstance().clearImages();
        // ler o ficheiro
        currentRoom = Room.readRoom2(nextFile);
        currentRoom.updateRules();
        plays = 0;
        // desenhear os novos objts
        updateStatus();
        updateGUI();
        ImageGUI.getInstance().update();
    }
    public void setDeathMessage(String reason) {
        this.deathMessage = reason;
        updateStatus();
        updateGUI();
    }

}
