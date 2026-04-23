package it.polimi.ingsw.is26am41.View;
import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;

import java.rmi.RemoteException;
import java.util.Arrays;
import java.util.Scanner;

public class CLIView extends ViewInterface{

    public CLIView(ClientActionsInterface client) {
        super(client);
    }

    @Override
    public void run() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("> ");
            String command = scanner.nextLine().trim();
            switch (command) {
                case "create game" -> {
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
                    System.out.print("totem chosen");
                    try {
                        client.createGame(numPlayers, nickname, totem);
                    } catch (CreateGameException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (RemoteException e) {
                        System.out.println("Connection error.");
                    }
                }

                case "join game" -> {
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
                    } catch (JoinGameException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (RemoteException e) {
                        System.out.println("Connection error.");
                    } catch (GameNotFoundException e){
                        System.out.println("Error: " + e.getMessage());
                    } catch (PlayerNotFoundException e){
                        System.out.println("Error: " + e.getMessage());
                    }

                }

                case "place totem" -> {
                    System.out.println("Enter tile ID:");
                    System.out.print("> ");
                    char tileId = scanner.nextLine().trim().charAt(0);

                    try {
                        client.placeTotem(tileId);
                    } catch (PlaceTotemException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (RemoteException e) {
                        System.out.println("Connection error.");
                    } catch (GameNotFoundException e){
                        System.out.println("Error: " + e.getMessage());
                    } catch (PlayerNotFoundException e){
                        System.out.println("Error: " + e.getMessage());
                    }
                }

                case "pick card" -> {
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
                    } catch (PickCardException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (RemoteException e) {
                        System.out.println("Connection error.");
                    } catch (GameNotFoundException e){
                        System.out.println("Error: " + e.getMessage());
                    } catch (PlayerNotFoundException e){
                        System.out.println("Error: " + e.getMessage());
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
    public void update() {
        System.out.println("[Game updated]");
    }
}