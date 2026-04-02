package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.ShamanStrategy;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.ArtistStrategy;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("NoStarLoss Tests")
class NoStarLossTest {

    @Test
    @DisplayName("shaman event adds immunity")
    void shamanEventAddsImmunity() {
        NoStarLoss strategy = new NoStarLoss();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context =p.getBContext();

        EventCard shamanEvent = new EventCard(false, new ShamanStrategy(), 6, 2, 0);

        strategy.onEvent(p, shamanEvent);

        assertTrue(context.hasAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY));
    }

    @Test
    @DisplayName("non shaman event does not add immunity")
    void nonShamanEventDoesNothing() {
        NoStarLoss strategy = new NoStarLoss();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        EventCard artistEvent = new EventCard(false, new ArtistStrategy(), 3, 2, 2);

        strategy.onEvent(p, artistEvent);

        assertFalse(context.hasAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY));
    }
}