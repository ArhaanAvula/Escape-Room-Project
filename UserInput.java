import java.util.Scanner;

public class UserInput
{
    // Create one Scanner that reads text typed into the console (System.in)
    // "static" means it is shared by the class, and "final" means the Scanner object itself won't be replaced
    private static final Scanner sc = new Scanner(System.in);

    /**
- Reads a line of input.
     *
- @return the user's command in lowercase
     */
    public static String getLine()
    {
        // sc.nextLine() waits for the user to type a line and press Enter,
        // .trim() removes extra spaces at the start and end,
        // and .toLowerCase() makes letters lowercase so commands like "Right" or "RIGHT" match "right"
        return sc.nextLine().trim().toLowerCase();
    }
}
