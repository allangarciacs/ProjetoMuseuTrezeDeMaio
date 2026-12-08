package br.com.museu.projetomuseutrezedemaio.security;

import br.com.museu.projetomuseutrezedemaio.dao.UsuarioDAO;
import br.com.museu.projetomuseutrezedemaio.model.Usuario;

import java.sql.SQLException;
import java.util.Scanner;

public class CriarAdministradorInicial {

    public static void main(String[] args) throws SQLException {

        Scanner teclado = new Scanner(System.in);
        UsuarioDAO usuarioDAO = new UsuarioDAO();

        System.out.println("=== Criar administrador inicial ===");

        System.out.print("Nome: ");
        String nome = teclado.nextLine();

        System.out.print("E-mail: ");
        String email = teclado.nextLine();

        if (usuarioDAO.buscarPorEmail(email) != null) {
            System.out.println("Ja existe um usuario com esse e-mail.");
            teclado.close();
            return;
        }

        System.out.print("Senha: ");
        String senha = teclado.nextLine();

        Usuario administrador = new Usuario();

        administrador.setNome(nome);
        administrador.setEmail(email);
        administrador.setSenhaHash(senha);
        administrador.setPerfil("ADMINISTRADOR");
        administrador.setAtivo(true);

        usuarioDAO.inserir(administrador);

        System.out.println("Administrador cadastrado com sucesso!");

        teclado.close();
    }
}