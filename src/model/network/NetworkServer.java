package model.network;

import java.io.*;
import java.net.*;
import java.util.*;

public class NetworkServer {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private int port = 12345;
    private boolean running = false;
    private char currentLetter;
    private String currentCategories;

    private GameNetworkListener listener;
    private List<String> clientPseudos = new ArrayList<>();

    public void setListener(GameNetworkListener listener) {
        this.listener = listener;
    }

    public void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                running = true;
                System.out.println("Server started on port " + port);

                while (running) {
                    Socket socket = serverSocket.accept();
                    ClientHandler client = new ClientHandler(socket);
                    clients.add(client);
                    new Thread(client).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // Add player to system
    private synchronized void addPlayer(String pseudo) {
        clientPseudos.add(pseudo);
        broadcast("PLAYER_LIST:" + String.join(",", clientPseudos));
        if (listener != null) {
            listener.onPlayerListUpdate(new ArrayList<>(clientPseudos));
        }
    }

    private synchronized void removePlayer(String pseudo) {
        if (clientPseudos.remove(pseudo)) {
            broadcast("PLAYER_LIST:" + String.join(",", clientPseudos));
            if (listener != null) {
                listener.onPlayerListUpdate(new ArrayList<>(clientPseudos));
            }
        }
    }

    public void startGame(char letter, List<String> categories) {
        this.currentLetter = letter;
        this.currentCategories = String.join(",", categories);
        broadcast("START:" + letter + ":" + currentCategories);
    }

    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            for (ClientHandler client : new ArrayList<>(clients)) {
                client.socket.close();
            }
            clients.clear();
            clientPseudos.clear();
        } catch (IOException e) {
            System.err.println("Server stop error: " + e.getMessage());
        }
    }

    public synchronized void broadcast(String message) {
        Iterator<ClientHandler> it = clients.iterator();
        while (it.hasNext()) {
            ClientHandler client = it.next();
            try {
                client.sendMessage(message);
            } catch (Exception e) {
                it.remove();
            }
        }
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String pseudo = "Unknown";

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    System.out.println("Server received: " + inputLine);

                    if (inputLine.startsWith("JOIN:")) {
                        this.pseudo = inputLine.substring(5);
                        addPlayer(this.pseudo);
                    } else if (inputLine.startsWith("SUBMIT:")) {
                        // Process results (simplified for now)
                        broadcast("RESULT_UPDATE:" + pseudo + ":" + inputLine.substring(7));
                    }
                }
            } catch (IOException e) {
                System.out.println("Client disconnected");
            } finally {
                clients.remove(this);
                removePlayer(this.pseudo);
            }
        }

        public void sendMessage(String msg) {
            if (out != null)
                out.println(msg);
        }
    }
}
