package tasks;

/**
 * Multiplies two square matrices.
 * O(n^3) complexity - excellent CPU-intensive benchmark.
 */
public class MatrixMultiplyTask {

    public static int[][] multiply(int[][] A, int[][] B) {
        int n = A.length;
        int m = B[0].length;
        int p = B.length;

        if (A[0].length != p) {
            throw new IllegalArgumentException("Matrix dimensions don't match");
        }

        int[][] C = new int[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                int sum = 0;
                for (int k = 0; k < p; k++) {
                    sum += A[i][k] * B[k][j];
                }
                C[i][j] = sum;
            }
        }
        return C;
    }
}
