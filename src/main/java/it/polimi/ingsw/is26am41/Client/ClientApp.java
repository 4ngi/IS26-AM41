package it.polimi.ingsw.is26am41.Client;

import it.polimi.ingsw.is26am41.Client.CModel.ClientModel;
import it.polimi.ingsw.is26am41.Client.RMI.RmiClient;
import it.polimi.ingsw.is26am41.Client.Socket.SocketClient;
import it.polimi.ingsw.is26am41.View.CLIView;
import it.polimi.ingsw.is26am41.View.GUIView;
import it.polimi.ingsw.is26am41.View.ViewInterface;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class ClientApp {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String host = args[0];

        ClientModel model = new ClientModel();

        // Choose network technology
        ClientActionsInterface client = null;
        while (client == null) {
            System.out.println("Select technology: [1] RMI  [2] Socket");

            try {
                int networkChoice = scanner.nextInt();
                client = switch (networkChoice) {
                    case 1 -> {
                        try{
                            yield RmiClient.connect(host, model);
                        }catch (Exception e){
                            System.out.println(e.getMessage());
                            yield null;
                        }
                    }
                    case 2 -> {
                        yield SocketClient.connect(host, model);

                    }

                    default -> {
                        System.out.println("Invalid choice, try again.");
                        yield null;
                    }
                };
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Invalid choice, try again");
            }
        }

        // Choose view
        ViewInterface view = null;
        while (view == null) {
            System.out.println("Select interface: [1] CLI  [2] GUI");
            try{
                int viewChoice = scanner.nextInt();
                view = switch (viewChoice) {
                    case 1 -> new CLIView(client);
                    case 2 -> new GUIView(client);
                    default -> {
                        System.out.println("Invalid choice, try again.");
                        yield null;
                    }
                };
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Invalid choice, try again");
            }
        }

        model.registerObserver(view);
        view.run();
    }
}
