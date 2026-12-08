package br.com.museu.projetomuseutrezedemaio.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Db {

    public static Connection getConnection() throws SQLException {

        Properties propriedades = new Properties();

        try (FileInputStream arquivo = new FileInputStream("config.properties")) {

            propriedades.load(arquivo);

        } catch (IOException e) {
            throw new SQLException("Erro ao carregar config.properties.", e);
        }

        String url = propriedades.getProperty("db.url");
        String usuario = propriedades.getProperty("db.user");
        String senha = propriedades.getProperty("db.password");

        return DriverManager.getConnection(url, usuario, senha);
    }
}