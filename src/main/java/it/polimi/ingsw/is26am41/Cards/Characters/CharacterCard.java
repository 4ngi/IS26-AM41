package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.CharacterType;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Cards.TribeCard;

public abstract class CharacterCard extends TribeCard implements CharacterCardInterface {

    private CharacterType characterType;

    //constructor
    public CharacterCard(CharacterType characterType,
                        int id,
                        Era era,
                        int minPlayers) {
        super(id, era, minPlayers);
        this.characterType = characterType;
    }

    public CharacterType getCharacterType() { return characterType; }

    @Override
    public void addToRow(CardRowInterface cardRowInterface) {
        cardRowInterface.addCharacterCard(this);
    }

    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {
        cardRowInterface.removeCharacterCard(this);
    }

}
