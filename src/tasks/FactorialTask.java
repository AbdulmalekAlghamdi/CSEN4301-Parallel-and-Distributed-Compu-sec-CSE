package tasks;

import java.math.BigInteger;

/**
 * Computes the factorial of a given number using BigInteger
 * to handle very large results.
 */
public class FactorialTask {

    public static BigInteger computeFactorial(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Factorial undefined for negative numbers");
        }
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }
}
