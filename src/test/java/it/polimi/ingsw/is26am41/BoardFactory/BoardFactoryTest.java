package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test suite for {@link BoardFactory}.
 *
 * <p>Covers all factory methods responsible for building the game board components:
 * tribe deck, building deck, offer track, and turn order tile.
 * Each nested class targets a single factory method in isolation.</p>
 */
@DisplayName("BoardFactory")
class BoardFactoryTest {

    private static BoardFactory factory;

    @BeforeAll
    static void init() {
        factory = new BoardFactory();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // buildTribeDeck
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Tests for {@link BoardFactory#buildTribeDeck(int)}.
     *
     * <p>Verifies that the tribe deck is correctly assembled based on the number
     * of players, including character eligibility, era ordering, event placement,
     * total size, and input validation.</p>
     */
    @Nested
    @DisplayName("buildTribeDeck")
    class BuildTribeDeckTest {

        /**
         * Helper method that fully drains a {@link TribeDeckInterface} and returns all its cards.
         *
         * @param deck the deck to drain
         * @return list of all cards in the deck
         */
        private ArrayList<TribeCardInterface> drainDeck(TribeDeckInterface deck) {
            return deck.draw(Integer.MAX_VALUE);
        }

        /**
         * Verifies that {@link BoardFactory#buildTribeDeck(int)} excludes any
         * {@link CharacterInterface} whose {@code minPlayers} exceeds the given player count.
         *
         * <p>Component under test: {@code BoardFactory} — character filtering logic.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — excludes characters whose minPlayers exceeds numPlayers")
        void buildTribeDeck_WithNPlayersConfiguration_ExcludesIneligibleCharacters() {
            for (int p = 2; p <= 5; p++) {
                // Arrange
                final int numPlayers = p;

                // Act
                ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(numPlayers));

                // Assert
                for (TribeCardInterface card : cards) {
                    if (card instanceof CharacterInterface character) {
                        assertTrue(
                                character.getMinPlayers() <= numPlayers,
                                "Character id=" + character.getId()
                                        + " has minPlayers=" + character.getMinPlayers()
                                        + " but deck is built for " + numPlayers + " players"
                        );
                    }
                }
            }
        }

        /**
         * Verifies that the number of {@link CharacterInterface} cards in the deck
         * is non-decreasing as the number of players increases from 2 to 5.
         *
         * <p>Component under test: {@code BoardFactory} — character count scaling logic.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — character count is non-decreasing as numPlayers increases")
        void buildTribeDeck_WithIncreasingNumPlayers_CharacterCountIsMonotone() {
            // Arrange
            long previousCount = 0;

            for (int p = 2; p <= 5; p++) {
                // Act
                long currentCount = drainDeck(factory.buildTribeDeck(p)).stream()
                        .filter(card -> card instanceof CharacterInterface)
                        .count();

                // Assert
                assertTrue(
                        currentCount >= previousCount,
                        "Deck for " + p + " players has " + currentCount
                                + " character cards, fewer than the previous deck (" + previousCount + ")"
                );

                previousCount = currentCount;
            }
        }

        /**
         * Verifies that the two final {@link EventInterface} cards occupy exactly
         * the last two positions of the deck produced by {@link BoardFactory#buildTribeDeck(int)}.
         *
         * <p>Component under test: {@code BoardFactory} — final event placement logic.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — final events occupy exactly the last two positions")
        void buildTribeDeck_WithAnyValidNumPlayers_FinalEventsAreLastTwo() {
            for (int p = 2; p <= 5; p++) {
                // Arrange
                final int numPlayers = p;

                // Act
                ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(numPlayers));
                int size = cards.size();

                // Assert
                assertTrue(size >= 2, "Deck is too small for " + numPlayers + " players");
                assertInstanceOf(EventInterface.class, cards.get(size - 2));
                assertInstanceOf(EventInterface.class, cards.get(size - 1));
                assertTrue(((EventInterface) cards.get(size - 2)).isFinal());
                assertTrue(((EventInterface) cards.get(size - 1)).isFinal());
            }
        }

        /**
         * Verifies that no final {@link EventInterface} appears before the last two positions
         * in the deck produced by {@link BoardFactory#buildTribeDeck(int)}.
         *
         * <p>Component under test: {@code BoardFactory} — final event placement constraint.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — no final event appears before the last two positions")
        void buildTribeDeck_WithFourPlayers_NoFinalEventBeforeLastTwoPositions() {
            // Arrange
            final int NUM_PLAYERS = 4;

            // Act
            ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(NUM_PLAYERS));
            int size = cards.size();

            // Assert
            for (int i = 0; i < size - 2; i++) {
                if (cards.get(i) instanceof EventInterface event) {
                    assertFalse(
                            event.isFinal(),
                            "Final event found at position " + i
                                    + ", but final events must only appear in the last 2 positions"
                    );
                }
            }
        }

        /**
         * Verifies that non-final cards in the deck produced by {@link BoardFactory#buildTribeDeck(int)}
         * are grouped in era order: Era I → Era II → Era III, before the final events.
         *
         * <p>Component under test: {@code BoardFactory} — era ordering logic.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — eras are ordered I → II → III before final events")
        void buildTribeDeck_WithFourPlayers_EraOrderingIsRespected() {
            // Arrange
            final int NUM_PLAYERS = 4;

            // Act
            ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(NUM_PLAYERS));
            List<TribeCardInterface> nonFinalCards = cards.subList(0, cards.size() - 2);

            int lastEraI    = -1;
            int firstEraII  = Integer.MAX_VALUE;
            int lastEraII   = -1;
            int firstEraIII = Integer.MAX_VALUE;

            for (int i = 0; i < nonFinalCards.size(); i++) {
                Era era = nonFinalCards.get(i).getEra();
                switch (era) {
                    case I  -> lastEraI = i;
                    case II -> { firstEraII = Math.min(firstEraII, i); lastEraII = i; }
                    case III -> firstEraIII = Math.min(firstEraIII, i);
                }
            }

            // Assert
            if (lastEraI >= 0 && firstEraII < Integer.MAX_VALUE) {
                assertTrue(lastEraI < firstEraII,
                        "An Era I card appears after an Era II card");
            }
            if (lastEraII >= 0 && firstEraIII < Integer.MAX_VALUE) {
                assertTrue(lastEraII < firstEraIII,
                        "An Era II card appears after an Era III card");
            }
        }

        /**
         * Verifies that the total size of the deck produced by {@link BoardFactory#buildTribeDeck(int)}
         * matches the sum of eligible characters, regular events, and final events
         * as provided by {@link CardRepository}.
         *
         * <p>Component under test: {@code BoardFactory} + {@code CardRepository} — deck size consistency.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — total deck size matches CardRepository data")
        void buildTribeDeck_WithThreePlayers_TotalSizeMatchesRepositoryData() {
            // Arrange
            final int NUM_PLAYERS = 3;
            CardRepository repository = new CardRepository();

            long eligibleCharacters = repository.getAllCharacterCards().stream()
                    .filter(c -> c.getMinPlayers() <= NUM_PLAYERS)
                    .count();
            long regularEvents = repository.getAllEventCards().stream()
                    .filter(e -> !e.isFinal())
                    .count();
            long finalEvents = repository.getAllEventCards().stream()
                    .filter(EventInterface::isFinal)
                    .count();

            long expectedSize = eligibleCharacters + regularEvents + finalEvents;

            // Act
            long actualSize = drainDeck(factory.buildTribeDeck(NUM_PLAYERS)).size();

            // Assert
            assertEquals(expectedSize, actualSize);
        }

        /**
         * Verifies that {@link BoardFactory#buildTribeDeck(int)} throws
         * {@link IllegalArgumentException} when called with an invalid player count
         * (less than 2 or greater than 5).
         *
         * <p>Component under test: {@code BoardFactory} — input validation.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — throws IllegalArgumentException for numPlayers out of range")
        void buildTribeDeck_WithInvalidNumPlayers_ThrowsIllegalArgumentException() {
            // Arrange
            final int TOO_FEW      = 1;
            final int TOO_MANY     = 6;
            final int ZERO         = 0;
            final int NEGATIVE     = -1;

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(TOO_FEW));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(TOO_MANY));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(ZERO));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(NEGATIVE));
        }

        /**
         * Verifies that {@link BoardFactory#buildTribeDeck(int)} accepts the boundary
         * values of 2 and 5 players without throwing any exception.
         *
         * <p>Component under test: {@code BoardFactory} — boundary input validation.</p>
         */
        @Test
        @DisplayName("buildTribeDeck — accepts boundary values numPlayers=2 and numPlayers=5")
        void buildTribeDeck_WithBoundaryNumPlayers_DoesNotThrow() {
            // Arrange
            final int MIN_PLAYERS = 2;
            final int MAX_PLAYERS = 5;

            // Act & Assert
            assertDoesNotThrow(() -> factory.buildTribeDeck(MIN_PLAYERS));
            assertDoesNotThrow(() -> factory.buildTribeDeck(MAX_PLAYERS));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // buildBuildingDeck
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Tests for {@link BoardFactory#buildBuildingDeck(int)}.
     *
     * <p>Verifies that the building deck is assembled with the correct number of
     * cards per era for each player count, that no cross-era contamination occurs,
     * that counts are stable across builds, and that invalid inputs are rejected.</p>
     */
    @Nested
    @DisplayName("buildBuildingDeck")
    class BuildBuildingDeckTest {

        /**
         * Verifies that {@link BoardFactory#buildBuildingDeck(int)} with 2 players
         * produces exactly 1 Era I, 2 Era II, and 3 Era III building cards.
         *
         * <p>Component under test: {@code BoardFactory} — building card count for 2 players.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — 2 players produces 1 / 2 / 3 cards per era")
        void buildBuildingDeck_WithTwoPlayers_ReturnsCorrectCardCountPerEra() {
            // Arrange & Act
            BuildingDeckInterface deck = factory.buildBuildingDeck(2);

            // Assert
            assertEquals(1, deck.revealEra(Era.I).size());
            assertEquals(2, deck.revealEra(Era.II).size());
            assertEquals(3, deck.revealEra(Era.III).size());
        }

        /**
         * Verifies that {@link BoardFactory#buildBuildingDeck(int)} with 3 players
         * produces exactly 2 Era I, 2 Era II, and 4 Era III building cards.
         *
         * <p>Component under test: {@code BoardFactory} — building card count for 3 players.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — 3 players produces 2 / 2 / 4 cards per era")
        void buildBuildingDeck_WithThreePlayers_ReturnsCorrectCardCountPerEra() {
            // Arrange & Act
            BuildingDeckInterface deck = factory.buildBuildingDeck(3);

            // Assert
            assertEquals(2, deck.revealEra(Era.I).size());
            assertEquals(2, deck.revealEra(Era.II).size());
            assertEquals(4, deck.revealEra(Era.III).size());
        }

        /**
         * Verifies that {@link BoardFactory#buildBuildingDeck(int)} with 4 players
         * produces exactly 2 Era I, 3 Era II, and 4 Era III building cards.
         *
         * <p>Component under test: {@code BoardFactory} — building card count for 4 players.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — 4 players produces 2 / 3 / 4 cards per era")
        void buildBuildingDeck_WithFourPlayers_ReturnsCorrectCardCountPerEra() {
            // Arrange & Act
            BuildingDeckInterface deck = factory.buildBuildingDeck(4);

            // Assert
            assertEquals(2, deck.revealEra(Era.I).size());
            assertEquals(3, deck.revealEra(Era.II).size());
            assertEquals(4, deck.revealEra(Era.III).size());
        }

        /**
         * Verifies that {@link BoardFactory#buildBuildingDeck(int)} with 5 players
         * produces exactly 2 Era I, 3 Era II, and 5 Era III building cards.
         *
         * <p>Component under test: {@code BoardFactory} — building card count for 5 players.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — 5 players produces 2 / 3 / 5 cards per era")
        void buildBuildingDeck_WithFivePlayers_ReturnsCorrectCardCountPerEra() {
            // Arrange & Act
            BuildingDeckInterface deck = factory.buildBuildingDeck(5);

            // Assert
            assertEquals(2, deck.revealEra(Era.I).size());
            assertEquals(3, deck.revealEra(Era.II).size());
            assertEquals(5, deck.revealEra(Era.III).size());
        }

        /**
         * Verifies that each {@link BuildingInterface} card revealed per era
         * belongs exclusively to that era (no cross-era contamination).
         *
         * <p>Component under test: {@code BoardFactory} — building era assignment.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — every revealed card belongs to the correct era")
        void buildBuildingDeck_WithFourPlayers_NoCrossEraContamination() {
            // Arrange & Act
            BuildingDeckInterface deck = factory.buildBuildingDeck(4);

            // Assert
            for (BuildingInterface building : deck.revealEra(Era.I)) {
                assertEquals(Era.I, building.getEra());
            }
            for (BuildingInterface building : deck.revealEra(Era.II)) {
                assertEquals(Era.II, building.getEra());
            }
            for (BuildingInterface building : deck.revealEra(Era.III)) {
                assertEquals(Era.III, building.getEra());
            }
        }

        /**
         * Verifies that two consecutive calls to {@link BoardFactory#buildBuildingDeck(int)}
         * with the same player count produce decks with identical card counts per era.
         *
         * <p>Component under test: {@code BoardFactory} — deck build determinism.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — card counts per era are stable across consecutive builds")
        void buildBuildingDeck_CalledTwiceWithSameNumPlayers_ProducesStableCardCounts() {
            // Arrange & Act
            BuildingDeckInterface first  = factory.buildBuildingDeck(4);
            BuildingDeckInterface second = factory.buildBuildingDeck(4);

            // Assert
            assertEquals(first.revealEra(Era.I).size(),   second.revealEra(Era.I).size());
            assertEquals(first.revealEra(Era.II).size(),  second.revealEra(Era.II).size());
            assertEquals(first.revealEra(Era.III).size(), second.revealEra(Era.III).size());
        }

        /**
         * Verifies that {@link BoardFactory#buildBuildingDeck(int)} throws
         * {@link IllegalArgumentException} when called with an invalid player count.
         *
         * <p>Component under test: {@code BoardFactory} — input validation.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — throws IllegalArgumentException for numPlayers out of range")
        void buildBuildingDeck_WithInvalidNumPlayers_ThrowsIllegalArgumentException() {
            // Arrange
            final int TOO_FEW  = 1;
            final int TOO_MANY = 6;
            final int ZERO     = 0;
            final int NEGATIVE = -1;

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(TOO_FEW));
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(TOO_MANY));
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(ZERO));
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(NEGATIVE));
        }

        /**
         * Verifies that {@link BoardFactory#buildBuildingDeck(int)} throws
         * {@link IllegalStateException} with a descriptive message when
         * {@link CardRepository} returns no building cards at all.
         *
         * <p>Component under test: {@code BoardFactory} + {@code CardRepository} (mocked) —
         * insufficient Era I building cards detection.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — throws IllegalStateException when Era I cards are missing")
        void buildBuildingDeck_WithEmptyRepository_ThrowsIllegalStateExceptionForEraI() {
            // Arrange
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);
            when(repository.getAllBuildingCards()).thenReturn(List.of());
            controlledFactory.cardRepository = repository;

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildBuildingDeck(2)
            );
            assertEquals("Not enough I building cards: need 1, available 0", exception.getMessage());
        }

        /**
         * Verifies that {@link BoardFactory#buildBuildingDeck(int)} throws
         * {@link IllegalStateException} with a descriptive message when
         * {@link CardRepository} contains only Era I cards and Era II cards are missing.
         *
         * <p>Component under test: {@code BoardFactory} + {@code CardRepository} (mocked) —
         * insufficient Era II building cards detection.</p>
         */
        @Test
        @DisplayName("buildBuildingDeck — throws IllegalStateException when Era II cards are missing")
        void buildBuildingDeck_WithOnlyEraICards_ThrowsIllegalStateExceptionForEraII() {
            // Arrange
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            BuildingInterface eraIBuilding = mock(BuildingInterface.class);
            when(eraIBuilding.getEra()).thenReturn(Era.I);
            when(repository.getAllBuildingCards()).thenReturn(List.of(eraIBuilding));
            controlledFactory.cardRepository = repository;

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildBuildingDeck(2)
            );
            assertEquals("Not enough II building cards: need 2, available 0", exception.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // buildOfferTrack
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Tests for {@link BoardFactory#buildOfferTrack(int)}.
     *
     * <p>Verifies that the offer track contains only eligible tiles, is correctly
     * sorted, scales with player count, produces independent copies, and rejects
     * invalid input.</p>
     */
    @Nested
    @DisplayName("buildOfferTrack")
    class BuildOfferTrackTest {

        /**
         * Verifies that every {@link OfferTileInterface} in the track produced by
         * {@link BoardFactory#buildOfferTrack(int)} has a {@code minPlayers} value
         * less than or equal to the given player count.
         *
         * <p>Component under test: {@code BoardFactory} — offer tile eligibility filtering.</p>
         */
        @Test
        @DisplayName("buildOfferTrack — only includes tiles whose minPlayers <= numPlayers")
        void buildOfferTrack_WithNPlayersConfiguration_ExcludesIneligibleTiles() {
            for (int p = 2; p <= 5; p++) {
                // Arrange
                final int numPlayers = p;

                // Act
                List<OfferTileInterface> tiles = factory.buildOfferTrack(numPlayers).getTilesInOrder();

                // Assert
                for (OfferTileInterface tile : tiles) {
                    assertTrue(
                            tile.getMinPlayers() <= numPlayers,
                            "Tile " + tile.getId() + " has minPlayers=" + tile.getMinPlayers()
                                    + " but track is built for " + numPlayers + " players"
                    );
                }
            }
        }

        /**
         * Verifies that the tiles in the track produced by {@link BoardFactory#buildOfferTrack(int)}
         * are sorted in ascending order by their id.
         *
         * <p>Component under test: {@code BoardFactory} — offer tile sorting logic.</p>
         */
        @Test
        @DisplayName("buildOfferTrack — tiles are sorted in ascending order by id")
        void buildOfferTrack_WithFivePlayers_TilesAreSortedByIdAscending() {
            // Arrange & Act
            List<OfferTileInterface> tiles = factory.buildOfferTrack(5).getTilesInOrder();

            // Assert
            for (int i = 0; i < tiles.size() - 1; i++) {
                assertTrue(
                        tiles.get(i).getId() < tiles.get(i + 1).getId(),
                        "Tiles out of order at position " + i
                );
            }
        }

        /**
         * Verifies that the number of tiles in the track produced by
         * {@link BoardFactory#buildOfferTrack(int)} is non-decreasing as the player
         * count increases from 2 to 5.
         *
         * <p>Component under test: {@code BoardFactory} — offer tile count scaling.</p>
         */
        @Test
        @DisplayName("buildOfferTrack — tile count is non-decreasing as numPlayers increases")
        void buildOfferTrack_WithIncreasingNumPlayers_TileCountIsMonotone() {
            // Arrange
            int previousCount = 0;

            for (int p = 2; p <= 5; p++) {
                // Act
                int currentCount = factory.buildOfferTrack(p).getTilesInOrder().size();

                // Assert
                assertTrue(
                        currentCount >= previousCount,
                        "Track for " + p + " players has fewer tiles than the previous track"
                );
                previousCount = currentCount;
            }
        }

        /**
         * Verifies that two consecutive calls to {@link BoardFactory#buildOfferTrack(int)}
         * produce tracks whose tiles are distinct object instances (deep copies, not shared references).
         *
         * <p>Component under test: {@code BoardFactory} — offer tile independence / copy semantics.</p>
         */
        @Test
        @DisplayName("buildOfferTrack — tiles are independent copies across different track instances")
        void buildOfferTrack_CalledTwice_ProducesIndependentTileInstances() {
            // Arrange & Act
            List<OfferTileInterface> firstTrack  = factory.buildOfferTrack(3).getTilesInOrder();
            List<OfferTileInterface> secondTrack = factory.buildOfferTrack(3).getTilesInOrder();

            // Assert
            assertEquals(firstTrack.size(), secondTrack.size());
            for (int i = 0; i < firstTrack.size(); i++) {
                assertNotSame(
                        firstTrack.get(i),
                        secondTrack.get(i),
                        "Tile at position " + i + " is shared between two different tracks"
                );
            }
        }

        /**
         * Verifies that {@link BoardFactory#buildOfferTrack(int)} throws
         * {@link IllegalArgumentException} when called with an invalid player count.
         *
         * <p>Component under test: {@code BoardFactory} — input validation.</p>
         */
        @Test
        @DisplayName("buildOfferTrack — throws IllegalArgumentException for numPlayers out of range")
        void buildOfferTrack_WithInvalidNumPlayers_ThrowsIllegalArgumentException() {
            // Arrange
            final int TOO_FEW  = 1;
            final int TOO_MANY = 6;
            final int ZERO     = 0;
            final int NEGATIVE = -1;

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(TOO_FEW));
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(TOO_MANY));
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(ZERO));
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(NEGATIVE));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // buildTurnOrderTile
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Tests for {@link BoardFactory#buildTurnOrderTile(int)}.
     *
     * <p>Verifies that the turn order tile has the correct slot count, is initially
     * free, is returned as a fresh copy, has distinct slot positions, and that
     * invalid or unresolvable inputs are properly rejected.</p>
     */
    @Nested
    @DisplayName("buildTurnOrderTile")
    class BuildTurnOrderTileTest {

        /**
         * Verifies that the {@link TurnOrderTileInterface} produced by
         * {@link BoardFactory#buildTurnOrderTile(int)} contains exactly {@code numPlayers} slots.
         *
         * <p>Component under test: {@code BoardFactory} — turn order tile slot count.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — returned tile has exactly numPlayers slots")
        void buildTurnOrderTile_WithNPlayers_TileHasCorrectSlotCount() {
            for (int p = 2; p <= 5; p++) {
                // Arrange
                final int numPlayers = p;

                // Act
                TurnOrderTileInterface tile = factory.buildTurnOrderTile(numPlayers);

                // Assert
                assertEquals(
                        numPlayers,
                        tile.getSlots().size(),
                        "Tile for " + numPlayers + " players has wrong slot count"
                );
            }
        }

        /**
         * Verifies that the {@link TurnOrderTileInterface} produced by
         * {@link BoardFactory#buildTurnOrderTile(int)} has all slots free upon creation.
         *
         * <p>Component under test: {@code BoardFactory} — turn order tile initial state.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — returned tile has all slots initially free")
        void buildTurnOrderTile_WithThreePlayers_AllSlotsAreInitiallyFree() {
            // Arrange & Act
            TurnOrderTileInterface tile = factory.buildTurnOrderTile(3);

            // Assert
            assertTrue(tile.areAllSlotsFree());
        }

        /**
         * Verifies that two consecutive calls to {@link BoardFactory#buildTurnOrderTile(int)}
         * return distinct object instances.
         *
         * <p>Component under test: {@code BoardFactory} — turn order tile copy semantics.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — each call returns a distinct tile instance")
        void buildTurnOrderTile_CalledTwice_ReturnsDifferentInstances() {
            // Arrange & Act
            TurnOrderTileInterface first  = factory.buildTurnOrderTile(3);
            TurnOrderTileInterface second = factory.buildTurnOrderTile(3);

            // Assert
            assertNotSame(first, second);
        }

        /**
         * Verifies that all slots in the {@link TurnOrderTileInterface} produced by
         * {@link BoardFactory#buildTurnOrderTile(int)} have distinct position values.
         *
         * <p>Component under test: {@code BoardFactory} — turn order slot position uniqueness.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — all slot positions are distinct")
        void buildTurnOrderTile_WithNPlayers_SlotPositionsAreDistinct() {
            for (int p = 2; p <= 5; p++) {
                // Arrange & Act
                List<TurnOrderSlotInterface> slots = factory.buildTurnOrderTile(p).getSlots();

                // Assert
                long distinctPositions = slots.stream()
                        .map(TurnOrderSlotInterface::getPosition)
                        .distinct()
                        .count();

                assertEquals(slots.size(), distinctPositions);
            }
        }

        /**
         * Verifies that {@link BoardFactory#buildTurnOrderTile(int)} throws
         * {@link IllegalArgumentException} when called with an invalid player count.
         *
         * <p>Component under test: {@code BoardFactory} — input validation.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — throws IllegalArgumentException for numPlayers out of range")
        void buildTurnOrderTile_WithInvalidNumPlayers_ThrowsIllegalArgumentException() {
            // Arrange
            final int TOO_FEW  = 1;
            final int TOO_MANY = 6;
            final int ZERO     = 0;
            final int NEGATIVE = -1;

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(TOO_FEW));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(TOO_MANY));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(ZERO));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(NEGATIVE));
        }

        /**
         * Verifies that {@link BoardFactory#buildTurnOrderTile(int)} accepts the boundary
         * values of 2 and 5 players without throwing any exception.
         *
         * <p>Component under test: {@code BoardFactory} — boundary input validation.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — accepts boundary values numPlayers=2 and numPlayers=5")
        void buildTurnOrderTile_WithBoundaryNumPlayers_DoesNotThrow() {
            // Arrange
            final int MIN_PLAYERS = 2;
            final int MAX_PLAYERS = 5;

            // Act & Assert
            assertDoesNotThrow(() -> factory.buildTurnOrderTile(MIN_PLAYERS));
            assertDoesNotThrow(() -> factory.buildTurnOrderTile(MAX_PLAYERS));
        }

        /**
         * Verifies that {@link BoardFactory#buildTurnOrderTile(int)} throws
         * {@link IllegalStateException} with a descriptive message when
         * {@link CardRepository} returns an empty list of turn order tiles.
         *
         * <p>Component under test: {@code BoardFactory} + {@code CardRepository} (mocked) —
         * missing turn order tile detection.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — throws IllegalStateException when repository has no turn order tiles")
        void buildTurnOrderTile_WithEmptyRepository_ThrowsIllegalStateException() {
            // Arrange
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);
            when(repository.getAllTurnOrderTiles()).thenReturn(List.of());
            controlledFactory.cardRepository = repository;

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildTurnOrderTile(4)
            );
            assertEquals("No turn order tile found for 4 players", exception.getMessage());
        }

        /**
         * Verifies that {@link BoardFactory#buildTurnOrderTile(int)} throws
         * {@link IllegalStateException} when the repository contains tiles but none
         * matches the required slot count, and that {@code copy()} is never called
         * on the non-matching tile.
         *
         * <p>Component under test: {@code BoardFactory} + {@code CardRepository} (mocked) —
         * turn order tile slot count matching logic.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — throws IllegalStateException when no tile matches required slot count")
        void buildTurnOrderTile_WithNonMatchingTiles_ThrowsIllegalStateExceptionAndNeverCopies() {
            // Arrange
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            TurnOrderTileInterface wrongTile = mock(TurnOrderTileInterface.class);
            TurnOrderSlotInterface onlySlot  = mock(TurnOrderSlotInterface.class);
            when(wrongTile.getSlots()).thenReturn(List.of(onlySlot));
            when(repository.getAllTurnOrderTiles()).thenReturn(List.of(wrongTile));
            controlledFactory.cardRepository = repository;

            // Act & Assert
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildTurnOrderTile(4)
            );
            assertEquals("No turn order tile found for 4 players", exception.getMessage());
            verify(wrongTile, never()).copy();
        }

        /**
         * Verifies that {@link BoardFactory#buildTurnOrderTile(int)} returns the result
         * of {@code copy()} called on the matching {@link TurnOrderTileInterface} from the repository,
         * and that {@code copy()} is invoked exactly once.
         *
         * <p>Component under test: {@code BoardFactory} + {@code CardRepository} (mocked) —
         * turn order tile copy and selection logic.</p>
         */
        @Test
        @DisplayName("buildTurnOrderTile — returns copy of the matching tile from repository")
        void buildTurnOrderTile_WithMatchingTileInRepository_ReturnsCopyOfMatchingTile() {
            // Arrange
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            TurnOrderTileInterface matchingTile = mock(TurnOrderTileInterface.class);
            TurnOrderTileInterface copiedTile   = mock(TurnOrderTileInterface.class);

            when(matchingTile.getSlots()).thenReturn(List.of(
                    mock(TurnOrderSlotInterface.class),
                    mock(TurnOrderSlotInterface.class),
                    mock(TurnOrderSlotInterface.class)
            ));
            when(matchingTile.copy()).thenReturn(copiedTile);
            when(repository.getAllTurnOrderTiles()).thenReturn(List.of(matchingTile));
            controlledFactory.cardRepository = repository;

            // Act
            TurnOrderTileInterface result = controlledFactory.buildTurnOrderTile(3);

            // Assert
            assertSame(copiedTile, result);
            verify(matchingTile).copy();
        }
    }
}