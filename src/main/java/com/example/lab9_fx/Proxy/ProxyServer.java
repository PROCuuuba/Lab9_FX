package com.example.lab9_fx.Proxy;

import com.example.lab9_fx.Config;
import java.io.*;
import java.net.*;

public class ProxyServer {
    public static void main(String[] args) {
        try (ServerSocket proxySocket = new ServerSocket(Config.PROXY_SERVER_PORT)) {
            System.out.println(">>> Прокси запущен на порту " + Config.PROXY_SERVER_PORT);
            while (true) {
                Socket client = proxySocket.accept();
                System.out.println("[ПРОКСИ] Перехват соединения от клиента и пересылка на сервер...");
                new Thread(() -> handleProxy(client)).start();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void handleProxy(Socket client) {
        try (Socket server = new Socket("127.0.0.1", Config.MAIN_SERVER_PORT);
             InputStream cin = client.getInputStream(); OutputStream sout = server.getOutputStream();
             InputStream sin = server.getInputStream(); OutputStream cout = client.getOutputStream()) {

            byte[] buf = new byte[4096];
            int read = cin.read(buf);
            if (read != -1) { sout.write(buf, 0, read); sout.flush(); }

            read = sin.read(buf);
            if (read != -1) { cout.write(buf, 0, read); cout.flush(); }

        } catch (IOException e) { System.out.println("[ПРОКСИ ОШИБКА] " + e.getMessage()); }
    }
}