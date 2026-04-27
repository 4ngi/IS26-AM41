package it.polimi.ingsw.is26am41.Network.SocketMessages;

public enum MessageType {
    TOKEN,

    CREATE_GAME_REQUEST,
    JOIN_GAME_REQUEST,
    PLACE_TOTEM_REQUEST,
    PICK_CARD_REQUEST,

    GAME_CREATED,
    UPDATE,
    ERROR
}
