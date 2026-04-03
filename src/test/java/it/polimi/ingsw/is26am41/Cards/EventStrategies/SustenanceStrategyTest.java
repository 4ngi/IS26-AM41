package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SustenanceStrategy Tests")
class SustenanceStrategyTest {

    private SustenanceStrategy strategy;
    private EventCard eventCard;

    @BeforeEach
    void setUp() {
        strategy = new SustenanceStrategy();
        eventCard = new EventCard(false, strategy, 0, 4, 0, 3, Era.FIRST, 1);
    }

    private Player newPlayer(String name) {
        return new Player(name, Totem.PURPLE);
    }

    private void addTot(Player p, int n) {
        for (int i = 0; i < n; i++) p.getTribe().incrementTotCount();
    }

    @Nested
    @DisplayName("resolve()")
    class ResolveTests {

        @Test
        @DisplayName("enough food pays exact amount")
        void enoughFoodPays() {
            Player p = newPlayer("p");
            addTot(p, 6);
            p.addFood(10);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(4, p.getFood());
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("exact food pays all and loses no points")
        void exactFood() {
            Player p = newPlayer("p");
            addTot(p, 5);
            p.addFood(5);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(0, p.getFood());
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("not enough food loses PP")
        void notEnoughFood() {
            Player p = newPlayer("p");
            addTot(p, 7);
            p.addFood(2);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(0, p.getFood());
            assertEquals(-20, p.getPP()); // (7-2)*4
        }

        @Test
        @DisplayName("zero food loses full PP penalty")
        void zeroFood() {
            Player p = newPlayer("p");
            addTot(p, 4);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(0, p.getFood());
            assertEquals(-16, p.getPP());
        }

        @Test
        @DisplayName("zero tot count does nothing")
        void zeroTotCount() {
            Player p = newPlayer("p");
            p.addFood(5);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(5, p.getFood());
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("gatherer discount reduces cost")
        void gathererDiscount() {
            Player p = newPlayer("p");
            addTot(p, 8);
            p.getTribe().incrementGathererCount(); // -3
            p.addFood(10);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(5, p.getFood());
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("multiple gatherers stack discount")
        void multipleGatherers() {
            Player p = newPlayer("p");
            addTot(p, 10);
            p.getTribe().incrementGathererCount(); // -3
            p.getTribe().incrementGathererCount(); // -3
            p.addFood(10);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(6, p.getFood()); // toPay = 10 - 6 = 4
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("building context discount reduces cost")
        void buildingContextDiscount() {
            Player p = newPlayer("p");
            addTot(p, 8);
            p.getBContext().addSusDiscount(2);
            p.addFood(10);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(4, p.getFood());
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("combined discounts reduce cost")
        void combinedDiscounts() {
            Player p = newPlayer("p");
            addTot(p, 10);
            p.getTribe().incrementGathererCount(); // -3
            p.getBContext().addSusDiscount(2);     // -2
            p.addFood(10);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(5, p.getFood()); // 10 - 3 - 2 = 5
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("discounts larger than cost clamp to zero")
        void discountsClampToZero() {
            Player p = newPlayer("p");
            addTot(p, 4);
            p.getTribe().incrementGathererCount(); // -3
            p.getBContext().addSusDiscount(10);
            p.addFood(7);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(7, p.getFood());
            assertEquals(0, p.getPP());
        }

        @Test
        @DisplayName("multiple players independent")
        void multiplePlayersIndependent() {
            Player p1 = newPlayer("p1");
            Player p2 = newPlayer("p2");
            Player p3 = newPlayer("p3");

            addTot(p1, 6); p1.addFood(10);
            addTot(p2, 7); p2.addFood(2);
            addTot(p3, 0); p3.addFood(3);

            strategy.resolve(eventCard, List.of(p1, p2, p3));

            assertEquals(4, p1.getFood());
            assertEquals(0, p1.getPP());

            assertEquals(0, p2.getFood());
            assertEquals(-20, p2.getPP());

            assertEquals(3, p3.getFood());
            assertEquals(0, p3.getPP());
        }

        @Test
        @DisplayName("does not throw on empty player list")
        void emptyList() {
            assertDoesNotThrow(() -> strategy.resolve(eventCard, List.of()));
        }
    }
}