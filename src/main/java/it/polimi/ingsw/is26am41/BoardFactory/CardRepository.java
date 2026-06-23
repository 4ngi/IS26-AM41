package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.BuildingCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.CharacterCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.EventCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.OfferTileDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderSlotDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderTileDTO;
import it.polimi.ingsw.is26am41.Model.Board.*;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loads and stores all cards and board components defined in the game data.
 */
public class CardRepository {

    private final List<CharacterInterface> allCharacterCards;
    private final List<EventInterface> allEventCards;
    private final List<BuildingInterface> allBuildingCards;
    private final List<OfferTileInterface> allOfferTiles;
    private final List<TurnOrderTileInterface> allTurnOrderTiles;

    /**
     * Loads the game data and creates all card and board component instances.
     */
    public CardRepository() {
        GameDataLoader gameDataLoader = new GameDataLoader();
        GameDataDTO data =  gameDataLoader.load();

        allCharacterCards = CharacterCardFactory.createAllCharacterCards(data);
        allEventCards = EventCardFactory.createAllEventCards(data.EventCard);
        allBuildingCards = BuildingCardFactory.createAllBuildingCards(
                data.BuildingCard,
                data.TargetedBuildingCard
        );
        allOfferTiles = buildOfferTiles(data.OfferTile);
        allTurnOrderTiles = buildTurnOrderTiles(data.TurnOrderTile);
    }

    /**
     * Returns all character cards.
     *
     * @return an unmodifiable list of character cards
     */
    public List<CharacterInterface> getAllCharacterCards() {
        return Collections.unmodifiableList(allCharacterCards);
    }


    /**
     * Returns all event cards.
     *
     * @return an unmodifiable list of event cards
     */
    public List<EventInterface> getAllEventCards() {
        return Collections.unmodifiableList(allEventCards);
    }


    /**
     * Returns all building cards.
     *
     * @return an unmodifiable list of building cards
     */
    public List<BuildingInterface> getAllBuildingCards() {
        return Collections.unmodifiableList(allBuildingCards);
    }


    /**
     * Returns all offer tiles.
     *
     * @return an unmodifiable list of offer tiles
     */
    public List<OfferTileInterface> getAllOfferTiles() {
        return Collections.unmodifiableList(allOfferTiles);
    }


    /**
     * Returns all turn order tiles.
     *
     * @return an unmodifiable list of turn order tiles
     */
    public List<TurnOrderTileInterface> getAllTurnOrderTiles() {
        return Collections.unmodifiableList(allTurnOrderTiles);
    }

    /**
     * Creates offer tiles from their DTOs.
     *
     * @param dtos the DTOs containing the offer tile data
     * @return the created offer tiles
     */
    private List<OfferTileInterface> buildOfferTiles(List<OfferTileDTO> dtos) {
        List<OfferTileInterface> result = new ArrayList<>();

        for (OfferTileDTO dto : dtos) {
            result.add(new OfferTile(
                    dto.letter,
                    dto.ham,
                    dto.numUpArrows,
                    dto.numDownArrows,
                    dto.minPlayers
            ));
        }

        return result;
    }

    /**
     * Creates turn order tiles from their DTOs.
     *
     * @param dtos the DTOs containing the turn order tile data
     * @return the created turn order tiles
     */
    private List<TurnOrderTileInterface> buildTurnOrderTiles(List<TurnOrderTileDTO> dtos) {
        List<TurnOrderTileInterface> result = new ArrayList<>();

        for (TurnOrderTileDTO dto : dtos) {
            result.add(new TurnOrderTile(buildTurnOrderSlots(dto.slots)));
        }

        return result;
    }

    /**
     * Creates turn order slots from their DTOs.
     *
     * @param dtos the DTOs containing the turn order slot data
     * @return the created turn order slots
     */
    private List<TurnOrderSlotInterface> buildTurnOrderSlots(List<TurnOrderSlotDTO> dtos) {
        List<TurnOrderSlotInterface> result = new ArrayList<>();

        for (TurnOrderSlotDTO dto : dtos) {
            result.add(new TurnOrderSlot(
                    dto.position,
                    dto.ham,
                    dto.pp
            ));
        }

        return result;
    }
}