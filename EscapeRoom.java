/*
- Problem 1.4.1: Escape Room
 *
- This program allows a player to navigate an escape room,
- collect prizes, spring traps, and reach the exit.
 */

public class EscapeRoom
{
    public static void main(String[] args)
    {
        // Show the welcome message and basic rules
        System.out.println("Welcome to EscapeRoom!");
        System.out.println("Get to the other side of the room, avoiding walls and invisible traps.");
        System.out.println("Pick up all the prizes!\n");

        // Make the game object and set up the board
        GameGUI game = new GameGUI();
        game.createBoard();

        // How many pixels one step moves
        int m = 60;

        // Track the player's score and whether the game is still running
        int score = 0;
        boolean play = true;

        // Keep asking for commands until the player quits or ends the game
        while (play)
        {
            System.out.print("\nEnter command: ");

            // Get what the player typed
            String input = UserInput.getLine();

            // Show all available commands
            if (input.equals("help") || input.equals("?"))
            {
                System.out.println("\nAvailable Commands:");
                System.out.println("right, left, up, down (or r, l, u, d)");
                System.out.println("jump or jr - Jump right");
                System.out.println("jl - Jump left");
                System.out.println("ju - Jump up");
                System.out.println("jd - Jump down");
                System.out.println("jumpright, jumpleft, jumpup, jumpdown");
                System.out.println("pickup or p - Pick up a prize");
                System.out.println("trap, spring, or st - Spring a trap");
                System.out.println("replay - Restart the board");
                System.out.println("quit or q - Quit the game");
                System.out.println("end - End the game");
            }

            // Move one space right, left, up, or down
            else if (input.equals("right") || input.equals("r"))
            {
                score++;
                score += game.movePlayer(m, 0);
                System.out.println("Current score: " + score);
            }
            else if (input.equals("left") || input.equals("l"))
            {
                score++;
                score += game.movePlayer(-m, 0);
                System.out.println("Current score: " + score);
            }
            else if (input.equals("up") || input.equals("u"))
            {
                score++;
                score += game.movePlayer(0, -m);
                System.out.println("Current score: " + score);
            }
            else if (input.equals("down") || input.equals("d"))
            {
                score++;
                score += game.movePlayer(0, m);
                System.out.println("Current score: " + score);
            }

            // Jump two spaces right, left, up, or down
            else if (input.equals("jump") || input.equals("jr")
                    || input.equals("jumpright"))
            {
                score++;
                score += game.movePlayer(2 * m, 0);
                System.out.println("Current score: " + score);
            }
            else if (input.equals("jl") || input.equals("jumpleft"))
            {
                score++;
                score += game.movePlayer(-2 * m, 0);
                System.out.println("Current score: " + score);
            }
            else if (input.equals("ju") || input.equals("jumpup"))
            {
                score++;
                score += game.movePlayer(0, -2 * m);
                System.out.println("Current score: " + score);
            }
            else if (input.equals("jd") || input.equals("jumpdown"))
            {
                score++;
                score += game.movePlayer(0, 2 * m);
                System.out.println("Current score: " + score);
            }

            // Try to pick up a prize at the player's spot
            else if (input.equals("pickup") || input.equals("p"))
            {
                score += game.pickupPrize();
                System.out.println("Current score: " + score);
            }

            // Check if there is a trap at the current spot and spring it
            else if (input.equals("trap") || input.equals("spring")
                    || input.equals("st"))
            {
                if (game.isTrap(0, 0))
                {
                    score += game.springTrap(0, 0);
                    System.out.println("You gained 5 points!");
                    System.out.println("Current score: " + score);
                }
                else
                {
                    // Lose 5 points if there is no trap here
                    System.out.println("No trap here!");
                    score -= 5;
                    System.out.println("You lost 5 points.");
                    System.out.println("Current score: " + score);
                }
            }

            // Print stats, reset the board, and update the score
            else if (input.equals("replay"))
            {
                System.out.println("\nGame Summary:");
                System.out.println("Score before replay: " + score);
                System.out.println("Steps taken: " + game.getSteps());

                score += game.replay();

                System.out.println("The board has been reset!");
                System.out.println("Current score: " + score);
            }

            // Ask for confirmation before quitting the game
            else if (input.equals("quit") || input.equals("q")
                    || input.equals("end"))
            {
                System.out.print("Are you sure you want to quit? (yes/no): ");
                String confirm = UserInput.getLine();
                if (confirm.equals("yes") || confirm.equals("y"))
                {
                    play = false;
                }
                else
                {
                    System.out.println("Continuing game.");
                }
            }

            // Subtract 5 points and remind the player how to view valid commands
            else
            {
                System.out.println("Invalid command! You lose 5 points.");
                score -= 5;
                System.out.println("Current score: " + score);
                System.out.println("Type 'help' or '?' to see available commands.");
            }
        }

        // Add any end-of-game points
        score += game.endGame();

        // Print the final score and total steps
        System.out.println("\n========== GAME OVER ==========");
        System.out.println("Final score: " + score);
        System.out.println("Total steps: " + game.getSteps());
        System.out.println("================================");
    }
}
