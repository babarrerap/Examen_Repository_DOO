package com.example.examen_doo;

import com.example.examen_doo.controller.MainController;
import javafx.application.Application;
import com.example.examen_doo.dao.PedidoMySqlDao;
import com.example.examen_doo.dao.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        PedidoRepository repository = new PedidoRepository(new PedidoMySqlDao());

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-view.fxml"));
        fxmlLoader.setControllerFactory(tipo -> new MainController(repository));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 560);
        stage.setTitle("Pastelería por encargo");
        stage.setScene(scene);
        stage.show();
    }
}