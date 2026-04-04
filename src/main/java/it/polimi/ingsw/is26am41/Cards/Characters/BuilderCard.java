package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class BuilderCard extends CharacterCard{
    private final int discount;
    private final int endGamePP;

    public BuilderCard(int id, Era era, int discount, int endGamePP, int minPlayers) {
        super(CharacterType.BUILDER, id, era, minPlayers);
        this.discount = discount;
        this.endGamePP = endGamePP;
    }

    public int getDiscount() {
        return discount;
    }
    public int getEndGamePP() {
        return endGamePP;
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.addBuildersDiscount(discount);
        tribe.addBuildersPP(endGamePP);
        tribe.incrementBuilderCount();

        return true;
    }

    @Override
    public int getCountFromTribe(MyTribeInterface tribe) {
        return tribe.getBuilderCount();
    }
}
