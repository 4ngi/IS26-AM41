package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTrack;
import it.polimi.ingsw.is26am41.Model.Board.OfferTrackInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeck;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeck;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Builds the decks and board components required to initialize a game.
 */
public class BoardFactory{

        CardRepository cardRepository;
      //Building counts per era based on number of players.

    private final int[][] BUILDING_COUNTS = {
            {1, 2, 3},  // 2 players
            {2, 2, 4},  // 3 players
            {2, 3, 4},  // 4 players
            {2, 3, 5}   // 5 players
    };


    public BoardFactory() {
        cardRepository = new CardRepository();
    }

    // ── Public build methods ──────────────────────────────────────────────────

    /**
     * Rules applied:
     * - Character cards with minPlayers > numPlayers are excluded.
     * - All regular event cards are included regardless of numPlayers
     *   (events have no minPlayers constraint in the rules).
     * - Cards are split by era and each era is shuffled independently.
     * - Final deck order (top to bottom): Era I → Era II → Era III → 2 final events.
     */


    public TribeDeckInterface buildTribeDeck(int numPlayers) {
        validatePlayerCount(numPlayers);

        ArrayList<CharacterInterface> validCharacters = new ArrayList<>(
                cardRepository.getAllCharacterCards()
                        .stream()
                        .filter(c -> c.getMinPlayers() <= numPlayers)
                        .toList()
        );

        ArrayList<EventInterface> regularEvents = new ArrayList<>(
                cardRepository.getAllEventCards()
                        .stream()
                        .filter(e -> !e.isFinal())
                        .toList()
        );

        ArrayList<EventInterface> finalEvents = new ArrayList<>(
                cardRepository.getAllEventCards()
                        .stream()
                        .filter(EventInterface::isFinal)
                        .toList()
        );

        ArrayList<CharacterInterface> eraICards = filterByEra(validCharacters, Era.I);
        ArrayList<CharacterInterface> eraIICards = filterByEra(validCharacters, Era.II);
        ArrayList<CharacterInterface> eraIIICards = filterByEra(validCharacters, Era.III);

        ArrayList<EventInterface> eraIEvents = filterEventsByEra(regularEvents, Era.I);
        ArrayList<EventInterface> eraIIEvents = filterEventsByEra(regularEvents, Era.II);
        ArrayList<EventInterface> eraIIIEvents = filterEventsByEra(regularEvents, Era.III);

        ArrayList<TribeCardInterface> deckEraI = mergeAndShuffle(eraICards, eraIEvents);
        ArrayList<TribeCardInterface> deckEraII = mergeAndShuffle(eraIICards, eraIIEvents);
        ArrayList<TribeCardInterface> deckEraIII = mergeAndShuffle(eraIIICards, eraIIIEvents);

        ArrayList<TribeCardInterface> fullDeck = new ArrayList<>();
        fullDeck.addAll(deckEraI);
        fullDeck.addAll(deckEraII);
        fullDeck.addAll(deckEraIII);
        fullDeck.addAll(finalEvents);

        return new TribeDeck(fullDeck);
    }
    /**
     * Builds the three building decks (Era I, II, III) following rulebook.
     */

    public BuildingDeckInterface buildBuildingDeck(int numPlayers) {
        validatePlayerCount(numPlayers);

        ArrayList<BuildingInterface> deckEraI = drawBuildingsForEra(numPlayers, Era.I);
        ArrayList<BuildingInterface> deckEraII = drawBuildingsForEra(numPlayers, Era.II);
        ArrayList<BuildingInterface> deckEraIII = drawBuildingsForEra(numPlayers, Era.III);

        return new BuildingDeck(deckEraI, deckEraII, deckEraIII);
    }
    /**
     * Builds the offer track following rulebook.
     */

    public OfferTrackInterface buildOfferTrack(int numPlayers) {
        validatePlayerCount(numPlayers);

        List<OfferTileInterface> validTiles = cardRepository.getAllOfferTiles()
                .stream()
                .filter(t -> t.getMinPlayers() <= numPlayers)
                .sorted(Comparator.comparingInt(OfferTileInterface::getId))
                .map(OfferTileInterface::copy) // aggiunto
                .toList();

        return new OfferTrack(validTiles);
    }

    /**
     * Selects the correct turn order tile following rulebook step 2.
     */

    public TurnOrderTileInterface buildTurnOrderTile(int numPlayers) {
        validatePlayerCount(numPlayers);

        return cardRepository.getAllTurnOrderTiles()
                .stream()
                .filter(t -> t.getSlots().size() == numPlayers)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No turn order tile found for " + numPlayers + " players"))
                .copy();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Filters character cards by era.
     */
    private ArrayList<CharacterInterface> filterByEra(
            ArrayList<CharacterInterface> cards, Era era) {
        return new ArrayList<>(
                cards.stream()
                        .filter(c -> c.getEra() == era)
                        .toList()
        );
    }

    /**
     * Filters event cards by era.
     */
    private ArrayList<EventInterface> filterEventsByEra(
            ArrayList<EventInterface> events, Era era) {
        return new ArrayList<>(
                events.stream()
                        .filter(e -> e.getEra() == era)
                        .toList()
        );
    }
    /**
     * Merges character cards and event cards for the same era
     * into a single list and shuffles it.
     */
    private ArrayList<TribeCardInterface> mergeAndShuffle(
            ArrayList<CharacterInterface> characters,
            ArrayList<EventInterface> events) {

        ArrayList<TribeCardInterface> merged = new ArrayList<>();
        merged.addAll(characters);
        merged.addAll(events);
        Collections.shuffle(merged);
        return merged;
    }

    /**
     * Draws the correct number of building cards for a given era,
     * based on the BUILDING_COUNTS table and numPlayers.
     */

    private ArrayList<BuildingInterface> drawBuildingsForEra(int numPlayers, Era era) {
        int count = BUILDING_COUNTS[numPlayers - 2][era.ordinal()];

        ArrayList<BuildingInterface> pool = new ArrayList<>(
                cardRepository.getAllBuildingCards()
                        .stream()
                        .filter(b -> b.getEra() == era)
                        .toList()
        );

        if (pool.size() < count) {
            throw new IllegalStateException(
                    "Not enough " + era + " building cards: need "
                            + count + ", available " + pool.size()
            );
        }

        Collections.shuffle(pool);
        return new ArrayList<>(pool.subList(0, count));
    }

    private static void validatePlayerCount(int numPlayers) {
        if (numPlayers < 2 || numPlayers > 5) {
            throw new IllegalArgumentException(
                    "Player count must be between 2 and 5, got: " + numPlayers);
        }
    }
}