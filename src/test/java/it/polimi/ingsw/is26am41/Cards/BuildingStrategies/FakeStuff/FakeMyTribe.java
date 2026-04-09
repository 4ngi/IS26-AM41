package it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff;

import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterType;
import it.polimi.ingsw.is26am41.Cards.Characters.InventorIconType;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.function.Supplier;

public class FakeMyTribe implements MyTribeInterface {

    private int totCount          = 0;
    private int hunterCount       = 0;
    private int artistCount       = 0;
    private int shamanCount       = 0;
    private int shamanStars       = 0;
    private int gathererCount     = 0;
    private int gatherersDiscount = 0;
    private int builderCount      = 0;
    private int buildersDiscount  = 0;
    private int buildersPP        = 0;
    private final int[] inventorIconCounts = new int[10];
    private final ArrayList<BuildingCardInterface> buildings = new ArrayList<>();
    private final EnumMap<CharacterType, Supplier<Integer>> countSuppliers;
    {
        countSuppliers = new EnumMap<>(CharacterType.class);
        countSuppliers.put(CharacterType.HUNTER,   () -> hunterCount);
        countSuppliers.put(CharacterType.ARTIST,   () -> artistCount);
        countSuppliers.put(CharacterType.SHAMAN,   () -> shamanCount);
        countSuppliers.put(CharacterType.BUILDER,  () -> builderCount);
        countSuppliers.put(CharacterType.GATHERER, () -> gathererCount);
        countSuppliers.put(CharacterType.INVENTOR, this::getInventorCount);
    }


    // ── Setter per il controllo nei test ──────────────────────────────────────
    public void setTotCount(int v)                     { this.totCount = v; }
    public void setHunterCount(int v)                  { this.hunterCount = v; }
    public void setArtistCount(int v)                  { this.artistCount = v; }
    public void setShamanCount(int v)                  { this.shamanCount = v; }
    public void setShamanStars(int v)                  { this.shamanStars = v; }
    public void setGathererCount(int v)                { this.gathererCount = v; }
    public void setGatherersDiscount(int v)            { this.gatherersDiscount = v; }
    public void setBuilderCount(int v)                 { this.builderCount = v; }
    public void setBuildersDiscount(int v)             { this.buildersDiscount = v; }
    public void setBuildersPP(int v)                   { this.buildersPP = v; }
    public void setInventorIconCount(int slot, int v)  { this.inventorIconCounts[slot] = v; }

    /** Imposta tutti e 6 i tipi di carta allo stesso valore (utile per SixTimes*). */
    public void setAllCounts(int v) {
        hunterCount  = v; artistCount = v; shamanCount = v;
        builderCount = v; gathererCount = v;
        Arrays.fill(inventorIconCounts, 0);
        inventorIconCounts[0] = v; // getInventorCount() restituirà v
    }

    // ── Implementazione MyTribeInterface ──────────────────────────────────────
    @Override public void incrementTotCount()        { totCount++; }
    @Override public void incrementHunterCount()     { hunterCount++; }
    @Override public void incrementArtistCount()     { artistCount++; }
    @Override public void incrementShamanCount()     { shamanCount++; }
    @Override public void incrementBuilderCount()    { builderCount++; }
    @Override public void incrementGathererCount()   { gathererCount++; gatherersDiscount += 3; }
    @Override public void addShamanStars(int s)      { shamanStars += s; }
    @Override public void addBuildersDiscount(int d) { buildersDiscount += d; }
    @Override public void addBuildersPP(int pp)      { buildersPP += pp; }
    @Override public void addInventorIcon(InventorIconType t) { inventorIconCounts[t.getId()]++; }
    @Override public void addBuilding(BuildingCardInterface b) { buildings.add(b); }

    @Override public int getTotCount()          { return totCount; }
    @Override
    public int getCountByType(CharacterType type) {
        return countSuppliers.get(type).get();
    }
    @Override public int getHunterCount()       { return hunterCount; }
    @Override public int getArtistCount()       { return artistCount; }
    @Override public int getShamanCount()       { return shamanCount; }
    @Override public int getShamanStars()       { return shamanStars; }
    @Override public int getGathererCount()     { return gathererCount; }
    @Override public int getGatherersDiscount() { return gatherersDiscount; }
    @Override public int getBuilderCount()      { return builderCount; }
    @Override public int getBuildersDiscount()  { return buildersDiscount; }
    @Override public int getBuildersPP()        { return buildersPP; }
    @Override public int[] getInventorIconCounts() { return inventorIconCounts; }

    @Override
    public int getInventorCount() {
        int t = 0; for (int c : inventorIconCounts) t += c; return t;
    }

    @Override
    public int getDistinctInventorIconCount() {
        int d = 0; for (int c : inventorIconCounts) if (c > 0) d++; return d;
    }

    @Override
    public ArrayList<BuildingCardInterface> getBuildings() {
        return new ArrayList<>(buildings);
    }
}
