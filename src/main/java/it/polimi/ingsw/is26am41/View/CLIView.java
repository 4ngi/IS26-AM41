package it.polimi.ingsw.is26am41.View;
import it.polimi.ingsw.is26am41.Network.Client.CModel.*;
import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;

import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.Semaphore;

public class CLIView extends ViewInterface{

    private final Semaphore semaphore = new Semaphore(0);

    private String myNickname; // for different views
    // cost for printing
    private static final int COL = 16;        // larghezza di ogni colonna carta
    private static final int LEFT_WIDTH = 36;
    private static final int TOTAL_WIDTH = 90;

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
                        numPlayers = scanner.nextInt();
                        scanner.nextLine();
                        if (numPlayers < 2 || numPlayers > 5)
                            System.out.println("Number of players must be between 2 and 5.");
                    }

                    System.out.println("Enter your nickname:");
                    System.out.print("> ");
                    String nickname = scanner.nextLine().trim();
                    myNickname = nickname;

                    Totem totem = askTotem(scanner);
                    try {
                        client.createGame(numPlayers, nickname, totem);
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println(e.getMessage());
                    }
                }

                case "join_game" -> {
                    System.out.println("Enter game ID:");
                    System.out.print("> ");
                    int gameId = scanner.nextInt();
                    scanner.nextLine();

                    System.out.println("Enter your nickname:");
                    System.out.print("> ");
                    String nickname = scanner.nextLine().trim();
                    myNickname = nickname;

                    Totem totem = askTotem(scanner);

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
                    char tileId = Character.toUpperCase(scanner.nextLine().trim().charAt(0));
                    try {
                        client.placeTotem(tileId);
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println("Connection error.");
                    }
                }

                case "pick_card" -> {
                    System.out.println("Enter card ID:");
                    System.out.print("> ");
                    int cardId = Integer.parseInt(scanner.nextLine().trim());

                    try {
                        client.pickCard(cardId);
                        semaphore.acquire();
                    } catch (RemoteException | InterruptedException e) {
                        System.out.println("Connection error.");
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

    // metodo helper per non ripetere la logica del totem
    private Totem askTotem(Scanner scanner) {
        Totem totem = null;
        while (totem == null) {
            System.out.println("Choose your totem " + Arrays.toString(Totem.values()) + ":");
            System.out.print("> ");

            String totemInput = scanner.nextLine().trim().toUpperCase();
            try {
                totem = Totem.valueOf(totemInput);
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
        System.out.println("Required action: place totem");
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
                + e.cardsAcquired().cardId() + ".");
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
        System.out.println("**** Turn  Changed! **** <");
        System.out.println("Current player is now " +e.nextPlayerNickname());
        System.out.println("Required action: " + e.requiredAction());
        System.out.print("> ");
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
        System.out.print("> ");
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

    // ── Board ────────────────────────────────────────────────────────────────
    @Override
    public void showBoard(ClientCardRow upperRow, ClientCardRow lowerRow,
                          List<ClientTurnOrderSlot> turnOrderTile,
                          List<ClientOfferTile> offerTrack,
                          Era currentEra, int currentRound, String currentPlayer,
                          List<ClientPlayer> players) {
        System.out.println();
        System.out.println("Current era: " + currentEra);
        System.out.println("Current round: " + currentRound);
        System.out.println();
        int next = printCardRow(upperRow, 1);
        System.out.println("─".repeat(TOTAL_WIDTH));
        printMiddleSection(turnOrderTile, offerTrack, players);
        System.out.println("─".repeat(TOTAL_WIDTH));
        printCardRow(lowerRow, next);
        System.out.println();
        //
        if (currentPlayer.equals(myNickname)) {
            //TODO enter a command è un po generico
            System.out.println("It's your turn! Enter a command:");
        } else {
            System.out.println("Waiting for " + currentPlayer + "'s move...");
        }
        System.out.println();
    }

    @Override
    public void showDelta(SkippedExtraPickEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("Player " + e.nickname() + " skipped their extra pick");
    }

    @Override
    public void showEntry(ArrayList<GameInfo> games) {
        if (games == null || games.isEmpty()) {
            System.out.println("No games available yet. Start the first one!");
            return;
        }

        games.sort(Comparator.comparingInt(GameInfo::gameId));

        System.out.println("Available games:");
        System.out.println("Game ID | Players");
        System.out.println("-----------------");

        for (GameInfo game : games) {
            System.out.printf(
                    "%-7d | %d/%d%n",
                    game.gameId(),
                    game.currentPlayers(),
                    game.finalPlayers()
            );
        }
    }

    private int printCardRow(ClientCardRow row, int start) {
        List<ClientCardRow.ClientEventRow> events      = row.getEvents();
        List<ClientCardRow.ClientEventRow> sustenances = row.getSustenances();
        List<ClientCardRow.ClientCharacter> chars      = row.getCharacters();
        List<ClientBuilding> buildings                 = row.getBuildings();

        StringBuilder r1 = new StringBuilder(), r2 = new StringBuilder(), r3 = new StringBuilder();
        StringBuilder r4 = new StringBuilder();

        // eventi: non numerati, header "EVENT" per tutti
        for (var e : events) {
            r1.append(pad("EVENT", COL));
            r2.append(pad(e.getEventType(), COL));
            r3.append(pad("id:" + e.getId(), COL));
            r4.append(pad(e.getCliDetails(), COL));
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
            r4.append(pad(c.getCliDetails(), COL));
            i++;
        }
        for (var b : buildings) {
            r1.append(pad(i + ".BUILDING", COL));
            r2.append(pad("era:" + b.getEra()+ " id:" + b.getId(), COL));
            r3.append(pad("food cost:" + b.getFoodCost() + " pp:" + b.getPP(), COL));
            i++;
        }

        System.out.println(r1);
        System.out.println(r2);
        System.out.println(r3);
        System.out.println(r4);
        System.out.println();

        return i;
    }

    private void printMiddleSection(List<ClientTurnOrderSlot> turnOrderTile,
                                    List<ClientOfferTile> offerTrack,
                                    List<ClientPlayer> players) {
        List<String> left   = buildTurnOrderLines(turnOrderTile);
        List<String> middle = buildOfferTrackLines(offerTrack);
        List<String> right  = buildTribesLines(players);

        int rows = Math.max(left.size(), Math.max(middle.size(), right.size()));
        for (int i = 0; i < rows; i++) {
            String l = i < left.size()   ? left.get(i)   : "";
            String m = i < middle.size() ? middle.get(i) : "";
            String r = i < right.size()  ? right.get(i)  : "";
            System.out.printf("%-" + LEFT_WIDTH + "s  %-" + (COL * 3) + "s  %s%n", l, m, r);
        }
    }

    private List<String> buildTribesLines(List<ClientPlayer> players) {
        List<String> lines = new ArrayList<>();
        lines.add("PLAYERS' TRIBES");
        lines.add("─".repeat(60));

        // costruisce le righe per ogni giocatore
        List<List<String>> playerBlocks = new ArrayList<>();
        for (ClientPlayer p : players) {
            ClientPlayer.ClientTribe t = p.getTribe();
            List<String> block = new ArrayList<>();
            block.add(p.getNickname() + "  food:" + p.getFood() + "  pp:" + p.getPP());
            block.add("  shamans:" + t.getShamanCount() + " stars:" + t.getShamanStars());
            block.add("  gatherers:" + t.getGathererCount());
            block.add("  hunters:" + t.getHunterCount());
            block.add("  inventors:" + t.getInventorCount() + " icons:" + t.getDistinctInventorIconCount());
            block.add("  builders:" + t.getBuilderCount() + " disc:" + t.getBuildersDiscount());
            block.add("  artists:" + t.getArtistCount());
            block.add("");
            playerBlocks.add(block);
        }

        // stampa a coppie: due giocatori per riga
        int TRIBE_COL = 32;
        for (int i = 0; i < playerBlocks.size(); i += 2) {
            List<String> left = playerBlocks.get(i);
            List<String> right = (i + 1 < playerBlocks.size()) ? playerBlocks.get(i + 1) : new ArrayList<>();
            int rows = Math.max(left.size(), right.size());
            for (int r = 0; r < rows; r++) {
                String l = r < left.size()  ? left.get(r)  : "";
                String ri = r < right.size() ? right.get(r) : "";
                lines.add(String.format("%-" + TRIBE_COL + "s  %s", l, ri));
            }
        }

        return lines;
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
}