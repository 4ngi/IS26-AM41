package it.polimi.ingsw.is26am41.Cards;

public abstract class TribeCard implements TribeCardInterface {
    private Era era;
    private int id;

    @Override
    public Era getEra() {
        return era;
    }
}
