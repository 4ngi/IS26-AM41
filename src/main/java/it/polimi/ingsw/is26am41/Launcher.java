package it.polimi.ingsw.is26am41;

import it.polimi.ingsw.is26am41.Network.Client.ClientApp;
import it.polimi.ingsw.is26am41.Network.Server.Server;

public class Launcher {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Uso:");
            System.out.println("  java -jar mesos.jar server [serverIP]");
            System.out.println("  java -jar mesos.jar client [serverIP] [clientIP]");
            return;
        }
        switch (args[0]) {
            case "server" -> {
                // passa args[1] come hostname se presente, altrimenti Server usa "localhost"
                String[] serverArgs = args.length > 1 ? new String[]{args[1]} : new String[]{};
                Server.main(serverArgs);
            }
            case "client" -> {
                // passa serverIP e clientIP se presenti
                String[] clientArgs = args.length > 2
                        ? new String[]{args[1], args[2]}
                        : args.length > 1
                        ? new String[]{args[1]}
                        : new String[]{};
                ClientApp.main(clientArgs);
            }
            default -> System.out.println("Argomento non valido. Usa: server oppure client");
        }
    }
}