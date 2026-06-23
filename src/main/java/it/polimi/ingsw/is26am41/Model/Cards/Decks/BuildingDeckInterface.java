package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;



/**
 * Defines the operations available on the building deck.
 */
public interface BuildingDeckInterface {
    /**
     * Returns the building cards available for the specified era.
     *
     * @param era the era to reveal
     * @return the building cards for the specified era
     */
    ArrayList<BuildingInterface> revealEra(Era era);
}