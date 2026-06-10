package controllers;

import dao.DeliveryAgentDAO;
import models.DeliveryAgent;
import views.DeliveryAgentView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * DeliveryAgentController - Mediates between DeliveryAgentView and DeliveryAgentDAO.
 * Handles CRUD operations for delivery personnel.
 */
public class DeliveryAgentController {

    private DeliveryAgentView view;
    private DeliveryAgentDAO dao;
    private int selectedAgentId = -1;

    public DeliveryAgentController(DeliveryAgentView view, DeliveryAgentDAO dao) {
        this.view = view;
        this.dao = dao;

        this.view.getBtnSave().addActionListener(new SaveActionListener());
        this.view.getBtnUpdate().addActionListener(new UpdateActionListener());
        this.view.getBtnDelete().addActionListener(new DeleteActionListener());
        this.view.getBtnClear().addActionListener(e -> clearForm());

        this.view.getAgentTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = view.getAgentTable().getSelectedRow();
                if (selectedRow >= 0) {
                    populateFormFromTable(selectedRow);
                }
            }
        });

        loadDeliveryAgents();
    }

    public void loadDeliveryAgents() {
        List<DeliveryAgent> agents = dao.getAllDeliveryAgents();

        String[] columnNames = {"ID", "Name", "Phone", "Email", "Vehicle Type", "Vehicle Number"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (DeliveryAgent agent : agents) {
            Object[] row = {
                    agent.getId(),
                    agent.getName(),
                    agent.getPhone(),
                    agent.getEmail(),
                    agent.getVehicleType(),
                    agent.getVehicleNumber()
            };
            model.addRow(row);
        }

        view.setTableModel(model);
    }

    private void populateFormFromTable(int rowIndex) {
        selectedAgentId = (int) view.getAgentTable().getValueAt(rowIndex, 0);
        view.getTxtName().setText((String) view.getAgentTable().getValueAt(rowIndex, 1));
        view.getTxtPhone().setText((String) view.getAgentTable().getValueAt(rowIndex, 2));
        view.getTxtEmail().setText((String) view.getAgentTable().getValueAt(rowIndex, 3));
        view.getTxtVehicleType().setText((String) view.getAgentTable().getValueAt(rowIndex, 4));
        view.getTxtVehicleNumber().setText((String) view.getAgentTable().getValueAt(rowIndex, 5));
    }

    private void clearForm() {
        view.getTxtName().setText("");
        view.getTxtPhone().setText("");
        view.getTxtEmail().setText("");
        view.getTxtVehicleType().setText("");
        view.getTxtVehicleNumber().setText("");
        selectedAgentId = -1;
        view.getAgentTable().clearSelection();
    }

    private DeliveryAgent validateAndCreateAgent() {
        String name = view.getTxtName().getText().trim();
        String phone = view.getTxtPhone().getText().trim();
        String email = view.getTxtEmail().getText().trim();
        String vehicleType = view.getTxtVehicleType().getText().trim();
        String vehicleNumber = view.getTxtVehicleNumber().getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Agent Name cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Phone cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Email cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (vehicleType.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Vehicle Type cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Vehicle Number cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        DeliveryAgent agent = new DeliveryAgent();
        agent.setName(name);
        agent.setPhone(phone);
        agent.setEmail(email);
        agent.setVehicleType(vehicleType);
        agent.setVehicleNumber(vehicleNumber);
        return agent;
    }

    private class SaveActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            DeliveryAgent agent = validateAndCreateAgent();
            if (agent == null) return;

            boolean success = dao.addDeliveryAgent(agent);
            if (success) {
                JOptionPane.showMessageDialog(view, "Delivery Agent saved successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadDeliveryAgents();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to save delivery agent.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedAgentId == -1) {
                JOptionPane.showMessageDialog(view, "Please select an agent to update.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            DeliveryAgent agent = validateAndCreateAgent();
            if (agent == null) return;
            agent.setId(selectedAgentId);

            boolean success = dao.updateDeliveryAgent(agent);
            if (success) {
                JOptionPane.showMessageDialog(view, "Delivery Agent updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadDeliveryAgents();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to update delivery agent.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class DeleteActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedAgentId == -1) {
                JOptionPane.showMessageDialog(view, "Please select an agent to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(view,
                    "Are you sure you want to delete this delivery agent?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = dao.deleteDeliveryAgent(selectedAgentId);
                if (success) {
                    JOptionPane.showMessageDialog(view, "Delivery Agent deleted successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadDeliveryAgents();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to delete delivery agent.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
