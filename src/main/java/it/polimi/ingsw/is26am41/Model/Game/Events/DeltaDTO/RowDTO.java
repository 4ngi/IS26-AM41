package it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO;

import java.io.Serializable;
import java.util.List;

public record RowDTO(
        List<Integer> characterIds,
        List<Integer> eventIds,
        List<Integer> sustenanceIds,
        List<Integer> buildingIds
) implements Serializable {}
