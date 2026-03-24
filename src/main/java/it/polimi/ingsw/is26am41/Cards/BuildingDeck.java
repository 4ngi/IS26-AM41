package it.polimi.ingsw.is26am41.Cards;

import java.util.ArrayList;

public class BuildingDeck {
    private final ArrayList<BuildingCard> buildingsEraI;
    private final ArrayList<BuildingCard> buildingsEraII;
    private final ArrayList<BuildingCard> buildingsEraIII;

    //constructor
    public BuildingDeck(ArrayList<BuildingCard> era1, ArrayList<BuildingCard> era2, ArrayList<BuildingCard> era3) {
        this.buildingsEraI = new ArrayList<>(era1);
        this.buildingsEraII = new ArrayList<>(era2);
        this.buildingsEraIII = new ArrayList<>(era3);
    }

    public ArrayList<BuildingCard> revealEra(Era era){
        return switch (era) {
            case FIRST -> new ArrayList<>(buildingsEraI);
            case SECOND -> new ArrayList<>(buildingsEraII);
            case THIRD -> new ArrayList<>(buildingsEraIII);
        };
    }

}
