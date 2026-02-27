package GUI;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class SimulationFrame extends JFrame {

    private JTextField clientsField, queuesField, simulationTimeField;
    private JTextField minArrivalField, maxArrivalField, minServiceField, maxServiceField;
    private JButton startButton;
    private JTextArea logArea;
    private JCheckBox showDetailsCheckBox;

    private List<Client> allClients = new ArrayList<>();
    private List<Queue> queues = new ArrayList<>();
    private boolean isRunning = false;
    private int currentTime = 0;
    private int totalSimulationTime = 0;
    private Timer simulationTimer;

    public SimulationFrame() {
        setTitle("Queue Simulation Dashboard");
        setSize(1300, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initializeComponents();
        setVisible(true);
    }

    private void initializeComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 35, 15));
        mainPanel.setBackground(new Color(255, 240, 250));

        mainPanel.add(createInputPanel(), BorderLayout.NORTH);

        JSplitPane centerPanel = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerPanel.setDividerLocation(1400);
        centerPanel.setBorder(BorderFactory.createTitledBorder("Simulation Log"));

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(new Color(255, 228, 242));
        logArea = new JTextArea();
        logArea.setFont(new Font("Centaur", Font.PLAIN, 16));
        logArea.setEditable(false);
        logArea.setBackground(new Color(255, 228, 242));
        logArea.setForeground(new Color(102, 0, 51));
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        centerPanel.setLeftComponent(logPanel);
        centerPanel.setRightComponent(new JPanel());
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBorder(BorderFactory.createEtchedBorder());
        controlPanel.setBackground(new Color(255, 235, 245));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(new Color(255, 235, 245));

        showDetailsCheckBox = new JCheckBox("Show Detailed Logs", true);
        showDetailsCheckBox.setFont(new Font("Centaur", Font.PLAIN, 16));
        showDetailsCheckBox.setBackground(new Color(255, 235, 245));
        showDetailsCheckBox.setForeground(new Color(102, 0, 51));

        startButton = new JButton("Start Simulation");
        startButton.setFont(new Font("Centaur", Font.BOLD, 16));
        startButton.setPreferredSize(new Dimension(170, 65));
        startButton.setBackground(new Color(255, 105, 180));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> startSimulation());

        buttonPanel.add(showDetailsCheckBox);
        buttonPanel.add(startButton);

        controlPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Simulation Parameters"));
        panel.setBackground(new Color(255, 240, 250));

        clientsField = createStyledTextField("0");
        queuesField = createStyledTextField("0");
        simulationTimeField = createStyledTextField("0");
        minArrivalField = createStyledTextField("0");
        maxArrivalField = createStyledTextField("0");
        minServiceField = createStyledTextField("0");
        maxServiceField = createStyledTextField("0");

        addLabelAndField(panel, "Number of Clients:", clientsField);
        addLabelAndField(panel, "Number of Queues:", queuesField);
        addLabelAndField(panel, "Simulation Time:", simulationTimeField);
        addLabelAndField(panel, "Min Arrival Time:", minArrivalField);
        addLabelAndField(panel, "Max Arrival Time:", maxArrivalField);
        addLabelAndField(panel, "Min Service Time:", minServiceField);
        addLabelAndField(panel, "Max Service Time:", maxServiceField);

        return panel;
    }

    private void updateUI() {
        SwingUtilities.invokeLater(() -> {
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private JTextField createStyledTextField(String defaultValue) {
        JTextField field = new JTextField(defaultValue);
        field.setFont(new Font("Centaur", Font.PLAIN, 16));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setBackground(new Color(255, 250, 255));
        field.setForeground(new Color(102, 0, 51));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 182, 193)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return field;
    }

    private void addLabelAndField(JPanel panel, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Centaur", Font.BOLD, 16));
        label.setForeground(new Color(153, 0, 76));
        panel.add(label);
        panel.add(field);
    }

    private void startSimulation() {
        if (isRunning) return;
        try {
            int clientCount = getValidatedInt(clientsField, 1, 1000, "Clients");
            int queueCount = getValidatedInt(queuesField, 1, 50, "Queues");
            totalSimulationTime = getValidatedInt(simulationTimeField, 1, 1000, "Simulation Time");
            int minArrival = getValidatedInt(minArrivalField, 0, 100, "Min Arrival");
            int maxArrival = getValidatedInt(maxArrivalField, minArrival, 100, "Max Arrival");
            int minService = getValidatedInt(minServiceField, 1, 100, "Min Service");
            int maxService = getValidatedInt(maxServiceField, minService, 100, "Max Service");

            initializeSimulation(clientCount, queueCount, minArrival, maxArrival, minService, maxService);
            isRunning = true;
            startButton.setEnabled(false);

            updateLog("=== SIMULATION STARTED ===");
            updateLog(String.format("Running simulation with %d clients, %d queues for %d time units",
                    clientCount, queueCount, totalSimulationTime));

            simulationTimer = new Timer(1000, e -> {
                if (currentTime <= totalSimulationTime) {
                    processTimeStep();
                    updateUI();
                    currentTime++;
                } else {
                    simulationTimer.stop();
                    simulationFinished();
                }
            });
            simulationTimer.start();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processTimeStep() {
        updateLog(String.format("=== TIME %d ===", currentTime));
        for (Client client : allClients) {
            if (client.arrivalTime == currentTime) {
                Queue shortest = findShortestQueue();
                shortest.addClient(client);
                client.queueId = shortest.id;
                client.status = ClientStatus.IN_QUEUE;
                updateLog(String.format("(%d, %d, %d)  arrived -> Queue %d",
                        client.id, client.initialServiceTime, client.arrivalTime, shortest.id));
            }
        }
        for (Client client : allClients) {
            if (client.arrivalTime <= currentTime && client.status == ClientStatus.NOT_ARRIVED) {
                client.status = ClientStatus.WAITING;
            }
        }
        for (Queue queue : queues) {
            Iterator<Client> iterator = queue.clients.iterator();
            while (iterator.hasNext()) {
                Client client = iterator.next();
                if (client.serviceTime > 0) {
                    client.serviceTime--;
                    updateLog(String.format("Queue %d: Client %03d service time decreased to %d",
                            queue.id, client.id, client.serviceTime));
                    if (client.serviceTime == 0) {
                        client.status = ClientStatus.SERVED;
                        queue.servedClients++;
                        iterator.remove();
                        updateLog(String.format("(%d, %d, %d) finished in Queue %d",
                                client.id,client.arrivalTime, client.initialServiceTime, queue.id));
                    }
                }
            }
        }
    }

    // In SimulationFrame.java, add these changes:

    // Add this method to calculate average waiting time
    private double calculateAverageWaitingTime() {
        int totalWaitingTime = 0;
        int servedClients = 0;

        for (Client client : allClients) {
            if (client.status == ClientStatus.SERVED) {
                // Waiting time is (time when entered queue - arrival time) + service time
                // This is a simplified calculation - adjust based on your actual logic
                totalWaitingTime += client.initialServiceTime;
                servedClients++;
            }
        }
        return servedClients > 0 ? (double)totalWaitingTime / servedClients : 0;
    }

    // Modify the simulationFinished method to include average time:
    public void simulationFinished() {
        SwingUtilities.invokeLater(() -> {
            isRunning = false;
            startButton.setEnabled(true);
            int served = queues.stream().mapToInt(q -> q.servedClients).sum();
            int notArrived = (int) allClients.stream().filter(c -> c.arrivalTime > currentTime).count();
            int inQueue = (int) allClients.stream().filter(c -> c.status == ClientStatus.IN_QUEUE).count();
            int waiting = (int) allClients.stream().filter(c -> c.status == ClientStatus.WAITING).count();
            double avgWaitingTime = calculateAverageWaitingTime();

            updateLog("=== SIMULATION FINISHED ===");
            updateLog(String.format("Total clients: %d", allClients.size()));
            updateLog(String.format("Served clients: %d", served));
            updateLog(String.format("Clients still in queue: %d", inQueue));
            updateLog(String.format("Clients waiting to arrive: %d", waiting));
            updateLog(String.format("Clients not arrived yet: %d", notArrived));
            updateLog(String.format("Average waiting time: %.2f seconds", avgWaitingTime));
            updateLog("Queue Performance:");
            for (Queue q : queues) {
                updateLog(String.format("Queue %d served %d clients", q.id, q.servedClients));
            }
            saveLogToFile();

            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this,
                    String.format("Simulation completed!\nServed %d of %d clients\nAverage waiting time: %.2f seconds",
                            served, allClients.size(), avgWaitingTime),
                    "Simulation Finished",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void saveLogToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("log.txt"))) {
            writer.write(logArea.getText());
            updateLog("\nLog saved to log.txt");
        } catch (IOException e) {
            updateLog("\nError saving log to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateLog(String message) {
        SwingUtilities.invokeLater(() -> logArea.append(message + "\n"));
    }

    private Queue findShortestQueue() {
        return Collections.min(queues, Comparator.comparingInt(q -> q.clients.size()));
    }

    private int getValidatedInt(JTextField field, int min, int max, String fieldName) {
        try {
            int value = Integer.parseInt(field.getText());
            if (value < min || value > max) {
                throw new IllegalArgumentException(String.format("%s must be between %d and %d", fieldName, min, max));
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid number for " + fieldName);
        }
    }

    private void initializeSimulation(int clientCount, int queueCount, int minArrival, int maxArrival, int minService, int maxService) {
        allClients.clear();
        queues.clear();
        currentTime = 0;
        if (simulationTimer != null) simulationTimer.stop();
        for (int i = 0; i < queueCount; i++) queues.add(new Queue(i + 1));
        Random rand = new Random();
        for (int i = 0; i < clientCount; i++) {
            int arrival = minArrival + rand.nextInt(maxArrival - minArrival + 1);
            int service = minService + rand.nextInt(maxService - minService + 1);
            Client client = new Client(i + 1, arrival, service);
            client.status = arrival > currentTime ? ClientStatus.NOT_ARRIVED : ClientStatus.WAITING;
            allClients.add(client);
        }
        allClients.sort(Comparator.comparingInt(c -> c.arrivalTime));
    }

    private enum ClientStatus {
        NOT_ARRIVED, WAITING, IN_QUEUE, SERVED
    }

    private static class Client {
        final int id;
        final int arrivalTime;
        int serviceTime;
        final int initialServiceTime;
        int queueId;
        ClientStatus status;

        Client(int id, int arrivalTime, int serviceTime) {
            this.id = id;
            this.arrivalTime = arrivalTime;
            this.serviceTime = serviceTime;
            this.initialServiceTime = serviceTime;
            this.queueId = 0;
            this.status = ClientStatus.NOT_ARRIVED;
        }
    }

    private static class Queue {
        final int id;
        final List<Client> clients = new ArrayList<>();
        int servedClients = 0;

        Queue(int id) {
            this.id = id;
        }

        void addClient(Client client) {
            clients.add(client);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulationFrame().setLocationRelativeTo(null));
    }
}
