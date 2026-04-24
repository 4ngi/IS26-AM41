package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;


public interface BuildingDeckInterface {
    ArrayList<BuildingInterface> revealEra(Era era);
}