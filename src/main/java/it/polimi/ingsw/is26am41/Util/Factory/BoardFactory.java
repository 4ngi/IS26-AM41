package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Board.OfferTrack;
import it.polimi.ingsw.is26am41.Board.OfferTrackInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.Decks.BuildingDeck;
import it.polimi.ingsw.is26am41.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Cards.Decks.TribeDeck;
import it.polimi.ingsw.is26am41.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Cards.Events.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Util.CardRepository;

import javax.smartcardio.Card;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BoardFactory{


      //Building counts per era based on number of players.

    private static final int[][] BUILDING_COUNTS = {
            {1, 2, 3},  // 2 players
            {2, 2, 4},  // 3 players
            {2, 3, 4},  // 4 players
            {2, 3, 5}   // 5 players
    };


    private BoardFactory() {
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


    public static TribeDeckInterface buildTribeDeck(int numPlayers) {
        validatePlayerCount(numPlayers);

        ArrayList<CharacterCardInterface> validCharacters = new ArrayList<>(
                CardRepository.getAllCharacterCards()
                        .stream()
                        .filter(c -> c.getMinPlayers() <= numPlayers)
                        .toList()
        );

        ArrayList<EventCardInterface> regularEvents = new ArrayList<>(
                CardRepository.getAllEventCards()
                        .stream()
                        .filter(e -> !e.isFinal())
                        .toList()
        );

        ArrayList<EventCardInterface> finalEvents = new ArrayList<>(
                CardRepository.getAllEventCards()
                        .stream()
                        .filter(EventCardInterface::isFinal)
                        .toList()
        );

        ArrayList<CharacterCardInterface> eraICards = filterByEra(validCharacters, Era.I);
        ArrayList<CharacterCardInterface> eraIICards = filterByEra(validCharacters, Era.II);
        ArrayList<CharacterCardInterface> eraIIICards = filterByEra(validCharacters, Era.III);

        ArrayList<EventCardInterface> eraIEvents = filterEventsByEra(regularEvents, Era.I);
        ArrayList<EventCardInterface> eraIIEvents = filterEventsByEra(regularEvents, Era.II);
        ArrayList<EventCardInterface> eraIIIEvents = filterEventsByEra(regularEvents, Era.III);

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

    public static BuildingDeckInterface buildBuildingDeck(int numPlayers) {
        validatePlayerCount(numPlayers);

        ArrayList<BuildingCardInterface> deckEraI = drawBuildingsForEra(numPlayers, Era.I);
        ArrayList<BuildingCardInterface> deckEraII = drawBuildingsForEra(numPlayers, Era.II);
        ArrayList<BuildingCardInterface> deckEraIII = drawBuildingsForEra(numPlayers, Era.III);

        return new BuildingDeck(deckEraI, deckEraII, deckEraIII);
    }
    /**
     * Builds the offer track following rulebook.
     */

    public static OfferTrackInterface buildOfferTrack(int numPlayers) {
        validatePlayerCount(numPlayers);

        List<OfferTileInterface> validTiles =
                CardRepository.getAllOfferTiles()
                        .stream()
                        .filter(t -> t.getMinPlayers() <= numPlayers)
                        .sorted(Comparator.comparingInt(OfferTileInterface::getLetter))
                        .toList();

        return new OfferTrack(validTiles);
    }

    /**
     * Selects the correct turn order tile following rulebook step 2.
     */

    public static TurnOrderTileInterface buildTurnOrderTile(int numPlayers) {
        validatePlayerCount(numPlayers);

        return CardRepository.getAllTurnOrderTiles()
                .stream()
                .filter(t -> t.getSlots().size() == numPlayers)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No turn order tile found for " + numPlayers + " players"));
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Filters character cards by era.
     */
    private static ArrayList<CharacterCardInterface> filterByEra(
            ArrayList<CharacterCardInterface> cards, Era era) {
        return new ArrayList<>(
                cards.stream()
                        .filter(c -> c.getEra() == era)
                        .toList()
        );
    }

    /**
     * Filters event cards by era.
     */
    private static ArrayList<EventCardInterface> filterEventsByEra(
            ArrayList<EventCardInterface> events, Era era) {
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
    private static ArrayList<TribeCardInterface> mergeAndShuffle(
            ArrayList<CharacterCardInterface> characters,
            ArrayList<EventCardInterface> events) {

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

    private static ArrayList<BuildingCardInterface> drawBuildingsForEra(int numPlayers, Era era) {
        int count = BUILDING_COUNTS[numPlayers - 2][era.ordinal()];

        ArrayList<BuildingCardInterface> pool = new ArrayList<>(
                CardRepository.getAllBuildingCards()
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