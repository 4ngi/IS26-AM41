package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.*;
import it.polimi.ingsw.is26am41.BoardFactory.GameDataLoader;
import it.polimi.ingsw.is26am41.Model.Enums.BuildingType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Repository containing the client-side card and board element prototypes.
 *
 * <p>The repository is initialized once from the game data and provides access
 * to the corresponding client representations.</p>
 */
public class ClientCardRepo {

    private final static Map<Integer, ClientBuilding>              allBuildings;
    private final static Map<Integer, ClientCardRow.ClientCharacter> allCharacters;
    private final static Map<Integer, ClientCardRow.ClientEventRow> allEvents;
    private final static Map<Character, ClientOfferTile> allOfferTiles;
    private final static Map<Integer, ClientTurnOrderTile> allTurnOrderTiles;

    static {
        GameDataLoader gameDataLoader = new GameDataLoader();
        GameDataDTO data = gameDataLoader.load();
        allBuildings  = buildBuildings(data);
        allCharacters = buildCharacters(data);
        allEvents      = buildEvents(data);
        allOfferTiles  = buildOfferTiles(data);
        allTurnOrderTiles = buildTurnOrderTiles(data);
    }

    // ── getters ──────────────────────────────────────────────────────────────

    /**
     * Returns the building associated with the specified identifier.
     *
     * @param id identifier of the building
     * @return the corresponding client building
     * @throws IllegalArgumentException if no building exists for the identifier
     */
    public static ClientBuilding getBuilding(int id) {
        ClientBuilding b = allBuildings.get(id);
        if (b == null) throw new IllegalArgumentException("Building not found: id=" + id);
        return b;
    }

    /**
     * Returns the character associated with the specified identifier.
     *
     * @param id identifier of the character
     * @return the corresponding client character
     * @throws IllegalArgumentException if no character exists for the identifier
     */
    public static ClientCardRow.ClientCharacter getCharacter(int id) {
        ClientCardRow.ClientCharacter c = allCharacters.get(id);
        if (c == null) throw new IllegalArgumentException("Character not found: id=" + id);
        return c;
    }

    /**
     * Returns the event associated with the specified identifier.
     *
     * @param id identifier of the event
     * @return the corresponding client event
     * @throws IllegalArgumentException if no event exists for the identifier
     */
    public static ClientCardRow.ClientEventRow getEvent(int id) {
        ClientCardRow.ClientEventRow e = allEvents.get(id);
        if (e == null) throw new IllegalArgumentException("Event not found: id=" + id);
        return e;
    }

    /**
     * Returns a copy of the offer tile identified by the specified letter.
     *
     * @param letter identifier of the offer tile
     * @return a copy of the corresponding offer tile
     * @throws IllegalArgumentException if no offer tile exists for the letter
     */
    public static ClientOfferTile getOfferTile(char letter) {
        ClientOfferTile t = allOfferTiles.get(letter).copy();
        if (t == null) throw new IllegalArgumentException("Offer tile not found: " + letter);
        return t;
    }

    /**
     * Returns a copy of the turn order tile for the specified number of players.
     *
     * @param numPlayers number of players supported by the tile
     * @return a copy of the corresponding turn order tile
     */
    public static ClientTurnOrderTile getTurnOrderTile(int numPlayers){
        return allTurnOrderTiles.get(numPlayers).copy();
    }

    // ── builders ─────────────────────────────────────────────────────────────

    /**
     * Builds the repository of client building cards from the loaded game data.
     *
     * @param data loaded game data
     * @return map of building identifiers to client buildings
     */
    private static Map<Integer, ClientBuilding> buildBuildings(GameDataDTO data) {
        Map<Integer, ClientBuilding> result = new HashMap<>();

        for (BuildingCardDTO dto : data.BuildingCard) {
            result.put(dto.id, new ClientBuilding(
                    dto.id, Era.valueOf(dto.era), dto.foodCost, dto.pointsPP,
                    BuildingType.valueOf(dto.buildingType)
            ));
        }
        for (TargetedBuildingCardDTO dto : data.TargetedBuildingCard) {
            result.put(dto.id, new ClientBuilding(
                    dto.id, Era.valueOf(dto.era), dto.foodCost, dto.pointsPP,
                    BuildingType.valueOf(dto.buildingType)
            ));
        }

        return result;
    }

    /**
     * Builds the repository of client character cards from the loaded game data.
     *
     * @param data loaded game data
     * @return map of character identifiers to client characters
     */
    private static Map<Integer, ClientCardRow.ClientCharacter> buildCharacters(GameDataDTO data) {
        Map<Integer, ClientCardRow.ClientCharacter> result = new HashMap<>();

        for (HunterCardDTO   dto : data.HunterCard)
            result.put(dto.id, new ClientHunter(dto.id,   Era.valueOf(dto.era), dto.characterType, dto.hunterHasHam));
        for (ShamanCardDTO   dto : data.ShamanCard)
            result.put(dto.id, new ClientShaman(dto.id,   Era.valueOf(dto.era), dto.characterType, dto.stars));
        for (BuilderCardDTO  dto : data.BuilderCard)
            result.put(dto.id, new ClientBuilder(dto.id,  Era.valueOf(dto.era), dto.characterType, dto.discount, dto.endGamePP));
        for (ArtistCardDTO   dto : data.ArtistCard)
            result.put(dto.id, new ClientArtist(dto.id,   Era.valueOf(dto.era),dto.characterType));
        for (GathererCardDTO dto : data.GathererCard)
            result.put(dto.id, new ClientGatherer(dto.id, Era.valueOf(dto.era), dto.characterType));
        for (InventorCardDTO dto : data.InventorCard)
            result.put(dto.id, new ClientInventor(dto.id, Era.valueOf(dto.era), dto.characterType, dto.iconType));

        return result;
    }
    /**
     * Builds the repository of client event cards from the loaded game data.
     *
     * @param data loaded game data
     * @return map of event identifiers to client events
     */
    private static Map<Integer, ClientCardRow.ClientEventRow> buildEvents(GameDataDTO data) {
        Map<Integer, ClientCardRow.ClientEventRow> result = new HashMap<>();
        for (EventCardDTO dto : data.EventCard)
            result.put(dto.id, new ClientCardRow.ClientEventRow(
                    dto.id, Era.valueOf(dto.era), dto.isFinal,dto.eventType, dto.ppWinner, dto.ppLoser, dto.minArtistsToWin));
        return result;
    }

    /**
     * Builds the repository of client offer tiles from the loaded game data.
     *
     * @param data loaded game data
     * @return map of offer tile letters to client offer tiles
     */
    private static Map<Character,ClientOfferTile> buildOfferTiles(GameDataDTO data) {
        Map<Character, ClientOfferTile> result = new HashMap<>();
        for (OfferTileDTO dto : data.OfferTile) {
            result.put(dto.letter,
                    new ClientOfferTile(dto.letter, dto.ham, dto.numUpArrows, dto.numDownArrows));
        }
        return result;
    }

    /**
     * Builds the repository of client turn order tiles from the loaded game data.
     *
     * @param data loaded game data
     * @return map of player counts to client turn order tiles
     */
    private static Map<Integer, ClientTurnOrderTile> buildTurnOrderTiles(GameDataDTO data) {
        Map<Integer, ClientTurnOrderTile> result = new HashMap<>();
        for (TurnOrderTileDTO dto : data.TurnOrderTile) {
            result.put(dto.slots.size(),
                    new ClientTurnOrderTile(dto.slots.size(), buildTurnOrderSlots(dto.slots)));
        }
        return result;
    }

    /**
     * Builds the client representation of the slots contained in a turn order tile.
     *
     * @param slots data transfer objects describing the turn order slots
     * @return list of corresponding client turn order slots
     */
    private static List<ClientTurnOrderSlot> buildTurnOrderSlots(List<TurnOrderSlotDTO> slots) {
        List<ClientTurnOrderSlot> result = new ArrayList<>();

        for (TurnOrderSlotDTO dto : slots) {
            result.add(new ClientTurnOrderSlot(
                    dto.position,
                    dto.ham,
                    dto.pp
            ));
        }
        return result;
    }

    /**
     * Prevents instantiation of this utility repository.
     */
    private ClientCardRepo() {}
}
