package it.polimi.ingsw.is26am41.Model.Player;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Set;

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
    public enum AddedValue {SHAMAN_IMMUNITY, SHAMAN_DOUBLE_WIN, EXTRA_PICK, SHAMAN_STARS_BONUS}

    private final Set<AddedValue> addedValues = EnumSet.noneOf(MyTribe.AddedValue.class);
    private int susDiscount = 0;
    private TurnOrderSlotInterface currentSlot = null;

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

    @Override
    public void incrementTotCount() {
        this.totCount++;
    }

    @Override
    public void incrementHunterCount() {
        characterCounts.merge(CharacterType.HUNTER, 1, Integer::sum);
    }

    @Override
    public void incrementArtistCount() {
        characterCounts.merge(CharacterType.ARTIST, 1, Integer::sum);
    }

    @Override
    public void addInventorIcon(InventorIconType iconType) {
        this.inventorIconCounts[iconType.getId()]++;
        characterCounts.merge(CharacterType.INVENTOR, 1, Integer::sum);
    }

    @Override
    public void incrementShamanCount() {
        characterCounts.merge(CharacterType.SHAMAN, 1, Integer::sum);
    }

    @Override
    public void addShamanStars(int stars) {
        this.shamanStars += stars;
    }

    @Override
    public void incrementGathererCount() {
        characterCounts.merge(CharacterType.GATHERER, 1, Integer::sum);
        this.gatherersDiscount += 3;
    }

    @Override
    public void incrementBuilderCount() {
        characterCounts.merge(CharacterType.BUILDER, 1, Integer::sum);
    }

    @Override
    public void addBuildersDiscount(int discount) {
        this.buildersDiscount += discount;
    }

    @Override
    public void addBuildersPP(int pp) {
        this.buildersPP += pp;
    }

    @Override
    public void addBuilding(BuildingInterface building) {
        this.buildings.add(building);
    }

    @Override
    public int getTotCount() {
        return totCount;
    }

    @Override
    public int getCountByType(CharacterType type) {
        return characterCounts.getOrDefault(type, 0);
    }

    @Override
    public int getHunterCount(){return getCountByType(CharacterType.HUNTER);}

    @Override
    public int getArtistCount() {
        return getCountByType(CharacterType.ARTIST);
    }

    @Override
    public int getInventorCount() {
        return getCountByType(CharacterType.INVENTOR);
    }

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

    @Override
    public int[] getInventorIconCounts() {
        return inventorIconCounts;       //Returns the raw inventor icon count array.
    }                                   //Element j contains the number of Inventor cards with icon type j.

    @Override
    public int getShamanCount() {
        return getCountByType(CharacterType.SHAMAN);
    }

    @Override
    public int getShamanStars() {
        return shamanStars;
    }

    @Override
    public int getGathererCount() {
        return getCountByType(CharacterType.GATHERER);
    }

    @Override
    public int getGatherersDiscount() {
        return gatherersDiscount;
    }

    @Override
    public int getBuilderCount() {
        return getCountByType(CharacterType.BUILDER);
    }

    @Override
    public int getBuildersDiscount() {
        return buildersDiscount;
    }

    @Override
    public int getBuildersPP() {
        return buildersPP;
    }

    @Override
    public ArrayList<BuildingInterface> getBuildings() {
        return new ArrayList<>(buildings);
    }

    public int getBuildingsPP(){
        int PP = 0;
        for (BuildingInterface b : buildings) {
            PP += b.getPP();
        }
        return PP;
    }

    @Override
    public int getFinalPP() {
        int inventorPP = getInventorCount() * getDistinctInventorIconCount();
        int artistPP = (getArtistCount() / 2) * 10;
        int buildingsPP = getBuildingsPP();
        return buildersPP + inventorPP + artistPP + buildingsPP;

    }

    // building context functions
    public void addAddedValue (MyTribe.AddedValue av){
        addedValues.add(av);
    }
    public boolean hasAddedValue(MyTribe.AddedValue av) {
        return addedValues.contains(av);
    }

    public void addSusDiscount(int i){
        susDiscount += i;
    }
    public int getSusDiscount(){
        return susDiscount;
    }

    public void setCurrentSlot(TurnOrderSlotInterface slot) { this.currentSlot = slot; }
    public TurnOrderSlotInterface getCurrentSlot()          { return currentSlot; }
}

