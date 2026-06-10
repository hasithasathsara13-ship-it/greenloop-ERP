package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * InventoryView - A styled view panel for the Stock/Inventory Management module.
 * Contains no ActionListeners or business logic.
 */
public class InventoryView extends JPanel {

    private JComboBox<String> cmbProduct;
    private JTextField txtQuantity;
    private JTextField txtReorderLevel;
    private JTextField txtSupplier;

    private JButton btnSave;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnStockIn;

    private JTable inventoryTable;

    public InventoryView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel formPanel = buildFormPanel();
        add(formPanel, BorderLayout.NORTH);

        JPanel tablePanel = buildTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UIStyles.createFormPanel("Inventory Details");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Product (Dropdown)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Product:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbProduct = UIStyles.createStyledComboBox();
        panel.add(cmbProduct, gbc);

        // Row 1: Quantity on Hand
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Quantity on Hand:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtQuantity = UIStyles.createStyledTextField(20);
        panel.add(txtQuantity, gbc);

        // Row 2: Reorder Level
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Reorder Level:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtReorderLevel = UIStyles.createStyledTextField(20);
        panel.add(txtReorderLevel, gbc);

        // Row 3: Supplier
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Supplier:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtSupplier = UIStyles.createStyledTextField(20);
        panel.add(txtSupplier, gbc);

        // Row 4: Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        btnSave = UIStyles.createPrimaryButton("Save");
        btnUpdate = UIStyles.createAccentButton("Update");
        btnDelete = UIStyles.createDangerButton("Delete");
        btnStockIn = UIStyles.createWarningButton("Stock In");
        btnClear = UIStyles.createNeutralButton("Clear");

        buttonPanel.add(btnSave);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnStockIn);
        buttonPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 10, 8, 10);
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UIStyles.createTablePanel("Inventory List");

        inventoryTable = new JTable();
        UIStyles.styleTable(inventoryTable);

        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIStyles.BG_WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== Getters ====================

    public JComboBox<String> getCmbProduct() { return cmbProduct; }
    public JTextField getTxtQuantity() { return txtQuantity; }
    public JTextField getTxtReorderLevel() { return txtReorderLevel; }
    public JTextField getTxtSupplier() { return txtSupplier; }

    public JButton getBtnSave() { return btnSave; }
    public JButton getBtnUpdate() { return btnUpdate; }
    public JButton getBtnDelete() { return btnDelete; }
    public JButton getBtnStockIn() { return btnStockIn; }
    public JButton getBtnClear() { return btnClear; }

    public JTable getInventoryTable() { return inventoryTable; }

    public void setTableModel(DefaultTableModel model) {
        inventoryTable.setModel(model);
        UIStyles.styleTable(inventoryTable);
    }
}
