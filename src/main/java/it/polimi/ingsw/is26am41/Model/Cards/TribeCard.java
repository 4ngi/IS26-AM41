package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public abstract class TribeCard implements TribeCardInterface {
    private final Era era;
    private final int id;

    public TribeCard(int id, Era era) {
        this.id = id;
        this.era = era;
    }

    @Override
    public Era getEra() {
        return era;
    }
    public int getId(){return id; }
}
