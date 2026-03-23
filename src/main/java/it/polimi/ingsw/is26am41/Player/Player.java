package it.polimi.ingsw.is26am41.Player;

public class Player {

    private final String nickname;
    private final Totem totem;
    private int food;
    private int PP;
    private final MyTribe tribe;

    public Player(String nickname, Totem totem) {
        this.nickname = nickname;
        this.totem    = totem;
        this.food     = 0;
        this.PP       = 0;
        this.tribe    = new MyTribe();
    }

    public String getNickname() {
        return nickname;
    }

    public Totem getTotem() {
        return totem;
    }

    public void addFood(int amount) {
        this.food = Math.max(0, this.food + amount);
    }

    public void addPP(int amount) {
        this.PP += amount;
    }

    public boolean canAfford(int cost) {
        return this.food >= cost;
    }

    public int getFood() {
        return food;
    }

    public int getPP() {
        return PP;
    }

    public MyTribe getTribe() {
        return tribe;
    }
}