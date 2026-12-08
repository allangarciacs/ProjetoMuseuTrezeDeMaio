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
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class GerenciarNoticiasController {

    @FXML private TableView<Noticia> tabelaNoticias;

    @FXML private TableColumn<Noticia, Number> colId;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colSituacao;
    @FXML private TableColumn<Noticia, String> colDestaque;

    @FXML private TextField txtTitulo;
    @FXML private TextField txtResumo;
    @FXML private TextArea txtTexto;
    @FXML private TextField txtImagem;

    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private CheckBox chkDestaque;

    private final NoticiaDAO noticiaDAO = new NoticiaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private ObservableList<Noticia> listaNoticias =
            FXCollections.observableArrayList();

    private Usuario usuario;
    private Noticia noticiaSelecionada;

    @FXML
    public void initialize() {

        configurarTabela();
        carregarCategorias();
        carregarNoticias();

        tabelaNoticias.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, selecionada) -> {
                    preencherFormulario(selecionada);
                });
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    private void configurarTabela() {

        colId.setCellValueFactory(dado ->
                new SimpleIntegerProperty(dado.getValue().getId()));

        colTitulo.setCellValueFactory(dado ->
                new SimpleStringProperty(dado.getValue().getTitulo()));

        colSituacao.setCellValueFactory(dado ->
                new SimpleStringProperty(dado.getValue().getSituacao()));

        colDestaque.setCellValueFactory(dado ->
                new SimpleStringProperty(
                        dado.getValue().isDestaque() ? "Sim" : "Nao"
                ));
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

        try {
            List<Noticia> noticias = noticiaDAO.listar();

            listaNoticias.setAll(noticias);
            tabelaNoticias.setItems(listaNoticias);

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void preencherFormulario(Noticia noticia) {

        noticiaSelecionada = noticia;

        if (noticia == null) {
            limparFormulario();
            return;
        }

        txtTitulo.setText(noticia.getTitulo());
        txtResumo.setText(noticia.getResumo());
        txtTexto.setText(noticia.getTexto());
        txtImagem.setText(
                noticia.getImagemCapa() == null
                        ? ""
                        : noticia.getImagemCapa()
        );
        chkDestaque.setSelected(noticia.isDestaque());

        for (Categoria categoria : cbCategoria.getItems()) {
            if (categoria.getId() == noticia.getCategoriaId()) {
                cbCategoria.setValue(categoria);
                break;
            }
        }
    }

    @FXML
    private void onNova() {
        tabelaNoticias.getSelectionModel().clearSelection();
        limparFormulario();
        noticiaSelecionada = null;
    }

    @FXML
    private void onSalvar() {

        if (!validarPermissao()) {
            return;
        }

        try {
            validarFormulario();

            Categoria categoria = cbCategoria.getValue();

            Noticia noticia = new Noticia();

            noticia.setTitulo(txtTitulo.getText().trim());
            noticia.setResumo(txtResumo.getText().trim());
            noticia.setTexto(txtTexto.getText().trim());
            String imagem = txtImagem.getText();

            noticia.setImagemCapa(
                    imagem == null ? "" : imagem.trim()
            );
            noticia.setCategoriaId(categoria.getId());
            noticia.setAutorId(usuario.getId());
            noticia.setDestaque(chkDestaque.isSelected());

            if (noticiaSelecionada == null) {

                noticia.setSituacao("RASCUNHO");
                noticiaDAO.inserir(noticia);

                showInfo("Sucesso", "Noticia cadastrada como rascunho.");

            } else {

                noticia.setId(noticiaSelecionada.getId());
                noticia.setSituacao(noticiaSelecionada.getSituacao());

                noticiaDAO.atualizar(noticia);

                noticiaDAO.alterarDestaque(
                        noticia.getId(),
                        chkDestaque.isSelected()
                );

                showInfo("Sucesso", "Noticia atualizada.");
            }

            carregarNoticias();
            onNova();

        } catch (IllegalArgumentException e) {
            showError("Validacao", e.getMessage());

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onPublicar() {

        if (!validarPermissao()) {
            return;
        }

        if (noticiaSelecionada == null) {
            showError("Atencao", "Selecione uma noticia para publicar.");
            return;
        }

        try {
            noticiaDAO.publicar(noticiaSelecionada.getId());

            showInfo("Sucesso", "Noticia publicada.");

            carregarNoticias();
            onNova();

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onArquivar() {

        if (!validarPermissao()) {
            return;
        }

        if (noticiaSelecionada == null) {
            showError("Atencao", "Selecione uma noticia para arquivar.");
            return;
        }

        try {
            noticiaDAO.arquivar(noticiaSelecionada.getId());

            showInfo("Sucesso", "Noticia arquivada.");

            carregarNoticias();
            onNova();

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    @FXML
    private void onDestaque() {

        if (!validarPermissao()) {
            return;
        }

        if (noticiaSelecionada == null) {
            showError("Atencao", "Selecione uma noticia.");
            return;
        }

        try {
            boolean destaque = chkDestaque.isSelected();

            noticiaDAO.alterarDestaque(
                    noticiaSelecionada.getId(),
                    destaque
            );

            showInfo("Sucesso", "Destaque atualizado.");

            carregarNoticias();
            onNova();

        } catch (SQLException e) {
            showError("Banco de dados", e.getMessage());
        }
    }

    private void validarFormulario() {

        if (txtTitulo.getText() == null
                || txtTitulo.getText().isBlank()) {
            throw new IllegalArgumentException("Informe o titulo.");
        }

        if (txtResumo.getText() == null
                || txtResumo.getText().isBlank()) {
            throw new IllegalArgumentException("Informe o resumo.");
        }

        if (txtTexto.getText() == null
                || txtTexto.getText().isBlank()) {
            throw new IllegalArgumentException("Informe o texto da noticia.");
        }

        if (cbCategoria.getValue() == null) {
            throw new IllegalArgumentException("Selecione uma categoria.");
        }
    }

    private boolean validarPermissao() {

        if (usuario == null
                || (!usuario.getPerfil().equals("EDITOR")
                && !usuario.getPerfil().equals("ADMINISTRADOR"))) {

            showError("Acesso negado",
                    "Somente editores e administradores podem gerenciar noticias.");

            return false;
        }

        return true;
    }

    private void limparFormulario() {

        txtTitulo.clear();
        txtResumo.clear();
        txtTexto.clear();
        txtImagem.clear();

        cbCategoria.getSelectionModel().clearSelection();
        chkDestaque.setSelected(false);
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

    private void showInfo(String title, String msg) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}