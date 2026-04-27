package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main server entry point.
 *
 * Architecture:
 *  - One thread (main) accepts incoming socket connections.
 *  - Each accepted connection gets a dedicated ClientHandler thread
 *    (from clientHandlerPool) for I/O.
 *  - Actual task processing happens in a separate worker pool (workerPool)
 *    with a fixed number of threads. This is the parallelism core.
 *
 * The two-pool design separates network I/O from CPU-bound work,
 * which is the standard pattern for scalable distributed servers.
 */
public class Server {

    private static final int DEFAULT_PORT = 5000;
    private static final int DEFAULT_WORKER_THREADS =
            Runtime.getRuntime().availableProcessors();

    private final int port;
    private final int workerThreads;
    private final ExecutorService clientHandlerPool;
    private final ExecutorService workerPool;
    private final AtomicInteger clientCounter = new AtomicInteger(0);
    private final AtomicInteger totalTasksProcessed = new AtomicInteger(0);

    private ServerSocket serverSocket;
    private volatile boolean running = false;

    public Server(int port, int workerThreads) {
        this.port = port;
        this.workerThreads = workerThreads;
        this.clientHandlerPool = Executors.newCachedThreadPool();
        this.workerPool = Executors.newFixedThreadPool(workerThreads);
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        System.out.println("======================================================");
        System.out.println("  Distributed Task Processing System - Server");
        System.out.println("======================================================");
        System.out.println("  Listening on port: " + port);
        System.out.println("  Worker threads:    " + workerThreads);
        System.out.println("  Available cores:   " + Runtime.getRuntime().availableProcessors());
        System.out.println("======================================================");
        System.out.println();

        // Start a stats reporter thread (background)
        startStatsReporter();

        // Main accept loop
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                int clientId = clientCounter.incrementAndGet();
                System.out.println("[Server] New connection from " +
                        clientSocket.getRemoteSocketAddress() +
                        " (Client #" + clientId + ")");
                ClientHandler handler = new ClientHandler(
                        clientSocket, workerPool, clientId, totalTasksProcessed);
                clientHandlerPool.submit(handler);
            } catch (IOException e) {
                if (running) {
                    System.err.println("[Server] Accept error: " + e.getMessage());
                }
            }
        }
    }

    private void startStatsReporter() {
        Thread statsThread = new Thread(() -> {
            while (running) {
                try {
                    Thread.sleep(10000);  // every 10 seconds
                    int active = ((ThreadPoolExecutor) workerPool).getActiveCount();
                    long completed = ((ThreadPoolExecutor) workerPool).getCompletedTaskCount();
                    int queueSize = ((ThreadPoolExecutor) workerPool).getQueue().size();
                    System.out.printf("[STATS] Active workers: %d/%d | Queue: %d | Completed: %d | Total tasks: %d%n",
                            active, workerThreads, queueSize, completed, totalTasksProcessed.get());
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "StatsReporter");
        statsThread.setDaemon(true);
        statsThread.start();
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {}
        clientHandlerPool.shutdown();
        workerPool.shutdown();
        try {
            workerPool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}
        System.out.println("[Server] Shut down. Total tasks processed: " +
                totalTasksProcessed.get());
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        int workers = DEFAULT_WORKER_THREADS;

        if (args.length >= 1) port = Integer.parseInt(args[0]);
        if (args.length >= 2) workers = Integer.parseInt(args[1]);

        Server server = new Server(port, workers);

        // Graceful shutdown on Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Server failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
