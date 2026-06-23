package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

/**
 * Base implementation for cards that belong to the tribe deck.
 */
public abstract class TribeCard implements TribeCardInterface {
    private final Era era;
    private final int id;

    /**
     * Creates a tribe card with its identifier and era.
     *
     * @param id the identifier of the card
     * @param era the era of the card
     */
    public TribeCard(int id, Era era) {
        this.id = id;
        this.era = era;
    }

    /**
     * Returns the era of this card.
     *
     * @return the card era
     */
    @Override
    public Era getEra() {
        return era;
    }
    /**
     * Returns the identifier of this card.
     *
     * @return the card identifier
     */
    public int getId(){return id; }
}
