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
        // Print the welcome message and rules
        System.out.println("Welcome to EscapeRoom!");
        System.out.println("Get to the other side of the room, avoiding walls and invisible traps.");
        System.out.println("Pick up all the prizes!\n");

        // Create the game and draw the board
        GameGUI game = new GameGUI();
        game.createBoard();

        // One step equals 60 pixels
        int m = 60;

        // Start score at 0 and keep the game running while play is true
        int score = 0;
        boolean play = true;

        // Loop until the player quits or ends the game
        while (play)
        {
            System.out.print("\nEnter command: ");

            // Read the player's command
            String input = UserInput.getLine();

            // Show the list of commands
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

            // Basic movement: move 1 space (60 pixels) right, left, up, or down,
            // add 1 point for the move, and add any points from moving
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

            // Jumping: move 2 spaces (120 pixels) right, left, up, or down,
            // add 1 point for the move, and add any points from moving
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

            // Pick up a prize and update the score
            else if (input.equals("pickup") || input.equals("p"))
            {
                score += game.pickupPrize();
                System.out.println("Current score: " + score);
            }

            // Traps: spring the trap if one is there and add points;
            // if there is no trap, lose 5 points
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

            // Replay: show score and steps, reset the board, and update the score
            else if (input.equals("replay"))
            {
                System.out.println("\nGame Summary:");
                System.out.println("Score before replay: " + score);
                System.out.println("Steps taken: " + game.getSteps());

                score += game.replay();

                System.out.println("The board has been reset!");
                System.out.println("Current score: " + score);
            }

            // Stop the game loop
            else if (input.equals("quit") || input.equals("q")
                    || input.equals("end"))
            {
                play = false;
            }

            // Lose 5 points for an unknown command
            else
            {
                System.out.println("Invalid command! You lose 5 points.");
                score -= 5;
                System.out.println("Current score: " + score);
            }
        }

        // Add any final points when the game ends
        score += game.endGame();

        // Print the final score and total steps
        System.out.println("\n========== GAME OVER ==========");
        System.out.println("Final score: " + score);
        System.out.println("Total steps: " + game.getSteps());
        System.out.println("================================");
    }
}
