package it.polimi.ingsw.is26am41.Network.SocketMessages;

public enum MessageType {
    TOKEN,
    ERROR,
    CREATE_GAME_REQUEST,
    JOIN_GAME_REQUEST,
    PLACE_TOTEM_REQUEST,
    PICK_CARD_REQUEST,
    SKIP_EXTRA_PICK_REQUEST,
    GET_GAMES_REQUEST,
    REFRESH_GAMES_REQUEST,
    QUIT_GAMES_REQUEST,
    PING,
    PONG,
}
