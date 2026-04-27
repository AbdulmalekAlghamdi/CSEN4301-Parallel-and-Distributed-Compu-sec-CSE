package server;

import common.Result;
import common.Task;
import common.TaskType;
import tasks.*;

import java.util.Map;

/**
 * Processes tasks based on their type by delegating to the appropriate
 * task handler class. Each invocation runs on the calling thread,
 * which is typically a worker from the server's thread pool.
 */
public class TaskProcessor {

    public static Result process(Task task) {
        long startTime = System.currentTimeMillis();
        String workerThread = Thread.currentThread().getName();

        try {
            Object resultData = executeTask(task);
            long elapsed = System.currentTimeMillis() - startTime;
            return new Result(task.getTaskId(), task.getType(), resultData, elapsed, workerThread);
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - startTime;
            return new Result(task.getTaskId(), task.getType(),
                    "Error: " + e.getMessage(), elapsed, workerThread);
        }
    }

    @SuppressWarnings("unchecked")
    private static Object executeTask(Task task) {
        TaskType type = task.getType();
        Object payload = task.getPayload();

        switch (type) {
            case PRIME_NUMBERS:
                int[] range = (int[]) payload;
                return PrimeNumberTask.findPrimes(range[0], range[1]);

            case FACTORIAL:
                int n = (int) payload;
                return FactorialTask.computeFactorial(n).toString();

            case SORTING:
                int[] array = (int[]) payload;
                return SortingTask.sort(array);

            case MATRIX_MULTIPLY:
                int[][][] matrices = (int[][][]) payload;
                return MatrixMultiplyTask.multiply(matrices[0], matrices[1]);

            case WORD_COUNT:
                String text = (String) payload;
                Map<String, Integer> counts = WordCountTask.countWords(text);
                return counts.size() + " unique words found";

            default:
                throw new IllegalArgumentException("Unknown task type: " + type);
        }
    }
}
