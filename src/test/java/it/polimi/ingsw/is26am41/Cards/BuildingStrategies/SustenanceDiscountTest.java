package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.CharacterType;
import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.SustenanceStrategy;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.HunterStrategy;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SustenanceDiscount Tests")
class SustenanceDiscountTest {

    @Test
    @DisplayName("gatherer count adds discount on sustenance event")
    void gathererDiscount() {
        SustenanceDiscount strategy = new SustenanceDiscount(CharacterType.GATHERER);
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        p.getTribe().incrementGathererCount();
        p.getTribe().incrementGathererCount();

        EventCard sustenanceEvent = new EventCard(false, new SustenanceStrategy(), 0, 4, 0);

        strategy.onEvent(p, sustenanceEvent);

        assertEquals(2, context.getSusDiscount());
    }

    @Test
    @DisplayName("artist count adds discount on sustenance event")
    void artistDiscount() {
        SustenanceDiscount strategy = new SustenanceDiscount(CharacterType.ARTIST);
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();

        EventCard sustenanceEvent = new EventCard(false, new SustenanceStrategy(), 0, 4, 0);

        strategy.onEvent(p, sustenanceEvent);

        assertEquals(3, context.getSusDiscount());
    }

    @Test
    @DisplayName("inventor count adds discount on sustenance event")
    void inventorDiscount() {
        SustenanceDiscount strategy = new SustenanceDiscount(CharacterType.INVENTOR);
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        p.getTribe().addInventorIcon(it.polimi.ingsw.is26am41.Cards.InventorIconType.BOWL);
        p.getTribe().addInventorIcon(it.polimi.ingsw.is26am41.Cards.InventorIconType.STARFISH);

        EventCard sustenanceEvent = new EventCard(false, new SustenanceStrategy(), 0, 4, 0);

        strategy.onEvent(p, sustenanceEvent);

        assertEquals(2, context.getSusDiscount());
    }

    @Test
    @DisplayName("non sustenance event does nothing")
    void nonSustenanceEvent() {
        SustenanceDiscount strategy = new SustenanceDiscount(CharacterType.GATHERER);
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        p.getTribe().incrementGathererCount();
        p.getTribe().incrementGathererCount();

        EventCard hunterEvent = new EventCard(false, new HunterStrategy(), 2, 0, 0);

        strategy.onEvent(p, hunterEvent);

        assertEquals(0, context.getSusDiscount());
    }

    @Test
    @DisplayName("calling again without new cards gives no extra discount")
    void noDoubleCountWithoutNewCards() {
        SustenanceDiscount strategy = new SustenanceDiscount(CharacterType.GATHERER);
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        p.getTribe().incrementGathererCount();
        p.getTribe().incrementGathererCount();

        EventCard sustenanceEvent = new EventCard(false, new SustenanceStrategy(), 0, 4, 0);

        strategy.onEvent(p, sustenanceEvent);
        strategy.onEvent(p, sustenanceEvent);

        assertEquals(2, context.getSusDiscount());
    }

    @Test
    @DisplayName("new cards after first call add only the delta")
    void addsOnlyDelta() {
        SustenanceDiscount strategy = new SustenanceDiscount(CharacterType.GATHERER);
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = p.getBContext();

        EventCard sustenanceEvent = new EventCard(false, new SustenanceStrategy(), 0, 4, 0);

        p.getTribe().incrementGathererCount();
        strategy.onEvent(p, sustenanceEvent);
        assertEquals(1, context.getSusDiscount());

        p.getTribe().incrementGathererCount();
        p.getTribe().incrementGathererCount();
        strategy.onEvent(p, sustenanceEvent);

        assertEquals(3, context.getSusDiscount());
    }

    @Test
    @DisplayName("unsupported character type adds no discount")
    void unsupportedTypeAddsNoDiscount() {
        SustenanceDiscount strategy = new SustenanceDiscount(CharacterType.HUNTER);
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        p.getTribe().incrementHunterCount();
        p.getTribe().incrementHunterCount();

        EventCard sustenanceEvent = new EventCard(false, new SustenanceStrategy(), 0, 4, 0);

        strategy.onEvent(p, sustenanceEvent);

        assertEquals(0, context.getSusDiscount());
    }
}