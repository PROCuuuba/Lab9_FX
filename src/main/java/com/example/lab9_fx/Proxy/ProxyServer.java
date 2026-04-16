package com.example.lab9_fx.Proxy;

import java.io.*;
import java.net.*;

public class ProxyServer {
    public static void main(String[] args) {
        int proxyPort = 8081;
        String serverHost = "127.0.0.1";
        int serverPort = 8080;

        try (ServerSocket proxySocket = new ServerSocket(proxyPort)) {
            System.out.println(">>> Прокси запущен на порту " + proxyPort);
            while (true) {
                Socket client = proxySocket.accept();
                new Thread(() -> handleProxy(client, serverHost, serverPort)).start();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void handleProxy(Socket client, String host, int port) {
        try (Socket server = new Socket(host, port);
             InputStream cin = client.getInputStream(); OutputStream cout = client.getOutputStream();
             InputStream sin = server.getInputStream(); OutputStream sout = server.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead = cin.read(buffer);
            if (bytesRead != -1) {
                sout.write(buffer, 0, bytesRead);
                sout.flush();
            }

            bytesRead = sin.read(buffer);
            if (bytesRead != -1) {
                cout.write(buffer, 0, bytesRead);
                cout.flush();
            }
        } catch (IOException e) { System.out.println("Прокси-ошибка: " + e.getMessage()); }
    }
}