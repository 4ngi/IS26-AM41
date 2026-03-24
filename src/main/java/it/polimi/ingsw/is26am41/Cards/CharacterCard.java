package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Player.Player;

public class CharacterCard extends TribeCard implements Pickable {

    private CharacterType characterType;
    private int inventorIconType;
    private int shamanStars;
    private int builderDiscount;
    private int builderPP;
    private boolean hunterHasHam;

    //constructor
    public CharacterCard(CharacterType characterType,
                         int inventorIconType,
                         int shamanStars,
                         int builderDiscount,
                         int builderPP,
                         boolean hunterHasHam) {

        this.characterType = characterType;
        this.inventorIconType = inventorIconType;
        this.shamanStars = shamanStars;
        this.builderDiscount = builderDiscount;
        this.builderPP = builderPP;
        this.hunterHasHam = hunterHasHam;
    }

    @Override
    public boolean addToTribe(Player player) {
        player.incrementTotCount();
        switch(characterType){
            case HUNTER:
                player.incrementHunterCount();
                if (hunterHasHam){
                    player.addFood(player.getHunterCount());
                }
                break;
            case SHAMAN:
                player.addShamanStars(shamanStars);
                break;
            case ARTIST:
                player.incrementArtistCount();
                break;
            case BUILDER:
                player.addBuildersDiscount(builderDiscount);
                player.addBuildersPP(builderPP);
                break;
            case INVENTOR:
                player.incrementInventorCount();
                player.addInventorIcon(inventorIconType);
                break;
            case GATHERER:
                player.addGatherersDiscount();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + characterType);
        }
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
