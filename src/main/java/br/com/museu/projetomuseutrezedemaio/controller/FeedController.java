package br.com.museu.projetomuseutrezedemaio.controller;

import br.com.museu.projetomuseutrezedemaio.dao.CategoriaDAO;
import br.com.museu.projetomuseutrezedemaio.dao.NoticiaDAO;
import br.com.museu.projetomuseutrezedemaio.model.Categoria;
import br.com.museu.projetomuseutrezedemaio.model.Noticia;
import br.com.museu.projetomuseutrezedemaio.model.Usuario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FeedController {

    @FXML private TextField txtPesquisa;
    @FXML private ComboBox<Categoria> cbCategoria;

    @FXML private TableView<Noticia> tabelaNoticias;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colResumo;
    @FXML private TableColumn<Noticia, String> colData;

    @FXML private TextArea txtConteudo;

    private final NoticiaDAO noticiaDAO = new NoticiaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private ObservableList<Noticia> listaNoticias =
            FXCollections.observableArrayList();

    private Usuario usuario;

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {

        configurarTabela();
        carregarCategorias();
        carregarNoticias();

        tabelaNoticias.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, selecionada) -> {
                    exibirNoticia(selecionada);
                });
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    private void configurarTabela() {

        colTitulo.setCellValueFactory(dado ->
                new SimpleStringProperty(dado.getValue().getTitulo()));

        colResumo.setCellValueFactory(dado ->
                new SimpleStringProperty(dado.getValue().getResumo()));

        colData.setCellValueFactory(dado -> {

            if (dado.getValue().getDataPublicacao() == null) {
                return new SimpleStringProperty("");
            }

            return new SimpleStringProperty(
                    dado.getValue().getDataPublicacao().format(formatoData)
            );
        });
    }

    private void carregarCategorias() {
        try {
            List<Categoria> categorias = categoriaDAO.listar();

            cbCategoria.setItems(
                    FXCollections.observableArrayList(categorias)
            );

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void carregarNoticias() {
        pesquisarNoticias("", null);
    }

    @FXML
    private void onPesquisar() {

        String palavra = txtPesquisa.getText();

        Categoria categoria = cbCategoria.getValue();

        Integer categoriaId = null;

        if (categoria != null) {
            categoriaId = categoria.getId();
        }

        pesquisarNoticias(palavra, categoriaId);
    }

    private void pesquisarNoticias(String palavra, Integer categoriaId) {

        try {
            List<Noticia> noticias =
                    noticiaDAO.buscarPublicadas(palavra, categoriaId);

            listaNoticias.setAll(noticias);
            tabelaNoticias.setItems(listaNoticias);

            txtConteudo.clear();

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onLimpar() {

        txtPesquisa.clear();
        cbCategoria.getSelectionModel().clearSelection();

        carregarNoticias();
    }

    private void exibirNoticia(Noticia noticia) {

        if (noticia == null) {
            txtConteudo.clear();
            return;
        }

        txtConteudo.setText(
                "Titulo: " + noticia.getTitulo()
                        + "\n\nResumo: " + noticia.getResumo()
                        + "\n\n" + noticia.getTexto()
        );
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
            controller.setUsuario(usuario);

            Stage stage = (Stage) tabelaNoticias.getScene().getWindow();

            stage.setScene(new Scene(root, 400, 300));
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
}