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
    private boolean loadRoom(File file) {
        try {
            currentRoom = Room.readRoom2(file);
            currentRoom.updateRules();
            plays = 0;
            deathMessage = null;
            updateStatus();
            updateGUI();
            return true;
        } catch (FileNotFoundException | IllegalArgumentException e) {
            ImageGUI.getInstance().showMessage("Erro ao carregar mapa", e.getMessage());
            System.err.println("Erro ao ler o ficheiro: " + e.getMessage());
            return false;
        }
    }

    private GameEngine() {
        if (!loadRoom(new File(ROOMS_DIRECTORY + "/room0.txt"))) {
            System.exit(0);
        }
        gameStartTime = System.currentTimeMillis();

    }

    public static GameEngine getInstance() {
        return INSTANCE;
    }

    // a cada clik de tecla dá update ao mapa atualizando todos os objetos (player, ghost, bomb) e atualiza as regras
    //verifica vitoria
    @Override
    public void update(Observed source) {
        if (currentRoom == null) {
            return;
        }

        if (!gameEnd && ImageGUI.getInstance().wasKeyPressed()) {
            int k = ImageGUI.getInstance().keyPressed(); // carregou em alguma tecla

            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN) { // devolve o codigo numerico
                Direction d = Direction.directionFor(k);
                Baba player = getPlayer();
                if (player != null && player.alive()) {
                    Point2D oldPos = player.getPosition();
                    player.move(d);
                    if (currentRoom.getPlayer() != player) {
                        totalPlays++;
                        ImageGUI.getInstance().update();
                        return;
                    }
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
            if (deathMessage == null && !gameEnd) {
                showTime = (System.currentTimeMillis() - gameStartTime) / 1000.0;
                String level = currentRoom.getName().replace(".txt", "");
                String message = "Nível: " + level + " | Jogadas: " + plays + " | Tempo: " + showTime;
                ImageGUI.getInstance().setStatusMessage(message);
            }
        }
    }

    // inicia a bomba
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
        if (currentRoom == null) {
            return null;
        }
        return currentRoom.getPlayer();
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    // dá restart ao nivel
    public void restartLevel() {
        if (currentRoom != null) {
            loadRoom(new File(ROOMS_DIRECTORY+"/"+currentRoom.getName()));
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
            //no caso de nomes vazios substituir por "Anónimo" e no caso de "|" por "" .
            if (nomePlayer == null || nomePlayer.trim().isEmpty()) {
                nomePlayer = "Anónimo";
            } else {
                nomePlayer = nomePlayer.replace("|", "").trim();
            }
            saveInfoRun(nomePlayer, totalPlays, timeSeconds);

            // metodo mo gameEngine grava o nome, as jogadase o tempo no ficheiro


            showBestScores();
            System.exit(0);
            return;
        }
        // O ficheiro do proximo nível existe enato arrega com tratamento de excecoes
        if (!loadRoom(nextFile)) {
            gameEnd = true;
        }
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
        // se existir le as linhas antigass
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
               //verifica de a linha nao é vazia
                if (line.trim().isEmpty()) {
                    continue;
                }
                //tenta adicionar uma linha se nao der manda excecao
                try {
                    listTimes.add(verifyFileSintax(line));
                } catch (IllegalArgumentException e) {
                    System.err.println("Linha ignorada no scorer.txt: " + e.getMessage());
                }

            }

        } catch (FileNotFoundException e) {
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

    //trata excessoes possiveis na leitura do ficheiro scorer.txt
    private PlayerTime verifyFileSintax(String playerInfo) throws IllegalArgumentException {
        String[] parts = playerInfo.split("\\|"); // utiliza-se \\ para que o java intreprete | como um caracter literal
        if (parts.length != 3) {
            throw new IllegalArgumentException("Sintax Invalida de ficheiro");
        }

        String playerName = parts[0].trim();
        String moves = parts[1].trim();
        String time = parts[2].trim();

        if (!playerName.startsWith("Jogador:") || !moves.startsWith("Jogadas:") || !time.startsWith("Tempo:") || !time.endsWith("segundos")) {
            throw new IllegalArgumentException("Sintax Invalida de ficheiro");
        }

        try {
            playerName = playerName.replace("Jogador:", "").trim();
            if (playerName.isEmpty()) {
                throw new IllegalArgumentException("Player sem nome");
            }
            moves = moves.replace("Jogadas:", "").trim();
            time = time.replace("Tempo:", "").replace("segundos", "").trim().replace(",", ".");
            int movesTotal = Integer.parseInt(moves);
            double temp = Double.parseDouble(time);

            if ((movesTotal < 0) || (temp < 0)) {
                throw new IllegalArgumentException("Sintax Invalida de ficheiro");
            }
            return new PlayerTime(playerName, temp, movesTotal);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sintax Invalida de ficheiro");
        }
    }
}
