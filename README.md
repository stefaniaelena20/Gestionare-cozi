# Queue Management and Simulation

A Java desktop application that simulates how clients arrive and are served across multiple queues. Users can configure the simulation, watch clients move through the queues in real time, and review the results after it finishes.

The project explores queue scheduling, Java threads, Swing interfaces, and the **Strategy design pattern**.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Simulation Parameters](#simulation-parameters)
- [Queue Scheduling Strategies](#queue-scheduling-strategies)
- [How the Simulation Works](#how-the-simulation-works)
- [Architecture](#architecture)
- [Technology](#technology)
- [Getting Started](#getting-started)
- [Using the Application](#using-the-application)
- [Project Structure](#project-structure)
- [Simulation Output](#simulation-output)
- [Implementation Notes](#implementation-notes)
- [Learning Objectives](#learning-objectives)

## Overview

The application generates clients with random arrival and service times. Each client is assigned to a queue, where they wait until being served.

The simulation runs in time steps and displays its progress in a graphical interface. At the end, it reports how many clients were served, how many remain in queues, and the number of clients that have not yet arrived. A simulation log is also saved to `log.txt`.

## Features

- Configure the number of clients, queues, and simulation time.
- Set minimum and maximum client arrival times.
- Set minimum and maximum service times.
- Generate clients with random arrival and service times.
- Sort generated clients by arrival time.
- Assign clients to queues according to a scheduling policy.
- Process queues concurrently using Java threads.
- Display the simulation progress and detailed events in a Swing interface.
- Validate simulation parameters before starting.
- Show a summary when the simulation finishes.
- Save the detailed simulation log to `log.txt`.

## Simulation Parameters

The interface accepts the following values:

| Parameter | Description | Accepted range |
|---|---|---:|
| Number of clients | Number of clients generated for the simulation. | 1–1,000 |
| Number of queues | Number of service queues. | 1–50 |
| Simulation time | Maximum duration of the simulation. | 1–1,000 |
| Minimum arrival time | Earliest possible client arrival. | 0–100 |
| Maximum arrival time | Latest possible client arrival. | Minimum arrival time–100 |
| Minimum service time | Shortest service duration. | 1–100 |
| Maximum service time | Longest service duration. | Minimum service time–100 |

Arrival and service times are generated randomly within the configured ranges. Since the values are random, running the same configuration more than once can produce different results.

## Queue Scheduling Strategies

The project defines two scheduling policies through the `Strategy` interface:

| Strategy | Description |
|---|---|
| `SHORTEST_QUEUE` | Assigns a client to the queue containing the fewest clients. |
| `SHORTEST_TIME` | Assigns a client to the server with the shortest estimated waiting time. |

`ConcreteStrategyQueue` and `ConcreteStrategyTime` implement these policies, while `Scheduler` selects and applies a strategy.

The Swing simulation currently assigns arriving clients to the queue with the fewest clients. The strategy classes also provide an implementation of shortest-time scheduling.

## How the Simulation Works

1. The user enters the simulation parameters.
2. The application validates that the values are within the accepted ranges.
3. Clients are generated with random arrival and service times.
4. The clients are sorted by arrival time.
5. At each time step, clients whose arrival time has been reached enter a queue.
6. The scheduler selects a queue for each arriving client.
7. Queue processing decreases each client’s remaining service time.
8. A client leaves the queue when their service time reaches zero.
9. The interface displays events and queue status as the simulation runs.
10. When the configured simulation time ends, the application displays a summary and writes the log to `log.txt`.

## Architecture

The project separates simulation behavior into components with distinct responsibilities:

| Component | Responsibility |
|---|---|
| `SimulationFrame` | Builds the Swing interface, reads and validates input, updates the display, and starts the simulation. |
| `SimulationManager` | Generates clients and coordinates the simulation process. |
| `Scheduler` | Manages the servers and dispatches clients using the selected strategy. |
| `Strategy` | Defines the common interface for queue scheduling policies. |
| `ConcreteStrategyQueue` | Implements the shortest-queue policy. |
| `ConcreteStrategyTime` | Implements the shortest-waiting-time policy. |
| `Server` | Represents a service queue and processes clients on a separate thread. |
| `Client` | Stores a client’s ID, arrival time, and service time. |

The strategy pattern allows queue-selection behavior to be changed without putting the scheduling rules directly into the scheduler.

## Technology

- **Java**
- **Java Swing** for the graphical interface
- **Java threads** for queue processing
- **BlockingQueue** for thread-safe client queues
- **Strategy design pattern** for scheduling policies
- **Draw.io** diagrams for project and UML documentation

## Getting Started

### Prerequisites

- Java Development Kit (JDK)
- IntelliJ IDEA or another Java IDE

### Clone the repository

```bash
git clone http://github.com/stefaniaelena20/Gestionare-cozi.git
cd Gestionare-cozi
```

### Open and run the application

The repository includes an IntelliJ module file:

```text
PT2025_30222_Czebely_Stefania_Elena_Assignment_2.iml
```

Open the project in IntelliJ IDEA, make sure the Java files are recognized under their declared packages, and run:

```text
GUI.SimulationFrame
```

`SimulationFrame` contains the Swing application’s `main` method. `Main.java` is empty in the current repository.

> **Project setup note:** The repository does not currently include a Maven `pom.xml` or Gradle build file. Its Java source files are stored at the repository root even though they declare packages. If the IDE does not recognize the packages correctly, arrange the files in folders matching their package declarations before running the application.

## Using the Application

1. Launch `GUI.SimulationFrame`.
2. Enter the number of clients and queues.
3. Set the simulation duration.
4. Choose the minimum and maximum arrival times.
5. Choose the minimum and maximum service times.
6. Select **Start Simulation**.
7. Follow client arrivals, queue assignments, and service progress in the log.
8. Review the final summary and the generated `log.txt` file.

The **Show Detailed Logs** option controls whether detailed simulation events are displayed.

## Project Structure

The repository’s files are currently located at the root. The following tree shows their logical package organization:

```text
Gestionare-cozi/
├── GUI/
│   └── SimulationFrame.java
├── businesslogic/
│   ├── SimulationManager.java
│   ├── Scheduler.java
│   ├── Strategy.java
│   ├── ConcreteStrategyQueue.java
│   └── ConcreteStrategyTime.java
├── model/
│   ├── Client.java
│   └── Server.java
├── Main.java
├── log.txt
├── packages.drawio
├── uml (4).drawio
├── usecase (1).drawio
└── PT2025_30222_Czebely_Stefania_Elena_Assignment_2.iml
```

## Simulation Output

At the end of a run, the application reports:

- Total number of generated clients.
- Number of clients served.
- Number of clients still in queues.
- Number of clients waiting to arrive.
- Number of clients that have not arrived by the end of the simulation.
- Number of clients served by each queue.
- An average-time metric displayed as “Average waiting time.”

The simulation log is saved to `log.txt` in the application’s working directory.

## Implementation Notes

- The GUI simulation uses random client data, so results can vary between runs.
- The application currently uses a one-second Swing timer for each simulation time step.
- The average-time metric is currently calculated from clients’ initial service times. It does not yet measure the full time each client spends waiting in a queue.
- `SimulationManager` and the strategy-based scheduler are separate from the simulation logic implemented in `SimulationFrame`.

## Learning Objectives

This project demonstrates:

- Modeling clients, queues, and service times.
- Simulating discrete time steps.
- Using threads to process queues concurrently.
- Applying the Strategy design pattern to scheduling behavior.
- Building an interactive desktop interface with Java Swing.
- Validating user input and presenting simulation results.
- Documenting a Java project with UML and package diagrams.

## Author

**Stefania Elena**
