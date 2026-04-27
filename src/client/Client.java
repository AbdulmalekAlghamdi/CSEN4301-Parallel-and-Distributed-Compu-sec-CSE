package client;

import common.Result;
import common.Task;
import common.TaskType;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Client application.
 *
 * Two modes:
 *  - INTERACTIVE: user picks task types from a menu.
 *  - AUTO:        sends N random tasks automatically (used for benchmarking).
 *
 * Usage:
 *   java client.Client <host> <port> <name>                 -> interactive
 *   java client.Client <host> <port> <name> auto <numTasks> -> automatic
 */
public class Client {

    private final String host;
    private final int port;
    private final String name;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private volatile boolean connected = false;

    private final AtomicInteger receivedResults = new AtomicInteger(0);

    public Client(String host, int port, String name) {
        this.host = host;
        this.port = port;
        this.name = name;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        // Send our name to identify
        out.writeObject(name);
        out.flush();

        connected = true;
        System.out.println("[Client " + name + "] Connected to " + host + ":" + port);

        // Start a thread to read incoming results
        Thread receiver = new Thread(this::receiveLoop, "ResultReceiver-" + name);
        receiver.setDaemon(true);
        receiver.start();
    }

    private void receiveLoop() {
        try {
            while (connected) {
                Object obj = in.readObject();
                if (obj instanceof Result) {
                    Result r = (Result) obj;
                    receivedResults.incrementAndGet();
                    System.out.printf("[Client %s] %s%n", name, r);
                }
            }
        } catch (Exception e) {
            if (connected) {
                System.out.println("[Client " + name + "] Connection lost: " + e.getMessage());
            }
        }
    }

    public void sendTask(Task task) throws IOException {
        out.writeObject(task);
        out.flush();
        out.reset();
    }

    public void disconnect() {
        connected = false;
        try {
            if (out != null) {
                out.writeObject("DISCONNECT");
                out.flush();
            }
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public int getReceivedResults() {
        return receivedResults.get();
    }

    // ====================== INTERACTIVE MODE ======================

    public void runInteractive() throws IOException {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("---- Select a task ----");
            System.out.println("1. Find prime numbers in range");
            System.out.println("2. Compute factorial");
            System.out.println("3. Sort a random array");
            System.out.println("4. Multiply random matrices");
            System.out.println("5. Send 10 random tasks (stress)");
            System.out.println("0. Disconnect");
            System.out.print("> ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Start: ");
                        int s = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("End: ");
                        int e = Integer.parseInt(scanner.nextLine().trim());
                        sendTask(new Task(TaskType.PRIME_NUMBERS, new int[]{s, e}, name));
                        break;
                    case "2":
                        System.out.print("N: ");
                        int n = Integer.parseInt(scanner.nextLine().trim());
                        sendTask(new Task(TaskType.FACTORIAL, n, name));
                        break;
                    case "3":
                        System.out.print("Array size: ");
                        int sz = Integer.parseInt(scanner.nextLine().trim());
                        sendTask(new Task(TaskType.SORTING, randomArray(sz), name));
                        break;
                    case "4":
                        System.out.print("Matrix size (NxN): ");
                        int m = Integer.parseInt(scanner.nextLine().trim());
                        sendTask(new Task(TaskType.MATRIX_MULTIPLY,
                                new int[][][]{randomMatrix(m), randomMatrix(m)}, name));
                        break;
                    case "5":
                        sendRandomTasks(10);
                        break;
                    case "0":
                        disconnect();
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    // ====================== AUTO MODE ======================

    public void runAuto(int numTasks) throws IOException, InterruptedException {
        System.out.println("[Client " + name + "] AUTO mode: sending " + numTasks + " tasks");
        long start = System.currentTimeMillis();
        sendRandomTasks(numTasks);

        // Wait for all results
        while (receivedResults.get() < numTasks) {
            Thread.sleep(50);
        }

        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("[Client %s] All %d tasks completed in %d ms (%.2f tasks/sec)%n",
                name, numTasks, elapsed, numTasks * 1000.0 / elapsed);
        disconnect();
    }

    private void sendRandomTasks(int count) throws IOException {
        Random rnd = new Random();
        for (int i = 0; i < count; i++) {
            int type = rnd.nextInt(4);
            Task task;
            switch (type) {
                case 0:
                    int start = rnd.nextInt(10000);
                    task = new Task(TaskType.PRIME_NUMBERS,
                            new int[]{start, start + 500000}, name);
                    break;
                case 1:
                    task = new Task(TaskType.FACTORIAL, 30000 + rnd.nextInt(10000), name);
                    break;
                case 2:
                    task = new Task(TaskType.SORTING, randomArray(500000), name);
                    break;
                default:
                    task = new Task(TaskType.MATRIX_MULTIPLY,
                            new int[][][]{randomMatrix(400), randomMatrix(400)}, name);
            }
            sendTask(task);
        }
    }

    private static int[] randomArray(int size) {
        Random rnd = new Random();
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) arr[i] = rnd.nextInt(1_000_000);
        return arr;
    }

    private static int[][] randomMatrix(int n) {
        Random rnd = new Random();
        int[][] m = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                m[i][j] = rnd.nextInt(100);
        return m;
    }

    // ====================== MAIN ======================

    public static void main(String[] args) throws Exception {
        String host = args.length >= 1 ? args[0] : "localhost";
        int port = args.length >= 2 ? Integer.parseInt(args[1]) : 5000;
        String name = args.length >= 3 ? args[2] : "Client-" + (int)(Math.random() * 1000);

        Client client = new Client(host, port, name);
        client.connect();

        if (args.length >= 5 && args[3].equalsIgnoreCase("auto")) {
            int numTasks = Integer.parseInt(args[4]);
            client.runAuto(numTasks);
        } else {
            client.runInteractive();
        }
    }
}