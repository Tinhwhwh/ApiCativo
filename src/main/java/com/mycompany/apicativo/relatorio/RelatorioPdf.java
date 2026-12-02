package com.mycompany.apicativo.relatorio;

import com.mycompany.apicativo.modelo.Historico;
import com.mycompany.apicativo.relatorio.Relatorio.LinhaColmeia;
import com.mycompany.apicativo.relatorio.Relatorio.LinhaContagem;
import com.mycompany.apicativo.relatorio.Relatorio.LinhaSetor;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 * Escreve o Relatorio num PDF usando o PDFBox (aula 05, "PDF na mao"):
 * o codigo desenha cada linha da pagina, de cima pra baixo.
 *
 * O relatorio e uma lista simples: um titulo pra cada parte e uma linha
 * pra cada item. Linha comprida quebra sozinha, e quando a pagina enche
 * abre outra.
 */
public class RelatorioPdf {

    public static final String TITULO = "Relatório ApiCativo";
    public static final int QUANTIDADE_ULTIMOS_MANEJOS = 15;

    private static final float MARGEM = 50;
    private static final float TAMANHO = 10;
    private static final float ENTRELINHA = 14;
    private static final float RECUO = 12;

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private final Relatorio relatorio;
    private final PDType1Font fonte = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private final PDType1Font negrito = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private PDDocument documento;
    private PDPageContentStream pagina;
    private float y; // altura da proxima linha; no PDF o y conta DE BAIXO pra cima

    public RelatorioPdf(Relatorio relatorio) {
        this.relatorio = relatorio;
    }

    /** Monta o PDF inteiro e salva no arquivo. */
    public void salvar(Path arquivo) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            documento = doc;
            novaPagina();

            escrever(TITULO, negrito, 16, 0);
            y -= 4;
            escrever("Gerado em " + relatorio.getGeradoEm().format(DATA_HORA) + " por " + relatorio.getGeradoPor(),
                    fonte, TAMANHO, 0);

            resumo();
            status();
            atencao();
            setores();
            colmeias();
            tecnicos();
            tiposManejo();
            ultimosManejos();

            pagina.close();
            numerarPaginas();
            documento.save(arquivo.toFile());
        }
    }

    // ------------------------------------------------------------ partes

    private void resumo() throws IOException {
        titulo("Resumo");
        item("Colmeias: " + relatorio.totalColmeias() + " (" + relatorio.colmeiasAtivas() + " ativas)");
        item("Setores: " + relatorio.totalSetores());
        item("Técnicos: " + relatorio.totalTecnicos());
        item("Tipos de manejo: " + relatorio.totalTiposManejo());
        item("Manejos registrados: " + relatorio.totalManejos() + " (" + relatorio.manejosUltimosDias(30)
                + " nos últimos 30 dias)");
        Historico ultimo = relatorio.ultimoManejo();
        item("Último manejo: " + (ultimo == null ? "nenhum ainda" : descrever(ultimo)));
    }

    private void status() throws IOException {
        titulo("Colmeias por status");
        listarContagem(relatorio.colmeiasPorStatus());
        titulo("Colmeias por estilo de caixa");
        listarContagem(relatorio.colmeiasPorEstilo());
    }

    private void atencao() throws IOException {
        titulo("Colmeias que precisam de atenção (ativas com mais de "
                + Relatorio.DIAS_SEM_MANEJO_ALERTA + " dias sem manejo)");
        List<LinhaColmeia> lista = relatorio.colmeiasQuePrecisamAtencao();
        if (lista.isEmpty()) {
            item("Nenhuma, tudo em dia.");
        }
        for (LinhaColmeia c : lista) {
            if (c.getUltimoManejo() == null) {
                item(c.getCodigo() + " - " + c.getSetor() + " - nunca teve manejo");
            } else {
                item(c.getCodigo() + " - " + c.getSetor() + " - " + c.getDiasSemManejo() + " dias sem manejo (último: "
                        + data(c.getUltimoManejo()) + ", " + c.getUltimoTipo() + ")");
            }
        }
    }

    private void setores() throws IOException {
        titulo("Setores");
        List<LinhaSetor> lista = relatorio.setores();
        if (lista.isEmpty()) {
            item("Nenhum setor cadastrado.");
        }
        for (LinhaSetor s : lista) {
            String texto = s.getNome() + ": " + s.getColmeias() + " colmeias (" + s.getAtivas() + " ativas), "
                    + s.getManejos() + " manejos";
            if (s.getUltimoManejo() != null) {
                texto += ", último em " + data(s.getUltimoManejo());
            }
            item(texto);
        }
    }

    private void colmeias() throws IOException {
        titulo("Colmeias");
        List<LinhaColmeia> lista = relatorio.situacaoColmeias();
        if (lista.isEmpty()) {
            item("Nenhuma colmeia cadastrada.");
        }
        for (LinhaColmeia c : lista) {
            String texto = c.getCodigo() + " - " + c.getSetor() + " - " + c.getStatus() + " - " + c.getCaixa();
            if (c.getInstalacao() != null) {
                texto += " - instalada em " + data(c.getInstalacao());
            }
            texto += " - " + c.getManejos() + " manejo(s)";
            if (c.getUltimoManejo() != null) {
                texto += ", último em " + data(c.getUltimoManejo());
            }
            item(texto);
        }
    }

    private void tecnicos() throws IOException {
        titulo("Manejos por técnico");
        listarContagem(relatorio.manejosPorTecnico(), "Nenhum técnico cadastrado.");
    }

    private void tiposManejo() throws IOException {
        titulo("Manejos por tipo");
        listarContagem(relatorio.manejosPorTipo(), "Nenhum tipo de manejo cadastrado.");
    }

    private void ultimosManejos() throws IOException {
        titulo("Últimos " + QUANTIDADE_ULTIMOS_MANEJOS + " manejos");
        List<Historico> lista = relatorio.ultimosManejos(QUANTIDADE_ULTIMOS_MANEJOS);
        if (lista.isEmpty()) {
            item("Nenhum manejo registrado ainda.");
        }
        for (Historico h : lista) {
            String texto = descrever(h);
            if (h.getObservacoes() != null && !h.getObservacoes().isBlank()) {
                texto += " - obs: " + h.getObservacoes();
            }
            item(texto);
        }
    }

    // ------------------------------------------------------------ ajudantes de texto

    private void listarContagem(Map<String, Integer> contagem) throws IOException {
        if (contagem.isEmpty()) {
            item("Nenhuma colmeia cadastrada.");
        }
        int total = relatorio.totalColmeias();
        for (Map.Entry<String, Integer> item : contagem.entrySet()) {
            item(item.getKey() + ": " + item.getValue() + " (" + Relatorio.percentual(item.getValue(), total) + "%)");
        }
    }

    private void listarContagem(List<LinhaContagem> lista, String vazio) throws IOException {
        if (lista.isEmpty()) {
            item(vazio);
        }
        for (LinhaContagem linha : lista) {
            String texto = linha.getNome() + ": " + linha.getQuantidade();
            if (linha.getUltimo() != null) {
                texto += " (último em " + data(linha.getUltimo()) + ")";
            }
            item(texto);
        }
    }

    private static String descrever(Historico h) {
        return data(Relatorio.paraLocalDate(h.getDataRealizacao())) + " - " + h.getTipoProcedimento()
                + " na colmeia " + h.getCodigoColmeia() + " (" + h.getNomeSetor() + "), por " + h.getNomeTecnico();
    }

    private static String data(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    // ------------------------------------------------------------ desenho no PDF

    private void novaPagina() throws IOException {
        if (pagina != null) {
            pagina.close();
        }
        PDPage nova = new PDPage(PDRectangle.A4);
        documento.addPage(nova);
        pagina = new PDPageContentStream(documento, nova);
        y = PDRectangle.A4.getHeight() - MARGEM;
    }

    private void titulo(String texto) throws IOException {
        // se sobra pouco espaco, o titulo ja vai pra proxima pagina (nao fica sozinho no fim)
        if (y < MARGEM + 4 * ENTRELINHA) {
            novaPagina();
        } else {
            y -= 10;
        }
        escrever(texto, negrito, 12, 0);
    }

    /** Um item da lista, com tracinho e recuo. */
    private void item(String texto) throws IOException {
        escrever("- " + texto, fonte, TAMANHO, RECUO);
    }

    /** Escreve o texto quebrando em varias linhas se nao couber na largura da pagina. */
    private void escrever(String texto, PDType1Font qualFonte, float tamanho, float recuo) throws IOException {
        float largura = PDRectangle.A4.getWidth() - 2 * MARGEM - recuo;
        for (String linha : quebrarLinhas(limpar(texto), qualFonte, tamanho, largura)) {
            if (y < MARGEM) {
                novaPagina();
            }
            pagina.beginText();
            pagina.setFont(qualFonte, tamanho);
            pagina.newLineAtOffset(MARGEM + recuo, y);
            pagina.showText(linha);
            pagina.endText();
            y -= tamanho > TAMANHO ? tamanho + 6 : ENTRELINHA;
        }
    }

    /** Divide o texto em pedacos que cabem na largura, quebrando entre palavras. */
    static List<String> quebrarLinhas(String texto, PDType1Font qualFonte, float tamanho, float largura)
            throws IOException {
        List<String> linhas = new ArrayList<>();
        String atual = "";
        for (String palavra : texto.split(" ")) {
            String tentativa = atual.isEmpty() ? palavra : atual + " " + palavra;
            float larguraTentativa = qualFonte.getStringWidth(tentativa) / 1000 * tamanho;
            if (larguraTentativa <= largura || atual.isEmpty()) {
                atual = tentativa;
            } else {
                linhas.add(atual);
                atual = palavra;
            }
        }
        linhas.add(atual);
        return linhas;
    }

    /**
     * As fontes padrao do PDF so tem os caracteres do Windows (acentos sim,
     * emoji e quebra de linha nao). O que nao existir vira "?" em vez de dar erro.
     */
    static String limpar(String texto) {
        Charset windows = Charset.forName("windows-1252");
        String semQuebras = texto.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
        return new String(semQuebras.getBytes(windows), windows);
    }

    /** Escreve "Pagina X de Y" no rodape, depois que ja se sabe quantas paginas sao. */
    private void numerarPaginas() throws IOException {
        int total = documento.getNumberOfPages();
        for (int i = 0; i < total; i++) {
            PDPage atual = documento.getPage(i);
            try (PDPageContentStream rodape = new PDPageContentStream(documento, atual,
                    PDPageContentStream.AppendMode.APPEND, true)) {
                String texto = "Página " + (i + 1) + " de " + total;
                float largura = fonte.getStringWidth(texto) / 1000 * 8;
                rodape.beginText();
                rodape.setFont(fonte, 8);
                rodape.newLineAtOffset(PDRectangle.A4.getWidth() - MARGEM - largura, 25);
                rodape.showText(texto);
                rodape.endText();
            }
        }
    }
}
