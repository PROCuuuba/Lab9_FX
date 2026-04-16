package com.example.lab9_fx.Server;

import com.example.lab9_fx.Config;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class SantaServer {
    private static final int PORT = 8080;
    private static final List<String> participants = new CopyOnWriteArrayList<>();
    private static final Map<String, String> assignments = new ConcurrentHashMap<>();
    private static final Map<String, List<String>> wishes = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println(">>> Сервер запущен на порту " + Config.MAIN_SERVER_PORT);
        try (ServerSocket serverSocket = new ServerSocket(Config.MAIN_SERVER_PORT)) {
            while (true) {
                new Thread(new ClientHandler(serverSocket.accept())).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;
        public ClientHandler(Socket s) { this.socket = s; }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                String input = in.readLine();
                if (input == null) return;

                // Уровень 2 и 3: Декодирование туннеля
                if (input.startsWith("ENC|")) {
                    String encodedData = input.substring(4);
                    input = new String(Base64.getDecoder().decode(encodedData));
                    System.out.println("DEBUG [Tunnel]: Раскрыта команда -> " + input);
                }

                String[] p = input.split("\\|", 3);
                String cmd = p[0];

                switch (cmd) {
                    case "REGISTER":
                        String name = p[1];
                        if (!participants.contains(name)) participants.add(name);
                        out.println("OK|Зарегистрирован: " + name);
                        break;
                    case "WISH":
                        wishes.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p[2]);
                        out.println("OK|Желание добавлено!");
                        break;
                    case "ASSIGN":
                        assignSantas();
                        out.println("OK|Пары распределены!");
                        break;
                    case "WHO":
                        String target = assignments.get(p[1]);
                        out.println(target != null ? "TARGET|" + target : "ERROR|Пары не созданы");
                        break;
                    case "GET_WISHES":
                        List<String> list = wishes.get(p[1]);
                        out.println("LIST|" + (list == null ? "Пусто" : String.join(", ", list)));
                        break;
                    case "REVEAL":
                        out.println("RESULT|" + assignments.toString());
                        break;
                    default:
                        out.println("ERROR|Неизвестная команда");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }

        private synchronized void assignSantas() {
            if (participants.size() < 2) return;
            List<String> list = new ArrayList<>(participants);
            Collections.shuffle(list);
            for (int i = 0; i < list.size(); i++) {
                assignments.put(list.get(i), list.get((i + 1) % list.size()));
            }
        }
    }
}