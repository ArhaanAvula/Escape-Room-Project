import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Image;
import java.awt.Point;

import javax.swing.JComponent;
import javax.swing.JFrame;

import java.io.File;
import javax.imageio.ImageIO;

import java.util.Random;

/*
 * Note on Scanner and getLine():
 * - Scanner is a Java tool that reads text typed by the user in the console.
 * - getLine() (in UserInput) uses a Scanner to read a full line of text when you press Enter
 *   and returns it as a String for EscapeRoom to check.
 */

/**
- A Game board on which to place and move players.
- 
- @author PLTW
- @version 1.0
 */
public class GameGUI extends JComponent
{
  static final long serialVersionUID = 141L; // problem 1.4.1

  // Window size, space size, grid size, and starting spot
  private static final int WIDTH = 510;
  private static final int HEIGHT = 360;
  private static final int SPACE_SIZE = 60;
  private static final int GRID_W = 8;
  private static final int GRID_H = 5;
  private static final int START_LOC_X = 15;
  private static final int START_LOC_Y = 15;
  
  // Current player position on the board
  int x = START_LOC_X; 
  int y = START_LOC_Y;

  // Background grid image
  private Image bgImage;

  // Player image, saved location, and step counter
  private Image player;
  private Point playerLoc;
  private int playerSteps;

  // Arrays and counts for walls, prizes, and traps
  private int totalWalls;
  private Rectangle[] walls; 
  private Image prizeImage;
  private int totalPrizes;
  private Rectangle[] prizes;
  private int totalTraps;
  private Rectangle[] traps;

  // Point values and penalties for game events
  private int prizeVal = 10;
  private int trapVal = 5;
  private int endVal = 10;
  private int offGridVal = 5; // penalty only
  private int hitWallVal = 5;  // penalty only

  // Main window frame for the game
  private JFrame frame;

  /**
- Constructor for the GameGUI class.
- Creates a frame with a background image and a player that will move around the board.
   */
  public GameGUI()
  {
    // Load the background grid image
    try {
      bgImage = ImageIO.read(new File("grid.png"));      
    } catch (Exception e) {
      System.err.println("Could not open file grid.png");
    }

    // Load the prize image
    try {
      prizeImage = ImageIO.read(new File("coin.png"));      
    } catch (Exception e) {
      System.err.println("Could not open file coin.png");
    }
  
    // Load the player image
    try {
      player = ImageIO.read(new File("player.png"));      
    } catch (Exception e) {
     System.err.println("Could not open file player.png");
    }

    // Store the starting player position
    playerLoc = new Point(x,y);

    // Set up and show the game window
    frame = new JFrame();
    frame.setTitle("EscapeRoom");
    frame.setSize(WIDTH, HEIGHT);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.add(this);
    frame.setVisible(true);
    frame.setResizable(false); 

    // Set default counts for walls, prizes, and traps
    totalWalls = 20;
    totalPrizes = 3;
    totalTraps = 5;
  }

 /**
- After a GameGUI object is created, this method adds the walls, prizes, and traps to the gameboard.
- Note that traps and prizes may occupy the same location.
  */
  public void createBoard()
  {
    // Create and place traps
    traps = new Rectangle[totalTraps];
    createTraps();
    
    // Create and place prizes
    prizes = new Rectangle[totalPrizes];
    createPrizes();

    // Create and place walls
    walls = new Rectangle[totalWalls];
    createWalls();
  }

  /**
- Increment/decrement the player location by the amount designated.
- This method checks for bumping into walls and going off the grid,
- both of which result in a penalty.
- <P>
- precondition: amount to move is not larger than the board, otherwise player may appear to disappear
- postcondition: increases number of steps even if the player did not actually move (e.g. bumping into a wall)
- <P>
- @param incrx amount to move player in x direction
- @param incry amount to move player in y direction
- @return penalty score for hitting a wall or potentially going off the grid, 0 otherwise
   */
  public int movePlayer(int incrx, int incry)
  {
      // Calculate the target x and y position
      int newX = x + incrx;
      int newY = y + incry;
      
      // Count this move attempt as a step even if blocked
      playerSteps++;

      // Check if the new position goes outside the board
      if ( (newX < 0 || newX > WIDTH-SPACE_SIZE) || (newY < 0 || newY > HEIGHT-SPACE_SIZE) )
      {
        System.out.println ("OFF THE GRID!");
        return -offGridVal;
      }

      // Check every wall to see if it blocks the movement path
      for (Rectangle r: walls)
      {
        // Get the edges of this wall rectangle
        int startX =  (int)r.getX();
        int endX  =  (int)r.getX() + (int)r.getWidth();
        int startY =  (int)r.getY();
        int endY = (int) r.getY() + (int)r.getHeight();

        // Moving right: check if we cross the wall's left edge while aligned vertically
        if ((incrx > 0) && (x <= startX) && (startX <= newX) && (y >= startY) && (y <= endY))
        {
          System.out.println("A WALL IS IN THE WAY");
          return -hitWallVal;
        }
        // Moving left: check if we cross the wall's right/left bounds
        else if ((incrx < 0) && (x >= startX) && (startX >= newX) && (y >= startY) && (y <= endY))
        {
          System.out.println("A WALL IS IN THE WAY");
          return -hitWallVal;
        }
        // Moving down: check if we cross the wall's top edge while aligned horizontally
        else if ((incry > 0) && (y <= startY && startY <= newY && x >= startX && x <= endX))
        {
          System.out.println("A WALL IS IN THE WAY");
          return -hitWallVal;
        }
        // Moving up: check if we cross the wall's top edge going upward
        else if ((incry < 0) && (y >= startY) && (startY >= newY) && (x >= startX) && (x <= endX))
        {
          System.out.println("A WALL IS IN THE WAY");
          return -hitWallVal;
        }     
      }

      // No wall or boundary hit: update position and redraw the board
      x += incrx;
      y += incry;
      repaint();   
      return 0;   
  }

  /**
- Check for a trap where the player will land
   *
- <P>
- precondition: newx and newy must be the amount a player regularly moves, otherwise an existing trap may go undetected
- <P>
- @param newx a location indicating the space to the right or left of the player
- @param newy a location indicating the space above or below the player
- @return true if the new location has a trap that has not been sprung, false otherwise
   */
  public boolean isTrap(int newx, int newy)
  {
    // Find the target spot using saved playerLoc plus the offset
    double px = playerLoc.getX() + newx;
    double py = playerLoc.getY() + newy;

    // Check all traps
    for (Rectangle r: traps)
    {
      // Skip traps that were already sprung (width set to 0)
      if (r.getWidth() > 0)
      {
        // Return true if the target spot is inside this trap
        if (r.contains(px, py))
        {
          return true;
        }
      }
    }
    // No active trap found at that spot
    return false;
  }

  /**
- Spring the trap. Traps can only be sprung once and attempts to spring
- a sprung task results in a penalty.
- <P>
- precondition: newx and newy must be the amount a player regularly moves, otherwise an existing trap may go unsprung
- <P>
- @param newx a location indicating the space to the right or left of the player
- @param newy a location indicating the space above or below the player
- @return a positive score if a trap is sprung, otherwise a negative penalty for trying to spring a non-existent trap
   */
  public int springTrap(int newx, int newy)
  {
    // Find the target spot using saved playerLoc plus the offset
    double px = playerLoc.getX() + newx;
    double py = playerLoc.getY() + newy;

    // Check all traps
    for (Rectangle r: traps)
    {
      if (r.contains(px, py))
      {
        // Only spring if the trap has not been sprung yet
        if (r.getWidth() > 0)
        {
          r.setSize(0,0);
          System.out.println("TRAP IS SPRUNG!");
          return trapVal;
        }
      }
    }
    // No un-sprung trap found, so give a penalty
    System.out.println("THERE IS NO TRAP HERE TO SPRING");
    return -trapVal;
  }

  /**
- Pickup a prize and score points. If no prize is in that location, this results in a penalty.
- <P>
- @return positive score if a location had a prize to be picked up, otherwise a negative penalty
   */
  public int pickupPrize()
  {
    // Check the player's saved location
    double px = playerLoc.getX();
    double py = playerLoc.getY();

    for (Rectangle p: prizes)
    {
      // If an uncollected prize is at this spot, collect it and hide it
      if (p.getWidth() > 0 && p.contains(px, py))
      {
        System.out.println("YOU PICKED UP A PRIZE!");
        p.setSize(0,0);
        repaint();
        return prizeVal;
      }
    }
    // No prize at this spot, so apply a penalty
    System.out.println("OOPS, NO PRIZE HERE");
    return -prizeVal;  
  }

  /**
- Return the numbers of steps the player has taken.
- <P>
- @return the number of steps
   */
  public int getSteps()
  {
    return playerSteps;
  }
  
  /**
- Set the designated number of prizes in the game.  This can be used to customize the gameboard configuration.
- <P>
- precondition p must be a positive, non-zero integer
- <P>
- @param p number of prizes to create
   */
  public void setPrizes(int p) 
  {
    totalPrizes = p;
  }
  
  /**
- Set the designated number of traps in the game. This can be used to customize the gameboard configuration.
- <P>
- precondition t must be a positive, non-zero integer
- <P>
- @param t number of traps to create
   */
  public void setTraps(int t) 
  {
    totalTraps = t;
  }
  
  /**
- Set the designated number of walls in the game. This can be used to customize the gameboard configuration.
- <P>
- precondition t must be a positive, non-zero integer
- <P>
- @param w number of walls to create
   */
  public void setWalls(int w) 
  {
    totalWalls = w;
  }

  /**
- Reset the board to replay existing game. The method can be called at any time but results in a penalty if called
- before the player reaches the far right wall.
- <P>
- @return positive score for reaching the far right wall, penalty otherwise
   */
  public int replay()
  {
    // Check if the player reached the end before resetting
    int win = playerAtEnd();
  
    // Make all prizes and traps active again
    for (Rectangle p: prizes)
      p.setSize(SPACE_SIZE/3, SPACE_SIZE/3);
    for (Rectangle t: traps)
      t.setSize(SPACE_SIZE/3, SPACE_SIZE/3);

    // Move the player back to the start and reset steps
    x = START_LOC_X;
    y = START_LOC_Y;
    playerSteps = 0;
    repaint();
    return win;
  }

 /**
- End the game, checking if the player made it to the far right wall.
- <P>
- @return positive score for reaching the far right wall, penalty otherwise
  */
  public int endGame() 
  {
    // Check if the player reached the goal
    int win = playerAtEnd();
  
    // Hide and close the game window
    setVisible(false);
    frame.dispose();
    return win;
  }

  /*------------------- public methods not to be called as part of API -------------------*/

  /** 
- For internal use and should not be called directly: Users graphics buffer to paint board elements.
   */
  public void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D)g;

    // Draw the background grid
    g.drawImage(bgImage, 0, 0, null);

    // Draw traps in white so they blend into the background
    for (Rectangle t : traps)
    {
      g2.setPaint(Color.WHITE); 
      g2.fill(t);
    }

    // Draw prizes that have not been picked up yet
    for (Rectangle p : prizes)
    {
      if (p.getWidth() > 0) 
      {
      int px = (int)p.getX();
      int py = (int)p.getY();
      g.drawImage(prizeImage, px, py, null);
      }
    }

    // Draw walls in black
    for (Rectangle r : walls) 
    {
      g2.setPaint(Color.BLACK);
      g2.fill(r);
    }
   
    // Draw the player and save its current location
    g.drawImage(player, x, y, 40,40, null);
    playerLoc.setLocation(x,y);
  }

  /*------------------- private methods -------------------*/

  /*
- Add randomly placed prizes to be picked up.
- Note:  prizes and traps may occupy the same location, with traps hiding prizes
   */
  private void createPrizes()
  {
    int s = SPACE_SIZE; 
    Random rand = new Random();
     for (int numPrizes = 0; numPrizes < totalPrizes; numPrizes++)
     {
      // Pick a random grid cell
      int h = rand.nextInt(GRID_H);
      int w = rand.nextInt(GRID_W);

      // Place the prize inside that cell
      Rectangle r;
      r = new Rectangle((w*s + 15),(h*s + 15), 15, 15);
      prizes[numPrizes] = r;
     }
  }

  /*
- Add randomly placed traps to the board. They will be painted white and appear invisible.
- Note:  prizes and traps may occupy the same location, with traps hiding prizes
   */
  private void createTraps()
  {
    int s = SPACE_SIZE; 
    Random rand = new Random();
     for (int numTraps = 0; numTraps < totalTraps; numTraps++)
     {
      // Pick a random grid cell
      int h = rand.nextInt(GRID_H);
      int w = rand.nextInt(GRID_W);

      // Place the trap inside that cell
      Rectangle r;
      r = new Rectangle((w*s + 15),(h*s + 15), 15, 15);
      traps[numTraps] = r;
     }
  }

  /*
- Add walls to the board in random locations 
   */
  private void createWalls()
  {
     int s = SPACE_SIZE; 

     Random rand = new Random();
     for (int numWalls = 0; numWalls < totalWalls; numWalls++)
     {
      // Pick a random grid cell
      int h = rand.nextInt(GRID_H);
      int w = rand.nextInt(GRID_W);

      Rectangle r;
       if (rand.nextInt(2) == 0) 
       {
         // Create a vertical wall
         r = new Rectangle((w*s + s - 5),h*s, 8,s);
       }
       else
       {
         // Create a horizontal wall
         r = new Rectangle(w*s,(h*s + s - 5), s, 8);
       }
       walls[numWalls] = r;
     }
  }

  /**
- Checks if player as at the far right of the board 
- @return positive score for reaching the far right wall, penalty otherwise
   */
  private int playerAtEnd() 
  {
    int score;

    // Check if the player reached past the second-to-last column
    double px = playerLoc.getX();
    if (px > (WIDTH - 2*SPACE_SIZE))
    {
      System.out.println("YOU MADE IT!");
      score = endVal;
    }
    else
    {
      System.out.println("OOPS, YOU QUIT TOO SOON!");
      score = -endVal;
    }
    return score;
  
  }
}
