import java.math.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String welcomeString = "Possible run types:\n" +
        "\nRun w/ specified message: 1" +
        "\nRun w/o specified message (random integer message will be generated): 2" +
        "\nRun w/ specified message & discrete log attack: 3" +
        "\nCancel run: 4" +
        "\nEnter a run method: ";

        Scanner scanner = new Scanner(System.in);

        System.out.print(welcomeString);

        // Reads as string

        boolean isRun = false;
        while(!isRun){
            String input = scanner.nextLine();
            if(input.equals("1") || input.equals("wm")){
                isRun = true;
                run(scanner);
            }
            else if(input.equals("2") || input.equals("wom")){
                isRun = true;
                runNoMessage();
            }
            else if(input.equals("3") || input.equals("dla")){
                isRun = true;
                runAttack(scanner);
            }
            else if(input.equals("4") || input.equals("exit")){
                isRun = true;
                System.out.println("Exiting...");
            }
            else{
                System.out.println("Please enter a valid command");
            }
        }

        scanner.close();
    }

    public static void run(Scanner scanner) {
        System.out.print("Enter a message: ");

        // Reads as string
        String input = scanner.nextLine();

        int number = 0;
        boolean isInteger = false;

        try {
            // Try converting the input to an integer
            number = Integer.parseInt(input.trim());
            isInteger = true;
        } catch (NumberFormatException e) {} // Catch exception if input is not an integer

        PohligHellman ph;
        if(isInteger) {
            ph = new PohligHellman(number);
        } else {
            ph = new PohligHellman(input);
        }

        BigInteger message = ph.getMessage();
        printInitMsg(message);
        printMod(ph.getPrime());

        BigInteger enKey = ph.generateEnKey();
        BigInteger deKey = ph.generateDeKey(enKey);

        BigInteger ciphText = ph.encrypt(message, enKey);
        printCipherText(ciphText);

        BigInteger decMessage = ph.decrypt(ciphText, deKey);
        printDecryptedBI(decMessage);

        String decStringMessage = ph.decToString(decMessage);
        printDecryptedString(decStringMessage);
    }

    public static void runNoMessage() {
        PohligHellman ph = new PohligHellman();

        BigInteger message = ph.getMessage();
        printInitMsg(message);
        printMod(ph.getPrime());

        BigInteger enKey = ph.generateEnKey();
        BigInteger deKey = ph.generateDeKey(enKey);

        BigInteger ciphText = ph.encrypt(message, enKey);
        printCipherText(ciphText);

        BigInteger decMessage = ph.decrypt(ciphText, deKey);

        printDecryptedBI(decMessage);
    }

    public static void runAttack(Scanner scanner){
        System.out.print("Enter a message: ");

        // Reads as string
        String input = scanner.nextLine();

        int number = 0;
        boolean isInteger = false;

        try {
            // Try converting the input to an integer
            number = Integer.parseInt(input.trim());
            isInteger = true;
        } catch (NumberFormatException e) {} // Catch exception if input is not an integer

        PohligHellman ph;
        if(isInteger) {
            ph = new PohligHellman(number, false);
        } else {
            ph = new PohligHellman(input, false);
        }

        BigInteger message = ph.getMessage();
        printInitMsg(message);
        BigInteger prime = ph.getPrime();
        printMod(prime);

        BigInteger enKey = ph.generateEnKey();
        BigInteger deKey = ph.generateDeKey(enKey);

        BigInteger ciphText = ph.encrypt(message, enKey);
        printCipherText(ciphText);

        try {
            DiscreteLogAttack eve = new DiscreteLogAttack(message, ciphText, prime);
            System.out.println("\nEve is intercepting...");
            BigInteger retrieved = eve.attack();
            System.out.println("Eve stole " + retrieved);
            BigInteger eveKey = retrieved.modInverse(eve.getOrder());
            BigInteger decrypted = ph.decrypt(ciphText, eveKey);
            System.out.println("Eve decrypts " + decrypted);
            System.out.println("Eve finds " + ph.decToString(decrypted));
        } catch (ArithmeticException e) {
            System.out.println("The attack failed!");
        }

        BigInteger decMessage = ph.decrypt(ciphText, deKey);
        printDecryptedBI(decMessage);

        String decStringMessage = ph.decToString(decMessage);
        printDecryptedString(decStringMessage);
    }

    private static void printInitMsg(BigInteger message) {
        System.out.println("\nYour initial message is " + message);
    }

    private static void printMod(BigInteger prime) {
        System.out.println("Your prime number is " + prime);
    }

    private static void printCipherText(BigInteger ciphText) {
        System.out.println("Cipher text is " + ciphText);
    }

    private static void printDecryptedBI(BigInteger decMessage) {
        System.out.println("\nDecrypted message as # is " + decMessage);
    }

    private static void printDecryptedString(String decStringMessage) {
        System.out.println("Decrypted message as String is " + decStringMessage);
    }
}