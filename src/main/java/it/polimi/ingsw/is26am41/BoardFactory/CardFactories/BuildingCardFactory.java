package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.BuildingCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TargetedBuildingCardDTO;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.CavePaintingFoodBonus;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.DoubleBuildersPrestige;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.ExtraPick;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.FoodBonusPerCharacterSet;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.FoodBonusPerInventorPair;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.HuntFoodAndPrestigeBonus;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.PrestigeBonus;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.PrestigeBonusPerCharacter;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.PrestigeBonusPerCharacterSet;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.ShamanicRitualDoubleWin;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.ShamanicRitualLossProtection;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.ShamanicRitualStarBonus;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.SustenanceDiscountPerCharacter;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.TurnOrderTileFoodBonus;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Creates building card instances from their corresponding data transfer objects.
 */
public class BuildingCardFactory {

    private static final Map<String, Function<BuildingCardDTO, BuildingInterface>>
            SIMPLE_BUILDING_CREATORS = Map.ofEntries(
            Map.entry("FoodBonusPerCharacterSet",
                    dto -> new FoodBonusPerCharacterSet(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("ShamanicRitualLossProtection",
                    dto -> new ShamanicRitualLossProtection(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("TurnOrderTileFoodBonus",
                    dto -> new TurnOrderTileFoodBonus(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("FoodBonusPerInventorPair",
                    dto -> new FoodBonusPerInventorPair(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("ShamanicRitualDoubleWin",
                    dto -> new ShamanicRitualDoubleWin(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("HuntFoodAndPrestigeBonus",
                    dto -> new HuntFoodAndPrestigeBonus(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("DoubleBuildersPrestige",
                    dto -> new DoubleBuildersPrestige(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("CavePaintingFoodBonus",
                    dto -> new CavePaintingFoodBonus(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("PrestigeBonusPerCharacterSet",
                    dto -> new PrestigeBonusPerCharacterSet(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("ShamanicRitualStarBonus",
                    dto -> new ShamanicRitualStarBonus(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("ExtraPick",
                    dto -> new ExtraPick(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    )),
            Map.entry("PrestigeBonus",
                    dto -> new PrestigeBonus(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP
                    ))
    );

    private static final Map<String, Function<TargetedBuildingCardDTO, BuildingInterface>>
            TARGETED_BUILDING_CREATORS = Map.ofEntries(
            Map.entry("SustenanceDiscountPerCharacter",
                    dto -> new SustenanceDiscountPerCharacter(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP,
                            CharacterType.valueOf(dto.targetCharacterType)
                    )),
            Map.entry("PrestigeBonusPerCharacter",
                    dto -> new PrestigeBonusPerCharacter(
                            Era.valueOf(dto.era),
                            dto.id,
                            dto.foodCost,
                            dto.pointsPP,
                            CharacterType.valueOf(dto.targetCharacterType),
                            dto.bonusPP
                    ))
    );

    private BuildingCardFactory() {
    }

    /**
     * Creates a standard building card from its DTO.
     *
     * @param buildingCardDto DTO containing the building card data
     * @return the corresponding building card instance
     * @throws IllegalArgumentException if the building type is not supported
     */
    public static BuildingInterface create(BuildingCardDTO buildingCardDto) {
        Function<BuildingCardDTO, BuildingInterface> buildingCreator =
                SIMPLE_BUILDING_CREATORS.get(buildingCardDto.buildingType);

        if (buildingCreator == null) {
            throw new IllegalArgumentException(
                    "Unknown simple buildingType: " + buildingCardDto.buildingType
            );
        }

        return buildingCreator.apply(buildingCardDto);
    }

    /**
     * Creates a targeted building card from its DTO.
     *
     * @param targetedBuildingCardDto DTO containing the targeted building card data
     * @return the corresponding targeted building card instance
     * @throws IllegalArgumentException if the building type is not supported
     */
    public static BuildingInterface create(TargetedBuildingCardDTO targetedBuildingCardDto) {
        Function<TargetedBuildingCardDTO, BuildingInterface> buildingCreator =
                TARGETED_BUILDING_CREATORS.get(targetedBuildingCardDto.buildingType);

        if (buildingCreator == null) {
            throw new IllegalArgumentException(
                    "Unknown targeted buildingType: " + targetedBuildingCardDto.buildingType
            );
        }

        return buildingCreator.apply(targetedBuildingCardDto);
    }

    /**
     * Creates all building cards contained in the provided DTO collections.
     *
     * @param standardBuildingDtos DTOs of standard building cards
     * @param targetedBuildingDtos DTOs of targeted building cards
     * @return a list containing all created building cards
     */
    public static List<BuildingInterface> createAllBuildingCards(
            List<BuildingCardDTO> standardBuildingDtos,
            List<TargetedBuildingCardDTO> targetedBuildingDtos
    ) {
        List<BuildingInterface> buildingCards = new ArrayList<>();

        for (BuildingCardDTO buildingCardDto : standardBuildingDtos) {
            buildingCards.add(create(buildingCardDto));
        }

        for (TargetedBuildingCardDTO targetedBuildingCardDto : targetedBuildingDtos) {
            buildingCards.add(create(targetedBuildingCardDto));
        }

        return buildingCards;
    }
}