package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.Events.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;

import java.util.ArrayList;

public class CardRow implements CardRowInterface {
    private ArrayList<CharacterCardInterface> characterRow;
    private ArrayList<EventCardInterface> eventRow;
    private ArrayList<EventCardInterface> sustenanceRow;
    private ArrayList<BuildingCardInterface> buildingRow;
    private boolean upperRow;

    //constructor
    public CardRow(boolean upperRow) {
        this.upperRow = upperRow;
        this.characterRow = new ArrayList<>();
        this.eventRow = new ArrayList<>();
        this.sustenanceRow = new ArrayList<>();
        this.buildingRow = new ArrayList<>();
    }

    @Override
    public int getCharacterCount() {
        return characterRow.size();
    }

    @Override
    public ArrayList<EventCardInterface> getEventRow(){
        return new ArrayList<>(eventRow);
    }

    @Override
    public ArrayList<EventCardInterface> getSustenanceRow(){
        return new ArrayList<>(sustenanceRow);
    }

    @Override
    public boolean isUpperRow(){
        return upperRow;
    }

    //tribe cards
    @Override
    public void addCharacterCard(CharacterCardInterface characterCardInterface){characterRow.add(characterCardInterface);}
    @Override
    public void addEventCard(EventCardInterface e){
        eventRow.add(e);
    }
    @Override
    public void addSustenanceCard(EventCardInterface s) {sustenanceRow.add(s); }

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
    public void shiftRow(CardRowInterface lowerRow) {
        if (!this.upperRow || lowerRow.isUpperRow()) {
            throw new IllegalStateException("Invalid row shift");
        }
        lowerRow.addCharacters(this.characterRow);
        lowerRow.addEvents(this.eventRow);
        lowerRow.addEvents(this.sustenanceRow);

        this.characterRow.clear();
        this.eventRow.clear();
        this.sustenanceRow.clear();
    }

    @Override
    public void clearLowerRowTribeCards(){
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
    public void shiftBuildings(CardRowInterface lowerRow){
        if (!this.upperRow || lowerRow.isUpperRow()) {
            throw new IllegalStateException("Buildings can only be shifted from upper row to lower row");
        }
        lowerRow.addBuildings(this.buildingRow);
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
    public void clearLowerRowBuildings() {
        buildingRow.clear();
    }

    @Override
    public void addCharacters(ArrayList<CharacterCardInterface> characterRow) {
        this.characterRow.addAll(characterRow);
    }

    @Override
    public void addEvents(ArrayList<EventCardInterface> eventRow) {
        for (EventCardInterface event : eventRow) {
            event.addToRow(this);
        }
    }

    @Override
    public void addBuildings(ArrayList<BuildingCardInterface> buildingRow) {
        this.buildingRow.addAll(buildingRow);
    }
}
