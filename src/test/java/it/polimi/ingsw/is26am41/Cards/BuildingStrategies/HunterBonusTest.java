package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.HunterStrategy;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.ArtistStrategy;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HunterBonus Tests")
class HunterBonusTest {

    @Test
    @DisplayName("hunter event gives extra food and PP")
    void hunterEventBonus() {
        HunterBonus strategy = new HunterBonus();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        p.getTribe().incrementHunterCount();
        p.getTribe().incrementHunterCount();
        p.getTribe().incrementHunterCount();

        EventCard hunterEvent = new EventCard(false, new HunterStrategy(), 2, 0, 0);

        strategy.onEvent(p, hunterEvent);

        assertEquals(3, p.getFood());
        assertEquals(3, p.getPP());
    }

    @Test
    @DisplayName("non hunter event does nothing")
    void nonHunterEvent() {
        HunterBonus strategy = new HunterBonus();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        p.getTribe().incrementHunterCount();
        p.getTribe().incrementHunterCount();

        EventCard artistEvent = new EventCard(false, new ArtistStrategy(), 3, 2, 2);

        strategy.onEvent(p, artistEvent);

        assertEquals(0, p.getFood());
        assertEquals(0, p.getPP());
    }

    @Test
    @DisplayName("hunter event with zero hunters gives zero")
    void zeroHunters() {
        HunterBonus strategy = new HunterBonus();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        EventCard hunterEvent = new EventCard(false, new HunterStrategy(), 2, 0, 0);

        strategy.onEvent(p, hunterEvent);

        assertEquals(0, p.getFood());
        assertEquals(0, p.getPP());
    }
}