package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;

/**
 * Represents the building cards available for each game era.
 */
public class BuildingDeck implements BuildingDeckInterface {
    private final ArrayList<BuildingInterface> buildingsEraI;
    private final ArrayList<BuildingInterface> buildingsEraII;
    private final ArrayList<BuildingInterface> buildingsEraIII;

    /**
     * Creates a building deck using the cards assigned to each era.
     *
     * @param era1 the building cards for Era I
     * @param era2 the building cards for Era II
     * @param era3 the building cards for Era III
     */
    public BuildingDeck(ArrayList<BuildingInterface> era1, ArrayList<BuildingInterface> era2, ArrayList<BuildingInterface> era3) {
        this.buildingsEraI = new ArrayList<>(era1);
        this.buildingsEraII = new ArrayList<>(era2);
        this.buildingsEraIII = new ArrayList<>(era3);
    }

    /**
     * Returns a copy of the building cards available for the specified era.
     *
     * @param era the era to reveal
     * @return the building cards for the specified era, or an empty list for an unsupported era
     */
    @Override
    public ArrayList<BuildingInterface> revealEra(Era era){
        return switch (era) {
            case I -> new ArrayList<>(buildingsEraI);
            case II -> new ArrayList<>(buildingsEraII);
            case III -> new ArrayList<>(buildingsEraIII);
            default -> new ArrayList<>();
        };
    }

}
