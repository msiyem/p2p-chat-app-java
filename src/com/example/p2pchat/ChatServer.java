package com.example.p2pchat;

import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {

    private int port;
    private ServerCallback callback;

    public interface ServerCallback {
        void onClientConnected(Socket socket);
    }

    public ChatServer(int port, ServerCallback callback) {
        this.port = port;
        this.callback = callback;
    }

    public void start() {
        new Thread(() -> {
            try {
                ServerSocket ss = new ServerSocket(port);
                System.out.println("Server running on port " + port);

                while (true) {
                    Socket client = ss.accept();
                    callback.onClientConnected(client);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
