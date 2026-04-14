package it.polimi.ingsw.is26am41.BoardFactory.DTO;

public class OfferTileDTO {
    public char letter;
    public boolean ham;           // true = gives food instead of cards (only tile A)
    public int numUpArrows;       // cards to take from upper row
    public int numDownArrows;     // cards to take from lower row
    public int minPlayers;        // minimum players required for this tile to be included
}
