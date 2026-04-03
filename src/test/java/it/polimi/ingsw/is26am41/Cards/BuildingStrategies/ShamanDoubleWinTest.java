package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.ShamanStrategy;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.HunterStrategy;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ShamanDoubleWin Tests")
class ShamanDoubleWinTest {

    @Test
    @DisplayName("shaman event adds double win")
    void shamanEventAddsDoubleWin() {
        ShamanDoubleWin strategy = new ShamanDoubleWin();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        EventCard shamanEvent = new EventCard(false, new ShamanStrategy(), 6, 2, 0);

        strategy.onEvent(p, shamanEvent);

        assertTrue(context.hasAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN));
    }

    @Test
    @DisplayName("non shaman event does nothing")
    void nonShamanEventDoesNothing() {
        ShamanDoubleWin strategy = new ShamanDoubleWin();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        EventCard hunterEvent = new EventCard(false, new HunterStrategy(), 2, 0, 0);

        strategy.onEvent(p, hunterEvent);

        assertFalse(context.hasAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN));
    }
}