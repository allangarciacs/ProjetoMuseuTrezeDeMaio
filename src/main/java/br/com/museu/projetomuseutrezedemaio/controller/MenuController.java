package br.com.museu.projetomuseutrezedemaio.controller;

import br.com.museu.projetomuseutrezedemaio.model.Usuario;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class MenuController {

    @FXML private Label lblBoasVindas;
    @FXML private Label lblPerfil;
    @FXML private Button btnGerenciarNoticias;
    @FXML private Button btnGerenciarUsuarios;
    @FXML private Button btnGerenciarCategorias;



    private Usuario usuario;

    @FXML
    public void initialize() {
        // Configuracoes iniciais da tela
    }

    public void setUsuario(Usuario usuario) {

        this.usuario = usuario;

        lblBoasVindas.setText("Bem-vindo, " + usuario.getNome());
        lblPerfil.setText("Perfil: " + usuario.getPerfil());

        boolean podeGerenciar =
                usuario.getPerfil().equals("EDITOR")
                        || usuario.getPerfil().equals("ADMINISTRADOR");

        btnGerenciarNoticias.setVisible(podeGerenciar);
        btnGerenciarNoticias.setManaged(podeGerenciar);

        boolean administrador =
                usuario.getPerfil().equals("ADMINISTRADOR");

        btnGerenciarUsuarios.setVisible(administrador);
        btnGerenciarUsuarios.setManaged(administrador);

        btnGerenciarCategorias.setVisible(administrador);
        btnGerenciarCategorias.setManaged(administrador);
    }

    @FXML
    private void onAbrirFeed() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/Feed.fxml"
                    )
            );

            Parent root = loader.load();

            FeedController controller = loader.getController();
            controller.setUsuario(usuario);

            Stage stage = (Stage) lblBoasVindas.getScene().getWindow();

            stage.setScene(new Scene(root, 850, 650));
            stage.setTitle("Noticias - Museu Treze de Maio");

        } catch (IOException e) {
            showError("Erro", "Nao foi possivel abrir o feed de noticias.");
        }
    }

    @FXML
    private void onAbrirGerenciamento() {

        if (usuario == null
                || (!usuario.getPerfil().equals("EDITOR")
                && !usuario.getPerfil().equals("ADMINISTRADOR"))) {

            showError("Acesso negado",
                    "Voce nao tem permissao para gerenciar noticias.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/GerenciarNoticias.fxml"
                    )
            );

            Parent root = loader.load();

            GerenciarNoticiasController controller = loader.getController();
            controller.setUsuario(usuario);

            Stage stage = (Stage) lblBoasVindas.getScene().getWindow();

            stage.setScene(new Scene(root, 950, 750));
            stage.setTitle("Gerenciamento de noticias");

        } catch (IOException e) {
            showError("Erro",
                    "Nao foi possivel abrir o gerenciamento de noticias.");
        }
    }

    @FXML
    private void onSair() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/Login.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) lblBoasVindas.getScene().getWindow();

            stage.setScene(new Scene(root, 400, 350));
            stage.setTitle("Login - Museu Treze de Maio");

        } catch (IOException e) {
            showError("Erro", "Nao foi possivel voltar ao login.");
        }
    }

    @FXML
    private void onAbrirGerenciamentoUsuarios() {

        if (usuario == null
                || !usuario.getPerfil().equals("ADMINISTRADOR")) {

            showError("Acesso negado",
                    "Somente administradores podem gerenciar usuarios.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/GerenciarUsuarios.fxml"
                    )
            );

            Parent root = loader.load();

            GerenciarUsuariosController controller = loader.getController();
            controller.setUsuarioLogado(usuario);

            Stage stage = (Stage) lblBoasVindas.getScene().getWindow();

            stage.setScene(new Scene(root, 850, 700));
            stage.setTitle("Gerenciamento de usuarios");

        } catch (IOException e) {
            showError("Erro",
                    "Nao foi possivel abrir o gerenciamento de usuarios.");
        }
    }

    @FXML
    private void onAbrirGerenciamentoCategorias() {

        if (usuario == null
                || !usuario.getPerfil().equals("ADMINISTRADOR")) {

            showError("Acesso negado",
                    "Somente administradores podem gerenciar categorias.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/GerenciarCategorias.fxml"
                    )
            );

            Parent root = loader.load();

            GerenciarCategoriasController controller = loader.getController();
            controller.setUsuarioLogado(usuario);

            Stage stage = (Stage) lblBoasVindas.getScene().getWindow();

            stage.setScene(new Scene(root, 700, 550));
            stage.setTitle("Gerenciamento de categorias");

        } catch (IOException e) {
            showError("Erro",
                    "Nao foi possivel abrir o gerenciamento de categorias.");
        }
    }

    private void showError(String title, String msg) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}