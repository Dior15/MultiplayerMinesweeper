package org.example;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class Minesweeper {
    // tile constructor
    private class Tile extends JButton {
        protected int rowNumber;
        protected int colNumber;
        boolean flag;

        public Tile(int rowNumber, int colNumber) {
            this.rowNumber = rowNumber;
            this.colNumber = colNumber;
            this.flag = false;
        }
        
        public void setFlag(boolean value) {this.flag = value;}
        
    }

    private final int tileSize = 75;
    private final int rows = 10;
    private final int cols = 10;
    private final double density = 0.35;
    private final int boardWidth = tileSize * rows;
    private final int boardHeight = tileSize * cols;
    private boolean gameOver = false;
    private int tilesClicked = 0;
    private Tile[][] board = new Tile[rows][cols];
    private ArrayList<Tile> mineList;

    JFrame frame = new JFrame("Minesweeper");
    JPanel panel = new JPanel();
    JPanel boardLayout = new JPanel();
    JPanel boardPanel = new JPanel();
    
    // IMAGE INITIALIZATION
    // Flag Image
    Image flagImage = new ImageIcon("src/main/resources/flag.png").getImage();
    ImageIcon resizedFlag = new ImageIcon(flagImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));
    // Mine Image
    Image mineImage = new ImageIcon("src/main/resources/mine.png").getImage();
    ImageIcon resizedMine = new ImageIcon(mineImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));

    public Minesweeper() {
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
        
        frame.add(boardPanel);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = new Tile(row, col);
                board[row][col] = tile;

                tile.setFocusable(false);
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 20));

                tile.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        Tile selectedTile = (Tile) e.getSource();
                
                        // don't respond to clicks on game over
                        if (gameOver) {
                            return;
                        }
                
                        // left click action (reveal tile)
                        if (e.getButton() == MouseEvent.BUTTON1) {
                            if (tile.getText().equals("")) {
                                // check if first move, if so, move mines
                                if (tilesClicked == 0) {
                                    ensureSafeFirstClick(selectedTile);
                                }
                
                                if (mineList.contains(selectedTile)) {
                                    tile.setIcon(resizedMine);
                                    revealMines();
                                    JOptionPane.showMessageDialog(frame, "Game Over!");
                                } else {
                                    checkForMines(selectedTile);
                                }
                            }
                        } else if (e.getButton() == MouseEvent.BUTTON3) {
                            // right click action (flag tile)
                            if (!tile.flag) { // If tile was not already flagged
                                
                                tile.setFlag(true);
                                tile.setIcon(resizedFlag);
                                
                            } else if (tile.flag) {
                                
                                tile.setIcon(null); // Remove icon
                                tile.setFlag(false); // Set flag boolean to false
                            
                            }
                        }
                    }
                });
                
                boardPanel.add(tile);
            }
        }
        frame.setVisible(true);
        this.setMines();
    }

    private void setMines() {
        mineList = new ArrayList<>();

        Random random = new Random();

        // generate mines
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (random.nextDouble() < density) {
                    mineList.add(board[i][j]);
                }
            }
        }

    }

    // on game lose, show all mines
    private void revealMines() {
        for (Tile tile : mineList) {
            tile.setIcon(resizedMine);
        }

        this.gameOver = true;
    }

    // check for mines around the selected tile
    private void checkForMines(Tile tile) {
        int row = tile.rowNumber;
        int col = tile.colNumber;
        int mineCount = 0;
        tile.setEnabled(false);
        tilesClicked += 1;

        // check for mines around the selected tile
        for (int i = row - 1; i <= row + 1; i++) {
            for (int j = col - 1; j <= col + 1; j++) {
                if (i >= 0 && i < rows && j >= 0 && j < cols) {
                    if (mineList.contains(board[i][j])) {
                        mineCount++;
                    }
                }
            }
        }

        if (mineCount > 0) {
            tile.setText(Integer.toString(mineCount));
        } else {
            tile.setText("0");
            tile.setEnabled(false);
            for (int i = row - 1; i <= row + 1; i++) {
                for (int j = col - 1; j <= col + 1; j++) {
                    if (i >= 0 && i < rows && j >= 0 && j < cols) {
                        if (board[i][j].getText() == "") {
                            checkForMines(board[i][j]);
                        }
                    }
                }
            }
        }

        // check for win condition
        if (tilesClicked == (rows * cols) - mineList.size()) {
            System.out.println("You win!");
            this.gameOver = true;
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
                        Random random = new Random();
                        int newI = random.nextInt(rows);
                        int newJ = random.nextInt(cols);

                        // check if new location is valid
                        while (mineList.contains(board[newI][newJ])) {
                            newI = random.nextInt(rows);
                            newJ = random.nextInt(cols);
                        }

                        // add mine to new location
                        mineList.add(board[newI][newJ]);
                    }
                }
            }
        }

        tilesClicked += 1;
    }

    public static void main(String[] args) {
        new Minesweeper();
    }
}
