package org.example.Server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class ClientHandler extends Thread {
    private Socket clientSocket;
    private int id;

    public ClientHandler(Socket clientSocket, int id) {
        this.clientSocket = clientSocket;
        this.id = id;
    }

    // listen for commands sent from clients (eg. COORD updates)
    @Override
    public void run() {
         try (
            BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        ) {     
            System.out.println("Client from " + clientSocket.getRemoteSocketAddress());
            String command;

            while ((command = input.readLine()) != null) {
                if (command.isEmpty()) {
                    break; // Handle abrupt disconnection
                }
                String commandHeader = command.split(" ")[0];
                
                if (commandHeader.equals("JOIN_RANDOM")) {
                    Server.joinRandomGame(id);
                }

                if (commandHeader.equals("JOIN")) {
                    String gameID = command.split(" ")[1];
                    Server.joinGameByID(gameID, id);
                }

                if (commandHeader.equals("CREATE")) {
                    String name = command.split(" ")[1];
                    int dimension = Integer.parseInt(command.split(" ")[2]);
                    String difficulty = command.split(" ")[3];
                    String visibility = command.split(" ")[4];
                    String gameID = command.split(" ")[5];
                    int turnLength = Integer.parseInt(command.split(" ")[6]);
                    boolean publicGame = visibility.equalsIgnoreCase("Public");
                    Server.createGame(name, dimension, difficulty, publicGame, id, gameID, turnLength);
                }

                // Used for initial client click, sends the coordinates of first click to the other clients in game
                if (commandHeader.equals("COORD")) {
                    Server.broadcast(command + " " + id);
                }

                // Update clients life count
                if (commandHeader.equals("MINE")) {
                    Server.broadcastTo(commandHeader + " " + id);
                }

                // Sends to clients game is over when a player has lost
                if (commandHeader.equals("GAMEOVER")) {
                    System.out.println("ENDEDDDDDDDDDDDDDDDDDDD");
                    Server.broadcast(commandHeader + " " + command.split(" ")[1] + " " + id);
                }

                // sends to clients game is over when a player has won
                if (commandHeader.equals("PLAYERWON")) {
                  Server.broadcast(commandHeader + " " + command.split(" ")[1] + " " + id); // ID isn't actually used here, just sent to prevent the split methods from crashing the client when this is broadcasted
                }

                // leave game
                if (commandHeader.equals("LEAVE")) {
                    System.out.println("Client " + id + " left the game.");
                    Server.leaveGame(id);
                }
            }
            
        } catch (java.net.SocketException e) {
            System.out.println("Client disconnected: " + clientSocket.getRemoteSocketAddress());
            Server.leaveGame(id);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (Exception e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    } 
}
