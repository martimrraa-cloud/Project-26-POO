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
import pt.iscte.poo.utils.PlayerTime;
import pt.iscte.poo.utils.Point2D;

public class GameEngine implements Observer {

    private static GameEngine INSTANCE = new GameEngine();
    private static final String ROOMS_DIRECTORY = "rooms";

    private Room currentRoom;
    private int lastTickProcessed = 0;
    private int plays = 0;
    private int totalPlays = 0; // acumula jogadas de todos os niveis
    private int currentLevel = 0;
    private boolean gameEnd = false;
    private String deathMessage = null;
    private long levelStartTime;
    private long gameStartTime; // guarda o inicio do jogo completo
    private double showTime;

    //se houver sala e morte do baba cria um popUp
    public void updateStatus() {
        if (currentRoom != null) {
            if (deathMessage != null) {
                ImageGUI.getInstance().setStatusMessage(deathMessage + " | Carrega em 'R' para reiniciar.");
            }
        }
    }

    private GameEngine() {
        currentRoom = Room.readRoom2(new File(ROOMS_DIRECTORY + "/room0.txt"));
        currentRoom.updateRules();
        gameStartTime = System.currentTimeMillis();
        updateStatus();
        updateGUI();
    }

    public static GameEngine getInstance() {
        return INSTANCE;
    }

    @Override
    public void update(Observed source) {

        if (!gameEnd && ImageGUI.getInstance().wasKeyPressed()) {
            int k = ImageGUI.getInstance().keyPressed(); // carregou em alguma tecla

            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN) { // devolve o codigo numerico
                Direction d = Direction.directionFor(k);
                Baba player = getPlayer();
                if (player != null && player.alive()) {
                    Point2D oldPos = player.getPosition();
                    player.move(d);

                    // se o jogador se moveu move o fantasma

                    if (!oldPos.equals(player.getPosition())) {
                        moveGhosts(d.opposite());
                    }
                    currentRoom.updateRules();
                    if (!oldPos.equals(player.getPosition())) {
                        plays++;
                        totalPlays++;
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

    // dita o que acontece em cada tick
    // em caso de bomba ou egg chama a respetivas funcoes tick()
    //faz com que o cabecalho no canto superior esquerdo seja atualizado tick a tick em vez de update em update
    private void processTick() {
        lastTickProcessed++;
        if (currentRoom != null) {
            List<ImageTile> objects = new ArrayList<>(currentRoom.getObjects());
            for (ImageTile obj : objects) {
                if (obj instanceof Bomb) {
                    ((Bomb) obj).tick(); // reduz o contador
                } else if (obj instanceof Egg) {
                    ((Egg) obj).tick();
                }
            }
            showTime = (System.currentTimeMillis() - gameStartTime) / 1000.0;
            String level = currentRoom.getName().replace(".txt", "");
            String message = "Nível: " + level + " | Jogadas: " + plays + " | Tempo: " + showTime;
            ImageGUI.getInstance().setStatusMessage(message);

        }
    }


    public void startBomb() {
        int t = ImageGUI.getInstance().getTicks();
        while (lastTickProcessed < t) {
            processTick();
        }

    }
     // se existir um ghost na sala move-o
    private void moveGhosts(Direction oppDirection) {
        List<ImageTile> objects = new ArrayList<>(currentRoom.getObjects());
        for (ImageTile obj : objects) {
            if (obj instanceof Ghost) {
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
            updateStatus();
            updateGUI();
        }
    }

    public void nextLevel() {
        if (gameEnd) {
            return;
        }
        double timeSeconds = (System.currentTimeMillis() - gameStartTime) / 1000.0; // conversao d unidades
        currentLevel++;
        File nextFile = new File((ROOMS_DIRECTORY + "/room" + currentLevel + ".txt"));
        if (!nextFile.exists()) {
            gameEnd = true;
            ImageGUI.getInstance().setStatusMessage(("Vitoria, Ganhaste és um campeão!!!!!!!!!!!!!!!1"));
            String nomePlayer = ImageGUI.getInstance().askUser("Introduza o nome do jogador:");
            saveInfoRun(nomePlayer, totalPlays, timeSeconds);
            showBestScores();
            System.exit(0);
            return;

        }
        ImageGUI.getInstance().clearImages();
        // ler o ficheiro
        currentRoom = Room.readRoom2(nextFile);
        currentRoom.updateRules();
        plays = 0;
        deathMessage = null;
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

    //guarda no fichero scorer.txt a informacao de uma jogada
    private void saveInfoRun(String playerName, int moves, double secs) {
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
        lines.add(String.format("Jogador: %s | Jogadas: %d | Tempo: %.2f segundos", playerName, moves, secs));
        // adiciona o novo registo
        try (PrintWriter pw = new PrintWriter(file)) {
            for (String line : lines) {
                pw.println(line);
            }
        } catch (IOException e) {
            System.err.println("erro ao gravar  no ficheiro: " + e.getMessage());

        }
    }

    // esta funcao le o ficheiro scorer.txt, completa a lista listTimes com todos os tempos dos jogadores (PlayerTimes), ordena a lista e de seguida cria uma string com o top 10 tempos
    public void showBestScores() {
        List<PlayerTime> listTimes = new ArrayList<>();
        File file = new File("scorer.txt");
        if (!file.exists()) {
            return;
        }
        try (Scanner sc = new Scanner(new File("scorer.txt"))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split("\\|"); // utiliza-se \\ para que o java intreprete | como um caracter literal
                if (parts.length >= 3) {
                    String playerName = parts[0].replace("Jogador:", "").trim(); // replace substitui o texto, neste caso nivel
                    String moves = parts[1].replace("Jogadas:", "").trim();
                    String time = parts[2].replace("Tempo:", "").replace("segundos", "").trim().replace(",", ".");
                    ; // substitui target pelo vazio e o trim apaga espaços em branco
                    int movesTotal = Integer.parseInt(moves);
                    double temp = Double.parseDouble(time);
                    listTimes.add(new PlayerTime(playerName, temp, movesTotal));
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao ler recordes: " + e.getMessage());
            return;
        }
        Collections.sort(listTimes);

        StringBuilder sb = new StringBuilder("Melhores tempos:\n\n"); //sugestao de ia
        int limit = Math.min(10, listTimes.size());
        for (int i = 0; i < limit; i++) {
            PlayerTime pt = listTimes.get(i);
            sb.append(String.format("%d. %s : %.2f secs (%d jogadas)\n", i + 1, pt.getNome(), pt.getTime(), pt.getMoves())); // String.format faz o mesmo que o printf( o printf não estáva a funcionar ns pq
        }
        ImageGUI.getInstance().showMessage("Fim de Jogo, Estatistiscas: ", sb.toString());
    }
}
