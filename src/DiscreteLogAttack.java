import java.math.BigInteger;
import java.util.ArrayList;

public class DiscreteLogAttack {

    private BigInteger grcd(BigInteger a, BigInteger b) {
        return !b.equals(BigInteger.ZERO)
            ? this.grcd(b, a.mod(b))
            : a;
    }

    public boolean isRelativelyPrime(BigInteger x, BigInteger y) {
        // We want to make this a safe prime probably
        BigInteger a;
        BigInteger b;
        if (x.compareTo(y) > 0) {
            a = x;
            b = y;
        } else if (x.equals(y)) {
            return false;
        } else {
            a = y;
            b = x;
        }
        return grcd(a, b).equals(BigInteger.ONE);
    }
   
    // JC: Below are for the Pohlig-Hellman discrete log algorithm, not the
    // cipher. Could be potentially useful in demonstrating an attack?
    private BigInteger order(BigInteger a, BigInteger n) {
        // Basic Assertion: gcd(a,n) != 1 => a,n are not coprime
        if (!this.isRelativelyPrime(a, n)) {
            throw new ArithmeticException("a and n must be coprime (1)");
        }

        BigInteger res = BigInteger.ONE;
        BigInteger k = BigInteger.ONE;

        while (k.compareTo(n) < 0) { // k < n
            res = res.multiply(a).mod(n);
            if (res.equals(BigInteger.ONE)) {
                return k;
            }
            k = k.add(BigInteger.ONE);
        }

        throw new ArithmeticException("a and n must be coprime (2)");
    }

    /**
     * Returns a 2D array consisting of the prime factorization of n.
     *
     * Each element in the array is of the convention [prime, exponent]
     * @param n the BigInteger to factor
     * @return an array of prime-exponent pairs that make up n's prime
     *         factorization
     */
    private int[][] factorize(BigInteger n) {
        ArrayList<Integer[]> factors = new ArrayList<>();
        while (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
            if (factors.isEmpty()) {
                factors.add(new Integer[]{2, 1});
            } else {
                factors.getLast()[1]++;
            }
            n = n.divide(BigInteger.TWO);
        }

        // JC: Fingers crossed that this doesn't crash. BigInteger objects are
        // a memory cost. Would like to avoid polluting memory with them if
        // possible.
        for (int i = 3; i * i <= n.intValueExact(); i += 2) {
            while (n.mod(new BigInteger(""+i)).equals(BigInteger.ZERO)) {
                if (factors.getLast()[0] != i) {
                    factors.add(new Integer[]{i, 1});
                } else {
                    factors.getLast()[1]++;
                }
                n = n.divide(new BigInteger(""+i));
            }
        }

        if (n.compareTo(BigInteger.TWO) > 0) {
            factors.add(new Integer[]{n.intValueExact(), 1});
        }

        return (int[][]) factors.toArray();
    }
}
