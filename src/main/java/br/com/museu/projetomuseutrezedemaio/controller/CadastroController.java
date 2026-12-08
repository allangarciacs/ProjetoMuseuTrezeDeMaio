package br.com.museu.projetomuseutrezedemaio.controller;

import br.com.museu.projetomuseutrezedemaio.dao.UsuarioDAO;
import br.com.museu.projetomuseutrezedemaio.model.Usuario;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class CadastroController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;

    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    public void initialize() {
        // Configuracoes iniciais da tela
    }

    @FXML
    private void onSalvar() {
        try {
            String nome = txtNome.getText() == null ? "" : txtNome.getText().trim();
            String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
            String senha = txtSenha.getText();

            validar(nome, email, senha);

            if (dao.buscarPorEmail(email) != null) {
                showError("Cadastro", "Este e-mail ja esta cadastrado.");
                return;
            }

            Usuario usuario = new Usuario();
            usuario.setNome(nome);
            usuario.setEmail(email);
            usuario.setSenhaHash(senha);
            usuario.setPerfil("LEITOR");
            usuario.setAtivo(true);

            dao.inserir(usuario);

            showInfo("Cadastro", "Usuario cadastrado com sucesso.");
            onNovo();

        } catch (IllegalArgumentException e) {
            showError("Validacao", e.getMessage());
        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onNovo() {
        txtNome.clear();
        txtEmail.clear();
        txtSenha.clear();
    }

    @FXML
    private void onVoltar() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/Login.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) txtNome.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 350));
            stage.setTitle("Login - Museu Treze de Maio");

        } catch (IOException e) {
            showError("Erro", "Nao foi possivel abrir a tela de login.");
        }
    }

    private void validar(String nome, String email, String senha) {
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome obrigatorio.");
        }

        if (email.isBlank()) {
            throw new IllegalArgumentException("E-mail obrigatorio.");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Informe um e-mail valido.");
        }

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha obrigatoria.");
        }

        if (senha.length() < 8) {
            throw new IllegalArgumentException("A senha deve ter no minimo 8 caracteres.");
        }
    }

    private void showError(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}