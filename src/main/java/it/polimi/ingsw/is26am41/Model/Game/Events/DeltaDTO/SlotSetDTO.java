package it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO;

import java.io.Serializable;

public record SlotSetDTO(
        String playerNickname,
        int slotPosition
) implements Serializable {}
