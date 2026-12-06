import java.math.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        run();
    }

    public static void run() {

        Scanner scanner = new Scanner(System.in);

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
        
        scanner.close();

        PohligHellman ph;
        if(isInteger) {
            ph = new PohligHellman(number);
        } else {
            ph = new PohligHellman(input);
        }

        BigInteger message = ph.getMessage();
        System.out.println("Your initial message is " + message);
        System.out.println("Your prime number is " + ph.getPrime());

        BigInteger enKey = ph.generateEnKey();
        BigInteger deKey = ph.generateDeKey(enKey);

        BigInteger ciphText = ph.encrypt(message, enKey);
        System.out.println("\nCipher text is " + ciphText);

        BigInteger decMessage = ph.decrypt(ciphText, deKey);

        System.out.println("\nDecrypted message as # is " + decMessage + "!");

        String decStringMessage = ph.decToString(decMessage);
        System.out.println("\nDecrypted message as String is " + decStringMessage + "!");
    }
    
}