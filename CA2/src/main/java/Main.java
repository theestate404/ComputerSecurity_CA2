import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Scanner;

public class Main
{
    static final String ENCRYPTED_EXTENSION = ".encrypted";
    static final String TEXT_EXTENSION = ".txt";
    static final String AES_ALGORITHM = "AES";
    static final int KEY_SIZE_IN_BITS = 128;

    public static void main(String[] args)
    {
        Scanner input = new Scanner(System.in);
        boolean menuRunning = true;
        while(menuRunning)
        {
            menuRunning = printMenu(input);
        }
    }
    static boolean printMenu(Scanner input)
    {
        System.out.println("1. Encrypt File");
        System.out.println("2. Decrypt File");
        System.out.println("3. Quit Application");

        int choice = readMenuChoice(input, 3);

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

        return true;
    }
    static int readMenuChoice(Scanner input, int numberOfOptions)
    {
        System.out.print("Enter choice: ");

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
            return -1;
        }

        if(choice < 1 || choice > numberOfOptions)
        {
            System.out.println("Please input a number between 1 and " + numberOfOptions);
            return -1;
        }
        return choice;
    }
    static String chooseFile(Scanner input, String title, String action, String description, String extension)
    {
        while(true)
        {
            System.out.println("\n-----------" + title + "-----------");
            System.out.println("1. Type a file");
            System.out.println("2. Choose from disk");
            System.out.println("3. Back");

            int menuChoice = readMenuChoice(input, 3);

            if(menuChoice == 1)
            {
                System.out.println("Please enter file name to " + action);
                return input.nextLine().trim();
            }
            else if(menuChoice == 2)
            {
                String chosenFileName = getFileName(description, extension);
                if(chosenFileName != null)
                {
                    return chosenFileName;
                }
                System.out.println("No file selected");
            }
            else if(menuChoice == 3)
            {
                return null;
            }
        }
    }
    static void encryptFile(Scanner input)
    {
        String fileName = chooseFile(input, "Encryption", "encrypt", "Text files", "txt");

        if(fileName == null)
        {
            return;
        }
        if(fileName.isBlank())
        {
            System.out.println("No file selected");
            return;
        }
        if(fileName.endsWith(ENCRYPTED_EXTENSION))
        {
            System.out.println("File is already encrypted");
            return;
        }
        if(!fileName.toLowerCase().endsWith(TEXT_EXTENSION))
        {
            System.out.println("Only .txt files can be encrypted");
            return;
        }
        try {
            byte[] fileData = Files.readAllBytes(Paths.get(fileName));

            if (fileData.length == 0)
            {
                System.out.println("The file is empty");
                return;
            }

            SecretKey key = generateKey();

            // Where i found how to encrypt. Slightly more complicated with the iv but i done it without it
            // https://dev.java/learn/security/intro
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encryptedData = cipher.doFinal(fileData);

            String encryptedFileName = fileName + ENCRYPTED_EXTENSION;

            Files.write(Paths.get(encryptedFileName), encryptedData);

            // Where i found how to convert the AES key into something that the end user can read. Section 3
            // https://www.baeldung.com/java-secret-key-to-string
            String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());

            System.out.println("\nFile encrypted successfully!");
            System.out.println("Encrypted file: " + encryptedFileName);
            System.out.println("Encryption key: " + encodedKey);
            System.out.println("Keep this key safe to decrypt your file.");


        } catch (NoSuchFileException e)
        {
            System.out.println("File not found: " + fileName);
        }
        catch(IOException e)
        {
            System.out.println("Could not read or write file: " + e.getMessage());
        }
        catch(Exception e)
        {
            System.out.println("Error encrypting file: " + e.getMessage());
        }
    }
    static void decryptFile(Scanner input){
        String fileName = chooseFile(input, "Decryption", "decrypt", "Encrypted files", "encrypted");
        if(fileName == null)
        {
            return;
        }
        if (fileName.isBlank())
        {
            System.out.println("No file selected");
            return;
        }
        if (!fileName.endsWith(ENCRYPTED_EXTENSION))
        {
            System.out.println("That file is not an encrypted file");
            return;
        }
        try
        {
            // getting all bytes from the file
            // https://stackoverflow.com/questions/858980/file-to-byte-in-java
            byte[] encryptedBytes = Files.readAllBytes(Paths.get(fileName));


            System.out.println("Please enter key");
            String keyString = input.nextLine();
            SecretKey key = convertToSecretKey(keyString);

            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            // converting bytes to string
            String plainText = new String(decryptedBytes, StandardCharsets.UTF_8);

            String decryptedFileName = fileName.replace(".txt.encrypted", "(decrypted).txt");
            Files.writeString(Paths.get(decryptedFileName), plainText, StandardCharsets.UTF_8);
            System.out.println("File decrypted");
        }

        catch(NoSuchFileException exception)
        {
            System.out.println("File not found: " + fileName);
        }
        catch(BadPaddingException | IllegalBlockSizeException exception)
        {
            System.out.println("Decryption failed: wrong key or file was not encrypted");
        }
        catch(InvalidKeyException | IllegalArgumentException exception)
        {
            System.out.println("Key isn't valid");
        }
        catch(IOException exception)
        {
            System.out.println("Could not read or write file: " + exception.getMessage());
        }
        catch(Exception exception)
        {
            System.out.println("Error decrypting file: " + exception.getMessage());
        }


    }
    static public SecretKey generateKey() throws NoSuchAlgorithmException
    {
        KeyGenerator keyGen = KeyGenerator.getInstance(AES_ALGORITHM);
        keyGen.init(KEY_SIZE_IN_BITS);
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
    // Where i found how to select a file via a popup
    //https://www.youtube.com/watch?v=gMVkp8108f0
    public static String getFileName(String description, String extension)
    {
        String filePath = null; //default file name
        JFileChooser chooser = new JFileChooser();
        chooser.setCurrentDirectory(new File("Documents"));

        //Only showing txt files
        // https://docs.oracle.com/javase/8/docs/api/javax/swing/JFileChooser.html#setAcceptAllFileFilterUsed-boolean
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter(description, extension));
        //Had an issue where the popup would be behind the IDE and here is the fix
        // Where i found out about JFrame
        // https://www.geeksforgeeks.org/java/java-swing-jfilechooser/

        JFrame frame = new JFrame();

        //How i found out how to center the frame because it was always on the top left
        // https://stackoverflow.com/questions/65552872/how-do-i-center-a-jframe
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        // Checked the docs for JFrame to find how to set the pop up on top
        // https://docs.oracle.com/javase/8/docs/api/java/awt/Window.html#setAlwaysOnTop-boolean-
        frame.setAlwaysOnTop(true);

        int result = chooser.showOpenDialog(frame);

        frame.dispose();

        if(result == JFileChooser.APPROVE_OPTION)
        {
            File selectedFile = chooser.getSelectedFile();
            filePath = selectedFile.getAbsolutePath();
        }
        return filePath;
    }
}
