package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.Characters.CharacterType;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class SustenanceDiscount implements  BuildingStrategy {
    private final CharacterType cardType;
    private int prevCount = 0;
    //basta solo un int previousCount: ogni tipo tiene traccia

    public SustenanceDiscount(CharacterType cardType) {
        this.cardType = cardType;
    }

    @Override
    public void onSusEvent(PlayerInterface player) {
        // TODO: Bisogna modificare il nome sul json (per ora abbiamo messo nel nome il charachter type
        // che fornisce lo sconto)
        int currCount = switch (cardType) {
            case GATHERER -> player.getTribe().getGathererCount();
            case ARTIST   -> player.getTribe().getArtistCount();
            case INVENTOR -> player.getTribe().getInventorCount();
            default       -> 0;
        };
        int toAdd = currCount - prevCount;
        if (toAdd > 0) {
            player.getBContext().addSusDiscount(toAdd);
            prevCount = currCount;
        }
    }
}