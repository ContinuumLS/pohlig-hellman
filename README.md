# Pohlig-Hellman

## Describing the Functionality

Main.java creates a PohligHellman.java object that implements the Pohlig-Hellman exponentiation cipher explained in our group's associated paper. PohligHellman.java utilizes the Miller-Rabin primality test in PrimalityTest.java for its prime-generating functions. DiscreteLogAttack.java implements the Pohlig-Hellman discrete log algorithm to perform a discrete log attack and uses the Baby Step Giant Step algorithm to discover the exponent. This differs from the original paper which used a precomputed lookup table since p was assumed to be very small​.

## Design Philosophy

The stated purpose for the development of this project is to create a program which demonstrates an implementation of the Pohlig-Hellman exponentiation cipher. With that in mind, functions are designed and named in an attempt to clarify the steps of encryption and decryption. Java was chosen for this project based on developer familiarity and ease of implementation. Numbers are stored using the BigInteger class because although this program should not be used for actual cryptographic purposes, the BigInteger class allows the use of number which are the size that would be used in a real implementation. Certain functions from the BigInteger class have bespoke recreations here to show a greater level of detail. Safe primes are used in order to reduce vulnerability discrete log attacks, and so are the default and should be used unless for demonstration purposes. Primes of ~308 digits are used as this is close to the standard of using 1024 bit primes. The specified message run type cannot accept messages larger than the prime because the classical solution of splitting messages into multiple digestable components was deemed out of scope for this project.

## Primary Functions

### PohligHellman (Constructors)

Three main constructors create a PohligHellman object with a safe probable prime. These constructors accept an integer message, a text message, or no message (in which case a random integer is generated). Each also has an overload that accepts whether the prime should be safe. When `isSafe` is false, these overloads use a 12-digit probable prime for the discrete-log demonstration.

### generatePrime

Signature: public static BigInteger generatePrime() // public static BigInteger generatePrime(int length) // public static BigInteger generateSafePrime()

generatePrime() generates a 310-digit probable prime that is not necessarily safe.

generatePrime(length) generates a probable prime with `length + 2` digits. It is included for demonstrations; the discrete-log attack is more understandable and more likely to succeed with a smaller prime.

generateSafePrime() generates a safe probable prime with 156 or 157 digits, where p = 2n + 1 and n is also probably prime. This method is used by the standard constructors. The reasons for using a safe prime are explained in the design philosophy section above. Standard 308 primes are possible but slow to generate.

### Key Generation

#### generateEnKey

Signature: public BigInteger generateEnKey()
Generates a 102-digit encryption key that is relatively prime to prime - 1 so the message can be encoded according to the Pohlig-Hellman cipher.

#### generateDeKey

Signature: public BigInteger generateDeKey(BigInteger enKey)
Generates the decryption key by calling modularInverse on the provided encryption key mod prime-1. This function is provided for demonstration clarity and to ensure the decryption key is always calculated properly, as prime-1 is enforced.

### encrypt/decrypt

Signature: public BigInteger encrypt(BigInteger message, BigInteger enKey) // public BigInteger decrypt(BigInteger cipherText, BigInteger deKey)
Both functions raise a provided message (plaintext or ciphertext accordingly) to some provided number mod some provided modulus. This is achieved using the modularPower function described below. These functions are provided for demonstration clarity and so the caller can clearly see the intended purpose of this mathematical process.

### Generate Big Ints

#### generateBigOddInt

Signature: public static BigInteger generateBigOddInt(int bigIntLength)
Generates an odd integer with `bigIntLength + 2` digits. It starts with a nonzero digit, appends `bigIntLength` random digits, and ends with a random odd digit.

#### generateBigPrimeInt

Signature: public static BigInteger generateBigPrimeInt(int bigIntLength)
Generates a probable prime with `bigIntLength + 2` digits by looping to test candidates from generateBigOddInt() with the Miller-Rabin primality test (described below). It returns the first candidate that passes.

#### generateBigSafePrimeInt

Signature: public static BigInteger generateBigSafePrimeInt(int bigIntLength)
Generates a safe probable prime p = 2n + 1 by testing each candidate n and then testing 2n + 1 for probable primality. The candidate n has `bigIntLength + 2` digits and the returned prime has either `bigIntLength + 2` or `bigIntLength + 3` digits.

### Utility / Helpers

#### isRelativelyPrime

Signature: public boolean isRelativelyPrime(BigInteger x, BigInteger y)
Computes whether the two BigInteger values are relatively prime by passing them to the gcd function (explained below). This is used as a loop condition in generateEnKey.

#### modularInverse

Signature: private BigInteger modularInverse(BigInteger value, BigInteger modulus)
Computes the modular inverse of a passed value mod the provided modulus using the extended Euclidean algorithm

#### modularPower

Signature: private BigInteger modularPower(BigInteger base, BigInteger exponent, BigInteger modulus)
Computes the base raised to the exponent mod the provided modulus by squaring and multiplying

#### gcd

Signature: private BigInteger gcd(BigInteger a, BigInteger b)
Computes the greatest common divisor of two BigInteger values using the Euclidean algorithm.

### PrimalityTest

#### PrimalityTest (Constructor)

Signature: public PrimalityTest(BigInteger n)
Creates a primality tester for `n` and stores `n - 1` for the calculations.

#### test

Signature: public boolean test(int k) // public boolean test()
`test()` runs four Miller-Rabin rounds by calling `test(4)`. `test(k)`  runs `k` > 3 rounds and returns `true` if `n` is probably prime or `false` if a round identifies it as composite. `k` should be positive.

#### millerRabin

Signature: private boolean millerRabin(BigInteger d)
Performs one Miller-Rabin round using the odd part `d` of `n - 1`. Returns `false` if the round identifies `n` as composite and `true` if the round passes.

## Using the Program

### DiscreteLogAttack

#### getOrder

Signature: public BigInteger getOrder()
Returns the multiplicative order computed by the constructor.

#### attack

Signature: public BigInteger attack()
Finds an exponent `x` such that `m^x ≡ c (mod p)` using the Pohlig-Hellman algorithm, baby-step giant-step, and the Chinese remainder theorem. Returns the exponent modulo the order of `m`; throws `ArithmeticException` if the ciphertext is not a power of the message or the attack cannot verify a solution.

#### babyStepGiantStep

Signature: private BigInteger babyStepGiantStep(BigInteger Y, BigInteger c, BigInteger q, BigInteger p)
Finds a discrete logarithm `d` satisfying `Y^d ≡ c (mod p)` for the subgroup order `q`, using baby-step giant-step. Throws `ArithmeticException` if it finds no solution.

#### crt

Signature: private BigInteger crt(ArrayList<BigInteger[]> residues)
Combines exponent residues and their pairwise-coprime moduli with the Chinese remainder theorem.

#### order

Signature: private BigInteger order(BigInteger a, BigInteger p)
Computes the multiplicative order of `a` modulo `p` by factoring `p - 1` and reducing the candidate order. Throws `ArithmeticException` if `a` is congruent to zero modulo `p`.

#### factorize

Signature: private BigInteger[][] factorize(BigInteger n)
Returns the prime factorization of positive `n` as `[prime, exponent]` pairs. Uses trial division, so factoring large values can take a long time. Throws `ArithmeticException` if `n` is not positive.

### Run Methods

## Run with Specified Message (1)

When running with a specified message, the terminal will prompt the user for a particular message then walk through the steps of the Pohlig-Hellman exponentiation cipher using the user's specified message. Of note is that if the message in BigInteger format is larger than the prime, the program will not return the message properly, as the encrypt and decrypt functions reduce the message. The reasons for this functionality are explained in the design philosophy section. This run method is indicated with the command 1.

## Run without Specified Message (2)

When running without a specified message, the program walks through the steps of the Pohlig-Hellman exponentiation cipher with a randomly generated integer message between 1 and 999. This run method is indicated with the command 2.

## Run with Specified Message & Discrete Log Attack (3)

When running with a specified message and a discrete log attack, the PohligHellman object is generated with a 12-digit probable prime without enforced safety. This is done to ensure a more likely success of the discrete log attack, as this method is for demonstration purposes. This run method is indicated with the command 3.
