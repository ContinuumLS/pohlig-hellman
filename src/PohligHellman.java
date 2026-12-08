import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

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

    // If no message is provided, generates a random message between 1 and 50
    // assumes safe prime
    public PohligHellman() {
        SecureRandom rand = new SecureRandom();
        message = BigInteger.valueOf(rand.nextInt(1, 1000));
        prime = generateSafePrime();
    }

    // Creates message if message is provided as an integer
    // assumes safe prime
    public PohligHellman(int m) {
        message = BigInteger.valueOf(m);
        prime = generateSafePrime();
    }

    /*  Creates message if messsage is provided as string, 
    converting to ascii, then big integer for handling 
    ** assumes safe prime                               */
    public PohligHellman(String m){
        byte[] ascii = m.getBytes(StandardCharsets.US_ASCII);
        message = new BigInteger(1, ascii);
        prime = generateSafePrime();
    }

    // If no message is provided, generates a random message between 1 and 50
    // decides safe prime based on input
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

    // Creates message if message is provided as an integer
    // decides safe prime based on input (currently generates small prime for DLA **NOT SAFE**)
    public PohligHellman(int m, boolean isSafe) {
        message = BigInteger.valueOf(m);
        if(isSafe == true){
            prime = generateSafePrime();
        }
        else{
            prime = generatePrime(10);
        }
    }

    /*  Creates message if messsage is provided as string, 
    converting to ascii, then big integer for handling 
    ** decides safe prime based on input                */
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

    // mutators

    // mutators but not mutators so change this

    // Generates a big number (308 digits long) that is probably prime
    public static BigInteger generatePrime() {
        BigInteger prime = generateBigPrimeInt(308);
        return prime;
    }

    // Generates a number of specified length in digits that is probably prime (for demonstration, **NOT SAFE**)
    public static BigInteger generatePrime(int length) {
        BigInteger prime = generateBigPrimeInt(length);
        return prime;
    }

    // Generates a big number (308 digits long) that is probably a safe prime (2n+1)=p where n is prime
    public static BigInteger generateSafePrime() {
        BigInteger prime = generateBigPrimeInt(154);
        return prime;
    }

    // Generates the Encryption Key
    public BigInteger generateEnKey() {
        // Encryption key must equal n such that gcd(encryptionKey, prime-1) = 1

        BigInteger enKey;
        BigInteger candidate = generateBigOddInteger(100);

        while (!isRelativelyPrime(prime.subtract(BigInteger.ONE), candidate)) { // generates a candidate until is is
            candidate = generateBigOddInteger(100);                  // coprime with the prime-1
        }

        enKey = candidate; // since loop is escaped, candidate is valid and returned as the enKey
        return enKey;
    }

    // Generates the Dectryption Key
    public BigInteger generateDeKey(BigInteger enKey) {
        // deKey = n st e * d = 1 % prime

        BigInteger deKey;
        deKey = modulusInverse(enKey, prime.subtract(BigInteger.ONE));
        return deKey;
    }

    // Encrypts the message by raising it to the power of the enKey mod p
    public BigInteger encrypt(BigInteger message, BigInteger enKey) {
        return modulusPower(message, enKey, prime);
    }

    // Decrypts the encrypted message by raising it to the power of the deKey mod p
    public BigInteger decrypt(BigInteger cipherText, BigInteger deKey) {
        return modulusPower(cipherText, deKey, prime);
    }

    /* Generates a random BigInteger of length bigIntLength
    digits that is odd and could be prime */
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
}
