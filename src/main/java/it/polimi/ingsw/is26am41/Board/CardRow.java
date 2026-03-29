package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.*;

import java.util.ArrayList;

public class CardRow implements CardRowInterface {
    private ArrayList<CharacterCardInterface> characterRow;
    private ArrayList<EventCardInterface> eventRow;
    private ArrayList<BuildingCardInterface> buildingRow;
    private boolean upperRow;

    //constructor
    public CardRow(boolean upperRow) {
        this.upperRow = upperRow;
        this.characterRow = new ArrayList<>();
        this.eventRow = new ArrayList<>();
        this.buildingRow = new ArrayList<>();
    }

    @Override
    public ArrayList<EventCardInterface> getEventRow(){
        return new ArrayList<>(eventRow);
    }
    @Override
    public boolean isUpperRow(){
        return upperRow;
    }

    //tribe cards
    @Override
    public void addCharacterCard(CharacterCardInterface characterCardInterface){characterRow.add(characterCardInterface);}
    @Override
    public void addEventCard(EventCardInterface eventCardInterface){
        eventRow.add(eventCardInterface);
    }

    //pickables
    @Override
    public void removeCharacterCard(CharacterCardInterface characterCardInterface){
        characterRow.remove(characterCardInterface);
    }
    @Override
    public void removeBuildingCard(BuildingCardInterface buildingCardInterface){
        buildingRow.remove(buildingCardInterface);
    }

    // va chiamata così: upperRow.shiftUpToLowRow(CardRow lowerRow)
    @Override
    public void shiftRows(CardRow lowerRow) {
        if (!this.upperRow || lowerRow.upperRow) {
            throw new IllegalStateException("Invalid row shift");
        }
        lowerRow.characterRow.addAll(this.characterRow);
        lowerRow.eventRow.addAll(this.eventRow);

        this.characterRow.clear();
        this.eventRow.clear();
    }

    @Override
    public void clearLowerRow(){
        if (upperRow) {
            throw new IllegalStateException("Cannot clear upper row as lower row");
        }
        characterRow.clear();
        eventRow.clear();
    }

    @Override
    public void refill(ArrayList<TribeCardInterface> drawnCards){
        for (TribeCardInterface card : drawnCards) {
            card.addToRow(this);
        }
    }

    // va chiamata cosi:  upperRow.shiftBuildings(CardRow lowerRow)
    @Override
    public void shiftBuildings(CardRow lowerRow){
        if (!this.upperRow || lowerRow.upperRow) {
            throw new IllegalStateException("Buildings can only be shifted from upper row to lower row");
        }
        lowerRow.buildingRow.addAll(this.buildingRow);
        this.buildingRow.clear();
    }

    @Override
    public void refillBuildings(ArrayList<BuildingCardInterface> buildingsEra){
        if (!upperRow) {
            throw new IllegalStateException("Cannot reveal buildings in lower row");
        }
        buildingRow.addAll(buildingsEra);
    }

    @Override
    public boolean isEmpty() {
        return characterRow.isEmpty() && buildingRow.isEmpty();
    }

    @Override
    public void discardBuildings() {
        buildingRow.clear();
    }
}
