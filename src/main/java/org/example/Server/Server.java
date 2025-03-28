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

    // inner class for storing game information
    private static class Game {
        private String name;
        private int dimension;
        private ArrayList<Integer[]> mineList;
        private String difficulty;
        private boolean publicGame;
        private ArrayList<ServerClient> players = new ArrayList<>();

        public Game(String name, int dimension, ArrayList<Integer[]> mineList, String difficulty, boolean publicGame) {
            this.name = name;
            this.dimension = dimension;
            this.mineList = mineList;
            this.difficulty = difficulty;
            this.publicGame = publicGame;
        }

        // checks for if max clients are in game
        public void addPlayer(int id) {
            if (players.size() < maxClients) {
                players.add(clients.get(id)); // add client to game
                System.out.println("Client " + id + " joined game " + name);
            } else {
                System.out.println("Game is full. Please create a new game.");
            }

            if (players.size() == maxClients) {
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
        }


    }

    private static int PORT = 5000;
    private static List<ServerClient> clients = new ArrayList<>();
    private static int maxClients = 2;
    private static ArrayList<Integer[]> mineList = new ArrayList<>();
    private static ArrayList<Game> games = new ArrayList<>(); 

    // Holds the dimension of the board
    private static int dimension;   // Leaving non-final for now; maybe have clients change the dimension from their perspective?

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
    private static ArrayList<Integer[]> generateMines() {
        ArrayList<Integer[]> mineList = new ArrayList<>();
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

        return mineList;
    }

    // join random game
    public static void joinRandomGame(int id) {
        synchronized (clients) {
            for (Game game : games) {
                if (game.players.size() < maxClients) {
                    game.addPlayer(id);
                    System.out.println("Client " + id + " joined game " + game.name);
                    return;
                }
            }
            System.out.println("No available games. Please create a new game.");
        }
    }

    // create new game 
    public static void createGame(String name, int dimension, String difficulty, boolean publicGame, int id) {
        ArrayList<Integer[]> mineList = generateMines();
        Game game = new Game(name, dimension, mineList, difficulty, publicGame);
        games.add(game);

        game.players.add(clients.get(id)); // add client to game

        if (game.players.size() == maxClients) {
            System.out.println("Game started!");
            // send board to all clients
            for (ServerClient clientSocket : game.players) {
                final Socket c = clientSocket.getClientSocket();

                try {
                    ObjectOutputStream out = new ObjectOutputStream(c.getOutputStream());
                    out.writeObject(mineList);
                    out.flush();

                    out.writeInt(dimension);
                    out.flush();
                } catch (IOException e) {
                    e.printStackTrace();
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
                /*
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
                */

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