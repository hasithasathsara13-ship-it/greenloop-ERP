package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * ProductView - A styled view panel for the Product Management module.
 * Contains no ActionListeners or business logic.
 */
public class ProductView extends JPanel {

    private JTextField txtName;
    private JTextField txtPrice;
    private JTextField txtEcoRating;

    private JButton btnSave;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    private JTable productTable;

    public ProductView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel formPanel = buildFormPanel();
        add(formPanel, BorderLayout.NORTH);

        JPanel tablePanel = buildTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UIStyles.createFormPanel("Product Details");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Product Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtName = UIStyles.createStyledTextField(20);
        panel.add(txtName, gbc);

        // Row 1: Price
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Price (Rs.):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPrice = UIStyles.createStyledTextField(20);
        panel.add(txtPrice, gbc);

        // Row 2: Eco-Rating
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Eco-Rating (1-5):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtEcoRating = UIStyles.createStyledTextField(20);
        panel.add(txtEcoRating, gbc);

        // Row 3: Buttons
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

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 10, 8, 10);
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UIStyles.createTablePanel("Product List");

        productTable = new JTable();
        UIStyles.styleTable(productTable);

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIStyles.BG_WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== Public Getters ====================

    public JTextField getTxtName() { return txtName; }
    public JTextField getTxtPrice() { return txtPrice; }
    public JTextField getTxtEcoRating() { return txtEcoRating; }

    public JButton getBtnSave() { return btnSave; }
    public JButton getBtnUpdate() { return btnUpdate; }
    public JButton getBtnDelete() { return btnDelete; }
    public JButton getBtnClear() { return btnClear; }

    public JTable getProductTable() { return productTable; }

    public void setTableModel(DefaultTableModel model) {
        productTable.setModel(model);
        UIStyles.styleTable(productTable);
    }
}
