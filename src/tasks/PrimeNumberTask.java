package tasks;

import java.util.ArrayList;
import java.util.List;

/**
 * Computes all prime numbers in a given range [start, end].
 * CPU-intensive task ideal for demonstrating parallelism benefits.
 */
public class PrimeNumberTask {

    public static List<Integer> findPrimes(int start, int end) {
        List<Integer> primes = new ArrayList<>();
        for (int i = Math.max(start, 2); i <= end; i++) {
            if (isPrime(i)) {
                primes.add(i);
            }
        }
        return primes;
    }

    private static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        int sqrt = (int) Math.sqrt(n);
        for (int i = 3; i <= sqrt; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }
}
