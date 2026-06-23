package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Client-side representation of a row of visible cards.
 *
 * <p>The row stores characters, buildings, events, and sustenance cards.</p>
 */
public class ClientCardRow implements Serializable {

    private boolean upperRow;
    private ArrayList<ClientCharacter> characters;
    private ArrayList<ClientBuilding>     buildings;
    private ArrayList<ClientEventRow>     events;
    private ArrayList<ClientEventRow>     sustenances;

    /**
     * Creates an empty client card row.
     */
    public ClientCardRow( ) {
        characters = new ArrayList<>();
        buildings = new ArrayList<>();
        events = new ArrayList<>();
        sustenances = new ArrayList<>();
    }

    /**
     * Indicates whether this row is displayed in the upper area.
     *
     * @return {@code true} when this is the upper row
     */
    public boolean isUpperRow()                     { return upperRow; }
    // get rows
    /**
     * Returns the visible character cards in this row.
     *
     * @return list of character cards
     */
    public List<ClientCharacter> getCharacters() { return characters; }
    /**
     * Returns the visible building cards in this row.
     *
     * @return list of building cards
     */
    public List<ClientBuilding>     getBuildings()  { return buildings; }
    /**
     * Returns the visible event cards in this row.
     *
     * @return list of event cards
     */
    public List<ClientEventRow>     getEvents()     { return events; }
    /**
     * Returns the visible sustenance cards in this row.
     *
     * @return list of sustenance cards
     */
    public List<ClientEventRow>     getSustenances(){ return sustenances; }



    //tribe cards
    /**
     * Adds a character card to this row.
     *
     * @param character character card to add
     */
    public void addCharacterCard(ClientCharacter character){characters.add(character);}
    /**
     * Adds an event card to this row.
     *
     * @param e event card to add
     */
    public void addEventCard(ClientEventRow e){
        events.add(e);
    }
    /**
     * Adds a sustenance card to this row.
     *
     * @param s sustenance card to add
     */
    public void addSustenanceCard(ClientEventRow s) {sustenances.add(s); }
    /**
     * Adds a building card to this row.
     *
     * @param building building card to add
     */
    public void addBuildingCard(ClientBuilding building) {
        buildings.add(building);
    }

    /**
     * Indicates whether this row has no character or building cards.
     *
     * @return {@code true} when both character and building collections are empty
     */
    public boolean isEmpty() {
        return characters.isEmpty() && buildings.isEmpty();
    }

    /**
     * Removes character and building cards with the specified identifier.
     *
     * @param id identifier of the card to remove
     */
    public void removeCardById(int id){
        characters.removeIf(c -> c.getId() == id);
        buildings.removeIf(b -> b.getId() == id);
    }
    /**
     * Removes all cards stored in this row.
     */
    public void clear() {
        characters.clear();
        buildings.clear();
        events.clear();
        sustenances.clear();
    }



// ==================== NESTED ====================

/**
 * Base client-side representation of a visible character card.
 */
public abstract static class ClientCharacter implements Serializable {

    private final int id;
    private final Era era;
    private final String characterType;

    /**
     * Creates a visible character card.
     *
     * @param id unique identifier of the character
     * @param era era associated with the character
     * @param characterType type of the character
     */
    public ClientCharacter(int id, Era era, String characterType) {
        this.id = id;
        this.era = era;
        this.characterType = characterType;
    }
    //private final int minPlayers;

    /**
     * Returns the unique identifier of this character.
     *
     * @return the character identifier
     */
    public int getId()             { return id; }
    /**
     * Returns the era of this character.
     *
     * @return the character era
     */
    public Era getEra()            { return era; }
    /**
     * Returns the type of this character.
     *
     * @return the character type
     */
    public String getCharacterType() { return characterType; }
    //public int getMinPlayers()     { return minPlayers; }
    /**
     * Applies this character's effect to the specified player's tribe.
     *
     * @param p player whose tribe receives the character
     */
    public abstract void addToTribe(ClientPlayer p);
    /**
     * Returns the client-visible details of this character.
     *
     * @return character details
     */
    public abstract String getCliDetails();

}

/**
 * Client-side representation of a visible event or sustenance card.
 */
public static class ClientEventRow implements Serializable {

    private final int id;
    private final Era era;
    //private final int minPlayers;
    private final boolean isFinal;
    private final String eventType;
    private final int ppWinner;
    private final int ppLoser;
    private final int minArtistsToWin;


    /**
     * Creates a visible event card.
     *
     * @param id unique identifier of the event
     * @param era era associated with the event
     * @param isFinal whether the event is final
     * @param eventType type of the event
     * @param ppWinner prestige points awarded to the winner
     * @param ppLoser prestige points deducted from the loser
     * @param minArtistsToWin minimum number of artists required to win
     */
    public ClientEventRow(int id, Era era, boolean isFinal,String eventType,  int ppWinner, int ppLoser, int minArtistsToWin) {
        this.id              = id;
        this.era             = era;
        this.isFinal         = isFinal;
        this.eventType      = eventType;
        this.ppWinner        = ppWinner;
        this.ppLoser         = ppLoser;
        this.minArtistsToWin = minArtistsToWin;
    }

    /**
     * Returns the unique identifier of this event.
     *
     * @return the event identifier
     */
    public int getId()              { return id; }
    /**
     * Returns the era of this event.
     *
     * @return the event era
     */
    public Era getEra()             { return era; }
    //public int getMinPlayers()      { return minPlayers; }
    /**
     * Indicates whether this is a final event.
     *
     * @return {@code true} when the event is final
     */
    public boolean isFinal()        { return isFinal; }
    /**
     * Returns the prestige points awarded to the event winner.
     *
     * @return winner prestige points
     */
    public int getPPWinner()        { return ppWinner; }
    /**
     * Returns the prestige points deducted from the event loser.
     *
     * @return loser prestige points
     */
    public int getPPLoser()         { return ppLoser; }
    /**
     * Returns the minimum number of artists required to win this event.
     *
     * @return minimum required artists
     */
    public int getMinArtistsToWin() { return minArtistsToWin; }
    /**
     * Returns the type of this event.
     *
     * @return event type
     */
    public String getEventType() { return eventType; }

    /**
     * Builds the client-visible details of this event.
     *
     * @return formatted event details
     */
    public String getCliDetails() {
        StringBuilder sb = new StringBuilder();
        if (ppWinner != 0) sb.append("pp+:").append(ppWinner).append(" ");
        if (ppLoser != 0)  sb.append("pp-:").append(ppLoser).append(" ");
        if (minArtistsToWin > 0) sb.append("\nminArtists≥").append(minArtistsToWin);
        return sb.toString().trim();
    }
}
}