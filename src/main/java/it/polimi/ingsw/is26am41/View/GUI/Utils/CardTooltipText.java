package it.polimi.ingsw.is26am41.View.GUI.Utils;

public final class CardTooltipText {

    /**
     * Prevents instantiation of this utility class.
     */
    private CardTooltipText() {}

    public record TooltipText(String title, String description) {}

    /**
     * Returns the title and description associated with a card identifier.
     *
     * @param id identifier of the card
     * @return tooltip text associated with the specified card identifier
     */
    public static TooltipText get(int id) {
        return switch (id) {

            // HUNTERS
            case 0, 17, 18, 30, 31, 53, 58, 59 -> hunter(false);
            case 1, 2, 29, 46, 50, 57, 80 -> hunter(true);

            // SHAMANS
            case 3, 21, 54 -> shaman(1);
            case 4, 26, 32, 33, 55, 60, 74, 77 -> shaman(2);
            case 61, 62 -> shaman(3);

            // BUILDERS
            case 7 -> builder(1, 3);
            case 8 -> builder(1, 2);
            case 9 -> builder(2, 0);
            case 28 -> builder(2, 1);
            case 35 -> builder(1, 4);
            case 36 -> builder(2, 1);
            case 37 -> builder(2, 3);
            case 48 -> builder(1, 2);
            case 64 -> builder(1, 5);
            case 65 -> builder(2, 2);
            case 66 -> builder(2, 3);
            case 82 -> builder(1, 4);

            // INVENTORS
            case 13, 75 -> inventor(0);
            case 14, 76 -> inventor(1);
            case 52, 70 -> inventor(2);
            case 71, 78 -> inventor(3);
            case 23, 41 -> inventor(4);
            case 24, 42 -> inventor(5);
            case 43, 72 -> inventor(6);
            case 25, 44 -> inventor(7);
            case 15, 45 -> inventor(8);
            case 16, 73 -> inventor(9);

            // ARTISTS
            case 10, 11, 12, 20, 22, 38, 39, 40, 49, 67, 68, 69, 83 -> artist();

            // GATHERERS
            case 5, 6, 19, 27, 34, 47, 51, 56, 63, 79, 81 -> gatherer();

            // EVENTS
            case 84 -> hunt(1);
            case 88 -> hunt(2);
            case 92 -> hunt(3);

            case 85 -> shamanicRitual(5, -3, false);
            case 90 -> shamanicRitual(10, -5, false);
            case 94 -> shamanicRitual(15, -7, true);

            case 86 -> cavePainting(1, 1, -2);
            case 89 -> cavePainting(2, 2, -2);
            case 93 -> cavePainting(3, 3, -2);

            case 87 -> sustenance(-1, false);
            case 91 -> sustenance(-2, false);
            case 95 -> sustenance(-3, true);

            // BUILDINGS
            case 96 -> building(4, 3,
                    "From now on, gain 5 food whenever you complete a set of 6 different character types.");

            case 97 -> building(4, 4,
                    "During Sustenance, reduce the total food cost by 1 for each Gatherer in your tribe.");

            case 98 -> building(5, 2,
                    "During Shamanic Ritual, you do not lose Prestige Points if you have the fewest shaman stars.");

            case 99 -> building(3, 3,
                    "When returning your Totem to a turn order slot with a food bonus, gain 1 additional food.");

            case 100 -> building(3, 4,
                    "From now on, gain 3 food whenever you obtain a pair of Inventors with the same invention icon.");

            case 101 -> building(5, 3,
                    "During Sustenance, reduce the total food cost by 1 for each Artist in your tribe.");

            case 102 -> building(7, 0,
                    "During Shamanic Ritual, if you have the most shaman stars, gain double the listed Prestige Points.");

            case 103 -> building(7, 2,
                    "During Hunt, for each Hunter in your tribe, gain 1 additional food and 1 additional Prestige Point.");

            case 104 -> building(6, 4,
                    "At game end, double the Prestige Points printed on your Builder cards.");

            case 105 -> building(5, 6,
                    "During Cave Painting, gain 1 food for each Artist in your tribe.");

            case 106 -> building(5, 6,
                    "At game end, gain 6 Prestige Points for each set of 6 different character types.");

            case 107 -> building(7, 4,
                    "During Sustenance, reduce the total food cost by 1 for each Inventor in your tribe.");

            case 108 -> building(6, 4,
                    "During Shamanic Ritual, your tribe counts as having 3 additional shaman stars.");

            case 109 -> targetedPrestige(7, 4, 4, "Artist");
            case 110 -> targetedPrestige(6, 6, 2, "Inventor");
            case 111 -> targetedPrestige(7, 6, 4, "Gatherer");
            case 112 -> targetedPrestige(7, 4, 4, "Shaman");
            case 113 -> targetedPrestige(8, 8, 3, "Hunter");
            case 114 -> targetedPrestige(6, 3, 4, "Builder");

            case 115 -> building(9, 3,
                    "After all Totems return to the turn order tile and before end-of-round effects, you may take 1 card from the upper row. Pay its cost if it is a Building.");

            case 116 -> building(10, 25,
                    "At game end, gain 25 Prestige Points.");

            default -> new TooltipText(
                    "Card",
                    "Description not available."
            );
        };
    }

    /**
     * Builds tooltip text for a Hunter card.
     *
     * @param hasFoodIcon whether the Hunter provides immediate food
     * @return tooltip text for the Hunter card
     */
    private static TooltipText hunter(boolean hasFoodIcon) {
        return new TooltipText(
                "Hunter",
                (hasFoodIcon
                        ? "When added, gain 1 food for each Hunter in your tribe.\n"
                        : "When added, it gives no immediate food.\n") +
                        "During Hunt events, each Hunter gives food and Prestige Points."
        );
    }

    /**
     * Builds tooltip text for a Shaman card.
     *
     * @param stars number of shaman stars provided by the card
     * @return tooltip text for the Shaman card
     */
    private static TooltipText shaman(int stars) {
        return new TooltipText(
                "Shaman",
                "Provides " + stars + " shaman star" + (stars == 1 ? "" : "s") + ".\n" +
                        "During Shamanic Ritual, the player with the most stars gains PP; the player with the fewest loses PP."
        );
    }

    /**
     * Builds tooltip text for a Builder card.
     *
     * @param discount building-cost reduction provided by the card
     * @param endGamePP prestige points awarded at game end
     * @return tooltip text for the Builder card
     */
    private static TooltipText builder(int discount, int endGamePP) {
        return new TooltipText(
                "Builder",
                "Reduces the food cost of each Building by " + discount + ".\n" +
                        "Building cost cannot go below zero.\n" +
                        "At game end, gives " + endGamePP + " PP."
        );
    }

    /**
     * Builds tooltip text for an Inventor card.
     *
     * @param iconType invention icon type shown on the card
     * @return tooltip text for the Inventor card
     */
    private static TooltipText inventor(int iconType) {
        return new TooltipText(
                "Inventor",
                "Invention icon type: " + iconType + ".\n" +
                        "At game end, Inventors score: number of Inventors × number of different invention icons."
        );
    }

    /**
     * Builds tooltip text for an Artist card.
     *
     * @return tooltip text for the Artist card
     */
    private static TooltipText artist() {
        return new TooltipText(
                "Artist",
                "Used during Cave Painting events.\n" +
                        "At game end, gain 10 PP for every 2 Artists in your tribe."
        );
    }

    /**
     * Builds tooltip text for a Gatherer card.
     *
     * @return tooltip text for the Gatherer card
     */
    private static TooltipText gatherer() {
        return new TooltipText(
                "Gatherer",
                "During Sustenance, each Gatherer reduces the total food cost by 3.\n" +
                        "Gatherers do not give food directly."
        );
    }

    /**
     * Builds tooltip text for a Hunt event.
     *
     * @param ppPerHunter prestige points awarded for each Hunter
     * @return tooltip text for the Hunt event
     */
    private static TooltipText hunt(int ppPerHunter) {
        return new TooltipText(
                "Hunt",
                "Each player gains 1 food and " + ppPerHunter + " PP for each Hunter in their tribe."
        );
    }

    /**
     * Builds tooltip text for a Shamanic Ritual event.
     *
     * @param ppWinner prestige points awarded to players with the most stars
     * @param ppLoser prestige points applied to players with the fewest stars
     * @param finalEvent whether the event is the final ritual
     * @return tooltip text for the Shamanic Ritual event
     */
    private static TooltipText shamanicRitual(int ppWinner, int ppLoser, boolean finalEvent) {
        return new TooltipText(
                finalEvent ? "Final Shamanic Ritual" : "Shamanic Ritual",
                "Most shaman stars: +" + ppWinner + " PP.\n" +
                        "Fewest shaman stars: " + ppLoser + " PP.\n" +
                        "Ties are resolved for all tied players."
        );
    }

    /**
     * Builds tooltip text for a Cave Painting event.
     *
     * @param minArtists minimum number of Artists required to score
     * @param ppPerArtist prestige points awarded for each Artist
     * @param penalty prestige-point penalty applied when the requirement is not met
     * @return tooltip text for the Cave Painting event
     */
    private static TooltipText cavePainting(int minArtists, int ppPerArtist, int penalty) {
        return new TooltipText(
                "Cave Painting",
                "If you have at least " + minArtists + " Artist" + (minArtists == 1 ? "" : "s") +
                        ", gain " + ppPerArtist + " PP for each Artist.\n" +
                        "Otherwise, lose " + Math.abs(penalty) + " PP."
        );
    }

    /**
     * Builds tooltip text for a Sustenance event.
     *
     * @param penaltyPerUnfed prestige-point penalty applied for each unfed Character
     * @param finalEvent whether the event is the final sustenance phase
     * @return tooltip text for the Sustenance event
     */
    private static TooltipText sustenance(int penaltyPerUnfed, boolean finalEvent) {
        return new TooltipText(
                finalEvent ? "Final Sustenance" : "Sustenance",
                "Pay 1 food for each Character in your tribe.\n" +
                        "Each Gatherer reduces the total cost by 3.\n" +
                        "Lose " + Math.abs(penaltyPerUnfed) + " PP for each unfed Character."
        );
    }

    /**
     * Builds tooltip text for a Building card.
     *
     * @param cost food cost required to obtain the building
     * @param pp printed prestige points awarded at game end
     * @param effect description of the building effect
     * @return tooltip text for the Building card
     */
    private static TooltipText building(int cost, int pp, String effect) {
        return new TooltipText(
                "Building",
                "Food cost: " + cost + ".\n" +
                        "Printed end-game PP: " + pp + ".\n" +
                        effect
        );
    }

    /**
     * Builds tooltip text for a Building that grants prestige points for a target character type.
     *
     * @param cost food cost required to obtain the building
     * @param pp printed prestige points awarded at game end
     * @param bonusPP additional prestige points awarded for each target character
     * @param target character type used to calculate the additional prestige points
     * @return tooltip text for the targeted-prestige Building card
     */
    private static TooltipText targetedPrestige(int cost, int pp, int bonusPP, String target) {
        return building(
                cost,
                pp,
                "At game end, gain " + bonusPP + " PP for each " + target + " in your tribe."
        );
    }
}