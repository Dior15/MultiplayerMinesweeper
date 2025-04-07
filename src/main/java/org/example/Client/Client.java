package org.example.Client;

import java.net.Socket;
import java.util.ArrayList;
import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.awt.event.*;

public class Client {
    public int tileSize = 0;
    private int rows = 10;
    private int cols = 10;
    private int boardWidth = 750;
    private int boardHeight = 750;
    private int lives = 3;
    private boolean canMove = false;
    Color playerColour;

    // create icons for flags and mines
    private static Image flagImage = new ImageIcon("src/main/resources/flag.png").getImage();
    private static ImageIcon resizedFlag = new ImageIcon(flagImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));
    private static Image mineImage = new ImageIcon("src/main/resources/mine.png").getImage();
    private static ImageIcon resizedMine = new ImageIcon(mineImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));

    JFrame frame = new JFrame("Minesweeper");
    JPanel panel = new JPanel();
    BoardManager boardManager;
    JPanel boardPanel = new JPanel();
    private JLabel livesLabel;
    private JLabel turnTimerLabel;
    private JLabel whosFirst;
  
    private Socket socket;
    public PrintWriter output;
    private JFrame previousFrame; // Store the reference to the previous frame
    private boolean menuOpened = false;

    private boolean winnerSeenResults = false;    // Prevents the winner from seeing the score screen twice

    JOptionPane startUpOptionPane = new JOptionPane();
    private JDialog gameStartUpMessage;

    JOptionPane errorPane = new JOptionPane();
    private JDialog errorDialog;
    
    public Client(String SERVER_ADDRESS, int SERVER_PORT, JFrame previousFrame) throws IOException {  
        System.out.println("Client created with address: " + SERVER_ADDRESS + " and port: " + SERVER_PORT);
        this.socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
        this.output = new PrintWriter(socket.getOutputStream(), true);
        this.previousFrame = previousFrame; // Store the reference
        startListeningForUpdates();
    }

    // For properly closing connection to server 
    private void disconnect() {
        try {
            socket.close();
            output.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // Sets up board, mines, timer and event listener threads, etc. 
    private void createGameBoard(int dimension, int turnLength, ArrayList<Integer[]> mineList, boolean canMove) {        // set up server connection
        // Dispose of the previous frame if it exists
        if (previousFrame != null) {
            previousFrame.dispose();
        }
      
        // setting up board manager for this client
        this.boardManager = new BoardManager(resizedFlag, resizedMine, dimension, turnLength, frame);
        this.boardManager.setMines(mineList);
        this.boardPanel = boardManager.getBoardPanel();

        // Setting up dimensions and dependant variables
        this.rows = boardManager.getRows();
        this.cols = boardManager.getCols();
        this.boardWidth = 750;
        this.boardHeight = 750;
        this.tileSize = boardWidth / cols; // size of each tile in pixels      

        // set up main frame
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.setResizable(false);

        // set up panel for text, information, etc...
        panel.setOpaque(true);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        livesLabel = new JLabel("Lives: " + lives);
        livesLabel.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(livesLabel);
        turnTimerLabel = new JLabel("Timer: Disabled");
        turnTimerLabel.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(turnTimerLabel);

        try {
            Font pixelFont = Font.createFont(Font.TRUETYPE_FONT, new File("src/main/resources/PressStart2P-Regular.ttf")).deriveFont(20f);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(pixelFont);
            
            livesLabel.setFont(pixelFont); // Set for each tile
            turnTimerLabel.setFont(pixelFont);
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }

        frame.add(panel, BorderLayout.NORTH);

        // set up board
        boardPanel.setLayout(new GridLayout(rows, cols));
        this.canMove = canMove; // allows client to pick a starting spot
      
        // Makes it so that player with first move has red HUD elements, other player has blue (in accordance with classic P1-P2 colours)
        if (this.canMove) { // If this player has the first move
            livesLabel.setForeground(Color.RED);
            turnTimerLabel.setForeground(Color.RED);
            playerColour = Color.RED;
        } else { // If this player waits for the other to make the first move
            livesLabel.setForeground(Color.BLUE);
            turnTimerLabel.setForeground(Color.BLUE);
            playerColour = Color.BLUE;
        }
        
        // Indicates which player goes first at bottom of screen
        whosFirst = new JLabel();
        String firstString = (this.canMove) ? "You move first" : "Waiting for other player to move first";
        Color firstColour = (this.canMove) ? Color.RED : Color.BLUE;
        whosFirst.setText(firstString);
        try {
            whosFirst.setFont(Font.createFont(Font.TRUETYPE_FONT, new File("src/main/resources/PressStart2P-Regular.ttf")).deriveFont(16f));
        } catch (IOException | FontFormatException e) {e.printStackTrace();}
        whosFirst.setForeground(firstColour);
        
        JPanel firstPanel = new JPanel();
        firstPanel.add(whosFirst);
        frame.add(firstPanel, BorderLayout.PAGE_END);
        

        // Setting up event listener for left and right clicks
        for (Component c : boardPanel.getComponents()) {
            c.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        BoardManager.Tile selectedTile = (BoardManager.Tile) e.getSource();

                        // register no clicks if game is over
                        if (boardManager.getGameOver()) {
                            return;
                        }

                        // register mouse clicks
                        if (e.getButton() == MouseEvent.BUTTON1 && Client.this.canMove) {
                            boolean isFirstClick = boardManager.registerClick(selectedTile, Client.this.lives, output);

                            if (isFirstClick) {
                                // update all clients first move was made
                                output.println("COORD " + selectedTile.getRow() + "_" + selectedTile.getCol() + "_LEFT");
                              
                                Client.this.canMove = false;    // Stopping the leading player from clicking tiles until the countdown finishes
                                new Thread(new RefreshTurnTimer()).start();   // Starting up the thread that refreshes the time (For leading player)
                            }                          
                        } else if (e.getButton() == MouseEvent.BUTTON3) {
                            boardManager.registerFlag(selectedTile);
                        }
                    }
                }
            );
        }

        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
              JLabel exitLabel = new JLabel("Are you sure you want to exit?");
              exitLabel.setFont(Main.createFont(14f));
                int confirm = JOptionPane.showOptionDialog(frame, exitLabel, "Exit Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, null, null);
                if (confirm == JOptionPane.YES_OPTION) {
                    output.println("LEAVE"); // Notify server that client is leaving
                    returnToMainMenu();
                }
            }
        });

        frame.add(boardPanel);
        frame.setVisible(true);
        
        // Listen to server for updates
        startListeningForUpdates();
        
        // Displaying popup telling the player if they get to make the first move, or if they have to wait for their opponent
        startUpOptionPane.setMessageType(JOptionPane.PLAIN_MESSAGE);
        if (!canMove) {   // For following client
            JLabel waitingLabel = new JLabel("<html>Opponent is making the first move...<br><br>Please wait for them to make their decision...</html>");
            waitingLabel.setFont(Main.createFont(14f));
            startUpOptionPane.setMessage(waitingLabel);
            gameStartUpMessage = startUpOptionPane.createDialog(null, "Game Starting Soon!!");
            gameStartUpMessage.setVisible(true);
        } else {    // For leading client
            JLabel waitingLabel = new JLabel("<html>You get to make the first move!!<br><br>Please don't keep your opponent waiting...</html>");
            waitingLabel.setFont(Main.createFont(14f));
            startUpOptionPane.setMessage(waitingLabel);
            gameStartUpMessage = startUpOptionPane.createDialog(null, "Game Starting Soon!!");
            gameStartUpMessage.setVisible(true);
        }
    }

    //listen to server communication of game state
    private void startListeningForUpdates() {
        new Thread(() -> {
          try (BufferedReader serverInput = new BufferedReader(new InputStreamReader(socket.getInputStream()));
          ) {
                while (true) {
                    String message = serverInput.readLine();

                    if (message == null) {
                        break; // Handle abrupt disconnection
                    }

                    String commandHeader = message.split(" ")[0];
                    String[] commandArgs = message.split(" ")[1].split("_");

                    // Error command from server
                    if (commandHeader.equals("ERR")) {
                        System.out.println("Error: " + message.substring(4));

                        // send error message to the client
                        String errorMessage = message.substring(4);
                        System.out.println("Error: " + errorMessage);
                        JLabel errorLabel = new JLabel(errorMessage);
                        errorLabel.setFont(Main.createFont(14f));
                        errorPane.setMessage(errorLabel);
                        errorDialog = errorPane.createDialog(null, "Error!");
                        errorDialog.setVisible(true);
                        this.disconnect();
                        new Main().disconnectClient();
                        return;
                    }

                    // Board set up command from server
                    if (commandHeader.equals("GAME_BOARD")) {
                        String minePlacement = serverInput.readLine();
                        ArrayList<Integer[]> mineList = new ArrayList<>(); 
                        int dimension = Integer.parseInt(serverInput.readLine().split(" ")[1]);
                        String turn = serverInput.readLine().split(" ")[1];
                        int turnLength = Integer.parseInt(serverInput.readLine().split(" ")[1]);

                        // generate ArrayList of mines from the string
                        for (int row = 0; row < dimension; row++) {
                            for (int col = 0; col < dimension; col++) {
                                char mineChar = minePlacement.charAt(row * dimension + col);
                                if (mineChar == 'M') {
                                    Integer[] mine = {row, col};
                                    mineList.add(mine);
                                }
                            }
                        }

                        createGameBoard(dimension, turnLength, mineList, turn.equals("true"));
                    }

                    // Receiving and processing the coordinates of the first click from the player who gets the first turn from the server
                    if (commandHeader.equals("COORD")) {
                        int row = Integer.parseInt(commandArgs[0]);
                        int col = Integer.parseInt(commandArgs[1]);
                        String clickType = commandArgs[2];

                        if (clickType.equals("LEFT")) {
                            boardManager.registerClick(boardManager.getTile(row, col), Client.this.lives, output);
                            gameStartUpMessage.dispose();   // Auto closing the "please wait" dialogue box
                            new Thread(new RefreshTurnTimer()).start();   // Starting up the thread that refreshes the time (For following player)
                            
                        } else if (clickType.equals("RIGHT")) {
                            boardManager.registerFlag(boardManager.getTile(row, col));
                        }
                    // Receiving command that a mine has been hit
                    } else if (commandHeader.equals("MINE")) {
                        Client.this.lives -= 1;
                        // Updates lives label
                        SwingUtilities.invokeLater(() -> {
                            livesLabel.setText("Lives: " + Client.this.lives);
                        });
                    // Receiving command that the opponent lost the game
                    } else if (commandHeader.equals("GAMEOVER") && !this.boardManager.getGameOver()) {
                        System.out.println("Player " + commandArgs[0] + " LOST");

                        gameStartUpMessage.dispose();

                        boardManager.toggleGameOver();
                        // boardManager.revealMines();
                        if (0 < this.lives && !winnerSeenResults) {    // This only appears for the player that won. Prevents the loser from seeing the winner dialogue. Loser dialogue is called in BoardManager.revealMines()
                            JLabel resultsLabel = new JLabel("<html>You Won!!<br><br>Opponent Has No Lives Remaining<br><br>Game Duration: " + commandArgs[0] + " seconds<br><br>Tiles Cleared: " + this.boardManager.getTilesClicked() + "</html>");
                            this.boardManager.styleResults(resultsLabel);
                            JOptionPane.showMessageDialog(panel, resultsLabel, "Game Results!!", JOptionPane.PLAIN_MESSAGE);
                            this.winnerSeenResults = true;
                            returnToMainMenu();
                        }
                    // Receiving command that the other player has completed their board
                    } else if (commandHeader.equals("PLAYERWON")) {
                        if (!boardManager.getGameOver()) {    // Prevents the winner from having this run, only the loser
                            boardManager.toggleGameOver();
                            if (!Client.this.boardManager.getWinner()) {    // Displays a loser message if the other player won, and this player is the loser
                                JLabel resultsLabel = new JLabel("<html>You Lost!!<br><br>Opponent Cleared All Mines<br><br>Game Duration: " + commandArgs[0] + " seconds<br><br>Tiles Cleared: " + this.boardManager.getTilesClicked() + "</html>");
                                this.boardManager.styleResults(resultsLabel);
                                JOptionPane.showMessageDialog(panel, resultsLabel, "Game Results!!", JOptionPane.PLAIN_MESSAGE);
                                this.winnerSeenResults = true;
                                returnToMainMenu();
                            }
                        }
                    }

                    System.out.println(commandArgs[0]);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private class RefreshTurnTimer implements Runnable {    // Refreshes the turn time remaining on the UI every 0.2 seconds
        public void run() {
            try {
                whosFirst.setText("Get Ready..."); // prepare players to move
                
                double countDown = 3.0;
                while (0 <= countDown) {    // Counting down three seconds after the initial break, neither player can click tiles during this time
                    if (turnTimerLabel.getForeground() != Client.this.playerColour) {   // Flashes between default colour and yellow when the game start count down is active
                        turnTimerLabel.setForeground(Client.this.playerColour);
                    }
                    else {
                        turnTimerLabel.setForeground(Color.YELLOW);
                    }
                    turnTimerLabel.setText("Game Starting In: " + (int)Math.ceil(countDown)); // update players on when game starts
                    Thread.sleep(200);
                    countDown -= 0.2;
                }
                turnTimerLabel.setForeground(playerColour);
                
                whosFirst.setText("RACE!"); // notifies the players that it's time to move

            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Players can move now that the 3 second count down has ended
            Client.this.canMove = true;

            if (boardManager.getTurnDuration() != 0) {   // If timed turns are disabled, ends this thread
                while (!Client.this.boardManager.getGameOver()) { // Continues to update the timer in the UI every 0.2 seconds
                    turnTimerLabel.setText("Time: " + Client.this.boardManager.getTurnTimeRemaining());
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            } else {
                turnTimerLabel.setText("Time: Disabled");   // Resetting back to this task after the game start count down finishes when the turn timer is disabled
            }
        }
    }

    public void returnToMainMenu() {
        if (menuOpened) return; // Already done
        menuOpened = true;
        frame.dispose(); // Close the game window
        Main.createMenu(); // Create a new main menu
    }
}
