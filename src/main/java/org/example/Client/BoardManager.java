package org.example.Client;

import java.util.ArrayList;
import java.util.Random;
import java.awt.*;
import javax.swing.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;

// generates the minesweeper board
public class BoardManager implements Serializable {
    // inner class tile constructor of board of JButtons
    public class Tile extends JButton {
        protected int rowNumber;
        protected int colNumber;

        public Tile(int rowNumber, int colNumber) {
            this.rowNumber = rowNumber;
            this.colNumber = colNumber;

            int tileSize = 75;

            // Set enabled button look and color
            this.setPreferredSize(new Dimension(tileSize, tileSize));
            this.setBackground(new Color(192, 192, 192)); // light gray
            this.setBorder(BorderFactory.createBevelBorder(0));
            this.setFocusPainted(false);
            this.setMargin(new Insets(0, 0, 0, 0));        
            
            // Custom Font
            try {
                 Font pixelFont = Font.createFont(Font.TRUETYPE_FONT, new File("src/main/resources/PressStart2P-Regular.ttf")).deriveFont(30f);
                 GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                 ge.registerFont(pixelFont);
                 
                 this.setFont(pixelFont); // Set for each tile
            } catch (IOException | FontFormatException e) {
                 e.printStackTrace();
            }
        }

        public int getRow() {
            return rowNumber;
        }

        public int getCol() {
            return colNumber;
        }

        public String getText() {
            return super.getText();
        }
    }

    private static final long serialVersionUID = 1L;
    private final int rows;
    private final int cols;
    private boolean gameOver = false;
    private int tilesClicked = 0;
    private Tile[][] board;
    private ArrayList<Tile> mineList;
    private ImageIcon resizedMine;
    private ImageIcon resizedFlag;

    private final int turnDuration;   // Duration of a turn, value for the timer to count down from; CHANGE THIS VALUE WHEN SETTING WITH USER INPUT
    private int turnTimeRemaining;    // Current value of the turn timer's count down
    private TimerTick timerTick;    // Runnable object thread that acts as the timer countdown
    private int gameDuration = 0;   // Holds the time duration of the whole game

    private boolean winner = false;   // Flag for when somebody wins and end game code is run

    JPanel boardPanel = new JPanel();

    public BoardManager(ImageIcon resizedFlag, ImageIcon resizedMine, int dimension, int turnLength) {
        this.resizedMine = resizedMine;
        this.resizedFlag = resizedFlag;
        this.tilesClicked = 0;   
        
        this.rows = dimension;    // Setting the dimensions of the board to be played on
        this.cols = dimension;
        this.board = new Tile[rows][cols];

        this.turnDuration = turnLength;
        this.turnTimeRemaining = this.turnDuration; 
        
        boardPanel.setLayout(new GridLayout(rows, cols));
        // Sets default metal look for game board
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); // This is Metal
        } catch (Exception e) {
            e.printStackTrace();
        }

        // generate board
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = new Tile(row, col);
                board[row][col] = tile;
                
                boardPanel.add(tile);
            }
        }
    }

    // add mines to board
    public void setMines(ArrayList<Integer[]> mineList) {
        this.mineList = new ArrayList<>();
        for (Integer[] mine : mineList) {
            int row = mine[0];
            int col = mine[1];
            this.mineList.add(board[row][col]);
        }
    }

    // on game lose, reveal all mines
    private void revealMines() {
        for (Tile tile : mineList) {
            tile.setIcon(resizedMine);
        }

        this.gameOver = true;

        JLabel resultsLabel = new JLabel("<html>You Lost!!<br><br>No Lives Remaining<br><br>Game Duration: " + this.getGameDuration() + " seconds<br><br>Tiles Cleared: " + this.tilesClicked + "</html>");
        this.styleResults(resultsLabel);
        JOptionPane.showMessageDialog(boardPanel, resultsLabel, "Game Results!!", JOptionPane.PLAIN_MESSAGE);   // Results screen for the loser
      
        this.turnTimeRemaining = 0;
    }

    // check for mines around the selected tile
    private void checkForMines(Tile tile, PrintWriter output) {
        int row = tile.rowNumber;
        int col = tile.colNumber;
        int mineCount = 0;
        tile.setBackground(new Color(224, 224, 224));
        tile.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        if (tile.getIcon() == null && tile.getText().equals("")) {
          tilesClicked += 1;
        }

        // count number of mines nearby
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (i >= 0 && i < rows && j >= 0 && j < cols) {
                    if (mineList.contains(board[i][j])) {
                        mineCount++;
                    }
                }
            }
        }

        // update adjacent buttons to contain number of nearby mines
        if (mineCount > 0) {
            tile.setText(Integer.toString(mineCount));

            // update colour based on number of mines nearby
            switch (mineCount) {
                case 1 -> tile.setForeground(Color.BLUE);
                case 2 -> tile.setForeground(new Color(0, 128, 0)); // green
                case 3 -> tile.setForeground(Color.RED);
                case 4 -> tile.setForeground(new Color(0, 0, 128)); // dark blue
                case 5 -> tile.setForeground(new Color(128, 0, 0)); // dark red
                case 6 -> tile.setForeground(new Color(64, 224, 208)); // turquoise
                case 7 -> tile.setForeground(Color.BLACK);
                case 8 -> tile.setForeground(Color.DARK_GRAY);
            }
        } else {

            // no mines nearby, recursive call all directions
            tile.setText("0");
            // tile.setEnabled(false);
            tile.setForeground(new Color(224, 224, 224)); // Sets color to match background, feel free to change if you wanna see the 0
            for (int i = row - 1; i <= row + 1; i++) {
                for (int j = col - 1; j <= col + 1; j++) {
                    if (i >= 0 && i < rows && j >= 0 && j < cols) {
                        if (board[i][j].getText().equals("")) {
                            checkForMines(board[i][j], output);
                        }
                    }
                }
            }
        }

        // check for win condition (all bombs found)
        if (tilesClicked == (rows * cols) - mineList.size()) {
            System.out.println("You win!");
            this.gameOver = true;
            output.println("PLAYERWON " + this.gameDuration);    // Letting the other client know that this one has won
            winner = true;    // Stops this client from seeing the loser dialogue
            JLabel resultsLabel = new JLabel("<html>You Won!!<br><br>Cleared All Mines<br><br>Game Duration: " + this.getGameDuration() + " seconds<br><br>Tiles Cleared: " + this.tilesClicked + "</html>");
            this.styleResults(resultsLabel);
            JOptionPane.showMessageDialog(boardPanel, resultsLabel, "Game Results!!", JOptionPane.PLAIN_MESSAGE);
        }
    }

    // ensure first click is safe
    private void ensureSafeFirstClick(Tile selectedTile) {
        int row = selectedTile.rowNumber;
        int col = selectedTile.colNumber;

        // checks in a 3x3 grid around the selected tile for a mine, if a mine is found, it is moved to a random location
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (i >= 0 && i < rows && j >= 0 && j < cols) {
                    if (mineList.contains(board[i][j])) {
                        mineList.remove(board[i][j]);

                        // move mine
                        Random random = new Random();
                        int randomRow = random.nextInt(rows);
                        int randomCol = random.nextInt(cols);

                        while (mineList.contains(board[randomRow][randomCol])) {
                            randomRow = random.nextInt(rows);
                            randomCol = random.nextInt(cols);
                        }
                    }
                }
            }
        }
        if (selectedTile.getIcon() == null && selectedTile.getText().equals("")) {
          tilesClicked += 1;
        }
    }

    // checks tile clicked, updates all clients on game information and updates clients lives
    public boolean registerClick(Tile tile, int lives, PrintWriter output) {
        boolean firstClick = false;

        synchronized (this) {
            if (tilesClicked != 0 && tile.getIcon() == null && tile.getText().equals("")) {   // Prevents the timer from resetting if the user clicks a non-empty icon
              this.turnTimeRemaining = BoardManager.this.turnDuration;   // Resetting the turn timer when the user clicks
            }
        }

        if (tile.getIcon() == null) {
            // check if first move, if so, move mines
            if (tilesClicked == 0) {
                ensureSafeFirstClick(tile);
                firstClick = true;
                timerTick = new TimerTick(output, lives);   // Creating an object for the turn timer thread
                new Thread(timerTick).start();              // Starting the turn timer thread
            }

            if (mineList.contains(tile)) {
                tile.setIcon(resizedMine);
                if (tilesClicked != 0) {            // Prevents this from running if the first tile is a mine that needs to be repositioned
                  this.timerTick.reduceLives();     // Updating the lives variable within the turn timer thread when a mine is hit
                }

                output.println("MINE"); // mine was found, update the client's live count

                if (lives == 0) {
                    output.println("GAMEOVER " + this.gameDuration); // client ran out of lives, broadcast to all clients
                    revealMines();
                }
                
            } else {
                checkForMines(tile, output);
            }
        }
        return firstClick;  
    }

    // flag toggle
    public void registerFlag(Tile tile) {
        if (tile.getText() != "" || tile.getIcon() == resizedMine) {    // Returning out of function if tile is already cleared, or if a mine has been clicked/revealed (prevents this from removing it)
            return;
        }

        if (tile.getIcon() == null) {
            tile.setIcon(resizedFlag);
        } else {
            tile.setIcon(null);
        }
    }

    public Tile getTile(int row, int col) {
        return board[row][col];
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void toggleGameOver() {
        this.gameOver = !this.gameOver;
    }

    public JPanel getBoardPanel() {
        return boardPanel;
    }

    public int getRows() {
      return this.rows;
    }

    public int getCols() {
      return this.cols;
    }

    public int getTurnDuration() {
      return this.turnDuration;
    }

    public int getTurnTimeRemaining() {
      return this.turnTimeRemaining;
    }

    public int getGameDuration() {
      return this.gameDuration;
    }

    public boolean getWinner() {
      return winner;
    }

    public boolean getGameOver() {
      return gameOver;
    }

    public int getTilesClicked() {
      return this.tilesClicked;
    }

    public class TimerTick implements Runnable {                                        // Thread class for the game timer
      PrintWriter output;
      volatile int lives;
      TimerTick(PrintWriter output, int lives) {
        this.output = output;
        this.lives = lives;
      }

      public void reduceLives() {                                                       // For subtracting lives from outside of the object
        this.lives--;
      }

      public void run() {
        try {
          Thread.sleep(3000);                                                      // Three second delay for the game start count down to finish
          
          while (0 < this.lives && !BoardManager.this.gameOver) {                         // This will run as long as this client has lives remaining and as long as the game is not over as declared by another client
            BoardManager.this.gameDuration++;                                             // Incrementing the number of seconds the game has lasted
            Thread.sleep(1000);                                                    // Causes this to run once every second
            if (BoardManager.this.turnDuration != 0) {                                    // If timed turns are disabled, this thread just ends
              output.println("TIMER " + BoardManager.this.turnTimeRemaining);
              BoardManager.this.turnTimeRemaining--;                                      // Decrementing the timer
              if (BoardManager.this.turnTimeRemaining < 0) {                              // When the turn timer runs out
                output.println("MINE");                                                 // Deduct life when turn timer runs out
                this.lives--;                                                             // Decrementing the local life tracker
                BoardManager.this.turnTimeRemaining = BoardManager.this.turnDuration;     // Resetting the turn timer
              }
            }                                                                             // Runs once the game over condition has been met
          }
          if (this.lives <= 0) {                                                          // Only runs this for the losing player, prevents from running on client that receives game over command from losing client
            output.println("GAMEOVER " + BoardManager.this.gameDuration);                 // Sending the game over command
            revealMines();                                                                // Revealing mines for the player that lost
          }
        } catch (InterruptedException e) {
          e.printStackTrace();
        }
      }
    }

    public void styleResults(JLabel resultsLabel) {    // Setting the styling on game results screens
      try {
        resultsLabel.setFont(Font.createFont(Font.TRUETYPE_FONT, new File("src/main/resources/PressStart2P-Regular.ttf")).deriveFont(16f));
      } catch (FontFormatException e) {
        e.printStackTrace();
      } catch (IOException e) {
        e.printStackTrace();
      }
    }

}
