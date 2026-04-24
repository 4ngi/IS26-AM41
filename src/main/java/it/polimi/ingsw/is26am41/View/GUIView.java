package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;

public class GUIView extends ViewInterface{

    public GUIView(ClientActionsInterface client) {
        super(client);
    }

    @Override
    public void run() {}

    @Override
    public void onUpdate(String s) {

    }

    @Override
    public void onError(GameException e) {
        System.out.println(e.getMessage());
    }
}
