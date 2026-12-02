package com.mycompany.apicativo;

import com.mycompany.apicativo.modelo.Historico;
import com.mycompany.apicativo.modelo.Usuario;
import com.mycompany.apicativo.relatorio.CarregaRelatorio;
import com.mycompany.apicativo.relatorio.PastaRelatorios;
import com.mycompany.apicativo.relatorio.Relatorio;
import com.mycompany.apicativo.relatorio.Relatorio.LinhaColmeia;
import com.mycompany.apicativo.relatorio.RelatorioPdf;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Tela principal: menu do lado esquerdo e, no meio, um resumo do apiario
 * (numeros, colmeias que precisam de atencao e os ultimos manejos).
 *
 * Feita na mao, sem .form (igual o DialogoConfiguracaoBanco).
 * Os numeros vem da mesma classe Relatorio que monta o PDF.
 */
public class TelaPrincipal extends JFrame {

    private final Usuario usuario;
    private final CarregaRelatorio carregaRelatorio = new CarregaRelatorio();

    // numeros do painel
    private final JLabel lblColmeias = new JLabel("-");
    private final JLabel lblSetores = new JLabel("-");
    private final JLabel lblTecnicos = new JLabel("-");
    private final JLabel lblManejos = new JLabel("-");

    private final DefaultTableModel modeloAtencao = new ModeloTabelaSomenteLeitura();
    private final DefaultTableModel modeloUltimos = new ModeloTabelaSomenteLeitura();

    /** Abre sem usuario (ex: rodando a tela direto pelo NetBeans). */
    public TelaPrincipal() {
        this(null);
    }

    public TelaPrincipal(Usuario usuario) {
        this.usuario = usuario;
        setTitle("ApiCativo");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(montarMenuLateral(), BorderLayout.WEST);
        raiz.add(montarPainel(), BorderLayout.CENTER);
        setContentPane(raiz);

        setSize(1060, 660);
        setLocationRelativeTo(null);
        atualizarPainel();
    }

    // ------------------------------------------------------------ montagem da tela

    private JPanel montarMenuLateral() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Estilo.FUNDO_LATERAL);
        menu.setBorder(BorderFactory.createEmptyBorder(18, 12, 14, 12));
        menu.setPreferredSize(new Dimension(220, 0));

        JLabel nome = new JLabel("ApiCativo");
        nome.setFont(nome.getFont().deriveFont(Font.BOLD, 20f));
        nome.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        nome.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(nome);
        menu.add(Box.createVerticalStrut(20));

        menu.add(secao("Cadastros"));
        menu.add(itemMenu("Colmeias", e -> new TelaColmeia().setVisible(true)));
        menu.add(itemMenu("Localizações / Setores", e -> new TelaLocalizacao().setVisible(true)));
        menu.add(itemMenu("Técnicos", e -> new TelaTecnico().setVisible(true)));
        menu.add(itemMenu("Manejos / Procedimentos", e -> new TelaManejo().setVisible(true)));
        menu.add(Box.createVerticalStrut(12));

        menu.add(secao("Operação"));
        menu.add(itemMenu("Histórico de manejos", e -> new TelaHistorico().setVisible(true)));
        menu.add(Box.createVerticalStrut(12));

        menu.add(secao("Relatórios"));
        menu.add(itemMenu("Gerar relatório (PDF)", e -> gerarRelatorio()));
        menu.add(itemMenu("Abrir pasta de relatórios", e -> abrirPastaRelatorios()));

        menu.add(Box.createVerticalGlue());

        JLabel lblUsuario = new JLabel("Usuário: " + (usuario == null ? "-" : usuario.getNome()));
        lblUsuario.setForeground(Estilo.TEXTO_SECUNDARIO);
        lblUsuario.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 0));
        lblUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(lblUsuario);
        menu.add(itemMenu("Sair", e -> sair()));
        return menu;
    }

    private JPanel montarPainel() {
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));

        // topo: titulo e botoes
        JPanel topo = new JPanel(new BorderLayout());
        JLabel titulo = new JLabel("Painel");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        topo.add(titulo, BorderLayout.WEST);

        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> atualizarPainel());
        JButton btnRelatorio = new JButton("Gerar relatório (PDF)");
        btnRelatorio.addActionListener(e -> gerarRelatorio());
        JPanel botoes = new JPanel();
        botoes.add(btnAtualizar);
        botoes.add(btnRelatorio);
        topo.add(botoes, BorderLayout.EAST);

        // meio: os quatro numeros
        JPanel numeros = new JPanel(new GridLayout(1, 4, 12, 0));
        numeros.add(caixaComNumero("Colmeias", lblColmeias));
        numeros.add(caixaComNumero("Setores", lblSetores));
        numeros.add(caixaComNumero("Técnicos", lblTecnicos));
        numeros.add(caixaComNumero("Manejos (30 dias)", lblManejos));

        // baixo: as duas listas
        modeloAtencao.addColumn("Colmeia");
        modeloAtencao.addColumn("Setor");
        modeloAtencao.addColumn("Sem manejo há");
        modeloUltimos.addColumn("Data");
        modeloUltimos.addColumn("Colmeia");
        modeloUltimos.addColumn("Manejo");
        modeloUltimos.addColumn("Técnico");

        JPanel listas = new JPanel(new GridLayout(1, 2, 12, 0));
        listas.add(listaComTitulo("Precisam de atenção (mais de "
                + Relatorio.DIAS_SEM_MANEJO_ALERTA + " dias sem manejo)", modeloAtencao));
        listas.add(listaComTitulo("Últimos manejos", modeloUltimos));

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.add(numeros, BorderLayout.NORTH);
        centro.add(listas, BorderLayout.CENTER);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);
        return painel;
    }

    /** Caixinha cinza com o nome em cima e o numero grande embaixo. */
    private JPanel caixaComNumero(String nome, JLabel lblNumero) {
        JLabel lblNome = new JLabel(nome);
        lblNome.setForeground(Estilo.TEXTO_SECUNDARIO);
        lblNumero.setFont(lblNumero.getFont().deriveFont(Font.BOLD, 26f));

        JPanel caixa = new JPanel(new BorderLayout(0, 2));
        caixa.setBackground(Estilo.FUNDO_CARTAO);
        caixa.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 12));
        caixa.add(lblNome, BorderLayout.NORTH);
        caixa.add(lblNumero, BorderLayout.CENTER);
        return caixa;
    }

    private JPanel listaComTitulo(String titulo, DefaultTableModel modelo) {
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));

        JTable tabela = new JTable(modelo);
        Estilo.tabela(tabela);

        JPanel bloco = new JPanel(new BorderLayout());
        bloco.add(lblTitulo, BorderLayout.NORTH);
        bloco.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return bloco;
    }

    private JLabel secao(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(Estilo.TEXTO_SECUNDARIO);
        label.setBorder(BorderFactory.createEmptyBorder(0, 6, 4, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton itemMenu(String texto, java.awt.event.ActionListener acao) {
        JButton botao = new JButton(texto);
        botao.putClientProperty("JButton.buttonType", "borderless"); // botao "chapado" do FlatLaf
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setFocusable(false);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.addActionListener(acao);
        return botao;
    }

    // ------------------------------------------------------------ painel

    /** Busca os dados no banco e preenche os numeros e as duas listas. */
    public void atualizarPainel() {
        Relatorio relatorio;
        try {
            relatorio = carregaRelatorio.carregar(nomeUsuario());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar o painel: " + Erros.paraTela(e));
            return;
        }

        lblColmeias.setText(relatorio.totalColmeias() + "  (" + relatorio.colmeiasAtivas() + " ativas)");
        lblSetores.setText(String.valueOf(relatorio.totalSetores()));
        lblTecnicos.setText(String.valueOf(relatorio.totalTecnicos()));
        lblManejos.setText(String.valueOf(relatorio.manejosUltimosDias(30)));

        modeloAtencao.setRowCount(0);
        for (LinhaColmeia c : relatorio.colmeiasQuePrecisamAtencao()) {
            String dias = c.getUltimoManejo() == null ? "nunca teve manejo" : c.getDiasSemManejo() + " dias";
            modeloAtencao.addRow(new Object[]{c.getCodigo(), c.getSetor(), dias});
        }

        modeloUltimos.setRowCount(0);
        for (Historico h : relatorio.ultimosManejos(10)) {
            modeloUltimos.addRow(new Object[]{ConversorData.paraTela(h.getDataRealizacao()), h.getCodigoColmeia(),
                h.getTipoProcedimento(), h.getNomeTecnico()});
        }
    }

    // ------------------------------------------------------------ relatorio

    /** Busca os dados, monta o PDF e salva na pasta "relatorios". */
    public void gerarRelatorio() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Path arquivo;
        try {
            Relatorio relatorio = carregaRelatorio.carregar(nomeUsuario());
            arquivo = PastaRelatorios.pasta().resolve(PastaRelatorios.nomeArquivo(relatorio.getGeradoEm()));
            new RelatorioPdf(relatorio).salvar(arquivo);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar o relatório: " + Erros.paraTela(e));
            return;
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }

        String[] opcoes = {"Abrir PDF", "Abrir pasta", "Fechar"};
        int escolha = JOptionPane.showOptionDialog(this, "Relatório salvo em:\n" + arquivo,
                "Relatório", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolha == 0) {
            abrir(arquivo.toFile());
        } else if (escolha == 1) {
            abrir(arquivo.getParent().toFile());
        }
    }

    private void abrirPastaRelatorios() {
        try {
            abrir(PastaRelatorios.pasta().toFile());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não consegui abrir a pasta: " + Erros.paraTela(e));
        }
    }

    /** Abre o arquivo ou pasta no programa padrao do Windows (leitor de PDF, Explorer). */
    private void abrir(File arquivo) {
        try {
            Desktop.getDesktop().open(arquivo);
        } catch (Exception e) {
            Erros.paraTela(e); // so grava no log
            JOptionPane.showMessageDialog(this, "Não consegui abrir automaticamente.\nO arquivo está em:\n"
                    + arquivo.getAbsolutePath());
        }
    }

    // ------------------------------------------------------------ outros

    private void sair() {
        int confirmacao = JOptionPane.showConfirmDialog(this, "Deseja sair e voltar para o login?", "Sair",
                JOptionPane.YES_NO_OPTION);
        if (confirmacao == JOptionPane.YES_OPTION) {
            dispose();
            new TelaLogin().setVisible(true);
        }
    }

    private String nomeUsuario() {
        return usuario == null ? null : usuario.getNome();
    }

    public static void main(String[] args) {
        Estilo.configurarTema();
        java.awt.EventQueue.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
