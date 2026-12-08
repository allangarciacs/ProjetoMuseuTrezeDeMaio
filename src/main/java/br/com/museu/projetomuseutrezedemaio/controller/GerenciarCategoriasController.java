package br.com.museu.projetomuseutrezedemaio.controller;

import br.com.museu.projetomuseutrezedemaio.dao.CategoriaDAO;
import br.com.museu.projetomuseutrezedemaio.model.Categoria;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class GerenciarCategoriasController {

    @FXML private TableView<Categoria> tabelaCategorias;

    @FXML private TableColumn<Categoria, Number> colId;
    @FXML private TableColumn<Categoria, String> colNome;

    @FXML private TextField txtNome;

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private ObservableList<Categoria> listaCategorias =
            FXCollections.observableArrayList();

    private Usuario usuarioLogado;
    private Categoria categoriaSelecionada;

    @FXML
    public void initialize() {

        configurarTabela();
        carregarCategorias();

        tabelaCategorias.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, selecionada) -> {
                    preencherFormulario(selecionada);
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
    }

    private void carregarCategorias() {

        try {
            List<Categoria> categorias = categoriaDAO.listar();

            listaCategorias.setAll(categorias);
            tabelaCategorias.setItems(listaCategorias);

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void preencherFormulario(Categoria categoria) {

        categoriaSelecionada = categoria;

        if (categoria == null) {
            txtNome.clear();
            return;
        }

        txtNome.setText(categoria.getNome());
    }

    @FXML
    private void onNova() {

        tabelaCategorias.getSelectionModel().clearSelection();
        categoriaSelecionada = null;
        txtNome.clear();
    }

    @FXML
    private void onSalvar() {

        if (!validarPermissao()) {
            return;
        }

        try {
            validarFormulario();

            Categoria categoria = new Categoria();
            categoria.setNome(txtNome.getText().trim());

            if (categoriaSelecionada == null) {

                categoriaDAO.inserir(categoria);

                showInfo("Sucesso", "Categoria cadastrada.");

            } else {

                categoria.setId(categoriaSelecionada.getId());

                categoriaDAO.atualizar(categoria);

                showInfo("Sucesso", "Categoria atualizada.");
            }

            carregarCategorias();
            onNova();

        } catch (IllegalArgumentException e) {
            showError("Validacao", e.getMessage());

        } catch (SQLException e) {
            showError("Banco de dados",
                    "Nao foi possivel salvar a categoria. Verifique se ja existe uma categoria com esse nome.\n\n"
                            + e.getMessage());
        }
    }

    @FXML
    private void onExcluir() {

        if (!validarPermissao()) {
            return;
        }

        if (categoriaSelecionada == null) {
            showError("Atencao", "Selecione uma categoria.");
            return;
        }

        try {
            categoriaDAO.excluir(categoriaSelecionada.getId());

            showInfo("Sucesso", "Categoria excluida.");

            carregarCategorias();
            onNova();

        } catch (SQLException e) {
            showError("Nao foi possivel excluir",
                    "Essa categoria pode estar vinculada a uma ou mais noticias. "
                            + "Nesse caso, ela nao pode ser excluida.\n\n"
                            + e.getMessage());
        }
    }

    private void validarFormulario() {

        if (txtNome.getText() == null
                || txtNome.getText().isBlank()) {

            throw new IllegalArgumentException(
                    "Informe o nome da categoria."
            );
        }
    }

    private boolean validarPermissao() {

        if (usuarioLogado == null
                || !usuarioLogado.getPerfil().equals("ADMINISTRADOR")) {

            showError("Acesso negado",
                    "Somente administradores podem gerenciar categorias.");

            return false;
        }

        return true;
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

            Stage stage = (Stage) tabelaCategorias.getScene().getWindow();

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