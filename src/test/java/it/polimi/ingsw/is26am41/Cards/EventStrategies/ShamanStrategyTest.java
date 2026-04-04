package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext;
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

@DisplayName("ShamanStrategy Tests")
class ShamanStrategyTest {

    private ShamanStrategy strategy;
    private EventCard eventCard;

    @BeforeEach
    void setUp() {
        strategy = new ShamanStrategy();
        eventCard = new EventCard(false, strategy, 6, 2, 0, 150, SECOND,3);
    }

    private Player newPlayer(String name) {
        return new Player(name, Totem.PURPLE);
    }

    @Nested
    @DisplayName("resolve()")
    class ResolveTests {

        @Test
        @DisplayName("max wins min loses")
        void maxWinsMinLoses() {
            Player winner = newPlayer("winner");
            Player loser = newPlayer("loser");

            winner.getTribe().addShamanStars(5);
            loser.getTribe().addShamanStars(1);

            strategy.resolve(eventCard, List.of(winner, loser));

            assertEquals(6, winner.getPP());
            assertEquals(-2, loser.getPP());
        }

        @Test
        @DisplayName("Coverage: SHAMAN_STARS_BONUS branch")
        void testShamanStarsBonusBranch() {
            Player p1 = newPlayer("p1");
            Player p2 = newPlayer("p2");

            // p1 ha 2 stelle base + 3 bonus = 5 totali (WINNER)
            p1.getTribe().addShamanStars(2);
            p1.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_STARS_BONUS);

            // p2 ha 4 stelle base (LOSER)
            p2.getTribe().addShamanStars(4);

            strategy.resolve(eventCard, List.of(p1, p2));

            assertEquals(6, p1.getPP(), "p1 should win because 2+3 > 4");
            assertEquals(-2, p2.getPP(), "p2 should lose because 4 < 5");
        }

        @Test
        @DisplayName("multiple winners tie at max")
        void multipleWinnersTieAtMax() {
            Player p1 = newPlayer("p1");
            Player p2 = newPlayer("p2");
            Player p3 = newPlayer("p3");

            p1.getTribe().addShamanStars(5);
            p2.getTribe().addShamanStars(5);
            p3.getTribe().addShamanStars(1);

            strategy.resolve(eventCard, List.of(p1, p2, p3));

            assertEquals(6, p1.getPP());
            assertEquals(6, p2.getPP());
            assertEquals(-2, p3.getPP());
        }

        @Test
        @DisplayName("multiple losers tie at min")
        void multipleLosersTieAtMin() {
            Player p1 = newPlayer("p1");
            Player p2 = newPlayer("p2");
            Player p3 = newPlayer("p3");

            p1.getTribe().addShamanStars(5);
            p2.getTribe().addShamanStars(1);
            p3.getTribe().addShamanStars(1);

            strategy.resolve(eventCard, List.of(p1, p2, p3));

            assertEquals(6, p1.getPP());
            assertEquals(-2, p2.getPP());
            assertEquals(-2, p3.getPP());
        }

        @Test
        @DisplayName("double win doubles only winner reward")
        void doubleWin() {
            Player winner = newPlayer("winner");
            Player loser = newPlayer("loser");

            winner.getTribe().addShamanStars(6);
            loser.getTribe().addShamanStars(2);
            winner.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN);

            strategy.resolve(eventCard, List.of(winner, loser));

            assertEquals(12, winner.getPP());
            assertEquals(-2, loser.getPP());
        }

        @Test
        @DisplayName("immunity protects loser from penalty")
        void immunityProtectsLoser() {
            Player winner = newPlayer("winner");
            Player loser = newPlayer("loser");

            winner.getTribe().addShamanStars(6);
            loser.getTribe().addShamanStars(2);
            loser.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY);

            strategy.resolve(eventCard, List.of(winner, loser));

            assertEquals(6, winner.getPP());
            assertEquals(0, loser.getPP());
        }

        @Test
        @DisplayName("winner with both double win and immunity still only gets double reward")
        void winnerWithBothFlags() {
            Player winner = newPlayer("winner");
            Player loser = newPlayer("loser");

            winner.getTribe().addShamanStars(7);
            loser.getTribe().addShamanStars(1);

            winner.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN);
            winner.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY);

            strategy.resolve(eventCard, List.of(winner, loser));

            assertEquals(12, winner.getPP());
            assertEquals(-2, loser.getPP());
        }

        @Test
        @DisplayName("all same stars reveals current code behaviour")
        void allSameStars() {
            Player p1 = newPlayer("p1");
            Player p2 = newPlayer("p2");

            p1.getTribe().addShamanStars(3);
            p2.getTribe().addShamanStars(3);

            strategy.resolve(eventCard, List.of(p1, p2));

            // comportamento attuale
            assertEquals(4, p1.getPP()); // +6 -2
            assertEquals(4, p2.getPP()); // +6 -2
        }

        @Test
        @DisplayName("single player both wins and loses with current code")
        void singlePlayerCase() {
            Player p = newPlayer("solo");
            p.getTribe().addShamanStars(5);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(4, p.getPP()); // +6 -2
        }

        @Test
        @DisplayName("single player with immunity only wins")
        void singlePlayerWithImmunity() {
            Player p = newPlayer("solo");
            p.getTribe().addShamanStars(5);
            p.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(6, p.getPP());
        }

        @Test
        @DisplayName("single player with double win and immunity")
        void singlePlayerDoubleWinAndImmunity() {
            Player p = newPlayer("solo");
            p.getTribe().addShamanStars(5);
            p.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_DOUBLE_WIN);
            p.getBContext().addAddedValue(BuildingContext.AddedValue.SHAMAN_IMMUNITY);

            strategy.resolve(eventCard, List.of(p));

            assertEquals(12, p.getPP());
        }

        @Test
        @DisplayName("does not throw on empty player list")
        void emptyList() {
            assertDoesNotThrow(() -> strategy.resolve(eventCard, List.of()));
        }
    }
}