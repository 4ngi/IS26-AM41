package it.polimi.ingsw.is26am41.View;
import it.polimi.ingsw.is26am41.Client.CModel.*;
import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Semaphore;

public class CLIView extends ViewInterface{

    private final Semaphore semaphore = new Semaphore(0);

    // cost for printing
    private static final int COL = 16;        // larghezza di ogni colonna carta
    private static final int LEFT_WIDTH = 36; // risposta al punto 3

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
                    int cardId = scanner.nextInt();
                    scanner.nextLine();

                    System.out.println("Upper row? (true/false):");
                    System.out.print("> ");
                    boolean isUpperRow = scanner.nextBoolean();
                    scanner.nextLine();

                    try {
                        client.pickCard(cardId, isUpperRow);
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
        System.out.println("**** New Update **** <");
        System.out.println("Current player is now " +e.nextPlayerNickname());
        System.out.print("> ");
    }

    @Override
    public void showDelta(ScoreUpdatedEvent e) {
        System.out.println("**** New Update **** <");
        System.out.println("FINAL SCORES:");
        e.scores().forEach((nickname, pp) ->
                System.out.println(nickname + " -> prestige points: " + pp)
        );
        System.out.print("> ");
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

    // ── Board ────────────────────────────────────────────────────────────────
    @Override
    public void showBoard(ClientCardRow upperRow, ClientCardRow lowerRow,
                           List<ClientTurnOrderSlot> turnOrderTile,
                           List<ClientOfferTile> offerTrack) {
        System.out.println();
        int next = printCardRow(upperRow, 1);
        System.out.println("─".repeat(90));
        printMiddleSection(turnOrderTile, offerTrack);
        System.out.println("─".repeat(90));
        printCardRow(lowerRow, next);
        System.out.println();
    }

    private int printCardRow(ClientCardRow row, int start) {
        List<ClientCardRow.ClientEventRow> events      = row.getEvents();
        List<ClientCardRow.ClientEventRow> sustenances = row.getSustenances();
        List<ClientCardRow.ClientCharacter> chars      = row.getCharacters();
        List<ClientBuilding> buildings                 = row.getBuildings();

        StringBuilder r1 = new StringBuilder(), r2 = new StringBuilder(), r3 = new StringBuilder();
        StringBuilder r4 = new StringBuilder(); // ← riga ID

        // eventi: non numerati, header "EVENT" per tutti
        for (var e : events) {
            r1.append(pad("EVENT", COL));
            r2.append(pad(e.getEventType(), COL));
            r3.append(pad("pp+" + e.getPPWinner() + "/pp-" + e.getPPLoser(), COL));
            r4.append(pad("id:" + e.getId(), COL)); // ← id
        }
        for (var s : sustenances) {
            r1.append(pad("EVENT",      COL));
            r2.append(pad("Sustenance", COL));
            r3.append(pad("pp+" + s.getPPWinner() + "/pp-" + s.getPPLoser(), COL));
            r4.append(pad("id:" + s.getId(), COL)); // ← id
        }

        // characters e buildings: unico contatore continuo
        int i = start;
        for (var c : chars) {
            r1.append(pad(i + ".CHARACTER", COL));
            r2.append(pad(c.getCharacterType(),  COL));
            r3.append(pad("era:" + c.getEra()+ " " + c.getCliDetails(), COL));
            r4.append(pad("id:" + c.getId(), COL)); // ← id
            i++;
        }
        for (var b : buildings) {
            r1.append(pad(i + ".BUILDING",                        COL));
            r2.append(pad("era:" + b.getEra(),                    COL));
            r3.append(pad("food:" + b.getFoodCost() + " pp:" + b.getPP(), COL));
            r4.append(pad("id:" + b.getId(), COL)); // ← id
            i++;
        }

        System.out.println(r1);
        System.out.println(r2);
        System.out.println(r3);
        System.out.println(r4); // ← id
        System.out.println();

        return i;
    }

    private void printMiddleSection(List<ClientTurnOrderSlot> turnOrderTile,
                                    List<ClientOfferTile> offerTrack) {
        List<String> left  = buildTurnOrderLines(turnOrderTile);
        List<String> right = buildOfferTrackLines(offerTrack);
        int rows = Math.max(left.size(), right.size());
        for (int i = 0; i < rows; i++) {
            String l = i < left.size()  ? left.get(i) : "";
            String r = i < right.size() ? right.get(i) : "";
            System.out.printf("%-" + LEFT_WIDTH + "s  %s%n", l, r);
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
}