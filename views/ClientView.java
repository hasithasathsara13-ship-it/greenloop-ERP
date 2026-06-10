package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * ClientView - A styled view panel for the Client Management module.
 * Contains no ActionListeners or business logic.
 */
public class ClientView extends JPanel {

    private JTextField txtName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JTextField txtAddress;

    private JButton btnSave;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    private JTable clientTable;

    public ClientView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel formPanel = buildFormPanel();
        add(formPanel, BorderLayout.NORTH);

        JPanel tablePanel = buildTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UIStyles.createFormPanel("Client Details");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Client Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtName = UIStyles.createStyledTextField(20);
        panel.add(txtName, gbc);

        // Row 1: Email
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtEmail = UIStyles.createStyledTextField(20);
        panel.add(txtEmail, gbc);

        // Row 2: Phone
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPhone = UIStyles.createStyledTextField(20);
        panel.add(txtPhone, gbc);

        // Row 3: Address
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtAddress = UIStyles.createStyledTextField(20);
        panel.add(txtAddress, gbc);

        // Row 4: Buttons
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

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 10, 8, 10);
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UIStyles.createTablePanel("Client List");

        clientTable = new JTable();
        UIStyles.styleTable(clientTable);

        JScrollPane scrollPane = new JScrollPane(clientTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIStyles.BG_WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== Getters ====================

    public JTextField getTxtName() { return txtName; }
    public JTextField getTxtEmail() { return txtEmail; }
    public JTextField getTxtPhone() { return txtPhone; }
    public JTextField getTxtAddress() { return txtAddress; }

    public JButton getBtnSave() { return btnSave; }
    public JButton getBtnUpdate() { return btnUpdate; }
    public JButton getBtnDelete() { return btnDelete; }
    public JButton getBtnClear() { return btnClear; }

    public JTable getClientTable() { return clientTable; }

    public void setTableModel(DefaultTableModel model) {
        clientTable.setModel(model);
        UIStyles.styleTable(clientTable);
    }
}
