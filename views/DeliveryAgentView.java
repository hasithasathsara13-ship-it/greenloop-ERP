package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * DeliveryAgentView - A styled view panel for the Delivery Agent Management module.
 * Contains no ActionListeners or business logic.
 */
public class DeliveryAgentView extends JPanel {

    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JTextField txtVehicleType;
    private JTextField txtVehicleNumber;

    private JButton btnSave;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    private JTable agentTable;

    public DeliveryAgentView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel formPanel = buildFormPanel();
        add(formPanel, BorderLayout.NORTH);

        JPanel tablePanel = buildTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UIStyles.createFormPanel("Delivery Agent Details");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Agent Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtName = UIStyles.createStyledTextField(20);
        panel.add(txtName, gbc);

        // Row 1: Phone
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPhone = UIStyles.createStyledTextField(20);
        panel.add(txtPhone, gbc);

        // Row 2: Email
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtEmail = UIStyles.createStyledTextField(20);
        panel.add(txtEmail, gbc);

        // Row 3: Vehicle Type
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Vehicle Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtVehicleType = UIStyles.createStyledTextField(20);
        panel.add(txtVehicleType, gbc);

        // Row 4: Vehicle Number
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Vehicle Number:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtVehicleNumber = UIStyles.createStyledTextField(20);
        panel.add(txtVehicleNumber, gbc);

        // Row 5: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        btnSave = UIStyles.createPrimaryButton("Save");
        btnUpdate = UIStyles.createAccentButton("Update");
        btnDelete = UIStyles.createDangerButton("Delete");
        btnClear = UIStyles.createNeutralButton("Clear");

        buttonPanel.add(btnSave);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 10, 8, 10);
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UIStyles.createTablePanel("Delivery Agent List");

        agentTable = new JTable();
        UIStyles.styleTable(agentTable);

        JScrollPane scrollPane = new JScrollPane(agentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIStyles.BG_WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== Getters ====================

    public JTextField getTxtName() { return txtName; }
    public JTextField getTxtPhone() { return txtPhone; }
    public JTextField getTxtEmail() { return txtEmail; }
    public JTextField getTxtVehicleType() { return txtVehicleType; }
    public JTextField getTxtVehicleNumber() { return txtVehicleNumber; }

    public JButton getBtnSave() { return btnSave; }
    public JButton getBtnUpdate() { return btnUpdate; }
    public JButton getBtnDelete() { return btnDelete; }
    public JButton getBtnClear() { return btnClear; }

    public JTable getAgentTable() { return agentTable; }

    public void setTableModel(DefaultTableModel model) {
        agentTable.setModel(model);
        UIStyles.styleTable(agentTable);
    }
}
