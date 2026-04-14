package it.polimi.ingsw.is26am41.BoardFactory.DTO;

public class EventCardDTO {
    public int id;
    public String era;
    public boolean isFinal;        // true for the 2 "Final Event" cards
    public String eventType;
    public int ppWinner;
    public int ppLoser;
    public int minArtistsToWin;    // -1 if not applicable (non-Artist event)

}
