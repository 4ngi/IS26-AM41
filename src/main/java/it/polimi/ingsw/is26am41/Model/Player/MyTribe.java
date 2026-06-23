package it.polimi.ingsw.is26am41.Model.Player;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Set;

/**
 * Represents the tribe owned by a player, including characters, buildings, bonuses, and scoring data.
 */
public class  MyTribe implements MyTribeInterface {
    private static final int INVENTOR_ICON_COUNT = 10;
    private int totCount;
    private final int[] inventorIconCounts;
    private int shamanStars;
    private int gatherersDiscount;
    private int buildersDiscount;
    private int buildersPP;
    private final ArrayList<BuildingInterface> buildings;
    private final EnumMap<CharacterType, Integer> characterCounts = new EnumMap<>(CharacterType.class);

    // building context
    /**
     * Enumerates the additional effects granted by specific buildings.
     */
    public enum AddedValue {SHAMAN_IMMUNITY, SHAMAN_DOUBLE_WIN, EXTRA_PICK, SHAMAN_STARS_BONUS}

    private final Set<AddedValue> addedValues = EnumSet.noneOf(MyTribe.AddedValue.class);
    private int susDiscount = 0;
    private TurnOrderSlotInterface currentSlot = null;

    /**
     * Creates an empty tribe with all counters and bonuses initialized to zero.
     */
    public MyTribe() {
        this.totCount           = 0;
        this.inventorIconCounts = new int[INVENTOR_ICON_COUNT];
        this.shamanStars        = 0;
        this.gatherersDiscount  = 0;
        this.buildersDiscount   = 0;
        this.buildersPP         = 0;
        this.buildings          = new ArrayList<>();
        for (CharacterType t : CharacterType.values()) characterCounts.put(t, 0);
    }

    /**
     * Increments the number of collected totems.
     */
    @Override
    public void incrementTotCount() {
        this.totCount++;
    }

    /**
     * Increments the number of hunters in the tribe.
     */
    @Override
    public void incrementHunterCount() {
        characterCounts.merge(CharacterType.HUNTER, 1, Integer::sum);
    }

    /**
     * Increments the number of artists in the tribe.
     */
    @Override
    public void incrementArtistCount() {
        characterCounts.merge(CharacterType.ARTIST, 1, Integer::sum);
    }

    /**
     * Adds an inventor icon and increments the number of inventors.
     *
     * @param iconType the type of inventor icon to add
     */
    @Override
    public void addInventorIcon(InventorIconType iconType) {
        this.inventorIconCounts[iconType.getId()]++;
        characterCounts.merge(CharacterType.INVENTOR, 1, Integer::sum);
    }

    /**
     * Increments the number of shamans in the tribe.
     */
    @Override
    public void incrementShamanCount() {
        characterCounts.merge(CharacterType.SHAMAN, 1, Integer::sum);
    }

    /**
     * Adds shaman stars to the tribe.
     *
     * @param stars the number of stars to add
     */
    @Override
    public void addShamanStars(int stars) {
        this.shamanStars += stars;
    }

    /**
     * Increments the number of gatherers and applies their food discount.
     */
    @Override
    public void incrementGathererCount() {
        characterCounts.merge(CharacterType.GATHERER, 1, Integer::sum);
        this.gatherersDiscount += 3;
    }

    /**
     * Increments the number of builders in the tribe.
     */
    @Override
    public void incrementBuilderCount() {
        characterCounts.merge(CharacterType.BUILDER, 1, Integer::sum);
    }

    /**
     * Adds a building discount granted by builders.
     *
     * @param discount the discount to add
     */
    @Override
    public void addBuildersDiscount(int discount) {
        this.buildersDiscount += discount;
    }

    /**
     * Adds population points granted by builders.
     *
     * @param pp the population points to add
     */
    @Override
    public void addBuildersPP(int pp) {
        this.buildersPP += pp;
    }

    /**
     * Adds a building to the tribe.
     *
     * @param building the building to add
     */
    @Override
    public void addBuilding(BuildingInterface building) {
        this.buildings.add(building);
    }

    /**
     * Returns the number of collected totems.
     *
     * @return the totem count
     */
    @Override
    public int getTotCount() {
        return totCount;
    }

    /**
     * Returns the number of characters of the specified type.
     *
     * @param type the character type
     * @return the number of characters of that type
     */
    @Override
    public int getCountByType(CharacterType type) {
        return characterCounts.getOrDefault(type, 0);
    }

    /**
     * Returns the number of hunters in the tribe.
     *
     * @return the hunter count
     */
    @Override
    public int getHunterCount(){return getCountByType(CharacterType.HUNTER);}

    /**
     * Returns the number of artists in the tribe.
     *
     * @return the artist count
     */
    @Override
    public int getArtistCount() {
        return getCountByType(CharacterType.ARTIST);
    }

    /**
     * Returns the number of inventors in the tribe.
     *
     * @return the inventor count
     */
    @Override
    public int getInventorCount() {
        return getCountByType(CharacterType.INVENTOR);
    }

    /**
     * Returns the number of distinct inventor icon types owned by the tribe.
     *
     * @return the number of distinct inventor icon types
     */
    @Override
    public int getDistinctInventorIconCount() {
        int distinct = 0;
        for (int count : inventorIconCounts) {
            if (count > 0) {
                distinct++;
            }
        }
        return distinct;    //Returns the number of distinct invention icon types owned by this player
    }

    /**
     * Returns the count of inventor cards for each inventor icon type.
     *
     * @return the inventor icon count array
     */
    @Override
    public int[] getInventorIconCounts() {
        return inventorIconCounts;       //Returns the raw inventor icon count array.
    }                                   //Element j contains the number of Inventor cards with icon type j.

    /**
     * Returns the number of shamans in the tribe.
     *
     * @return the shaman count
     */
    @Override
    public int getShamanCount() {
        return getCountByType(CharacterType.SHAMAN);
    }

    /**
     * Returns the number of shaman stars owned by the tribe.
     *
     * @return the shaman star count
     */
    @Override
    public int getShamanStars() {
        return shamanStars;
    }

    /**
     * Returns the number of gatherers in the tribe.
     *
     * @return the gatherer count
     */
    @Override
    public int getGathererCount() {
        return getCountByType(CharacterType.GATHERER);
    }

    /**
     * Returns the food discount granted by gatherers.
     *
     * @return the gatherers discount
     */
    @Override
    public int getGatherersDiscount() {
        return gatherersDiscount;
    }

    /**
     * Returns the number of builders in the tribe.
     *
     * @return the builder count
     */
    @Override
    public int getBuilderCount() {
        return getCountByType(CharacterType.BUILDER);
    }

    /**
     * Returns the building discount granted by builders.
     *
     * @return the builders discount
     */
    @Override
    public int getBuildersDiscount() {
        return buildersDiscount;
    }

    /**
     * Returns the population points granted by builders.
     *
     * @return the builders population points
     */
    @Override
    public int getBuildersPP() {
        return buildersPP;
    }

    /**
     * Returns a copy of the buildings owned by the tribe.
     *
     * @return the tribe buildings
     */
    @Override
    public ArrayList<BuildingInterface> getBuildings() {
        return new ArrayList<>(buildings);
    }

    /**
     * Calculates the population points provided by all owned buildings.
     *
     * @return the total building population points
     */
    public int getBuildingsPP(){
        int PP = 0;
        for (BuildingInterface b : buildings) {
            PP += b.getPP();
        }
        return PP;
    }

    /**
     * Calculates the final population points of the tribe.
     *
     * @return the final population points
     */
    @Override
    public int getFinalPP() {
        int inventorPP = getInventorCount() * getDistinctInventorIconCount();
        int artistPP = (getArtistCount() / 2) * 10;
        int buildingsPP = getBuildingsPP();
        return buildersPP + inventorPP + artistPP + buildingsPP;

    }

    /**
     * Adds an additional effect granted by a building.
     *
     * @param av the effect to add
     */
    public void addAddedValue (MyTribe.AddedValue av){
        addedValues.add(av);
    }
    /**
     * Checks whether the tribe has a specific additional building effect.
     *
     * @param av the effect to check
     * @return {@code true} when the effect is present
     */
    public boolean hasAddedValue(MyTribe.AddedValue av) {
        return addedValues.contains(av);
    }

    /**
     * Adds a sustenance discount to the tribe.
     *
     * @param i the discount to add
     */
    public void addSusDiscount(int i){
        susDiscount += i;
    }
    /**
     * Returns the current sustenance discount.
     *
     * @return the sustenance discount
     */
    public int getSusDiscount(){
        return susDiscount;
    }

    /**
     * Sets the turn-order slot currently occupied by the tribe's player.
     *
     * @param slot the current turn-order slot
     */
    public void setCurrentSlot(TurnOrderSlotInterface slot) { this.currentSlot = slot; }
    /**
     * Returns the turn-order slot currently occupied by the tribe's player.
     *
     * @return the current turn-order slot
     */
    public TurnOrderSlotInterface getCurrentSlot()          { return currentSlot; }
}
