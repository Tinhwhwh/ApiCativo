package com.mycompany.apicativo.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.mycompany.apicativo.ConversorData;
import com.mycompany.apicativo.modelo.Colmeia;
import com.mycompany.apicativo.modelo.Localizacao;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Teste de integracao: o DAO falando com um PostgreSQL de verdade, mas no
 * banco de TESTE (apicativo_teste). Tudo roda numa transacao e no final
 * leva rollback, entao o banco volta exatamente como estava.
 */
class ColmeiaDAOTest {

    private static Connection conexao;
    private ColmeiaDAO dao;
    private int idSetor;

    @BeforeAll
    static void abrirConexao() throws SQLException {
        conexao = BancoDeTeste.conectar();
    }

    @AfterAll
    static void fecharConexao() throws SQLException {
        if (conexao != null) {
            conexao.close();
        }
    }

    @BeforeEach
    void iniciar() throws SQLException {
        conexao.setAutoCommit(false);
        dao = new ColmeiaDAOjdbc(conexao);
        // toda colmeia precisa de um setor: o teste cria o seu, nao conta com o id 1
        LocalizacaoDAO setores = new LocalizacaoDAOjdbc(conexao);
        setores.inserir(new Localizacao(0, "Setor Teste Colmeias", ""));
        idSetor = setores.buscarPorNome("Setor Teste Colmeias").get(0).getId();
    }

    @AfterEach
    void desfazer() throws SQLException {
        conexao.rollback();
    }

    @Test
    @DisplayName("integracao: inserir e buscar de volta, ja com o nome do setor")
    void inserirEBuscarDeVolta() throws SQLException {
        // Arrange
        Colmeia nova = new Colmeia();
        nova.setCodigo("TESTE-001");
        nova.setDataInstalacao(ConversorData.paraData("10/03/2026"));
        nova.setStatus("Ativa");
        nova.setTamanhoCaixa("Ninho");
        nova.setEstiloCaixa("Langstroth");
        nova.setIdLocalizacao(idSetor);

        // Act
        dao.inserir(nova);
        Colmeia lida = dao.buscarPorCodigo("TESTE-001").get(0);

        // Assert
        assertEquals("TESTE-001", lida.getCodigo());
        assertEquals("10/03/2026", ConversorData.paraTela(lida.getDataInstalacao()));
        assertEquals("Ativa", lida.getStatus());
        assertEquals("Setor Teste Colmeias", lida.getNomeSetor());
    }
}
