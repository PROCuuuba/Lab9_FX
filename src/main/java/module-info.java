module com.example.lab9_fx {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.lab9_fx to javafx.fxml;
    exports com.example.lab9_fx;
    exports com.example.lab9_fx.Server;
    opens com.example.lab9_fx.Server to javafx.fxml;
    exports com.example.lab9_fx.Client;
    opens com.example.lab9_fx.Client to javafx.fxml;
}