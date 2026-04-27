package server;

import common.Result;
import common.Task;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles communication with a single client.
 * Receives tasks, submits them to the worker thread pool,
 * and sends back results.
 *
 * Each connected client gets its own ClientHandler thread,
 * but actual task processing happens in the shared worker pool.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ExecutorService workerPool;
    private final int clientId;
    private final AtomicInteger totalTasksProcessed;

    private ObjectInputStream in;
    private ObjectOutputStream out;
    private String clientName;

    public ClientHandler(Socket socket, ExecutorService workerPool,
                         int clientId, AtomicInteger totalTasksProcessed) {
        this.socket = socket;
        this.workerPool = workerPool;
        this.clientId = clientId;
        this.totalTasksProcessed = totalTasksProcessed;
    }

    @Override
    public void run() {
        try {
            // IMPORTANT: create the output stream first to avoid deadlock
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            // Read client name
            clientName = (String) in.readObject();
            log("Client connected: " + clientName);

            // Process incoming tasks
            while (!socket.isClosed()) {
                Object obj;
                try {
                    obj = in.readObject();
                } catch (IOException e) {
                    log("Client disconnected: " + clientName);
                    break;
                }

                if (obj instanceof Task) {
                    Task task = (Task) obj;
                    log("Received " + task);
                    handleTask(task);
                } else if ("DISCONNECT".equals(obj)) {
                    log("Client requested disconnect: " + clientName);
                    break;
                }
            }
        } catch (Exception e) {
            log("Error handling client: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }

    /**
     * Submits the task to the worker thread pool for parallel execution.
     * The result is sent back asynchronously when ready.
     */
    private void handleTask(Task task) {
        Future<Result> future = workerPool.submit(() -> TaskProcessor.process(task));

        // Use a separate thread to wait for the result so we can keep
        // reading new tasks from the client (pipelining)
        new Thread(() -> {
            try {
                Result result = future.get();
                sendResult(result);
                totalTasksProcessed.incrementAndGet();
                log("Completed " + result);
            } catch (Exception e) {
                log("Error processing task: " + e.getMessage());
            }
        }, "ResultSender-" + task.getTaskId()).start();
    }

    private synchronized void sendResult(Result result) throws IOException {
        // Synchronized because multiple threads may write to the same stream
        out.writeObject(result);
        out.flush();
        out.reset();  // Avoid memory leak from object cache
    }

    private void closeConnection() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
            log("Connection closed for " + clientName);
        } catch (IOException e) {
            log("Error closing connection: " + e.getMessage());
        }
    }

    private void log(String msg) {
        System.out.printf("[ClientHandler-%d] %s%n", clientId, msg);
    }
}
