import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Scanner;

public class Main
{
    public static void main(String[] args) throws NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, IOException, InvalidKeyException
    {
        Scanner input = new Scanner(System.in);
        boolean menuRunning = true;
        while(menuRunning)
        {
            menuRunning = printMenu(input);
        }
    }
    static boolean printMenu(Scanner input) throws NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, IOException, InvalidKeyException
    {
        System.out.println("1. Encrypt File");
        System.out.println("2. Decrypt File");
        System.out.println("3. Quit Application");

        //https://stackoverflow.com/questions/5585779/how-do-i-convert-a-string-to-an-int-in-java
        String textChoice = input.nextLine().trim();
        int choice;
        try
        {
            choice = Integer.parseInt(textChoice);
        }
        catch (NumberFormatException e)
        {
            System.out.println("Please input a number");
            return true;
        }
        if(choice == 1)
        {
            encryptFile(input);
        }
        else if(choice == 2)
        {
            decryptFile(input);
        }
        else if(choice == 3)
        {
            return false;
        }
        else
        {
            System.out.println("Please input a number");
        }

        return true;
    }
    static void encryptFile(Scanner input)
    {
        try {
            System.out.println("Enter file name");
            String fileName = input.nextLine();

            SecretKey key = generateKey();

            String fileContents = readFile(fileName);
            if(fileContents.equals(""))
            {
                return;
            }
            byte[] fileData = fileContents.getBytes(StandardCharsets.UTF_8);

            // Where i found how to encrypt. Slightly more complicated with the iv but i done it without it
            // https://dev.java/learn/security/intro
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encryptedData = cipher.doFinal(fileData);

            String encryptedFileName = fileName + ".encrypted";

            Files.write(Paths.get(encryptedFileName), encryptedData);

            // Where i found how to convert the AES key into something that the end user can read. Section 3
            // https://www.baeldung.com/java-secret-key-to-string
            String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());

            System.out.println("\nFile encrypted successfully!");
            System.out.println("Encrypted file: " + encryptedFileName);
            System.out.println("Encryption key: " + encodedKey);
            System.out.println("Keep this key safe to decrypt your file.");


        } catch (Exception e)
        {
            System.out.println("Error encryption file: " + e.getMessage());
        }
    }
    static void decryptFile(Scanner input) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, IOException
    {
        System.out.println("Please enter file name to decrypt");
        String fileName = input.nextLine();
        // getting all bytes from the file
        // https://stackoverflow.com/questions/858980/file-to-byte-in-java
        byte[] encryptedBytes = Files.readAllBytes(Paths.get(fileName));

        System.out.println("Please enter key");
        String keyString = input.nextLine();
        SecretKey key = convertToSecretKey(keyString);

        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        // converting bytes to string
        String plainText = new String(decryptedBytes, StandardCharsets.UTF_8);

        String decryptedFileName = fileName + ".decrypted";
        Files.writeString(Paths.get(decryptedFileName), plainText, StandardCharsets.UTF_8);

    }
    static public SecretKey generateKey() throws NoSuchAlgorithmException
    {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128);
        SecretKey key = keyGen.generateKey();
        return key;
    }
    static public SecretKey convertToSecretKey(String encodedKey)
    {
        //https://www.baeldung.com/java-secret-key-to-string
        byte[] decodedKey = Base64.getDecoder().decode(encodedKey);
        SecretKey originalKey = new SecretKeySpec(decodedKey, 0, decodedKey.length, "AES");
        return originalKey;
    }
    static public String readFile(String fileName)
    {
        String fileContents = "";
        try {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));
            String line;
            while((line = reader.readLine()) != null)
            {
                fileContents += line + "\n";
            }
            reader.close();
        }
        catch (IOException e)
        {
            System.out.println("Could not open file");
            return "";
        }
        return fileContents;
    }

}
