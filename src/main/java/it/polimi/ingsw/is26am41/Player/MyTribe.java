package it.polimi.ingsw.is26am41.Player;
import it.polimi.ingsw.is26am41.Cards.BuildingCard;
import it.polimi.ingsw.is26am41.Cards.InventorIconType;
import java.util.ArrayList;

public class  MyTribe {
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
    private final ArrayList<BuildingCard> buildings;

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

    public void incrementTotCount() {
        this.totCount++;
    }

    public void incrementHunterCount() {
        this.hunterCount++;
    }

    public void incrementArtistCount() {
        this.artistCount++;
    }

    public void addInventorIcon(InventorIconType iconType) {
        this.inventorIconCounts[iconType.getId()]++;
    }

    public void incrementShamanCount() {
        this.shamanCount++;
    }

    public void addShamanStars(int stars) {
        this.shamanStars += stars;
    }

    public void incrementGathererCount() {
        this.gathererCount++;
        this.gatherersDiscount += 3;
    }

    public void incrementBuilderCount() {
        this.builderCount++;
    }

    public void addBuildersDiscount(int discount) {
        this.buildersDiscount += discount;
    }

    public void addBuildersPP(int pp) {
        this.buildersPP += pp;
    }

    public void addBuilding(BuildingCard building) {
        this.buildings.add(building);
    }

    public int getTotCount() {
        return totCount;
    }

    public int getHunterCount() {
        return hunterCount;
    }

    public int getArtistCount() {
        return artistCount;
    }

    public int getInventorCount() {
        int total = 0;
        for (int count : inventorIconCounts) {
            total += count;
        }
        return total;         //Returns the total number of Inventor cards across all icon types
    }

    public int getDistinctInventorIconCount() {
        int distinct = 0;
        for (int count : inventorIconCounts) {
            if (count > 0) {
                distinct++;
            }
        }
        return distinct;    //Returns the number of distinct invention icon types owned by this player
    }

    public int[] getInventorIconCounts() {
        return inventorIconCounts;       //Returns the raw inventor icon count array.
    }                                   //Element j contains the number of Inventor cards with icon type j.


    public int getShamanCount() {
        return shamanCount;
    }

    public int getShamanStars() {
        return shamanStars;
    }

    public int getGathererCount() {
        return gathererCount;
    }

    public int getGatherersDiscount() {
        return gatherersDiscount;
    }

    public int getBuilderCount() {
        return builderCount;
    }

    public int getBuildersDiscount() {
        return buildersDiscount;
    }

    public int getBuildersPP() {
        return buildersPP;
    }

    public ArrayList<BuildingCard> getBuildings() {
        return buildings;
    }
}





