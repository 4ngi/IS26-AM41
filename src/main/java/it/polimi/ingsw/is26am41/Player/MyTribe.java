package it.polimi.ingsw.is26am41.Player;
import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.InventorIconType;

import java.util.ArrayList;

public class  MyTribe implements MyTribeInterface {
    private static final int INVENTOR_ICON_COUNT = 10;
    private int totCount;
    private int hunterCount;
    private int artistCount;
    private final int[] inventorIconCounts;
    private int shamanCount;
    private int shamanStars;
    private int gathererCount;
    private int gatherersDiscount;
    private int builderCount;
    private int buildersDiscount;
    private int buildersPP;
    private final ArrayList<BuildingCardInterface> buildings;

    public MyTribe() {
        this.totCount           = 0;
        this.hunterCount        = 0;
        this.artistCount        = 0;
        this.inventorIconCounts = new int[INVENTOR_ICON_COUNT];
        this.shamanCount        = 0;
        this.shamanStars        = 0;
        this.gathererCount      = 0;
        this.gatherersDiscount  = 0;
        this.builderCount       = 0;
        this.buildersDiscount   = 0;
        this.buildersPP         = 0;
        this.buildings          = new ArrayList<>();
    }

    @Override
    public void incrementTotCount() {
        this.totCount++;
    }

    @Override
    public void incrementHunterCount() {
        this.hunterCount++;
    }

    @Override
    public void incrementArtistCount() {
        this.artistCount++;
    }

    @Override
    public void addInventorIcon(InventorIconType iconType) {
        this.inventorIconCounts[iconType.getId()]++;
    }

    @Override
    public void incrementShamanCount() {
        this.shamanCount++;
    }

    @Override
    public void addShamanStars(int stars) {
        this.shamanStars += stars;
    }

    @Override
    public void incrementGathererCount() {
        this.gathererCount++;
        this.gatherersDiscount += 3;
    }

    @Override
    public void incrementBuilderCount() {
        this.builderCount++;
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
    public void addBuilding(BuildingCardInterface building) {
        this.buildings.add(building);
    }

    @Override
    public int getTotCount() {
        return totCount;
    }

    @Override
    public int getHunterCount() {
        return hunterCount;
    }

    @Override
    public int getArtistCount() {
        return artistCount;
    }

    @Override
    public int getInventorCount() {
        int total = 0;
        for (int count : inventorIconCounts) {
            total += count;
        }
        return total;         //Returns the total number of Inventor cards across all icon types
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
        return shamanCount;
    }

    @Override
    public int getShamanStars() {
        return shamanStars;
    }

    @Override
    public int getGathererCount() {
        return gathererCount;
    }

    @Override
    public int getGatherersDiscount() {
        return gatherersDiscount;
    }

    @Override
    public int getBuilderCount() {
        return builderCount;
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
    public ArrayList<BuildingCardInterface> getBuildings() {
        return new ArrayList<>(buildings);
    }
}

