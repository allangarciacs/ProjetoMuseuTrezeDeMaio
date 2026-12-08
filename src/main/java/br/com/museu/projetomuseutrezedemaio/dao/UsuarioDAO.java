package br.com.museu.projetomuseutrezedemaio.dao;

import br.com.museu.projetomuseutrezedemaio.db.Db;
import br.com.museu.projetomuseutrezedemaio.model.Usuario;
import br.com.museu.projetomuseutrezedemaio.security.SenhaUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void inserir(Usuario usuario) throws SQLException {

        final String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            String senhaHash = SenhaUtil.gerarHash(usuario.getSenhaHash());

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, senhaHash);
            ps.setString(4, usuario.getPerfil());
            ps.setBoolean(5, usuario.isAtivo());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizarDados(Usuario usuario) throws SQLException {

        final String sql = "UPDATE usuario SET nome = ?, email = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getEmail());
            ps.setInt(3, usuario.getId());

            ps.executeUpdate();
        }
    }

    public void atualizarSenha(int id, String senha) throws SQLException {

        final String sql = "UPDATE usuario SET senha_hash = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String senhaHash = SenhaUtil.gerarHash(senha);

            ps.setString(1, senhaHash);
            ps.setInt(2, id);

            ps.executeUpdate();
        }
    }

    public void alterarAtivo(int id, boolean ativo) throws SQLException {

        final String sql = "UPDATE usuario SET ativo = ? WHERE id = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, ativo);
            ps.setInt(2, id);

            ps.executeUpdate();
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {

        final String sql = "SELECT id, nome, email, senha_hash, perfil, ativo "
                + "FROM usuario WHERE id = ?";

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

    public Usuario buscarPorEmail(String email) throws SQLException {

        final String sql = "SELECT id, nome, email, senha_hash, perfil, ativo "
                + "FROM usuario WHERE email = ?";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    public Usuario autenticar(String email, String senha) throws SQLException {

        Usuario usuario = buscarPorEmail(email);

        if (usuario == null || !usuario.isAtivo()) {
            return null;
        }

        if (SenhaUtil.verificarSenha(senha, usuario.getSenhaHash())) {
            return usuario;
        }

        return null;
    }

    public List<Usuario> listar() throws SQLException {

        final String sql = "SELECT id, nome, email, senha_hash, perfil, ativo "
                + "FROM usuario ORDER BY id DESC";

        List<Usuario> lista = new ArrayList<>();

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(map(rs));
            }
        }

        return lista;
    }

    private Usuario map(ResultSet rs) throws SQLException {

        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha_hash"),
                rs.getString("perfil"),
                rs.getBoolean("ativo")
        );
    }
}