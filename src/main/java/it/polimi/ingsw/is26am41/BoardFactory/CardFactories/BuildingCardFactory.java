package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.BuildingCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TargetedBuildingCardDTO;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings.*;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


/**
 * Creates building cards from their corresponding data transfer objects.
 */
public class BuildingCardFactory {

    private BuildingCardFactory() {
    }

    /**
     * Maps simple building type names to their creation functions.
     */
    private static final Map<String, Function<BuildingCardDTO, BuildingInterface>> SIMPLE =
            Map.ofEntries(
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

    /**
     * Maps targeted building type names to their creation functions.
     */
    private static final Map<String, Function<TargetedBuildingCardDTO, BuildingInterface>> TARGETED =
            Map.ofEntries(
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

    /**
     * Creates a simple building card from its DTO.
     *
     * @param dto the DTO containing the building card data
     * @return the corresponding building card
     * @throws IllegalArgumentException if the building type is unknown
     */
    public static BuildingInterface create(BuildingCardDTO dto) {
        Function<BuildingCardDTO, BuildingInterface> creator = SIMPLE.get(dto.buildingType);

        if (creator == null) {
            throw new IllegalArgumentException("Unknown simple buildingType: " + dto.buildingType);
        }

        return creator.apply(dto);
    }

    /**
     * Creates a targeted building card from its DTO.
     *
     * @param dto the DTO containing the targeted building card data
     * @return the corresponding building card
     * @throws IllegalArgumentException if the building type is unknown
     */
    public static BuildingInterface create(TargetedBuildingCardDTO dto) {
        Function<TargetedBuildingCardDTO, BuildingInterface> creator = TARGETED.get(dto.buildingType);

        if (creator == null) {
            throw new IllegalArgumentException("Unknown targeted buildingType: " + dto.buildingType);
        }

        return creator.apply(dto);
    }

    /**
     * Creates all building cards contained in the provided DTO lists.
     *
     * @param normalDtos the DTOs of simple building cards
     * @param targetedDtos the DTOs of targeted building cards
     * @return the created building cards
     */
    public static List<BuildingInterface> createAllBuildingCards(
            List<BuildingCardDTO> normalDtos,
            List<TargetedBuildingCardDTO> targetedDtos
    ) {
        List<BuildingInterface> result = new ArrayList<>();

        for (BuildingCardDTO dto : normalDtos) {
            result.add(create(dto));
        }

        for (TargetedBuildingCardDTO dto : targetedDtos) {
            result.add(create(dto));
        }

        return result;
    }
}