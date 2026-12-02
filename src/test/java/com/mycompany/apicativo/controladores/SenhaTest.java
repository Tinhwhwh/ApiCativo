package com.mycompany.apicativo.controladores;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Teste unitario: o hash da senha, sem banco. */
class SenhaTest {

    @Test
    @DisplayName("caminho feliz: hash de 'admin' e o mesmo que o PostgreSQL gera no ApiCativo.sql")
    void hashDoAdminBateComOBanco() {
        // Act
        String hash = Senha.gerarHash("admin");

        // Assert: mesmo valor de encode(sha256('admin'::bytea), 'hex') do script do banco
        assertEquals("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918", hash);
    }

    @Test
    @DisplayName("invalido: senha null e recusada")
    void senhaNullERecusada() {
        assertThrows(IllegalArgumentException.class, () -> Senha.gerarHash(null));
    }
}
