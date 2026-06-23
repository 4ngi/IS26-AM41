package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for {@link GameDataLoader}.
 *
 * <p>Verifies that the JSON game data file is correctly located, parsed, and
 * mapped into a {@link GameDataDTO} with all expected collections populated.
 * Also documents the current testability gap for the missing-file error path.</p>
 */
@DisplayName("GameDataLoader")
class GameDataLoaderTest {

    // =========================================================================
    // load() — happy path
    // =========================================================================

    /**
     * Tests for {@link GameDataLoader#load()} under normal conditions.
     *
     * <p>Verifies that the real JSON file is present in the classpath, that all
     * card and tile collections are populated, that the loader is stateless and
     * deterministic across multiple calls, and that game-rule invariants hold
     * at the raw DTO level.</p>
     */
    @Nested
    @DisplayName("load() — happy path")
    class LoadHappyPath {

        /**
         * Verifies that {@link GameDataLoader#load()} returns a {@link GameDataDTO}
         * in which every card and tile list is non-empty.
         *
         * <p>A non-empty result confirms that the JSON file was found in the classpath
         * and successfully parsed into the DTO.</p>
         *
         * <p>Component under test: {@code GameDataLoader} — JSON file loading and DTO mapping.</p>
         */
        @Test
        @DisplayName("load() — returned DTO has all card and tile lists populated")
        void load_WithRealJsonInClasspath_AllCardListsArePopulated() {
            // Arrange & Act
            GameDataDTO data = new GameDataLoader().load();

            // Assert
            assertFalse(data.HunterCard.isEmpty(),           "HunterCard must not be empty");
            assertFalse(data.ShamanCard.isEmpty(),           "ShamanCard must not be empty");
            assertFalse(data.BuilderCard.isEmpty(),          "BuilderCard must not be empty");
            assertFalse(data.InventorCard.isEmpty(),         "InventorCard must not be empty");
            assertFalse(data.ArtistCard.isEmpty(),           "ArtistCard must not be empty");
            assertFalse(data.GathererCard.isEmpty(),         "GathererCard must not be empty");
            assertFalse(data.EventCard.isEmpty(),            "EventCard must not be empty");
            assertFalse(data.BuildingCard.isEmpty(),         "BuildingCard must not be empty");
            assertFalse(data.TargetedBuildingCard.isEmpty(), "TargetedBuildingCard must not be empty");
            assertFalse(data.OfferTile.isEmpty(),            "OfferTile must not be empty");
            assertFalse(data.TurnOrderTile.isEmpty(),        "TurnOrderTile must not be empty");
        }

        /**
         * Verifies that two consecutive calls to {@link GameDataLoader#load()} return
         * distinct {@link GameDataDTO} instances whose collection sizes are identical.
         *
         * <p>Distinct instances confirm that {@code GameDataLoader} is stateless.
         * Equal sizes confirm that JSON parsing is deterministic across calls.</p>
         *
         * <p>Component under test: {@code GameDataLoader} — statelessness and parsing determinism.</p>
         */
        @Test
        @DisplayName("load() — two consecutive calls return distinct instances with equal collection sizes")
        void load_CalledTwice_ReturnsDistinctInstancesWithEqualSizes() {
            // Arrange & Act
            GameDataDTO first  = new GameDataLoader().load();
            GameDataDTO second = new GameDataLoader().load();

            // Assert
            assertNotSame(first, second,
                    "load() must return a new object on every call");
            assertEquals(first.HunterCard.size(),           second.HunterCard.size());
            assertEquals(first.EventCard.size(),            second.EventCard.size());
            assertEquals(first.BuildingCard.size(),         second.BuildingCard.size());
            assertEquals(first.TargetedBuildingCard.size(), second.TargetedBuildingCard.size());
            assertEquals(first.OfferTile.size(),            second.OfferTile.size());
            assertEquals(first.TurnOrderTile.size(),        second.TurnOrderTile.size());
        }

        /**
         * Verifies that the JSON file contains exactly 2 {@code EventCard} entries
         * with {@code isFinal == true}, as required by the game rules.
         *
         * <p>This invariant is checked directly on the raw DTO, independently of
         * {@link CardRepository}, to catch data errors at the source.</p>
         *
         * <p>Component under test: {@code GameDataLoader} — final event card count in raw JSON data.</p>
         */
        @Test
        @DisplayName("load() — JSON contains exactly 2 event cards with isFinal=true")
        void load_WithRealJsonInClasspath_ContainsExactlyTwoFinalEventCards() {
            // Arrange
            final long EXPECTED_FINAL_EVENTS = 2;

            // Act
            long finalCount = new GameDataLoader().load().EventCard.stream()
                    .filter(e -> e.isFinal)
                    .count();

            // Assert
            assertEquals(EXPECTED_FINAL_EVENTS, finalCount,
                    "Game rules require exactly 2 final event cards in the JSON");
        }

        /**
         * Verifies that every {@code TurnOrderTile} entry in the JSON has a non-empty
         * list of slots.
         *
         * <p>A tile with no slots would cause {@link BoardFactory#buildTurnOrderTile(int)}
         * to fail silently or throw at runtime.</p>
         *
         * <p>Component under test: {@code GameDataLoader} — TurnOrderTile slot presence in raw JSON data.</p>
         */
        @Test
        @DisplayName("load() — every TurnOrderTile entry in JSON has at least one slot")
        void load_WithRealJsonInClasspath_EveryTurnOrderTileHasAtLeastOneSlot() {
            // Arrange & Act
            var tiles = new GameDataLoader().load().TurnOrderTile;

            // Assert
            tiles.forEach(tileDTO ->
                    assertFalse(tileDTO.slots.isEmpty(),
                            "TurnOrderTile found with no slots in the JSON"));
        }
    }

    // =========================================================================
    // load() — error paths
    // =========================================================================

    /**
     * Tests for {@link GameDataLoader#load()} error handling.
     *
     * <p>Documents the current testability gap for the missing-file branch and
     * provides the recommended refactoring approach to enable full coverage.</p>
     */
    @Nested
    @DisplayName("load() — error paths")
    class LoadErrorPaths {

        /**
         * Documents that the missing-file error path in {@link GameDataLoader#load()}
         * (i.e. when {@code getResourceAsStream} returns {@code null}) cannot currently
         * be tested without refactoring, because {@code JSON_PATH} is a private field
         * assigned in the no-arg constructor with no injection point.
         *
         * <p>The recommended fix is to add a package-private constructor
         * {@code GameDataLoader(String path)} so the path can be overridden in tests:</p>
         * <pre>{@code
         * // Production code addition (no behaviour change):
         * GameDataLoader(String path) { this.JSON_PATH = path; }
         *
         * // Test:
         * assertThrows(IllegalStateException.class,
         *     () -> new GameDataLoader("/non/existent/path.json").load());
         * }</pre>
         *
         * <p>Until that constructor is added, this test verifies the positive case
         * (real JSON present) and documents the untested branch.</p>
         *
         * <p>Component under test: {@code GameDataLoader} — classpath file resolution (partial coverage).</p>
         */
        @Test
        @DisplayName("load() — does not throw when real JSON is present in classpath (missing-file branch untestable without refactor)")
        void load_WithRealJsonInClasspath_DoesNotThrow() {
            // Arrange & Act & Assert
            assertDoesNotThrow(() -> new GameDataLoader().load(),
                    "load() must not throw when the real JSON file is present in the classpath");
        }
    }
}