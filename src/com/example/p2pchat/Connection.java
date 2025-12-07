package com.example.p2pchat;

import java.io.*;
import java.net.Socket;

public class Connection {

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private MessageListener listener;

    public interface MessageListener {
        void onMessage(String msg);
    }

    public Connection(Socket socket, MessageListener listener) {
        this.socket = socket;
        this.listener = listener;

        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (Exception e) {
            e.printStackTrace();
        }

        startListening();
    }

    private void startListening() {
        new Thread(() -> {
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    listener.onMessage(line);
                }
            } catch (Exception e) {
                System.out.println("Disconnected.");
            }
        }).start();
    }

    public void sendMessage(String msg) {
        writer.println(msg);
    }

    public void close() {
        try {
            socket.close();
        } catch (Exception e) {}
    }
}
