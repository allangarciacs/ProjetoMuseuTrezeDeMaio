package br.com.museu.projetomuseutrezedemaio.controller;

import br.com.museu.projetomuseutrezedemaio.dao.UsuarioDAO;
import br.com.museu.projetomuseutrezedemaio.model.Usuario;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

import java.io.IOException;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField campoEmail;
    @FXML private PasswordField campoSenha;

    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    public void initialize() {
        // Configuracoes iniciais da tela
    }

    @FXML
    private void onEntrar() {
        try {
            String email = campoEmail.getText() == null
                    ? "" : campoEmail.getText().trim();

            String senha = campoSenha.getText();

            validar(email, senha);

            Usuario usuario = dao.autenticar(email, senha);

            if (usuario == null) {
                showError("Login", "E-mail ou senha incorretos, ou usuario inativo.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/Menu.fxml"
                    )
            );

            Parent root = loader.load();

            MenuController controller = loader.getController();
            controller.setUsuario(usuario);

            Stage stage = (Stage) campoEmail.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 300));
            stage.setTitle("Museu Treze de Maio");

        } catch (IllegalArgumentException e) {
            showError("Validacao", e.getMessage());

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());

        } catch (IOException e) {
            showError("Erro", "Nao foi possivel abrir a tela inicial.");
        }
    }

    @FXML
    private void onCadastrar() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/Cadastro.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) campoEmail.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 350));
            stage.setTitle("Cadastro - Museu Treze de Maio");

        } catch (IOException e) {
            showError("Erro", "Nao foi possivel abrir a tela de cadastro.");
        }
    }

    private void validar(String email, String senha) {

        if (email.isBlank()) {
            throw new IllegalArgumentException("E-mail obrigatorio.");
        }

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha obrigatoria.");
        }
    }

    private void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}