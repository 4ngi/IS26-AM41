package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static it.polimi.ingsw.is26am41.Cards.Era.SECOND;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ArtistStrategy Tests")
class ArtistStrategyTest {

    private ArtistStrategy strategy;
    private EventCard eventCard;

    @BeforeEach
    void setUp() {
        strategy = new ArtistStrategy();
        eventCard = new EventCard(false, strategy, 3, 5, 2, 150, SECOND,3);
    }

    private Player newPlayer(String name) {
        return new Player(name, Totem.PURPLE);
    }

    @Nested
    @DisplayName("resolve()")
    class ResolveTests {

        @Test
        @DisplayName("below threshold loses points")
        void belowThreshold() {
            Player p = newPlayer("p");
            p.getTribe().incrementArtistCount();

            strategy.resolve(eventCard, List.of(p));

            assertEquals(-5, p.getPP());
        }

        @Test
        @DisplayName("exact threshold wins")
        void exactThreshold() {
            Player p = newPlayer("p");
            p.getTribe().incrementArtistCount();
            p.getTribe().incrementArtistCount();

            strategy.resolve(eventCard, List.of(p));

            assertEquals(6, p.getPP());
        }

        @Test
        @DisplayName("above threshold wins")
        void aboveThreshold() {
            Player p = newPlayer("p");
            for (int i = 0; i < 4; i++) p.getTribe().incrementArtistCount();

            strategy.resolve(eventCard, List.of(p));

            assertEquals(12, p.getPP());
        }

        @Test
        @DisplayName("zero artists loses")
        void zeroArtists() {
            Player p = newPlayer("p");

            strategy.resolve(eventCard, List.of(p));

            assertEquals(-5, p.getPP());
        }

        @Test
        @DisplayName("mixed players")
        void mixedPlayers() {
            Player p1 = newPlayer("p1");
            Player p2 = newPlayer("p2");
            Player p3 = newPlayer("p3");

            for (int i = 0; i < 3; i++) p1.getTribe().incrementArtistCount();
            p2.getTribe().incrementArtistCount();

            strategy.resolve(eventCard, List.of(p1, p2, p3));

            assertEquals(9, p1.getPP());
            assertEquals(-5, p2.getPP());
            assertEquals(-5, p3.getPP());
        }

        @Test
        @DisplayName("does not throw on empty player list")
        void emptyList() {
            assertDoesNotThrow(() -> strategy.resolve(eventCard, List.of()));
        }
    }
}