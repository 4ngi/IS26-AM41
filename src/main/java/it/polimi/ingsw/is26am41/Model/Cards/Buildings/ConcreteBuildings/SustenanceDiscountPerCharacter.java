package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;


import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**DESCRIPTION:
 * During the Sustenance Event you have one 1 Food discount on the total you should
 * pay for each card Character of the type indicated (Artists/Inventors/Gatherers).
 * */

public class SustenanceDiscountPerCharacter extends Building {

    private final CharacterType character;
    private int prevCount = 0;

    public SustenanceDiscountPerCharacter(Era era, int id, int foodCost, int pointsPP, CharacterType character) {
        super(era, id, foodCost, pointsPP);
        this.character = character;
    }

    @Override
    public void onSustenance(PlayerInterface player) {
        int currCount = player.getTribe().getCountByType(character);
        int toAdd = currCount - prevCount;
        if (toAdd > 0) {
            player.getTribe().addSusDiscount(toAdd);
            prevCount = currCount;
        }
    }
}