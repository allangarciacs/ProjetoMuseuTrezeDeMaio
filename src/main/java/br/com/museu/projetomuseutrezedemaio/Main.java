package br.com.museu.projetomuseutrezedemaio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(
                Main.class.getResource(
                        "/br/com/museu/projetomuseutrezedemaio/view/Login.fxml"
                )
        );

        Scene scene = new Scene(fxmlLoader.load(), 400, 350);

        stage.setTitle("Login - Museu Treze de Maio");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}