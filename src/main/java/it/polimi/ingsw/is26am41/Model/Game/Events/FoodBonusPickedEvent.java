package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents the result of a player receiving a food bonus from an offer tile.
 *
 * @param playerNickname the nickname of the player receiving the food bonus
 * @param foodGained the amount of food gained by the player
 * @param freedTile the offer tile freed after the bonus is resolved
 * @param slotSet the turn order slot assigned during the turn transition
 */
public record FoodBonusPickedEvent(
        String playerNickname,
        int foodGained,
        TileFreedDTO freedTile,
        SlotSetDTO slotSet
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