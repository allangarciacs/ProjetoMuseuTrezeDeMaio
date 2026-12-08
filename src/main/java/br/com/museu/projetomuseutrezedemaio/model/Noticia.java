package br.com.museu.projetomuseutrezedemaio.model;

import java.time.LocalDateTime;

public class Noticia {

    private int id;
    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa;
    private int categoriaId;
    private int autorId;
    private LocalDateTime dataPublicacao;
    private String situacao;
    private boolean destaque;

    public Noticia() {
    }

    public Noticia(int id, String titulo, String resumo, String texto,
                   String imagemCapa, int categoriaId, int autorId,
                   LocalDateTime dataPublicacao, String situacao,
                   boolean destaque) {
        this.id = id;
        this.titulo = titulo;
        this.resumo = resumo;
        this.texto = texto;
        this.imagemCapa = imagemCapa;
        this.categoriaId = categoriaId;
        this.autorId = autorId;
        this.dataPublicacao = dataPublicacao;
        this.situacao = situacao;
        this.destaque = destaque;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getImagemCapa() {
        return imagemCapa;
    }

    public void setImagemCapa(String imagemCapa) {
        this.imagemCapa = imagemCapa;
    }

    public int getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(int categoriaId) {
        this.categoriaId = categoriaId;
    }

    public int getAutorId() {
        return autorId;
    }

    public void setAutorId(int autorId) {
        this.autorId = autorId;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDateTime dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    public boolean isDestaque() {
        return destaque;
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
    }
}
