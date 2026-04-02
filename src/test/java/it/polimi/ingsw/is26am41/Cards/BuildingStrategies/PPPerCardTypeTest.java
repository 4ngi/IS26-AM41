package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.CharacterType;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PPPerCardType Tests")
class PPPerCardTypeTest {

    @Test
    @DisplayName("hunter count gives correct PP")
    void hunterCount() {
        PPPerCardType strategy = new PPPerCardType(CharacterType.HUNTER, 4);
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementHunterCount();
        p.getTribe().incrementHunterCount();

        strategy.onEndGame(p);

        assertEquals(8, p.getPP());
    }

    @Test
    @DisplayName("artist count gives correct PP")
    void artistCount() {
        PPPerCardType strategy = new PPPerCardType(CharacterType.ARTIST, 3);
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();

        strategy.onEndGame(p);

        assertEquals(9, p.getPP());
    }

    @Test
    @DisplayName("shaman count gives correct PP")
    void shamanCount() {
        PPPerCardType strategy = new PPPerCardType(CharacterType.SHAMAN, 5);
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementShamanCount();
        p.getTribe().incrementShamanCount();

        strategy.onEndGame(p);

        assertEquals(10, p.getPP());
    }

    @Test
    @DisplayName("gatherer count gives correct PP")
    void gathererCount() {
        PPPerCardType strategy = new PPPerCardType(CharacterType.GATHERER, 2);
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementGathererCount();
        p.getTribe().incrementGathererCount();

        strategy.onEndGame(p);

        assertEquals(4, p.getPP());
    }

    @Test
    @DisplayName("builder count gives correct PP")
    void builderCount() {
        PPPerCardType strategy = new PPPerCardType(CharacterType.BUILDER, 6);
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementBuilderCount();
        p.getTribe().incrementBuilderCount();

        strategy.onEndGame(p);

        assertEquals(12, p.getPP());
    }

    @Test
    @DisplayName("inventor count gives correct PP")
    void inventorCount() {
        PPPerCardType strategy = new PPPerCardType(CharacterType.INVENTOR, 2);
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().addInventorIcon(it.polimi.ingsw.is26am41.Cards.InventorIconType.STARFISH);
        p.getTribe().addInventorIcon(it.polimi.ingsw.is26am41.Cards.InventorIconType.BOWL);
        p.getTribe().addInventorIcon(it.polimi.ingsw.is26am41.Cards.InventorIconType.BOWL);

        strategy.onEndGame(p);

        assertEquals(6, p.getPP());
    }

    @Test
    @DisplayName("zero count gives zero PP")
    void zeroCount() {
        PPPerCardType strategy = new PPPerCardType(CharacterType.HUNTER, 4);
        Player p = new Player("p", Totem.PURPLE);

        strategy.onEndGame(p);

        assertEquals(0, p.getPP());
    }
}