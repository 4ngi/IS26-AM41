package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import java.util.EnumSet;
import java.util.Set;

public class BuildingContext {
    public enum AddedValue {SHAMAN_IMMUNITY, SHAMAN_DOUBLE_WIN, EXTRA_PICK, SHAMAN_STARS_BONUS}

    private final Set<AddedValue> addedValues = EnumSet.noneOf(AddedValue.class);
    private int susDiscount = 0;

    public void addAddedValue (AddedValue av){
        addedValues.add(av);
    }
    public boolean hasAddedValue(AddedValue av) {
        return addedValues.contains(av);
    }

    public void addSusDiscount(int i){
        susDiscount += i;
    }
    public int getSusDiscount(){
        return susDiscount;
    }

    public void reset() {
        addedValues.clear();
        susDiscount = 0;
    }
}