package it.polimi.ingsw.is26am41.Game;

import it.polimi.ingsw.is26am41.Util.CardRepository;
import it.polimi.ingsw.is26am41.Util.FakeBoardFactory;

public class TestGame {

    void Func() {
        Game game = new Game(
                3,
                "",
                new FakeBoardFactory(),
                new CardRepository()
        );
    }
}
