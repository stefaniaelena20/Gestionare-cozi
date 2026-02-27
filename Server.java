package model;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable {
    private BlockingQueue<Client> tasks;
    private AtomicInteger waitingPeriod;

    public Server() {
        tasks = new LinkedBlockingQueue<>();//coada de clienti
        waitingPeriod = new AtomicInteger(0);//total timp asteptare
    }

    public void addTask(Client newTask) {
        tasks.add(newTask);
        waitingPeriod.addAndGet(newTask.getServiceTime());
    }//adauga clienti si actualizeaza timpul de asteptare

    @Override
    public void run() {
        while (true) {
            try {
                Client currentTask = tasks.peek();
                if (currentTask != null) {
                    Thread.sleep(1000);
                    waitingPeriod.decrementAndGet();
                    tasks.take();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }//proceseaza in thread separat, asteapta 1s si scade timpul de asteptare


    public BlockingQueue<Client> getTasks() {
        return tasks;
    }

    public AtomicInteger getWaitingPeriod() {
        return waitingPeriod;
    }
}