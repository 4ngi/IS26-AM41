package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Player.Player;

import javax.smartcardio.Card;

public class CharacterCard extends TribeCard implements Pickable {


    @Override
    public boolean addToTribe(Player player) {
        return false;
    }

    @Override
    public void removeFromRow(CardRow cardRow) {

    }

    @Override
    public void addToRow(CardRow cardRow) {

    }
}
