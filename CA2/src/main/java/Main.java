import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Scanner;

public class Main
{
    public static void main(String[] args)
    {
        Scanner input = new Scanner(System.in);

        input.nextLine();

        encryptFile(input);
    }
    static void printMenu()
    {
        System.out.println("1. Encrypt File");
        System.out.println("2. Decrypt File");
        System.out.println("3. Quit Application");
    }
    static void encryptFile(Scanner input)
    {
        try {
            System.out.println("Enter file name");
            String fileName = input.nextLine();

            SecretKey key = generateKey();

            String fileContents = readFile(fileName);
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
    static public SecretKey generateKey() throws NoSuchAlgorithmException
    {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128);
        SecretKey key = keyGen.generateKey();
        return key;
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
        }
        return fileContents;
    }

}
