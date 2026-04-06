package it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Player.Totem;

/**
 * fake di PlayerInterface
 * ho setFood() e setPP() che la classe Player reale non ha.
 * Usa FakeMyTribe
 */
public class FakePlayer implements PlayerInterface {

    private int food = 0;
    private int pp   = 0;
    private final FakeMyTribe tribe;
    private final BuildingContext bContext = new BuildingContext();

    public FakePlayer() {
        this.tribe = new FakeMyTribe();
    }

    public FakePlayer(FakeMyTribe tribe) {
        this.tribe = tribe;
    }

    public void setFood(int food) { this.food = food; }

    public void setPP(int pp) { this.pp = pp; }

    public FakeMyTribe getFakeTribe() { return tribe; }

    // ── PlayerInterface ───────────────────────────────────────────────────────
    @Override public void addFood(int amount) { this.food = Math.max(0, this.food + amount); }
    @Override public void addPP(int amount)   { this.pp += amount; }
    @Override public int  getFood()           { return food; }
    @Override public int  getPP()             { return pp; }
    @Override public boolean canAfford(int cost) { return food >= cost; }
    @Override public MyTribeInterface getTribe()  { return tribe; }
    @Override public BuildingContext getBContext() { return bContext; }
    @Override public String getNickname() { return "TestPlayer"; }
    @Override public Totem getTotem()     { return null; }
}

