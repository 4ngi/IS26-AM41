package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for {@link BuildingDeck}.
 *
 * <p>Covers revealing buildings by era, preserving building order,
 * empty-era behavior, constructor defensive copies, and defensive copies
 * returned by {@link BuildingDeck#revealEra(Era)}.</p>
 */
class BuildingDeckTest {

    /**
     * Creates a mocked building used as a deck element.
     *
     * @return a new mocked {@link BuildingInterface}
     */
    private BuildingInterface createBuilding() {
        return mock(BuildingInterface.class);
    }

    @Nested
    @DisplayName("Reveal by era")
    class RevealByEraTest {

        /**
         * Verifies that revealing Era I returns the Era I buildings in original order.
         */
        @Test
        @DisplayName("revealEra_WhenEraIRequested_ReturnsEraIBuildingsInOriginalOrder")
        void revealEra_WhenEraIRequested_ReturnsEraIBuildingsInOriginalOrder() {
            // Arrange
            BuildingInterface first = createBuilding();
            BuildingInterface second = createBuilding();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(first, second)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // Act
            ArrayList<BuildingInterface> revealed = deck.revealEra(Era.I);

            // Assert
            assertEquals(List.of(first, second), revealed);
        }

        /**
         * Verifies that revealing Era II returns the Era II buildings in original order.
         */
        @Test
        @DisplayName("revealEra_WhenEraIIRequested_ReturnsEraIIBuildingsInOriginalOrder")
        void revealEra_WhenEraIIRequested_ReturnsEraIIBuildingsInOriginalOrder() {
            // Arrange
            BuildingInterface first = createBuilding();
            BuildingInterface second = createBuilding();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(),
                    new ArrayList<>(List.of(first, second)),
                    new ArrayList<>()
            );

            // Act
            ArrayList<BuildingInterface> revealed = deck.revealEra(Era.II);

            // Assert
            assertEquals(List.of(first, second), revealed);
        }

        /**
         * Verifies that revealing Era III returns the Era III buildings in original order.
         */
        @Test
        @DisplayName("revealEra_WhenEraIIIRequested_ReturnsEraIIIBuildingsInOriginalOrder")
        void revealEra_WhenEraIIIRequested_ReturnsEraIIIBuildingsInOriginalOrder() {
            // Arrange
            BuildingInterface first = createBuilding();
            BuildingInterface second = createBuilding();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(List.of(first, second))
            );

            // Act
            ArrayList<BuildingInterface> revealed = deck.revealEra(Era.III);

            // Assert
            assertEquals(List.of(first, second), revealed);
        }

        /**
         * Verifies that revealing an era without buildings returns an empty list.
         */
        @Test
        @DisplayName("revealEra_WhenRequestedEraIsEmpty_ReturnsEmptyList")
        void revealEra_WhenRequestedEraIsEmpty_ReturnsEmptyList() {
            // Arrange
            BuildingInterface eraIBuilding = createBuilding();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(eraIBuilding)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // Act
            ArrayList<BuildingInterface> eraIIRevealed = deck.revealEra(Era.II);
            ArrayList<BuildingInterface> eraIIIRevealed = deck.revealEra(Era.III);

            // Assert
            assertTrue(eraIIRevealed.isEmpty());
            assertTrue(eraIIIRevealed.isEmpty());
        }
    }

    @Nested
    @DisplayName("Defensive copies")
    class DefensiveCopyTest {

        /**
         * Verifies that constructor input lists are copied, so later external changes
         * do not affect the deck.
         */
        @Test
        @DisplayName("constructor_WhenSourceListsChange_DoesNotAffectDeck")
        void constructor_WhenSourceListsChange_DoesNotAffectDeck() {
            // Arrange
            BuildingInterface first = createBuilding();
            BuildingInterface second = createBuilding();

            ArrayList<BuildingInterface> eraI = new ArrayList<>(List.of(first));
            ArrayList<BuildingInterface> eraII = new ArrayList<>();
            ArrayList<BuildingInterface> eraIII = new ArrayList<>();

            BuildingDeck deck = new BuildingDeck(eraI, eraII, eraIII);

            // Act
            eraI.add(second);
            eraII.add(second);
            eraIII.add(second);

            // Assert
            assertEquals(List.of(first), deck.revealEra(Era.I));
            assertTrue(deck.revealEra(Era.II).isEmpty());
            assertTrue(deck.revealEra(Era.III).isEmpty());
        }

        /**
         * Verifies that {@link BuildingDeck#revealEra(Era)} returns a defensive copy,
         * so clearing the returned list does not mutate the deck.
         */
        @Test
        @DisplayName("revealEra_WhenReturnedListIsCleared_DoesNotAlterDeck")
        void revealEra_WhenReturnedListIsCleared_DoesNotAlterDeck() {
            // Arrange
            BuildingInterface first = createBuilding();
            BuildingInterface second = createBuilding();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(first, second)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // Act
            ArrayList<BuildingInterface> revealed = deck.revealEra(Era.I);
            revealed.clear();

            // Assert
            assertEquals(List.of(first, second), deck.revealEra(Era.I));
        }

        /**
         * Verifies that different calls to {@link BuildingDeck#revealEra(Era)}
         * return independent list instances.
         */
        @Test
        @DisplayName("revealEra_WhenCalledMultipleTimes_ReturnsIndependentLists")
        void revealEra_WhenCalledMultipleTimes_ReturnsIndependentLists() {
            // Arrange
            BuildingInterface first = createBuilding();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(first)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            // Act
            ArrayList<BuildingInterface> firstReveal = deck.revealEra(Era.I);
            ArrayList<BuildingInterface> secondReveal = deck.revealEra(Era.I);
            firstReveal.clear();

            // Assert
            assertEquals(List.of(first), secondReveal);
            assertEquals(List.of(first), deck.revealEra(Era.I));
        }
    }
}