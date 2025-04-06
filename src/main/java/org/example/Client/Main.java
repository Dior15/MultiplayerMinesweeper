package org.example.Client;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;

public class Main {
    private static Font pixelFont;
    private static Image backgroundImg;

    private static String SERVER_ADDRESS = "localhost";
    private static int SERVER_PORT = 5000;
    private static StateHandler stateHandler;

    private static class StateHandler {
        public boolean inGame = false;
        public Client client;

        public StateHandler(Client client) {
            this.client = client;
        }

        public void disconnect() {
            this.client = null;
            this.inGame = false;
        }
    }

    protected static Font createFont(float size) {
        try { // Create pixelFont from ttf in resources directory
            pixelFont = Font.createFont(Font.TRUETYPE_FONT, new File("src/main/resources/PressStart2P-Regular.ttf")).deriveFont(size);
            return pixelFont;
        } catch (IOException | FontFormatException e) { // ttf not found
            e.printStackTrace();
        }
        return new Font("Arial", Font.PLAIN, (int)size); // if ttf not found, return Arial font
    }

    // Load background image
    static {
        try {
            backgroundImg = new ImageIcon("src/main/resources/Background.png").getImage();
        } catch (Exception e) {
            backgroundImg = null;
        }
    }

    // Wrapper panel to draw background
    static class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImg != null) {
                g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    // Disconnect client and set stateHandler to null
    public void disconnectClient() {
        if (stateHandler != null && stateHandler.client != null) {
            stateHandler = null;
        }
    }

    private static JPanel createGame() {
        JPanel createGamePanel = new JPanel();
        createGamePanel.setLayout(new BoxLayout(createGamePanel, BoxLayout.Y_AXIS));
        createGamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        createGamePanel.setMaximumSize(new Dimension(400, 300));
        createGamePanel.setBackground(new Color(75, 75, 75, 220));

        JLabel createGameLabel = new JLabel("Create New Game");
        createGameLabel.setFont(createFont(25f));
        createGameLabel.setForeground(new Color(100, 255, 100));
        createGameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField gameNameField = new JTextField();
        gameNameField.setFont(createFont(13f));
        gameNameField.setForeground(Color.WHITE);
        gameNameField.setMaximumSize(new Dimension(400, 60));
        gameNameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameNameField.setOpaque(true);
        gameNameField.setBackground(new Color(85, 85, 85));
        gameNameField.setCaretColor(Color.WHITE);
        TitledBorder gameNameBorder = BorderFactory.createTitledBorder("Game Name");
        gameNameBorder.setTitleFont(createFont(13f));
        gameNameBorder.setTitleColor(Color.WHITE);
        gameNameField.setBorder(gameNameBorder);

        JTextField gameDimension = new JTextField();
        gameDimension.setFont(createFont(13f));
        gameDimension.setForeground(Color.WHITE);
        gameDimension.setMaximumSize(new Dimension(400, 60));
        gameDimension.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameDimension.setOpaque(true);
        gameDimension.setBackground(new Color(85, 85, 85));
        gameDimension.setCaretColor(Color.WHITE);
        TitledBorder gameDimBorder = BorderFactory.createTitledBorder("Game Dimension (from 10-20)");
        gameDimBorder.setTitleFont(createFont(13f));
        gameDimBorder.setTitleColor(Color.WHITE);
        gameDimension.setBorder(gameDimBorder);

        JTextField gameTurnLength = new JTextField();
        gameTurnLength.setFont(createFont(13f));
        gameTurnLength.setForeground(Color.WHITE);
        gameTurnLength.setMaximumSize(new Dimension(400, 60));
        gameTurnLength.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameTurnLength.setOpaque(true);
        gameTurnLength.setBackground(new Color(85, 85, 85));
        gameTurnLength.setCaretColor(Color.WHITE);
        TitledBorder gameTurnBorder = BorderFactory.createTitledBorder("Turn Length (0 for Unlimited)");
        gameTurnBorder.setTitleFont(createFont(13f));
        gameTurnBorder.setTitleColor(Color.WHITE);
        gameTurnLength.setBorder(gameTurnBorder);

        JComboBox<String> gameDifficulty = new JComboBox<>();
        gameDifficulty.addItem("Easy");
        gameDifficulty.addItem("Medium");
        gameDifficulty.addItem("Hard");
        gameDifficulty.setMaximumSize(new Dimension(400, 50));
        gameDifficulty.setFont(createFont(14f));
        gameDifficulty.setForeground(Color.BLACK);
        gameDifficulty.setAlignmentX(Component.CENTER_ALIGNMENT);
        TitledBorder gameDiffBorder = BorderFactory.createTitledBorder("Game Difficulty");
        gameDiffBorder.setTitleFont(createFont(10f));
        gameDifficulty.setBorder(gameDiffBorder);

        gameDifficulty.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                // Add 5px of padding on all sides
                setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                return this;
            }
        });

        JComboBox<String> gameVisibility = new JComboBox<>();
        gameVisibility.addItem("Public");
        gameVisibility.addItem("Private");
        gameVisibility.setMaximumSize(new Dimension(400, 50));
        gameVisibility.setFont(createFont(14f));
        gameVisibility.setForeground(Color.BLACK);
        gameVisibility.setAlignmentX(Component.CENTER_ALIGNMENT);
        TitledBorder gameVisBorder = BorderFactory.createTitledBorder("Game Visibility");
        gameVisBorder.setTitleFont(createFont(10f));
        gameVisibility.setBorder(gameVisBorder);

        gameVisibility.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                // Add 5px of padding on all sides
                setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                return this;
            }
        });

        JButton createGameButton = new JButton("Create Game");
        createGameButton.setFont(createFont(14f));
        createGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        createGameButton.setMaximumSize(new Dimension(400, 50));

        createGamePanel.add(Box.createRigidArea(new Dimension(0, 50)));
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
        createGamePanel.add(gameVisibility);
        createGamePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        createGamePanel.add(createGameButton);
        createGamePanel.add(Box.createRigidArea(new Dimension(0, 50)));

        createGameButton.addActionListener(_ -> {
            String gameName = gameNameField.getText();
            String dimension = gameDimension.getText();
            String turnLength = gameTurnLength.getText();
            String difficulty = (String) gameDifficulty.getSelectedItem();
            String visibility = (String) gameVisibility.getSelectedItem();
            String gameID = UUID.randomUUID().toString().replace("-", "").substring(0, 6);

            // error handling
            if (gameName.isEmpty() || dimension.isEmpty() || turnLength.isEmpty()) {
                JLabel errorLabel = new JLabel("Please fill out all fields");
                errorLabel.setFont(createFont(14f));
                JOptionPane.showMessageDialog(createGamePanel, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!dimension.matches("[0-9]+")) {
                JLabel errorLabel = new JLabel("Please enter a valid dimension (Integer)");
                errorLabel.setFont(createFont(14f));
                JOptionPane.showMessageDialog(createGamePanel, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } else if (Integer.parseInt(dimension) < 10 || Integer.parseInt(dimension) > 20) {
                JLabel errorLabel = new JLabel("Please enter a dimension greater than 10 and less than 20");
                errorLabel.setFont(createFont(14f));
                JOptionPane.showMessageDialog(createGamePanel, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!turnLength.matches("0|[1-9][0-9]*")) {   // Checking if the value is an integer 0 or greater
                JLabel errorLabel = new JLabel("Please enter a valid turn length (Any positive whole number)");
                errorLabel.setFont(createFont(14f));
                JOptionPane.showMessageDialog(createGamePanel, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                try {
                    JFrame currentFrame = (JFrame) SwingUtilities.getWindowAncestor(createGamePanel);
                    stateHandler = new StateHandler(new Client(SERVER_ADDRESS, SERVER_PORT, currentFrame));
                    stateHandler.client.output.println("CREATE " + gameName + " " + dimension + " " + difficulty + " " + visibility + " " + gameID + " " + turnLength);
                } catch (IOException ex) {
                    JLabel errorLabel = new JLabel("Failed to connect to server: " + ex.getMessage());
                    errorLabel.setFont(createFont(14f));
                    JOptionPane.showMessageDialog(createGamePanel, errorLabel, "Connection Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }

                // clear all frame components
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(createGamePanel);
                frame.getContentPane().removeAll();
                frame.repaint();
                
                // centered loading screen
                JPanel loadingPanel = new BackgroundPanel();
                loadingPanel.setLayout(new BoxLayout(loadingPanel, BoxLayout.Y_AXIS));
                loadingPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
                loadingPanel.setAlignmentY(Component.CENTER_ALIGNMENT);

                JPanel contentPanel = new JPanel();
                contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
                contentPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
                contentPanel.setMaximumSize(new Dimension(800, 600));
                contentPanel.setBackground(new Color(75,75,75,220));

                JLabel loadingLabel = new JLabel("Waiting for players...");
                loadingLabel.setFont(createFont(25f));
                loadingLabel.setForeground(new Color(0, 0, 128));
                loadingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                contentPanel.add(Box.createRigidArea(new Dimension(0,100)));
                contentPanel.add(loadingLabel);
                contentPanel.add(Box.createRigidArea(new Dimension(0,75)));

                // Labels summarizing game info during the waiting room
                JLabel IDLabel = new JLabel("Game ID: " + gameID);
                IDLabel.setFont(pixelFont);
                IDLabel.setForeground(Color.BLUE);
                IDLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel nameLabel = new JLabel("Game Name: " + gameName);
                nameLabel.setFont(pixelFont);
                nameLabel.setForeground(Color.RED);
                nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel difficultyLabel = new JLabel("Game Difficulty: " + difficulty);
                difficultyLabel.setFont(pixelFont);
                difficultyLabel.setForeground(new Color(0, 128, 0));
                difficultyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel visibilityLabel = new JLabel("Visibility: " + visibility);
                visibilityLabel.setFont(pixelFont);
                visibilityLabel.setForeground(Color.ORANGE);
                visibilityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                
                // Copy button to easily copy and share Game ID
                JButton copyID = new JButton("Copy");
                copyID.setFont(createFont(14f));
//                copyID.setAlignmentX(Component.CENTER_ALIGNMENT);
                copyID.addActionListener(_ -> {
                    StringSelection ID = new StringSelection(IDLabel.getText().substring(9));
                    Clipboard cb = Toolkit.getDefaultToolkit().getSystemClipboard();
                    cb.setContents(ID, null);
                    
                });
                
                // Panel for ID display and ID copying button
                JPanel IDPanel = new JPanel();
                IDPanel.add(IDLabel);
                IDPanel.add(Box.createRigidArea(new Dimension(50, 0)));
                IDPanel.add(copyID);
                IDPanel.setOpaque(false);

                // Add all game metrics to wait screen
                contentPanel.add(IDPanel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 50)));
                contentPanel.add(nameLabel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 50)));
                contentPanel.add(difficultyLabel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 50)));
                contentPanel.add(visibilityLabel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 75)));

                JButton cancelButton = new JButton("Cancel Game");
                cancelButton.setFont(createFont(14f));
                cancelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
                cancelButton.setMaximumSize(new Dimension(400, 100));
                stateHandler.inGame = true;

                cancelButton.addActionListener(_ -> {
                    if (stateHandler.inGame) {
                        stateHandler.client.output.println("LEAVE");
                        stateHandler.disconnect();
                    }

                    JLabel cancelLabel = new JLabel("Game cancelled");
                    cancelLabel.setFont(createFont(14f));
                    JOptionPane.showMessageDialog(loadingPanel, cancelLabel, "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                    frame.dispose();
                    createMenu();
                });

                contentPanel.add(cancelButton);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 100)));

                loadingPanel.add(Box.createVerticalGlue());
                loadingPanel.add(contentPanel);
                loadingPanel.add(Box.createVerticalGlue());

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
        joinRandomPanel.setOpaque(false);

        JLabel joinRandomLabel = new JLabel("Join Random Game");
        joinRandomLabel.setFont(createFont(25f));
        joinRandomLabel.setForeground(Color.YELLOW);
        joinRandomLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton joinRandomButton = new JButton("Join Random Game");
        joinRandomButton.setFont(createFont(14f));
        joinRandomButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinRandomButton.setMaximumSize(new Dimension(400, 50));

        joinRandomPanel.add(joinRandomLabel);
        joinRandomPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        joinRandomPanel.add(joinRandomButton);

        joinRandomButton.addActionListener(_ -> {
            // send request to server to join random game
            try {
                JFrame currentFrame = (JFrame) SwingUtilities.getWindowAncestor(joinRandomPanel);
                stateHandler = new StateHandler(new Client(SERVER_ADDRESS, SERVER_PORT, currentFrame));
                stateHandler.client.output.println("JOIN_RANDOM");
            } catch (IOException ex) {
                JLabel errorLabel = new JLabel("Failed to connect to server: " + ex.getMessage());
                errorLabel.setFont(createFont(14f));
                JOptionPane.showMessageDialog(joinRandomPanel, errorLabel, "Connection Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        return joinRandomPanel;
    }

    private static JPanel joinID() {
        JPanel joinIDPanel = new JPanel();
        joinIDPanel.setLayout(new BoxLayout(joinIDPanel, BoxLayout.Y_AXIS));
        joinIDPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinIDPanel.setMaximumSize(new Dimension(400, 300));
        joinIDPanel.setOpaque(false);

        JLabel joinIDLabel = new JLabel("Join Game by ID");
        joinIDLabel.setFont(createFont(25f));
        joinIDLabel.setForeground(new Color(50,50,255));
        joinIDLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField gameIDField = new JTextField();
        gameIDField.setFont(createFont(13f));
        gameIDField.setForeground(Color.WHITE);
        gameIDField.setMaximumSize(new Dimension(400, 60));
        gameIDField.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameIDField.setOpaque(true);
        gameIDField.setBackground(new Color(85, 85, 85));
        gameIDField.setCaretColor(Color.WHITE);
        TitledBorder border = BorderFactory.createTitledBorder("Game ID");
        border.setTitleFont(pixelFont.deriveFont(13f));
        border.setTitleColor(Color.WHITE);
        gameIDField.setBorder(border);

        JButton joinIDButton = new JButton("Join Game");
        joinIDButton.setFont(createFont(14f));
        joinIDButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinIDButton.setMaximumSize(new Dimension(400, 50));

        joinIDPanel.add(joinIDLabel);
        joinIDPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        joinIDPanel.add(gameIDField);
        joinIDPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        joinIDPanel.add(joinIDButton);

        joinIDButton.addActionListener(_ -> {
            String gameID = gameIDField.getText();

            // error handling
            if (gameID.isEmpty()) {
                JLabel errorLabel = new JLabel("Please fill out all fields");
                errorLabel.setFont(createFont(14f));
                JOptionPane.showMessageDialog(joinIDPanel, errorLabel, "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                try {
                    JFrame currentFrame = (JFrame) SwingUtilities.getWindowAncestor(joinIDPanel);
                    stateHandler = new StateHandler(new Client(SERVER_ADDRESS, SERVER_PORT, currentFrame));
                    stateHandler.client.output.println("JOIN " + gameID);
                } catch (IOException ex) {
                    JLabel errorLabel = new JLabel("Failed to connect to server: " + ex.getMessage());
                    errorLabel.setFont(createFont(14f));
                    JOptionPane.showMessageDialog(joinIDPanel, errorLabel, "Connection Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        });

        return joinIDPanel;
    }

    private static JFrame createMenu(JPanel panel) {
        JFrame frame = new JFrame("MineSweeper Multiplayer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 900);
        frame.setMinimumSize(new Dimension(1100, 900));
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(new BorderLayout());

        // set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(true);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(75,75,75,220));

        JLabel title = new JLabel("MineSweeper Multiplayer");
        title.setFont(createFont(40f));
        title.setForeground(new Color(255, 50, 50));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createRigidArea(new Dimension(0, 50)));
        titlePanel.add(Box.createRigidArea(new Dimension(1000, 50)));
        titlePanel.add(title);
        titlePanel.add(Box.createRigidArea(new Dimension(1000, 50)));
        panel.add(titlePanel);

        return frame;
    }

    protected static void createMenu() {
        JPanel panel = new BackgroundPanel();
        JFrame frame = createMenu(panel);

        JPanel createGamePanel = createGame();
        JPanel joinRandomPanel = joinRandom();
        JPanel joinIDPanel = joinID();

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.add(Box.createRigidArea(new Dimension(50, 100)));
        rightPanel.add(joinRandomPanel);
        rightPanel.add(joinIDPanel);
        rightPanel.add(Box.createRigidArea(new Dimension(50, 100)));
        rightPanel.setBackground(new Color(75,75,75,220));

        createGamePanel.setPreferredSize(new Dimension(500, 500));
        rightPanel.setPreferredSize(new Dimension(500, 500));

        gbc.gridx = 0;
        gbc.weightx = 0.5;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(createGamePanel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(rightPanel, gbc);

        panel.add(Box.createRigidArea(new Dimension(0, 50)));
        panel.add(mainPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 50)));

        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // set up main frame
        createMenu();

        try {
            // default server address and port
            SERVER_ADDRESS = "localhost";
            SERVER_PORT = 5000;

            // if server address and port are provided
            if (args.length == 1) {
                SERVER_ADDRESS = args[0];
                SERVER_PORT = Integer.parseInt(args[1]);
            } else if (args.length == 2) {
                SERVER_ADDRESS = args[0];
                SERVER_PORT = Integer.parseInt(args[1]);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
    }
}