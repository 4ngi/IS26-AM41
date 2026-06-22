package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.BuildingCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.CharacterCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.EventCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.OfferTileDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderSlotDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderTileDTO;
import it.polimi.ingsw.is26am41.Model.Board.OfferTile;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlot;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loads and stores all cards and board tiles available in the game.
 * <p>
 * The repository builds model objects from the data loaded by {@link GameDataLoader}
 * and exposes read-only views of the resulting collections.
 */
public class CardRepository {

    private final List<CharacterInterface> allCharacterCards;
    private final List<EventInterface> allEventCards;
    private final List<BuildingInterface> allBuildingCards;
    private final List<OfferTileInterface> allOfferTiles;
    private final List<TurnOrderTileInterface> allTurnOrderTiles;

    /**
     * Loads game data and initializes all card and board tile collections.
     */
    public CardRepository() {
        GameDataLoader gameDataLoader = new GameDataLoader();
        GameDataDTO gameData = gameDataLoader.load();

        allCharacterCards = CharacterCardFactory.createAllCharacterCards(gameData);
        allEventCards = EventCardFactory.createAllEventCards(gameData.EventCard);
        allBuildingCards = BuildingCardFactory.createAllBuildingCards(
                gameData.BuildingCard,
                gameData.TargetedBuildingCard
        );
        allOfferTiles = buildOfferTiles(gameData.OfferTile);
        allTurnOrderTiles = buildTurnOrderTiles(gameData.TurnOrderTile);
    }

    /**
     * Returns all available character cards.
     *
     * @return an unmodifiable list of character cards
     */
    public List<CharacterInterface> getAllCharacterCards() {
        return Collections.unmodifiableList(allCharacterCards);
    }

    /**
     * Returns all available event cards.
     *
     * @return an unmodifiable list of event cards
     */
    public List<EventInterface> getAllEventCards() {
        return Collections.unmodifiableList(allEventCards);
    }

    /**
     * Returns all available building cards.
     *
     * @return an unmodifiable list of building cards
     */
    public List<BuildingInterface> getAllBuildingCards() {
        return Collections.unmodifiableList(allBuildingCards);
    }

    /**
     * Returns all available offer tiles.
     *
     * @return an unmodifiable list of offer tiles
     */
    public List<OfferTileInterface> getAllOfferTiles() {
        return Collections.unmodifiableList(allOfferTiles);
    }

    /**
     * Returns all available turn order tiles.
     *
     * @return an unmodifiable list of turn order tiles
     */
    public List<TurnOrderTileInterface> getAllTurnOrderTiles() {
        return Collections.unmodifiableList(allTurnOrderTiles);
    }

    /**
     * Builds offer tiles from the corresponding DTO collection.
     *
     * @param offerTileDtos DTOs describing the offer tiles
     * @return the created offer tiles
     */
    private List<OfferTileInterface> buildOfferTiles(List<OfferTileDTO> offerTileDtos) {
        List<OfferTileInterface> offerTiles = new ArrayList<>();

        for (OfferTileDTO offerTileDto : offerTileDtos) {
            offerTiles.add(new OfferTile(
                    offerTileDto.letter,
                    offerTileDto.ham,
                    offerTileDto.numUpArrows,
                    offerTileDto.numDownArrows,
                    offerTileDto.minPlayers
            ));
        }

        return offerTiles;
    }

    /**
     * Builds turn order tiles from the corresponding DTO collection.
     *
     * @param turnOrderTileDtos DTOs describing the turn order tiles
     * @return the created turn order tiles
     */
    private List<TurnOrderTileInterface> buildTurnOrderTiles(
            List<TurnOrderTileDTO> turnOrderTileDtos
    ) {
        List<TurnOrderTileInterface> turnOrderTiles = new ArrayList<>();

        for (TurnOrderTileDTO turnOrderTileDto : turnOrderTileDtos) {
            turnOrderTiles.add(
                    new TurnOrderTile(buildTurnOrderSlots(turnOrderTileDto.slots))
            );
        }

        return turnOrderTiles;
    }

    /**
     * Builds turn order slots from the corresponding DTO collection.
     *
     * @param turnOrderSlotDtos DTOs describing the turn order slots
     * @return the created turn order slots
     */
    private List<TurnOrderSlotInterface> buildTurnOrderSlots(
            List<TurnOrderSlotDTO> turnOrderSlotDtos
    ) {
        List<TurnOrderSlotInterface> turnOrderSlots = new ArrayList<>();

        for (TurnOrderSlotDTO turnOrderSlotDto : turnOrderSlotDtos) {
            turnOrderSlots.add(new TurnOrderSlot(
                    turnOrderSlotDto.position,
                    turnOrderSlotDto.ham,
                    turnOrderSlotDto.pp
            ));
        }

        return turnOrderSlots;
    }
}