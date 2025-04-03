package org.example.Server;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Server {
    // inner class for storing server clients information
    private static class ServerClient {
        private Socket clientSocket;
        private int id;
        private String currentGame;

        public ServerClient(Socket clientSocket, int id) {
            this.clientSocket = clientSocket;
            this.id = id;
        }

        public void setCurrentGame(String currentGame) {
            this.currentGame = currentGame;
        }

        public String getCurrentGame() {
            return currentGame;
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
        private String gameID;
        private int dimension;
        private ArrayList<Integer[]> mineList;
        private String difficulty;
        private boolean publicGame;
        private ArrayList<ServerClient> players = new ArrayList<>();
        int turnLength;

        public Game(String name, int dimension, String difficulty, boolean publicGame, String gameID, int turnLength) {
            this.gameID = gameID;
            this.name = name;
            this.dimension = dimension;
            this.mineList = this.generateMines(difficulty, dimension);
            this.difficulty = difficulty;
            this.publicGame = publicGame;
            this.turnLength = turnLength;
        }

        // checks for if max clients are in game
        public void addPlayer(int id) {
            if (players.size() < maxClients) {
                players.add(clients.get(id)); // add client to game
                clients.get(id).setCurrentGame(this.gameID); // set current game for client
                System.out.println("Client " + id + " joined game " + name);
            } else {
                System.out.println("Game is full. Please create a new game.");
            }

            if (players.size() == maxClients) {
                System.out.println("New game created: " + name + " with " + maxClients + " players. With ID: " + gameID);
                generateMines(this.difficulty, this.dimension);

                // give one of the maxClients the first move
                Random random = new Random();
                int firstMove = random.nextInt(maxClients);

                System.out.println("Client " + players.get(firstMove).getId() + " gets the first move.");
                
                // send board to all clients
                synchronized (clients) {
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

                            out.writeInt(turnLength);
                            out.flush();
                            
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }

        // generate 
        private ArrayList<Integer[]> generateMines(String difficulty, int dimension) {
            ArrayList<Integer[]> mineList = new ArrayList<>();
            Random random = new Random();
            int rows = dimension;
            int cols = dimension;
            double density = 0.4;

            switch(difficulty) {
                case "Easy":
                    density = 0.2; // 20% density for easy
                    break;

                case "Medium":
                    density = 0.4; // 40% density for medium
                    break;

                case "Hard":
                    density = 0.6; // 60% density for hard
                    break;

                default:
                    density = 0.4; // default to medium if invalid difficulty
                    break;
            }

            // generate mines based on density
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (random.nextDouble() < density) {
                        mineList.add(new Integer[] {i, j});
                    }
                }
            }

            return mineList;
        }
    }

    private static int PORT = 5000;
    private static int maxClients = 2; // max clients per game
    private static List<ServerClient> clients = new ArrayList<>();
    private static ArrayList<Game> games = new ArrayList<>(); 

    // gracefully removes client from list
    public static void removeClient(int id) {
        synchronized (clients) {
            for (int i = 0; i < clients.size(); i++) {
                if (clients.get(i).getId() == id) {
                    clients.remove(i);
                    System.out.println("Client " + id + " disconnected.");
                    break;
                }
            }
        }
    }

    // broadcast message to all clients in game, except the sender
    public static void broadcast(String message) {
        String[] splitMessage = message.split(" ");
        String sentFrom = splitMessage[splitMessage.length - 1];
        
        // iterate through all clients and send message to all except the sender
        synchronized (clients) {
            int sentFromID = Integer.parseInt(sentFrom);

            if (sentFromID == -1) {
                System.out.println("Client not found: " + sentFromID);
                return;
            }

            for (ServerClient clientSocket : clients) {
                int clientId = clientSocket.getId();
                if (!clients.get(clientId).getCurrentGame().equals(clients.get(sentFromID).getCurrentGame())) {
                    continue; 
                }
                
                // check if client is not the sender
                if (clientId != sentFromID) {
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

    // broadcast live update to specific client
    public static void broadcastTo(String message) {
        String[] splitMessage = message.split(" ");
        String sendToClientID = splitMessage[splitMessage.length - 1];
        int sendToId = Integer.parseInt(sendToClientID);

        ServerClient clientSocket = clients.get(sendToId); // get the requested client

        // check if client exists
        if (clientSocket == null) {
            System.out.println("Client not found: " + sendToId);
            return;
        }

        // send the message to client
        try {
            PrintWriter out = new PrintWriter(clientSocket.getClientSocket().getOutputStream(), true);
            out.println(message);
        } catch (IOException e) {
            e.printStackTrace();
        }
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

    // join game by ID
    public static void joinGameByID(String gameID, int id) {
        synchronized (clients) {
            for (Game game : games) {
                if (game.gameID.equals(gameID)) {
                    game.addPlayer(id);
                    System.out.println("Client " + id + " joined game " + game.name);
                    return;
                }
            }
            System.out.println("Game not found. Please create a new game.");
        }
    }

    // create new game 
    public static void createGame(String name, int dimension, String difficulty, boolean publicGame, int id, String gameID, int turnLength) {
        if (name == null || name.isEmpty()) {
            System.out.println("Game name cannot be empty.");
            return;
        }

        if (dimension < 10 || dimension > 20) {
            System.out.println("Invalid dimension. Please choose a dimension between 10 and 20.");
            return;
        }

        if (difficulty == null || difficulty.isEmpty()) {
            System.out.println("Difficulty cannot be empty.");
            return;
        }

        if (gameID == null || gameID.isEmpty()) {
            System.out.println("Game ID cannot be empty.");
            return;
        }
        
        if (turnLength <= 0) {
            System.out.println("Turn length cannot be empty or negative.");
            return;
        }

        // create new game
        Game game = new Game(name, dimension, difficulty, publicGame, gameID, turnLength);
        games.add(game); // add game to game list
        game.addPlayer(id); // add client to game

        // send game information to all clients in the game, when game is full
        if (game.players.size() == maxClients) {            
            for (ServerClient clientSocket : game.players) {
                final Socket c = clientSocket.getClientSocket();

                try {
                    ObjectOutputStream out = new ObjectOutputStream(c.getOutputStream());
                    out.writeObject(game.mineList);
                    out.flush();

                    out.writeInt(dimension);
                    out.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // leave game
    public static void leaveGame(int id) {
        synchronized (clients) {
            Iterator<Game> iterator = games.iterator();
            while (iterator.hasNext()) {
                Game game = iterator.next();
                for (int i = 0; i < game.players.size(); i++) {
                    if (game.players.get(i).getId() == id) {
                        game.players.remove(i);
                        removeClient(id); // remove client from client list
                        System.out.println("Client " + id + " left game " + game.name);

                        // Notify all players in the game that it has ended
                        for (ServerClient clientSocket : game.players) {
                            broadcastTo("GAMEOVER " + clientSocket.getId());
                        }

                        break;
                    }
                }

                if (game.players.size() == 0) {
                    games.remove(game); 
                    System.out.println("Game " + game.name + " has ended.");
                    break;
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

                // start a new thread for each client
                new ClientHandler(client.getClientSocket(), client.getId()).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        startServer();
    }
}