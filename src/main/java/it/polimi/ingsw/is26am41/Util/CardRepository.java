
package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTile;
import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.*;
import it.polimi.ingsw.is26am41.Util.dto.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CardRepository implements CardRepositoryInterface {
    private final List<CharacterCardInterface> allCharacterCard;
    private final List<EventCardInterface> allEventCard;    // CharacterCard + EventCard insieme
    private final List<BuildingCardInterface> allBuildingCard;
    private final List<OfferTileInterface> allOfferTile;
    private final TurnOrderTileInterface allTurnOrderTile;

    public CardRepository(GameDataDTO data) {
        this.allCharacterCards  = buildCharacterCards(data.CharacterCard);
        this.allEventCards      = buildEventCards(data.EventCard);
        this.allBuildingCards   = buildBuildingCards(data.BuildingCard);
        this.allOfferTiles      = buildOfferTiles(data.offerTiles);
        this.allTurnOrderTiles  = buildTurnOrderTiles(data.turnOrderTiles);
    }

    // ── Public accessors ──────────────────────────────────────────────────────

    /** Returns all 84 character cards. */
    public List<CharacterCardInterface> getAllCharacterCards() {
        return Collections.unmodifiableList(allCharacterCards);
    }

    /** Returns all event cards (regular + final). */
    public List<EventCardInterface> getAllEventCards() {
        return Collections.unmodifiableList(allEventCards);
    }

    /** Returns all 21 building cards. */
    public List<BuildingCardInterface> getAllBuildingCards() {
        return Collections.unmodifiableList(allBuildingCards);
    }

    /** Returns offer tile DTOs (BoardFactory uses them to build the offer track). */
    public List<OfferTileInterface> getAllOfferTiles() {
        return Collections.unmodifiableList(allOfferTiles);
    }

    /** Returns the turn order tile DTO for the given player count. */
    public TurnOrderTileInterface getTurnOrderTile(int numPlayers) {
        return allTurnOrderTile;
    }

    // ── Private conversion helpers ────────────────────────────────────────────

    private List<CharacterCard> buildCharacterCards(List<CharacterCardDTO> dtos) {
        List<CharacterCard> result = new ArrayList<>();
        for (CharacterCardDTO dto : dtos) {
            result.add(new CharacterCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    CharacterType.valueOf(dto.characterType),
                    InventorIconType.valueOf(dto.inventorIconType),
                    dto.minPlayers,
                    dto.hunterHasHam,
                    dto.shamanStars,
                    dto.builderDiscount,
                    dto.builderPP
            ));
        }
        return result;
    }

    private List<EventCard> buildEventCards(List<EventCardDTO> dtos) {
        List<EventCard> result = new ArrayList<>();
        for (EventCardDTO dto : dtos) {
            EventStrategy strategy = EventStrategyFactory.create(dto.eventStrategy);
            result.add(new EventCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.isFinal,
                    strategy,
                    dto.ppWinner,
                    dto.ppLoser,
                    dto.minArtistsToWin
            ));
        }
        return result;
    }

    private List<BuildingCard> buildBuildingCards(List<BuildingCardDTO> dtos) {
        List<BuildingCard> result = new ArrayList<>();
        for (BuildingCardDTO dto : dtos) {
            BuildingEffectStrategy strategy =
                    BuildingEffectStrategyFactory.create(dto.buildingEffectStrategy,
                            dto.targetCharacterType);
            result.add(new BuildingCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.foodCost,
                    dto.pointsPP,
                    strategy,
                    dto.description
            ));
        }
        return result;
    }
}







/*
    @Override
    public List<TribeCardInterface> getTribeCards() { return Collections.unmodifiableList(tribeCardInterfaces); }
    @Override
    public List<BuildingCardInterface> getBuildingCards() { return Collections.unmodifiableList(buildingCardInterfaces); }
    @Override
    public List<OfferTileInterface> getOfferTiles() { return Collections.unmodifiableList(offerTileInterfaces); }
    @Override
    public List<TurnOrderTileInterface> getTurnOrderTiles() { return Collections.unmodifiableList(turnOrderTileInterfaces); }
*/
}

