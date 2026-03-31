package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AdditionalCard Tests")
class AdditionalCardTest {

    @Test
    @DisplayName("onEndRound adds EXTRA_PICK")
    void onEndRoundAddsExtraPick() {
        AdditionalCard strategy = new AdditionalCard();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        assertFalse(context.hasAddedValue(BuildingContext.AddedValue.EXTRA_PICK));

        strategy.onEndRound(p);

        assertTrue(context.hasAddedValue(BuildingContext.AddedValue.EXTRA_PICK));
    }

    @Test
    @DisplayName("calling twice keeps EXTRA_PICK active")
    void callingTwiceStillActive() {
        AdditionalCard strategy = new AdditionalCard();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        strategy.onEndRound(p);
        strategy.onEndRound(p);

        assertTrue(context.hasAddedValue(BuildingContext.AddedValue.EXTRA_PICK));
    }
}