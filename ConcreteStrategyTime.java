package businesslogic;

import model.Client;
import model.Server;

import java.util.List;

public class ConcreteStrategyTime implements Strategy {
    @Override
    public void addTask(List<Server> servers, Client t) {
        Server bestServer = servers.get(0);
        int minWaitingTime = bestServer.getWaitingPeriod().get();

        for (Server server : servers) {
            if (server.getWaitingPeriod().get() < minWaitingTime) {
                minWaitingTime = server.getWaitingPeriod().get();
                bestServer = server;
            }
        }
        bestServer.addTask(t);
    }
}//alege serverul cu cel mai putin timp
//adauga clientul acolo