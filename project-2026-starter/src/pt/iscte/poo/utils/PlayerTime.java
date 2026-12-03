package pt.iscte.poo.utils;

public class PlayerTime implements Comparable<PlayerTime>{


    private String nome;
    private double time;
    private int moves;

    public PlayerTime(String nome,  double time, int moves) {
        this.nome = nome;
        this.time = time;
        this.moves = moves;
    }
    public String getNome() {
        return nome;
    }
    public  double getTime() {
        return time;
    }
    public int getMoves() {
        return moves;
    }

    @Override
    public int compareTo(PlayerTime player) {
        return  Double.compare(this.time, player.time) ;
    }
}
