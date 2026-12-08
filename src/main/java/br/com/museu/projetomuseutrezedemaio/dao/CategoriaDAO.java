package br.com.museu.projetomuseutrezedemaio.dao;

import br.com.museu.projetomuseutrezedemaio.db.Db;
import br.com.museu.projetomuseutrezedemaio.model.Categoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public void inserir(Categoria categoria) throws SQLException {

        final String sql = "INSERT INTO categoria (nome) VALUES (?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, categoria.getNome());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    categoria.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizar(Categoria categoria) throws SQLException {

        final String sql = "UPDATE categoria SET nome = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, categoria.getNome());
            ps.setInt(2, categoria.getId());

            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {

        final String sql = "DELETE FROM categoria WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Categoria buscarPorId(int id) throws SQLException {

        final String sql = "SELECT id, nome FROM categoria WHERE id = ?";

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

    public List<Categoria> listar() throws SQLException {

        final String sql = "SELECT id, nome FROM categoria ORDER BY id DESC";

        List<Categoria> lista = new ArrayList<>();

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(map(rs));
            }
        }

        return lista;
    }

    private Categoria map(ResultSet rs) throws SQLException {

        return new Categoria(
                rs.getInt("id"),
                rs.getString("nome")
        );
    }
}