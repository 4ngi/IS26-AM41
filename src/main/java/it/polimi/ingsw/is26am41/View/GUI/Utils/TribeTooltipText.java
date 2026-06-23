package it.polimi.ingsw.is26am41.View.GUI.Utils;

public final class TribeTooltipText {

    /**
     * Prevents instantiation of this utility class.
     */
    private TribeTooltipText() {
    }

    public record TooltipText(String title, String description) {
    }

    /**
     * Returns the title and description associated with a tribe statistic or metric.
     *
     * @param type identifier of the tribe statistic or metric
     * @param value current value of the statistic or metric
     * @return tooltip text associated with the specified tribe information
     */
    public static TooltipText get(String type, int value) {
        return switch (type) {
            case "pp" -> tooltip(
                    "Prestige Points",
                    "Your current score. Prestige Points determine the winner at game end.",
                    value
            );

            case "food" -> tooltip(
                    "Food",
                    "Your available food. Food is used to pay for Buildings and to feed your tribe during Sustenance.",
                    value
            );

            case "characters" -> tooltip(
                    "Characters",
                    "Total number of Character cards in this tribe.",
                    value
            );

            case "hunter" -> tooltip(
                    "Hunters",
                    "Hunters provide food and Prestige Points during Hunt events.",
                    value
            );

            case "gatherer" -> tooltip(
                    "Gatherers",
                    "Gatherers reduce the food required during Sustenance.",
                    value
            );

            case "builder" -> tooltip(
                    "Builders",
                    "Builders reduce the food cost of Buildings and may provide end-game Prestige Points.",
                    value
            );

            case "shaman" -> tooltip(
                    "Shamans",
                    "Shamans provide shaman stars used during Shamanic Ritual events.",
                    value
            );

            case "artist" -> tooltip(
                    "Artists",
                    "Artists are used during Cave Painting events and may provide end-game Prestige Points.",
                    value
            );

            case "inventor" -> tooltip(
                    "Inventors",
                    "Inventors score at game end based on the number of Inventors and different invention symbols.",
                    value
            );

            case "builder-discount" -> tooltip(
                    "Building Discount",
                    "Total discount applied when buying Buildings. Building costs cannot go below zero.",
                    value
            );

            case "shaman-stars" -> tooltip(
                    "Shaman Stars",
                    "Total number of shaman stars in this tribe. They matter during Shamanic Ritual events.",
                    value
            );

            case "inventor-symbols" -> tooltip(
                    "Invention Symbols",
                    "Number of different invention symbols owned by this tribe. Used for Inventor end-game scoring.",
                    value
            );

            default -> tooltip(
                    "Tribe Stat",
                    "No description available for this tribe statistic.",
                    value
            );
        };
    }

    /**
     * Builds tooltip text by appending the current value to a description.
     *
     * @param title tooltip title
     * @param description tooltip description
     * @param value current value to display
     * @return tooltip text containing the title, description, and current value
     */
    private static TooltipText tooltip(String title, String description, int value) {
        return new TooltipText(
                title,
                description + "\nCurrent value: " + value + "."
        );
    }
}