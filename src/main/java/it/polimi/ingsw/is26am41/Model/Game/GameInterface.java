package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Observer;

public interface GameInterface {
    void addObserver(Observer observer);

    void addPlayer(String nickname, Totem totem) throws JoinGameException;

    void managePlaceTotem(PlayerInterface player, OfferTileInterface tile) throws PlaceTotemException;

    void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) throws PickCardException;

}
