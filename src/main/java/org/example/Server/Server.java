package org.example.Server;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
    private static ArrayList<Integer[]> mineList = new ArrayList<>();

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

    // generate mines on board
    private static void generateMines() {
        Random random = new Random();
        int rows = dimension;
        int cols = dimension;
        final double density = 0.4; // change for varying difficulty (higher = more mines)

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (random.nextDouble() < density) {
                    mineList.add(new Integer[] {i, j});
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
                    generateMines();

                    // give one of the maxClients the first move
                    Random random = new Random();
                    int firstMove = random.nextInt(maxClients);
                    System.out.println("Client " + firstMove + " has the first move");

                    // send board to all clients
                    for (ServerClient clientSocket : clients) {
                        final Socket c = clientSocket.getClientSocket();

                        try {
                            ObjectOutputStream out = new ObjectOutputStream(c.getOutputStream());
                            out.writeObject(mineList);
                            out.flush();

                            out.writeInt(dimension);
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

        System.out.println("Dimension set to " + dimension);
    }

    public static void main(String[] args) {
        setDimension(args);
        startServer();
    }
}