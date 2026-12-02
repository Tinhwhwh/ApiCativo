package com.mycompany.apicativo.relatorio;

import static org.junit.jupiter.api.Assertions.*;

import com.mycompany.apicativo.modelo.Colmeia;
import com.mycompany.apicativo.modelo.Historico;
import com.mycompany.apicativo.relatorio.Relatorio.LinhaColmeia;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Teste unitario do relatorio: as listas sao montadas na mao, do jeito que
 * os DAOs devolveriam, entao nao precisa de banco.
 */
class RelatorioTest {

    @Test
    @DisplayName("borda: ativa com 30 dias sem manejo ainda nao e alerta, com 31 ja e; morta nunca e")
    void limiteDoAlerta() {
        // Arrange: "hoje" fixo em 25/11/2026, pra o teste nao mudar com o passar dos dias
        LocalDateTime hoje = LocalDateTime.of(2026, 11, 25, 20, 0);
        List<Colmeia> colmeias = List.of(
                colmeia(1, "TRINTA", "Ativa"),
                colmeia(2, "TRINTA-E-UM", "Ativa"),
                colmeia(3, "MORTA", "Morta"));
        List<Historico> manejos = List.of(
                manejo(1, LocalDate.of(2026, 10, 26)),  // 30 dias antes de hoje
                manejo(2, LocalDate.of(2026, 10, 25)),  // 31 dias antes
                manejo(3, LocalDate.of(2026, 1, 1)));   // bem antigo, mas a colmeia esta morta
        Relatorio relatorio = new Relatorio(colmeias, manejos, List.of(), List.of(), List.of(), hoje, "Teste");

        // Act
        List<LinhaColmeia> atencao = relatorio.colmeiasQuePrecisamAtencao();

        // Assert: so a de 31 dias aparece
        assertEquals(1, atencao.size());
        assertEquals("TRINTA-E-UM", atencao.get(0).getCodigo());
        assertEquals(31L, (long) atencao.get(0).getDiasSemManejo());
    }

    private static Colmeia colmeia(int id, String codigo, String status) {
        Colmeia colmeia = new Colmeia();
        colmeia.setId(id);
        colmeia.setCodigo(codigo);
        colmeia.setStatus(status);
        colmeia.setNomeSetor("Setor A");
        return colmeia;
    }

    private static Historico manejo(int idColmeia, LocalDate data) {
        Historico historico = new Historico();
        historico.setId(idColmeia);
        historico.setIdColmeia(idColmeia);
        historico.setTipoProcedimento("Revisao");
        historico.setDataRealizacao(Date.valueOf(data));
        return historico;
    }
}
