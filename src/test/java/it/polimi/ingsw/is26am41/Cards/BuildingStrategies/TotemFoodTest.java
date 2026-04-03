package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Board.TurnOrderSlot;
import it.polimi.ingsw.is26am41.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TotemFoodTest {

    @Test
    @DisplayName("Should add 1 food on end round if the slot has ham > 0")
    void increaseHamTotem() {
        Player p = new Player("", Totem.PURPLE);

        TurnOrderSlot slot = new TurnOrderSlot(1, 0);
        slot.setPlayer(p);

        TurnOrderTile tile = new TurnOrderTile(List.of(slot));
        TotemFood strategy = new TotemFood(tile);

        int foodBefore = p.getFood();
        strategy.onEndRound(p);

        assertEquals(foodBefore + 1, p.getFood(), "Food should be +1");
    }

    @Test
    @DisplayName("Should not add 1 food on end round if the slot has ham <= 0")
    void NothingHamTotem() {
        Player p = new Player("", Totem.PURPLE);

        TurnOrderSlot slot = new TurnOrderSlot(0, 0);
        slot.setPlayer(p);

        TurnOrderTile tile = new TurnOrderTile(List.of(slot));
        TotemFood strategy = new TotemFood(tile);

        int foodBefore = p.getFood();
        strategy.onEndRound(p);

        assertEquals(foodBefore, p.getFood(), "Food should not be changed");
    }

    @Test
    @DisplayName(" Throws IllegalStateException if slot==null")
    void NullSlot() {
        Player p = new Player("", Totem.PURPLE);

        TurnOrderTile nullTile = new TurnOrderTile(new ArrayList<>()) {
            @Override
            public TurnOrderSlotInterface getSlotByPlayer(PlayerInterface playerInterface) {
                return null;
            }
        };

        TotemFood strategy = new TotemFood(nullTile);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            strategy.onEndRound(p);
        });

        assertEquals("Player has no slot in turn order tile", ex.getMessage());
    }

    @Test
    @DisplayName("Test addFood from 0")
    void testAddFoodFromZero() {
        Player p = new Player("", Totem.PURPLE);
        p.addFood(1);
        assertEquals(1, p.getFood());

        p.addFood(-5); // Dovrebbe essere 0 per via del Math.max nel tuo Player
        assertEquals(0, p.getFood());
    }
}