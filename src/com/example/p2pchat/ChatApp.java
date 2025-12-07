package com.example.p2pchat;

import javax.swing.*;
import java.awt.*;
import java.net.Socket;

public class ChatApp extends JFrame {

    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendBtn;
    private JButton connectBtn;
    private JButton startServerBtn;


    private Connection connection;
    private String username = "Unknown";

    public ChatApp() {
        setTitle("P2P Chat App");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        chatArea = new JTextArea();
        chatArea.setEditable(false);

        JScrollPane scroll = new JScrollPane(chatArea);
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());

        inputField = new JTextField();
        sendBtn = new JButton("Send");

        sendBtn.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());   // Enter press = send message


        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);

        JPanel top = new JPanel();
        connectBtn = new JButton("Connect to Peer");
        startServerBtn = new JButton("Start Server");

        connectBtn.addActionListener(e -> connectToPeer());
        startServerBtn.addActionListener(e -> startServer());

        top.add(startServerBtn);
        top.add(connectBtn);

        add(top, BorderLayout.NORTH);

        setVisible(true);
    }

    private void startServer() {

        String name=JOptionPane.showInputDialog(this,"Enter your username:");
        if(name!=null && !name.trim().isEmpty()){
            username = name.trim();
        }

        String portStr = JOptionPane.showInputDialog(this, "Enter port to start server:");
        int port = Integer.parseInt(portStr);

        ChatServer server = new ChatServer(port, socket -> {
            final Connection[] holder = new Connection[1];
            holder[0] = new Connection(socket, msg -> handleIncomingMessage(holder[0], msg));
            connection = holder[0];

            addMessage("✔ Peer connected!");
        });

        server.start();
        addMessage("✔ Server started as "+username+" ...");
    }

    private void connectToPeer() {
        try {
            String ip = JOptionPane.showInputDialog(this, "Enter peer IP:");
            String portStr = JOptionPane.showInputDialog(this, "Enter peer Port:");
            int port = Integer.parseInt(portStr);

            Socket socket = new Socket(ip, port);

            final Connection[] holder = new Connection[1];
            holder[0] = new Connection(socket, msg -> handleIncomingMessage(holder[0], msg));
            connection = holder[0];

            addMessage("✔ Connected to peer!");
        } catch (Exception e) {
            addMessage("❌ Connection failed!");
            e.printStackTrace();
        }
    }

    private void sendMessage() {
        if (connection == null) {
            addMessage("⚠ Not connected to any peer!");
            return;
        }

        String msg = inputField.getText().trim();
        if (msg.isEmpty()) return;

        connection.sendMessage(username+": " + msg);
        addMessage("Me: " + msg);

        inputField.setText("");
    }

    private void handleIncomingMessage(Connection conn, String msg) {
        SwingUtilities.invokeLater(() -> chatArea.append(msg + "\n"));
    }

    private void addMessage(String msg) {
        chatArea.append(msg + "\n");
    }

    public static void main(String[] args) {
        new ChatApp();
    }
}
