package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Enums.Era;

public abstract class TribeCard implements TribeCardInterface {
    private final Era era;
    private final int id;
    private final int minPlayers;

    public TribeCard(int id, Era era, int minPlayers) {
        this.id = id;
        this.era = era;
        this.minPlayers = minPlayers;
    }

    @Override
    public Era getEra() {
        return era;
    }
    public int getMinPlayers() { return minPlayers; }
    public int getId(){return id; }
}
