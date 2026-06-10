package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * LogisticsView - A styled view panel for assigning Delivery Agents to Orders
 * and tracking delivery status.
 */
public class LogisticsView extends JPanel {

    private JComboBox<String> cmbOrder;
    private JComboBox<String> cmbDeliveryAgent;
    private JComboBox<String> cmbStatus;

    private JButton btnAssign;
    private JButton btnUpdateStatus;
    private JButton btnRefresh;

    private JTable logisticsTable;

    public LogisticsView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel formPanel = buildFormPanel();
        add(formPanel, BorderLayout.NORTH);

        JPanel tablePanel = buildTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UIStyles.createFormPanel("Assign Delivery & Track Status");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Order
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Select Order:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbOrder = UIStyles.createStyledComboBox();
        panel.add(cmbOrder, gbc);

        // Row 1: Delivery Agent
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Delivery Agent:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbDeliveryAgent = UIStyles.createStyledComboBox();
        panel.add(cmbDeliveryAgent, gbc);

        // Row 2: Status
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Update Status:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbStatus = new JComboBox<>(new String[]{"Pending", "Dispatched", "In Transit", "Delivered"});
        cmbStatus.setFont(UIStyles.FONT_BODY);
        cmbStatus.setBackground(UIStyles.BG_WHITE);
        panel.add(cmbStatus, gbc);

        // Row 3: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        btnAssign = UIStyles.createPrimaryButton("Assign Agent");
        btnUpdateStatus = UIStyles.createAccentButton("Update Status");
        btnRefresh = UIStyles.createNeutralButton("Refresh");

        buttonPanel.add(btnAssign);
        buttonPanel.add(btnUpdateStatus);
        buttonPanel.add(btnRefresh);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 10, 8, 10);
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UIStyles.createTablePanel("Order Delivery Status");

        logisticsTable = new JTable();
        UIStyles.styleTable(logisticsTable);

        JScrollPane scrollPane = new JScrollPane(logisticsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIStyles.BG_WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== Getters ====================

    public JComboBox<String> getCmbOrder() { return cmbOrder; }
    public JComboBox<String> getCmbDeliveryAgent() { return cmbDeliveryAgent; }
    public JComboBox<String> getCmbStatus() { return cmbStatus; }

    public JButton getBtnAssign() { return btnAssign; }
    public JButton getBtnUpdateStatus() { return btnUpdateStatus; }
    public JButton getBtnRefresh() { return btnRefresh; }

    public JTable getLogisticsTable() { return logisticsTable; }

    public void setTableModel(DefaultTableModel model) {
        logisticsTable.setModel(model);
        UIStyles.styleTable(logisticsTable);
    }
}
