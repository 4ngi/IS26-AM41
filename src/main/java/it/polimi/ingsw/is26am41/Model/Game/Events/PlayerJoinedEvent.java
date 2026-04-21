package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.VirtualView;

public record PlayerJoinedEvent(
        String nickname,
        Totem totem
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) {
        v.showUpdate(this);
    }
}
