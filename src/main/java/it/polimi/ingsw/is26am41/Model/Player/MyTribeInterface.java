package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;

import java.util.ArrayList;


/**
 * Defines the operations available for managing a player's tribe.
 */
public interface MyTribeInterface {
    /**
     * Increments the number of collected totems.
     */
    void incrementTotCount();

    /**
     * Increments the number of hunters in the tribe.
     */
    void incrementHunterCount();

    /**
     * Increments the number of artists in the tribe.
     */
    void incrementArtistCount();

    /**
     * Adds an inventor icon to the tribe.
     *
     * @param iconType the inventor icon type to add
     */
    void addInventorIcon(InventorIconType iconType);

    /**
     * Increments the number of shamans in the tribe.
     */
    void incrementShamanCount();

    /**
     * Adds shaman stars to the tribe.
     *
     * @param stars the number of stars to add
     */
    void addShamanStars(int stars);

    /**
     * Increments the number of gatherers in the tribe.
     */
    void incrementGathererCount();

    /**
     * Increments the number of builders in the tribe.
     */
    void incrementBuilderCount();

    /**
     * Adds a building discount granted by builders.
     *
     * @param discount the discount to add
     */
    void addBuildersDiscount(int discount);

    /**
     * Adds population points granted by builders.
     *
     * @param pp the population points to add
     */
    void addBuildersPP(int pp);

    /**
     * Adds a building to the tribe.
     *
     * @param building the building to add
     */
    void addBuilding(BuildingInterface building);

    /**
     * Returns the number of collected totems.
     *
     * @return the totem count
     */
    int getTotCount();

    /**
     * Returns the number of characters of the specified type.
     *
     * @param type the character type
     * @return the number of characters of that type
     */
    int getCountByType(CharacterType type);

    /**
     * Returns the number of hunters in the tribe.
     *
     * @return the hunter count
     */
    int getHunterCount();

    /**
     * Returns the number of artists in the tribe.
     *
     * @return the artist count
     */
    int getArtistCount();

    /**
     * Returns the number of inventors in the tribe.
     *
     * @return the inventor count
     */
    int getInventorCount();

    /**
     * Returns the number of distinct inventor icon types owned by the tribe.
     *
     * @return the number of distinct inventor icon types
     */
    int getDistinctInventorIconCount();

    /**
     * Returns the count of inventor cards for each inventor icon type.
     *
     * @return the inventor icon count array
     */
    int[] getInventorIconCounts();                              //Element j contains the number of Inventor cards with icon type j.;

    /**
     * Returns the number of shamans in the tribe.
     *
     * @return the shaman count
     */
    int getShamanCount();

    /**
     * Returns the number of shaman stars owned by the tribe.
     *
     * @return the shaman star count
     */
    int getShamanStars();

    /**
     * Returns the number of gatherers in the tribe.
     *
     * @return the gatherer count
     */
    int getGathererCount();

    /**
     * Returns the food discount granted by gatherers.
     *
     * @return the gatherers discount
     */
    int getGatherersDiscount();

    /**
     * Returns the number of builders in the tribe.
     *
     * @return the builder count
     */
    int getBuilderCount();

    /**
     * Returns the building discount granted by builders.
     *
     * @return the builders discount
     */
    int getBuildersDiscount();

    /**
     * Returns the population points granted by builders.
     *
     * @return the builders population points
     */
    int getBuildersPP();

    /**
     * Returns the buildings owned by the tribe.
     *
     * @return the tribe buildings
     */
    ArrayList<BuildingInterface> getBuildings();

    /**
     * Calculates the final population points of the tribe.
     *
     * @return the final population points
     */
    int getFinalPP();

    // building context functions
    /**
     * Adds an additional effect granted by a building.
     *
     * @param av the effect to add
     */
    void addAddedValue (MyTribe.AddedValue av);
    /**
     * Checks whether the tribe has a specific additional building effect.
     *
     * @param av the effect to check
     * @return {@code true} when the effect is present
     */
    boolean hasAddedValue(MyTribe.AddedValue av);
    /**
     * Adds a sustenance discount to the tribe.
     *
     * @param i the discount to add
     */
    void addSusDiscount(int i);
    /**
     * Returns the current sustenance discount.
     *
     * @return the sustenance discount
     */
    int getSusDiscount();
    /**
     * Sets the turn-order slot currently occupied by the tribe's player.
     *
     * @param slot the current turn-order slot
     */
    void setCurrentSlot(TurnOrderSlotInterface slot);
    /**
     * Returns the turn-order slot currently occupied by the tribe's player.
     *
     * @return the current turn-order slot
     */
    TurnOrderSlotInterface getCurrentSlot();
}
