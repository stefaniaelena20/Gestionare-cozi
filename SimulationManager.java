package businesslogic;

import GUI.SimulationFrame;
import model.Client;
import model.Server;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class SimulationManager implements Runnable {
    private int timeLimit;
    private int maxServiceTime;
    private int minServiceTime;
    private int maxArrivalTime;
    private int minArrivalTime;
    private int numberOfServers;
    private int numberOfClients;
    private Scheduler.SelectionPolicy selectionPolicy;

    private Scheduler scheduler;
    private List<Client> generatedClients;
    private SimulationFrame simulationFrame;

    public SimulationManager(int timeLimit, int maxServiceTime, int minServiceTime,
                             int maxArrivalTime, int minArrivalTime, int numberOfServers,
                             int numberOfClients, Scheduler.SelectionPolicy selectionPolicy) {
        this.timeLimit = timeLimit;
        this.maxServiceTime = maxServiceTime;
        this.minServiceTime = minServiceTime;
        this.maxArrivalTime = maxArrivalTime;
        this.minArrivalTime = minArrivalTime;
        this.numberOfServers = numberOfServers;
        this.numberOfClients = numberOfClients;
        this.selectionPolicy = selectionPolicy;

        this.scheduler = new Scheduler(numberOfServers);//aici
        this.scheduler.changeStrategy(selectionPolicy);//
        this.generatedClients = new ArrayList<>();
        generateRandomClients();
    }

    public void setSimulationFrame(SimulationFrame frame) {
        this.simulationFrame = frame;
    }

    private void generateRandomClients() {
        Random random = new Random();
        for (int i = 1; i <= numberOfClients; i++) {
            int arrivalTime = minArrivalTime + random.nextInt(maxArrivalTime - minArrivalTime + 1);
            int serviceTime = minServiceTime + random.nextInt(maxServiceTime - minServiceTime + 1);
            generatedClients.add(new Client(i, arrivalTime, serviceTime));
        }
        generatedClients.sort(Comparator.comparingInt(Client::getArrivalTime));
    }


    @Override
    public void run() {
        int currentTime = 0;
        while (currentTime <= timeLimit) {
            Iterator<Client> iterator = generatedClients.iterator();
            while (iterator.hasNext()) {
                Client client = iterator.next();
                if (client.getArrivalTime() == currentTime) {
                    // Decide which strategy is better for this client
                    Scheduler.SelectionPolicy bestPolicy = determineBestStrategy(client);
                    scheduler.changeStrategy(bestPolicy);
                    scheduler.dispatchTask(client);
                    iterator.remove();
                }
            }
            updateUI(currentTime);
            currentTime++;
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        simulationFrame.simulationFinished();
    }

    private Scheduler.SelectionPolicy determineBestStrategy(Client client) {
        List<Server> servers = scheduler.getServers();

        // If all queues are empty, default to SHORTEST_TIME for better distribution
        boolean allQueuesEmpty = servers.stream().allMatch(s -> s.getTasks().isEmpty());
        if (allQueuesEmpty) {
            return Scheduler.SelectionPolicy.SHORTEST_TIME;
        }

        // Otherwise, compare both strategies and pick the best one
        int shortestQueueTime = Integer.MAX_VALUE;
        int shortestTimeTime = Integer.MAX_VALUE;

        // Calculate waiting time if we use SHORTEST_QUEUE
        Server shortestQueueServer = servers.get(0);
        for (Server server : servers) {
            if (server.getTasks().size() < shortestQueueServer.getTasks().size()) {
                shortestQueueServer = server;
            }
        }
        shortestQueueTime = shortestQueueServer.getWaitingPeriod().get() + client.getServiceTime();

        // Calculate waiting time if we use SHORTEST_TIME
        Server shortestTimeServer = servers.get(0);
        for (Server server : servers) {
            if (server.getWaitingPeriod().get() < shortestTimeServer.getWaitingPeriod().get()) {
                shortestTimeServer = server;
            }
        }
        shortestTimeTime = shortestTimeServer.getWaitingPeriod().get() + client.getServiceTime();

        // Choose the strategy that gives the smallest waiting time
        return (shortestQueueTime < shortestTimeTime)
                ? Scheduler.SelectionPolicy.SHORTEST_QUEUE
                : Scheduler.SelectionPolicy.SHORTEST_TIME;
    }

    //aici se opreste thread ul
    private void updateUI(int currentTime) {
        StringBuilder sb = new StringBuilder();
        sb.append("Time ").append(currentTime).append("\n");
        sb.append("Current Strategy: ").append(scheduler.getCurrentStrategyName()).append("\n");
        sb.append("Waiting clients: ");

        if (generatedClients.isEmpty()) {
            sb.append("none");
        } else {
            for (Client client : generatedClients) {
                sb.append(client).append("; ");
            }
        }
        sb.append("\n");

        List<Server> servers = scheduler.getServers();
        for (int i = 0; i < servers.size(); i++) {
            sb.append("Queue ").append(i + 1).append(": ");
            if (servers.get(i).getTasks().isEmpty()) {
                sb.append("closed");
            } else {
                for (Client client : servers.get(i).getTasks()) {
                    sb.append(client).append("; ");
                }
            }
            sb.append("\n");
        }

        simulationFrame.updateLog(sb.toString());
    }//trimite loguri catre interfata (afisare cozi si clienti)
}