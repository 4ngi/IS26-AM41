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

@DisplayName("BuildingCardFactory")
class BuildingCardFactoryTest {

    private BuildingCardDTO simpleDto(String buildingType) {
        BuildingCardDTO dto = new BuildingCardDTO();
        dto.buildingType = buildingType;
        dto.id = 10;
        dto.era = "I";
        dto.foodCost = 3;
        dto.pointsPP = 2;
        return dto;
    }

    private TargetedBuildingCardDTO targetedDto(String buildingType) {
        TargetedBuildingCardDTO dto = new TargetedBuildingCardDTO();
        dto.buildingType = buildingType;
        dto.id = 20;
        dto.era = "II";
        dto.foodCost = 4;
        dto.pointsPP = 1;
        dto.targetCharacterType = "HUNTER";
        dto.bonusPP = 5;
        return dto;
    }

    private void assertSimpleFields(BuildingCardDTO dto, BuildingInterface building) {
        assertEquals(dto.id, building.getId());
        assertEquals(Era.valueOf(dto.era), building.getEra());
        assertEquals(dto.foodCost, building.getFoodCost());
        assertEquals(dto.pointsPP, building.getPP());
    }

    private void assertTargetedFields(TargetedBuildingCardDTO dto, BuildingInterface building) {
        assertEquals(dto.id, building.getId());
        assertEquals(Era.valueOf(dto.era), building.getEra());
        assertEquals(dto.foodCost, building.getFoodCost());
        assertEquals(dto.pointsPP, building.getPP());
    }

    @Nested
    @DisplayName("create simple buildings")
    class CreateSimpleBuildingsTest {

        @Test
        @DisplayName("creates FoodBonusPerCharacterSet")
        void createsFoodBonusPerCharacterSet() {
            BuildingCardDTO dto = simpleDto("FoodBonusPerCharacterSet");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(FoodBonusPerCharacterSet.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates ShamanicRitualLossProtection")
        void createsShamanicRitualLossProtection() {
            BuildingCardDTO dto = simpleDto("ShamanicRitualLossProtection");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(ShamanicRitualLossProtection.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates TurnOrderTileFoodBonus")
        void createsTurnOrderTileFoodBonus() {
            BuildingCardDTO dto = simpleDto("TurnOrderTileFoodBonus");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(TurnOrderTileFoodBonus.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates FoodBonusPerInventorPair")
        void createsFoodBonusPerInventorPair() {
            BuildingCardDTO dto = simpleDto("FoodBonusPerInventorPair");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(FoodBonusPerInventorPair.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates ShamanicRitualDoubleWin")
        void createsShamanicRitualDoubleWin() {
            BuildingCardDTO dto = simpleDto("ShamanicRitualDoubleWin");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(ShamanicRitualDoubleWin.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates HuntFoodAndPrestigeBonus")
        void createsHuntFoodAndPrestigeBonus() {
            BuildingCardDTO dto = simpleDto("HuntFoodAndPrestigeBonus");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(HuntFoodAndPrestigeBonus.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates DoubleBuildersPrestige")
        void createsDoubleBuildersPrestige() {
            BuildingCardDTO dto = simpleDto("DoubleBuildersPrestige");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(DoubleBuildersPrestige.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates CavePaintingFoodBonus")
        void createsCavePaintingFoodBonus() {
            BuildingCardDTO dto = simpleDto("CavePaintingFoodBonus");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(CavePaintingFoodBonus.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates PrestigeBonusPerCharacterSet")
        void createsPrestigeBonusPerCharacterSet() {
            BuildingCardDTO dto = simpleDto("PrestigeBonusPerCharacterSet");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(PrestigeBonusPerCharacterSet.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates ShamanicRitualStarBonus")
        void createsShamanicRitualStarBonus() {
            BuildingCardDTO dto = simpleDto("ShamanicRitualStarBonus");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(ShamanicRitualStarBonus.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates ExtraPick")
        void createsExtraPick() {
            BuildingCardDTO dto = simpleDto("ExtraPick");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(ExtraPick.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("creates PrestigeBonus")
        void createsPrestigeBonus() {
            BuildingCardDTO dto = simpleDto("PrestigeBonus");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(PrestigeBonus.class, building);
            assertSimpleFields(dto, building);
        }

        @Test
        @DisplayName("throws when simple buildingType is unknown")
        void throwsWhenSimpleBuildingTypeIsUnknown() {
            BuildingCardDTO dto = simpleDto("UnknownSimpleBuilding");

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto)
            );

            assertEquals("Unknown simple buildingType: UnknownSimpleBuilding", exception.getMessage());
        }

        @Test
        @DisplayName("throws when simple building era is invalid")
        void throwsWhenSimpleBuildingEraIsInvalid() {
            BuildingCardDTO dto = simpleDto("PrestigeBonus");
            dto.era = "INVALID_ERA";

            assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto)
            );
        }
    }

    @Nested
    @DisplayName("create targeted buildings")
    class CreateTargetedBuildingsTest {

        @Test
        @DisplayName("creates SustenanceDiscountPerCharacter")
        void createsSustenanceDiscountPerCharacter() {
            TargetedBuildingCardDTO dto = targetedDto("SustenanceDiscountPerCharacter");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(SustenanceDiscountPerCharacter.class, building);
            assertTargetedFields(dto, building);
        }

        @Test
        @DisplayName("creates PrestigeBonusPerCharacter")
        void createsPrestigeBonusPerCharacter() {
            TargetedBuildingCardDTO dto = targetedDto("PrestigeBonusPerCharacter");

            BuildingInterface building = BuildingCardFactory.create(dto);

            assertInstanceOf(PrestigeBonusPerCharacter.class, building);
            assertTargetedFields(dto, building);
        }

        @Test
        @DisplayName("throws when targeted buildingType is unknown")
        void throwsWhenTargetedBuildingTypeIsUnknown() {
            TargetedBuildingCardDTO dto = targetedDto("UnknownTargetedBuilding");

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto)
            );

            assertEquals("Unknown targeted buildingType: UnknownTargetedBuilding", exception.getMessage());
        }

        @Test
        @DisplayName("throws when targeted building era is invalid")
        void throwsWhenTargetedBuildingEraIsInvalid() {
            TargetedBuildingCardDTO dto = targetedDto("PrestigeBonusPerCharacter");
            dto.era = "INVALID_ERA";

            assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto)
            );
        }

        @Test
        @DisplayName("throws when targetCharacterType is invalid")
        void throwsWhenTargetCharacterTypeIsInvalid() {
            TargetedBuildingCardDTO dto = targetedDto("PrestigeBonusPerCharacter");
            dto.targetCharacterType = "INVALID_CHARACTER";

            assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.create(dto)
            );
        }
    }

    @Nested
    @DisplayName("createAllBuildingCards")
    class CreateAllTest {

        @Test
        @DisplayName("creates normal buildings first and targeted buildings after")
        void createsNormalBuildingsFirstAndTargetedBuildingsAfter() {
            BuildingCardDTO simple = simpleDto("PrestigeBonus");
            simple.id = 1;

            TargetedBuildingCardDTO targeted = targetedDto("PrestigeBonusPerCharacter");
            targeted.id = 2;

            List<BuildingInterface> buildings = BuildingCardFactory.createAllBuildingCards(
                    List.of(simple),
                    List.of(targeted)
            );

            assertEquals(2, buildings.size());
            assertInstanceOf(PrestigeBonus.class, buildings.get(0));
            assertInstanceOf(PrestigeBonusPerCharacter.class, buildings.get(1));
            assertEquals(List.of(1, 2), buildings.stream().map(BuildingInterface::getId).toList());
        }

        @Test
        @DisplayName("handles empty normal and targeted inputs")
        void handlesEmptyInputs() {
            assertTrue(BuildingCardFactory.createAllBuildingCards(List.of(), List.of()).isEmpty());
        }

        @Test
        @DisplayName("propagates exception from invalid normal DTO")
        void propagatesExceptionFromInvalidNormalDto() {
            BuildingCardDTO invalid = simpleDto("InvalidBuilding");

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.createAllBuildingCards(List.of(invalid), List.of())
            );

            assertEquals("Unknown simple buildingType: InvalidBuilding", exception.getMessage());
        }

        @Test
        @DisplayName("propagates exception from invalid targeted DTO")
        void propagatesExceptionFromInvalidTargetedDto() {
            TargetedBuildingCardDTO invalid = targetedDto("InvalidTargetedBuilding");

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> BuildingCardFactory.createAllBuildingCards(List.of(), List.of(invalid))
            );

            assertEquals("Unknown targeted buildingType: InvalidTargetedBuilding", exception.getMessage());
        }
    }
}