package it.polimi.ingsw.is26am41.View;


import it.polimi.ingsw.is26am41.Model.Enums.BuildingType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.AbortException;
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
    private final List<String> pendingEventBoxes = new ArrayList<>();
    //  Layout Constants
    private static final int COL        = 16;
    private static final int LEFT_WIDTH = 36;


    private volatile boolean inLobby = true;

    /**
     * Creates a command-line view connected to the specified client actions interface.
     *
     * @param client client interface used to send game actions
     */
    public CLIView(ClientActionsInterface client){
        super(client);
        initJLine();
    }

    /**
     * Reads and processes commands until the command-line view is stopped.
     */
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

    /**
     * Initializes the JLine terminal, reader, command completion, and output writer.
     */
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
                            "leaderboard", "quit", "/help", "building_info", "refresh", "/abort"
                    ))
                    .build();

            out = terminal.writer();

        } catch (IOException e) {
            System.err.println("Errore nella costruzione del terminale: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Reads a line of input and aborts the current action when the abort command is entered.
     *
     * @param prompt prompt displayed before reading input
     * @return input entered by the user
     * @throws AbortException if the user enters the abort command
     */
    // helper di lettura
    private String readLineOrAbort(String prompt) {
        String input = reader.readLine(prompt).trim();
        if (input.equals("/abort")) {
            throw new AbortException("aborted");
        }
        return input;
    }
    /**
     * Dispatches a command to the corresponding command handler.
     *
     * @param command command entered by the user
     */
    private void handleCommand(String command) {
        if (awaitingLeaderboardChoice) {
            handleLeaderboardChoice(command);
            return;
        }
        switch (command) {
            case "/help"        -> handleHelp();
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
            case "/abort" -> reader.printAbove("Nothing to abort.");

            default            -> reader.printAbove("Unknown command: " + command);
        }
    }

    //———————————— ACTION HANDLERS —————————————————————————————————————————————————————————————————————————————————————
    /**
     * Displays the list of supported command-line commands.
     */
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
        sb.append(String.format("  %-14s %s%n", "buildings_info", "Show detailed buildings info"));
        sb.append(String.format("  %-14s %s%n", "skip",        "Skip your extra pick"));
        sb.append(String.format("  %-14s %s%n", "leaderboard", "View the global leaderboard"));
        sb.append(String.format("  %-14s %s%n", "quit",        "Quit the current game"));
        sb.append(String.format("  %-14s %s%n", "/help",        "Show this list of commands"));
        sb.append(String.format("  %-14s %s%n", "/abort",        "Cancel the current command and go back"));
        sb.append("──────────────────────────────────────────────\n");
        reader.printAbove(sb.toString());
    }

    /**
     * Displays the legend containing building acronyms and descriptions.
     */
    private void handleBuildingsInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nBUILDINGS LEGEND\n");
        sb.append("─".repeat(78)).append("\n");
        sb.append(String.format("  %-5s %-18s %s%n", "ACR", "NAME", "DESCRIPTION"));
        sb.append("─".repeat(78)).append("\n");
        for (BuildingType type : BuildingType.values()) {
            sb.append(String.format("  %-5s %-18s %s%n",
                    type.getAcronym(), type.getDescription(), type.getLongDescription()));
        }
        sb.append("─".repeat(78)).append("\n");
        reader.printAbove(sb.toString());
    }
    /**
     * Processes the answer to the post-game leaderboard prompt.
     *
     * @param input answer entered by the user
     */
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

    /**
     * Collects the required data and requests creation of a new game.
     */
    private void handleCreateGame() {
        try {
            int numPlayers = askNumPlayers();
            myNickname = askNickname();
            Totem totem = askTotem(Arrays.asList(Totem.values()));
            client.createGame(numPlayers, myNickname, totem);
            semaphore.acquire();
        } catch (AbortException e) {
            reader.printAbove("Game creation aborted.");
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message" + e.getMessage());
        }
    }
    /**
     * Collects the required data and requests that the user joins an available game.
     */
    private void handleJoinGame() {
        try {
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

        } catch (AbortException e) {
            reader.printAbove("Join aborted.");
        }
    }
    /**
     * Refreshes and displays the list of available games while in the lobby.
     */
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

    /**
     * Displays the currently available games.
     *
     * @param withHelpHint whether to append a hint about the help command
     */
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
            sb.append("\nWrite /help to see commands:");
        }
        reader.printAbove(sb.toString());
    }
    /**
     * Requests placement of the local player's totem on a selected offer tile.
     */
    private void handlePlaceTotem() {
        try {
            do {
                String input = readLineOrAbort("Enter tile ID: ");
                if (input.isEmpty()) {
                    reader.printAbove("Invalid input.");
                    continue;
                }
                char tileId = Character.toUpperCase(input.charAt(0));
                if (tileId < 'A' || tileId > 'G') {
                    reader.printAbove("Invalid tile ID, must be between A and G.");
                    continue;
                }
                client.placeTotem(tileId);
                semaphore.acquire();
                return;
            } while (true);
        } catch (AbortException e) {
            reader.printAbove("Action aborted.");
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message" + e.getMessage());
        }
    }
    /**
     * Requests selection of a card identified by the user.
     */
    private void handlePickCard() {
        try {
            do {
                String input = readLineOrAbort("Enter card ID: ");
                try {
                    int cardId = Integer.parseInt(input);
                    client.pickCard(cardId);
                    semaphore.acquire();
                    return;
                } catch (NumberFormatException ex) {
                    reader.printAbove("Invalid card ID, please enter a number.");
                }
            } while (true);
        } catch (AbortException e) {
            reader.printAbove("Action aborted.");
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message" + e.getMessage());
        }
    }
    /**
     * Displays the most recently received board state.
     */
    private void handleShowBoard() {
        if (lastUpperRow == null) {
            reader.printAbove("No board available yet.");
            return;
        }
        showBoard(lastUpperRow, lastLowerRow, lastTurnOrderTile,
                lastOfferTrack, lastEra, lastRound,
                lastCurrentPlayer, lastPlayers, Era.INVALID);
    }
    /**
     * Requests that the current turn or optional extra pick is skipped.
     */
    private void handleSkip() {
        try {
            if ("pick card".equals(lastRequiredAction)) {
                // fase pick normale: salto il turno (lecito solo se niente character da prendere)
                client.skipTurn();
            } else {
                // fase extra pick: rinuncio alla pick extra
                client.skipExtraPick();
            }
            semaphore.acquire();
        } catch (RemoteException | InterruptedException e) {
            reader.printAbove("Message: " + e.getMessage());
        }
    }
    /**
     * Confirms and requests that the local player leaves the current game.
     */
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
    /**
     * Requests the leaderboard for a selected number of players.
     */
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
    /**
     * Prompts the user for a valid number of players.
     *
     * @return selected player count between two and five
     */
    private int askNumPlayers() {
        do {
            String input = readLineOrAbort("Number of players (2-5): ").trim();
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
    /**
     * Validates a nickname according to the allowed format and length constraints.
     *
     * @param nickname nickname to validate
     * @return an error message if invalid; otherwise {@code null}
     */
    private String validateNickname(String nickname) {
        if (nickname == null || nickname.isBlank())
            return "Nickname cannot be empty, try again.";
        if (nickname.length() < 3 || nickname.length() > 20)
            return "Nickname must be between 3 and 20 characters.";
        if (!nickname.matches("[a-zA-Z0-9_]+"))
            return "Nickname can only contain letters, numbers and underscores.";
        return null; // valido
    }
    /**
     * Prompts the user for a valid nickname.
     *
     * @return validated nickname entered by the user
     */
    private String askNickname() {
        do {
            String input = readLineOrAbort("Enter your nickname: ").trim();
            String error = validateNickname(input);
            if (error == null) {
                return input;
            }
            reader.printAbove(error);
        } while (true);
    }
    /**
     * Prompts the user to select an available totem.
     *
     * @param available totems that can be selected
     * @return selected available totem
     */
    private Totem askTotem(List<Totem> available) {
        do {
            String input = readLineOrAbort("Choose your totem " + available + ": ").trim().toUpperCase();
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
    /**
     * Prompts the user for a game identifier.
     *
     * @return selected game identifier
     */
    private int askGameId() {
        do {
            String input = readLineOrAbort("Enter game ID: ").trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                reader.printAbove("Invalid game ID, please enter a number.");
            }
        } while (true);
    }
    /**
     * Finds an available, non-full game with the specified identifier.
     *
     * @param gameId identifier of the requested game
     * @return matching game information, or an empty optional when unavailable
     */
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

    /**
     * Displays an error received from the game layer and releases waiting commands.
     *
     * @param e game exception containing the error message
     */
    @Override
    public void onError(GameException e) {
        reader.printAbove(e.getMessage());
        semaphore.release();
    }

    /**
     * Displays the newly created game information.
     *
     * @param e event containing created game data
     */
    @Override
    public void showDelta(GameCreatedEvent e) {
        reader.printAbove("Game created! ID: " + e.gameId());
        reader.printAbove("Waiting for " + (e.numPlayers() - 1) + " players to join!");
        semaphore.release();
    }

    /**
     * Displays notification that a player joined the game.
     *
     * @param e event containing joining-player data
     */
    @Override
    public void showDelta(PlayerJoinedEvent e) {
        reader.printAbove("Player " + e.nickname() + " joined the game.");
        if(e.missingPlayers() > 0)
            reader.printAbove("Waiting for " + e.missingPlayers() + " players to join!");
        semaphore.release();
    }

    /**
     * Updates the lobby state after the game starts.
     *
     * @param e event containing game-start data
     */
    @Override
    public void showDelta(GameStartedEvent e) {
        inLobby = false;
        reader.printAbove("Game started!");
    }

    /**
     * Displays notification that a totem has been placed.
     *
     * @param e event describing the totem placement
     */
    @Override
    public void showDelta(TotemPlacedEvent e) {
        reader.printAbove(e.playerNickname() + " placed the totem on the "
                + e.occupiedTile().tileLetter() + " tile.");
        semaphore.release();
    }

    /**
     * Displays notification that a card has been selected.
     *
     * @param e event describing the selected card
     */
    @Override
    public void showDelta(CardPickedEvent e) {
        reader.printAbove(e.playerNickname() + " picked card " + e.cardsAcquired().cardId()
                + " from " + (e.fromUpperRow() ? "upper" : "lower") + " row.");

        // solo per il giocatore che sta giocando
        if (e.playerNickname().equals(myNickname)) {
            int remaining = e.upRemainingPicks() + e.downRemainingPicks();
            if (remaining > 0) {
                reader.printAbove("You still have " + remaining
                        + " pick" + (remaining == 1 ? "" : "s")
                        + " left.");
            }
        }

        semaphore.release();
    }

    /**
     * Displays notification that a player received a food bonus.
     *
     * @param e event describing the selected food bonus
     */
    @Override
    public void showDelta(FoodBonusPickedEvent e) {
        reader.printAbove(e.playerNickname() + " gets 3 food bonus.");
    }

    /**
     * Displays notification that a player skipped an extra pick.
     *
     * @param e event describing the skipped extra pick
     */
    @Override
    public void showDelta(SkippedExtraPickEvent e) {
        reader.printAbove("Player " + e.nickname() + " skipped their extra pick.");
        semaphore.release();
    }

    /**
     * Updates the required action and displays the current turn information.
     *
     * @param e event describing the new turn
     */
    @Override
    public void showDelta(TurnChangedEvent e) {
        this.lastRequiredAction = e.requiredAction();
        if (e.isFirst()) {
            reader.printAbove("It's time to play!");
        }
        if (e.nextPlayerNickname().equals(myNickname)) {
            reader.printAbove("It's your turn! Enter a command:");
        } else {
            reader.printAbove("Waiting for " + e.nextPlayerNickname() + "'s move...");
        }
    }

    /**
     * Displays final scores and asks whether to show the corresponding leaderboard.
     *
     * @param e event containing final game results
     */
    @Override
    public void showDelta(GameEndedEvent e) {
        List<Map.Entry<String, Integer>> sorted = e.scores().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(
                                entry -> e.food().getOrDefault(entry.getKey(), 0),
                                Comparator.reverseOrder()
                        ))
                .toList();

        List<String> lines = new ArrayList<>();
        lines.add("FINAL SCORES");

        for (Map.Entry<String, Integer> entry : sorted) {
            String nickname = entry.getKey();
            int food = e.food().getOrDefault(nickname, 0);
            boolean isWinner = e.winners().contains(nickname);

            lines.add(
                    (isWinner ? ">> " : "   ")
                            + String.format(
                            "%-20s  PP: %-4d  Food: %d",
                            nickname,
                            entry.getValue(),
                            food
                    )
            );
        }

        lines.add("");

        if (e.winners().size() == 1) {
            lines.add("WINNER: " + e.winners().getFirst());
        } else {
            lines.add("WINNERS: " + String.join(", ", e.winners()));
        }

        Integer myPosition = e.leaderboardPositions().get(myNickname);

        if (myPosition != null) {
            lines.add("Your global rank: #" + myPosition);
        } else {
            lines.add("Your leaderboard position is currently unavailable.");
        }

        int longestLine = lines.stream()
                .mapToInt(String::length)
                .max()
                .orElse(0);

        // 2 spazi a sinistra + 2 spazi a destra.
        int innerWidth = longestLine + 4;

        StringBuilder sb = new StringBuilder("\n");

        sb.append(boxTop(innerWidth)).append("\n");
        sb.append(boxCenter("GAME ENDED", innerWidth)).append("\n");
        sb.append(boxMid(innerWidth)).append("\n");

        for (String line : lines) {
            int rightPadding = innerWidth - 2 - line.length();

            sb.append("║  ")
                    .append(line)
                    .append(" ".repeat(rightPadding))
                    .append("║\n");
        }

        sb.append(boxBot(innerWidth)).append("\n");

        reader.printAbove(sb.toString());

        finishedGamePlayerCount = e.scores().size();
        awaitingLeaderboardChoice = true;
        inLobby = true;

        reader.printAbove(
                "Do you want to view the " + finishedGamePlayerCount
                        + "-player leaderboard? (y/n)"
        );
    }

    /**
     * Displays the result of a completed turn.
     *
     * @param e event describing the completed turn
     */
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

    /**
     * Displays queued event summaries after the card rows are updated.
     *
     * @param e event describing the row update
     */
    @Override
    public void showDelta(RowsUpdatedEvent e) {
        // stampa tutti gli eventi accumulati, affiancati
        if (!pendingEventBoxes.isEmpty()) {
            StringBuilder sb = new StringBuilder("\n");
            for (String line : pendingEventBoxes) sb.append(line).append("\n");
            reader.printAbove(sb.toString());
            pendingEventBoxes.clear();
        }
        semaphore.release();
    }

    /**
     * Queues the results of a Hunt event for display.
     *
     * @param e event containing Hunt resolution data
     */
    @Override
    public void showDelta(HuntResolvedEvent e) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        e.foodGains().forEach((n, f) -> { if (f != 0) addStat(m, n, "food " + signed(f)); });
        e.ppGains().forEach((n, pp) -> { if (pp != 0) addStat(m, n, "pp " + signed(pp)); });
        enqueueEvent(buildEventBox("HUNT EVENT", m, "no additions"));
    }

    /**
     * Queues the results of a Sustenance event for display.
     *
     * @param e event containing Sustenance resolution data
     */
    @Override
    public void showDelta(SustenanceResolvedEvent e) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        e.foodLosses().forEach((n, f) -> { if (f != 0) addStat(m, n, "food " + signed(f)); });
        e.ppLosses().forEach((n, pp) -> { if (pp != 0) addStat(m, n, "pp " + signed(pp)); });
        enqueueEvent(buildEventBox("SUSTENANCE EVENT", m, "no losses"));
    }

    /**
     * Queues the results of a Cave Painting event for display.
     *
     * @param e event containing Cave Painting resolution data
     */
    @Override
    public void showDelta(CavePaintingResolvedEvent e) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        e.ppChanges().forEach((n, pp) -> { if (pp != 0) addStat(m, n, "pp " + signed(pp)); });
        enqueueEvent(buildEventBox("CAVE PAINTING EVENT", m, "no changes"));
    }

    /**
     * Queues the results of a Shamanic Ritual event for display.
     *
     * @param e event containing Shamanic Ritual resolution data
     */
    @Override
    public void showDelta(ShamanicRitualResolvedEvent e) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        e.winners().forEach((n, pp) -> addStat(m, n, "pp " + signed(pp)));
        e.losers().forEach((n, pp)  -> addStat(m, n, "pp " + signed(pp)));
        enqueueEvent(buildEventBox("SHAMANIC RITUAL EVENT", m, "no effects"));
    }

    /**
     * Adds an event box to the pending event display, merging it with existing boxes.
     *
     * @param box event box lines to enqueue
     */
    private void enqueueEvent(List<String> box) {
        // affianca questa box a quelle già in coda
        if (pendingEventBoxes.isEmpty()) {
            pendingEventBoxes.addAll(box);
        } else {
            List<String> merged = mergeSideBySide(pendingEventBoxes, box, 2);
            pendingEventBoxes.clear();
            pendingEventBoxes.addAll(merged);
        }
    }

    /**
     * Stores and optionally displays the available games received from the server.
     *
     * @param games available games to store
     * @param silent whether the list should be stored without being displayed
     */
    @Override
    public void showEntry(ArrayList<GameInfo> games, boolean silent) {
        this.availableGames = games != null ? games : new ArrayList<>();
        if (!silent) {
            printAvailableGames(true);   // con la riga "Write help..."
        } else {
            semaphore.release();
        }
    }

    /**
     * Displays the consequence of a player leaving the game.
     *
     * @param e event identifying the player who left
     */
    @Override
    public void showDelta(PlayerQuitEvent e) {
        boolean iQuit = e.nickname().equals(myNickname);

        String title = iQuit ? "YOU LEFT THE GAME" : "PLAYER LEFT THE GAME";
        String message = iQuit
                ? "You left the game."
                : "Player " + e.nickname() + " left the game.";

        String consequence = iQuit
                ? "You can now create or join another game."
                : "The game is over. You can now create or join another game.";

        List<String> lines = List.of(
                message,
                "",
                consequence
        );

        int longestLine = lines.stream()
                .mapToInt(String::length)
                .max()
                .orElse(0);

        int innerWidth = longestLine + 4;

        StringBuilder sb = new StringBuilder("\n");

        sb.append(boxTop(innerWidth)).append("\n");
        sb.append(boxCenter(title, innerWidth)).append("\n");
        sb.append(boxMid(innerWidth)).append("\n");

        for (String line : lines) {
            int rightPadding = innerWidth - 2 - line.length();

            sb.append("║  ")
                    .append(line)
                    .append(" ".repeat(rightPadding))
                    .append("║\n");
        }

        sb.append(boxBot(innerWidth)).append("\n");

        reader.printAbove(sb.toString());

        inLobby = true;
    }

    /**
     * Displays leaderboard entries for a specific player count.
     *
     * @param e event containing leaderboard data
     */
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

    /**
     * Closes the terminal and terminates the application after a lost server connection.
     */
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

    /**
     * Truncates a string and appends an ellipsis when it exceeds the specified length.
     *
     * @param value value to truncate
     * @param maxLength maximum output length
     * @return original or truncated value
     */
    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }

        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }

    /**
     * Centers text within a fixed-width string.
     *
     * @param text text to center
     * @param width target width
     * @return centered text padded with spaces
     */
    private String center(String text, int width) {
        int leftPadding = Math.max(0, (width - text.length()) / 2);
        int rightPadding = Math.max(0, width - text.length() - leftPadding);

        return " ".repeat(leftPadding)
                + text
                + " ".repeat(rightPadding);
    }

    /**
     * Stores and displays the complete current game-board state.
     *
     * @param upperRow upper card row state
     * @param lowerRow lower card row state
     * @param turnOrderTile turn-order tile state
     * @param offerTrack offer-track state
     * @param currentEra current game era
     * @param currentRound current round number
     * @param currentPlayer nickname of the active player
     * @param players current player states
     * @param era era associated with the next card
     */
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

        // upper row
        for (String l : renderCardRowLines("UPPER ROW", upperRow)) sb.append(l).append("\n");
        sb.append("\n");
        // turn order + offer track affiancati
        List<String> to  = renderTurnOrderLines(turnOrderTile);
        List<String> ot  = renderOfferTrackLines(offerTrack);
        sb.append(sideBySide(to, ot, 3));   // 3 spazi tra i due riquadri
        // lower row
        for (String l : renderCardRowLines("LOWER ROW", lowerRow)) sb.append(l).append("\n");
        sb.append("\n");

        sb.append(renderTribes(players));
        sb.append("\n");
        sb.append(renderGameState(currentEra, currentRound, currentPlayer, lastRequiredAction));
        sb.append("\n");

        reader.printAbove(sb.toString());
    }

    /**
     * Renders the current game-state panel.
     *
     * @param era current game era
     * @param round current round number
     * @param currentPlayer nickname of the active player
     * @param requiredAction action currently required by the game
     * @return formatted game-state panel
     */
    private String renderGameState(Era era, int round, String currentPlayer, String requiredAction) {
        int w = 44;
        StringBuilder sb = new StringBuilder();
        sb.append(boxTop(w)).append("\n");
        sb.append(boxCenter("GAME STATE", w)).append("\n");
        sb.append(boxMid(w)).append("\n");
        sb.append(boxLeft("  Era:            " + era, w)).append("\n");
        sb.append(boxLeft("  Round:          " + round, w)).append("\n");
        sb.append(boxLeft("  Current player: " + currentPlayer, w)).append("\n");
        if (requiredAction != null && !requiredAction.isBlank())
            sb.append(boxLeft("  Action:         " + requiredAction, w)).append("\n");
        sb.append(boxBot(w)).append("\n");
        return sb.toString();
    }
    /**
     * Renders a card row as formatted terminal lines.
     *
     * @param title title of the card row
     * @param row card row to render
     * @return formatted terminal lines for the row
     */
    private List<String> renderCardRowLines(String title, ClientCardRow row) {
        int colW = COL;

        List<ClientCardRow.ClientEventRow> events      = row.getEvents();
        List<ClientCardRow.ClientEventRow> sustenances = row.getSustenances();
        List<ClientCardRow.ClientCharacter> chars      = row.getCharacters();
        List<ClientBuilding> buildings                 = row.getBuildings();

        StringBuilder r1 = new StringBuilder(" ");
        StringBuilder r2 = new StringBuilder(" ");
        StringBuilder r3 = new StringBuilder(" ");
        StringBuilder r4 = new StringBuilder(" ");
        StringBuilder r5 = new StringBuilder(" ");

        for (var e : events) {
            r1.append(padCell("EVENT", colW));
            r2.append(padCell(e.getEventType(), colW));
            r3.append(padCell("id:" + e.getId(), colW));
            String[] lines = e.getCliDetails().split("\n", 2);
            r4.append(padCell(lines[0], colW));
            r5.append(padCell(lines.length > 1 ? lines[1] : "", colW));
        }
        for (var s : sustenances) {
            r1.append(padCell("EVENT", colW));
            r2.append(padCell("Sustenance", colW));
            r3.append(padCell("id:" + s.getId(), colW));
            r4.append(padCell(s.getCliDetails(), colW));
            r5.append(padCell("", colW));
        }
        for (var c : chars) {
            r1.append(padCell("CHARACTER", colW));
            r2.append(padCell(c.getCharacterType(), colW));
            r3.append(padCell("era:" + c.getEra() + " id:" + c.getId(), colW));
            String[] lines = c.getCliDetails().split("\n", 2);
            r4.append(padCell(lines[0], colW));
            r5.append(padCell(lines.length > 1 ? lines[1] : "", colW));
        }
        for (var b : buildings) {
            r1.append(padCell("BUILDING", colW));
            r2.append(padCell(b.getAcronym(), colW));
            r3.append(padCell("era:" + b.getEra() + " id:" + b.getId(), colW));
            r4.append(padCell("food cost:" + b.getFoodCost(), colW));
            r5.append(padCell("endGamePP:" + b.getPP(), colW));
        }

        int count = events.size() + sustenances.size() + chars.size() + buildings.size();
        int inner = Math.max(1 + colW * count, title.length() + 4);

        List<String> lines = new ArrayList<>();
        lines.add(boxTop(inner));
        lines.add(boxCenter(title, inner));
        lines.add(boxMid(inner));
        lines.add(boxLeft(r1.toString(), inner));
        lines.add(boxLeft(r2.toString(), inner));
        lines.add(boxLeft(r3.toString(), inner));
        lines.add(boxLeft(r4.toString(), inner));
        lines.add(boxLeft(r5.toString(), inner));
        lines.add(boxBot(inner));
        return lines;
    }
    /**
     * Renders the offer track as formatted terminal lines.
     *
     * @param tiles offer tiles to render
     * @return formatted terminal lines for the offer track
     */
    private List<String> renderOfferTrackLines(List<ClientOfferTile> tiles) {
        int colW = 14;

        // ogni riga inizia con " " come fa rowLine() per la turn order
        StringBuilder id     = new StringBuilder(" ");
        StringBuilder player = new StringBuilder(" ");
        StringBuilder food   = new StringBuilder(" ");
        StringBuilder up     = new StringBuilder(" ");
        StringBuilder down   = new StringBuilder(" ");

        for (ClientOfferTile t : tiles) {
            id.append(padCell(String.valueOf(t.getId()), colW));
            player.append(padCell(t.isBusy() ? t.getPlayer().getNickname() : "free", colW));
            food.append(padCell(t.isHam() ? "HAM" : "—", colW));
            up.append(padCell("↑" + t.getNumUpArrows() + " r" + t.getRemainingPicks(true), colW));
            down.append(padCell("↓" + t.getNumDownArrows() + " r" + t.getRemainingPicks(false), colW));
        }

        int inner = 1 + colW * tiles.size();   // +1 per lo spazio iniziale

        List<String> lines = new ArrayList<>();
        lines.add(boxTop(inner));
        lines.add(boxCenter("OFFER TRACK", inner));
        lines.add(boxMid(inner));
        lines.add(boxLeft(id.toString(), inner));
        lines.add(boxLeft(player.toString(), inner));
        lines.add(boxLeft(food.toString(), inner));
        lines.add(boxLeft(up.toString(), inner));
        lines.add(boxLeft(down.toString(), inner));
        lines.add(boxBot(inner));
        return lines;
    }

    /**
     * Formats a string as a fixed-width cell, truncating it when necessary.
     *
     * @param s text to format
     * @param width target cell width
     * @return fixed-width cell text
     */
    private String padCell(String s, int width) {
        if (s == null) s = "";
        if (s.length() >= width) return s.substring(0, width - 1) + " ";
        return String.format("%-" + width + "s", s);
    }
    /**
     * Renders the turn order as formatted terminal lines.
     *
     * @param slots turn-order slots to render
     * @return formatted terminal lines for the turn order
     */
    private List<String> renderTurnOrderLines(List<ClientTurnOrderSlot> slots) {
        String[] headers = {"SLOT", "PLAYER", "FOOD", "PP"};
        List<String[]> rows = new ArrayList<>();
        int pos = 1;
        for (ClientTurnOrderSlot slot : slots) {
            rows.add(new String[]{
                    String.valueOf(pos++),
                    slot.isBusy() ? slot.getPlayer().getNickname() : "—",
                    String.valueOf(slot.getFood()),
                    String.valueOf(slot.getPP())
            });
        }
        int[] w = colWidths(headers, rows);
        int inner = innerWidth(w);

        List<String> lines = new ArrayList<>();
        lines.add(boxTop(inner));
        lines.add(boxCenter("TURN ORDER", inner));
        lines.add(boxMid(inner));
        lines.add(boxLeft(rowLine(headers, w), inner));
        lines.add(boxMid(inner));
        for (String[] row : rows)
            lines.add(boxLeft(rowLine(row, w), inner));
        lines.add(boxBot(inner));
        return lines;
    }
    /**
     * Combines two groups of formatted lines horizontally.
     *
     * @param left lines displayed on the left
     * @param right lines displayed on the right
     * @param gap number of spaces between the two groups
     * @return combined formatted lines
     */
    private String sideBySide(List<String> left, List<String> right, int gap) {
        // larghezza del blocco sinistro (le righe hanno tutte la stessa lunghezza)
        int leftW = left.stream().mapToInt(String::length).max().orElse(0);
        int rows = Math.max(left.size(), right.size());
        String spacer = " ".repeat(gap);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            String l = i < left.size()  ? left.get(i)  : " ".repeat(leftW);
            String r = i < right.size() ? right.get(i) : "";
            // pad della riga sinistra a leftW (se più corta)
            if (l.length() < leftW) l = l + " ".repeat(leftW - l.length());
            sb.append(l).append(spacer).append(r).append("\n");
        }
        return sb.toString();
    }
    /**
     * Renders the players' tribe information as a formatted terminal panel.
     *
     * @param players players whose tribes are rendered
     * @return formatted tribe panel
     */
    private String renderTribes(List<ClientPlayer> players) {
        // contenuti delle celle, calcolati prima per misurare le larghezze
        // header
        String hNick = "NICKNAME", hFood = "FOOD", hPP = "PP",
                hHun = "HUNTERS", hGat = "GATHERERS", hArt = "ARTISTS",
                hSha = "SHAMANS", hInv = "INVENTORS", hBld = "BUILDERS";

        // costruisco le celle di ogni giocatore
        List<String[]> rows = new ArrayList<>();
        for (ClientPlayer p : players) {
            ClientPlayer.ClientTribe t = p.getTribe();

            // icone inventor (i simboli posseduti)
            int[] iconCounts = t.getInventorIconCounts();
            List<String> ownedIcons = new ArrayList<>();
            for (int i = 0; i < iconCounts.length; i++)
                if (iconCounts[i] > 0) ownedIcons.add(InventorIconType.fromId(i).getSymbol());
            String invCell = t.getInventorCount() + " [" + String.join(" ", ownedIcons) + "]";

            // ── cella building: acronimi separati da spazio, "—" se nessuno ──
            String bldCell;
            if (t.getBuildings().isEmpty()) {
                bldCell = "—";
            } else {
                List<String> acrs = new ArrayList<>();
                for (ClientBuilding b : t.getBuildings())
                    acrs.add(b.getAcronym());
                bldCell = String.join(" ", acrs);
            }

            rows.add(new String[]{
                    p.getNickname(),
                    String.valueOf(p.getFood()),
                    String.valueOf(p.getPP()),
                    String.valueOf(t.getHunterCount()),
                    String.valueOf(t.getGathererCount()),
                    String.valueOf(t.getArtistCount()),
                    t.getShamanCount() + " (" + t.getShamanStars() + "★)",
                    invCell,
                    t.getBuilderCount() + " (d" + t.getBuildersDiscount() + ")",
                    bldCell
            });
        }

        // larghezza di ogni colonna = max tra header e contenuti
        String[] headers = {hNick, hFood, hPP, hHun, hGat, hArt, hSha, hInv, hBld, "BUILDINGS"};
        int[] w = colWidths(headers, rows);

        // inner width = somma colonne + separatori " │ " tra le colonne + padding ai bordi
        // ogni colonna ha 1 spazio prima e 1 dopo, separate da │
        int inner = innerWidth(w);

        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append(boxTop(inner)).append("\n");
        sb.append(boxCenter("PLAYERS' TRIBES", inner)).append("\n");
        sb.append(boxMid(inner)).append("\n");
        sb.append(boxLeft(rowLine(headers, w), inner)).append("\n");
        sb.append(boxMid(inner)).append("\n");

        for (String[] row : rows)
            sb.append(boxLeft(rowLine(row, w), inner)).append("\n");

        sb.append(boxBot(inner)).append("\n");
        return sb.toString();
    }

    /**
     * Composes a formatted table row from cells with specified column widths.
     *
     * @param cells cell values to format
     * @param w widths associated with the cells
     * @return formatted table row
     */
    private String rowLine(String[] cells, int[] w) {
        StringBuilder sb = new StringBuilder(" ");
        for (int c = 0; c < cells.length; c++) {
            sb.append(String.format("%-" + w[c] + "s", cells[c]));
            sb.append(" ");
            if (c < cells.length - 1) sb.append("│");
        }
        return sb.toString();
    }

    /**
     * Computes the width required for each table column.
     *
     * @param headers column headers
     * @param rows table rows
     * @return widths required by the table columns
     */
    private int[] colWidths(String[] headers, List<String[]> rows) {
        int[] w = new int[headers.length];
        for (int c = 0; c < headers.length; c++) {
            w[c] = headers[c].length();
            for (String[] row : rows)
                w[c] = Math.max(w[c], row[c].length());
        }
        return w;
    }

    /**
     * Computes the internal width of a framed table.
     *
     * @param w table column widths
     * @return internal frame width
     */
    private int innerWidth(int[] w) {
        int inner = 1;                          // spazio iniziale
        for (int width : w) inner += width + 1; // colonna + spazio dopo
        inner += w.length - 1;                  // separatori │
        return inner;
    }

    /**
     * Builds the top border of a framed terminal box.
     *
     * @param innerWidth internal box width
     * @return formatted top border
     */
    private String boxTop(int innerWidth) {
        return "╔" + "═".repeat(innerWidth) + "╗";
    }
    /**
     * Builds a middle separator border for a framed terminal box.
     *
     * @param innerWidth internal box width
     * @return formatted middle border
     */
    private String boxMid(int innerWidth) {
        return "╠" + "═".repeat(innerWidth) + "╣";
    }
    /**
     * Builds the bottom border of a framed terminal box.
     *
     * @param innerWidth internal box width
     * @return formatted bottom border
     */
    private String boxBot(int innerWidth) {
        return "╚" + "═".repeat(innerWidth) + "╝";
    }

    /**
     * Builds a left-aligned content line inside a framed terminal box.
     *
     * @param content content to display
     * @param innerWidth internal box width
     * @return formatted left-aligned box line
     */
    private String boxLeft(String content, int innerWidth) {
        String c = content == null ? "" : content;
        if (c.length() > innerWidth) c = c.substring(0, innerWidth);
        return "║" + c + " ".repeat(innerWidth - c.length()) + "║";
    }

    /**
     * Builds a centered content line inside a framed terminal box.
     *
     * @param content content to display
     * @param innerWidth internal box width
     * @return formatted centered box line
     */
    private String boxCenter(String content, int innerWidth) {
        return "║" + center(content, innerWidth) + "║";
    }

    /**
     * Builds the formatted lines of an event-summary box.
     *
     * @param title event title
     * @param perPlayer event statistics grouped by player
     * @param emptyMessage message displayed when no statistics are present
     * @return formatted event box lines
     */
    private List<String> buildEventBox(String title, Map<String, List<String>> perPlayer, String emptyMessage) {
        Map<String, List<String>> filtered = new LinkedHashMap<>();
        perPlayer.forEach((nick, stats) -> {
            if (stats != null && !stats.isEmpty()) filtered.put(nick, stats);
        });

        List<String> contentRows = new ArrayList<>();
        if (filtered.isEmpty()) {
            contentRows.add("  " + emptyMessage);
        } else {
            filtered.forEach((nick, stats) ->
                    contentRows.add("  " + nick + ":  " + String.join("   ", stats)));
        }

        int inner = title.length() + 4;
        for (String r : contentRows) inner = Math.max(inner, r.length() + 2);

        List<String> lines = new ArrayList<>();
        lines.add(boxTop(inner));
        lines.add(boxCenter(title, inner));
        lines.add(boxMid(inner));
        for (String r : contentRows) lines.add(boxLeft(r, inner));
        lines.add(boxBot(inner));
        return lines;
    }

    /**
     * Adds a formatted statistic entry to the collection associated with a player.
     *
     * @param m map collecting statistics by player
     * @param player player receiving the statistic entry
     * @param stat formatted statistic to add
     */
    private void addStat(Map<String, List<String>> m, String player, String stat) {
        m.computeIfAbsent(player, k -> new ArrayList<>()).add(stat);
    }
    /**
     * Formats an integer with an explicit plus sign when it is positive.
     *
     * @param v value to format
     * @return formatted signed value
     */
    private String signed(int v) { return (v > 0 ? "+" : "") + v; }

    /**
     * Merges two groups of formatted lines horizontally into a line list.
     *
     * @param left lines displayed on the left
     * @param right lines displayed on the right
     * @param gap number of spaces between the two groups
     * @return merged formatted lines
     */
    private List<String> mergeSideBySide(List<String> left, List<String> right, int gap) {
        int leftW = left.stream().mapToInt(String::length).max().orElse(0);
        int rows = Math.max(left.size(), right.size());
        String spacer = " ".repeat(gap);
        List<String> out = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            String l = i < left.size()  ? left.get(i)  : "";
            String r = i < right.size() ? right.get(i) : "";
            if (l.length() < leftW) l = l + " ".repeat(leftW - l.length());
            out.add(l + spacer + r);
        }
        return out;
    }

}