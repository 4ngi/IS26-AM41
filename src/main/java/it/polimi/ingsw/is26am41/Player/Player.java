package it.polimi.ingsw.is26am41.Player;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext;

public class Player implements PlayerInterface {

    private final String nickname;
    private final Totem totem;
    private int food;
    private int PP;
    private final MyTribeInterface tribe;
    private final BuildingContext buildingContext = new BuildingContext();

    public Player(String nickname, Totem totem) {
        this.nickname = nickname;
        this.totem    = totem;
        this.food     = 0;
        this.PP       = 0;
        this.tribe    = new MyTribe();
    }

    @Override
    public String getNickname() {
        return nickname;
    }

    @Override
    public Totem getTotem() {
        return totem;
    }

    @Override
    public void addFood(int amount) {
        this.food = Math.max(0, this.food + amount);
    }

    @Override
    public void addPP(int amount) {
        this.PP += amount;
    }

    @Override
    public boolean canAfford(int cost) {
        return this.food >= cost;
    }

    @Override
    public int getFood() {
        return food;
    }

    @Override
    public int getPP() {
        return PP;
    }

    @Override
    public MyTribeInterface getTribe() {
        return tribe;
    }

    @Override
    public BuildingContext getBContext() {
        return buildingContext;
    }
}