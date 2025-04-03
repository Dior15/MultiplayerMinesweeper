package org.example.Client;

import javax.swing.*;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.UUID;

public class Main {
    private static PrintWriter output;
    private static ObjectInputStream input;
    private static Socket socket;
    private static Font pixelFont;
    
    private static Font createFont(float size) {
        
        try { // Create pixelFont from ttf in resources directory
            
            pixelFont = Font.createFont(Font.TRUETYPE_FONT, new File("src/main/resources/PressStart2P-Regular.ttf")).deriveFont(size);
            
            return pixelFont;
            
        } catch (IOException | FontFormatException e) { // ttf not found
            
            e.printStackTrace();
        
        }
        
        return new Font("Arial", Font.PLAIN, (int)size); // if ttf not found, return Arial font
        
    }

    private static JPanel createGame() {
        JPanel createGamePanel = new JPanel();
        createGamePanel.setLayout(new BoxLayout(createGamePanel, BoxLayout.Y_AXIS));
        createGamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        createGamePanel.setMaximumSize(new Dimension(400, 300));

        JLabel createGameLabel = new JLabel("Create New Game");
//        createGameLabel.setFont(new Font("Arial", Font.PLAIN, 25));
        createGameLabel.setFont(createFont(25f));
        createGameLabel.setForeground(new Color(0, 128, 0));
        createGameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField gameNameField = new JTextField();
        gameNameField.setMaximumSize(new Dimension(300, 40));
        gameNameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameNameField.setOpaque(false);
        gameNameField.setBorder(BorderFactory.createTitledBorder("Game Name"));

        JTextArea gameDimension = new JTextArea();
        gameDimension.setMaximumSize(new Dimension(300, 40));
        gameDimension.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameDimension.setOpaque(false);
        gameDimension.setBorder(BorderFactory.createTitledBorder("Game Dimension (from 10-20)"));

        JTextArea gameTurnLength = new JTextArea();
        gameTurnLength.setMaximumSize(new Dimension(300, 40));
        gameTurnLength.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameTurnLength.setOpaque(false);
        gameTurnLength.setBorder(BorderFactory.createTitledBorder("Turn Length (0 for no time limit)"));

        JComboBox<String> gameDifficulty = new JComboBox<>();
        gameDifficulty.addItem("Easy");
        gameDifficulty.addItem("Medium");
        gameDifficulty.addItem("Hard");
        gameDifficulty.setMaximumSize(new Dimension(300, 60));
//        gameDifficulty.setFont(new Font("Arial", Font.PLAIN, 18));
        gameDifficulty.setFont(createFont(18f));
        gameDifficulty.setForeground(Color.RED);
        gameDifficulty.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameDifficulty.setOpaque(false);
        gameDifficulty.setBorder(BorderFactory.createTitledBorder("Game Difficulty"));

        JButton createGameButton = new JButton("Create Game");
        createGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        createGameButton.setMaximumSize(new Dimension(300, 30));

        createGamePanel.add(createGameLabel);
        createGamePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        createGamePanel.add(gameNameField);
        createGamePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        createGamePanel.add(gameDimension);
        createGamePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        createGamePanel.add(gameTurnLength);
        createGamePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        createGamePanel.add(gameDifficulty);
        createGamePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        createGamePanel.add(createGameButton);

        createGameButton.addActionListener(e -> {
            String gameName = gameNameField.getText();
            String dimension = gameDimension.getText();
            String turnLength = gameTurnLength.getText();
            String difficulty = (String) gameDifficulty.getSelectedItem();
            String gameID = UUID.randomUUID().toString().replace("-", "").substring(0, 6);

            // error handling
            if (gameName.isEmpty() || dimension.isEmpty() || turnLength.isEmpty()) {
                JOptionPane.showMessageDialog(createGamePanel, "Please fill out all fields", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!dimension.matches("[0-9]+")) {
                JOptionPane.showMessageDialog(createGamePanel, "Please enter a valid dimension (Integer)", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (Integer.parseInt(dimension) < 10 || Integer.parseInt(dimension) > 20) {
                JOptionPane.showMessageDialog(createGamePanel, "Please enter a dimension greater than 10 and less than 20", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!turnLength.matches("0|[1-9][0-9]*")) {   // Checking if the value is an integer 0 or greater
                JOptionPane.showMessageDialog(createGamePanel, "Please enter a valid turn length (Any positive whole number)", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                output.println("CREATE " + gameName + " " + dimension + " " + difficulty + " " + gameID + " " + turnLength);

                // clear all frame components
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(createGamePanel);
                frame.getContentPane().removeAll();
                frame.repaint();

                // centered loading screen
                JPanel loadingPanel = new JPanel();
                loadingPanel.setLayout(new BoxLayout(loadingPanel, BoxLayout.Y_AXIS));
                loadingPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
                loadingPanel.setMaximumSize(new Dimension(400, 300));
                
                JLabel loadingLabel = new JLabel("Waiting for players...");
//                loadingLabel.setFont(new Font("Arial", Font.PLAIN, 25));
                loadingLabel.setFont(createFont(25f));
                loadingLabel.setForeground(new Color(0, 0, 128));
                loadingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                loadingPanel.add(Box.createRigidArea(new Dimension(0 ,100)));
                loadingPanel.add(loadingLabel);
                loadingPanel.add(Box.createRigidArea(new Dimension(0, 100)));
                
                // Labels summarizing game info during the waiting room
                JLabel IDLabel = new JLabel("Game ID: " + gameID);
                IDLabel.setFont(pixelFont);
                IDLabel.setForeground(Color.BLUE);
                JLabel nameLabel = new JLabel("Game Name: " + gameName);
                nameLabel.setFont(pixelFont);
                nameLabel.setForeground(Color.RED);
                JLabel difficultyLabel = new JLabel("Game Difficulty: " + difficulty);
                difficultyLabel.setFont(pixelFont);
                difficultyLabel.setForeground(new Color(0, 128, 0));
                
                loadingPanel.add(IDLabel);
                loadingPanel.add(Box.createRigidArea(new Dimension(0, 100)));

                loadingPanel.add(nameLabel);
                loadingPanel.add(Box.createRigidArea(new Dimension(0, 100)));

                loadingPanel.add(difficultyLabel);
                loadingPanel.add(Box.createRigidArea(new Dimension(0, 100)));

                JButton cancelButton = new JButton("Cancel Game");
                cancelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
                cancelButton.setMaximumSize(new Dimension(300, 30));
                loadingPanel.add(cancelButton);

                cancelButton.addActionListener(e1 -> {
                    output.println("LEAVE");
                    JOptionPane.showMessageDialog(loadingPanel, "Game cancelled", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                    frame.dispose();
                    createMenu();
                });
                
                frame.add(loadingPanel, BorderLayout.CENTER);
                frame.revalidate();
            }
        });

        return createGamePanel;
    }

    private static JPanel joinRandom() {
        JPanel joinRandomPanel = new JPanel();
        joinRandomPanel.setLayout(new BoxLayout(joinRandomPanel, BoxLayout.Y_AXIS));
        joinRandomPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinRandomPanel.setMaximumSize(new Dimension(400, 300));

        JLabel joinRandomLabel = new JLabel("Join Random Game");
//        joinRandomLabel.setFont(new Font("Arial", Font.PLAIN, 25));
        joinRandomLabel.setFont(createFont(25f));
        joinRandomLabel.setForeground(new Color(128, 0, 0));
        joinRandomLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton joinRandomButton = new JButton("Join Random Game");
        joinRandomButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinRandomButton.setMaximumSize(new Dimension(300, 30));

        joinRandomPanel.add(joinRandomLabel);
        joinRandomPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        joinRandomPanel.add(joinRandomButton);

        joinRandomButton.addActionListener(e -> {
            // send request to server to join random game
            output.println("JOIN_RANDOM");
        });

        return joinRandomPanel;
    }

    private static JPanel joinID() {
        JPanel joinIDPanel = new JPanel();
        joinIDPanel.setLayout(new BoxLayout(joinIDPanel, BoxLayout.Y_AXIS));
        joinIDPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinIDPanel.setMaximumSize(new Dimension(400, 300));

        JLabel joinIDLabel = new JLabel("Join Game by ID");
//        joinIDLabel.setFont(new Font("Arial", Font.PLAIN, 25));
        joinIDLabel.setFont(createFont(25f));
        joinIDLabel.setForeground(new Color(64, 224, 208));
        joinIDLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField gameIDField = new JTextField();
        gameIDField.setMaximumSize(new Dimension(300, 40));
        gameIDField.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameIDField.setOpaque(false);
        gameIDField.setBorder(BorderFactory.createTitledBorder("Game ID"));

        JButton joinIDButton = new JButton("Join Game");
        joinIDButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinIDButton.setMaximumSize(new Dimension(300, 30));

        joinIDPanel.add(joinIDLabel);
        joinIDPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        joinIDPanel.add(gameIDField);
        joinIDPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        joinIDPanel.add(joinIDButton);

        joinIDButton.addActionListener(e -> {
            String gameID = gameIDField.getText();

            // error handling
            if (gameID.isEmpty()) {
                JOptionPane.showMessageDialog(joinIDPanel, "Please fill out all fields", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                output.println("JOIN " + gameID);
            }
        });

        return joinIDPanel;
    }

    private static JFrame createMenu(JPanel panel) {
        JFrame frame = new JFrame("MineSweeper Multiplayer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());

        // set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        JLabel title = new JLabel("MineSweeper Multiplayer");
//        title.setFont(new Font("Arial", Font.PLAIN, 40));
        title.setFont(createFont(40f));
        title.setForeground(Color.BLUE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createRigidArea(new Dimension(0, 100)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        return frame;
    }

    private static void createMenu() {
        JPanel panel = new JPanel();
        JFrame frame = createMenu(panel);

        JPanel createGamePanel = createGame();
        JPanel joinRandomPanel = joinRandom();
        JPanel joinIDPanel = joinID();

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setPreferredSize(new Dimension(500, 400)); 
        rightPanel.add(joinRandomPanel);
        rightPanel.add(joinIDPanel);

        createGamePanel.setPreferredSize(new Dimension(500, 400)); 

        // Constraints for createGamePanel
        gbc.gridx = 0;
        gbc.weightx = 0.5;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(createGamePanel, gbc);

        // Constraints for rightPanel
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(rightPanel, gbc);

        panel.add(mainPanel);
        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // set up main frame
        createMenu();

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
            try {
                socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
                output = new PrintWriter(socket.getOutputStream(), true);
                input = new ObjectInputStream(socket.getInputStream());
                System.out.println("Connected to server on " + SERVER_ADDRESS + ":" + SERVER_PORT);
            } catch (java.net.ConnectException e) {
                JOptionPane.showMessageDialog(null, "Unable to connect to the server. Please ensure the server is running and try again.", "Connection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            @SuppressWarnings("unchecked")
            ArrayList<Integer[]> mineList = (ArrayList<Integer[]>) input.readObject();

            // check if client has first move
            int dimension = input.readInt();
            boolean canMove = input.readBoolean();
            int turnLength = input.readInt();

            System.out.println("Client can move: " + canMove);

            // start client
            new Client(mineList, socket, canMove, dimension, turnLength);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}