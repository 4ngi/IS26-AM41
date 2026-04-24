package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCard;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

public abstract class Character extends TribeCard implements CharacterInterface {

    public int minPlayers;

    //constructor
    public Character(int id,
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
