
/*
 * Problem 1.4.1: Escape Room
 *
 * This program allows a player to navigate an escape room,
 * collect prizes, spring traps, and reach the exit.
 */

public class EscapeRoom
{
    public static void main(String[] args)
    {
        // Welcome message
        System.out.println("Welcome to EscapeRoom!");
        System.out.println("Get to the other side of the room, avoiding walls and invisible traps.");
        System.out.println("Pick up all the prizes!\n");

        // Create game and board
        GameGUI game = new GameGUI();
        game.createBoard();

        // Size of one movement space
        int m = 60;

        int score = 0;
        boolean play = true;

        // Main game loop
        while (play)
        {
            System.out.print("\nEnter command: ");

            // Read player input
            String input = UserInput.getLine();

            // Help menu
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

            // Basic movement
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

            // Jump movement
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

            // Pick up a prize
            else if (input.equals("pickup") || input.equals("p"))
            {
                score += game.pickupPrize();
                System.out.println("Current score: " + score);
            }

            // Check for and spring a trap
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
                    System.out.println("No trap here!");
                    score -= 5;
                    System.out.println("You lost 5 points.");
                    System.out.println("Current score: " + score);
                }
            }

            // Replay the game
            else if (input.equals("replay"))
            {
                System.out.println("\nGame Summary:");
                System.out.println("Score before replay: " + score);
                System.out.println("Steps taken: " + game.getSteps());

                score += game.replay();

                System.out.println("The board has been reset!");
                System.out.println("Current score: " + score);
            }

            // Quit or end the game
            else if (input.equals("quit") || input.equals("q")
                    || input.equals("end"))
            {
                play = false;
            }

            // Invalid command penalty
            else
            {
                System.out.println("Invalid command! You lose 5 points.");
                score -= 5;
                System.out.println("Current score: " + score);
            }
        }

        // End the game and calculate final score
        score += game.endGame();

        // Display final results
        System.out.println("\n========== GAME OVER ==========");
        System.out.println("Final score: " + score);
        System.out.println("Total steps: " + game.getSteps());
        System.out.println("================================");
    }
}
