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
    /**
     * Creates a client-side player with an empty tribe and no resources.
     *
     * @param nickname player's nickname
     * @param totem player's selected totem
     */
    public ClientPlayer(String nickname, Totem totem) {
        this.nickname = nickname;
        this.totem = totem;
        this.food = 0;
        this.pp = 0;
        this.tribe = new ClientTribe();
    }

    /**
     * Sets the player's prestige points.
     *
     * @param pp new prestige point total
     */
    public void setPP(int pp) { this.pp = pp; }
    /**
     * Sets the player's food amount.
     *
     * @param food new food total
     */
    public void setFood(int food) { this.food = food; }
    /**
     * Returns the player's nickname.
     *
     * @return player nickname
     */
    public String getNickname() { return nickname; }
    /**
     * Returns the player's selected totem.
     *
     * @return player totem
     */
    public Totem getTotem()     { return totem; }
    /**
     * Returns the player's current food amount.
     *
     * @return current food total
     */
    public int getFood()        { return food; }
    /**
     * Returns the player's current prestige points.
     *
     * @return current prestige point total
     */
    public int getPP()          { return pp; }
    /**
     * Returns the player's tribe.
     *
     * @return client-side tribe model
     */
    public ClientTribe getTribe() { return tribe; }
    /**
     * Adds food to the player without allowing the total to become negative.
     *
     * @param amount food variation to apply
     */
    public void addFood(int amount) {
        this.food = Math.max(0, this.food + amount);
    }
    /**
     * Adds prestige points to the player.
     *
     * @param amount prestige point variation to apply
     */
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
        /**
         * Creates an empty client-side tribe.
         */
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

        /**
         * Increments the total number of characters in the tribe.
         */
        public void incrementTotCount() {
            this.totCount++;
        }
        /**
         * Increments the number of Hunters in the tribe.
         */
        public void incrementHunterCount() {
            characterCounts.merge(CharacterType.HUNTER, 1, Integer::sum);
        }
        /**
         * Increments the number of Builders in the tribe.
         */
        public void incrementBuilderCount() {
            characterCounts.merge(CharacterType.BUILDER, 1, Integer::sum);
        }
        /**
         * Increments the number of Gatherers in the tribe.
         */
        public void incrementGathererCount() {characterCounts.merge(CharacterType.GATHERER, 1, Integer::sum);}
        /**
         * Increments the number of Shamans in the tribe.
         */
        public void incrementShamanCount() {
            characterCounts.merge(CharacterType.SHAMAN, 1, Integer::sum);
        }
        /**
         * Increments the number of Artists in the tribe.
         */
        public void incrementArtistCount(){
            characterCounts.merge(CharacterType.ARTIST, 1, Integer::sum);
        }
        /**
         * Adds an Inventor icon and increments the number of Inventors in the tribe.
         *
         * @param iconType identifier of the inventor icon
         */
        public void addInventorIcon(int iconType) {
            this.inventorIconCounts[iconType]++;
            characterCounts.merge(CharacterType.INVENTOR, 1, Integer::sum);
        }
        /**
         * Adds a discount provided by Builders.
         *
         * @param discount discount amount to add
         */
        public void addBuildersDiscount(int discount) {
            this.buildersDiscount += discount;
        }
        /**
         * Adds prestige points provided by Builders.
         *
         * @param pp prestige points to add
         */
        public void addBuildersPP(int pp) {
            this.buildersPP += pp;
        }
        /**
         * Adds a building to the tribe.
         *
         * @param building building to add
         */
        public void addBuilding(ClientBuilding building) {
            this.buildings.add(building);
        }
        /**
         * Adds stars provided by Shamans.
         *
         * @param stars stars to add
         */
        public void addShamanStars(int stars) {
            this.shamanStars += stars;
        }
        /**
         * Returns the total number of characters in the tribe.
         *
         * @return total character count
         */
        public int getTotCount() {
            return totCount;
        }
        /**
         * Returns the number of characters of the specified type.
         *
         * @param type character type to count
         * @return number of characters of that type
         */
        public int getCountByType(CharacterType type) {
            return characterCounts.getOrDefault(type, 0);
        }
        /**
         * Returns the number of Hunters in the tribe.
         *
         * @return Hunter count
         */
        public int getHunterCount(){return getCountByType(CharacterType.HUNTER);}

        /**
         * Returns the number of Artists in the tribe.
         *
         * @return Artist count
         */
        public int getArtistCount() {
            return getCountByType(CharacterType.ARTIST);
        }
        /**
         * Returns the number of Inventors in the tribe.
         *
         * @return Inventor count
         */
        public int getInventorCount() {
            return getCountByType(CharacterType.INVENTOR);
        }
        /**
         * Returns the accumulated Gatherer discount.
         *
         * @return Gatherer discount
         */
        public int getGatherersDiscount() {
            return gatherersDiscount;
        }
        /**
         * Returns the number of distinct inventor icon types owned by the tribe.
         *
         * @return number of distinct inventor icon types
         */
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
         * Returns the count associated with each inventor icon type.
         *
         * @return inventor icon count array
         */
        public int[] getInventorIconCounts() {
            return inventorIconCounts;       //Returns the raw inventor icon count array.
        }                                   //Element j contains the number of Inventor cards with icon type j.
        /**
         * Returns the number of Shamans in the tribe.
         *
         * @return Shaman count
         */
        public int getShamanCount() {
            return getCountByType(CharacterType.SHAMAN);
        }
        /**
         * Returns the stars provided by Shamans.
         *
         * @return Shaman star total
         */
        public int getShamanStars() {
            return shamanStars;
        }
        /**
         * Returns the number of Gatherers in the tribe.
         *
         * @return Gatherer count
         */
        public int getGathererCount() {
            return getCountByType(CharacterType.GATHERER);
        }
        /**
         * Returns the number of Builders in the tribe.
         *
         * @return Builder count
         */
        public int getBuilderCount() {
            return getCountByType(CharacterType.BUILDER);
        }
        /**
         * Returns the accumulated Builder discount.
         *
         * @return Builder discount
         */
        public int getBuildersDiscount() {
            return buildersDiscount;
        }
        /**
         * Returns the prestige points provided by Builders.
         *
         * @return Builder prestige points
         */
        public int getBuildersPP() {
            return buildersPP;
        }
        /**
         * Returns a copy of the tribe's building list.
         *
         * @return copy of the building list
         */
        public ArrayList<ClientBuilding> getBuildings() {
            return new ArrayList<>(buildings);
        }
        /**
         * Calculates the prestige points provided by all tribe buildings.
         *
         * @return total building prestige points
         */
        public int getBuildingsPP(){
            int PP = 0;
            for (ClientBuilding b : buildings) {
                PP += b.getPP();
            }
            return PP;
        }
        /**
         * Calculates the final prestige points provided by tribe bonuses and buildings.
         *
         * @return final tribe prestige point total
         */
        public int getFinalPP() {
            int inventorPP = getInventorCount() * getDistinctInventorIconCount();
            int artistPP = (getArtistCount() / 2) * 10;
            int buildingsPP = getBuildingsPP();
            return buildersPP + inventorPP + artistPP + buildingsPP;

        }
    }
}