package performance;

import client.Client;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Performance benchmarking utility.
 *
 * Spawns N concurrent clients, each sending M tasks, and measures
 * the total wall-clock time. This produces the data for the
 * Performance Table required by the project.
 *
 * Usage:
 *   1. Start the server first: java server.Server <port> <workerThreads>
 *   2. Run this class:         java performance.PerformanceTest <host> <port> <numClients> <tasksPerClient>
 */
public class PerformanceTest {

    public static void main(String[] args) throws Exception {
        String host = args.length >= 1 ? args[0] : "localhost";
        int port = args.length >= 2 ? Integer.parseInt(args[1]) : 5000;
        int numClients = args.length >= 3 ? Integer.parseInt(args[2]) : 5;
        int tasksPerClient = args.length >= 4 ? Integer.parseInt(args[3]) : 20;

        System.out.println("======================================================");
        System.out.println("  Performance Test");
        System.out.println("======================================================");
        System.out.println("  Target server:    " + host + ":" + port);
        System.out.println("  Concurrent clients: " + numClients);
        System.out.println("  Tasks per client:   " + tasksPerClient);
        System.out.println("  Total tasks:        " + (numClients * tasksPerClient));
        System.out.println("======================================================");

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(numClients);
        List<Thread> clientThreads = new ArrayList<>();

        for (int i = 0; i < numClients; i++) {
            final int id = i;
            Thread t = new Thread(() -> {
                try {
                    Client client = new Client(host, port, "BenchClient-" + id);
                    client.connect();
                    startLatch.await();   // wait for everyone to be ready
                    client.runAuto(tasksPerClient);
                } catch (Exception e) {
                    System.err.println("Client " + id + " error: " + e.getMessage());
                } finally {
                    doneLatch.countDown();
                }
            }, "BenchClient-" + i);
            clientThreads.add(t);
            t.start();
        }

        // Give all clients a moment to connect, then release them simultaneously
        Thread.sleep(1000);
        long startTime = System.currentTimeMillis();
        startLatch.countDown();

        doneLatch.await();
        long elapsed = System.currentTimeMillis() - startTime;
        int totalTasks = numClients * tasksPerClient;

        System.out.println();
        System.out.println("======================================================");
        System.out.println("  RESULTS");
        System.out.println("======================================================");
        System.out.printf("  Total time:    %d ms (%.2f sec)%n", elapsed, elapsed / 1000.0);
        System.out.printf("  Total tasks:   %d%n", totalTasks);
        System.out.printf("  Throughput:    %.2f tasks/sec%n", totalTasks * 1000.0 / elapsed);
        System.out.printf("  Avg latency:   %.2f ms/task%n", (double) elapsed / totalTasks);
        System.out.println("======================================================");
    }
}
