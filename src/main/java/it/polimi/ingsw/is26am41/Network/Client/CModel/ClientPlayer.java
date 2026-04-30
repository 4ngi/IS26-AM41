package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

/** Public player's model. Contains player and tribe*/
public class ClientPlayer implements Serializable {

    private final String nickname;
    private final Totem totem;
    private int food;
    private int pp;
    private final ClientTribe tribe;

    //constructor
    public ClientPlayer(String nickname, Totem totem) {
        this.nickname = nickname;
        this.totem = totem;
        this.food = 0;
        this.pp = 0;
        this.tribe = new ClientTribe();
    }

    public void setPP(int pp) { this.pp = pp; }
    public void setFood(int food) { this.food = food; }
    public String getNickname() { return nickname; }
    public Totem getTotem()     { return totem; }
    public int getFood()        { return food; }
    public int getPP()          { return pp; }
    public ClientTribe getTribe() { return tribe; }
    public void addFood(int amount) {
        this.food = Math.max(0, this.food + amount);
    }
    public void addPP(int amount) {
        this.pp += amount;
    }

    // ==================== NESTED Tribe view ====================

    /** Tribe's snapshot: characters, buildings and bonuses: general stats. */
    public static class ClientTribe implements Serializable {

        private static final int INVENTOR_ICON_COUNT = 10;
        private int totCount;
        private final int[] inventorIconCounts;
        private int shamanStars;
        private int gatherersDiscount;
        private int buildersDiscount;
        private int buildersPP;

        private List<ClientBuilding> buildings;
        private EnumMap<CharacterType, Integer> characterCounts;

        //constructor
        public ClientTribe( ) {
            this.totCount           = 0;
            this.inventorIconCounts = new int[INVENTOR_ICON_COUNT];
            this.shamanStars        = 0;
            this.gatherersDiscount  = 0;
            this.buildersDiscount   = 0;
            this.buildersPP         = 0;
            this.buildings          = new ArrayList<>();
            this.characterCounts   = new EnumMap<>(CharacterType.class);
            for (CharacterType t : CharacterType.values()) characterCounts.put(t, 0);
        }

        public void incrementTotCount() {
            this.totCount++;
        }
        public void incrementHunterCount() {
            characterCounts.merge(CharacterType.HUNTER, 1, Integer::sum);
        }
        public void incrementBuilderCount() {
            characterCounts.merge(CharacterType.BUILDER, 1, Integer::sum);
        }
        public void incrementGathererCount() {characterCounts.merge(CharacterType.GATHERER, 1, Integer::sum);}
        public void incrementShamanCount() {
            characterCounts.merge(CharacterType.SHAMAN, 1, Integer::sum);
        }
        public void incrementArtistCount(){
            characterCounts.merge(CharacterType.ARTIST, 1, Integer::sum);
        }
        public void addInventorIcon(int iconType) {
            this.inventorIconCounts[iconType]++;
            characterCounts.merge(CharacterType.INVENTOR, 1, Integer::sum);
        }

        public void addBuildersDiscount(int discount) {
            this.buildersDiscount += discount;
        }

        public void addBuildersPP(int pp) {
            this.buildersPP += pp;
        }

        public void addBuilding(ClientBuilding building) {
            this.buildings.add(building);
        }

        public void addShamanStars(int stars) {
            this.shamanStars += stars;
        }

        public int getTotCount() {
            return totCount;
        }

        public int getCountByType(CharacterType type) {
            return characterCounts.getOrDefault(type, 0);
        }

        public int getHunterCount(){return getCountByType(CharacterType.HUNTER);}

        public int getArtistCount() {
            return getCountByType(CharacterType.ARTIST);
        }

        public int getInventorCount() {
            return getCountByType(CharacterType.INVENTOR);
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
            return getCountByType(CharacterType.SHAMAN);
        }

        public int getShamanStars() {
            return shamanStars;
        }

        public int getGathererCount() {
            return getCountByType(CharacterType.GATHERER);
        }

        public int getGatherersDiscount() {
            return gatherersDiscount;
        }

        public int getBuilderCount() {
            return getCountByType(CharacterType.BUILDER);
        }

        public int getBuildersDiscount() {
            return buildersDiscount;
        }

        public int getBuildersPP() {
            return buildersPP;
        }

        public ArrayList<ClientBuilding> getBuildings() {
            return new ArrayList<>(buildings);
        }

        public int getBuildingsPP(){
            int PP = 0;
            for (ClientBuilding b : buildings) {
                PP += b.getPP();
            }
            return PP;
        }

        public int getFinalPP() {
            int inventorPP = getInventorCount() * getDistinctInventorIconCount();
            int artistPP = (getArtistCount() / 2) * 10;
            int buildingsPP = getBuildingsPP();
            return buildersPP + inventorPP + artistPP + buildingsPP;

        }
    }
}