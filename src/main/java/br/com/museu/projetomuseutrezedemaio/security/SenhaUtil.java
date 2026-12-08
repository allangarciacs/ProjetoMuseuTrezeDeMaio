package br.com.museu.projetomuseutrezedemaio.security;

import org.mindrot.jbcrypt.BCrypt;

public class SenhaUtil {

    // Gerar hash da senha
    public static String gerarHash(String senha) {
        return BCrypt.hashpw(senha, BCrypt.gensalt(12));
    }

    // Verificar se a senha corresponde ao hash
    public static boolean verificarSenha(String senha, String hash) {
        return BCrypt.checkpw(senha, hash);
    }
}