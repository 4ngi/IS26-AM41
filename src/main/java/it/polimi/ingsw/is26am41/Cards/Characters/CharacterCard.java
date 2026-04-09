package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Cards.TribeCard;

public abstract class CharacterCard extends TribeCard implements CharacterCardInterface {

    //constructor
    public CharacterCard(int id,
                        Era era,
                        int minPlayers) {
        super(id, era, minPlayers);
    }

    @Override
    public void addToRow(CardRowInterface cardRowInterface) {cardRowInterface.addCharacterCard(this);
    }

    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {cardRowInterface.removeCharacterCard(this);
    }
}
