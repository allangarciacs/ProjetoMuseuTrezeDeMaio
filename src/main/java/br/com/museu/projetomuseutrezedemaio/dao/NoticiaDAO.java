package br.com.museu.projetomuseutrezedemaio.dao;

import br.com.museu.projetomuseutrezedemaio.db.Db;
import br.com.museu.projetomuseutrezedemaio.model.Noticia;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {

    public void inserir(Noticia noticia) throws SQLException {

        final String sql = "INSERT INTO noticia "
                + "(titulo, resumo, texto, imagem_capa, categoria_id, autor_id, "
                + "data_publicacao, situacao, destaque) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, noticia.getTitulo());
            ps.setString(2, noticia.getResumo());
            ps.setString(3, noticia.getTexto());
            ps.setString(4, noticia.getImagemCapa());
            ps.setInt(5, noticia.getCategoriaId());
            ps.setInt(6, noticia.getAutorId());

            if (noticia.getDataPublicacao() != null) {
                ps.setTimestamp(7, Timestamp.valueOf(noticia.getDataPublicacao()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }

            ps.setString(8, noticia.getSituacao());
            ps.setBoolean(9, noticia.isDestaque());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    noticia.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizar(Noticia noticia) throws SQLException {

        final String sql = "UPDATE noticia SET titulo = ?, resumo = ?, texto = ?, "
                + "imagem_capa = ?, categoria_id = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, noticia.getTitulo());
            ps.setString(2, noticia.getResumo());
            ps.setString(3, noticia.getTexto());
            ps.setString(4, noticia.getImagemCapa());
            ps.setInt(5, noticia.getCategoriaId());
            ps.setInt(6, noticia.getId());

            ps.executeUpdate();
        }
    }

    public void publicar(int id) throws SQLException {

        final String sql = "UPDATE noticia SET situacao = 'PUBLICADA', "
                + "data_publicacao = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(2, id);

            ps.executeUpdate();
        }
    }

    public void arquivar(int id) throws SQLException {

        final String sql = "UPDATE noticia SET situacao = 'ARQUIVADA' WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void alterarDestaque(int id, boolean destaque) throws SQLException {

        final String sql = "UPDATE noticia SET destaque = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, destaque);
            ps.setInt(2, id);

            ps.executeUpdate();
        }
    }

    public Noticia buscarPorId(int id) throws SQLException {

        final String sql = "SELECT * FROM noticia WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    public List<Noticia> listar() throws SQLException {

        final String sql = "SELECT * FROM noticia ORDER BY data_publicacao DESC";

        List<Noticia> lista = new ArrayList<>();

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(map(rs));
            }
        }

        return lista;
    }

    public List<Noticia> listarPublicadas() throws SQLException {

        final String sql = "SELECT * FROM noticia "
                + "WHERE situacao = 'PUBLICADA' "
                + "ORDER BY destaque DESC, data_publicacao DESC";

        List<Noticia> lista = new ArrayList<>();

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(map(rs));
            }
        }

        return lista;
    }

    public List<Noticia> buscarPorCategoria(int categoriaId) throws SQLException {

        final String sql = "SELECT * FROM noticia "
                + "WHERE situacao = 'PUBLICADA' AND categoria_id = ? "
                + "ORDER BY destaque DESC, data_publicacao DESC";

        List<Noticia> lista = new ArrayList<>();

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoriaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(map(rs));
                }
            }
        }

        return lista;
    }

    public List<Noticia> pesquisar(String palavra) throws SQLException {

        final String sql = "SELECT * FROM noticia "
                + "WHERE situacao = 'PUBLICADA' "
                + "AND (titulo LIKE ? OR resumo LIKE ? OR texto LIKE ?) "
                + "ORDER BY destaque DESC, data_publicacao DESC";

        List<Noticia> lista = new ArrayList<>();

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pesquisa = "%" + palavra + "%";

            ps.setString(1, pesquisa);
            ps.setString(2, pesquisa);
            ps.setString(3, pesquisa);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(map(rs));
                }
            }
        }

        return lista;
    }

    public List<Noticia> buscarPublicadas(String palavra, Integer categoriaId) throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM noticia WHERE situacao = 'PUBLICADA'"
        );

        if (categoriaId != null) {
            sql.append(" AND categoria_id = ?");
        }

        if (palavra != null && !palavra.isBlank()) {
            sql.append(" AND (titulo LIKE ? OR resumo LIKE ? OR texto LIKE ?)");
        }

        sql.append(" ORDER BY destaque DESC, data_publicacao DESC");

        List<Noticia> lista = new ArrayList<>();

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int indice = 1;

            if (categoriaId != null) {
                ps.setInt(indice++, categoriaId);
            }

            if (palavra != null && !palavra.isBlank()) {
                String pesquisa = "%" + palavra.trim() + "%";

                ps.setString(indice++, pesquisa);
                ps.setString(indice++, pesquisa);
                ps.setString(indice++, pesquisa);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(map(rs));
                }
            }
        }

        return lista;
    }

    private Noticia map(ResultSet rs) throws SQLException {

        Timestamp data = rs.getTimestamp("data_publicacao");

        LocalDateTime dataPublicacao = null;

        if (data != null) {
            dataPublicacao = data.toLocalDateTime();
        }

        return new Noticia(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("resumo"),
                rs.getString("texto"),
                rs.getString("imagem_capa"),
                rs.getInt("categoria_id"),
                rs.getInt("autor_id"),
                dataPublicacao,
                rs.getString("situacao"),
                rs.getBoolean("destaque")
        );
    }
}