package com.example.lab9_fx.Client;

import com.example.lab9_fx.Config;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.io.*;
import java.net.Socket;
import java.util.Base64;

public class Controller {
    @FXML private ComboBox<String> securityLevelBox;
    @FXML private TextField nameField;
    @FXML private TextField messageField;
    @FXML private TextArea console;

    @FXML
    public void initialize() {
        if (securityLevelBox.getItems().isEmpty()) {
            securityLevelBox.getItems().addAll(
                    "Уровень 0: Direct (Текст)",
                    "Уровень 1: Proxy (Текст)",
                    "Уровень 2: Tunnel (Base64)",
                    "Уровень 3: Proxy + Tunnel"
            );
            securityLevelBox.getSelectionModel().selectFirst();
        }
    }

    @FXML private void handleRegister() { executeCommand("REGISTER|" + nameField.getText()); }
    @FXML private void handleWish() { executeCommand("WISH|" + nameField.getText() + "|" + messageField.getText()); }
    @FXML private void handleAssign() { executeCommand("ASSIGN|admin"); }
    @FXML private void handleReveal() { executeCommand("REVEAL|admin"); }

    @FXML private void handleWho() {
        String whoResponse = sendRequest("WHO|" + nameField.getText());
        if (whoResponse.startsWith("TARGET|")) {
            String target = whoResponse.substring(7);
            log("Ваша цель: " + target);
            String wishResp = sendRequest("GET_WISHES|" + target);
            log("Её вишлист: " + (wishResp.startsWith("LIST|") ? wishResp.substring(5) : wishResp));
        } else { log(whoResponse); }
    }

    private void executeCommand(String cmd) { log(sendRequest(cmd)); }

    private String sendRequest(String rawCommand) {
        int level = securityLevelBox.getSelectionModel().getSelectedIndex();
        int port = (level == 1 || level == 3) ? Config.PROXY_SERVER_PORT : Config.MAIN_SERVER_PORT;
        String ip = Config.SERVER_IP;

        try (Socket socket = new Socket(ip, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String commandWithLevel = "[L" + level + "] " + rawCommand;

            String toSend = (level >= 2)
                    ? "ENC|" + Base64.getEncoder().encodeToString(commandWithLevel.getBytes())
                    : commandWithLevel;

            System.out.println("[КЛИЕНТ] Уровень " + level + " | Отправка: " + toSend);

            out.println(toSend);
            String resp = in.readLine();
            return (resp != null) ? resp : "Нет ответа";

        } catch (IOException e) {
            return "Ошибка: " + e.getMessage();
        }
    }

    private void log(String m) { console.appendText(m + "\n"); }
}