package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;

public class BuildingDeck implements BuildingDeckInterface {
    private final ArrayList<BuildingInterface> buildingsEraI;
    private final ArrayList<BuildingInterface> buildingsEraII;
    private final ArrayList<BuildingInterface> buildingsEraIII;

    //constructor
    public BuildingDeck(ArrayList<BuildingInterface> era1, ArrayList<BuildingInterface> era2, ArrayList<BuildingInterface> era3) {
        this.buildingsEraI = new ArrayList<>(era1);
        this.buildingsEraII = new ArrayList<>(era2);
        this.buildingsEraIII = new ArrayList<>(era3);
    }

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
