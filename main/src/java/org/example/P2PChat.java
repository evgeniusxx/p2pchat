package org.example;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class P2PChat {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Использование:");
            System.out.println("Компиляция: javac -d out main/src/java/org/example/P2PChat.java");
            System.out.println("Хост: java -cp out org.example.P2PChat server 5000 Host");
            System.out.println("Клиент: java -cp out org.example.P2PChat client localhost 5000 Client");
            return;
        }

        String username = args[args.length - 1];

        if ("server".equals(args[0])) {
            int port = Integer.parseInt(args[1]);
            runServer(port, username);
        } else if ("client".equals(args[0])) {
            String host = args[1];
            int port = Integer.parseInt(args[2]);
            runClient(host, port, username);
        }
    }

    private static void runServer(int port, String username) throws Exception {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Подключение на порту " + port + "...");

        Socket socket = serverSocket.accept();
        System.out.println("Клиент подключен");

        startChat(socket, username);
    }

    private static void runClient(String host, int port, String username) throws Exception {
        Socket socket = new Socket(host, port);
        System.out.println("Подключено к серверу");

        startChat(socket, username);
    }

    private static void startChat(Socket socket, String username) throws Exception {
        BufferedReader socketIn = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );

        BufferedWriter socketOut = new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)
        );

        BufferedReader console = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8)
        );

        new Thread(() -> {
            try {
                String msg;
                while ((msg = socketIn.readLine()) != null) {
                    System.out.println(msg);
                }
            } catch (IOException e) {
                System.out.println("Подключение закрыто");
            }
        }).start();

        String input;
        while ((input = console.readLine()) != null) {
            String message = username + ": " + input;
            socketOut.write(message);
            socketOut.newLine();
            socketOut.flush();
        }
    }
}
