package common;

import java.io.Serializable;
import java.util.UUID;

/**
 * Represents a task submitted by a client to the server.
 * Implements Serializable so it can be sent over the network.
 */
public class Task implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String taskId;
    private final TaskType type;
    private final Object payload;
    private final String clientName;
    private final long submittedAt;

    public Task(TaskType type, Object payload, String clientName) {
        this.taskId = UUID.randomUUID().toString().substring(0, 8);
        this.type = type;
        this.payload = payload;
        this.clientName = clientName;
        this.submittedAt = System.currentTimeMillis();
    }

    public String getTaskId() {
        return taskId;
    }

    public TaskType getType() {
        return type;
    }

    public Object getPayload() {
        return payload;
    }

    public String getClientName() {
        return clientName;
    }

    public long getSubmittedAt() {
        return submittedAt;
    }

    @Override
    public String toString() {
        return String.format("Task[id=%s, type=%s, client=%s]", taskId, type, clientName);
    }
}
