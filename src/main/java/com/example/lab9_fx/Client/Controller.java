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
                    "Уровень 0: Direct",
                    "Уровень 1: Proxy",
                    "Уровень 2: Туннель",
                    "Уровень 3: Proxy + Туннель"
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
            String targetName = whoResponse.substring(7);
            log("Ваша цель: " + targetName);
            String wishResponse = sendRequest("GET_WISHES|" + targetName);
            log("Вишлист: " + (wishResponse.startsWith("LIST|") ? wishResponse.substring(5) : wishResponse));
        } else { log(whoResponse); }
    }

    private void executeCommand(String cmd) { log(sendRequest(cmd)); }

    private String sendRequest(String rawCommand) {
        int level = securityLevelBox.getSelectionModel().getSelectedIndex();

        int port = (level == 1 || level == 3) ? Config.PROXY_SERVER_PORT : Config.MAIN_SERVER_PORT;
        String targetIp = Config.SERVER_IP;

        try (Socket socket = new Socket(targetIp, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String messageToSend = (level >= 2)
                    ? "ENC|" + Base64.getEncoder().encodeToString(rawCommand.getBytes())
                    : rawCommand;

            out.println(messageToSend);
            return in.readLine();
        } catch (IOException e) {
            return "Ошибка связи: " + e.getMessage();
        }
    }

    private void log(String msg) { console.appendText(msg + "\n"); }
}