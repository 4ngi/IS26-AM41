package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public interface CharacterInterface extends Pickable, TribeCardInterface {

    //pickable
    @Override
    boolean addToTribe(PlayerInterface playerInterface);
    @Override
    void removeFromRow(CardRowInterface cardRowInterface);

    //tribe card
    @Override
    void addToRow(CardRowInterface cardRowInterface);

    int getMinPlayers();
}
