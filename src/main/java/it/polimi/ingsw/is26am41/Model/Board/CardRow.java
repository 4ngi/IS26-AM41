package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;

import java.util.ArrayList;
import java.util.List;

public class CardRow implements CardRowInterface {
    private ArrayList<CharacterInterface> characterRow;
    private ArrayList<EventInterface> eventRow;
    private ArrayList<EventInterface> sustenanceRow;
    private ArrayList<BuildingInterface> buildingRow;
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
    public ArrayList<EventInterface> getEventRow(){
        return new ArrayList<>(eventRow);
    }

    @Override
    public ArrayList<EventInterface> getSustenanceRow(){
        return new ArrayList<>(sustenanceRow);
    }

    @Override
    public ArrayList<CharacterInterface> getCharacterRow() {
        return new ArrayList<>(characterRow);
    }

    @Override
    public ArrayList<BuildingInterface> getBuildingRow() {
        return new ArrayList<>(buildingRow);
    }

    @Override
    public Pickable getCardById(int cardId) {
        for (CharacterInterface character : characterRow) {
            if (character.getId() == cardId)
                return character;
        }
        for (BuildingInterface building : buildingRow) {
            if (building.getId() == cardId)
                return building;
        }
        throw new RuntimeException("Card not found");
    }

    @Override
    public List<Integer> getCharacterCards() {
        List<Integer> ids = new ArrayList<>();

        for (CharacterInterface character : characterRow) {
            ids.add(character.getId());
        }

        return ids;
    }

    @Override
    public List<Integer> getBuildingCardIds() {
        List<Integer> ids = new ArrayList<>();

        for (BuildingInterface building : buildingRow) {
            ids.add(building.getId());
        }

        return ids;
    }

    @Override
    public List<Integer> getEventCardIds() {
        List<Integer> ids = new ArrayList<>();

        for (EventInterface event : eventRow) {
            ids.add(event.getId());
        }

        return ids;
    }

    @Override
    public List<Integer> getSustenanceCardIds() {
        List<Integer> ids = new ArrayList<>();

        for (EventInterface event : sustenanceRow) {
            ids.add(event.getId());
        }

        return ids;
    }

    @Override
    public boolean isUpperRow(){
        return upperRow;
    }

    //tribe cards
    @Override
    public void addCharacterCard(CharacterInterface characterInterface){characterRow.add(characterInterface);}
    @Override
    public void addEventCard(EventInterface e){
        eventRow.add(e);
    }
    @Override
    public void addSustenanceCard(EventInterface s) {sustenanceRow.add(s); }

    //pickables
    @Override
    public void removeCharacterCard(CharacterInterface characterInterface){
        characterRow.remove(characterInterface);
    }
    @Override
    public void removeBuildingCard(BuildingInterface buildingInterface){
        buildingRow.remove(buildingInterface);
    }

    // va chiamata così: upperRow.shiftUpToLowRow(CardRow lowerRow)
    @Override
    public void shiftRow(CardRowInterface lowerRow) {
        if (!this.upperRow || lowerRow.isUpperRow()) {
            throw new IllegalArgumentException("shiftRow must be called on upperRow with a lowerRow as argument");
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
            throw new IllegalStateException("clearLowerRowTribeCards called on upperRow");
        }
        characterRow.clear();
        eventRow.clear();
        sustenanceRow.clear();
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
            throw new IllegalArgumentException("shiftBuildings must be called on upperRow with a lowerRow as argument");
        }
        lowerRow.addBuildings(this.buildingRow);
        this.buildingRow.clear();
    }

    @Override
    public void refillBuildings(ArrayList<BuildingInterface> buildingsEra){
        if (!upperRow) {
            throw new IllegalStateException("refillBuildings called on lowerRow");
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
    public void clearSustenances() {
        sustenanceRow.clear();
    }

    @Override
    public void clearEvents() {
        eventRow.clear();
    }

    @Override
    public void addCharacters(ArrayList<CharacterInterface> characterRow) {
        this.characterRow.addAll(characterRow);
    }

    @Override
    public void addEvents(ArrayList<EventInterface> eventRow) {
        for (EventInterface event : eventRow) {
            event.addToRow(this);
        }
    }

    @Override
    public void addBuildings(ArrayList<BuildingInterface> buildingRow) {
        this.buildingRow.addAll(buildingRow);
    }

    @Override
    public boolean containsCard(int cardId) {
        for (CharacterInterface character : characterRow) {
            if (character.getId() == cardId) return true;
        }
        for (BuildingInterface building : buildingRow) {
            if (building.getId() == cardId) return true;
        }
        return false;
    }
}
