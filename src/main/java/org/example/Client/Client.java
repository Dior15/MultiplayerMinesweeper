package org.example.Client;

import java.net.Socket;
import java.util.ArrayList;
import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.awt.event.*;    

public class Client {
    // probably removed later
    public final int tileSize = 75;
    private final int rows;
    private final int cols;
    private final int boardWidth;
    private final int boardHeight;
    private int lives = 3;
    private boolean canMove = false;

    // create icons for flags and mines
    private static Image flagImage = new ImageIcon("src/main/resources/flag.png").getImage();
    private static ImageIcon resizedFlag = new ImageIcon(flagImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));
    private static Image mineImage = new ImageIcon("src/main/resources/mine.png").getImage();
    private static ImageIcon resizedMine = new ImageIcon(mineImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));

    JFrame frame = new JFrame("Minesweeper");
    JPanel panel = new JPanel();
    BoardManager boardManager;
    JPanel boardPanel = new JPanel();

    private final PrintWriter output;
    private final BufferedReader serverInput;
    
    public Client(ArrayList<Integer[]> mineList, Socket socket, boolean canMove, int dimension) throws IOException {  
        // set up server connection
        this.output = new PrintWriter(socket.getOutputStream(), true);
        this.serverInput = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.boardManager = new BoardManager(resizedFlag, resizedMine, dimension);
        this.boardManager.setMines(mineList);
        this.boardPanel = boardManager.getBoardPanel();

        // Setting up dimensions and dependant variables
        rows = boardManager.getRows();
        cols = boardManager.getCols();
        boardWidth = tileSize * rows;
        boardHeight = tileSize * cols;

        // set up main frame
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.setResizable(false);

        // set up panel for text, information, etc...
        panel.setFont(new Font("Arial", Font.PLAIN, 20));
        panel.setOpaque(true);

        panel.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.NORTH);

        // set up board
        boardPanel.setLayout(new GridLayout(rows, cols));
        this.canMove = canMove; // allows client to pick a starting spot

        for (Component c : boardPanel.getComponents()) {
            c.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        BoardManager.Tile selectedTile = (BoardManager.Tile) e.getSource();

                        // register no clicks if game is over
                        if (boardManager.isGameOver()) {
                            return;
                        }

                        // register mouse clicks
                        if (e.getButton() == MouseEvent.BUTTON1 && Client.this.canMove) {
                            boolean isFirstClick = boardManager.registerClick(selectedTile, Client.this.lives, output);

                            if (isFirstClick) {
                                // update all clients first move was made
                                output.println("COORD " + selectedTile.getRow() + "_" + selectedTile.getCol() + "_LEFT");
                            }

                        } else if (e.getButton() == MouseEvent.BUTTON3) {
                            boardManager.registerFlag(selectedTile);
                        }
                    }
                }
            );
        }

        // Listen to server for updates
        startListeningForUpdates();

        frame.add(boardPanel);
        frame.setVisible(true);
    }

    //listen to server communication of game state
    private void startListeningForUpdates() {
        new Thread(() -> {
            try {
                while (true) {
                    String message = serverInput.readLine();
                    String commandHeader = message.split(" ")[0];
                    String[] commandArgs = message.split(" ")[1].split("_");

                    if (commandHeader.equals("COORD")) {
                        int row = Integer.parseInt(commandArgs[0]);
                        int col = Integer.parseInt(commandArgs[1]);
                        String clickType = commandArgs[2];

                        if (clickType.equals("LEFT")) {
                            boardManager.registerClick(boardManager.getTile(row, col), Client.this.lives, output);
                            Client.this.canMove = true; // enable client to move
                            
                        } else if (clickType.equals("RIGHT")) {
                            boardManager.registerFlag(boardManager.getTile(row, col));
                        }
                    } else if (commandHeader.equals("MINE")) {
                        Client.this.lives -= 1;
                    } else if (commandHeader.equals("GAMEOVER")) {
                        // will update later for a proper game over (we also need GUI for this)
                        System.out.println("Player " + commandArgs[0] + " LOST");
                        boardManager.toggleGameOver();
                        // boardManager.revealMines();
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            } 
        }).start();
    }

    public static void main(String[] args) {
        try {
            // default server address and port
            String SERVER_ADDRESS = "localhost";
            int SERVER_PORT = 5000;

            // if server address and port are provided
            if (args.length == 1) {
                SERVER_ADDRESS = args[0];
                SERVER_PORT = Integer.parseInt(args[1]);
            }

            // connect to server
            Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            System.out.println("Connected to server on " + SERVER_ADDRESS + ":" + SERVER_PORT);

            // get board from server
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            
            @SuppressWarnings("unchecked")
            ArrayList<Integer[]> mineList = (ArrayList<Integer[]>) in.readObject();

            // check if client has first move
            int dimension = in.readInt();
            boolean canMove = in.readBoolean();

            System.out.println("Client can move: " + canMove);

            // start client
            new Client(mineList, socket, canMove, dimension);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
