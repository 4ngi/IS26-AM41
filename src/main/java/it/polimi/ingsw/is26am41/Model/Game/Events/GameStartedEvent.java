package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public record GameStartedEvent(
        List<String> nicknames, // in ordine di turno, dal primo all'ultimo
        List<Totem> totems,
        Map<String, Integer> initialFood, // nickname → food iniziale
        List<Character> activeOfferTile,   // lettere delle tile attive per numPlayers
        List<Integer> upperRowCardIds,
        List<Integer> lowerRowCardIds,
        List<Integer> buildingCardIds,
        List<Integer> eventCardIds,
        List<Integer> sustenanceCardIds,
        Era currentEra,
        int currentRound
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
