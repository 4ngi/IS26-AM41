package it.polimi.ingsw.is26am41.Cards.Decks;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Enums.Era;

import java.util.ArrayList;

public class BuildingDeck implements BuildingDeckInterface {
    private final ArrayList<BuildingCardInterface> buildingsEraI;
    private final ArrayList<BuildingCardInterface> buildingsEraII;
    private final ArrayList<BuildingCardInterface> buildingsEraIII;

    //constructor
    public BuildingDeck(ArrayList<BuildingCardInterface> era1, ArrayList<BuildingCardInterface> era2, ArrayList<BuildingCardInterface> era3) {
        this.buildingsEraI = new ArrayList<>(era1);
        this.buildingsEraII = new ArrayList<>(era2);
        this.buildingsEraIII = new ArrayList<>(era3);
    }

    @Override
    public ArrayList<BuildingCardInterface> revealEra(Era era){
        return switch (era) {
            case FIRST -> new ArrayList<>(buildingsEraI);
            case SECOND -> new ArrayList<>(buildingsEraII);
            case THIRD -> new ArrayList<>(buildingsEraIII);
        };
    }

}
