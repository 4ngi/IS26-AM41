package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Cards.BuildingCard;
import it.polimi.ingsw.is26am41.Cards.CharacterCard;
import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Cards.TribeCard;

import javax.smartcardio.Card;
import java.util.ArrayList;

public class CardRow {
    private ArrayList<CharacterCard> characterRow;
    private ArrayList<EventCard> eventRow;
    private ArrayList<BuildingCard> buildingRow;
    private boolean upperRow;

    //constructor
    public CardRow(boolean upperRow) {
        this.upperRow = upperRow;
        this.characterRow = new ArrayList<>();
        this.eventRow = new ArrayList<>();
        this.buildingRow = new ArrayList<>();
    }

    public ArrayList<EventCard> getEventRow(){
        return eventRow;
    }
    public boolean isUpperRow(){
        return upperRow;
    }

    //tribe cards
    public void addCharacterCard(CharacterCard characterCard){characterRow.add(characterCard);}
    public void addEventCard(EventCard eventCard){
        eventRow.add(eventCard);
    }

    //pickables
    public void removeCharacterCard(CharacterCard characterCard){
        characterRow.remove(characterCard);
    }
    public void removeBuildingCard(BuildingCard buildingCard){
        buildingRow.remove(buildingCard);
    }

    // va chiamata così: upperRow.shiftUpToLowRow(CardRow lowerRow)
    public void shiftRows(CardRow lowerRow) {
        if (!this.upperRow || lowerRow.upperRow) {
            throw new IllegalStateException("Invalid row shift");
        }
        lowerRow.characterRow.addAll(this.characterRow);
        lowerRow.eventRow.addAll(this.eventRow);

        this.characterRow.clear();
        this.eventRow.clear();
    }

    public void clearLowerRow(){
        if (upperRow) {
            throw new IllegalStateException("Cannot clear upper row as lower row");
        }
        characterRow.clear();
        eventRow.clear();
    }

    public void refill(ArrayList<TribeCard> drawnCards){
        for (TribeCard card : drawnCards) {
            card.addToRow(this);
        }
    }

    // va chiamata cosi:  upperRow.shiftBuildings(CardRow lowerRow)
    public void shiftBuildings(CardRow lowerRow){
        if (!this.upperRow || lowerRow.upperRow) {
            throw new IllegalStateException("Buildings can only be shifted from upper row to lower row");
        }
        lowerRow.buildingRow.addAll(this.buildingRow);
        this.buildingRow.clear();
    }

    public void refillBuildings(ArrayList<BuildingCard> buildingsEra){
        if (!upperRow) {
            throw new IllegalStateException("Cannot reveal buildings in lower row");
        }
        buildingRow.addAll(buildingsEra);
    }

    public boolean isEmpty() {
        return true;
    }

    public void discardBuildings() {
        //rimouve tutti i building
    }
}
