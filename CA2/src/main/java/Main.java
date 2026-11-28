import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class Main
{
    public static void main(String[] args)
    {
        boolean running = true;
        System.out.println("===============AES Encryption and Decryption==================");
        while(running)
        {
            printMenu();
        }
    }
    static void printMenu()
    {
        System.out.println("1. Encrypt File");
        System.out.println("2. Decrypt File");
        System.out.println("3. Quit Application");
    }
    static void encryptFile(String fileName)
    {
        System.out.println("Enter the filename to encrypt (e.g. document.txt)");


        String plainText = readFile(fileName);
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