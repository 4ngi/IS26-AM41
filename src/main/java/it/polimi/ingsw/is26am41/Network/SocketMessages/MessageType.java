package it.polimi.ingsw.is26am41.Network.SocketMessages;

/**
 * Enumerates all message types exchanged between client and server over the socket connection.
 *
 * <p>Messages are divided into three logical groups:
 * <ul>
 *   <li><b>Infrastructure</b>: {@link #TOKEN}, {@link #PING}, {@link #PONG}, {@link #ERROR}</li>
 *   <li><b>Lobby</b>: {@link #CREATE_GAME_REQUEST}, {@link #JOIN_GAME_REQUEST},
 *       {@link #GET_GAMES_REQUEST}, {@link #REFRESH_GAMES_REQUEST},
 *       {@link #QUIT_GAMES_REQUEST}, {@link #GET_LEADERBOARD_REQUEST}</li>
 *   <li><b>Gameplay</b>: {@link #PLACE_TOTEM_REQUEST}, {@link #PICK_CARD_REQUEST},
 *       {@link #SKIP_EXTRA_PICK_REQUEST}, {@link #SKIP_TURN_REQUEST}</li>
 * </ul>
 */
public enum MessageType {

    // Infrastructure
    TOKEN,
    ERROR,
    PING,
    PONG,

    // Lobby
    CREATE_GAME_REQUEST,
    JOIN_GAME_REQUEST,
    GET_GAMES_REQUEST,
    REFRESH_GAMES_REQUEST,
    GET_LEADERBOARD_REQUEST,
    QUIT_GAMES_REQUEST,

    // Gameplay
    PLACE_TOTEM_REQUEST,
    PICK_CARD_REQUEST,
    SKIP_EXTRA_PICK_REQUEST,
    SKIP_TURN_REQUEST
}