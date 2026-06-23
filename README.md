# Mesos – Team IS26-AM41

Software implementation of **Mesos**, developed for the *Software Engineering* final project at Politecnico di Milano.

The application is a distributed client-server implementation of the board game, supporting complete game rules as well as advanced features.

## Implemented Requirements

| Area | Implementation |
|---|---|
| Game rules | Complete Mesos rules, excluding the expert variant |
| Supported players | From 2 to 5 players |
| Architecture | Distributed Model-View-Controller architecture |
| User interfaces | JavaFX GUI and JLine-based CLI |
| Network technologies | Java RMI and TCP sockets |
| Testing | JUnit 5 and Mockito unit tests |
| Documentation | Javadoc, UML diagrams, and communication protocol documentation |

## Advanced Features

### Multiple Games

A single server instance manages multiple independent game lobbies simultaneously.

The server owns a single Controller, which maintains the collection of active Game instances. Each game is assigned a unique game ID and keeps its own state, players, connected views, and lifecycle independently from the other lobbies.

When a client connects, it can retrieve the available games and select the game ID of the lobby it wants to join. Alternatively, it can create a new game by specifying the expected number of players. The controller routes each subsequent player action to the corresponding game through its game ID.

A game starts automatically when its selected number of players has joined the lobby.
### Database Leaderboard

Completed game results are stored in an online PostgreSQL database.

For each player who completes a game, the application stores:

* nickname;
* final score;
* game date;
* number of players in the match.

Leaderboards are maintained separately for each number of players, since scores obtained in games with different player counts are not directly comparable.

To reduce database access during normal operation, the server loads leaderboard data into an in-memory cache at startup. When a game ends, the server persists the new results to PostgreSQL and refreshes the cache for the corresponding game size.

When a client requests a leaderboard, the server returns the cached entries directly rather than performing a new database query. This keeps leaderboard retrieval independent from database latency during gameplay.
### Dual Communication Technology

The application supports both Java RMI and TCP socket communication.

The network layer is abstracted through common interfaces, allowing the same game logic and controller flow to be used independently of the selected communication technology. At startup, each client can choose whether to connect through RMI or sockets.

### Dual User Interface

Clients can be started with either:

- a JavaFX Graphical User Interface;
- a JLine-based Command Line Interface.

The selected interface does not affect game rules or network behaviour.

## Credits

Mesos is a board game designed by Yaniv Kahana and Simone Luciani, published by Cranio Creations.

This software implementation was developed exclusively for academic purposes, by a talented group of engineering students!
