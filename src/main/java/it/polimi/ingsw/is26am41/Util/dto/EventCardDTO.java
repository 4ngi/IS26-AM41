package it.polimi.ingsw.is26am41.Util.dto;

public class EventCardDTO {
    public int id;
    public String era;
    public boolean isFinal;        // true for the 2 "Final Event" cards
    public String eventStrategy;   // strategy name, e.g. "HunterStrategy"
    public int ppWinner;
    public int ppLoser;
    public int minArtistsToWin;    // -1 if not applicable (non-Artist event)

}
