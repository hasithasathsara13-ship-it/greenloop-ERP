package controllers;

import dao.ClientDAO;
import models.Client;
import views.ClientView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * ClientController - Mediates between ClientView and ClientDAO.
 * Attaches ActionListeners, validates input, performs CRUD operations,
 * and refreshes the table after each action.
 */
public class ClientController {

    private ClientView view;
    private ClientDAO dao;
    private int selectedClientId = -1;

    public ClientController(ClientView view, ClientDAO dao) {
        this.view = view;
        this.dao = dao;

        this.view.getBtnSave().addActionListener(new SaveActionListener());
        this.view.getBtnUpdate().addActionListener(new UpdateActionListener());
        this.view.getBtnDelete().addActionListener(new DeleteActionListener());
        this.view.getBtnClear().addActionListener(e -> clearForm());

        this.view.getClientTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = view.getClientTable().getSelectedRow();
                if (selectedRow >= 0) {
                    populateFormFromTable(selectedRow);
                }
            }
        });

        loadClients();
    }

    public void loadClients() {
        List<Client> clients = dao.getAllClients();

        String[] columnNames = {"ID", "Name", "Email", "Phone", "Address"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Client client : clients) {
            Object[] row = {
                    client.getId(),
                    client.getName(),
                    client.getEmail(),
                    client.getPhone(),
                    client.getAddress()
            };
            model.addRow(row);
        }

        view.setTableModel(model);
    }

    private void populateFormFromTable(int rowIndex) {
        selectedClientId = (int) view.getClientTable().getValueAt(rowIndex, 0);
        view.getTxtName().setText((String) view.getClientTable().getValueAt(rowIndex, 1));
        view.getTxtEmail().setText((String) view.getClientTable().getValueAt(rowIndex, 2));
        view.getTxtPhone().setText((String) view.getClientTable().getValueAt(rowIndex, 3));
        view.getTxtAddress().setText((String) view.getClientTable().getValueAt(rowIndex, 4));
    }

    private void clearForm() {
        view.getTxtName().setText("");
        view.getTxtEmail().setText("");
        view.getTxtPhone().setText("");
        view.getTxtAddress().setText("");
        selectedClientId = -1;
        view.getClientTable().clearSelection();
    }

    private Client validateAndCreateClient() {
        String name = view.getTxtName().getText().trim();
        String email = view.getTxtEmail().getText().trim();
        String phone = view.getTxtPhone().getText().trim();
        String address = view.getTxtAddress().getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Client Name cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Email cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Phone cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Address cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Client client = new Client();
        client.setName(name);
        client.setEmail(email);
        client.setPhone(phone);
        client.setAddress(address);
        return client;
    }

    private class SaveActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Client client = validateAndCreateClient();
            if (client == null) return;

            boolean success = dao.addClient(client);
            if (success) {
                JOptionPane.showMessageDialog(view, "Client saved successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadClients();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to save client.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedClientId == -1) {
                JOptionPane.showMessageDialog(view, "Please select a client to update.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Client client = validateAndCreateClient();
            if (client == null) return;
            client.setId(selectedClientId);

            boolean success = dao.updateClient(client);
            if (success) {
                JOptionPane.showMessageDialog(view, "Client updated successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadClients();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to update client.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class DeleteActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedClientId == -1) {
                JOptionPane.showMessageDialog(view, "Please select a client to delete.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(view,
                    "Are you sure you want to delete this client?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = dao.deleteClient(selectedClientId);
                if (success) {
                    JOptionPane.showMessageDialog(view, "Client deleted successfully.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadClients();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to delete client.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
