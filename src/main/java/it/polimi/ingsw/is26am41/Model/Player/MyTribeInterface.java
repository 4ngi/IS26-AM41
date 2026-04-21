package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;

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

    void addBuilding(BuildingInterface building);

    int getTotCount();

    int getCountByType(CharacterType type);

    int getHunterCount();

    int getArtistCount();

    int getInventorCount();

    int getDistinctInventorIconCount();

    int[] getInventorIconCounts();                              //Element j contains the number of Inventor cards with icon type j.;

    int getShamanCount();

    int getShamanStars();

    int getGathererCount();

    int getGatherersDiscount();

    int getBuilderCount();

    int getBuildersDiscount();

    int getBuildersPP();

    ArrayList<BuildingInterface> getBuildings();

    int getFinalPP();

    // building context functions
    void addAddedValue (MyTribe.AddedValue av);
    boolean hasAddedValue(MyTribe.AddedValue av);
    void addSusDiscount(int i);
    int getSusDiscount();
    void setCurrentSlot(TurnOrderSlotInterface slot);
    TurnOrderSlotInterface getCurrentSlot();
}
