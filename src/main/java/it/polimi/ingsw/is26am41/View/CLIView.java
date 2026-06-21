package it.polimi.ingsw.is26am41.View;


import it.polimi.ingsw.is26am41.Model.Enums.BuildingType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Network.Client.CModel.*;
import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.reader.impl.completer.StringsCompleter;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.io.PrintWriter;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.Semaphore;

public class CLIView extends ViewInterface{

    //  Jline3
    private Terminal terminal;
    private LineReader reader;
    private PrintWriter out;

    //  State
    private volatile boolean running = true;
    private String myNickname;
    private Semaphore semaphore = new Semaphore(0);
    private volatile boolean awaitingLeaderboardChoice = false;
    private volatile int finishedGamePlayerCount;

    //  Board Cache
    private ClientCardRow lastUpperRow;
    private ClientCardRow lastLowerRow;
    private List<ClientTurnOrderSlot> lastTurnOrderTile;
    private List<ClientOfferTile> lastOfferTrack;
    private Era lastEra;
    private int lastRound;
    private String lastCurrentPlayer;
    private List<ClientPlayer> lastPlayers;
    private String lastRequiredAction = "";
    private List<GameInfo> availableGames = new ArrayList<>();
    //  Layout Constants
    private static final int COL        = 16;
    private static final int LEFT_WIDTH = 36;


    private volatile boolean inLobby = true;

    public CLIView(ClientActionsInterface client){
        super(client);
        initJLine();
    }

    @Override
    public void run() {

        while (running) {
            try {
                String line = reader.readLine("> ").trim();
                if (!line.isEmpty()) {
                    handleCommand(line);
                }
            } catch (UserInterruptException e) {
                // Ctrl+C: l'utente ha interrotto la riga corrente
                // JLine la cancella e ridisegna il prompt, noi non facciamo nulla
            } catch (EndOfFileException e) {
                // Ctrl+D: l'utente vuole smettere di dare input
                handleQuitGame();
            }
        }
        // cleanup
        try {
            terminal.close();
        } catch (IOException e) {
            // best effort
        }
    }

    private void initJLine() {
        try {
            terminal = TerminalBuilder.builder()
                    .system(true)   // aggancia stdin/stdout reale del processo
                    .build();

            reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .completer(new StringsCompleter(
                            "create_game", "join_game", "place_totem",
                            "pick_card", "show_board", "skip",
                            "leaderboard", "quit", "help", "building_info", "refresh"
                    ))
                    .build();

            out = terminal.writer();

        } catch (IOException e) {
            System.err.println("Errore nella costruzione del terminale: " + e.getMessage());
            System.exit(1);
        }
    }

    private void handleCommand(String command) {
        if (awaitingLeaderboardChoice) {
            handleLeaderboardChoice(command);
            return;
        }
        switch (command) {
            case "help"        -> handleHelp();
            case "create_game" -> handleCreateGame();
            case "join_game"   -> handleJoinGame();
            case "place_totem" -> handlePlaceTotem();
            case "pick_card"   -> handlePickCard();
            case "show_board"  -> handleShowBoard();
            case "skip"        -> handleSkip();
            case "quit"        -> handleQuitGame();
            case "leaderboard" -> handleLeaderboard();
            case "buildings_info" -> handleBuildingsInfo();
            case "refresh" -> handleRefresh();

            default            -> reader.printAbove("Unknown command: " + command);
        }
    }

    //———————————— ACTION HANDLERS —————————————————————————————————————————————————————————————————————————————————————
    private void handleHelp() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nAvailable commands:\n");
        sb.append("──────────────────────────────────────────────\n");
        sb.append(String.format("  %-14s %s%n", "create_game", "Create a new game"));
        sb.append(String.format("  %-14s %s%n", "join_game",   "Join an existing game"));
        sb.append(String.format("  %-14s %s%n", "refresh",        "Refresh list of available games"));
        sb.append(String.format("  %-14s %s%n", "place_totem", "Place your totem on a tile (A-G)"));
        sb.append(String.format("  %-14s %s%n", "pick_card",   "Pick a card from a row"));
        sb.append(String.format("  %-14s %s%n", "show_board",  "Show the current board"));
        sb.append(String.format("  %-14s %s%n", "building_info", "Show detailed buildings info"));
        sb.append(String.format("  %-14s %s%n", "skip",        "Skip your extra pick"));
        sb.append(String.format("  %-14s %s%n", "leaderboard", "View the global leaderboard"));
        sb.append(String.format("  %-14s %s%n", "quit",        "Quit the current game"));
        sb.append(String.format("  %-14s %s%n", "help",        "Show this list of commands"));
        sb.append("──────────────────────────────────────────────\n");
        reader.printAbove(sb.toString());
    }

    private void handleBuildingsInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nBUILDINGS LEGEND\n");
        sb.append("──────────────────────────────────────────────────────────────────────\n");
        for (BuildingType type : BuildingType.values()) {
            sb.append(String.format("  %-18s %s%n",
                    type.getDescription(), type.getLongDescription()));
        }
        sb.append("──────────────────────────────────────────────────────────────────────\n");
        reader.printAbove(sb.toString());
    }

    private void handleLeaderboardChoice(String input) {
        String choice = input.trim().toLowerCase(Locale.ROOT);

        switch (choice) {
            case "y", "yes" -> {
                awaitingLeaderboardChoice = false;

                try {
                    client.getLeaderboard(finishedGamePlayerCount);
                    semaphore.acquire();
                } catch (RemoteException | InterruptedException e) {
                    reader.printAbove("Message: " + e.getMessage());
                }

                //reader.printAbove("Feel free to create or join another game!");
            }

            case "n", "no" -> {
                awaitingLeaderboardChoice = false;
                reader.printAbove("Feel free to create or join another game!");
            }

            default -> reader.printAbove(
                    "Invalid input. Do you want to view the leaderboard? (y/n)"
            );
        }
    }

    private void handleCreateGame() {
        int numPlayers = askNumPlayers();
        myNickname = askNickname();
        Totem totem = askTotem(Arrays.asList(Totem.values()));

        try {
            client.createGame(numPlayers, myNickname, totem);
            semaphore.acquire();
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message: " + e.getMessage());
        }
    }
    private void handleJoinGame() {
        int gameId = askGameId();

        try {
            client.refreshGames();
            semaphore.acquire();
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message: " + e.getMessage());
            return;
        }

        Optional<GameInfo> selectedGame = findAvailableGame(gameId);
        if (selectedGame.isEmpty()) return;

        myNickname = askNickname();
        Totem totem = askTotem(selectedGame.get().availableTotems());

        try {
            client.joinGame(gameId, myNickname, totem);
            semaphore.acquire();
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message: " + e.getMessage());
        }
    }
    private void handleRefresh() {
        if (!inLobby) {
            reader.printAbove("The refresh command is only available before joining a game.");
            return;
        }
        try {
            client.refreshGames();
            semaphore.acquire();
            printAvailableGames(false);   // ristampa la lista aggiornata
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message: " + e.getMessage());
        }
    }

    private void printAvailableGames(boolean withHelpHint) {
        StringBuilder sb = new StringBuilder();
        if (availableGames == null || availableGames.isEmpty()) {
            sb.append("No games available yet. Start the first one!");
        } else {
            availableGames.sort(Comparator.comparingInt(GameInfo::gameId));
            sb.append("Available games:\n");
            sb.append("Game ID | Players\n");
            sb.append("-----------------\n");
            for (GameInfo game : availableGames) {
                sb.append(String.format("%-7d | %d/%d%n",
                        game.gameId(), game.currentPlayers(), game.finalPlayers()));
            }
        }
        if (withHelpHint) {
            sb.append("\nWrite help to see commands:");
        }
        reader.printAbove(sb.toString());
    }
    private void handlePlaceTotem() {
        do {
            String input = reader.readLine("Enter tile ID: ").trim();
            if (input.isEmpty()) {
                reader.printAbove("Invalid input.");
                continue;
            }
            char tileId = Character.toUpperCase(input.charAt(0));
            if (tileId < 'A' || tileId > 'G') {
                reader.printAbove("Invalid tile ID, must be between A and G.");
                continue;
            }
            try {
                client.placeTotem(tileId);
                semaphore.acquire();
                return;
            } catch (RemoteException | InterruptedException e) {
                reader.printAbove("Message: " + e.getMessage());
                return;
            }
        } while (true);
    }
    private void handlePickCard() {
        do {
            String input = reader.readLine("Enter card ID: ").trim();
            try {
                int cardId = Integer.parseInt(input);
                client.pickCard(cardId);
                semaphore.acquire();
                return;
            } catch (NumberFormatException e) {
                reader.printAbove("Invalid card ID, please enter a number.");
            } catch (RemoteException | InterruptedException e) {
                reader.printAbove("Message: " + e.getMessage());
                return;
            }
        } while (true);
    }
    private void handleShowBoard() {
        if (lastUpperRow == null) {
            reader.printAbove("No board available yet.");
            return;
        }
        showBoard(lastUpperRow, lastLowerRow, lastTurnOrderTile,
                lastOfferTrack, lastEra, lastRound,
                lastCurrentPlayer, lastPlayers, Era.INVALID);
    }
    private void handleSkip() {
        try {
            client.skipExtraPick();
            semaphore.acquire();
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message: " + e.getMessage());
        }
    }
    private void handleQuitGame() {
        String confirm = reader.readLine("Are you sure you want to quit the game? (y/n): ").trim().toLowerCase();
        if (!confirm.equals("y")) {
            reader.printAbove("Quit cancelled.");
            return;
        }
        try {
            client.quitGame();
        } catch (RemoteException e) {
            reader.printAbove("Message: " + e.getMessage());
        }
    }
    private void handleLeaderboard() {
        int numPlayers = askNumPlayers();

        try {
            client.getLeaderboard(numPlayers);
            semaphore.acquire();
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message: " + e.getMessage());
        }
    }
    //———————————— HELPERS —————————————————————————————————————————————————————————————————————————————————————————————
    private int askNumPlayers() {
        do {
            String input = reader.readLine("Number of players (2-5): ").trim();
            try {
                int numPlayers = Integer.parseInt(input);
                if (numPlayers >= 2 && numPlayers <= 5) {
                    return numPlayers;
                }
                reader.printAbove("Number of players must be between 2 and 5.");
            } catch (NumberFormatException e) {
                reader.printAbove("Please enter a number.");
            }
        } while (true);
    }
    private String validateNickname(String nickname) {
        if (nickname == null || nickname.isBlank())
            return "Nickname cannot be empty, try again.";
        if (nickname.length() < 3 || nickname.length() > 20)
            return "Nickname must be between 3 and 20 characters.";
        if (!nickname.matches("[a-zA-Z0-9_]+"))
            return "Nickname can only contain letters, numbers and underscores.";
        return null; // valido
    }
    private String askNickname() {
        do {
            String input = reader.readLine("Enter your nickname: ").trim();
            String error = validateNickname(input);
            if (error == null) {
                return input;
            }
            reader.printAbove(error);
        } while (true);
    }
    private Totem askTotem(List<Totem> available) {
        do {
            String input = reader.readLine("Choose your totem " + available + ": ").trim().toUpperCase();
            try {
                Totem totem = Totem.valueOf(input);
                if (available.contains(totem)) {
                    return totem;
                } else {
                    reader.printAbove("Totem already taken, choose a different one.");
                }
            } catch (IllegalArgumentException e) {
                reader.printAbove("Invalid input, try again.");
            }
        } while (true);
    }
    private int askGameId() {
        do {
            String input = reader.readLine("Enter game ID: ").trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                reader.printAbove("Invalid game ID, please enter a number.");
            }
        } while (true);
    }
    private Optional<GameInfo> findAvailableGame(int gameId) {
        Optional<GameInfo> selectedGame = availableGames.stream()
                .filter(g -> g.gameId() == gameId)
                .findFirst();

        if (selectedGame.isEmpty()) {
            reader.printAbove("Game not found.");
            return Optional.empty();
        }
        if (selectedGame.get().currentPlayers() >= selectedGame.get().finalPlayers()) {
            reader.printAbove("Game is full.");
            return Optional.empty();
        }
        return selectedGame;
    }


    //———————————— MODEL OBSERVERS —————————————————————————————————————————————————————————————————————————————————————

    @Override
    public void onError(GameException e) {
        reader.printAbove(e.getMessage());
        semaphore.release();
    }

    @Override
    public void showDelta(GameCreatedEvent e) {
        reader.printAbove("Game created! ID: " + e.gameId());
        reader.printAbove("Waiting for " + (e.numPlayers() - 1) + " players to join!");
        semaphore.release();
    }

    @Override
    public void showDelta(PlayerJoinedEvent e) {
        reader.printAbove("Player " + e.nickname() + " joined the game.");
        if(e.missingPlayers() > 0)
            reader.printAbove("Waiting for " + e.missingPlayers() + " players to join!");
        semaphore.release();
    }

    @Override
    public void showDelta(GameStartedEvent e) {
        inLobby = false;
        reader.printAbove("Game started!");
    }

    @Override
    public void showDelta(TotemPlacedEvent e) {
        reader.printAbove(e.playerNickname() + " placed the totem on the "
                + e.occupiedTile().tileLetter() + " tile.");
        semaphore.release();
    }

    @Override
    public void showDelta(CardPickedEvent e) {
        reader.printAbove(e.playerNickname() + " picked card " + e.cardsAcquired().cardId()
                + " from " + (e.fromUpperRow() ? "upper" : "lower") + " row.");
        semaphore.release();
    }

    @Override
    public void showDelta(FoodBonusPickedEvent e) {
        reader.printAbove(e.playerNickname() + " gets 3 food bonus.");
    }

    @Override
    public void showDelta(SkippedExtraPickEvent e) {
        reader.printAbove("Player " + e.nickname() + " skipped their extra pick.");
        semaphore.release();
    }

    @Override
    public void showDelta(TurnChangedEvent e) {
        this.lastRequiredAction = e.requiredAction();
        if (e.isFirst()) {
            reader.printAbove("It's time to play!");
        } else {
            reader.printAbove("**** Turn Changed! ****");
        }
        reader.printAbove("Current player is now " + e.nextPlayerNickname());
        reader.printAbove("Required action: " + e.requiredAction());
        if (e.nextPlayerNickname().equals(myNickname)) {
            reader.printAbove("It's your turn! Enter a command:");
        } else {
            reader.printAbove("Waiting for " + e.nextPlayerNickname() + "'s move...");
        }
    }

    @Override
    public void showDelta(GameEndedEvent e) {
        reader.printAbove("Game ended!");
        reader.printAbove("FINAL SCORES:");

        e.scores().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(
                                entry -> e.food().getOrDefault(entry.getKey(), 0),
                                Comparator.reverseOrder()
                        ))
                .forEach(entry -> {
                    String nickname = entry.getKey();
                    reader.printAbove(
                            nickname + " -> prestige points: " + entry.getValue()
                                    + ", food amount: "
                                    + e.food().getOrDefault(nickname, 0)
                    );
                });

        Integer myPosition = e.leaderboardPositions().get(myNickname);

        if (e.winners().size() == 1) {
            reader.printAbove(
                    "WINNER: player \"" + e.winners().getFirst() + "\""
            );
        } else {
            reader.printAbove(
                    "WINNERS: " + String.join(", ", e.winners())
            );
        }
        if (myPosition != null) {
            reader.printAbove(
                    "Your global rank: #" + myPosition
            );
        } else {
            reader.printAbove(
                    "Your leaderboard position is currently unavailable."
            );
        }

        finishedGamePlayerCount = e.scores().size();
        awaitingLeaderboardChoice = true;

        reader.printAbove(
                "Do you want to view the " + finishedGamePlayerCount
                        + "-player leaderboard? (y/n)"
        );
        inLobby = true;
    }

    @Override
    public void showDelta(EndOfTurnEvent e) {
        reader.printAbove("Player " + e.slot().playerNickname() + " moved from the "
                + e.tile().tileId() + " tile to turn order slot number " + e.slot().slotPosition());

        int fd = e.slot().foodDelta();
        int pd = e.slot().ppDelta();

        if (fd > 0) reader.printAbove("Food gained: +" + fd);
        else if (fd < 0) reader.printAbove("Food lost: " + fd);
        if (pd > 0) reader.printAbove("PP gained: +" + pd);
        else if (pd < 0) reader.printAbove("PP lost: " + pd);
    }

    @Override
    public void showDelta(RowsUpdatedEvent e) {
        reader.printAbove("Rows refreshed.");
        semaphore.release();
    }

    @Override
    public void showDelta(HuntResolvedEvent e) {
        reader.printAbove("=== Hunt Event occurring ===");
        boolean anyChange = e.foodGains().values().stream().anyMatch(v -> v != 0)
                || e.ppGains().values().stream().anyMatch(v -> v != 0);
        if (!anyChange) {
            reader.printAbove("No additions.");
            return;
        }
        e.foodGains().forEach((n, f) -> { if (f != 0) reader.printAbove(n + ": food +" + f); });
        e.ppGains().forEach((n, pp) -> { if (pp != 0) reader.printAbove(n + ": pp +" + pp); });
    }

    @Override
    public void showDelta(SustenanceResolvedEvent e) {
        reader.printAbove("=== Sustenance Event occurring ===");
        reader.printAbove("Food lost:");
        e.foodLosses().forEach((n, f) -> { if (f != 0) reader.printAbove(n + ": food " + f); });
        boolean anyPP = e.ppLosses().values().stream().anyMatch(v -> v != 0);
        if (!anyPP) {
            reader.printAbove("No prestige points lost.");
        } else {
            e.ppLosses().forEach((n, pp) -> { if (pp != 0) reader.printAbove(n + ": pp " + pp); });
        }
    }

    @Override
    public void showDelta(ShamanicRitualResolvedEvent e) {
        reader.printAbove("=== Shamanic Ritual Event occurring ===");
        if (!e.winners().isEmpty()) {
            reader.printAbove("Winners:");
            e.winners().forEach((n, pp) -> reader.printAbove(n + " pp +" + pp));
        }
        if (!e.losers().isEmpty()) {
            reader.printAbove("Losers:");
            e.losers().forEach((n, pp) -> reader.printAbove(n + " pp " + pp));
        }
    }

    @Override
    public void showDelta(CavePaintingResolvedEvent e) {
        reader.printAbove("=== Cave Painting Event occurring ===");
        e.ppChanges().forEach((n, pp) -> {
            if (pp != 0) reader.printAbove(n + ": pp " + (pp > 0 ? "+" : "") + pp);
        });
    }

    @Override
    public void showEntry(ArrayList<GameInfo> games, boolean silent) {
        this.availableGames = games != null ? games : new ArrayList<>();
        if (!silent) {
            printAvailableGames(true);   // con la riga "Write help..."
        } else {
            semaphore.release();
        }
    }

    @Override
    public void showDelta(PlayerQuitEvent e) {
        reader.printAbove("Player " + e.nickname() + " left the game:  GAME OVER");
        reader.printAbove("Feel free to create or join another game!");
        inLobby = true;
    }
    @Override
    public void showDelta(LeaderboardEvent e) {
        final int rankWidth = 6;
        final int nicknameWidth = 22;
        final int scoreWidth = 18;
        final int dateWidth = 12;

        int innerWidth = rankWidth + nicknameWidth + scoreWidth + dateWidth + 3;

        String title = "GLOBAL LEADERBOARD - " + e.numPlayers() + " PLAYERS";
        StringBuilder sb = new StringBuilder();

        sb.append("\n");
        sb.append("╔").append("═".repeat(innerWidth)).append("╗\n");
        sb.append("║").append(center(title, innerWidth)).append("║\n");

        sb.append("╠")
                .append("═".repeat(rankWidth))
                .append("╦")
                .append("═".repeat(nicknameWidth))
                .append("╦")
                .append("═".repeat(scoreWidth))
                .append("╦")
                .append("═".repeat(dateWidth))
                .append("╣\n");

        sb.append(String.format(
                "║ %-4s ║ %-20s ║ %-16s ║ %-10s ║%n",
                "RANK", "NICKNAME", "PRESTIGE POINTS", "DATE"
        ));

        sb.append("╠")
                .append("═".repeat(rankWidth))
                .append("╬")
                .append("═".repeat(nicknameWidth))
                .append("╬")
                .append("═".repeat(scoreWidth))
                .append("╬")
                .append("═".repeat(dateWidth))
                .append("╣\n");

        if (e.entries().isEmpty()) {
            sb.append("║")
                    .append(center("No completed games found.", innerWidth))
                    .append("║\n");
        } else {
            int position = 1;

            for (var entry : e.entries()) {
                sb.append(String.format(
                        "║ %-4d ║ %-20s ║ %-16d ║ %-10s ║%n",
                        position++,
                        truncate(entry.nickname(), 20),
                        entry.score(),
                        entry.playedOn()
                ));
            }
        }

        sb.append("╚")
                .append("═".repeat(rankWidth))
                .append("╩")
                .append("═".repeat(nicknameWidth))
                .append("╩")
                .append("═".repeat(scoreWidth))
                .append("╩")
                .append("═".repeat(dateWidth))
                .append("╝\n");

        reader.printAbove(sb.toString());
        semaphore.release();
    }

    @Override
    public void onConnectionLost() {
        try {
            terminal.close();
        } catch (IOException ignored) {}
        System.out.println("""

            Connection lost.
            The server is no longer reachable.
            Please restart the application.
            """);
        System.exit(0);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }

        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }

    private String center(String text, int width) {
        int leftPadding = Math.max(0, (width - text.length()) / 2);
        int rightPadding = Math.max(0, width - text.length() - leftPadding);

        return " ".repeat(leftPadding)
                + text
                + " ".repeat(rightPadding);
    }

    @Override
    public void showBoard(ClientCardRow upperRow, ClientCardRow lowerRow,
                          List<ClientTurnOrderSlot> turnOrderTile,
                          List<ClientOfferTile> offerTrack,
                          Era currentEra, int currentRound, String currentPlayer,
                          List<ClientPlayer> players, Era era) {
        this.lastUpperRow = upperRow;
        this.lastLowerRow = lowerRow;
        this.lastTurnOrderTile = turnOrderTile;
        this.lastOfferTrack = offerTrack;
        this.lastEra = currentEra;
        this.lastRound = currentRound;
        this.lastCurrentPlayer = currentPlayer;
        this.lastPlayers = players;

        StringBuilder sb = new StringBuilder();

        sb.append("\n");
        sb.append("Current era: ").append(currentEra).append("\n");
        sb.append("Current round: ").append(currentRound).append("\n");
        sb.append("\n");

        int middleMinWidth = LEFT_WIDTH + 2 + COL * offerTrack.size();
        int upperLineWidth = Math.max(getCardRowWidth(upperRow), middleMinWidth);
        int lowerLineWidth = Math.max(getCardRowWidth(lowerRow), middleMinWidth);

        int next = appendCardRow(sb, upperRow, 1);
        sb.append("─".repeat(upperLineWidth)).append("\n");
        appendMiddleSection(sb, turnOrderTile, offerTrack);
        sb.append("─".repeat(lowerLineWidth)).append("\n");
        appendCardRow(sb, lowerRow, next);
        appendTribes(sb, players);
        sb.append("\n");

        reader.printAbove(sb.toString());
    }

    private int appendCardRow(StringBuilder sb, ClientCardRow row, int start) {
        List<ClientCardRow.ClientEventRow> events      = row.getEvents();
        List<ClientCardRow.ClientEventRow> sustenances = row.getSustenances();
        List<ClientCardRow.ClientCharacter> chars      = row.getCharacters();
        List<ClientBuilding> buildings                 = row.getBuildings();

        StringBuilder r1 = new StringBuilder(), r2 = new StringBuilder(),
                r3 = new StringBuilder(), r4 = new StringBuilder(),
                r5 = new StringBuilder();

        for (var e : events) {
            r1.append(pad("EVENT", COL));
            r2.append(pad(e.getEventType(), COL));
            r3.append(pad("id:" + e.getId(), COL));
            String details = e.getCliDetails();
            String[] lines = details.split("\n", 2);
            r4.append(pad(lines[0], COL));
            r5.append(pad(lines.length > 1 ? lines[1] : "", COL));
        }
        for (var s : sustenances) {
            r1.append(pad("EVENT", COL));
            r2.append(pad("Sustenance", COL));
            r3.append(pad("id:" + s.getId(), COL));
            r4.append(pad(s.getCliDetails(), COL));
        }

        int i = start;
        for (var c : chars) {
            r1.append(pad(i + ".CHARACTER", COL));
            r2.append(pad(c.getCharacterType(), COL));
            r3.append(pad("era:" + c.getEra() + " id:" + c.getId(), COL));
            String details = c.getCliDetails();
            String[] lines = details.split("\n", 2);
            r4.append(pad(lines[0], COL));
            r5.append(pad(lines.length > 1 ? lines[1] : "", COL));
            i++;
        }
        for (var b : buildings) {
            r1.append(pad(i + ".BUILDING", COL));
            r2.append(pad(b.getCliDetails(), COL));
            r3.append(pad("era:" + b.getEra() + " id:" + b.getId(), COL));
            r4.append(pad("food cost:" + b.getFoodCost(), COL));
            r5.append(pad("endGamePP:" + b.getPP(), COL));
            i++;
        }

        sb.append(r1).append("\n");
        sb.append(r2).append("\n");
        sb.append(r3).append("\n");
        sb.append(r4).append("\n");
        sb.append(r5).append("\n");
        sb.append("\n");

        return i;
    }

    private void appendMiddleSection(StringBuilder sb,
                                     List<ClientTurnOrderSlot> turnOrderTile,
                                     List<ClientOfferTile> offerTrack) {
        List<String> left   = buildTurnOrderLines(turnOrderTile);
        List<String> middle = buildOfferTrackLines(offerTrack);

        int rows = Math.max(left.size(), middle.size());
        for (int i = 0; i < rows; i++) {
            String l = i < left.size()   ? left.get(i) : "";
            String m = i < middle.size() ? middle.get(i) : "";
            sb.append(String.format("%-" + LEFT_WIDTH + "s  %s%n", l, m));
        }
    }

    private void appendTribes(StringBuilder sb, List<ClientPlayer> players) {
        sb.append("\n");
        sb.append("PLAYERS' TRIBES\n");
        sb.append("─".repeat(players.size() * 30)).append("\n");

        List<List<String>> blocks = new ArrayList<>();
        for (ClientPlayer p : players) {
            ClientPlayer.ClientTribe t = p.getTribe();

            int[] iconCounts = t.getInventorIconCounts();
            List<String> ownedIcons = new ArrayList<>();
            for (int i = 0; i < iconCounts.length; i++) {
                if (iconCounts[i] > 0)
                    ownedIcons.add(InventorIconType.fromId(i).getSymbol());
            }

            List<String> block = new ArrayList<>();
            block.add(p.getNickname() + " food:" + p.getFood() + " pp:" + p.getPP());
            block.add("  hunters:" + t.getHunterCount());
            block.add("  gatherers:" + t.getGathererCount());
            block.add("  artists:" + t.getArtistCount());
            block.add("  shamans:" + t.getShamanCount() + " stars:" + t.getShamanStars());
            block.add("  inventors:" + t.getInventorCount() + " distinct:" + t.getDistinctInventorIconCount());
            block.add("  icons:[" + String.join(", ", ownedIcons) + "]");
            block.add("  builders:" + t.getBuilderCount() + " disc:" + t.getBuildersDiscount());

            if (!t.getBuildings().isEmpty()) {
                StringBuilder bldgs = new StringBuilder("  buildings: ");
                for (ClientBuilding b : t.getBuildings()) {
                    bldgs.append("[").append(b.getCliDetails()).append("] ");
                }
                block.add(bldgs.toString());
            }
            blocks.add(block);
        }

        int TRIBE_COL = 28;
        int maxRows = blocks.stream().mapToInt(List::size).max().orElse(0);
        for (int r = 0; r < maxRows; r++) {
            StringBuilder line = new StringBuilder();
            for (List<String> block : blocks) {
                String cell = r < block.size() ? block.get(r) : "";
                line.append(String.format("%-" + TRIBE_COL + "s", cell));
            }
            sb.append(line).append("\n");
        }
    }

    private List<String> buildTurnOrderLines(List<ClientTurnOrderSlot> slots) {
        List<String> lines = new ArrayList<>();
        lines.add("TURN ORDER TILE");
        lines.add("─".repeat(LEFT_WIDTH - 2));
        for (ClientTurnOrderSlot slot : slots) {
            String player = slot.isBusy() ? slot.getPlayer().getNickname() : "x";
            lines.add(String.format("  %-12s  food:%-2d  pp:%-2d", player, slot.getFood(), slot.getPP()));
        }
        return lines;
    }

    private List<String> buildOfferTrackLines(List<ClientOfferTile> tiles) {
        List<String> lines = new ArrayList<>();
        lines.add("OFFER TRACK");
        lines.add("─".repeat(COL * tiles.size()));

        StringBuilder header = new StringBuilder();
        StringBuilder player = new StringBuilder();
        StringBuilder food   = new StringBuilder();
        StringBuilder up     = new StringBuilder();
        StringBuilder down   = new StringBuilder();

        for (ClientOfferTile t : tiles) {
            header.append(pad(String.valueOf(t.getId()), COL));
            player.append(pad(t.isBusy() ? t.getPlayer().getNickname() : "free", COL));
            food.append(pad(t.isHam() ? "HAM" : "-", COL));
            up.append(pad("↑" + t.getNumUpArrows() + "(rem:" + t.getRemainingPicks(true) + ")", COL));
            down.append(pad("↓" + t.getNumDownArrows() + "(rem:" + t.getRemainingPicks(false) + ")", COL));
        }

        lines.add(header.toString());
        lines.add(player.toString());
        lines.add(food.toString());
        lines.add(up.toString());
        lines.add(down.toString());
        return lines;
    }

    private String pad(String s, int width) {
        if (s == null) s = "";
        if (s.length() >= width) return s.substring(0, width - 1) + " ";
        return String.format("%-" + width + "s", s);
    }

    private int getCardRowWidth(ClientCardRow row) {
        int count = row.getEvents().size()
                + row.getSustenances().size()
                + row.getCharacters().size()
                + row.getBuildings().size();
        return count * COL;
    }

    /*private final Semaphore semaphore = new Semaphore(0);

    private String myNickname; // for different views
    private List<GameInfo> availableGames = new ArrayList<>();
    // cost for printing
    private static final int COL = 16;        // larghezza di ogni colonna carta
    private static final int LEFT_WIDTH = 36;

    // for board printing
    private ClientCardRow lastUpperRow;
    private ClientCardRow lastLowerRow;
    private List<ClientTurnOrderSlot> lastTurnOrderTile;
    private List<ClientOfferTile> lastOfferTrack;
    private Era lastEra;
    private int lastRound;
    private String lastCurrentPlayer;
    private List<ClientPlayer> lastPlayers;
    private String lastRequiredAction = "";

    public CLIView(ClientActionsInterface client) {
        super(client);
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("> ");

        while (true) {
            String command = scanner.nextLine().trim();
            switch (command) {
                case "create_game" -> {
                    int numPlayers = 0;
                    while (numPlayers < 2 || numPlayers > 5) {
                        System.out.println("Number of players (2-5):");
                        System.out.print("> ");

                        try {
                            numPlayers = Integer.parseInt(scanner.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a number.");
                        }

                        if (numPlayers < 2 || numPlayers > 5)
                            System.out.println("Number of players must be between 2 and 5.");
                    }

                    String nickname = askNickname(scanner);
                    myNickname = nickname;
                    Totem totem = askTotem(scanner, Arrays.asList(Totem.values()));
                    try {
                        client.createGame(numPlayers, nickname, totem);
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println(e.getMessage());
                    }
                }

                case "join_game" -> {

                    int gameId = -1;
                    while (gameId == -1) {
                        System.out.println("Enter game ID:");
                        System.out.print("> ");
                        try {
                            gameId = Integer.parseInt(scanner.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid game ID, please enter a number.");
                        }
                    }

                    String nickname = askNickname(scanner);
                    myNickname = nickname;

                    try {
                        client.refreshGames(); // ← aggiorna silenziosamente
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println("Connection error.");
                        break;
                    }
                    //build final variable for lambda expression
                    int finalGameId = gameId;
                    GameInfo selectedGame = availableGames.stream()
                            .filter(g -> g.gameId() == finalGameId)
                            .findFirst().orElse(null);

                    if (selectedGame == null) {
                        System.out.println("Game not found.");
                        break;
                    }
                    if (selectedGame.currentPlayers() >= selectedGame.finalPlayers()) {
                        System.out.println("Game is full.");
                        break;
                    }
                    Totem totem = askTotem(scanner, selectedGame.availableTotems());

                    try {
                        client.joinGame(gameId, nickname, totem);
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println("Connection error.");
                    }
                }

                case "place_totem" -> {
                    System.out.println("Enter tile ID:");
                    System.out.print("> ");
                    String input = scanner.nextLine().trim();
                    if (input.isEmpty()) {
                        System.out.println("Invalid input.");
                        System.out.print("> ");
                        break;
                    }
                    char tileId = Character.toUpperCase(input.charAt(0));
                    try {
                        client.placeTotem(tileId);
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println("Connection error.");
                    }
                }

                case "pick_card" -> {
                    int cardId = -1;
                    while (cardId == -1) {
                        System.out.println("Enter card ID:");
                        System.out.print("> ");
                        try {
                            cardId = Integer.parseInt(scanner.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid card ID, please enter a number.");
                        }
                    }
                    try {
                        client.pickCard(cardId);
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println("Connection error.");
                    }
                }

                case "show_board" -> {
                    if (lastUpperRow == null) {
                        System.out.println("No board available yet.");
                    } else {
                        showBoard(lastUpperRow, lastLowerRow, lastTurnOrderTile,
                                lastOfferTrack, lastEra, lastRound,
                                lastCurrentPlayer, lastPlayers);
                        System.out.println("Current player is now " + lastCurrentPlayer);
                        System.out.println("Required action: " + lastRequiredAction);
                        if (lastCurrentPlayer.equals(myNickname)) {
                            System.out.println("It's your turn! Enter a command:");
                        } else {
                            System.out.println("Waiting for " + lastCurrentPlayer + "'s move...");
                        }
                        System.out.print("> ");
                    }
                }

                case "skip" -> {
                    try {
                        client.skipExtraPick();
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println("Connection error.");
                    }
                }

                case "exit", "quit" -> {
                    System.out.println("Bye!");
                    return;
                }
                default -> System.out.println("Unknown command: " + command);
            }
        }
    }

    private String askNickname(Scanner scanner) {
        System.out.println("Enter your nickname:");
        System.out.print("> ");
        String nickname = scanner.nextLine().trim();
        boolean valid = false;
        while (!valid) {
            try {
                validateNickname(nickname);
                valid = true;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                System.out.print("> ");
                nickname = scanner.nextLine().trim();
            }
        }
        return nickname;
    }

    // metodo helper per non ripetere la logica del totem
    private Totem askTotem(Scanner scanner, List<Totem> available) {
        Totem totem = null;
        while (totem == null) {
            System.out.println("Choose your totem " + available + ":");
            System.out.print("> ");
            String totemInput = scanner.nextLine().trim().toUpperCase();
            try {
                Totem chosen = Totem.valueOf(totemInput);
                if (available.contains(chosen)) {
                    totem = chosen;
                } else {
                    System.out.println("Totem already taken, choose another.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid totem, try again.");
            }
        }
        return totem;
    }

    @Override
    public void onError(GameException e) {
        System.out.println("**** New Update **** <");
        System.out.println(e.getMessage());
        System.out.print("> ");
        semaphore.release();
    }

    //── showDelta ────────────────────────────────────────────────────────────
    @Override
    public void showDelta(GameCreatedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Game created!");
        System.out.println("ID:" + e.gameId());
        System.out.println("Waiting for " + (e.numPlayers() - 1) + " players to join!" );
        System.out.print("> ");
        semaphore.release();
    }

    @Override
    public void showDelta(PlayerJoinedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Player " + e.nickname() + " joined the game.");
        System.out.println("Waiting for " + (e.missingPlayers()) + " players to join!" );
        System.out.print("> ");
        semaphore.release();
    }

    @Override
    public void showDelta(GameStartedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Game started!");
        System.out.print("> ");
    }

    @Override
    public void showDelta(TotemPlacedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println(e.playerNickname() + " placed the totem on the "
                + e.occupiedTile().tileLetter() + " tile.");
        System.out.print("> ");
        semaphore.release();
    }

    @Override
    public void showDelta(CardPickedEvent e) {
        System.out.println("**** New Update **** <");
        // TODO non lo farei con l'id
        System.out.println(e.playerNickname() + " picked card "
                + e.cardsAcquired().cardId() + " from " + (e.fromUpperRow() ? "upper" : "lower") + " row.");
        System.out.print("> ");
        semaphore.release();
    }

    @Override
    public void showDelta(FoodBonusPickedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println(e.playerNickname() +" gets 3 food bonus.");
        System.out.print("> ");
    }

    @Override
    public void showDelta(TurnChangedEvent e) {
        this.lastRequiredAction = e.requiredAction();
        if (e.isFirst()) {
            System.out.println("It's time to play!");
        } else {
            System.out.println("**** Turn Changed! **** ");
        }
        System.out.println("Current player is now " +e.nextPlayerNickname());
        System.out.println("Required action: " + e.requiredAction());
        if (e.nextPlayerNickname().equals(myNickname)) {
            System.out.println("It's your turn! Enter a command:");
            System.out.print("> ");
        } else {
            System.out.println("Waiting for " + e.nextPlayerNickname() + "'s move...");
        }
    }

    @Override
    public void showDelta(GameEndedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Game with ID " + e.gameId() + " ended.");
        System.out.println("FINAL SCORES:");
        // print scores in order
        e.scores().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(entry -> e.food().getOrDefault(entry.getKey(), 0),
                                Comparator.reverseOrder()))
                .forEach(entry -> {
                    String nickname = entry.getKey();
                    int pp = entry.getValue();
                    int food = e.food().getOrDefault(nickname, 0);
                    System.out.println(nickname + " -> prestige points: " + pp + ", food amount: " + food);
                });

        // if we want to print just the winner's nickname
        e.scores().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(entry -> e.food().getOrDefault(entry.getKey(), 0),
                                Comparator.reverseOrder()))
                .findFirst()
                .ifPresent(winner ->
                        System.out.println("WINNER: player \"" + winner.getKey() + "\"")
                );
    }

    @Override
    public void showDelta(EndOfTurnEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Player " +e.slot().playerNickname() + " moved from the " + e.tile().tileId()+
        " tile to turn order slot number " +e.slot().slotPosition());

        int fd = e.slot().foodDelta();
        int pd = e.slot().ppDelta();

        // show food / pp delta
        if (fd != 0 || pd != 0) {
            if (fd > 0) System.out.println("  Food gained: +" + fd);
            else if (fd < 0) System.out.println("  Food lost: " + fd);
            if (pd > 0) System.out.println("  PP gained: +" + pd);
            else if (pd < 0) System.out.println("  PP lost: " + pd);
        }
        //System.out.print("> ");
        if (e.isLastOfRound()) {
            boolean hasEvents = lastLowerRow != null &&
                    (!lastLowerRow.getEvents().isEmpty() || !lastLowerRow.getSustenances().isEmpty());
            if (hasEvents) System.out.println("Resolving events...");
        }
    }

    @Override
    public void showDelta(RowsUpdatedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Rows refreshed.");
        System.out.print("> ");
    }

    // events
    @Override
    public void showDelta(HuntResolvedEvent e) {
        System.out.println("=== Hunt Event occurring ===");
        boolean anyChange = e.foodGains().values().stream().anyMatch(v -> v != 0)
                || e.ppGains().values().stream().anyMatch(v -> v != 0);
        if (!anyChange) {
            System.out.println(" No additions.");
            return;
        }
        System.out.println("Food gains:");
        e.foodGains().forEach((n, f) -> {
            if (f != 0) System.out.println("  " + n + ": food +" + f); });
        System.out.println("Prestige point gains:");
        e.ppGains().forEach((n, pp) -> {
            if (pp != 0) System.out.println("  " + n + ": pp +" + pp); });
    }

    @Override
    public void showDelta(SustenanceResolvedEvent e) {
        System.out.println("=== Sustenance Event occurring ===");
        System.out.println("Food lost:");
        e.foodLosses().forEach((n, f) -> {
            if (f != 0) System.out.println("  " + n + ": food " + f); });
        boolean anyPP = e.ppLosses().values().stream().anyMatch(v -> v != 0);
        if (!anyPP) {
            System.out.println("  No prestige points lost.");
        } else {
            e.ppLosses().forEach((n, pp) -> { if (pp != 0) System.out.println("  " + n + ": pp " + pp); });
        }

    }

    @Override
    public void showDelta(CavePaintingResolvedEvent e) {
        System.out.println("=== Cave Painting Event occurring ===");
        System.out.println("Prestige points gained / lost:");
        e.ppChanges().forEach((n, pp) -> {
            if (pp != 0) System.out.println("  " + n + ": pp " + (pp > 0 ? "+" : "") + pp); });

    }

    @Override
    public void showDelta(ShamanicRitualResolvedEvent e) {
        System.out.println("=== Shamanic Ritual Event occurring ===");
        if (!e.winners().isEmpty()) {
            System.out.print("  Winners: ");
            e.winners().forEach((n, pp) -> System.out.print(n + " pp +" + pp + "  "));
            System.out.println();
        }
        if (!e.losers().isEmpty()) {
            System.out.print("  Losers: ");
            e.losers().forEach((n, pp) -> System.out.print(n + " pp " + pp + "  "));
            System.out.println();
        }
    }

    @Override
    public void showDelta(SkippedExtraPickEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Player " + e.nickname() + " skipped their extra pick");
    }

    // ── Board ────────────────────────────────────────────────────────────────
    @Override
    public void showBoard(ClientCardRow upperRow, ClientCardRow lowerRow,
                          List<ClientTurnOrderSlot> turnOrderTile,
                          List<ClientOfferTile> offerTrack,
                          Era currentEra, int currentRound, String currentPlayer,
                          List<ClientPlayer> players ) {
        this.lastUpperRow = upperRow;
        this.lastLowerRow = lowerRow;
        this.lastTurnOrderTile = turnOrderTile;
        this.lastOfferTrack = offerTrack;
        this.lastEra = currentEra;
        this.lastRound = currentRound;
        this.lastCurrentPlayer = currentPlayer;
        this.lastPlayers = players;

        System.out.println();
        System.out.println("Current era: " + currentEra);
        System.out.println("Current round: " + currentRound);
        System.out.println();

        // min lenght = turn order tile + offer track
        int middleMinWidth = LEFT_WIDTH + 2 + COL * offerTrack.size();

        int upperLineWidth = Math.max(getCardRowWidth(upperRow), middleMinWidth);
        int lowerLineWidth = Math.max(getCardRowWidth(lowerRow), middleMinWidth);

        int next = printCardRow(upperRow, 1);
        System.out.println("─".repeat(upperLineWidth));
        printMiddleSection(turnOrderTile, offerTrack);
        System.out.println("─".repeat(lowerLineWidth));
        printCardRow(lowerRow, next);
        printTribes(players);
        System.out.println();
    }

    @Override
    public void showEntry(ArrayList<GameInfo> games, boolean silent) {
        this.availableGames = games != null ? games : new ArrayList<>();
        if (!silent) {
            if (games == null || games.isEmpty()) {
                System.out.println("No games available yet. Start the first one!");
            } else {
                games.sort(Comparator.comparingInt(GameInfo::gameId));
                System.out.println("Available games:");
                System.out.println("Game ID | Players");
                System.out.println("-----------------");
                for (GameInfo game : games) {
                    System.out.printf("%-7d | %d/%d%n",
                            game.gameId(), game.currentPlayers(), game.finalPlayers());
                }
            }
        } else {
            semaphore.release(); // ← solo per il refresh silenzioso
        }
    }

    private int printCardRow(ClientCardRow row, int start) {
        List<ClientCardRow.ClientEventRow> events      = row.getEvents();
        List<ClientCardRow.ClientEventRow> sustenances = row.getSustenances();
        List<ClientCardRow.ClientCharacter> chars      = row.getCharacters();
        List<ClientBuilding> buildings                 = row.getBuildings();

        StringBuilder r1 = new StringBuilder(), r2 = new StringBuilder(), r3 = new StringBuilder();
        StringBuilder r4 = new StringBuilder();StringBuilder r5 = new StringBuilder();

        // eventi: non numerati, header "EVENT" per tutti
        for (var e : events) {
            r1.append(pad("EVENT", COL));
            r2.append(pad(e.getEventType(), COL));
            r3.append(pad("id:" + e.getId(), COL));
            String details = e.getCliDetails();
            String[] lines = details.split("\n", 2);
            r4.append(pad(lines[0], COL));
            r5.append(pad(lines.length > 1 ? lines[1] : "", COL));
        }
        for (var s : sustenances) {
            r1.append(pad("EVENT",      COL));
            r2.append(pad("Sustenance", COL));
            r3.append(pad("id:" + s.getId(), COL));
            r4.append(pad(s.getCliDetails(), COL));
        }

        // characters e buildings: unico contatore continuo
        int i = start;
        for (var c : chars) {
            r1.append(pad(i + ".CHARACTER", COL));
            r2.append(pad(c.getCharacterType(),  COL));
            r3.append(pad("era:" + c.getEra()+ " id:" + c.getId(), COL));
            String details = c.getCliDetails();
            String[] lines = details.split("\n", 2);
            r4.append(pad(lines[0], COL));
            r5.append(pad(lines.length > 1 ? lines[1] : "", COL));
            i++;
        }
        for (var b : buildings) {
            r1.append(pad(i + ".BUILDING", COL));
            r2.append(pad(b.getCliDetails(), COL));
            r3.append(pad("era:" + b.getEra()+ " id:" + b.getId(), COL));
            r4.append(pad("food cost:" + b.getFoodCost() , COL));
            r5.append(pad("endGamePP:" + b.getPP(), COL));

            i++;
        }

        System.out.println(r1);
        System.out.println(r2);
        System.out.println(r3);
        System.out.println(r4);
        if (!r5.toString().isBlank()) {
            System.out.println(r5);
        }
        System.out.println();

        return i;
    }

    private void printMiddleSection(List<ClientTurnOrderSlot> turnOrderTile,
                                    List<ClientOfferTile> offerTrack) {
        List<String> left   = buildTurnOrderLines(turnOrderTile);
        List<String> middle = buildOfferTrackLines(offerTrack);

        int rows = Math.max(left.size(), middle.size());
        for (int i = 0; i < rows; i++) {
            String l = i < left.size()   ? left.get(i) : "";
            String m = i < middle.size() ? middle.get(i) : "";
            System.out.printf("%-" + LEFT_WIDTH + "s  %s%n", l, m);
        }
    }

    private void printTribes(List<ClientPlayer> players) {
        System.out.println();
        System.out.println("PLAYERS' TRIBES");
        System.out.println("─".repeat(players.size() * 30));

        List<List<String>> blocks = new ArrayList<>();
        for (ClientPlayer p : players) {
            ClientPlayer.ClientTribe t = p.getTribe();

            // usa l'enum per i simboli
            int[] iconCounts = t.getInventorIconCounts();
            List<String> ownedIcons = new ArrayList<>();
            for (int i = 0; i < iconCounts.length; i++) {
                if (iconCounts[i] > 0)
                    ownedIcons.add(InventorIconType.fromId(i).getSymbol());
            }

            List<String> block = new ArrayList<>();
            block.add(p.getNickname() + " food:" + p.getFood() + " pp:" + p.getPP());
            block.add("  hunters:" + t.getHunterCount());
            block.add("  gatherers:" + t.getGathererCount());
            block.add("  artists:" + t.getArtistCount());
            block.add("  shamans:" + t.getShamanCount() + " stars:" + t.getShamanStars());
            block.add("  inventors:" + t.getInventorCount() + " distinct:" + t.getDistinctInventorIconCount());
            block.add("  icons:[" + String.join(", ", ownedIcons) + "]");
            block.add("  builders:" + t.getBuilderCount() + " disc:" + t.getBuildersDiscount());

            // building infos
            if (!t.getBuildings().isEmpty()) {
                StringBuilder bldgs = new StringBuilder("  buildings: ");
                for (ClientBuilding b : t.getBuildings()) {
                    bldgs.append("[").append(b.getCliDetails()).append("] ");
                }
                block.add(bldgs.toString());
            }
            blocks.add(block);
        }

        int TRIBE_COL = 28;
        int maxRows = blocks.stream().mapToInt(List::size).max().orElse(0);
        for (int r = 0; r < maxRows; r++) {
            StringBuilder line = new StringBuilder();
            for (List<String> block : blocks) {
                String cell = r < block.size() ? block.get(r) : "";
                line.append(String.format("%-" + TRIBE_COL + "s", cell));
            }
            System.out.println(line);
        }
    }

    private List<String> buildTurnOrderLines(List<ClientTurnOrderSlot> slots) {
        List<String> lines = new ArrayList<>();
        lines.add("TURN ORDER TILE");
        lines.add("─".repeat(LEFT_WIDTH - 2));
        for (ClientTurnOrderSlot slot : slots) {
            String player = slot.isBusy() ? slot.getPlayer().getNickname() : "x";
            lines.add(String.format("  %-12s  food:%-2d  pp:%-2d", player, slot.getFood(), slot.getPP()));
        }
        return lines;
    }

    private List<String> buildOfferTrackLines(List<ClientOfferTile> tiles) {
        List<String> lines = new ArrayList<>();
        lines.add("OFFER TRACK");
        lines.add("─".repeat(COL * tiles.size()));

        StringBuilder header = new StringBuilder();
        StringBuilder player = new StringBuilder();
        StringBuilder food   = new StringBuilder();
        StringBuilder up     = new StringBuilder();
        StringBuilder down   = new StringBuilder();

        for (ClientOfferTile t : tiles) {
            header.append(pad(String.valueOf(t.getId()), COL));
            player.append(pad(t.isBusy() ? t.getPlayer().getNickname() : "free", COL));
            food.append(pad(t.isHam() ? "HAM" : "-", COL));
            up.append(pad("↑" + t.getNumUpArrows() + "(rem:" + t.getRemainingPicks(true) + ")", COL));
            down.append(pad("↓" + t.getNumDownArrows() + "(rem:" + t.getRemainingPicks(false) + ")", COL));
        }

        lines.add(header.toString());
        lines.add(player.toString());
        lines.add(food.toString());
        lines.add(up.toString());
        lines.add(down.toString());
        return lines;
    }

    private String pad(String s, int width) {
        if (s == null) s = "";
        if (s.length() >= width) return s.substring(0, width - 1) + " ";
        return String.format("%-" + width + "s", s);
    }

    private int getCardRowWidth(ClientCardRow row) {
        int count = row.getEvents().size()
                + row.getSustenances().size()
                + row.getCharacters().size()
                + row.getBuildings().size();
        return count * COL;
    }

    private void validateNickname(String nickname) throws Exception {
        if (nickname == null || nickname.isBlank())
            throw new Exception("Nickname cannot be empty, try again:");
        if (nickname.length() < 3 || nickname.length() > 20)
            throw new Exception("Nickname must be between 3 and 20 characters");
        if (!nickname.matches("[a-zA-Z0-9_]+"))
            throw new Exception("Nickname can only contain letters, numbers and underscores");
    }
    */
}