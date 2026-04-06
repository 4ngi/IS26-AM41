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

@DisplayName("HunterStrategy Tests")
class HunterStrategyTest {

    private HunterStrategy strategy;
    private EventCard eventCard;

    @BeforeEach
    void setUp() {
        strategy = new HunterStrategy();
        eventCard = new EventCard(false, strategy, 2, 0, 0, 150, SECOND,3);
    }

    private Player newPlayer(String name) {
        return new Player(name, Totem.PURPLE);
    }

    @Nested
    @DisplayName("resolve()")
    class ResolveTests {

        @Test
        @DisplayName("1 hunter")
        void oneHunter() {
            Player p = newPlayer("p");
            p.getTribe().incrementHunterCount();

            strategy.resolve(eventCard, List.of(p));

            assertEquals(1, p.getFood());
            assertEquals(2, p.getPP());
        }

        @Test
        @DisplayName("multiple hunters")
        void multipleHunters() {
            Player p = newPlayer("p");
            for (int i = 0; i < 5; i++) p.getTribe().incrementHunterCount();

            strategy.resolve(eventCard, List.of(p));

            assertEquals(5, p.getFood());
            assertEquals(10, p.getPP());
        }

        @Test
        @DisplayName("zero hunters")
        void zeroHunters() {
            Player p = newPlayer("p");

            strategy.resolve(eventCard, List.of(p));

            assertEquals(0, p.getFood());
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("multiple players independent")
        void multiplePlayersIndependent() {
            Player p1 = newPlayer("p1");
            Player p2 = newPlayer("p2");
            Player p3 = newPlayer("p3");

            for (int i = 0; i < 2; i++) p1.getTribe().incrementHunterCount();
            for (int i = 0; i < 4; i++) p2.getTribe().incrementHunterCount();

            strategy.resolve(eventCard, List.of(p1, p2, p3));

            assertEquals(2, p1.getFood());
            assertEquals(4, p1.getPP());

            assertEquals(4, p2.getFood());
            assertEquals(8, p2.getPP());

            assertEquals(0, p3.getFood());
            assertEquals(0, p3.getPP());
        }

        @Test
        @DisplayName("does not throw on empty player list")
        void emptyList() {
            assertDoesNotThrow(() -> strategy.resolve(eventCard, List.of()));
        }
    }
}