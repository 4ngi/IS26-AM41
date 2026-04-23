package it.polimi.ingsw.is26am41.Client;

import it.polimi.ingsw.is26am41.Client.CModel.ClientModel;
import it.polimi.ingsw.is26am41.Client.RMI.RmiClient;
import it.polimi.ingsw.is26am41.Client.Socket.SocketClient;
import it.polimi.ingsw.is26am41.View.CLIView;
import it.polimi.ingsw.is26am41.View.GUIView;
import it.polimi.ingsw.is26am41.View.ViewInterface;

import java.util.Scanner;

public class ClientApp {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String host = args[0];

        // Choose network technology
        System.out.println("Select technology: [1] RMI  [2] Socket");
        int networkChoice = scanner.nextInt();

        ClientModel model = new ClientModel();

        ClientActionsInterface client = switch (networkChoice) {
            case 1 -> RmiClient.connect(host, model);
            case 2 -> SocketClient.connect(host, model);
            default -> throw new IllegalArgumentException("Invalid technology: " + networkChoice);
        };

        // Choose view
        System.out.println("Select interface: [1] CLI  [2] GUI");
        int viewChoice = scanner.nextInt();

        ViewInterface view = switch (viewChoice) {
            case 1 -> new CLIView(client);
            case 2 -> new GUIView(client);
            default -> throw new IllegalArgumentException("Invalid view: " + viewChoice);
        };

        model.registerObserver(view);
        view.run();
    }
}
