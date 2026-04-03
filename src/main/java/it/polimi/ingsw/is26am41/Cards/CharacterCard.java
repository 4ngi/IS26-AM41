package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class CharacterCard extends TribeCard implements CharacterCardInterface {

    private CharacterType characterType;
    private InventorIconType inventorIconType;
    private int shamanStars;
    private int builderDiscount;
    private int builderPP;
    private boolean hunterHasHam;
    int id;
    Era era;

    //constructor
    public CharacterCard(int id,
                         Era era,
                         CharacterType characterType,
                         InventorIconType inventorIconType,
                         int shamanStars,
                         int builderDiscount,
                         int builderPP,
                         boolean hunterHasHam
    ) {

        this.characterType = characterType;
        this.inventorIconType = inventorIconType;
        this.shamanStars = shamanStars;
        this.builderDiscount = builderDiscount;
        this.builderPP = builderPP;
        this.hunterHasHam = hunterHasHam;
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();
        tribe.incrementTotCount();
        switch(characterType){
            case HUNTER:
                tribe.incrementHunterCount();
                if (hunterHasHam){
                    playerInterface.addFood(tribe.getHunterCount());
                }
                break;
            case SHAMAN:
                tribe.addShamanStars(shamanStars);
                break;
            case ARTIST:
                tribe.incrementArtistCount();
                break;
            case BUILDER:
                tribe.addBuildersDiscount(builderDiscount);
                tribe.addBuildersPP(builderPP);
                break;
            case INVENTOR:
                tribe.addInventorIcon(inventorIconType);
                break;
            case GATHERER:
                tribe.incrementGathererCount();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + characterType);
        }
        return true;
    }

    @Override
    public void addToRow(CardRowInterface cardRowInterface) {
        cardRowInterface.addCharacterCard(this);
    }

    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {
        cardRowInterface.removeCharacterCard(this);
    }

}
