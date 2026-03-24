package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Player.Player;

import javax.smartcardio.Card;

public class CharacterCard extends TribeCard implements Pickable {

    private CharacterType characterType;
    private int inventorIconType;
    private int shamanStars;
    private int builderDiscount;
    private int builderPP;
    private boolean hunterHasHam;

   // @Override
    public boolean addToTribe(Player player) {
       /* player.incPeopleCount();
        switch(characterType){
            case HUNTER:
                player.incHunterCount();
                if (hunterHasHam){
                    player.addFood(player.getHunterCount());
                }
                break;
            case SHAMAN:
                player.addShamanStars(shamanStars);
                break;
            case ARTIST:
                player.incArtistCount();
                break;
            case BUILDER:
                player.addBuildersDiscount(builderDiscount);
                player.addBuildersPP(builderPP);
                break;
            case INVENTOR:
                player.incInventorCount();
                player.addInventorIcon(inventorIconType);
                break;
            case GATHERER:
                player.addGatherersDiscount();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + characterType);
        }*/
        return true;
    }

    @Override
    public void addToRow(CardRow cardRow) {
        cardRow.addCharacterCard(this);
    }

    @Override
    public void removeFromRow(CardRow cardRow) {
        cardRow.removeCharacterCard(this);
    }

}
