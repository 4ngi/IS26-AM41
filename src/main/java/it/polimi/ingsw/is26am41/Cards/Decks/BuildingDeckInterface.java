package it.polimi.ingsw.is26am41.Cards.Decks;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Enums.Era;

import java.util.ArrayList;

public interface BuildingDeckInterface {
    ArrayList<BuildingCardInterface> revealEra(Era era);
}
