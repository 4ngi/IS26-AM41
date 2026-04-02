package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class ShamanStars implements BuildingStrategy {
    /*private final int stars;

    public ShamanStars(int stars) {
        this.stars = stars;
    }
    se voglio tenere food, allora devo mettere nel json che add 3 stars*/

    @Override
    public void onShamanEvent(PlayerInterface player) {
        player.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_STARS_BONUS);
    }
}
