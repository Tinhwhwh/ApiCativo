package com.mycompany.apicativo.controladores;

import static org.junit.jupiter.api.Assertions.*;

import com.mycompany.apicativo.dao.UsuarioDAO;
import com.mycompany.apicativo.modelo.Usuario;
import java.sql.SQLException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Teste unitario: nao usa banco. O controlador recebe um DAO falso
 * (feito na mao, sem Mockito) que finge ter so o usuario admin/admin.
 */
class ControlaUsuarioTest {

    @Test
    @DisplayName("caminho feliz: admin/admin entra e senha errada nao")
    void login() throws SQLException {
        // Arrange
        ControlaUsuario controlador = new ControlaUsuario(new DAOFalso());

        // Act
        Usuario usuario = controlador.autenticar("admin", "admin");

        // Assert
        assertEquals("Administrador", usuario.getNome());
        assertNull(controlador.autenticar("admin", "errada"));
    }

    /** DAO de mentira: responde sem banco. */
    private static class DAOFalso implements UsuarioDAO {

        @Override
        public Usuario autenticar(String login, String senha) {
            if ("admin".equals(login) && "admin".equals(senha)) {
                return new Usuario(1, "Administrador", "admin");
            }
            return null;
        }

        @Override
        public void salvar(String nome, String login, String senha) {
            // nao usado neste teste
        }
    }
}
