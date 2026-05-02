package it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO;

import java.io.Serializable;

public record SlotSetDTO(
        String playerNickname,
        int slotPosition,
        int foodAfter,   // food del giocatore dopo aver applicato il bonus/malus
        int ppAfter,
        int foodDelta,
        int ppDelta
) implements Serializable {}
