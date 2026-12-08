package br.com.museu.projetomuseutrezedemaio.controller;

import br.com.museu.projetomuseutrezedemaio.dao.UsuarioDAO;
import br.com.museu.projetomuseutrezedemaio.model.Usuario;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class GerenciarUsuariosController {

    @FXML private TableView<Usuario> tabelaUsuarios;

    @FXML private TableColumn<Usuario, Number> colId;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colEmail;
    @FXML private TableColumn<Usuario, String> colPerfil;
    @FXML private TableColumn<Usuario, String> colAtivo;

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;

    @FXML private ComboBox<String> cbPerfil;
    @FXML private CheckBox chkAtivo;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private ObservableList<Usuario> listaUsuarios =
            FXCollections.observableArrayList();

    private Usuario usuarioLogado;
    private Usuario usuarioSelecionado;

    @FXML
    public void initialize() {

        configurarTabela();

        cbPerfil.setItems(FXCollections.observableArrayList(
                "LEITOR",
                "EDITOR",
                "ADMINISTRADOR"
        ));

        carregarUsuarios();

        tabelaUsuarios.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, selecionado) -> {
                    preencherFormulario(selecionado);
                });
    }

    public void setUsuarioLogado(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    private void configurarTabela() {

        colId.setCellValueFactory(dado ->
                new SimpleIntegerProperty(dado.getValue().getId()));

        colNome.setCellValueFactory(dado ->
                new SimpleStringProperty(dado.getValue().getNome()));

        colEmail.setCellValueFactory(dado ->
                new SimpleStringProperty(dado.getValue().getEmail()));

        colPerfil.setCellValueFactory(dado ->
                new SimpleStringProperty(dado.getValue().getPerfil()));

        colAtivo.setCellValueFactory(dado ->
                new SimpleStringProperty(
                        dado.getValue().isAtivo() ? "Sim" : "Nao"
                ));
    }

    private void carregarUsuarios() {

        try {
            List<Usuario> usuarios = usuarioDAO.listar();

            listaUsuarios.setAll(usuarios);
            tabelaUsuarios.setItems(listaUsuarios);

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void preencherFormulario(Usuario usuario) {

        usuarioSelecionado = usuario;

        if (usuario == null) {
            limparFormulario();
            return;
        }

        txtNome.setText(usuario.getNome());
        txtEmail.setText(usuario.getEmail());
        txtSenha.clear();

        cbPerfil.setValue(usuario.getPerfil());
        chkAtivo.setSelected(usuario.isAtivo());
    }

    @FXML
    private void onNovo() {

        tabelaUsuarios.getSelectionModel().clearSelection();
        usuarioSelecionado = null;

        limparFormulario();
        chkAtivo.setSelected(true);
    }

    @FXML
    private void onSalvar() {

        if (!validarPermissao()) {
            return;
        }

        try {
            validarFormulario();

            Usuario usuario = new Usuario();

            usuario.setNome(txtNome.getText().trim());
            usuario.setEmail(txtEmail.getText().trim());
            usuario.setPerfil(cbPerfil.getValue());

            if (usuarioSelecionado == null) {

                String senha = txtSenha.getText();

                if (senha == null || senha.length() < 8) {
                    throw new IllegalArgumentException(
                            "A senha deve possuir pelo menos 8 caracteres."
                    );
                }

                usuario.setSenhaHash(senha);
                usuario.setAtivo(true);

                usuarioDAO.inserir(usuario);

                showInfo("Sucesso", "Usuario cadastrado.");

            } else {

                usuario.setId(usuarioSelecionado.getId());

                usuarioDAO.atualizarDados(usuario);

                usuarioDAO.alterarAtivo(
                        usuario.getId(),
                        chkAtivo.isSelected()
                );

                showInfo("Sucesso", "Dados do usuario atualizados.");
            }

            carregarUsuarios();
            onNovo();

        } catch (IllegalArgumentException e) {
            showError("Validacao", e.getMessage());

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onAlterarAtivo() {

        if (!validarPermissao()) {
            return;
        }

        if (usuarioSelecionado == null) {
            showError("Atencao", "Selecione um usuario.");
            return;
        }

        if (usuarioSelecionado.getId() == usuarioLogado.getId()) {
            showError("Atencao",
                    "Nao e permitido desativar a propria conta.");
            return;
        }

        try {
            boolean novoEstado = !usuarioSelecionado.isAtivo();

            usuarioDAO.alterarAtivo(
                    usuarioSelecionado.getId(),
                    novoEstado
            );

            showInfo("Sucesso",
                    novoEstado ? "Usuario ativado." : "Usuario desativado.");

            carregarUsuarios();
            onNovo();

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void validarFormulario() {

        if (txtNome.getText() == null
                || txtNome.getText().isBlank()) {
            throw new IllegalArgumentException("Informe o nome.");
        }

        if (txtEmail.getText() == null
                || txtEmail.getText().isBlank()) {
            throw new IllegalArgumentException("Informe o e-mail.");
        }

        if (cbPerfil.getValue() == null) {
            throw new IllegalArgumentException("Selecione um perfil.");
        }
    }

    private boolean validarPermissao() {

        if (usuarioLogado == null
                || !usuarioLogado.getPerfil().equals("ADMINISTRADOR")) {

            showError("Acesso negado",
                    "Somente administradores podem gerenciar usuarios.");

            return false;
        }

        return true;
    }

    private void limparFormulario() {

        txtNome.clear();
        txtEmail.clear();
        txtSenha.clear();

        cbPerfil.getSelectionModel().clearSelection();
        chkAtivo.setSelected(false);
    }

    @FXML
    private void onVoltar() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/com/museu/projetomuseutrezedemaio/view/Menu.fxml"
                    )
            );

            Parent root = loader.load();

            MenuController controller = loader.getController();
            controller.setUsuario(usuarioLogado);

            Stage stage = (Stage) tabelaUsuarios.getScene().getWindow();

            stage.setScene(new Scene(root, 400, 350));
            stage.setTitle("Museu Treze de Maio");

        } catch (IOException e) {
            showError("Erro", "Nao foi possivel voltar ao menu.");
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