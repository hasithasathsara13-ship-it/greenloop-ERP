package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * OrderView - A styled view panel for the Order Processing module.
 * Allows creating orders with multiple items, selecting client, and viewing order list.
 */
public class OrderView extends JPanel {

    private JComboBox<String> cmbClient;
    private JTextField txtOrderDate;
    private JComboBox<String> cmbProduct;
    private JTextField txtQuantity;
    private JLabel lblTotal;

    private JButton btnAddItem;
    private JButton btnRemoveItem;
    private JButton btnPlaceOrder;
    private JButton btnDeleteOrder;
    private JButton btnClear;

    private JTable orderItemsTable;
    private JTable ordersTable;

    public OrderView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel topPanel = buildFormPanel();
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = buildCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UIStyles.createFormPanel("Create New Order");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Client
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Client:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbClient = UIStyles.createStyledComboBox();
        panel.add(cmbClient, gbc);

        // Row 0: Order Date
        gbc.gridx = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        txtOrderDate = UIStyles.createStyledTextField(10);
        panel.add(txtOrderDate, gbc);

        // Row 1: Product
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Product:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbProduct = UIStyles.createStyledComboBox();
        panel.add(cmbProduct, gbc);

        // Row 1: Quantity
        gbc.gridx = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Quantity:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        txtQuantity = UIStyles.createStyledTextField(10);
        panel.add(txtQuantity, gbc);

        // Row 2: Buttons and Total
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        btnAddItem = UIStyles.createPrimaryButton("Add Item");
        btnRemoveItem = UIStyles.createDangerButton("Remove Item");
        btnPlaceOrder = UIStyles.createAccentButton("Place Order");
        btnDeleteOrder = UIStyles.createDangerButton("Delete Order");
        btnClear = UIStyles.createNeutralButton("Clear");

        buttonPanel.add(btnAddItem);
        buttonPanel.add(btnRemoveItem);
        buttonPanel.add(btnPlaceOrder);
        buttonPanel.add(btnDeleteOrder);
        buttonPanel.add(btnClear);

        lblTotal = new JLabel("Order Total: Rs. 0.00");
        lblTotal.setFont(UIStyles.FONT_TITLE);
        lblTotal.setForeground(UIStyles.PRIMARY_DARK);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        gbc.insets = new Insets(18, 10, 8, 10);
        panel.add(buttonPanel, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1;
        panel.add(lblTotal, gbc);

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setOpaque(false);

        // Top: Order Items (current order being built)
        JPanel itemsPanel = UIStyles.createTablePanel("Order Items (Current)");
        orderItemsTable = new JTable();
        UIStyles.styleTable(orderItemsTable);
        JScrollPane itemsScroll = new JScrollPane(orderItemsTable);
        itemsScroll.setBorder(BorderFactory.createEmptyBorder());
        itemsScroll.getViewport().setBackground(UIStyles.BG_WHITE);
        itemsPanel.add(itemsScroll, BorderLayout.CENTER);

        // Bottom: All Orders
        JPanel ordersPanel = UIStyles.createTablePanel("All Orders");
        ordersTable = new JTable();
        UIStyles.styleTable(ordersTable);
        JScrollPane ordersScroll = new JScrollPane(ordersTable);
        ordersScroll.setBorder(BorderFactory.createEmptyBorder());
        ordersScroll.getViewport().setBackground(UIStyles.BG_WHITE);
        ordersPanel.add(ordersScroll, BorderLayout.CENTER);

        panel.add(itemsPanel);
        panel.add(ordersPanel);

        return panel;
    }

    // ==================== Getters ====================

    public JComboBox<String> getCmbClient() { return cmbClient; }
    public JTextField getTxtOrderDate() { return txtOrderDate; }
    public JComboBox<String> getCmbProduct() { return cmbProduct; }
    public JTextField getTxtQuantity() { return txtQuantity; }
    public JLabel getLblTotal() { return lblTotal; }

    public JButton getBtnAddItem() { return btnAddItem; }
    public JButton getBtnRemoveItem() { return btnRemoveItem; }
    public JButton getBtnPlaceOrder() { return btnPlaceOrder; }
    public JButton getBtnDeleteOrder() { return btnDeleteOrder; }
    public JButton getBtnClear() { return btnClear; }

    public JTable getOrderItemsTable() { return orderItemsTable; }
    public JTable getOrdersTable() { return ordersTable; }

    public void setOrderItemsTableModel(DefaultTableModel model) {
        orderItemsTable.setModel(model);
        UIStyles.styleTable(orderItemsTable);
    }

    public void setOrdersTableModel(DefaultTableModel model) {
        ordersTable.setModel(model);
        UIStyles.styleTable(ordersTable);
    }
}
