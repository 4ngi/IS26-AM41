package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class Builder extends Character {
    private final int discount;
    private final int endGamePP;

    public Builder(int id, Era era, int discount, int endGamePP, int minPlayers) {
        super(id, era, minPlayers);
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
}
