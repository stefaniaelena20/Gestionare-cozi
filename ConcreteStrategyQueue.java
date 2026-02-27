package businesslogic;

import model.Client;
import model.Server;

import java.util.List;

public class ConcreteStrategyQueue implements Strategy {
    @Override
    public void addTask(List<Server> servers, Client t) {
        Server bestServer = servers.get(0);
        int minQueueSize = bestServer.getTasks().size();

        for (Server server : servers) {
            if (server.getTasks().size() < minQueueSize) {
                minQueueSize = server.getTasks().size();
                bestServer = server;
            }
        }
        bestServer.addTask(t);
    }
}//alege serverul cu cei mai putini clienti
//adauga client acolo