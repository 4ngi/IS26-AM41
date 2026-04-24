//package it.polimi.ingsw.is26am41.Model.Game.Events;
//
//
//import it.polimi.ingsw.is26am41.Network.VirtualView;
//
//import java.rmi.RemoteException;
//import java.util.Map;
//
//public record GameEndedEvent(
//        Map<String, Integer> finalScores
//) implements GameEventInterface {
//    @Override
//    public void accept(VirtualView v) throws RemoteException {
//        v.showUpdate(this);
//    }
//}
