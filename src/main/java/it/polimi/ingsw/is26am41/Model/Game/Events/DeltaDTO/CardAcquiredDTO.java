package it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO;

import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;

import java.io.Serializable;

public record CardAcquiredDTO(
        int cardId,
        CharacterType cardType  // il tuo enum esistente
) implements Serializable {}