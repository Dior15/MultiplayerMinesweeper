package org.example.Server;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.Image;
import javax.swing.ImageIcon;

public class Server {
    // inner class for storing server clients information
    private static class ServerClient {
        private Socket clientSocket;
        private int id;

        public ServerClient(Socket clientSocket, int id) {
            this.clientSocket = clientSocket;
            this.id = id;
        }

        public Socket getClientSocket() {
            return clientSocket;
        }

        public int getId() {
            return id;
        }
    }

    private static int PORT = 5000;
    private static List<ServerClient> clients = new ArrayList<>();
    private static int maxClients = 2;

    // create icons for flags and mines
    private static Image flagImage = new ImageIcon("src/main/resources/flag.png").getImage();
    private static ImageIcon resizedFlag = new ImageIcon(flagImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));
    private static Image mineImage = new ImageIcon("src/main/resources/mine.png").getImage();
    private static ImageIcon resizedMine = new ImageIcon(mineImage.getScaledInstance(30, 30, Image.SCALE_DEFAULT));

    // Holds the dimension of the board
    private static int dimension;   // Leaving non-final for now; maybe have clients change the dimension from their perspective?
                                      // Currently just reads as an argument from the terminal when running main()...defaults to 10

    // gracefully removes client from list
    public static void removeClient(Socket clientSocket) {
        synchronized (clients) {
            for (ServerClient client : clients) {
                if (client.getClientSocket().equals(clientSocket)) {
                    clients.remove(client);
                    break;
                }
            }
        }
    }

    // broadcast message to all clients, except sender (last argument)
    public static void broadcast(String message) {
        String[] splitMessage = message.split(" ");
        String sentFrom = splitMessage[splitMessage.length - 1];

        synchronized (clients) {
            for (ServerClient clientSocket : clients) {
                // compare client id with sentFrom
                if (clientSocket.getId() != Integer.parseInt(sentFrom)) {
                    try {
                        PrintWriter out = new PrintWriter(clientSocket.getClientSocket().getOutputStream(), true);
                        out.println(message);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // broadcast live update to specific client (might remove later for single function)
    public static void broadcastTo(String message) {
        String[] splitMessage = message.split(" ");
        String sentFrom = splitMessage[splitMessage.length - 1];

        synchronized (clients) {
            for (ServerClient clientSocket : clients) {
                // compare client id with sentFrom
                if (clientSocket.getId() == Integer.parseInt(sentFrom)) {
                    try {
                        PrintWriter out = new PrintWriter(clientSocket.getClientSocket().getOutputStream(), true);
                        out.println(message);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);

            while (true) {
                ServerClient client = new ServerClient(serverSocket.accept(), clients.size());

                // add client to client list
                synchronized (clients) {
                    clients.add(client);
                }

                System.out.println("Client connected from " + client.getClientSocket().getRemoteSocketAddress());

                // start game at maxClients clients
                if (clients.size() == maxClients) {
                    System.out.println("Game started!");
                    BoardManager boardManager = new BoardManager(resizedFlag, resizedMine, dimension); // create inital board

                    // give one of the maxClients the first move
                    Random random = new Random();
                    int firstMove = random.nextInt(maxClients);
                    System.out.println("Client " + firstMove + " has the first move");

                    // send board to all clients
                    for (ServerClient clientSocket : clients) {
                        final Socket c = clientSocket.getClientSocket();

                        try {
                            ObjectOutputStream out = new ObjectOutputStream(c.getOutputStream());
                            out.writeObject(boardManager);
                            out.flush();

                            // send first move to client
                            if (clientSocket.getId() == firstMove) {
                                out.writeBoolean(true);
                            } else {
                                out.writeBoolean(false);
                            }
                            out.flush();
                            
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }

                // start client handler
                new ClientHandler(client.getClientSocket(), client.getId()).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void setDimension(String[] args) {
      if (0 < args.length) {    // Checking to see if a dimension argument was passed
        dimension = Integer.parseInt(args[0]);
      } else {    // Defaulting to a dimension of 10
        dimension = 10;
      }
    }

    public static void main(String[] args) {
        setDimension(args);
        startServer();
    }
}