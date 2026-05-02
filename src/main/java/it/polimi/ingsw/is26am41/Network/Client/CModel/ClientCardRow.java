package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Card row: of all visible cards. */
public class ClientCardRow implements Serializable {

    private boolean upperRow;
    private ArrayList<ClientCharacter> characters;
    private ArrayList<ClientBuilding>     buildings;
    private ArrayList<ClientEventRow>     events;
    private ArrayList<ClientEventRow>     sustenances;

    //constructor
    public ClientCardRow( ) {
        characters = new ArrayList<>();
        buildings = new ArrayList<>();
        events = new ArrayList<>();
        sustenances = new ArrayList<>();
    }

    public boolean isUpperRow()                     { return upperRow; }
    // get rows
    public List<ClientCharacter> getCharacters() { return characters; }
    public List<ClientBuilding>     getBuildings()  { return buildings; }
    public List<ClientEventRow>     getEvents()     { return events; }
    public List<ClientEventRow>     getSustenances(){ return sustenances; }



    //tribe cards
    public void addCharacterCard(ClientCharacter character){characters.add(character);}
    public void addEventCard(ClientEventRow e){
        events.add(e);
    }
    public void addSustenanceCard(ClientEventRow s) {sustenances.add(s); }
    public void addBuildingCard(ClientBuilding building) {
        buildings.add(building);
    }

    public boolean isEmpty() {
        return characters.isEmpty() && buildings.isEmpty();
    }

    public void removeCardById(int id){
        characters.removeIf(c -> c.getId() == id);
        buildings.removeIf(b -> b.getId() == id);
    }
    public void clear() {
        characters.clear();
        buildings.clear();
        events.clear();
        sustenances.clear();
    }



// ==================== NESTED ====================

/**visible Character Cards. */
public abstract static class ClientCharacter implements Serializable {

    private final int id;
    private final Era era;
    private final String characterType;

    public ClientCharacter(int id, Era era, String characterType) {
        this.id = id;
        this.era = era;
        this.characterType = characterType;
    }
    //private final int minPlayers;

    public int getId()             { return id; }
    public Era getEra()            { return era; }
    public String getCharacterType() { return characterType; }
    //public int getMinPlayers()     { return minPlayers; }
    public abstract void addToTribe(ClientPlayer p);
    public abstract String getCliDetails();

}

/**visible EventCards. */
public static class ClientEventRow implements Serializable {

    private final int id;
    private final Era era;
    //private final int minPlayers;
    private final boolean isFinal;
    private final String eventType;
    private final int ppWinner;
    private final int ppLoser;
    private final int minArtistsToWin;


    //constructor
    public ClientEventRow(int id, Era era, boolean isFinal,String eventType,  int ppWinner, int ppLoser, int minArtistsToWin) {
        this.id              = id;
        this.era             = era;
        this.isFinal         = isFinal;
        this.eventType      = eventType;
        this.ppWinner        = ppWinner;
        this.ppLoser         = ppLoser;
        this.minArtistsToWin = minArtistsToWin;
    }

    public int getId()              { return id; }
    public Era getEra()             { return era; }
    //public int getMinPlayers()      { return minPlayers; }
    public boolean isFinal()        { return isFinal; }
    public int getPPWinner()        { return ppWinner; }
    public int getPPLoser()         { return ppLoser; }
    public int getMinArtistsToWin() { return minArtistsToWin; }
    public String getEventType() { return eventType; }

    public String getCliDetails() {
        StringBuilder sb = new StringBuilder();
        if (ppWinner != 0) sb.append("pp+:").append(ppWinner).append(" ");
        if (ppLoser != 0)  sb.append("pp-:").append(ppLoser).append(" ");
        if (minArtistsToWin > 0) sb.append("\nminArtists≥").append(minArtistsToWin);
        return sb.toString().trim();
    }
}
}