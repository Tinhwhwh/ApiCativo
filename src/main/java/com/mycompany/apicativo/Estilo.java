package com.mycompany.apicativo;

import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.UIManager;

/**
 * Ajustes de visual num lugar so: tema escuro do FlatLaf e tabelas um pouco
 * mais espacadas.
 *
 * As telas feitas no editor do NetBeans (.form) nao foram mexidas: cada uma
 * so chama Estilo.aplicar(this) no construtor, depois do initComponents().
 */
public final class Estilo {

    public static final Color TEXTO_SECUNDARIO = new Color(0xA0, 0xA4, 0xA8);
    public static final Color FUNDO_LATERAL = new Color(0x2B, 0x2D, 0x30);
    public static final Color FUNDO_CARTAO = new Color(0x45, 0x48, 0x4B);

    private Estilo() {
    }

    /** Liga o FlatLaf escuro. Chamar antes de abrir qualquer tela. */
    public static void configurarTema() {
        FlatDarkLaf.setup();
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("Table.rowHeight", 24);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
    }

    /** Ajusta as tabelas de uma tela feita no NetBeans. */
    public static void aplicar(JFrame tela) {
        ajustarTabelas(tela.getContentPane());
    }

    private static void ajustarTabelas(Container container) {
        for (Component componente : container.getComponents()) {
            if (componente instanceof JTable) {
                tabela((JTable) componente);
            }
            if (componente instanceof Container) {
                ajustarTabelas((Container) componente);
            }
        }
    }

    public static void tabela(JTable tabela) {
        tabela.setRowHeight(24);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getTableHeader().setFont(tabela.getTableHeader().getFont().deriveFont(Font.BOLD));
    }
}
