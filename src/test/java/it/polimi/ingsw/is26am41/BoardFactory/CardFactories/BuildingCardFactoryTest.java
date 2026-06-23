package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.BuildingCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TargetedBuildingCardDTO;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.*;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for {@link BuildingCardFactory}.
 *
 * <p>Verifies that the factory correctly instantiates every concrete simple and
 * targeted building type from their respective DTOs, maps all fields accurately,
 * rejects unknown or invalid inputs with descriptive exceptions, and assembles
 * the full building card list in the correct order.</p>
 */
@DisplayName("BuildingCardFactory")
class BuildingCardFactoryTest {

    // ─────────────────────────────────────────────────────────────────────────
    // DTO builder helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds a minimal {@link BuildingCardDTO} with the given {@code buildingType}
     * and sensible default values for all other fields.
     *
     * @param buildingType the value to assign to {@link BuildingCardDTO#buildingType}
     * @return a fully populated {@link BuildingCardDTO} ready for use in tests
     */
    private BuildingCardDTO simpleDto(String buildingType) {
        BuildingCardDTO dto = new BuildingCardDTO();
        dto.buildingType = buildingType;
        dto.id           = 10;
        dto.era          = "I";
        dto.foodCost     = 3;
        dto.pointsPP     = 2;
        return dto;
    }

    /**
     * Builds a minimal {@link TargetedBuildingCardDTO} with the given {@code buildingType}
     * and sensible default values for all other fields.
     *
     * @param buildingType the value to assign to {@link TargetedBuildingCardDTO#buildingType}
     * @return a fully populated {@link TargetedBuildingCardDTO} ready for use in tests
     */
    private TargetedBuildingCardDTO targetedDto(String buildingType) {
        TargetedBuildingCardDTO dto  = new TargetedBuildingCardDTO();
        dto.buildingType             = buildingType;
        dto.id                       = 20;
        dto.era                      = "II";
        dto.foodCost                 = 4;
        dto.pointsPP                 = 1;
        dto.targetCharacterType      = "HUNTER";
        dto.bonusPP                  = 5;
        return dto;
    }

    /**
     * Asserts that the fields of a {@link BuildingInterface} match those of a
     * {@link BuildingCardDTO} (id, era, foodCost, PP).
     *
     * @param dto      the source DTO
     * @param building the produced {@link BuildingInterface} to verify
     */
    private void assertSimpleFields(BuildingCardDTO dto, BuildingInterface building) {
        assertEquals(dto.id,              building.getId());
        assertEquals(Era.valueOf(dto.era), building.getEra());
        assertEquals(dto.foodCost,        building.getFoodCost());
        assertEquals(dto.pointsPP,        building.getPP());
    }

    /**
     * Asserts that the fields of a {@link BuildingInterface} match those of a
     * {@link TargetedBuildingCardDTO} (id, era, foodCost, PP).
     *
     * @param dto      the source DTO
     * @param building the produced {@link BuildingInterface} to verify
     */
    private void assertTargetedFields(TargetedBuildingCardDTO dto, BuildingInterface building) {
        assertEquals(dto.id,              building.getId());
        assertEquals(Era.valueOf(dto.era), building.getEra());
        assertEquals(dto.foodCost,        building.getFoodCost());
        assertEquals(dto.pointsPP,        building.getPP());
    }

    // =========================================================================
    // create simple buildings
    // =========================================================================

    /**
     * Tests for {@link BuildingCardFactory#create(BuildingCardDTO)}.
     *
     * <p>Verifies that each known simple building type is instantiated as the correct
     * concrete class with all DTO fields correctly mapped, and that unknown or
     * invalid inputs are rejected with descriptive exceptions.</p>
     */
    @Nested
    @DisplayName("create simple buildings")
    class CreateSimpleBuildingsTest {

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link FoodBonusPerCharacterSet} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — FoodBonusPerCharacterSet instantiation.</p>
         */
        @Test
        @DisplayName("create — FoodBonusPerCharacterSet buildingType produces correct instance")
        void create_WithFoodBonusPerCharacterSetType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("FoodBonusPerCharacterSet");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(FoodBonusPerCharacterSet.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link ShamanicRitualLossProtection} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — ShamanicRitualLossProtection instantiation.</p>
         */
        @Test
        @DisplayName("create — ShamanicRitualLossProtection buildingType produces correct instance")
        void create_WithShamanicRitualLossProtectionType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("ShamanicRitualLossProtection");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(ShamanicRitualLossProtection.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link TurnOrderTileFoodBonus} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — TurnOrderTileFoodBonus instantiation.</p>
         */
        @Test
        @DisplayName("create — TurnOrderTileFoodBonus buildingType produces correct instance")
        void create_WithTurnOrderTileFoodBonusType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("TurnOrderTileFoodBonus");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(TurnOrderTileFoodBonus.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link FoodBonusPerInventorPair} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — FoodBonusPerInventorPair instantiation.</p>
         */
        @Test
        @DisplayName("create — FoodBonusPerInventorPair buildingType produces correct instance")
        void create_WithFoodBonusPerInventorPairType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("FoodBonusPerInventorPair");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(FoodBonusPerInventorPair.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link ShamanicRitualDoubleWin} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — ShamanicRitualDoubleWin instantiation.</p>
         */
        @Test
        @DisplayName("create — ShamanicRitualDoubleWin buildingType produces correct instance")
        void create_WithShamanicRitualDoubleWinType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("ShamanicRitualDoubleWin");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(ShamanicRitualDoubleWin.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link HuntFoodAndPrestigeBonus} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — HuntFoodAndPrestigeBonus instantiation.</p>
         */
        @Test
        @DisplayName("create — HuntFoodAndPrestigeBonus buildingType produces correct instance")
        void create_WithHuntFoodAndPrestigeBonusType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("HuntFoodAndPrestigeBonus");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(HuntFoodAndPrestigeBonus.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link DoubleBuildersPrestige} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — DoubleBuildersPrestige instantiation.</p>
         */
        @Test
        @DisplayName("create — DoubleBuildersPrestige buildingType produces correct instance")
        void create_WithDoubleBuildersPrestigeType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("DoubleBuildersPrestige");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(DoubleBuildersPrestige.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link CavePaintingFoodBonus} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — CavePaintingFoodBonus instantiation.</p>
         */
        @Test
        @DisplayName("create — CavePaintingFoodBonus buildingType produces correct instance")
        void create_WithCavePaintingFoodBonusType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("CavePaintingFoodBonus");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(CavePaintingFoodBonus.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link PrestigeBonusPerCharacterSet} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — PrestigeBonusPerCharacterSet instantiation.</p>
         */
        @Test
        @DisplayName("create — PrestigeBonusPerCharacterSet buildingType produces correct instance")
        void create_WithPrestigeBonusPerCharacterSetType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("PrestigeBonusPerCharacterSet");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(PrestigeBonusPerCharacterSet.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link ShamanicRitualStarBonus} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — ShamanicRitualStarBonus instantiation.</p>
         */
        @Test
        @DisplayName("create — ShamanicRitualStarBonus buildingType produces correct instance")
        void create_WithShamanicRitualStarBonusType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("ShamanicRitualStarBonus");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(ShamanicRitualStarBonus.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces an
         * {@link ExtraPick} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — ExtraPick instantiation.</p>
         */
        @Test
        @DisplayName("create — ExtraPick buildingType produces correct instance")
        void create_WithExtraPickType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("ExtraPick");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(ExtraPick.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} produces a
         * {@link PrestigeBonus} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — PrestigeBonus instantiation.</p>
         */
        @Test
        @DisplayName("create — PrestigeBonus buildingType produces correct instance")
        void create_WithPrestigeBonusType_ProducesCorrectInstance() {
            // Arrange
            BuildingCardDTO dto = simpleDto("PrestigeBonus");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(PrestigeBonus.class, building);
            assertSimpleFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} throws
         * {@link IllegalArgumentException} with a descriptive message when
         * {@code buildingType} is not a recognised simple building type.
         *
         * <p>Component under test: {@code BuildingCardFactory} — unknown simple buildingType rejection.</p>
         */
        @Test
        @DisplayName("create — unknown simple buildingType throws IllegalArgumentException")
        void create_WithUnknownSimpleBuildingType_ThrowsIllegalArgumentException() {
            // Arrange
            final String UNKNOWN_TYPE = "UnknownSimpleBuilding";
            BuildingCardDTO dto = simpleDto(UNKNOWN_TYPE);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto)
            );
            assertEquals("Unknown simple buildingType: " + UNKNOWN_TYPE, exception.getMessage());
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(BuildingCardDTO)} throws
         * {@link IllegalArgumentException} when the {@code era} field of the DTO
         * does not match any value in the {@link Era} enum.
         *
         * <p>Component under test: {@code BuildingCardFactory} — invalid era field rejection.</p>
         */
        @Test
        @DisplayName("create — invalid era in simple DTO throws IllegalArgumentException")
        void create_WithInvalidEraInSimpleDto_ThrowsIllegalArgumentException() {
            // Arrange
            BuildingCardDTO dto = simpleDto("PrestigeBonus");
            dto.era = "INVALID_ERA";

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto));
        }
    }

    // =========================================================================
    // create targeted buildings
    // =========================================================================

    /**
     * Tests for {@link BuildingCardFactory#create(TargetedBuildingCardDTO)}.
     *
     * <p>Verifies that each known targeted building type is instantiated as the correct
     * concrete class with all DTO fields correctly mapped, and that unknown or
     * invalid inputs are rejected with descriptive exceptions.</p>
     */
    @Nested
    @DisplayName("create targeted buildings")
    class CreateTargetedBuildingsTest {

        /**
         * Verifies that {@link BuildingCardFactory#create(TargetedBuildingCardDTO)} produces a
         * {@link SustenanceDiscountPerCharacter} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — SustenanceDiscountPerCharacter instantiation.</p>
         */
        @Test
        @DisplayName("create — SustenanceDiscountPerCharacter buildingType produces correct instance")
        void create_WithSustenanceDiscountPerCharacterType_ProducesCorrectInstance() {
            // Arrange
            TargetedBuildingCardDTO dto = targetedDto("SustenanceDiscountPerCharacter");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(SustenanceDiscountPerCharacter.class, building);
            assertTargetedFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(TargetedBuildingCardDTO)} produces a
         * {@link PrestigeBonusPerCharacter} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code BuildingCardFactory} — PrestigeBonusPerCharacter instantiation.</p>
         */
        @Test
        @DisplayName("create — PrestigeBonusPerCharacter buildingType produces correct instance")
        void create_WithPrestigeBonusPerCharacterType_ProducesCorrectInstance() {
            // Arrange
            TargetedBuildingCardDTO dto = targetedDto("PrestigeBonusPerCharacter");

            // Act
            BuildingInterface building = BuildingCardFactory.create(dto);

            // Assert
            assertInstanceOf(PrestigeBonusPerCharacter.class, building);
            assertTargetedFields(dto, building);
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(TargetedBuildingCardDTO)} throws
         * {@link IllegalArgumentException} with a descriptive message when
         * {@code buildingType} is not a recognised targeted building type.
         *
         * <p>Component under test: {@code BuildingCardFactory} — unknown targeted buildingType rejection.</p>
         */
        @Test
        @DisplayName("create — unknown targeted buildingType throws IllegalArgumentException")
        void create_WithUnknownTargetedBuildingType_ThrowsIllegalArgumentException() {
            // Arrange
            final String UNKNOWN_TYPE = "UnknownTargetedBuilding";
            TargetedBuildingCardDTO dto = targetedDto(UNKNOWN_TYPE);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto)
            );
            assertEquals("Unknown targeted buildingType: " + UNKNOWN_TYPE, exception.getMessage());
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(TargetedBuildingCardDTO)} throws
         * {@link IllegalArgumentException} when the {@code era} field of the DTO
         * does not match any value in the {@link Era} enum.
         *
         * <p>Component under test: {@code BuildingCardFactory} — invalid era field rejection in targeted DTO.</p>
         */
        @Test
        @DisplayName("create — invalid era in targeted DTO throws IllegalArgumentException")
        void create_WithInvalidEraInTargetedDto_ThrowsIllegalArgumentException() {
            // Arrange
            TargetedBuildingCardDTO dto = targetedDto("PrestigeBonusPerCharacter");
            dto.era = "INVALID_ERA";

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto));
        }

        /**
         * Verifies that {@link BuildingCardFactory#create(TargetedBuildingCardDTO)} throws
         * {@link IllegalArgumentException} when {@code targetCharacterType} does not match
         * any known character type.
         *
         * <p>Component under test: {@code BuildingCardFactory} — invalid targetCharacterType rejection.</p>
         */
        @Test
        @DisplayName("create — invalid targetCharacterType throws IllegalArgumentException")
        void create_WithInvalidTargetCharacterType_ThrowsIllegalArgumentException() {
            // Arrange
            TargetedBuildingCardDTO dto = targetedDto("PrestigeBonusPerCharacter");
            dto.targetCharacterType = "INVALID_CHARACTER";

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto));
        }
    }

    // =========================================================================
    // createAllBuildingCards
    // =========================================================================

    /**
     * Tests for {@link BuildingCardFactory#createAllBuildingCards(List, List)}.
     *
     * <p>Verifies that the method correctly assembles a combined list of simple
     * and targeted buildings in the expected order, handles empty inputs gracefully,
     * and propagates exceptions from invalid DTOs.</p>
     */
    @Nested
    @DisplayName("createAllBuildingCards")
    class CreateAllTest {

        /**
         * Verifies that {@link BuildingCardFactory#createAllBuildingCards(List, List)}
         * places all simple buildings before targeted buildings in the returned list,
         * preserving the original IDs and concrete types.
         *
         * <p>Component under test: {@code BuildingCardFactory} — simple-before-targeted ordering.</p>
         */
        @Test
        @DisplayName("createAllBuildingCards — simple buildings appear before targeted buildings")
        void createAllBuildingCards_WithOneSimpleAndOneTargeted_SimpleComesFirst() {
            // Arrange
            BuildingCardDTO simple = simpleDto("PrestigeBonus");
            simple.id = 1;

            TargetedBuildingCardDTO targeted = targetedDto("PrestigeBonusPerCharacter");
            targeted.id = 2;

            // Act
            List<BuildingInterface> buildings = BuildingCardFactory.createAllBuildingCards(
                    List.of(simple),
                    List.of(targeted)
            );

            // Assert
            assertEquals(2, buildings.size());
            assertInstanceOf(PrestigeBonus.class,             buildings.get(0));
            assertInstanceOf(PrestigeBonusPerCharacter.class, buildings.get(1));
            assertEquals(List.of(1, 2), buildings.stream().map(BuildingInterface::getId).toList());
        }

        /**
         * Verifies that {@link BuildingCardFactory#createAllBuildingCards(List, List)}
         * returns an empty list when both input lists are empty.
         *
         * <p>Component under test: {@code BuildingCardFactory} — empty input handling.</p>
         */
        @Test
        @DisplayName("createAllBuildingCards — returns empty list when both inputs are empty")
        void createAllBuildingCards_WithEmptyInputs_ReturnsEmptyList() {
            // Arrange & Act
            List<BuildingInterface> result = BuildingCardFactory.createAllBuildingCards(
                    List.of(), List.of());

            // Assert
            assertTrue(result.isEmpty());
        }

        /**
         * Verifies that {@link BuildingCardFactory#createAllBuildingCards(List, List)}
         * propagates the {@link IllegalArgumentException} thrown by an invalid simple DTO,
         * including the original descriptive message.
         *
         * <p>Component under test: {@code BuildingCardFactory} — exception propagation from invalid simple DTO.</p>
         */
        @Test
        @DisplayName("createAllBuildingCards — propagates IllegalArgumentException from invalid simple DTO")
        void createAllBuildingCards_WithInvalidSimpleDto_PropagatesIllegalArgumentException() {
            // Arrange
            final String INVALID_TYPE = "InvalidBuilding";
            BuildingCardDTO invalid = simpleDto(INVALID_TYPE);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.createAllBuildingCards(List.of(invalid), List.of())
            );
            assertEquals("Unknown simple buildingType: " + INVALID_TYPE, exception.getMessage());
        }

        /**
         * Verifies that {@link BuildingCardFactory#createAllBuildingCards(List, List)}
         * propagates the {@link IllegalArgumentException} thrown by an invalid targeted DTO,
         * including the original descriptive message.
         *
         * <p>Component under test: {@code BuildingCardFactory} — exception propagation from invalid targeted DTO.</p>
         */
        @Test
        @DisplayName("createAllBuildingCards — propagates IllegalArgumentException from invalid targeted DTO")
        void createAllBuildingCards_WithInvalidTargetedDto_PropagatesIllegalArgumentException() {
            // Arrange
            final String INVALID_TYPE = "InvalidTargetedBuilding";
            TargetedBuildingCardDTO invalid = targetedDto(INVALID_TYPE);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.createAllBuildingCards(List.of(), List.of(invalid))
            );
            assertEquals("Unknown targeted buildingType: " + INVALID_TYPE, exception.getMessage());
        }
    }
}