package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;


/**
 * Represents the initial game state sent when a game starts.
 *
 * @param nicknames the player nicknames in turn order
 * @param totems the totems associated with the players
 * @param initialFood the initial food amount associated with each player
 * @param activeOfferTile the identifiers of the offer tiles active for the game
 * @param upperRowCardIds the card identifiers in the upper row
 * @param lowerRowCardIds the card identifiers in the lower row
 * @param buildingCardIds the building card identifiers currently available
 * @param eventCardIds the event card identifiers currently available
 * @param sustenanceCardIds the sustenance card identifiers currently available
 * @param currentEra the current game era
 * @param currentRound the current round number
 */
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
    /**
     * Sends this event update to the specified virtual view.
     *
     * @param v the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
