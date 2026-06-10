package controllers;

import dao.ClientDAO;
import dao.InventoryDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import models.Client;
import models.Order;
import models.OrderItem;
import models.Product;
import views.OrderView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderController - Mediates between OrderView, OrderDAO, ProductDAO, ClientDAO, and InventoryDAO.
 * Handles order creation with multiple line items, total calculation, inventory deduction, and order management.
 */
public class OrderController {

    private OrderView view;
    private OrderDAO orderDAO;
    private ProductDAO productDAO;
    private ClientDAO clientDAO;
    private InventoryDAO inventoryDAO;

    // Temporary list for building current order items
    private List<OrderItem> currentOrderItems;
    private double currentTotal = 0.0;

    // Loaded data for combo boxes
    private List<Client> clientList;
    private List<Product> productList;

    public OrderController(OrderView view, OrderDAO orderDAO, ProductDAO productDAO, ClientDAO clientDAO, InventoryDAO inventoryDAO) {
        this.view = view;
        this.orderDAO = orderDAO;
        this.productDAO = productDAO;
        this.clientDAO = clientDAO;
        this.inventoryDAO = inventoryDAO;
        this.currentOrderItems = new ArrayList<>();

        // Wire listeners
        this.view.getBtnAddItem().addActionListener(new AddItemListener());
        this.view.getBtnRemoveItem().addActionListener(new RemoveItemListener());
        this.view.getBtnPlaceOrder().addActionListener(new PlaceOrderListener());
        this.view.getBtnDeleteOrder().addActionListener(new DeleteOrderListener());
        this.view.getBtnClear().addActionListener(e -> clearForm());

        // Load combo box data and orders
        loadComboBoxes();
        loadOrders();
        refreshOrderItemsTable();

        // Set default date to today
        view.getTxtOrderDate().setText(LocalDate.now().toString());
    }

    /**
     * Populates client and product combo boxes with data from the database.
     */
    public void loadComboBoxes() {
        // Load clients
        clientList = clientDAO.getAllClients();
        view.getCmbClient().removeAllItems();
        for (Client client : clientList) {
            view.getCmbClient().addItem(client.getId() + " - " + client.getName());
        }

        // Load products
        productList = productDAO.getAllProducts();
        view.getCmbProduct().removeAllItems();
        for (Product product : productList) {
            view.getCmbProduct().addItem(product.getId() + " - " + product.getName() + " (Rs." + product.getPrice() + ")");
        }
    }

    /**
     * Loads all orders into the orders table.
     */
    public void loadOrders() {
        List<Order> orders = orderDAO.getAllOrders();

        String[] columnNames = {"Order ID", "Client", "Date", "Total (Rs.)", "Status", "Delivery Agent"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Order order : orders) {
            Object[] row = {
                    order.getId(),
                    order.getClientName(),
                    order.getOrderDate(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getDeliveryAgentName() != null ? order.getDeliveryAgentName() : "Not Assigned"
            };
            model.addRow(row);
        }

        view.setOrdersTableModel(model);
    }

    /**
     * Refreshes the order items table showing current items being built.
     */
    private void refreshOrderItemsTable() {
        String[] columnNames = {"Product ID", "Product Name", "Unit Price", "Quantity", "Line Total"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (OrderItem item : currentOrderItems) {
            Object[] row = {
                    item.getProductId(),
                    item.getProductName(),
                    item.getUnitPrice(),
                    item.getQuantity(),
                    item.getLineTotal()
            };
            model.addRow(row);
        }

        view.setOrderItemsTableModel(model);
        view.getLblTotal().setText("Order Total: Rs. " + String.format("%.2f", currentTotal));
    }

    private void clearForm() {
        currentOrderItems.clear();
        currentTotal = 0.0;
        view.getTxtQuantity().setText("");
        view.getTxtOrderDate().setText(LocalDate.now().toString());
        view.getLblTotal().setText("Order Total: Rs. 0.00");
        refreshOrderItemsTable();
    }

    // ==================== Action Listeners ====================

    private class AddItemListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (productList.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No products available. Add products first.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int selectedIndex = view.getCmbProduct().getSelectedIndex();
            if (selectedIndex < 0) {
                JOptionPane.showMessageDialog(view, "Please select a product.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String qtyStr = view.getTxtQuantity().getText().trim();
            if (qtyStr.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please enter a quantity.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(qtyStr);
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(view, "Quantity must be a positive number.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Quantity must be a valid number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Product selectedProduct = productList.get(selectedIndex);
            OrderItem item = new OrderItem(
                    selectedProduct.getId(),
                    selectedProduct.getName(),
                    selectedProduct.getPrice(),
                    quantity
            );

            currentOrderItems.add(item);
            currentTotal += item.getLineTotal();
            view.getTxtQuantity().setText("");
            refreshOrderItemsTable();
        }
    }

    private class RemoveItemListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = view.getOrderItemsTable().getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(view, "Please select an item to remove.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            currentTotal -= currentOrderItems.get(selectedRow).getLineTotal();
            currentOrderItems.remove(selectedRow);
            refreshOrderItemsTable();
        }
    }

    private class PlaceOrderListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (clientList.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No clients available. Add clients first.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int clientIndex = view.getCmbClient().getSelectedIndex();
            if (clientIndex < 0) {
                JOptionPane.showMessageDialog(view, "Please select a client.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String orderDate = view.getTxtOrderDate().getText().trim();
            if (orderDate.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please enter an order date.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (currentOrderItems.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please add at least one item to the order.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Client selectedClient = clientList.get(clientIndex);

            Order order = new Order();
            order.setClientId(selectedClient.getId());
            order.setClientName(selectedClient.getName());
            order.setOrderDate(orderDate);
            order.setTotalAmount(currentTotal);
            order.setStatus("Pending");
            order.setDeliveryAgentId(0);
            order.setDeliveryAgentName(null);
            order.setItems(new ArrayList<>(currentOrderItems));

            boolean success = orderDAO.addOrder(order);
            if (success) {
                // Deduct inventory for each item in the order
                for (OrderItem item : currentOrderItems) {
                    inventoryDAO.deductStock(item.getProductId(), item.getQuantity());
                }

                JOptionPane.showMessageDialog(view, "Order placed successfully! Total: Rs. " +
                                String.format("%.2f", currentTotal) + "\nInventory has been updated.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadOrders();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to place order.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class DeleteOrderListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = view.getOrdersTable().getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(view, "Please select an order to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int orderId = (int) view.getOrdersTable().getValueAt(selectedRow, 0);

            int confirm = JOptionPane.showConfirmDialog(view,
                    "Are you sure you want to delete Order #" + orderId + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = orderDAO.deleteOrder(orderId);
                if (success) {
                    JOptionPane.showMessageDialog(view, "Order deleted successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadOrders();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to delete order.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
