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
            System.out.println("Client connected from " + clientSocket.getRemoteSocketAddress());
            String command;

            while ((command = input.readLine()) != null) {
                String commandHeader = command.split(" ")[0];
                
                // used for inital click
                if (commandHeader.equals("COORD")) {
                    Server.broadcast(command + " " + id);
                }

                // update client's live count
                if (commandHeader.equals("MINE")) {
                    Server.broadcastTo(commandHeader + " " + id);
                }

                // sends to clients game is over
                if (commandHeader.equals("GAMEOVER")) {
                    Server.broadcast(commandHeader + " " + id);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    } 
}
