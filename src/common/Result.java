package common;

import java.io.Serializable;

/**
 * Represents the result of a processed task.
 * Sent back from server to client.
 */
public class Result implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String taskId;
    private final TaskType type;
    private final Object data;
    private final boolean success;
    private final String errorMessage;
    private final long processingTimeMs;
    private final String workerThread;

    public Result(String taskId, TaskType type, Object data, long processingTimeMs, String workerThread) {
        this.taskId = taskId;
        this.type = type;
        this.data = data;
        this.success = true;
        this.errorMessage = null;
        this.processingTimeMs = processingTimeMs;
        this.workerThread = workerThread;
    }

    public Result(String taskId, TaskType type, String errorMessage, long processingTimeMs, String workerThread) {
        this.taskId = taskId;
        this.type = type;
        this.data = null;
        this.success = false;
        this.errorMessage = errorMessage;
        this.processingTimeMs = processingTimeMs;
        this.workerThread = workerThread;
    }

    public String getTaskId() {
        return taskId;
    }

    public TaskType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public long getProcessingTimeMs() {
        return processingTimeMs;
    }

    public String getWorkerThread() {
        return workerThread;
    }

    @Override
    public String toString() {
        if (success) {
            return String.format("Result[taskId=%s, type=%s, time=%dms, worker=%s]",
                    taskId, type, processingTimeMs, workerThread);
        } else {
            return String.format("Result[taskId=%s, FAILED: %s]", taskId, errorMessage);
        }
    }
}
