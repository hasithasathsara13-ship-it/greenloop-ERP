package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * ReportView - Styled view panel for generating Monthly Sales & Inventory Reports.
 * Shows low-stock alerts and revenue summaries.
 */
public class ReportView extends JPanel {

    private JTextField txtMonth;
    private JButton btnGenerateReport;
    private JButton btnLowStockAlert;

    private JTable reportTable;
    private JLabel lblSummary;
    private JTextArea txtReportOutput;

    public ReportView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel topPanel = buildTopPanel();
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = buildCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buildTopPanel() {
        JPanel panel = UIStyles.createFormPanel("Report Options");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Month
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Month (YYYY-MM):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtMonth = UIStyles.createStyledTextField(10);
        panel.add(txtMonth, gbc);

        // Row 0: Buttons
        gbc.gridx = 2; gbc.weightx = 0;
        btnGenerateReport = UIStyles.createAccentButton("Sales Report");
        btnGenerateReport.setPreferredSize(new Dimension(140, 35));
        panel.add(btnGenerateReport, gbc);

        gbc.gridx = 3;
        btnLowStockAlert = UIStyles.createDangerButton("Low Stock");
        btnLowStockAlert.setPreferredSize(new Dimension(130, 35));
        panel.add(btnLowStockAlert, gbc);

        // Row 1: Summary label
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 4;
        lblSummary = new JLabel("Generate a report to view summary.");
        lblSummary.setFont(UIStyles.FONT_TITLE);
        lblSummary.setForeground(UIStyles.PRIMARY_DARK);
        panel.add(lblSummary, gbc);

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        // Table for report data
        JPanel tablePanel = UIStyles.createTablePanel("Report Data");
        reportTable = new JTable();
        UIStyles.styleTable(reportTable);
        JScrollPane tableScroll = new JScrollPane(reportTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(UIStyles.BG_WHITE);
        tablePanel.add(tableScroll, BorderLayout.CENTER);
        panel.add(tablePanel, BorderLayout.CENTER);

        // Text area for formatted report output (dark terminal style)
        txtReportOutput = UIStyles.createStyledTextArea(8, 40);
        JScrollPane textScroll = new JScrollPane(txtReportOutput);
        textScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(),
                        " Report Summary ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        UIStyles.FONT_SUBTITLE,
                        UIStyles.PRIMARY_DARK
                ),
                new EmptyBorder(5, 5, 5, 5)
        ));
        panel.add(textScroll, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== Getters ====================

    public JTextField getTxtMonth() { return txtMonth; }
    public JButton getBtnGenerateReport() { return btnGenerateReport; }
    public JButton getBtnLowStockAlert() { return btnLowStockAlert; }
    public JTable getReportTable() { return reportTable; }
    public JLabel getLblSummary() { return lblSummary; }
    public JTextArea getTxtReportOutput() { return txtReportOutput; }

    public void setTableModel(DefaultTableModel model) {
        reportTable.setModel(model);
        UIStyles.styleTable(reportTable);
    }
}
