package it.polimi.ingsw.is26am41.View;
import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;

import java.rmi.RemoteException;
import java.util.Arrays;
import java.util.Scanner;
import java.util.concurrent.Semaphore;

public class CLIView extends ViewInterface{

    private final Semaphore semaphore = new Semaphore(0);

    public CLIView(ClientActionsInterface client) {
        super(client);
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter command:");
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
                    System.out.println("totem chosen");
                    try {
                        client.createGame(numPlayers, nickname, totem);
                        //semaphore.acquire();
                    } catch (RemoteException e) {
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
                    char tileId = scanner.nextLine().trim().charAt(0);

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
    public void onUpdate(String s){
        System.out.println("game updated");
        System.out.print("> ");
        semaphore.release();
    }

    @Override
    public void onError(GameException e) {
        System.out.println(e.getMessage());
        System.out.print("> ");
        semaphore.release();
    }
}