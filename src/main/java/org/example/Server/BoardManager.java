package org.example.Server;

import java.util.ArrayList;
import java.util.Random;
import java.awt.*;
import javax.swing.*;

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
    private final int rows = 10;
    private final int cols = 10;
    private final double density = 0.4; // change for varying difficulty (higher = more mines)
    private boolean gameOver = false;
    private int tilesClicked = 0;
    private Tile[][] board = new Tile[rows][cols];
    private ArrayList<Tile> mineList;
    private ImageIcon resizedMine;
    private ImageIcon resizedFlag;

    JPanel boardPanel = new JPanel();

    public BoardManager(ImageIcon resizedFlag, ImageIcon resizedMine) {
        boardPanel.setLayout(new GridLayout(rows, cols));

        this.resizedMine = resizedMine;
        this.resizedFlag = resizedFlag;

        // generate board
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = new Tile(row, col);
                board[row][col] = tile;

                tile.setFocusable(false);
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial", Font.PLAIN, 20));
                
                boardPanel.add(tile);
            }
        }

        this.setMines();
    }

    // randomly set mines on the board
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

    // on game lose, reveal all mines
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
        } else {

            // no mines nearby, recursive call all directions
            tile.setText("0");
            tile.setEnabled(false);
            for (int i = row - 1; i <= row + 1; i++) {
                for (int j = col - 1; j <= col + 1; j++) {
                    if (i >= 0 && i < rows && j >= 0 && j < cols) {
                        if (board[i][j].getText().equals("")) {
                            checkForMines(board[i][j]);
                        }
                    }
                }
            }
        }

        // check for win condition (all bombs found)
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
        tilesClicked += 1;
    }

    // checks tile clicked, updates all clients on game information and updates clients lives
    public boolean registerClick(Tile tile, int lives, PrintWriter output) {
        boolean firstClick = false;

        if (tile.getIcon() == null) {
            // check if first move, if so, move mines
            if (tilesClicked == 0) {
                ensureSafeFirstClick(tile);
                firstClick = true;
            }

            if (mineList.contains(tile)) {
                tile.setIcon(resizedMine);

                if (lives == 0) {
                    output.println("GAMEOVER"); // client ran out of lives, broadcast to all clients
                    revealMines();
                }
                
                output.println("MINE"); // mine was found, update the client's live count
            } else {
                checkForMines(tile);
            }
        }
        return firstClick;  
    }

    // flag toggle
    public void registerFlag(Tile tile) {
        if (tile.getIcon() == null && tile.getText().equals("")) {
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
}
