package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.VirtualView;

import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public record GameStartedEvent(
        List<String> playersOrder,   // ordine dopo lo shuffle, lista di nickname
        List<Totem> playerTotems,   // nickname → totem
        Map<String, Integer> initialFood, // nickname → food iniziale
        List<Character> activeOfferTile,   // lettere delle tile attive per numPlayers
        List<Integer> upperRowCardIds,
        List<Integer> lowerRowCardIds,
        List<Integer> buildingCardIds
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
