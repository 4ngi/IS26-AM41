package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings.*;
import it.polimi.ingsw.is26am41.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Util.dto.BuildingCardDTO;
import it.polimi.ingsw.is26am41.Util.dto.TargetedBuildingCardDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class BuildingCardFactory {

    private BuildingCardFactory() {
    }

    private static final Map<String, Function<BuildingCardDTO, BuildingCardInterface>> SIMPLE =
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

    private static final Map<String, Function<TargetedBuildingCardDTO, BuildingCardInterface>> TARGETED =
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

    public static BuildingCardInterface create(BuildingCardDTO dto) {
        Function<BuildingCardDTO, BuildingCardInterface> creator = SIMPLE.get(dto.buildingType);

        if (creator == null) {
            throw new IllegalArgumentException("Unknown simple buildingType: " + dto.buildingType);
        }

        return creator.apply(dto);
    }

    public static BuildingCardInterface create(TargetedBuildingCardDTO dto) {
        Function<TargetedBuildingCardDTO, BuildingCardInterface> creator = TARGETED.get(dto.buildingType);

        if (creator == null) {
            throw new IllegalArgumentException("Unknown targeted buildingType: " + dto.buildingType);
        }

        return creator.apply(dto);
    }

    public static List<BuildingCardInterface> createAllBuildingCards(
            List<BuildingCardDTO> normalDtos,
            List<TargetedBuildingCardDTO> targetedDtos
    ) {
        List<BuildingCardInterface> result = new ArrayList<>();

        for (BuildingCardDTO dto : normalDtos) {
            result.add(create(dto));
        }

        for (TargetedBuildingCardDTO dto : targetedDtos) {
            result.add(create(dto));
        }

        return result;
    }
}