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
                new Thread(() -> handleProxy(client, "127.0.0.1", Config.MAIN_SERVER_PORT)).start();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void handleProxy(Socket client, String host, int port) {
        try (Socket server = new Socket(host, port);
             InputStream cin = client.getInputStream(); OutputStream sout = server.getOutputStream();
             InputStream sin = server.getInputStream(); OutputStream cout = client.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int read = cin.read(buffer);
            if (read != -1) { sout.write(buffer, 0, read); sout.flush(); }

            read = sin.read(buffer);
            if (read != -1) { cout.write(buffer, 0, read); cout.flush(); }

        } catch (IOException e) { System.out.println("Proxy error: " + e.getMessage()); }
    }
}