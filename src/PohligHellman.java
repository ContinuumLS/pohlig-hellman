import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;

/*
** Might Be Cool:
** write a program to try and fail to crack it - "Describe how Eve can try to break the system through all possible attacks." might best be documented through implementing attacks
*/
public class PohligHellman {
    /* Basic Steps:
     * 1. Given g^x = h (mod p)
     * 2. Calculate n = order(g)
     * 3. Factor R = prime factorization of n
     * 4. For each prime factor r in R:
     *   a. Calculate g^(n/(r^e)) and h^(n/(r^e))
     *   b. Solve (g^(n/(r^e)))^x = h^(n/(r^e))
     *   c. Solution is x (mod r^e)
     * 5. Solve for all x using CRT
     */

    private BigInteger prime;
    private BigInteger message;

    // Constructors

    public PohligHellman() {
        SecureRandom rand = new SecureRandom();
        message = BigInteger.valueOf(rand.nextInt(1, 50));
        prime = generatePrime();
    }

    public PohligHellman(int m) {
        message = BigInteger.valueOf(m);
        prime = generatePrime();
    }

    public PohligHellman(String m){
        prime = generatePrime();
        byte[] ascii = m.getBytes(StandardCharsets.US_ASCII);
        message = new BigInteger(1, ascii);
    }

    // Mutators

    public static BigInteger generatePrime() {
        BigInteger prime = generateBigPrimeInt(308);
        return prime;
    }

    public BigInteger generateEnKey() {
        // enKey = n st gcd(enKey, prime-1) = 1

        BigInteger enKey;
        BigInteger candidate = generateBigInteger(100);

        while (!isRelativelyPrime(prime.subtract(BigInteger.ONE), candidate)) {
            candidate = generateBigInteger(100);
        }

        enKey = candidate;
        return enKey;
    }

    public BigInteger generateDeKey(BigInteger enKey) {
        // deKey = n st e * d = 1 % prime

        BigInteger deKey;
        deKey = modulusInverse(enKey, prime.subtract(BigInteger.ONE));
        return deKey;
    }

    public BigInteger encrypt(BigInteger message, BigInteger enKey) {
        return modulusPower(message, enKey, prime);
    }

    public BigInteger decrpyt(BigInteger cipherText, BigInteger deKey) {
        return modulusPower(cipherText, deKey, prime);
    }

    public static BigInteger generateBigInteger(int bigIntLength) {
        SecureRandom rand = new SecureRandom();
        BigInteger bigNum = BigInteger.valueOf(rand.nextInt(1, 9));
        for (int i = 0; i < bigIntLength; i++) {
            BigInteger randBig = BigInteger.valueOf(rand.nextInt(0, 10));
            bigNum = bigNum.multiply(BigInteger.TEN.pow(1)).add(randBig);
        }
        bigNum = bigNum.multiply(BigInteger.TEN.pow(1)).add(
            BigInteger.valueOf(2 * (rand.nextInt(0, 5)) + 1));
        return bigNum;
    }

    public static BigInteger generateBigPrimeInt(int bigIntLength) {
        BigInteger bigPrime = BigInteger.ZERO;
        BigInteger candidate = BigInteger.ZERO;
        boolean probPrime = false;
        boolean testResult;

        while (probPrime != true) {
            candidate = generateBigInteger(bigIntLength);
            PrimalityTest pt = new PrimalityTest(candidate);
            testResult = pt.test(10);
            if (testResult == true) {
                bigPrime = candidate;
                probPrime = true;
            }
        }

        return bigPrime;
    }

    public boolean isRelativelyPrime(BigInteger x, BigInteger y) {
        // Euclidean Algorithm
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

    // Observers

    public BigInteger getMessage() {
        return message;
    }

    public BigInteger getPrime() {
        return prime;
    }

    public String decToString(BigInteger decMess){
        byte[] bytes = decMess.toByteArray();
        String og = new String(bytes, StandardCharsets.US_ASCII);
        return og;
    }

    // Util

    private BigInteger modulusInverse(BigInteger value, BigInteger modulus){
        BigInteger prevRem = modulus;
        BigInteger rem = value;
        BigInteger prevCoeff = BigInteger.ZERO;
        BigInteger coeff = BigInteger.ONE;
        BigInteger quot = BigInteger.ZERO;

        while(rem.compareTo(BigInteger.ZERO)!=0){
            quot = prevRem.divide(rem);
             BigInteger nextPrevRem = rem;
            BigInteger nextRem = prevRem.subtract(quot.multiply(rem));

            BigInteger nextPrevCoeff = coeff;
            BigInteger nextCoeff = prevCoeff.subtract(quot.multiply(coeff));

            prevRem = nextPrevRem;
            rem = nextRem;
            prevCoeff = nextPrevCoeff;
            coeff = nextCoeff;
        }

        if (!prevRem.equals(BigInteger.ONE)){ // Throws error if there's no inverse
            throw new ArithmeticException("value and modulus have no inverse");
        }

        return prevCoeff.mod(modulus);
    }

    private BigInteger modulusPower(BigInteger base, BigInteger exponent, BigInteger modulus){

        BigInteger result = BigInteger.ONE;
        base = base.mod(modulus);

        while(exponent.compareTo(BigInteger.ZERO)>0){
            if((exponent.mod(BigInteger.TWO)).compareTo(BigInteger.ONE)==0){
                result = ((result.multiply(base)).mod(modulus));
            }
            base = (base.multiply(base)).mod(modulus);
            exponent = exponent.divide(BigInteger.TWO);
        }

        return result;
    }

    private BigInteger grcd(BigInteger a, BigInteger b) {
        return !b.equals(BigInteger.ZERO)
            ? this.grcd(b, a.mod(b))
            : a;
    }


// Discrete Log Algorithm stuff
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
