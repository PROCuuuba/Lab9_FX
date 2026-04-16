package com.example.lab9_fx.Client;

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
        securityLevelBox.getItems().addAll(
                "Уровень 0: Direct (Текст)",
                "Уровень 1: Proxy (Текст)",
                "Уровень 2: Туннель (Base64)",
                "Уровень 3: Proxy + Туннель"
        );
        securityLevelBox.getSelectionModel().selectFirst();
    }

    @FXML private void handleRegister() {
        executeCommand("REGISTER|" + nameField.getText());
    }

    @FXML private void handleWish() {
        executeCommand("WISH|" + nameField.getText() + "|" + messageField.getText());
    }

    @FXML private void handleAssign() {
        executeCommand("ASSIGN|admin");
    }

    @FXML private void handleWho() {
        String whoResponse = sendRequest("WHO|" + nameField.getText());

        if (whoResponse.startsWith("TARGET|")) {
            String targetName = whoResponse.substring(7);
            log("Ваша цель: " + targetName);

            String wishResponse = sendRequest("GET_WISHES|" + targetName);
            if (wishResponse.startsWith("LIST|")) {
                log("Вишлист пользователя " + targetName + ": " + wishResponse.substring(5));
            }
        } else {
            log(whoResponse);
        }
    }

    @FXML private void handleReveal() {
        executeCommand("REVEAL|admin");
    }

    private void executeCommand(String cmd) {
        String response = sendRequest(cmd);
        log(response);
    }

    private String sendRequest(String rawCommand) {
        int level = securityLevelBox.getSelectionModel().getSelectedIndex();
        int port = (level == 1 || level == 3) ? 8081 : 8080;

        try (Socket socket = new Socket("127.0.0.1", port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String messageToSend = (level >= 2)
                    ? "ENC|" + Base64.getEncoder().encodeToString(rawCommand.getBytes())
                    : rawCommand;

            out.println(messageToSend);
            String response = in.readLine();

            System.out.println("Network Debug: Out=" + messageToSend + " In=" + response);
            return (response != null) ? response : "Нет ответа от сервера";

        } catch (IOException e) {
            return "Ошибка связи: " + e.getMessage();
        }
    }

    private void log(String msg) {
        console.appendText(msg + "\n");
    }
}