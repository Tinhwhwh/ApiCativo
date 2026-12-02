package com.mycompany.apicativo.relatorio;

import com.mycompany.apicativo.modelo.Colmeia;
import com.mycompany.apicativo.modelo.Historico;
import com.mycompany.apicativo.modelo.Localizacao;
import com.mycompany.apicativo.modelo.Manejo;
import com.mycompany.apicativo.modelo.Tecnico;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Todas as contas do relatorio, feitas em Java em cima das listas que vieram
 * do banco. Nao tem SQL nem tela aqui dentro, entao da pra testar com JUnit
 * montando as listas na mao (ver RelatorioTest).
 *
 * Quem busca os dados no banco e o CarregaRelatorio; quem escreve o PDF e o
 * RelatorioPdf; a TelaPrincipal usa esta classe pros numeros do painel.
 */
public class Relatorio {

    /** Colmeia ativa ha mais dias que isso sem manejo entra na lista de atencao. */
    public static final int DIAS_SEM_MANEJO_ALERTA = 30;

    /** Uma linha da lista de setores. */
    public static class LinhaSetor {
        private final String nome;
        private final int colmeias;
        private final int ativas;
        private final int manejos;
        private final LocalDate ultimoManejo;

        public LinhaSetor(String nome, int colmeias, int ativas, int manejos, LocalDate ultimoManejo) {
            this.nome = nome;
            this.colmeias = colmeias;
            this.ativas = ativas;
            this.manejos = manejos;
            this.ultimoManejo = ultimoManejo;
        }

        public String getNome() {
            return nome;
        }

        public int getColmeias() {
            return colmeias;
        }

        public int getAtivas() {
            return ativas;
        }

        public int getManejos() {
            return manejos;
        }

        /** @return a data do ultimo manejo, ou null se o setor nunca teve */
        public LocalDate getUltimoManejo() {
            return ultimoManejo;
        }
    }

    /** Uma linha da lista de colmeias, com o ultimo manejo de cada uma. */
    public static class LinhaColmeia {
        private final String codigo;
        private final String setor;
        private final String status;
        private final String caixa;
        private final LocalDate instalacao;
        private final int manejos;
        private final LocalDate ultimoManejo;
        private final String ultimoTipo;
        private final Long diasSemManejo;
        private final boolean precisaAtencao;

        public LinhaColmeia(String codigo, String setor, String status, String caixa, LocalDate instalacao,
                int manejos, LocalDate ultimoManejo, String ultimoTipo, Long diasSemManejo, boolean precisaAtencao) {
            this.codigo = codigo;
            this.setor = setor;
            this.status = status;
            this.caixa = caixa;
            this.instalacao = instalacao;
            this.manejos = manejos;
            this.ultimoManejo = ultimoManejo;
            this.ultimoTipo = ultimoTipo;
            this.diasSemManejo = diasSemManejo;
            this.precisaAtencao = precisaAtencao;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getSetor() {
            return setor;
        }

        public String getStatus() {
            return status;
        }

        public String getCaixa() {
            return caixa;
        }

        public LocalDate getInstalacao() {
            return instalacao;
        }

        public int getManejos() {
            return manejos;
        }

        /** @return a data do ultimo manejo, ou null se nunca teve */
        public LocalDate getUltimoManejo() {
            return ultimoManejo;
        }

        public String getUltimoTipo() {
            return ultimoTipo;
        }

        /** @return dias desde o ultimo manejo (ou desde a instalacao), ou null se nao tem data nenhuma */
        public Long getDiasSemManejo() {
            return diasSemManejo;
        }

        public boolean isPrecisaAtencao() {
            return precisaAtencao;
        }
    }

    /** Nome + quantidade + data do ultimo, usado pra tecnicos e tipos de manejo. */
    public static class LinhaContagem {
        private final String nome;
        private final int quantidade;
        private final LocalDate ultimo;

        public LinhaContagem(String nome, int quantidade, LocalDate ultimo) {
            this.nome = nome;
            this.quantidade = quantidade;
            this.ultimo = ultimo;
        }

        public String getNome() {
            return nome;
        }

        public int getQuantidade() {
            return quantidade;
        }

        public LocalDate getUltimo() {
            return ultimo;
        }
    }

    private final List<Colmeia> colmeias;
    private final List<Historico> historicos;
    private final List<Tecnico> tecnicos;
    private final List<Localizacao> localizacoes;
    private final List<Manejo> manejos;
    private final LocalDateTime geradoEm;
    private final String geradoPor;

    /**
     * @param historicos do mais recente pro mais antigo (e assim que o HistoricoDAO devolve)
     */
    public Relatorio(List<Colmeia> colmeias, List<Historico> historicos, List<Tecnico> tecnicos,
            List<Localizacao> localizacoes, List<Manejo> manejos, LocalDateTime geradoEm, String geradoPor) {
        this.colmeias = colmeias;
        this.historicos = historicos;
        this.tecnicos = tecnicos;
        this.localizacoes = localizacoes;
        this.manejos = manejos;
        this.geradoEm = geradoEm;
        this.geradoPor = geradoPor == null ? "-" : geradoPor;
    }

    // ------------------------------------------------------------ resumo

    public LocalDateTime getGeradoEm() {
        return geradoEm;
    }

    public String getGeradoPor() {
        return geradoPor;
    }

    public int totalColmeias() {
        return colmeias.size();
    }

    public int colmeiasAtivas() {
        int ativas = 0;
        for (Colmeia colmeia : colmeias) {
            if (isAtiva(colmeia)) {
                ativas++;
            }
        }
        return ativas;
    }

    public int totalSetores() {
        return localizacoes.size();
    }

    public int totalTecnicos() {
        return tecnicos.size();
    }

    public int totalTiposManejo() {
        return manejos.size();
    }

    public int totalManejos() {
        return historicos.size();
    }

    /** Manejos feitos nos ultimos "dias" dias, contando hoje. */
    public int manejosUltimosDias(int dias) {
        LocalDate hoje = geradoEm.toLocalDate();
        LocalDate inicio = hoje.minusDays(dias - 1);
        int total = 0;
        for (Historico historico : historicos) {
            LocalDate data = paraLocalDate(historico.getDataRealizacao());
            if (data != null && !data.isBefore(inicio) && !data.isAfter(hoje)) {
                total++;
            }
        }
        return total;
    }

    /** @return o manejo mais recente, ou null se nao tem nenhum */
    public Historico ultimoManejo() {
        if (historicos.isEmpty()) {
            return null;
        }
        return historicos.get(0);
    }

    /** Percentual inteiro (arredondado) de parte sobre total. Total 0 da 0. */
    public static int percentual(int parte, int total) {
        if (total == 0) {
            return 0;
        }
        return Math.round(parte * 100f / total);
    }

    // ------------------------------------------------------------ colmeias

    /** status -> quantidade, do maior pro menor. */
    public Map<String, Integer> colmeiasPorStatus() {
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (Colmeia colmeia : colmeias) {
            String status = textoOuTraco(colmeia.getStatus());
            contagem.put(status, contagem.getOrDefault(status, 0) + 1);
        }
        return ordenarPorQuantidade(contagem);
    }

    /** estilo da caixa -> quantidade, do maior pro menor. */
    public Map<String, Integer> colmeiasPorEstilo() {
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (Colmeia colmeia : colmeias) {
            String estilo = textoOuTraco(colmeia.getEstiloCaixa());
            contagem.put(estilo, contagem.getOrDefault(estilo, 0) + 1);
        }
        return ordenarPorQuantidade(contagem);
    }

    /** Todos os setores cadastrados, inclusive os que ainda nao tem colmeia. */
    public List<LinhaSetor> setores() {
        List<LinhaSetor> linhas = new ArrayList<>();
        for (Localizacao localizacao : localizacoes) {
            int total = 0;
            int ativas = 0;
            for (Colmeia colmeia : colmeias) {
                if (colmeia.getIdLocalizacao() == localizacao.getId()) {
                    total++;
                    if (isAtiva(colmeia)) {
                        ativas++;
                    }
                }
            }
            int manejosDoSetor = 0;
            LocalDate ultimo = null;
            for (Historico historico : historicos) {
                if (localizacao.getNomeSetor() != null && localizacao.getNomeSetor().equals(historico.getNomeSetor())) {
                    manejosDoSetor++;
                    if (ultimo == null) {
                        ultimo = paraLocalDate(historico.getDataRealizacao()); // o primeiro e o mais recente
                    }
                }
            }
            linhas.add(new LinhaSetor(textoOuTraco(localizacao.getNomeSetor()), total, ativas, manejosDoSetor, ultimo));
        }
        // setor com mais colmeias primeiro
        linhas.sort((a, b) -> b.getColmeias() - a.getColmeias());
        return linhas;
    }

    /** Uma linha por colmeia, com o ultimo manejo de cada uma, ordenadas por setor e codigo. */
    public List<LinhaColmeia> situacaoColmeias() {
        LocalDate hoje = geradoEm.toLocalDate();
        List<LinhaColmeia> linhas = new ArrayList<>();
        for (Colmeia colmeia : colmeias) {
            Historico ultimo = null;
            int quantidade = 0;
            for (Historico historico : historicos) {
                if (historico.getIdColmeia() == colmeia.getId()) {
                    quantidade++;
                    if (ultimo == null) {
                        ultimo = historico; // o primeiro e o mais recente
                    }
                }
            }
            LocalDate dataUltimo = ultimo == null ? null : paraLocalDate(ultimo.getDataRealizacao());
            LocalDate instalacao = paraLocalDate(colmeia.getDataInstalacao());

            // sem manejo nenhum, conta desde a instalacao (se tiver data)
            LocalDate referencia = dataUltimo != null ? dataUltimo : instalacao;
            Long dias = null;
            if (referencia != null) {
                dias = ChronoUnit.DAYS.between(referencia, hoje);
            }
            boolean atencao = isAtiva(colmeia) && (dataUltimo == null || dias > DIAS_SEM_MANEJO_ALERTA);

            String tipo = ultimo == null ? "-" : textoOuTraco(ultimo.getTipoProcedimento());
            linhas.add(new LinhaColmeia(textoOuTraco(colmeia.getCodigo()), textoOuTraco(colmeia.getNomeSetor()),
                    textoOuTraco(colmeia.getStatus()), montarCaixa(colmeia), instalacao, quantidade, dataUltimo,
                    tipo, dias, atencao));
        }
        linhas.sort((a, b) -> {
            int porSetor = a.getSetor().compareTo(b.getSetor());
            return porSetor != 0 ? porSetor : a.getCodigo().compareTo(b.getCodigo());
        });
        return linhas;
    }

    /** Colmeias ativas que nunca tiveram manejo ou estao ha mais de 30 dias sem. */
    public List<LinhaColmeia> colmeiasQuePrecisamAtencao() {
        List<LinhaColmeia> atencao = new ArrayList<>();
        for (LinhaColmeia linha : situacaoColmeias()) {
            if (linha.isPrecisaAtencao()) {
                atencao.add(linha);
            }
        }
        // quem esta ha mais tempo sem manejo aparece primeiro (sem data nenhuma fica no topo)
        atencao.sort((a, b) -> Long.compare(diasParaOrdenar(b), diasParaOrdenar(a)));
        return atencao;
    }

    // ------------------------------------------------------------ manejos

    /** Todos os tecnicos cadastrados, com quantos manejos cada um fez. */
    public List<LinhaContagem> manejosPorTecnico() {
        List<LinhaContagem> linhas = new ArrayList<>();
        for (Tecnico tecnico : tecnicos) {
            int quantidade = 0;
            LocalDate ultimo = null;
            for (Historico historico : historicos) {
                if (historico.getIdTecnico() == tecnico.getId()) {
                    quantidade++;
                    if (ultimo == null) {
                        ultimo = paraLocalDate(historico.getDataRealizacao());
                    }
                }
            }
            linhas.add(new LinhaContagem(textoOuTraco(tecnico.getNome()), quantidade, ultimo));
        }
        linhas.sort((a, b) -> b.getQuantidade() - a.getQuantidade());
        return linhas;
    }

    /** Todos os tipos de manejo cadastrados, com quantas vezes cada um foi feito. */
    public List<LinhaContagem> manejosPorTipo() {
        List<LinhaContagem> linhas = new ArrayList<>();
        for (Manejo manejo : manejos) {
            int quantidade = 0;
            LocalDate ultimo = null;
            for (Historico historico : historicos) {
                if (historico.getIdManejo() == manejo.getId()) {
                    quantidade++;
                    if (ultimo == null) {
                        ultimo = paraLocalDate(historico.getDataRealizacao());
                    }
                }
            }
            linhas.add(new LinhaContagem(textoOuTraco(manejo.getTipoProcedimento()), quantidade, ultimo));
        }
        linhas.sort((a, b) -> b.getQuantidade() - a.getQuantidade());
        return linhas;
    }

    /** Os ultimos manejos registrados, do mais recente pro mais antigo. */
    public List<Historico> ultimosManejos(int limite) {
        List<Historico> ultimos = new ArrayList<>();
        for (int i = 0; i < historicos.size() && i < limite; i++) {
            ultimos.add(historicos.get(i));
        }
        return ultimos;
    }

    // ------------------------------------------------------------ ajudantes

    private static boolean isAtiva(Colmeia colmeia) {
        return "Ativa".equalsIgnoreCase(colmeia.getStatus());
    }

    private static long diasParaOrdenar(LinhaColmeia linha) {
        return linha.getDiasSemManejo() == null ? Long.MAX_VALUE : linha.getDiasSemManejo();
    }

    private static String montarCaixa(Colmeia colmeia) {
        String estilo = colmeia.getEstiloCaixa() == null ? "" : colmeia.getEstiloCaixa();
        String tamanho = colmeia.getTamanhoCaixa() == null ? "" : colmeia.getTamanhoCaixa();
        if (estilo.isEmpty() && tamanho.isEmpty()) {
            return "-";
        }
        if (estilo.isEmpty() || tamanho.isEmpty()) {
            return estilo + tamanho;
        }
        return estilo + " / " + tamanho;
    }

    private static String textoOuTraco(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    /** Devolve um mapa novo com as mesmas chaves, do maior valor pro menor. */
    private static Map<String, Integer> ordenarPorQuantidade(Map<String, Integer> contagem) {
        List<String> chaves = new ArrayList<>(contagem.keySet());
        chaves.sort((a, b) -> contagem.get(b) - contagem.get(a));
        Map<String, Integer> ordenado = new LinkedHashMap<>();
        for (String chave : chaves) {
            ordenado.put(chave, contagem.get(chave));
        }
        return ordenado;
    }

    /**
     * O banco devolve java.sql.Date, e o toInstant() dela da erro.
     * Pelos milissegundos funciona pra qualquer Date.
     */
    static LocalDate paraLocalDate(Date data) {
        if (data == null) {
            return null;
        }
        return Instant.ofEpochMilli(data.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
