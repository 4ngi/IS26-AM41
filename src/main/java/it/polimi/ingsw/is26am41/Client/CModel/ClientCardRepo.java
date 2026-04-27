package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.*;
import it.polimi.ingsw.is26am41.BoardFactory.GameDataLoader;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.HashMap;
import java.util.Map;

public class ClientCardRepo {

    private static Map<Integer, ClientBuilding>              allBuildings;
    private static Map<Integer, ClientCardRow.ClientCharacter> allCharacters;

    static {
        GameDataLoader gameDataLoader = new GameDataLoader();
        GameDataDTO data = gameDataLoader.load();
        allBuildings  = buildBuildings(data);
        allCharacters = buildCharacters(data);
    }

    // ── getters ──────────────────────────────────────────────────────────────

    public static ClientBuilding getBuilding(int id) {
        ClientBuilding b = allBuildings.get(id);
        if (b == null) throw new IllegalArgumentException("Building not found: id=" + id);
        return b;
    }

    public static ClientCardRow.ClientCharacter getCharacter(int id) {
        ClientCardRow.ClientCharacter c = allCharacters.get(id);
        if (c == null) throw new IllegalArgumentException("Character not found: id=" + id);
        return c;
    }

    public static boolean isBuilding(int cardId) {
        return allBuildings.containsKey(cardId);
    }

    // ── builders ─────────────────────────────────────────────────────────────

    private static Map<Integer, ClientBuilding> buildBuildings(GameDataDTO data) {
        Map<Integer, ClientBuilding> result = new HashMap<>();

        for (BuildingCardDTO dto : data.BuildingCard) {
            result.put(dto.id,
                    new ClientBuilding(dto.id, Era.valueOf(dto.era), dto.foodCost, dto.pointsPP));
        }
        for (TargetedBuildingCardDTO dto : data.TargetedBuildingCard) {
            result.put(dto.id,
                    new ClientBuilding(dto.id, Era.valueOf(dto.era), dto.foodCost, dto.pointsPP));
        }

        return result;
    }

    private static Map<Integer, ClientCardRow.ClientCharacter> buildCharacters(GameDataDTO data) {
        Map<Integer, ClientCardRow.ClientCharacter> result = new HashMap<>();

        for (HunterCardDTO   dto : data.HunterCard)
            result.put(dto.id, new ClientHunter(dto.id,   Era.valueOf(dto.era), dto.hunterHasHam));
        for (ShamanCardDTO   dto : data.ShamanCard)
            result.put(dto.id, new ClientShaman(dto.id,   Era.valueOf(dto.era), dto.stars));
        for (BuilderCardDTO  dto : data.BuilderCard)
            result.put(dto.id, new ClientBuilder(dto.id,  Era.valueOf(dto.era), dto.discount, dto.endGamePP));
        for (ArtistCardDTO   dto : data.ArtistCard)
            result.put(dto.id, new ClientArtist(dto.id,   Era.valueOf(dto.era)));
        for (GathererCardDTO dto : data.GathererCard)
            result.put(dto.id, new ClientGatherer(dto.id, Era.valueOf(dto.era)));
        for (InventorCardDTO dto : data.InventorCard)
            result.put(dto.id, new ClientInventor(dto.id, Era.valueOf(dto.era), dto.iconType));

        return result;
    }

    private ClientCardRepo() {}
}
