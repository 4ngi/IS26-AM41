package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.ArtistStrategy;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.HunterStrategy;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CaveArtFoodPerArtist Tests")
class CaveArtFoodPerArtistTest {

    @Test
    @DisplayName("artist event gives food equal to artist count")
    void artistEventGivesFood() {
        CaveArtFoodPerArtist strategy = new CaveArtFoodPerArtist();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();

        EventCard artistEvent = new EventCard(false, new ArtistStrategy(), 3, 2, 2);

        strategy.onEvent(p, artistEvent);

        assertEquals(3, p.getFood());
    }

    @Test
    @DisplayName("non artist event gives no food")
    void nonArtistEventDoesNothing() {
        CaveArtFoodPerArtist strategy = new CaveArtFoodPerArtist();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();

        EventCard hunterEvent = new EventCard(false, new HunterStrategy(), 2, 0, 0);

        strategy.onEvent(p, hunterEvent);

        assertEquals(0, p.getFood());
    }

    @Test
    @DisplayName("artist event with zero artists gives zero food")
    void zeroArtists() {
        CaveArtFoodPerArtist strategy = new CaveArtFoodPerArtist();
        Player p = new Player("p", Totem.PURPLE);
        BuildingContext context = new BuildingContext();

        EventCard artistEvent = new EventCard(false, new ArtistStrategy(), 3, 2, 2);

        strategy.onEvent(p, artistEvent);

        assertEquals(0, p.getFood());
    }
}