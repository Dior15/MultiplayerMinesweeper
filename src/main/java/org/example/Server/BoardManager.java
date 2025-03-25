package org.example.Server;

import java.util.ArrayList;
import java.util.Random;
import java.awt.*;
import javax.swing.*;
import java.io.Serializable;

// generates the minesweeper board
public class BoardManager implements Serializable {
    // tile constructor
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
    private final double density = 0.35; // change for varying difficulty
    private boolean gameOver = false;
    private int tilesClicked = 0;
    private Tile[][] board = new Tile[rows][cols];
    private ArrayList<Tile> mineList;

    JPanel boardPanel = new JPanel();

    public BoardManager() {
        boardPanel.setLayout(new GridLayout(rows, cols));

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

    // on game lose, show all mines
    private void revealMines() {
        for (Tile tile : mineList) {
            tile.setText("M");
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

    public boolean registerClick(Tile tile) {
        boolean reOrganize = false;

        if (tile.getText().equals("")) {
            // check if first move, if so, move mines
            if (tilesClicked == 0) {
                ensureSafeFirstClick(tile);
                reOrganize = true;
            }

            if (mineList.contains(tile)) {
                tile.setText("M");
                revealMines();
            } else {
                checkForMines(tile);
            }
        }

        return reOrganize;
    }

    public void registerFlag(Tile tile) {
        if (tile.getText().equals("")) {
            tile.setText("F");
        } else if (tile.getText().equals("F")) {
            tile.setText("");
        }
    }

    public Tile getTile(int row, int col) {
        return board[row][col];
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public JPanel getBoardPanel() {
        return boardPanel;
    }
}
