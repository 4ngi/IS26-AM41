package it.polimi.ingsw.is26am41.Client.CModel;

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
    public List<ClientCharacter> getCharacters() { return characters; }
    public List<ClientBuilding>     getBuildings()  { return buildings; }
    public List<ClientEventRow>     getEvents()     { return events; }
    public List<ClientEventRow>     getSustenances(){ return sustenances; }

    // get rows
    public int getCharacterCount() {
        return characters.size();
    }
    public ArrayList<ClientEventRow> getEventRow(){
        return new ArrayList<>(events);
    }
    public ArrayList<ClientEventRow> getSustenanceRow(){
        return new ArrayList<>(sustenances);
    }
    public ArrayList<ClientCharacter> getCharacterRow() {
        return new ArrayList<>(characters);
    }
    public ArrayList<ClientBuilding> getBuildingRow() {
        return new ArrayList<>(buildings);
    }

    //tribe cards
    public void addCharacterCard(ClientCharacter character){characters.add(character);}
    public void addEventCard(ClientEventRow e){
        events.add(e);
    }
    public void addSustenanceCard(ClientEventRow s) {sustenances.add(s); }

    //pickables
    public void removeCharacterCard(ClientCharacter character){
        characters.remove(character);
    }
    public void removeBuildingCard(ClientBuilding building){
        buildings.remove(building);
    }

    public boolean isEmpty() {
        return characters.isEmpty() && buildings.isEmpty();
    }

    public void clearLowerRowBuildings() {
        buildings.clear();
    }

    public void removeCardById(int id){
        characters.removeIf(c -> c.getId() == id);
        buildings.removeIf(b -> b.getId() == id);

    }



// ==================== NESTED ====================

/**visible Character Cards. */
public abstract static class ClientCharacter implements Serializable {

    private final int id;
    private final Era era;
    //private final int minPlayers;

    public ClientCharacter(int id, Era era) {
        this.id = id;
        this.era = era;
    }

    public int getId()             { return id; }
    public Era getEra()            { return era; }
    //public int getMinPlayers()     { return minPlayers; }
    public abstract void addToTribe(ClientPlayer p);

}

/**visible EventCards. */
public static class ClientEventRow implements Serializable {

    private int id;
    private Era era;
    //private final int minPlayers;
    private boolean isFinal;
    private int ppWinner;
    private int ppLoser;
    private int minArtistsToWin;


    //constructor
    public ClientEventRow(ClientEventRow e) {
        this.id              = e.getId();
        this.era             = e.getEra();
        //this.minPlayers      = e.getMinPlayers();
        this.isFinal         = e.isFinal();
        this.ppWinner        = e.getPPWinner();
        this.ppLoser         = e.getPPLoser();
        this.minArtistsToWin = e.getMinArtistsToWin();
    }

    public int getId()              { return id; }
    public Era getEra()             { return era; }
    //public int getMinPlayers()      { return minPlayers; }
    public boolean isFinal()        { return isFinal; }
    public int getPPWinner()        { return ppWinner; }
    public int getPPLoser()         { return ppLoser; }
    public int getMinArtistsToWin() { return minArtistsToWin; }
}
}