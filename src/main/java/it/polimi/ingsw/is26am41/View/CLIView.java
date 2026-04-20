package it.polimi.ingsw.is26am41.View;
import it.polimi.ingsw.is26am41.Client.ClientActionsInterface;

import java.rmi.RemoteException;
import java.util.Scanner;

public class CLIView extends ViewInterface {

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
                        scanner.nextLine(); // consume newline
                        if (numPlayers < 2 || numPlayers > 5)
                            System.out.println("Must be between 2 and 5.");
                    }

                    System.out.println("Enter your nickname:");
                    System.out.print("> ");
                    String nickname = scanner.nextLine().trim();

                    try {
                        client.createGame(numPlayers, nickname);
                    } catch (RemoteException e) {
                        //da gestire
                    }
                }
                default -> System.out.println("Unknown command: " + command);
            }
        }
    }

    @Override
    public void update() {
    }
}
