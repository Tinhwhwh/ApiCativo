package com.mycompany.apicativo.relatorio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Onde os PDFs ficam salvos: numa pasta "relatorios" na pasta de onde o
 * sistema foi aberto (caminho relativo, como pede a aula 05).
 *
 * - Abrindo o .jar com dois cliques: do lado do apicativo.jar
 * - Rodando pelo NetBeans: na pasta do projeto
 * - Se nao der pra criar ali: na pasta do usuario, em ApiCativo\relatorios
 */
public class PastaRelatorios {

    private PastaRelatorios() {
    }

    /** Cria (se precisar) e devolve a pasta dos relatorios. */
    public static Path pasta() throws IOException {
        Path pasta = Paths.get("relatorios");
        try {
            Files.createDirectories(pasta);
        } catch (IOException e) {
            // pasta sem permissao (ex: Arquivos de Programas): usa a pasta do usuario
            pasta = Paths.get(System.getProperty("user.home"), "ApiCativo", "relatorios");
            Files.createDirectories(pasta);
        }
        return pasta.toAbsolutePath();
    }

    /** Nome com data e hora, pra um relatorio nunca apagar o outro. */
    public static String nomeArquivo(LocalDateTime quando) {
        return "relatorio_" + quando.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".pdf";
    }
}
