package controllers;

import dao.ProductDAO;
import models.Product;
import views.ProductView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * ProductController - Mediates between ProductView and ProductDAO.
 * Attaches ActionListeners, validates input, performs CRUD operations,
 * and refreshes the table after each action.
 */
public class ProductController {

    private ProductView view;
    private ProductDAO dao;

    // Holds the currently selected product ID for update/delete operations
    private int selectedProductId = -1;

    /**
     * Constructs the controller, wires up listeners, and loads initial data.
     *
     * @param view the ProductView panel
     * @param dao  the ProductDAO data access object
     */
    public ProductController(ProductView view, ProductDAO dao) {
        this.view = view;
        this.dao = dao;

        // Attach action listeners to buttons
        this.view.getBtnSave().addActionListener(new SaveActionListener());
        this.view.getBtnUpdate().addActionListener(new UpdateActionListener());
        this.view.getBtnDelete().addActionListener(new DeleteActionListener());
        this.view.getBtnClear().addActionListener(new ClearActionListener());

        // Attach table row selection listener
        this.view.getProductTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = view.getProductTable().getSelectedRow();
                if (selectedRow >= 0) {
                    populateFormFromTable(selectedRow);
                }
            }
        });

        // Load products into the table on startup
        loadProducts();
    }

    /**
     * Fetches all products from the DAO and populates the View's JTable.
     */
    public void loadProducts() {
        List<Product> products = dao.getAllProducts();

        String[] columnNames = {"ID", "Name", "Price", "Eco-Rating"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        for (Product product : products) {
            Object[] row = {
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    product.getEcoRating()
            };
            model.addRow(row);
        }

        view.setTableModel(model);
    }

    /**
     * Populates the form fields when a table row is selected.
     */
    private void populateFormFromTable(int rowIndex) {
        selectedProductId = (int) view.getProductTable().getValueAt(rowIndex, 0);
        String name = (String) view.getProductTable().getValueAt(rowIndex, 1);
        double price = (double) view.getProductTable().getValueAt(rowIndex, 2);
        int ecoRating = (int) view.getProductTable().getValueAt(rowIndex, 3);

        view.getTxtName().setText(name);
        view.getTxtPrice().setText(String.valueOf(price));
        view.getTxtEcoRating().setText(String.valueOf(ecoRating));
    }

    /**
     * Clears all form fields and resets the selected product ID.
     */
    private void clearForm() {
        view.getTxtName().setText("");
        view.getTxtPrice().setText("");
        view.getTxtEcoRating().setText("");
        selectedProductId = -1;
        view.getProductTable().clearSelection();
    }

    /**
     * Validates form input fields.
     *
     * @return a Product object if valid, or null if validation fails
     */
    private Product validateAndCreateProduct() {
        String name = view.getTxtName().getText().trim();
        String priceStr = view.getTxtPrice().getText().trim();
        String ecoRatingStr = view.getTxtEcoRating().getText().trim();

        // Check for empty fields
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Product Name cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Price cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (ecoRatingStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Eco-Rating cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Validate numeric values
        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price < 0) {
                JOptionPane.showMessageDialog(view, "Price must be a positive number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "Price must be a valid number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int ecoRating;
        try {
            ecoRating = Integer.parseInt(ecoRatingStr);
            if (ecoRating < 1 || ecoRating > 5) {
                JOptionPane.showMessageDialog(view, "Eco-Rating must be between 1 and 5.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "Eco-Rating must be a valid integer (1-5).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setEcoRating(ecoRating);
        return product;
    }

    // ==================== Action Listeners ====================

    /**
     * Handles the Save button click.
     */
    private class SaveActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Product product = validateAndCreateProduct();
            if (product == null) return;

            boolean success = dao.addProduct(product);
            if (success) {
                JOptionPane.showMessageDialog(view, "Product saved successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to save product. Check console for details.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Handles the Update button click.
     */
    private class UpdateActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedProductId == -1) {
                JOptionPane.showMessageDialog(view, "Please select a product from the table to update.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Product product = validateAndCreateProduct();
            if (product == null) return;

            product.setId(selectedProductId);

            boolean success = dao.updateProduct(product);
            if (success) {
                JOptionPane.showMessageDialog(view, "Product updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to update product. Check console for details.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Handles the Delete button click.
     */
    private class DeleteActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedProductId == -1) {
                JOptionPane.showMessageDialog(view, "Please select a product from the table to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(view,
                    "Are you sure you want to delete this product?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = dao.deleteProduct(selectedProductId);
                if (success) {
                    JOptionPane.showMessageDialog(view, "Product deleted successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to delete product. Check console for details.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    /**
     * Handles the Clear button click.
     */
    private class ClearActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            clearForm();
        }
    }
}
