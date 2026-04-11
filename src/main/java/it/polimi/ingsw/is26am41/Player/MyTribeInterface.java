package it.polimi.ingsw.is26am41.Player;

import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterType;
import it.polimi.ingsw.is26am41.Cards.Characters.InventorIconType;

import java.util.ArrayList;

public interface MyTribeInterface {
    void incrementTotCount();

    void incrementHunterCount();

    void incrementArtistCount();

    void addInventorIcon(InventorIconType iconType);

    void incrementShamanCount();

    void addShamanStars(int stars);

    void incrementGathererCount();

    void incrementBuilderCount();

    void addBuildersDiscount(int discount);

    void addBuildersPP(int pp);

    void addBuilding(BuildingCardInterface building);

    int getTotCount();

    int getCountByType(CharacterType type);

    int getHunterCount();

    int getArtistCount();

    int getInventorCount();

    int getDistinctInventorIconCount();

    int[] getInventorIconCounts()     ;                              //Element j contains the number of Inventor cards with icon type j.;

    int getShamanCount();

    int getShamanStars();

    int getGathererCount();

    int getGatherersDiscount();

    int getBuilderCount();

    int getBuildersDiscount();

    int getBuildersPP();

    ArrayList<BuildingCardInterface> getBuildings();

    int getFinalPP();
}
