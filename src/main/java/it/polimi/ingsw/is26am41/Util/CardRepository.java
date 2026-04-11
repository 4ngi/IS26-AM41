
package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.*;
import it.polimi.ingsw.is26am41.Cards.*;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingStrategy;
import it.polimi.ingsw.is26am41.Cards.Characters.*;
import it.polimi.ingsw.is26am41.Cards.EventStrategies.EventStrategy;
import it.polimi.ingsw.is26am41.Util.Factory.BuildingStrategyFactory;
import it.polimi.ingsw.is26am41.Util.Factory.EventStrategyFactory;
import it.polimi.ingsw.is26am41.Util.dto.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CardRepository implements CardRepositoryInterface {
    private final List<CharacterCardInterface> allCharacterCards;
    private final List<EventCardInterface> allEventCards;
    private final List<BuildingCardInterface> allBuildingCards;
    private final List<OfferTileInterface> allOfferTiles;
    private final List<TurnOrderTileInterface> allTurnOrderTiles;


    public CardRepository(GameDataDTO data) {
        this.allCharacterCards  = buildCharacterCards(data);
        this.allEventCards      = buildEventCards(data.EventCard);
        this.allBuildingCards = buildBuildingCards(data.BuildingCard, data.TargetedBuildingCard);
        this.allOfferTiles      = buildOfferTiles(data.OfferTile);
        this.allTurnOrderTiles  = buildTurnOrderTiles(data.TurnOrderTile);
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

    /** Returns turn order tile DTOs. */
    public List<TurnOrderTileInterface> getAllTurnOrderTiles() {
        return Collections.unmodifiableList(allTurnOrderTiles);
    }

    // ── Private conversion helpers ────────────────────────────────────────────

    private List<CharacterCardInterface> buildCharacterCards(GameDataDTO data) {
        List<CharacterCardInterface> result = new ArrayList<>();
        // HunterCard
        for (HunterCardDTO dto : data.HunterCard) {
            result.add(new HunterCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.hunterHasHam,
                    dto.minPlayers
            ));
        }
        // ShamanCard
        for (ShamanCardDTO dto : data.ShamanCard) {
            result.add(new ShamanCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.stars,
                    dto.minPlayers
            ));
        }

        // BuilderCard
        for (BuilderCardDTO dto : data.BuilderCard) {
            result.add(new BuilderCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.discount,
                    dto.endGamePP,
                    dto.minPlayers
            ));
        }

        // InventorCard
        for (InventorCardDTO dto : data.InventorCard) {
            result.add(new InventorCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    InventorIconType.fromId(dto.iconType),
                    dto.minPlayers
            ));
        }

        // ArtistCard
        for (ArtistCardDTO dto : data.ArtistCard) {
            result.add(new ArtistCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers
            ));
        }

        // GathererCard
        for (GathererCardDTO dto : data.GathererCard) {
            result.add(new GathererCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers
            ));
        }

        return result;
    }


    private List<EventCardInterface> buildEventCards(List<EventCardDTO> dtos) {
        List<EventCardInterface> result = new ArrayList<>();
        for (EventCardDTO dto : dtos) {
            EventStrategy strategy = EventStrategyFactory.create(dto.eventStrategy);
            result.add(new EventCard(
                    dto.isFinal,
                    strategy,
                    dto.ppWinner,
                    dto.ppLoser,
                    dto.minArtistsToWin,
                    dto.id,
                    Era.valueOf(dto.era)

            ));
        }
        return result;
    }

    private List<BuildingCardInterface> buildBuildingCards(
            List<BuildingCardDTO> normalDtos,
            List<TargetedBuildingCardDTO> targetDtos) {
        List<BuildingCardInterface> result = new ArrayList<>();

        for (BuildingCardDTO dto : normalDtos) {
            BuildingStrategy strategy = BuildingStrategyFactory.create(dto.buildingStrategy);

            result.add(new BuildingCard(
                    Era.valueOf(dto.era),
                    dto.id,
                    dto.foodCost,
                    dto.pointsPP,
                    strategy
            ));
        }

        for (TargetedBuildingCardDTO dto : targetDtos) {
            BuildingStrategy strategy = BuildingStrategyFactory.create(
                    dto.buildingStrategy,
                    CharacterType.valueOf(dto.targetCharacterType),
                    dto.pointsPP
            );

            result.add(new BuildingCard(
                    Era.valueOf(dto.era),
                    dto.id,
                    dto.foodCost,
                    dto.pointsPP,
                    strategy
            ));
        }

        return result;
    }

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

    private List<TurnOrderTileInterface> buildTurnOrderTiles(List<TurnOrderTileDTO> dtos) {
        List<TurnOrderTileInterface> result = new ArrayList<>();
        for (TurnOrderTileDTO dto : dtos) {
            result.add(new TurnOrderTile(
                    buildSlots(dto.slots)
            ));
        }
        return result;
    }

    private List<TurnOrderSlotInterface> buildSlots(List<TurnOrderSlotDTO> dtos) {
        List<TurnOrderSlotInterface> result = new ArrayList<>();

        for (TurnOrderSlotDTO dto : dtos) {
            result.add(new TurnOrderSlot(
                    dto.ham,
                    dto.pp
            ));
        }
        return result;
    }
}




