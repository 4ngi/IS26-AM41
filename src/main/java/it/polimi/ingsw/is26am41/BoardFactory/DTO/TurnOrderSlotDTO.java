package it.polimi.ingsw.is26am41.BoardFactory.DTO;

public class TurnOrderSlotDTO {
    public int position;
    public int ham;   // food bonus (positive) or cost (negative, specifically -1 for last slot)
    public int pp;    // PP penalty for last slot if no food (-2)
}
