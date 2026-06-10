package controllers;

import dao.DeliveryAgentDAO;
import dao.OrderDAO;
import models.DeliveryAgent;
import models.Order;
import views.LogisticsView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * LogisticsController - Handles assigning delivery agents to orders
 * and updating delivery status. Also triggers email notifications when dispatching.
 */
public class LogisticsController {

    private LogisticsView view;
    private OrderDAO orderDAO;
    private DeliveryAgentDAO agentDAO;

    private List<Order> orderList;
    private List<DeliveryAgent> agentList;

    public LogisticsController(LogisticsView view, OrderDAO orderDAO, DeliveryAgentDAO agentDAO) {
        this.view = view;
        this.orderDAO = orderDAO;
        this.agentDAO = agentDAO;

        this.view.getBtnAssign().addActionListener(new AssignAgentListener());
        this.view.getBtnUpdateStatus().addActionListener(new UpdateStatusListener());
        this.view.getBtnRefresh().addActionListener(e -> refreshAll());

        refreshAll();
    }

    /**
     * Refreshes combo boxes and the logistics table.
     */
    public void refreshAll() {
        loadComboBoxes();
        loadLogisticsTable();
    }

    private void loadComboBoxes() {
        // Load orders
        orderList = orderDAO.getAllOrders();
        view.getCmbOrder().removeAllItems();
        for (Order order : orderList) {
            view.getCmbOrder().addItem("Order #" + order.getId() + " - " + order.getClientName() +
                    " [" + order.getStatus() + "]");
        }

        // Load delivery agents
        agentList = agentDAO.getAllDeliveryAgents();
        view.getCmbDeliveryAgent().removeAllItems();
        for (DeliveryAgent agent : agentList) {
            view.getCmbDeliveryAgent().addItem(agent.getId() + " - " + agent.getName() +
                    " (" + agent.getVehicleType() + ")");
        }
    }

    private void loadLogisticsTable() {
        String[] columnNames = {"Order ID", "Client", "Date", "Total", "Status", "Agent Assigned"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Order order : orderList) {
            Object[] row = {
                    order.getId(),
                    order.getClientName(),
                    order.getOrderDate(),
                    "Rs. " + String.format("%.2f", order.getTotalAmount()),
                    order.getStatus(),
                    order.getDeliveryAgentName() != null ? order.getDeliveryAgentName() : "Not Assigned"
            };
            model.addRow(row);
        }

        view.setTableModel(model);
    }

    private class AssignAgentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (orderList.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No orders available.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (agentList.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No delivery agents available.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int orderIndex = view.getCmbOrder().getSelectedIndex();
            int agentIndex = view.getCmbDeliveryAgent().getSelectedIndex();

            if (orderIndex < 0) {
                JOptionPane.showMessageDialog(view, "Please select an order.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (agentIndex < 0) {
                JOptionPane.showMessageDialog(view, "Please select a delivery agent.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Order selectedOrder = orderList.get(orderIndex);
            DeliveryAgent selectedAgent = agentList.get(agentIndex);

            boolean success = orderDAO.assignDeliveryAgent(
                    selectedOrder.getId(), selectedAgent.getId(), selectedAgent.getName());

            if (success) {
                JOptionPane.showMessageDialog(view,
                        "Agent '" + selectedAgent.getName() + "' assigned to Order #" +
                                selectedOrder.getId() + ". Status updated to 'Dispatched'.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to assign delivery agent.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateStatusListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (orderList.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No orders available.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int orderIndex = view.getCmbOrder().getSelectedIndex();
            if (orderIndex < 0) {
                JOptionPane.showMessageDialog(view, "Please select an order.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String newStatus = (String) view.getCmbStatus().getSelectedItem();
            Order selectedOrder = orderList.get(orderIndex);

            boolean success = orderDAO.updateOrderStatus(selectedOrder.getId(), newStatus);
            if (success) {
                JOptionPane.showMessageDialog(view,
                        "Order #" + selectedOrder.getId() + " status updated to '" + newStatus + "'.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to update order status.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
