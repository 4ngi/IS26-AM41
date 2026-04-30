package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;

public abstract class ViewInterface implements ModelObserver {

    protected final ClientActionsInterface client;

    protected ViewInterface(ClientActionsInterface client) {
        this.client = client;
    }

    public void run() {};
}
