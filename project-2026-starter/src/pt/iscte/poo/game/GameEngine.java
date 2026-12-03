package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.*;
import java.util.*;

import objects.*;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class GameEngine implements Observer {

    private static GameEngine INSTANCE = new GameEngine();
    private static final String ROOMS_DIRECTORY = "rooms";

    private Room currentRoom;
    private int lastTickProcessed = 0;
    private int plays = 0;
    private int currentLevel = 0;
    private boolean gameEnd = false;
    private String deathMessage = null;
    private long levelStartTime;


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
        levelStartTime = System.currentTimeMillis();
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
                    Point2D oldPos = player.getPosition();
                    player.move(d);

                    // se o jogador se moveu move o fantasma

                    if(!oldPos.equals(player.getPosition())){
                        moveGhosts(d.opposite());
                    }
                    currentRoom.updateRules();
                    if(!oldPos.equals(player.getPosition())){
                        plays++;
                    }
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
    private  void moveGhosts(Direction oppDirection){
        List<ImageTile> objects = new ArrayList<>(currentRoom.getObjects());
        for(ImageTile obj : objects){
            if(obj instanceof Ghost){
                ((Ghost) obj).move(oppDirection);
            }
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
            levelStartTime = System.currentTimeMillis();
            updateStatus();
            updateGUI();
        }
    }

    public void nextLevel() {
        double timeSeconds = (System.currentTimeMillis() - levelStartTime) / 1000.0; // conversao d unidades
        String completedLevel = currentRoom.getName().replace(".txt", "");
        saveLevel(completedLevel, plays, timeSeconds);


        currentLevel++;
        File nextFile = new File((ROOMS_DIRECTORY + "/room" + currentLevel + ".txt"));
        if (!nextFile.exists()) {
            gameEnd = true;
            ImageGUI.getInstance().setStatusMessage(("Vitoria, Ganhaste és um campeão!!!!!!!!!!!!!!!1"));
            showBestScores();
            return;
        }
        ImageGUI.getInstance().clearImages();
        // ler o ficheiro
        long elapsedMillis = System.currentTimeMillis() - levelStartTime;
        currentRoom = Room.readRoom2(nextFile);
        currentRoom.updateRules();
        plays = 0;
        deathMessage = null;
        levelStartTime = System.currentTimeMillis();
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
    private void saveLevel(String level, int moves, double secs) {
        File file = new File("scorer.txt");
        List<String> lines = new ArrayList<>();
        // se existir lê as linhas antigass
        if (file.exists()) {
            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    lines.add(sc.nextLine());
                }
            } catch (FileNotFoundException e) {
                System.err.println("Erro ao ler ficheiro: " + e.getMessage());
            }
        }
        lines.add(String.format("Nível: %s | Jogadas: %d | Tempo: %.2f segundos", level, moves, secs));
        // adiciona o novo registo
        try (PrintWriter pw =new PrintWriter(file)) {
            for (String line : lines) {
                pw.println(line);
            }
        } catch (IOException e) {
            System.err.println("erro ao gravar  no ficheiro: " + e.getMessage());

        }
    }
    public void showBestScores() {
        // um map para guardar o room(String) e o tempo(double) o map substitui automaticamente o valor antigo
        Map<String, Double> bestTime = new LinkedHashMap<>(); // linked pq mantem a ordem exata em que os niveis foram lidos
        String nomePlayer = ImageGUI.getInstance().askUser("Introduza o seu nome de usuario: ");
        try (Scanner sc = new Scanner(new File("scorer.txt"))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    String levelName = parts[0].replace("Nível:", "").trim(); // replace substitui o texto, neste caso nivel
                    String time = parts[2].replace("Tempo:", "").replace("segundos", "").trim().replace(",", ".");; // substitui target pelo vazio e o trim apaga espaços em branco
                    double temp = Double.parseDouble(time);
                    // se o nivel não existe ou o tempo e menor q o anterior
                    if (!bestTime.containsKey(levelName) || temp < bestTime.get(levelName)) {
                        bestTime.put(levelName, temp);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao ler recordes: " + e.getMessage());
            return;
        }
        StringBuilder sb = new StringBuilder("Melhores tempos:\n\n");
        for (String level : bestTime.keySet()) {// entryset devolve a chave e o valor guardados no mapa
            sb.append(String.format("%s : %.2f secs\n", nomePlayer, bestTime.get(level))); // String.format faz o mesmo que o printf( o printf não estáva a funcionar ns pq
        }
        ImageGUI.getInstance().showMessage("Fim de Jogo, Estatistiscas: ", sb.toString());
    }
}
