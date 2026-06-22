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
 * Builds the board components required to initialize a game.
 * <p>
 * The factory selects cards and tiles according to the number of players,
 * applying the setup rules defined by the game.
 */
public class BoardFactory {

    /**
     * Number of building cards to draw for each player count and era.
     * Rows represent player counts from two to five; columns represent eras
     * from {@link Era#I} to {@link Era#III}.
     */
    private static final int[][] BUILDING_COUNTS = {
            {1, 2, 3},
            {2, 2, 4},
            {2, 3, 4},
            {2, 3, 5}
    };

    private final CardRepository cardRepository;

    /**
     * Creates a board factory using the default card repository.
     */
    public BoardFactory() {
        cardRepository = new CardRepository();
    }

    /**
     * Builds the tribe deck for the specified number of players.
     * <p>
     * Character cards unavailable at the given player count are excluded.
     * Regular cards are shuffled independently by era, while final events
     * are appended at the end of the deck.
     *
     * @param numPlayers number of players in the game
     * @return the initialized tribe deck
     * @throws IllegalArgumentException if the player count is not between two and five
     */
    public TribeDeckInterface buildTribeDeck(int numPlayers) {
        validatePlayerCount(numPlayers);

        ArrayList<CharacterInterface> validCharacters = new ArrayList<>(
                cardRepository.getAllCharacterCards()
                        .stream()
                        .filter(character -> character.getMinPlayers() <= numPlayers)
                        .toList()
        );

        ArrayList<EventInterface> regularEvents = new ArrayList<>(
                cardRepository.getAllEventCards()
                        .stream()
                        .filter(event -> !event.isFinal())
                        .toList()
        );

        ArrayList<EventInterface> finalEvents = new ArrayList<>(
                cardRepository.getAllEventCards()
                        .stream()
                        .filter(EventInterface::isFinal)
                        .toList()
        );

        ArrayList<CharacterInterface> eraICharacters =
                filterCharactersByEra(validCharacters, Era.I);
        ArrayList<CharacterInterface> eraIICharacters =
                filterCharactersByEra(validCharacters, Era.II);
        ArrayList<CharacterInterface> eraIIICharacters =
                filterCharactersByEra(validCharacters, Era.III);

        ArrayList<EventInterface> eraIEvents = filterEventsByEra(regularEvents, Era.I);
        ArrayList<EventInterface> eraIIEvents = filterEventsByEra(regularEvents, Era.II);
        ArrayList<EventInterface> eraIIIEvents = filterEventsByEra(regularEvents, Era.III);

        ArrayList<TribeCardInterface> eraIDeck =
                mergeAndShuffle(eraICharacters, eraIEvents);
        ArrayList<TribeCardInterface> eraIIDeck =
                mergeAndShuffle(eraIICharacters, eraIIEvents);
        ArrayList<TribeCardInterface> eraIIIDeck =
                mergeAndShuffle(eraIIICharacters, eraIIIEvents);

        ArrayList<TribeCardInterface> fullDeck = new ArrayList<>();
        fullDeck.addAll(eraIDeck);
        fullDeck.addAll(eraIIDeck);
        fullDeck.addAll(eraIIIDeck);
        fullDeck.addAll(finalEvents);

        return new TribeDeck(fullDeck);
    }

    /**
     * Builds the building decks for the three eras.
     *
     * @param numPlayers number of players in the game
     * @return the initialized building deck
     * @throws IllegalArgumentException if the player count is not between two and five
     */
    public BuildingDeckInterface buildBuildingDeck(int numPlayers) {
        validatePlayerCount(numPlayers);

        ArrayList<BuildingInterface> eraIDeck =
                drawBuildingsForEra(numPlayers, Era.I);
        ArrayList<BuildingInterface> eraIIDeck =
                drawBuildingsForEra(numPlayers, Era.II);
        ArrayList<BuildingInterface> eraIIIDeck =
                drawBuildingsForEra(numPlayers, Era.III);

        return new BuildingDeck(eraIDeck, eraIIDeck, eraIIIDeck);
    }

    /**
     * Builds the offer track with the tiles available for the given player count.
     *
     * @param numPlayers number of players in the game
     * @return the initialized offer track
     * @throws IllegalArgumentException if the player count is not between two and five
     */
    public OfferTrackInterface buildOfferTrack(int numPlayers) {
        validatePlayerCount(numPlayers);

        List<OfferTileInterface> validTiles = cardRepository.getAllOfferTiles()
                .stream()
                .filter(tile -> tile.getMinPlayers() <= numPlayers)
                .sorted(Comparator.comparingInt(OfferTileInterface::getId))
                .map(OfferTileInterface::copy)
                .toList();

        return new OfferTrack(validTiles);
    }

    /**
     * Builds the turn order tile matching the specified number of players.
     *
     * @param numPlayers number of players in the game
     * @return a copy of the matching turn order tile
     * @throws IllegalArgumentException if the player count is not between two and five
     * @throws IllegalStateException if no compatible tile is available
     */
    public TurnOrderTileInterface buildTurnOrderTile(int numPlayers) {
        validatePlayerCount(numPlayers);

        return cardRepository.getAllTurnOrderTiles()
                .stream()
                .filter(tile -> tile.getSlots().size() == numPlayers)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No turn order tile found for " + numPlayers + " players"
                ))
                .copy();
    }

    /**
     * Filters character cards belonging to the specified era.
     *
     * @param characters character cards to filter
     * @param era target era
     * @return character cards belonging to the target era
     */
    private ArrayList<CharacterInterface> filterCharactersByEra(
            ArrayList<CharacterInterface> characters,
            Era era
    ) {
        return new ArrayList<>(
                characters.stream()
                        .filter(character -> character.getEra() == era)
                        .toList()
        );
    }

    /**
     * Filters event cards belonging to the specified era.
     *
     * @param events event cards to filter
     * @param era target era
     * @return event cards belonging to the target era
     */
    private ArrayList<EventInterface> filterEventsByEra(
            ArrayList<EventInterface> events,
            Era era
    ) {
        return new ArrayList<>(
                events.stream()
                        .filter(event -> event.getEra() == era)
                        .toList()
        );
    }

    /**
     * Merges character and event cards of the same era, then shuffles them.
     *
     * @param characters character cards to merge
     * @param events event cards to merge
     * @return the merged and shuffled cards
     */
    private ArrayList<TribeCardInterface> mergeAndShuffle(
            ArrayList<CharacterInterface> characters,
            ArrayList<EventInterface> events
    ) {
        ArrayList<TribeCardInterface> mergedCards = new ArrayList<>();
        mergedCards.addAll(characters);
        mergedCards.addAll(events);

        Collections.shuffle(mergedCards);

        return mergedCards;
    }

    /**
     * Selects a shuffled set of building cards for a specific era.
     *
     * @param numPlayers number of players in the game
     * @param era era from which cards must be drawn
     * @return the selected building cards
     * @throws IllegalStateException if there are not enough cards for the requested era
     */
    private ArrayList<BuildingInterface> drawBuildingsForEra(
            int numPlayers,
            Era era
    ) {
        int requiredCards = BUILDING_COUNTS[numPlayers - 2][era.ordinal()];

        ArrayList<BuildingInterface> availableBuildings = new ArrayList<>(
                cardRepository.getAllBuildingCards()
                        .stream()
                        .filter(building -> building.getEra() == era)
                        .toList()
        );

        if (availableBuildings.size() < requiredCards) {
            throw new IllegalStateException(
                    "Not enough " + era + " building cards: need "
                            + requiredCards + ", available " + availableBuildings.size()
            );
        }

        Collections.shuffle(availableBuildings);

        return new ArrayList<>(availableBuildings.subList(0, requiredCards));
    }

    /**
     * Validates that the requested player count is supported by the game.
     *
     * @param numPlayers number of players to validate
     * @throws IllegalArgumentException if the player count is not between two and five
     */
    private static void validatePlayerCount(int numPlayers) {
        if (numPlayers < 2 || numPlayers > 5) {
            throw new IllegalArgumentException(
                    "Player count must be between 2 and 5, got: " + numPlayers
            );
        }
    }
}