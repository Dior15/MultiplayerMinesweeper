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
        private String mineList;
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
                System.out.println("Adding client " + id + " to game " + name);
                int playerPosition = 0;

                for (ServerClient client : clients) {
                    if (client.getId() == id) {
                        break;
                    }

                    playerPosition++;
                }

                players.add(clients.get(playerPosition)); // add client to game
                clients.get(playerPosition).setCurrentGame(this.gameID); // set current game for client
                System.out.println("PLAYERS: " + players);

                System.out.println("Client " + id + " joined game " + name);
            } else {
                System.out.println("Game is full. Please create a new game.");
            }

            if (this.players.size() == maxClients) {
                System.out.println("New game created: " + name + " with " + maxClients + " players. With ID: " + gameID);
                generateMines(this.difficulty, this.dimension);
                
                // send board to all clients
                synchronized (clients) {
                    // give one of the maxClients the first move
                    Random random = new Random();
                    int firstMove = random.nextInt(maxClients);

                    System.out.println("Client " + players.get(firstMove).getId() + " gets the first move.");

                    // send game information to all clients in game
                    Iterator<ServerClient> iterator = players.iterator();

                    while (iterator.hasNext()) {
                        int i = players.indexOf(iterator.next());

                        try {
                            Socket c = players.get(i).getClientSocket();
                            PrintWriter out = new PrintWriter(c.getOutputStream(), true);

                            out.println("GAME_BOARD " + gameID);
                            out.println("MINE_LIST " + mineList);
                            out.println("DIMENSION " + dimension);
                    
                            // send first move to client
                            if (i == firstMove) {
                                out.println("TURN " + true);
                            } else {
                                out.println("TURN " + false);
                            }

                            out.println("TURN_LENGTH " + turnLength);
                            out.flush();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    
                }
            }
        }

        // generate 
        private String generateMines(String difficulty, int dimension) {
            StringBuilder mineString = new StringBuilder();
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
                        mineString.append("M");
                    } else {
                        mineString.append("O");
                    }
                }
                mineString.append("|");
            }

            return mineString.toString();
        }
    }

    private static int PORT = 5000;
    private static int maxClients = 2; // max clients per game
    private static List<ServerClient> clients = new ArrayList<>();
    private static ArrayList<Game> games = new ArrayList<>(); 

    // gracefully removes client from list
    public static void removeClient(int id) {
        synchronized (clients) {
            Iterator<ServerClient> iterator = clients.iterator();
            while (iterator.hasNext()) {
                ServerClient client = iterator.next();
                if (client.getId() == id) {
                    iterator.remove(); // remove client from list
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

            ServerClient sentFromClient = null;
            for (ServerClient client : clients) {
                if (client.getId() == sentFromID) {
                    sentFromClient = client;
                    break;
                }
            }

            if (sentFromID == -1) {
                System.out.println("Client not found: " + sentFromID);
                return;
            }

            for (ServerClient clientSocket : clients) {
                int clientId = clientSocket.getId();

                // check if client is not the sender
                if (clientSocket.id == sentFromID) {
                    continue; 
                }

                // check if in game
                if (clientSocket.getCurrentGame() == null) {
                    System.out.println("Client " + clientId + " is not in a game.");
                    continue;
                }     

                // check if client is in the same game as the sender
                if (!clientSocket.getCurrentGame().equals(sentFromClient.getCurrentGame())) {
                    System.out.println("Client " + clientId + " is not in the same game as the sender.");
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

        synchronized (clients) {
            if (sendToId == -1) {
                System.out.println("Client not found: " + sendToId);
                return;
            }

            int clientPosition = 0;
            for (ServerClient client : clients) {
                if (client.getId() == sendToId) {
                    break;
                }

                clientPosition++;
            }

            // iterate through all clients and send message to all except the sender
            for (ServerClient clientSocket : clients) {
                int clientId = clientSocket.getId();

                System.out.println("1");


                System.out.println("2");
                // check if in game
                if (clientSocket.getCurrentGame() == null) {
                    System.out.println("Client " + clientId + " is not in a game.");
                    continue;
                }     

                System.out.println("3");
                // check if client is in the same game as the sender
                if (!clientSocket.getCurrentGame().equals(clients.get(clientPosition).getCurrentGame())) {
                    System.out.println("Client " + clientId + " is not in the same game as the sender.");
                    continue;
                }
                
                System.out.println("4");
                // check if client is not the sender
                    try {
                        System.out.println("Sending message to client " + clientId + ": " + message);
                        PrintWriter out = new PrintWriter(clientSocket.getClientSocket().getOutputStream(), true);
                        out.println(message);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                
            }
        }        
    }

    // join random game
    public static void joinRandomGame(int id) {
        System.out.println(id);

        synchronized (clients) {
            for (Game game : games) {
                if (game.players.size() < maxClients && game.publicGame) {
                    game.addPlayer(id);
                    System.out.println("Client " + id + " joined game " + game.name);
                    return;
                }
            }
            System.out.println("No available games. Please create a new game.");
            PrintWriter out = null;
            try {
                for (ServerClient client : clients) {
                    if (client.getId() == id) {
                        removeClient(id);
                        out = new PrintWriter(client.getClientSocket().getOutputStream(), true);
                        out.println("ERR No available games. Please create a new game.");
                        out.flush();
                        break;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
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
            PrintWriter out = null;
            try {
                for (ServerClient client : clients) {
                    if (client.getId() == id) {
                        removeClient(id);
                        out = new PrintWriter(client.getClientSocket().getOutputStream(), true);
                        out.println("ERR Game with ID \"" + gameID + "\" not found. Please check the code and try again.");
                        out.flush();
                        break;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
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
        
        if (turnLength < 0) {
            System.out.println("Turn length cannot be empty or negative.");
            return;
        }

        // create new game
        Game game = new Game(name, dimension, difficulty, publicGame, gameID, turnLength);
        games.add(game); // add game to game list
        game.addPlayer(id); // add client to game
    }

    // leave game
    public static void leaveGame(int id) {
        synchronized (clients) {
            Iterator<Game> iterator = games.iterator();
            while (iterator.hasNext()) {
                Game game = iterator.next();
                Iterator<ServerClient> playerIterator = game.players.iterator();
                while (playerIterator.hasNext()) {
                    ServerClient player = playerIterator.next();
                    if (player.getId() == id) {
                        playerIterator.remove(); // safely remove player using iterator
                        removeClient(id); // remove client from client list
                        System.out.println("Client " + id + " left game " + game.name);

                        // Notify all players in the game that it has ended
                        for (ServerClient clientSocket : game.players) {
                            broadcastTo("GAMEOVER " + clientSocket.getId());
                        }

                        games.remove(game); 
                        System.out.println("Game " + game.name + " has ended.");
                        break;
                    }
                }
            }
        }
    }

    private static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            int clientID = 0;

            while (true) {
                ServerClient client = new ServerClient(serverSocket.accept(), clientID++);

                // add client to client list
                synchronized (clients) {
                    clients.add(client);
                }

                System.out.println("Client connected from " + client.getClientSocket().getRemoteSocketAddress() + " with ID: " + client.getId());

                for (ServerClient c : clients) {
                    System.out.println("->>>>>>>>>>>>>>>>>>> ID: " + c.getId() + " from " + c.getClientSocket().getRemoteSocketAddress());
                }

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