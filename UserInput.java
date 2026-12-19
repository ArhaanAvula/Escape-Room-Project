
import java.util.Scanner;

public class UserInput
{
    // Scanner used to read player commands
    private static final Scanner sc = new Scanner(System.in);

    /**
     * Reads a line of input.
     *
     * @return the user's command in lowercase
     */
    public static String getLine()
    {
        return sc.nextLine().trim().toLowerCase();
    }
}
