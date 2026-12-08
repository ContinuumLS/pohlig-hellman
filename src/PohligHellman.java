import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;

/*
** Might Be Cool:
** write a program to try and fail to crack it - "Describe how Eve can try to
** break the system through all possible attacks." might best be documented
** through implementing attacks
*/
public class PohligHellman {
    /* Basic Idea:
     * 1. Alice and Bob agree on a prime p as a public modulus.
     * 2. Bob chooses a public encryption exponent e and a private decryption
     *    exponent d such that both satisfy
     *        ed = 1 (mod p-1)
     *    NOTICE: d is the modular inverse of e (mod p-1).
     * 3. Alice has a plain message M she wants to send to Bob, encrypted as
     *        C = M^e (mod p)
     * 4. Bob receives C and calculates
     *        M' = C^d (mod p)
     *           = (M^e)^d (mod p)
     *           = M^ed (mod p)
     * 5. Since d was chosen such that ed = 1 (mod p-1) => there exists an
     *    integer k such that
     *        ed = 1 + k(p-1)
     * 6. Substituting for ed, Bob calculates
     *        M' = M^(1 + k(p-1)) (mod p)
     *           = M(M^(p-1))^k (mod p)
     *           = M(1)^k (mod p) [by FLT]
     *           = M (mod p)
     */

    private BigInteger prime;
    private BigInteger message;

    // Constructors

    public PohligHellman() {
        SecureRandom rand = new SecureRandom();
        message = BigInteger.valueOf(rand.nextInt(1, 50));
        prime = generateSafePrime();
    }

    public PohligHellman(int m) {
        message = BigInteger.valueOf(m);
        prime = generateSafePrime();
    }

    public PohligHellman(String m){
        byte[] ascii = m.getBytes(StandardCharsets.US_ASCII);
        message = new BigInteger(1, ascii);
        prime = generateSafePrime();
    }

    public PohligHellman(boolean isSafe) {
        SecureRandom rand = new SecureRandom();
        message = BigInteger.valueOf(rand.nextInt(1, 50));
        if(isSafe == true){
            prime = generateSafePrime();
        }
        else{
            prime = generatePrime();
        }
    }

    public PohligHellman(int m, boolean isSafe) {
        message = BigInteger.valueOf(m);
        if(isSafe == true){
            prime = generateSafePrime();
        }
        else{
            prime = generatePrime();
        }
    }

    public PohligHellman(String m, boolean isSafe){
        byte[] ascii = m.getBytes(StandardCharsets.US_ASCII);
        message = new BigInteger(1, ascii);
        if(isSafe == true){
            prime = generateSafePrime();
        }
        else{
            prime = generatePrime();
        }
    }


    // Mutators

    public static BigInteger generatePrime() {
        BigInteger prime = generateBigPrimeInt(308);
        return prime;
    }

    public static BigInteger generateSafePrime() {
        BigInteger prime = generateBigPrimeInt(154);
        return prime;
    }

    public BigInteger generateEnKey() {
        // enKey = n st gcd(enKey, prime-1) = 1

        BigInteger enKey;
        BigInteger candidate = generateBigOddInteger(100);

        while (!isRelativelyPrime(prime.subtract(BigInteger.ONE), candidate)) {
            candidate = generateBigOddInteger(100);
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

    public static BigInteger generateBigOddInteger(int bigIntLength) {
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
            candidate = generateBigOddInteger(bigIntLength);
            PrimalityTest pt = new PrimalityTest(candidate);
            testResult = pt.test(10);
            if (testResult == true) {
                bigPrime = candidate;
                probPrime = true;
            }
        }

        return bigPrime;
    }

    public static BigInteger generateBigSafePrimeInt(int bigIntLength) {
        BigInteger bigSafePrime = BigInteger.ZERO;
        BigInteger candidate = BigInteger.ZERO;
        BigInteger bigCandidate = BigInteger.ZERO;
        boolean probSafePrime = false;
        boolean testResult = false;
        boolean safeTestResult = false;

        while (probSafePrime != true) {
            probSafePrime = false;
            testResult = false;
            safeTestResult = false;
            candidate = generateBigOddInteger(bigIntLength);
            PrimalityTest pt = new PrimalityTest(candidate);
            testResult = pt.test(10);
            if (testResult == true) {
                bigCandidate = (candidate.multiply(BigInteger.TWO)).add(BigInteger.ONE);
                PrimalityTest bpt = new PrimalityTest(bigCandidate);
                safeTestResult = bpt.test(10);
                if (safeTestResult == true) {
                    bigSafePrime = bigCandidate;
                    probSafePrime = true;
                }
            }
        }
        return bigSafePrime;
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
