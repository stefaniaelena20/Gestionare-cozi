package businesslogic;

import model.Client;
import model.Server;

import java.util.ArrayList;
import java.util.List;

public class Scheduler {

    public enum SelectionPolicy {
        SHORTEST_QUEUE, SHORTEST_TIME
    };
    private List<Server> servers;
    private int maxNoServers;
    private Strategy strategy;

    public Scheduler(int maxNoServers) {
        this.maxNoServers = maxNoServers;
        servers = new ArrayList<>();

        for (int i = 0; i < maxNoServers; i++) {
            Server server = new Server();
            servers.add(server);
            Thread thread = new Thread(server);//AICI IMI INCEPE THREAD UL
            thread.start();
        }
    }
// In Scheduler.java, add this method:

    public String getCurrentStrategyName() {
        if (strategy instanceof ConcreteStrategyQueue) {
            return "Shortest Queue Strategy";
        } else if (strategy instanceof ConcreteStrategyTime) {
            return "Shortest Time Strategy";
        }
        return "No Strategy Selected";
    }
    public void changeStrategy(SelectionPolicy policy) {
        if (policy == SelectionPolicy.SHORTEST_QUEUE) {
            strategy = new ConcreteStrategyQueue();
        }
        if (policy == SelectionPolicy.SHORTEST_TIME) {
            strategy = new ConcreteStrategyTime();
        }
    }//

    public void dispatchTask(Client t) {
        strategy.addTask(servers, t);
    }

    public List<Server> getServers() {
        return servers;
    }
}//aici lucrez cu thread urile
//dau unui queue un thread cand apelez constructorul cu scheduler in simulation manager
