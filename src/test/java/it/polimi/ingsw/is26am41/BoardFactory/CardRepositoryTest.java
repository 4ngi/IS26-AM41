package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for {@link CardRepository}.
 *
 * <p>Verifies that all card and tile collections exposed by the repository
 * satisfy the structural invariants required by {@link BoardFactory}:
 * non-emptiness, immutability, ID uniqueness, era coverage, and
 * player-count constraints.</p>
 */
@DisplayName("CardRepository")
class CardRepositoryTest {

    private static CardRepository repo;

    @BeforeAll
    static void init() {
        repo = new CardRepository();
    }

    // =========================================================================
    // getAllCharacterCards
    // =========================================================================

    /**
     * Tests for {@link CardRepository#getAllCharacterCards()}.
     *
     * <p>Verifies that the character card collection is non-empty, immutable,
     * contains unique IDs, covers all three eras, and respects player-count
     * constraints required by the tribe deck assembly logic in {@link BoardFactory}.</p>
     */
    @Nested
    @DisplayName("getAllCharacterCards")
    class GetAllCharacterCardsTest {

        /**
         * Verifies that {@link CardRepository#getAllCharacterCards()} returns a non-empty list.
         *
         * <p>Component under test: {@code CardRepository} — character card collection initialization.</p>
         */
        @Test
        @DisplayName("getAllCharacterCards — returns a non-empty list")
        void getAllCharacterCards_Always_ReturnsNonEmptyList() {
            // Arrange & Act
            var result = repo.getAllCharacterCards();

            // Assert
            assertFalse(result.isEmpty());
        }

        /**
         * Verifies that the list returned by {@link CardRepository#getAllCharacterCards()}
         * is unmodifiable: calling {@code add()} throws {@link UnsupportedOperationException}.
         *
         * <p>Component under test: {@code CardRepository} — defensive immutability of character list.</p>
         */
        @Test
        @DisplayName("getAllCharacterCards — list is unmodifiable, add() throws UnsupportedOperationException")
        void getAllCharacterCards_Always_ListIsUnmodifiable() {
            // Arrange & Act & Assert
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllCharacterCards().add(null));
        }

        /**
         * Verifies that all {@link CharacterInterface} cards returned by
         * {@link CardRepository#getAllCharacterCards()} have unique IDs.
         *
         * <p>Duplicate IDs would silently break {@code CardRow.getCardById()} during gameplay.</p>
         *
         * <p>Component under test: {@code CardRepository} — character card ID uniqueness.</p>
         */
        @Test
        @DisplayName("getAllCharacterCards — all character card IDs are unique")
        void getAllCharacterCards_Always_AllIdsAreUnique() {
            // Arrange
            Set<Integer> seen = new HashSet<>();

            // Act & Assert
            for (CharacterInterface c : repo.getAllCharacterCards()) {
                assertTrue(seen.add(c.getId()),
                        "Duplicate ID found: " + c.getId());
            }
        }

        /**
         * Verifies that {@link CardRepository#getAllCharacterCards()} contains cards
         * from all three eras (I, II, III).
         *
         * <p>A missing era would make it impossible for {@link BoardFactory} to assemble
         * a valid tribe deck.</p>
         *
         * <p>Component under test: {@code CardRepository} — era coverage of character cards.</p>
         */
        @Test
        @DisplayName("getAllCharacterCards — all three eras are represented")
        void getAllCharacterCards_Always_AllErasAreRepresented() {
            // Arrange
            Set<Era> eras = new HashSet<>();

            // Act
            repo.getAllCharacterCards().forEach(c -> eras.add(c.getEra()));

            // Assert
            assertTrue(eras.contains(Era.I),   "No Era I character cards found");
            assertTrue(eras.contains(Era.II),  "No Era II character cards found");
            assertTrue(eras.contains(Era.III), "No Era III character cards found");
        }

        /**
         * Verifies that every {@link CharacterInterface} card has a {@code minPlayers}
         * value within the valid range [2, 5].
         *
         * <p>Values outside this range would make the eligibility filter in
         * {@link BoardFactory#buildTribeDeck(int)} unreliable.</p>
         *
         * <p>Component under test: {@code CardRepository} — character minPlayers validity.</p>
         */
        @Test
        @DisplayName("getAllCharacterCards — every character has minPlayers in [2, 5]")
        void getAllCharacterCards_Always_MinPlayersIsWithinValidRange() {
            // Arrange
            final int MIN_VALID = 2;
            final int MAX_VALID = 5;

            // Act & Assert
            repo.getAllCharacterCards().forEach(c ->
                    assertTrue(c.getMinPlayers() >= MIN_VALID && c.getMinPlayers() <= MAX_VALID,
                            "Character id=" + c.getId()
                                    + " has minPlayers=" + c.getMinPlayers()
                                    + " outside [2, 5]"));
        }

        /**
         * Verifies that at least one {@link CharacterInterface} card has
         * {@code minPlayers <= 2}, ensuring a 2-player game always has character cards.
         *
         * <p>If all characters required more than 2 players, a 2-player tribe deck
         * would contain no characters at all.</p>
         *
         * <p>Component under test: {@code CardRepository} — character availability for 2-player games.</p>
         */
        @Test
        @DisplayName("getAllCharacterCards — at least one character is available for 2-player games")
        void getAllCharacterCards_Always_AtLeastOneCharacterAvailableForTwoPlayers() {
            // Arrange
            final int TWO_PLAYERS = 2;

            // Act
            long count = repo.getAllCharacterCards().stream()
                    .filter(c -> c.getMinPlayers() <= TWO_PLAYERS)
                    .count();

            // Assert
            assertTrue(count > 0,
                    "No character available for 2-player games");
        }
    }

    // =========================================================================
    // getAllEventCards
    // =========================================================================

    /**
     * Tests for {@link CardRepository#getAllEventCards()}.
     *
     * <p>Verifies that the event card collection is non-empty, immutable,
     * contains exactly two final events, covers all three eras for regular events,
     * and has unique IDs — all invariants required by {@link BoardFactory#buildTribeDeck(int)}.</p>
     */
    @Nested
    @DisplayName("getAllEventCards")
    class GetAllEventCardsTest {

        /**
         * Verifies that {@link CardRepository#getAllEventCards()} returns a non-empty list.
         *
         * <p>Component under test: {@code CardRepository} — event card collection initialization.</p>
         */
        @Test
        @DisplayName("getAllEventCards — returns a non-empty list")
        void getAllEventCards_Always_ReturnsNonEmptyList() {
            // Arrange & Act
            var result = repo.getAllEventCards();

            // Assert
            assertFalse(result.isEmpty());
        }

        /**
         * Verifies that the list returned by {@link CardRepository#getAllEventCards()}
         * is unmodifiable: calling {@code add()} throws {@link UnsupportedOperationException}.
         *
         * <p>Component under test: {@code CardRepository} — defensive immutability of event list.</p>
         */
        @Test
        @DisplayName("getAllEventCards — list is unmodifiable, add() throws UnsupportedOperationException")
        void getAllEventCards_Always_ListIsUnmodifiable() {
            // Arrange & Act & Assert
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllEventCards().add(null));
        }

        /**
         * Verifies that {@link CardRepository#getAllEventCards()} contains exactly
         * two {@link EventInterface} cards for which {@code isFinal()} returns {@code true}.
         *
         * <p>The game rules require exactly 2 final events. A different count would
         * break the tribe deck structure assembled by {@link BoardFactory}.</p>
         *
         * <p>Component under test: {@code CardRepository} — final event card count.</p>
         */
        @Test
        @DisplayName("getAllEventCards — contains exactly 2 final event cards")
        void getAllEventCards_Always_ContainsExactlyTwoFinalEvents() {
            // Arrange
            final long EXPECTED_FINAL_EVENTS = 2;

            // Act
            long count = repo.getAllEventCards().stream()
                    .filter(EventInterface::isFinal)
                    .count();

            // Assert
            assertEquals(EXPECTED_FINAL_EVENTS, count,
                    "Game rules require exactly 2 final event cards");
        }

        /**
         * Verifies that non-final {@link EventInterface} cards cover all three eras (I, II, III).
         *
         * <p>If any era were missing, the corresponding era section of the tribe deck
         * would contain no events.</p>
         *
         * <p>Component under test: {@code CardRepository} — era coverage of regular event cards.</p>
         */
        @Test
        @DisplayName("getAllEventCards — non-final events cover all three eras")
        void getAllEventCards_Always_RegularEventsCoversAllEras() {
            // Arrange
            Set<Era> eras = new HashSet<>();

            // Act
            repo.getAllEventCards().stream()
                    .filter(e -> !e.isFinal())
                    .forEach(e -> eras.add(e.getEra()));

            // Assert
            assertTrue(eras.contains(Era.I),   "No non-final event found in Era I");
            assertTrue(eras.contains(Era.II),  "No non-final event found in Era II");
            assertTrue(eras.contains(Era.III), "No non-final event found in Era III");
        }

        /**
         * Verifies that all {@link EventInterface} cards returned by
         * {@link CardRepository#getAllEventCards()} have unique IDs.
         *
         * <p>Component under test: {@code CardRepository} — event card ID uniqueness.</p>
         */
        @Test
        @DisplayName("getAllEventCards — all event card IDs are unique")
        void getAllEventCards_Always_AllIdsAreUnique() {
            // Arrange
            Set<Integer> seen = new HashSet<>();

            // Act & Assert
            repo.getAllEventCards().forEach(e ->
                    assertTrue(seen.add(e.getId()),
                            "Duplicate ID found: " + e.getId()));
        }
    }

    // =========================================================================
    // getAllBuildingCards
    // =========================================================================

    /**
     * Tests for {@link CardRepository#getAllBuildingCards()}.
     *
     * <p>Verifies that the building card collection is non-empty, immutable,
     * covers all three eras, has unique IDs, and contains enough cards per era
     * to satisfy the worst-case player count handled by {@link BoardFactory#buildBuildingDeck(int)}.</p>
     */
    @Nested
    @DisplayName("getAllBuildingCards")
    class GetAllBuildingCardsTest {

        /**
         * Verifies that {@link CardRepository#getAllBuildingCards()} returns a non-empty list.
         *
         * <p>Component under test: {@code CardRepository} — building card collection initialization.</p>
         */
        @Test
        @DisplayName("getAllBuildingCards — returns a non-empty list")
        void getAllBuildingCards_Always_ReturnsNonEmptyList() {
            // Arrange & Act
            var result = repo.getAllBuildingCards();

            // Assert
            assertFalse(result.isEmpty());
        }

        /**
         * Verifies that the list returned by {@link CardRepository#getAllBuildingCards()}
         * is unmodifiable: calling {@code add()} throws {@link UnsupportedOperationException}.
         *
         * <p>Component under test: {@code CardRepository} — defensive immutability of building list.</p>
         */
        @Test
        @DisplayName("getAllBuildingCards — list is unmodifiable, add() throws UnsupportedOperationException")
        void getAllBuildingCards_Always_ListIsUnmodifiable() {
            // Arrange & Act & Assert
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllBuildingCards().add(null));
        }

        /**
         * Verifies that {@link CardRepository#getAllBuildingCards()} contains building cards
         * from all three eras (I, II, III).
         *
         * <p>Component under test: {@code CardRepository} — era coverage of building cards.</p>
         */
        @Test
        @DisplayName("getAllBuildingCards — all three eras are represented")
        void getAllBuildingCards_Always_AllErasAreRepresented() {
            // Arrange
            Set<Era> eras = new HashSet<>();

            // Act
            repo.getAllBuildingCards().forEach(b -> eras.add(b.getEra()));

            // Assert
            assertTrue(eras.contains(Era.I),   "No Era I building cards found");
            assertTrue(eras.contains(Era.II),  "No Era II building cards found");
            assertTrue(eras.contains(Era.III), "No Era III building cards found");
        }

        /**
         * Verifies that all building cards returned by {@link CardRepository#getAllBuildingCards()}
         * have unique IDs.
         *
         * <p>Component under test: {@code CardRepository} — building card ID uniqueness.</p>
         */
        @Test
        @DisplayName("getAllBuildingCards — all building card IDs are unique")
        void getAllBuildingCards_Always_AllIdsAreUnique() {
            // Arrange
            Set<Integer> seen = new HashSet<>();

            // Act & Assert
            repo.getAllBuildingCards().forEach(b ->
                    assertTrue(seen.add(b.getId()),
                            "Duplicate ID found: " + b.getId()));
        }

        /**
         * Verifies that {@link CardRepository#getAllBuildingCards()} contains at least
         * 5 Era III building cards, which is the minimum required for a 5-player game
         * as defined in the {@code BUILDING_COUNTS} table of {@link BoardFactory}.
         *
         * <p>Fewer cards would cause {@link BoardFactory#buildBuildingDeck(int)} to throw
         * {@link IllegalStateException} for 5 players.</p>
         *
         * <p>Component under test: {@code CardRepository} — Era III building card sufficiency.</p>
         */
        @Test
        @DisplayName("getAllBuildingCards — at least 5 Era III cards available for 5-player games")
        void getAllBuildingCards_Always_EnoughEraIIIBuildingsForFivePlayers() {
            // Arrange
            final long MIN_ERA_III_CARDS = 5;

            // Act
            long count = repo.getAllBuildingCards().stream()
                    .filter(b -> b.getEra() == Era.III)
                    .count();

            // Assert
            assertTrue(count >= MIN_ERA_III_CARDS,
                    "Need at least 5 Era III building cards for 5-player games, found: " + count);
        }

        /**
         * Verifies that {@link CardRepository#getAllBuildingCards()} contains at least
         * 2 Era I building cards, which is the minimum required for games with 3 or more players.
         *
         * <p>Component under test: {@code CardRepository} — Era I building card sufficiency.</p>
         */
        @Test
        @DisplayName("getAllBuildingCards — at least 2 Era I cards available for 3+ player games")
        void getAllBuildingCards_Always_EnoughEraIBuildingsForThreePlusPlayers() {
            // Arrange
            final long MIN_ERA_I_CARDS = 2;

            // Act
            long count = repo.getAllBuildingCards().stream()
                    .filter(b -> b.getEra() == Era.I)
                    .count();

            // Assert
            assertTrue(count >= MIN_ERA_I_CARDS,
                    "Need at least 2 Era I building cards, found: " + count);
        }
    }

    // =========================================================================
    // getAllOfferTiles
    // =========================================================================

    /**
     * Tests for {@link CardRepository#getAllOfferTiles()}.
     *
     * <p>Verifies that the offer tile collection is non-empty, immutable,
     * has unique char IDs, and satisfies the player-count constraints
     * required by {@link BoardFactory#buildOfferTrack(int)}.</p>
     */
    @Nested
    @DisplayName("getAllOfferTiles")
    class GetAllOfferTilesTest {

        /**
         * Verifies that {@link CardRepository#getAllOfferTiles()} returns a non-empty list.
         *
         * <p>Component under test: {@code CardRepository} — offer tile collection initialization.</p>
         */
        @Test
        @DisplayName("getAllOfferTiles — returns a non-empty list")
        void getAllOfferTiles_Always_ReturnsNonEmptyList() {
            // Arrange & Act
            var result = repo.getAllOfferTiles();

            // Assert
            assertFalse(result.isEmpty());
        }

        /**
         * Verifies that the list returned by {@link CardRepository#getAllOfferTiles()}
         * is unmodifiable: calling {@code add()} throws {@link UnsupportedOperationException}.
         *
         * <p>Component under test: {@code CardRepository} — defensive immutability of offer tile list.</p>
         */
        @Test
        @DisplayName("getAllOfferTiles — list is unmodifiable, add() throws UnsupportedOperationException")
        void getAllOfferTiles_Always_ListIsUnmodifiable() {
            // Arrange & Act & Assert
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllOfferTiles().add(null));
        }

        /**
         * Verifies that all offer tiles returned by {@link CardRepository#getAllOfferTiles()}
         * have unique char IDs.
         *
         * <p>Component under test: {@code CardRepository} — offer tile char ID uniqueness.</p>
         */
        @Test
        @DisplayName("getAllOfferTiles — all tile char IDs are unique")
        void getAllOfferTiles_Always_AllCharIdsAreUnique() {
            // Arrange
            Set<Character> seen = new HashSet<>();

            // Act & Assert
            repo.getAllOfferTiles().forEach(t ->
                    assertTrue(seen.add(t.getId()),
                            "Duplicate char ID found: '" + t.getId() + "'"));
        }

        /**
         * Verifies that at least one offer tile has {@code minPlayers <= 2},
         * ensuring {@link BoardFactory#buildOfferTrack(int)} never returns an empty
         * track for a 2-player game.
         *
         * <p>Component under test: {@code CardRepository} — offer tile availability for 2-player games.</p>
         */
        @Test
        @DisplayName("getAllOfferTiles — at least one tile is available for 2-player games")
        void getAllOfferTiles_Always_AtLeastOneTileAvailableForTwoPlayers() {
            // Arrange
            final int TWO_PLAYERS = 2;

            // Act
            long count = repo.getAllOfferTiles().stream()
                    .filter(t -> t.getMinPlayers() <= TWO_PLAYERS)
                    .count();

            // Assert
            assertTrue(count >= 1,
                    "No offer tile available for 2-player games");
        }

        /**
         * Verifies that every offer tile has a {@code minPlayers} value within
         * the valid range [2, 5].
         *
         * <p>Component under test: {@code CardRepository} — offer tile minPlayers validity.</p>
         */
        @Test
        @DisplayName("getAllOfferTiles — every tile has minPlayers in [2, 5]")
        void getAllOfferTiles_Always_MinPlayersIsWithinValidRange() {
            // Arrange
            final int MIN_VALID = 2;
            final int MAX_VALID = 5;

            // Act & Assert
            repo.getAllOfferTiles().forEach(t ->
                    assertTrue(t.getMinPlayers() >= MIN_VALID && t.getMinPlayers() <= MAX_VALID,
                            "Tile '" + t.getId() + "' has minPlayers=" + t.getMinPlayers()
                                    + " outside [2, 5]"));
        }
    }

    // =========================================================================
    // getAllTurnOrderTiles
    // =========================================================================

    /**
     * Tests for {@link CardRepository#getAllTurnOrderTiles()}.
     *
     * <p>Verifies that the turn order tile collection is non-empty, immutable,
     * contains exactly one tile per valid player count, has distinct slot positions,
     * and starts with all slots free — all invariants required by
     * {@link BoardFactory#buildTurnOrderTile(int)}.</p>
     */
    @Nested
    @DisplayName("getAllTurnOrderTiles")
    class GetAllTurnOrderTilesTest {

        /**
         * Verifies that {@link CardRepository#getAllTurnOrderTiles()} returns a non-empty list.
         *
         * <p>Component under test: {@code CardRepository} — turn order tile collection initialization.</p>
         */
        @Test
        @DisplayName("getAllTurnOrderTiles — returns a non-empty list")
        void getAllTurnOrderTiles_Always_ReturnsNonEmptyList() {
            // Arrange & Act
            var result = repo.getAllTurnOrderTiles();

            // Assert
            assertFalse(result.isEmpty());
        }

        /**
         * Verifies that the list returned by {@link CardRepository#getAllTurnOrderTiles()}
         * is unmodifiable: calling {@code add()} throws {@link UnsupportedOperationException}.
         *
         * <p>Component under test: {@code CardRepository} — defensive immutability of turn order tile list.</p>
         */
        @Test
        @DisplayName("getAllTurnOrderTiles — list is unmodifiable, add() throws UnsupportedOperationException")
        void getAllTurnOrderTiles_Always_ListIsUnmodifiable() {
            // Arrange & Act & Assert
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllTurnOrderTiles().add(null));
        }

        /**
         * Verifies that {@link CardRepository#getAllTurnOrderTiles()} contains exactly
         * one {@link TurnOrderTileInterface} for each valid player count in [2, 5].
         *
         * <p>{@link BoardFactory#buildTurnOrderTile(int)} uses {@code findFirst()} on this
         * collection — a missing tile for any player count would cause an
         * {@link IllegalStateException} at runtime.</p>
         *
         * <p>Component under test: {@code CardRepository} — turn order tile completeness per player count.</p>
         */
        @Test
        @DisplayName("getAllTurnOrderTiles — exactly one tile exists for each numPlayers in [2, 5]")
        void getAllTurnOrderTiles_Always_ExactlyOneTilePerPlayerCount() {
            // Arrange
            List<TurnOrderTileInterface> tiles = repo.getAllTurnOrderTiles();

            for (int p = 2; p <= 5; p++) {
                // Act
                final int numPlayers = p;
                long count = tiles.stream()
                        .filter(t -> t.getSlots().size() == numPlayers)
                        .count();

                // Assert
                assertEquals(1, count,
                        "Expected exactly 1 tile for " + numPlayers
                                + " players, found: " + count);
            }
        }

        /**
         * Verifies that every {@link TurnOrderTileInterface} in the collection has
         * slots with distinct position values.
         *
         * <p>Component under test: {@code CardRepository} — turn order slot position uniqueness.</p>
         */
        @Test
        @DisplayName("getAllTurnOrderTiles — every tile has slots with distinct positions")
        void getAllTurnOrderTiles_Always_SlotsHaveDistinctPositions() {
            // Arrange & Act & Assert
            repo.getAllTurnOrderTiles().forEach(tile -> {
                Set<Integer> positions = new HashSet<>();
                tile.getSlots().forEach(slot ->
                        assertTrue(positions.add(slot.getPosition()),
                                "Duplicate position " + slot.getPosition()
                                        + " found in the same tile"));
            });
        }

        /**
         * Verifies that every {@link TurnOrderTileInterface} loaded from the repository
         * has all its slots free, confirming no player is pre-assigned at load time.
         *
         * <p>Component under test: {@code CardRepository} — turn order tile initial slot state.</p>
         */
        @Test
        @DisplayName("getAllTurnOrderTiles — every tile has all slots free after loading")
        void getAllTurnOrderTiles_Always_AllSlotsAreFreeAfterLoad() {
            // Arrange & Act & Assert
            repo.getAllTurnOrderTiles().forEach(tile ->
                    assertTrue(tile.areAllSlotsFree(),
                            "Tile with " + tile.getSlots().size()
                                    + " slots has occupied slots after loading"));
        }
    }
}