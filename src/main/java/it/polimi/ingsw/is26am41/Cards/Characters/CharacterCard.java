package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCard;
import it.polimi.ingsw.is26am41.Enums.Era;

public abstract class CharacterCard extends TribeCard implements CharacterCardInterface {

    public int minPlayers;

    //constructor
    public CharacterCard(int id,
                        Era era,
                        int minPlayers) {
        super(id, era);
        this.minPlayers = minPlayers;
    }

    @Override
    public void addToRow(CardRowInterface cardRowInterface) {cardRowInterface.addCharacterCard(this);
    }

    @Override
    public int getMinPlayers() {
        return minPlayers;
    }

    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {cardRowInterface.removeCharacterCard(this);
    }
}
