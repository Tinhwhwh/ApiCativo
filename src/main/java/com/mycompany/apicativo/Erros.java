package com.mycompany.apicativo;

import java.io.IOException;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Trata os erros que aparecem nas telas (Atividade 4: "nao expor erros").
 *
 * A mensagem completa do banco (nome de tabela, coluna, SQL...) ajuda quem
 * quer atacar o sistema, entao ela vai so pro arquivo de log. Na tela aparece
 * uma mensagem simples, que o usuario entende.
 *
 * O log fica em apicativo.log, na pasta do usuario (C:\Users\seu-usuario).
 */
public final class Erros {

    private static final Logger LOG = Logger.getLogger("ApiCativo");

    static {
        try {
            FileHandler arquivo = new FileHandler(
                    Paths.get(System.getProperty("user.home"), "apicativo.log").toString(), true);
            arquivo.setFormatter(new SimpleFormatter());
            LOG.addHandler(arquivo);
        } catch (IOException | SecurityException e) {
            // sem arquivo de log, o erro continua saindo no console
        }
    }

    private Erros() {
    }

    /** Grava o erro completo no log e devolve uma mensagem curta pra mostrar na tela. */
    public static String paraTela(Exception erro) {
        LOG.log(Level.WARNING, "Erro mostrado na tela", erro);
        if (erro instanceof SQLException) {
            return Conexao.mensagemAmigavel((SQLException) erro);
        }
        return "Erro inesperado. Os detalhes foram gravados no apicativo.log.";
    }
}
