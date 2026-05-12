package it.polimi.ingsw.is26am41.Network.Client;

import it.polimi.ingsw.is26am41.Network.Client.CModel.ClientModel;
import it.polimi.ingsw.is26am41.View.CLIView;
import it.polimi.ingsw.is26am41.View.GUIView;
import it.polimi.ingsw.is26am41.View.ViewInterface;

import java.util.InputMismatchException;
import java.util.Scanner;

public class ClientApp {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String serverIP = args.length > 0 ? args[0] : "localhost";
        String clientIP = args.length > 1 ? args[1] : "localhost";
        ClientModel model = new ClientModel();

        // Choose network technology
        ClientActionsInterface client = null;
        while (client == null) {
            System.out.println("Select technology: [1] RMI  [2] Socket");
            try {
                int networkChoice = Integer.parseInt(scanner.nextLine().trim());
                client = switch (networkChoice) {
                    case 1 -> {
                        try {
                            yield RmiClient.connect(serverIP, clientIP, model);
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                            yield null;
                        }
                    }
                    case 2 -> {
                        try {
                            yield SocketClient.connect(serverIP, model);
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                            yield null;
                        }
                    }

                    default -> {
                        System.out.println("Invalid choice, try again.");
                        yield null;
                    }
                };
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice, try again.");
            }
        }

// Choose view
        ViewInterface view = null;
        while (view == null) {
            System.out.println("Select interface: [1] CLI  [2] GUI");
            try {
                int viewChoice = Integer.parseInt(scanner.nextLine().trim());
                view = switch (viewChoice) {
                    case 1 -> new CLIView(client);
                    case 2 -> new GUIView(client);
                    default -> {
                        System.out.println("Invalid choice, try again.");
                        yield null;
                    }
                };
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice, try again.");
            }
        }

        model.registerObserver(view);
        client.showGames();
        view.run();
    }
}
