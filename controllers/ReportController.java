package controllers;

import dao.InventoryDAO;
import dao.OrderDAO;
import models.Inventory;
import models.Order;
import views.ReportView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * ReportController - Generates monthly sales reports and low-stock alerts.
 * Provides revenue summaries and inventory warnings.
 */
public class ReportController {

    private ReportView view;
    private OrderDAO orderDAO;
    private InventoryDAO inventoryDAO;

    public ReportController(ReportView view, OrderDAO orderDAO, InventoryDAO inventoryDAO) {
        this.view = view;
        this.orderDAO = orderDAO;
        this.inventoryDAO = inventoryDAO;

        this.view.getBtnGenerateReport().addActionListener(new GenerateReportListener());
        this.view.getBtnLowStockAlert().addActionListener(new LowStockAlertListener());
    }

    private class GenerateReportListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String month = view.getTxtMonth().getText().trim();
            if (month.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Please enter a month in YYYY-MM format.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validate format loosely
            if (!month.matches("\\d{4}-\\d{2}")) {
                JOptionPane.showMessageDialog(view, "Invalid format. Use YYYY-MM (e.g., 2026-06).",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            List<Order> monthlyOrders = orderDAO.getOrdersByMonth(month);

            // Table
            String[] columnNames = {"Order ID", "Client", "Date", "Total (Rs.)", "Status"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            double totalRevenue = 0.0;
            int totalOrders = monthlyOrders.size();
            int dispatchedCount = 0;
            int deliveredCount = 0;
            int pendingCount = 0;

            for (Order order : monthlyOrders) {
                Object[] row = {
                        order.getId(),
                        order.getClientName(),
                        order.getOrderDate(),
                        order.getTotalAmount(),
                        order.getStatus()
                };
                model.addRow(row);
                totalRevenue += order.getTotalAmount();

                if ("Dispatched".equalsIgnoreCase(order.getStatus())) {
                    dispatchedCount++;
                } else if ("Delivered".equalsIgnoreCase(order.getStatus())) {
                    deliveredCount++;
                } else {
                    pendingCount++;
                }
            }

            view.setTableModel(model);

            // Summary
            view.getLblSummary().setText("Monthly Report for " + month +
                    " | Total Orders: " + totalOrders +
                    " | Revenue: Rs. " + String.format("%.2f", totalRevenue));

            // Detailed text report
            StringBuilder sb = new StringBuilder();
            sb.append("============================================\n");
            sb.append("  MONTHLY SALES REPORT - ").append(month).append("\n");
            sb.append("============================================\n\n");
            sb.append("  Total Orders:       ").append(totalOrders).append("\n");
            sb.append("  Total Revenue:      Rs. ").append(String.format("%.2f", totalRevenue)).append("\n");
            sb.append("  Average Order:      Rs. ").append(totalOrders > 0 ?
                    String.format("%.2f", totalRevenue / totalOrders) : "0.00").append("\n\n");
            sb.append("  Status Breakdown:\n");
            sb.append("    - Pending:        ").append(pendingCount).append("\n");
            sb.append("    - Dispatched:     ").append(dispatchedCount).append("\n");
            sb.append("    - Delivered:      ").append(deliveredCount).append("\n");
            sb.append("\n============================================\n");

            view.getTxtReportOutput().setText(sb.toString());
        }
    }

    private class LowStockAlertListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            List<Inventory> lowStockItems = inventoryDAO.getLowStockItems();

            // Table
            String[] columnNames = {"ID", "Product Name", "Qty on Hand", "Reorder Level", "Supplier", "Alert"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Inventory inv : lowStockItems) {
                String alert = inv.getQuantityOnHand() == 0 ? "OUT OF STOCK" : "LOW STOCK";
                Object[] row = {
                        inv.getId(),
                        inv.getProductName(),
                        inv.getQuantityOnHand(),
                        inv.getReorderLevel(),
                        inv.getSupplier(),
                        alert
                };
                model.addRow(row);
            }

            view.setTableModel(model);
            view.getLblSummary().setText("Low Stock Alerts: " + lowStockItems.size() + " items need attention.");

            // Text report
            StringBuilder sb = new StringBuilder();
            sb.append("============================================\n");
            sb.append("  LOW STOCK ALERT REPORT\n");
            sb.append("============================================\n\n");

            if (lowStockItems.isEmpty()) {
                sb.append("  All inventory items are above reorder level.\n");
                sb.append("  No action required.\n");
            } else {
                sb.append("  ").append(lowStockItems.size()).append(" item(s) at or below reorder level:\n\n");
                for (Inventory inv : lowStockItems) {
                    sb.append("  [!] ").append(inv.getProductName())
                            .append(" - Qty: ").append(inv.getQuantityOnHand())
                            .append(" / Reorder at: ").append(inv.getReorderLevel())
                            .append(" | Supplier: ").append(inv.getSupplier()).append("\n");
                }
            }

            sb.append("\n============================================\n");
            view.getTxtReportOutput().setText(sb.toString());
        }
    }
}
