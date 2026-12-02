package com.mycompany.apicativo.relatorio;

import com.mycompany.apicativo.dao.ColmeiaDAO;
import com.mycompany.apicativo.dao.ColmeiaDAOjdbc;
import com.mycompany.apicativo.dao.HistoricoDAO;
import com.mycompany.apicativo.dao.HistoricoDAOjdbc;
import com.mycompany.apicativo.dao.LocalizacaoDAO;
import com.mycompany.apicativo.dao.LocalizacaoDAOjdbc;
import com.mycompany.apicativo.dao.ManejoDAO;
import com.mycompany.apicativo.dao.ManejoDAOjdbc;
import com.mycompany.apicativo.dao.TecnicoDAO;
import com.mycompany.apicativo.dao.TecnicoDAOjdbc;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Busca no banco tudo que o relatorio precisa, usando os DAOs que ja existem.
 * Separado do Relatorio pra que as contas possam ser testadas sem banco.
 */
public class CarregaRelatorio {

    private final ColmeiaDAO colmeiaDAO;
    private final HistoricoDAO historicoDAO;
    private final TecnicoDAO tecnicoDAO;
    private final LocalizacaoDAO localizacaoDAO;
    private final ManejoDAO manejoDAO;

    public CarregaRelatorio() {
        this(new ColmeiaDAOjdbc(), new HistoricoDAOjdbc(), new TecnicoDAOjdbc(),
                new LocalizacaoDAOjdbc(), new ManejoDAOjdbc());
    }

    public CarregaRelatorio(ColmeiaDAO colmeiaDAO, HistoricoDAO historicoDAO, TecnicoDAO tecnicoDAO,
            LocalizacaoDAO localizacaoDAO, ManejoDAO manejoDAO) {
        this.colmeiaDAO = colmeiaDAO;
        this.historicoDAO = historicoDAO;
        this.tecnicoDAO = tecnicoDAO;
        this.localizacaoDAO = localizacaoDAO;
        this.manejoDAO = manejoDAO;
    }

    public Relatorio carregar(String geradoPor) throws SQLException {
        return new Relatorio(colmeiaDAO.listarTodos(), historicoDAO.listarTodos(), tecnicoDAO.listarTodos(),
                localizacaoDAO.listarTodos(), manejoDAO.listarTodos(), LocalDateTime.now(), geradoPor);
    }
}
