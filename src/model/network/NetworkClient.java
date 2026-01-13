package model.network;

import java.io.*;
import java.net.*;
import javafx.application.Platform;

public class NetworkClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GameNetworkListener listener;
    private String host;
    private int port = 12345;

    public NetworkClient(String host, GameNetworkListener listener) {
        this.host = host;
        this.listener = listener;
    }

    public void connect(String myPseudo) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Identify ourselves
        sendMessage("JOIN:" + myPseudo);

        new Thread(() -> {
            try {
                String response;
                while ((response = in.readLine()) != null) {
                    final String msg = response;
                    Platform.runLater(() -> processMessage(msg));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void processMessage(String msg) {
        if (msg.startsWith("START:")) {
            String[] parts = msg.split(":");
            if (parts.length >= 3) {
                char letter = parts[1].charAt(0);
                String cats = parts[2];
                if (listener != null)
                    listener.onGameStarted(letter, cats);
            }
        } else if (msg.startsWith("RESULT_UPDATE:")) {
            String[] parts = msg.split(":");
            if (parts.length >= 3) {
                if (listener != null)
                    listener.onScoreUpdate(parts[1], parts[2]);
            } else {
                if (listener != null)
                    listener.onGameFinished(msg.substring(14));
            }
        } else {
            if (listener != null)
                listener.onMessageReceived(msg);
        }
    }

    public void sendMessage(String msg) {
        if (out != null)
            out.println(msg);
    }

    public void submit(String data) {
        sendMessage("SUBMIT:" + data);
    }
}
