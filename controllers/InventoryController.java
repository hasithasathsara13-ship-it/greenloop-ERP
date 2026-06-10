package controllers;

import dao.InventoryDAO;
import dao.ProductDAO;
import models.Inventory;
import models.Product;
import views.InventoryView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * InventoryController - Mediates between InventoryView and InventoryDAO.
 * Handles CRUD operations and stock-in functionality.
 * Uses ProductDAO to populate the product dropdown.
 */
public class InventoryController {

    private InventoryView view;
    private InventoryDAO dao;
    private ProductDAO productDAO;
    private int selectedInventoryId = -1;

    private List<Product> productList;

    public InventoryController(InventoryView view, InventoryDAO dao, ProductDAO productDAO) {
        this.view = view;
        this.dao = dao;
        this.productDAO = productDAO;

        this.view.getBtnSave().addActionListener(new SaveActionListener());
        this.view.getBtnUpdate().addActionListener(new UpdateActionListener());
        this.view.getBtnDelete().addActionListener(new DeleteActionListener());
        this.view.getBtnStockIn().addActionListener(new StockInActionListener());
        this.view.getBtnClear().addActionListener(e -> clearForm());

        this.view.getInventoryTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = view.getInventoryTable().getSelectedRow();
                if (selectedRow >= 0) {
                    populateFormFromTable(selectedRow);
                }
            }
        });

        loadProductComboBox();
        loadInventory();
    }

    /**
     * Loads products into the dropdown combo box.
     */
    public void loadProductComboBox() {
        productList = productDAO.getAllProducts();
        view.getCmbProduct().removeAllItems();
        for (Product product : productList) {
            view.getCmbProduct().addItem(product.getId() + " - " + product.getName() + " (Rs." + product.getPrice() + ")");
        }
    }

    public void loadInventory() {
        List<Inventory> inventoryList = dao.getAllInventory();

        String[] columnNames = {"ID", "Product ID", "Product Name", "Qty on Hand", "Reorder Level", "Supplier"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Inventory inv : inventoryList) {
            Object[] row = {
                    inv.getId(),
                    inv.getProductId(),
                    inv.getProductName(),
                    inv.getQuantityOnHand(),
                    inv.getReorderLevel(),
                    inv.getSupplier()
            };
            model.addRow(row);
        }

        view.setTableModel(model);
    }

    private void populateFormFromTable(int rowIndex) {
        selectedInventoryId = (int) view.getInventoryTable().getValueAt(rowIndex, 0);
        int productId = (int) view.getInventoryTable().getValueAt(rowIndex, 1);

        // Select the correct product in the combo box
        for (int i = 0; i < productList.size(); i++) {
            if (productList.get(i).getId() == productId) {
                view.getCmbProduct().setSelectedIndex(i);
                break;
            }
        }

        view.getTxtQuantity().setText(String.valueOf(view.getInventoryTable().getValueAt(rowIndex, 3)));
        view.getTxtReorderLevel().setText(String.valueOf(view.getInventoryTable().getValueAt(rowIndex, 4)));
        view.getTxtSupplier().setText((String) view.getInventoryTable().getValueAt(rowIndex, 5));
    }

    private void clearForm() {
        view.getCmbProduct().setSelectedIndex(view.getCmbProduct().getItemCount() > 0 ? 0 : -1);
        view.getTxtQuantity().setText("");
        view.getTxtReorderLevel().setText("");
        view.getTxtSupplier().setText("");
        selectedInventoryId = -1;
        view.getInventoryTable().clearSelection();
    }

    private Inventory validateAndCreateInventory() {
        int selectedIndex = view.getCmbProduct().getSelectedIndex();
        if (selectedIndex < 0 || productList.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Please select a product from the dropdown.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        String quantityStr = view.getTxtQuantity().getText().trim();
        String reorderStr = view.getTxtReorderLevel().getText().trim();
        String supplier = view.getTxtSupplier().getText().trim();

        if (quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Quantity cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (reorderStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Reorder Level cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (supplier.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Supplier cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int quantity, reorderLevel;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity < 0) {
                JOptionPane.showMessageDialog(view, "Quantity must be 0 or positive.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "Quantity must be a valid number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            reorderLevel = Integer.parseInt(reorderStr);
            if (reorderLevel < 0) {
                JOptionPane.showMessageDialog(view, "Reorder Level must be 0 or positive.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "Reorder Level must be a valid number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Product selectedProduct = productList.get(selectedIndex);

        Inventory inventory = new Inventory();
        inventory.setProductId(selectedProduct.getId());
        inventory.setProductName(selectedProduct.getName());
        inventory.setQuantityOnHand(quantity);
        inventory.setReorderLevel(reorderLevel);
        inventory.setSupplier(supplier);
        return inventory;
    }

    private class SaveActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Inventory inventory = validateAndCreateInventory();
            if (inventory == null) return;

            boolean success = dao.addInventory(inventory);
            if (success) {
                JOptionPane.showMessageDialog(view, "Inventory item saved successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadInventory();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to save inventory item.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedInventoryId == -1) {
                JOptionPane.showMessageDialog(view, "Please select an inventory item to update.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Inventory inventory = validateAndCreateInventory();
            if (inventory == null) return;
            inventory.setId(selectedInventoryId);

            boolean success = dao.updateInventory(inventory);
            if (success) {
                JOptionPane.showMessageDialog(view, "Inventory item updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadInventory();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to update inventory item.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class DeleteActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedInventoryId == -1) {
                JOptionPane.showMessageDialog(view, "Please select an inventory item to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(view,
                    "Are you sure you want to delete this inventory item?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = dao.deleteInventory(selectedInventoryId);
                if (success) {
                    JOptionPane.showMessageDialog(view, "Inventory item deleted successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadInventory();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to delete inventory item.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    /**
     * Stock-In: Adds additional quantity to the selected inventory item.
     */
    private class StockInActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedInventoryId == -1) {
                JOptionPane.showMessageDialog(view, "Please select an inventory item to stock in.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String input = JOptionPane.showInputDialog(view,
                    "Enter quantity to add to stock:", "Stock In", JOptionPane.QUESTION_MESSAGE);

            if (input == null || input.trim().isEmpty()) return;

            int addQty;
            try {
                addQty = Integer.parseInt(input.trim());
                if (addQty <= 0) {
                    JOptionPane.showMessageDialog(view, "Quantity must be a positive number.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Please enter a valid number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Get current quantity from the table
            int selectedRow = view.getInventoryTable().getSelectedRow();
            int currentQty = (int) view.getInventoryTable().getValueAt(selectedRow, 3);
            int newQty = currentQty + addQty;

            // Build an Inventory object with updated quantity
            Inventory inventory = new Inventory();
            inventory.setId(selectedInventoryId);
            inventory.setProductId((int) view.getInventoryTable().getValueAt(selectedRow, 1));
            inventory.setProductName((String) view.getInventoryTable().getValueAt(selectedRow, 2));
            inventory.setQuantityOnHand(newQty);
            inventory.setReorderLevel((int) view.getInventoryTable().getValueAt(selectedRow, 4));
            inventory.setSupplier((String) view.getInventoryTable().getValueAt(selectedRow, 5));

            boolean success = dao.updateInventory(inventory);
            if (success) {
                JOptionPane.showMessageDialog(view,
                        "Stock updated. New quantity: " + newQty,
                        "Stock In Successful", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadInventory();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to update stock.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
