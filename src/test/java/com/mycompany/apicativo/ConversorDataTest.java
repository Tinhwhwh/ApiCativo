package com.mycompany.apicativo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Teste unitario: conversao das datas da tela (dd/mm/aaaa), sem banco. */
class ConversorDataTest {

    @Test
    @DisplayName("caminho feliz: a data digitada vira Date e volta igual pra tela")
    void idaEVolta() {
        // Act
        Date data = ConversorData.paraData("25/11/2026");

        // Assert
        assertEquals("25/11/2026", ConversorData.paraTela(data));
    }

    @Test
    @DisplayName("borda: 29/02 so existe em ano bissexto")
    void anoBissexto() {
        assertTrue(ConversorData.isDataValida("29/02/2024"));  // 2024 e bissexto
        assertFalse(ConversorData.isDataValida("29/02/2026")); // 2026 nao e
    }

    @Test
    @DisplayName("invalido: texto que nao e data e recusado com IllegalArgumentException")
    void textoInvalido() {
        assertFalse(ConversorData.isDataValida(null));
        assertEquals("", ConversorData.paraTela(null)); // sem data, a tela mostra vazio
        assertThrows(IllegalArgumentException.class, () -> ConversorData.paraData("31/04/2026")); // abril tem 30
        assertThrows(IllegalArgumentException.class, () -> ConversorData.paraData("abc"));
    }
}
