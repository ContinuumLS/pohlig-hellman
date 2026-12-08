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
        System.out.println("Your initial message is " + message);
        System.out.println("Your prime number is " + ph.getPrime());

        BigInteger enKey = ph.generateEnKey();
        BigInteger deKey = ph.generateDeKey(enKey);

        BigInteger ciphText = ph.encrypt(message, enKey);
        System.out.println("Cipher text is " + ciphText);

        BigInteger decMessage = ph.decrypt(ciphText, deKey);

        System.out.println("Decrypted message as # is " + decMessage + "!");

        String decStringMessage = ph.decToString(decMessage);
        System.out.println("Decrypted message as String is " + decStringMessage + "!");
    }

    public static void runNoMessage() {
        PohligHellman ph = new PohligHellman();

        BigInteger message = ph.getMessage();
        System.out.println("Your initial message is " + message);
        System.out.println("Your prime number is " + ph.getPrime());

        BigInteger enKey = ph.generateEnKey();
        BigInteger deKey = ph.generateDeKey(enKey);

        BigInteger ciphText = ph.encrypt(message, enKey);
        System.out.println("Cipher text is " + ciphText);

        BigInteger decMessage = ph.decrypt(ciphText, deKey);

        System.out.println("Decrypted message as # is " + decMessage + "!");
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
        DiscreteLogAttack dla = new DiscreteLogAttack();

        BigInteger message = ph.getMessage();
        System.out.println("Your initial message is " + message);
        BigInteger prime = ph.getPrime();
        System.out.println("Your prime number is " + prime);

        BigInteger enKey = ph.generateEnKey();
        BigInteger deKey = ph.generateDeKey(enKey);

        BigInteger ciphText = ph.encrypt(message, enKey);
        System.out.println("Cipher text is " + ciphText);

        //dla.attack(ciphText, message, prime);

        BigInteger decMessage = ph.decrypt(ciphText, deKey);

        System.out.println("Decrypted message as # is " + decMessage + "!");

        String decStringMessage = ph.decToString(decMessage);
        System.out.println("Decrypted message as String is " + decStringMessage + "!");
    }
    
}