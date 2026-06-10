package controllers;

import dao.ClientDAO;
import dao.DeliveryAgentDAO;
import dao.OrderDAO;
import models.Client;
import models.DeliveryAgent;
import models.Order;
import views.EmailAlertView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * EmailAlertController - Handles sending email notifications using Brevo (Sendinblue) HTTP API.
 * Works over HTTPS (port 443) so it's not blocked by firewalls/networks.
 * 
 * 1. Sends dispatch notification to clients when order is dispatched.
 * 2. Sends assignment notification to delivery agents when assigned.
 */
public class EmailAlertController {

    private EmailAlertView view;
    private OrderDAO orderDAO;
    private ClientDAO clientDAO;
    private DeliveryAgentDAO agentDAO;

    private List<Order> orderList;

    // Brevo API configuration
    private String apiKey = "";
    private String senderEmail = "";
    private String senderName = "GreenLoop ERP";

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    public EmailAlertController(EmailAlertView view, OrderDAO orderDAO, ClientDAO clientDAO, DeliveryAgentDAO agentDAO) {
        this.view = view;
        this.orderDAO = orderDAO;
        this.clientDAO = clientDAO;
        this.agentDAO = agentDAO;

        this.view.getBtnSaveConfig().addActionListener(new SaveConfigListener());
        this.view.getBtnSendClientEmail().addActionListener(new SendClientEmailListener());
        this.view.getBtnSendAgentEmail().addActionListener(new SendAgentEmailListener());

        loadOrders();
    }

    public void loadOrders() {
        orderList = orderDAO.getAllOrders();

        view.getCmbOrderForClient().removeAllItems();
        view.getCmbOrderForAgent().removeAllItems();

        for (Order order : orderList) {
            String display = "Order #" + order.getId() + " - " + order.getClientName() +
                    " [" + order.getStatus() + "]";
            view.getCmbOrderForClient().addItem(display);
            view.getCmbOrderForAgent().addItem(display);
        }
    }

    private void appendLog(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        view.getTxtLog().append("[" + timestamp + "] " + message + "\n");
    }

    /**
     * Sends an email using Brevo HTTP API (HTTPS - works on any network).
     * Runs on a background thread to prevent UI freezing.
     */
    private void sendEmailAsync(String toEmail, String toName, String subject, String body, String successMsg) {
        if (apiKey.isEmpty() || senderEmail.isEmpty()) {
            appendLog("ERROR: Not configured. Please save your Brevo API Key and Sender Email first.");
            JOptionPane.showMessageDialog(view, "Please configure Brevo API settings first.",
                    "Not Configured", JOptionPane.WARNING_MESSAGE);
            return;
        }

        appendLog("Sending email to: " + toEmail + "...");

        new Thread(() -> {
            try {
                URL url = new URL(BREVO_API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("accept", "application/json");
                conn.setRequestProperty("content-type", "application/json");
                conn.setRequestProperty("api-key", apiKey);
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                // Escape special characters for JSON
                String escapedBody = body.replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n")
                        .replace("\r", "\\r")
                        .replace("\t", "\\t");

                String escapedSubject = subject.replace("\\", "\\\\")
                        .replace("\"", "\\\"");

                String escapedToName = toName.replace("\\", "\\\\")
                        .replace("\"", "\\\"");

                String escapedSenderName = senderName.replace("\\", "\\\\")
                        .replace("\"", "\\\"");

                // Build JSON payload
                String jsonPayload = "{"
                        + "\"sender\":{\"name\":\"" + escapedSenderName + "\",\"email\":\"" + senderEmail + "\"},"
                        + "\"to\":[{\"email\":\"" + toEmail + "\",\"name\":\"" + escapedToName + "\"}],"
                        + "\"subject\":\"" + escapedSubject + "\","
                        + "\"textContent\":\"" + escapedBody + "\""
                        + "}";

                OutputStream os = conn.getOutputStream();
                os.write(jsonPayload.getBytes("UTF-8"));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                SwingUtilities.invokeLater(() -> {
                    if (responseCode == 201 || responseCode == 200) {
                        appendLog("SUCCESS: Email sent to " + toEmail);
                        JOptionPane.showMessageDialog(view, successMsg,
                                "Email Sent", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        appendLog("ERROR: HTTP " + responseCode + " - Email failed.");
                        appendLog("HINT: Check your API key and sender email are correct.");
                        JOptionPane.showMessageDialog(view,
                                "Failed to send email. HTTP Response: " + responseCode +
                                        "\n\nCheck:\n- API Key is correct\n- Sender email is verified in Brevo",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });

                conn.disconnect();

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    appendLog("ERROR: " + ex.getMessage());
                    JOptionPane.showMessageDialog(view,
                            "Failed to send email.\nError: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
                ex.printStackTrace();
            }
        }).start();
    }

    // ==================== Action Listeners ====================

    private class SaveConfigListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            apiKey = new String(view.getTxtSenderPassword().getPassword()).trim();
            senderEmail = view.getTxtSenderEmail().getText().trim();
            String name = view.getTxtSmtpHost().getText().trim();
            if (!name.isEmpty()) {
                senderName = name;
            }

            if (apiKey.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Brevo API Key cannot be empty.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (senderEmail.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Sender Email cannot be empty.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            appendLog("Configuration saved successfully.");
            appendLog("  Sender Name: " + senderName);
            appendLog("  Sender Email: " + senderEmail);
            appendLog("  API Key: " + apiKey.substring(0, Math.min(10, apiKey.length())) + "...");
            JOptionPane.showMessageDialog(view, "Brevo email configuration saved successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            loadOrders();
        }
    }

    /**
     * Sends dispatch notification email to the client.
     */
    private class SendClientEmailListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (orderList == null || orderList.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No orders available. Create orders first.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int selectedIndex = view.getCmbOrderForClient().getSelectedIndex();
            if (selectedIndex < 0) {
                JOptionPane.showMessageDialog(view, "Please select an order.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Order order = orderList.get(selectedIndex);
            Client client = clientDAO.getClientById(order.getClientId());

            if (client == null) {
                JOptionPane.showMessageDialog(view, "Client not found for this order.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
                JOptionPane.showMessageDialog(view,
                        "Client '" + client.getName() + "' does not have an email address.\nPlease add one in the Clients tab.",
                        "No Email", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String subject = "GreenLoop - Your Order #" + order.getId() + " Has Been Dispatched!";
            String body = "Dear " + client.getName() + ",\n\n" +
                    "We are pleased to inform you that your order has been dispatched.\n\n" +
                    "Order Details:\n" +
                    "------------------------------------\n" +
                    "  Order ID:       #" + order.getId() + "\n" +
                    "  Order Date:     " + order.getOrderDate() + "\n" +
                    "  Total Amount:   Rs. " + String.format("%.2f", order.getTotalAmount()) + "\n" +
                    "  Status:         " + order.getStatus() + "\n";

            if (order.getDeliveryAgentName() != null && !order.getDeliveryAgentName().isEmpty()) {
                body += "  Delivery Agent: " + order.getDeliveryAgentName() + "\n";
            }

            body += "------------------------------------\n\n" +
                    "You will receive your package shortly.\n\n" +
                    "Thank you for choosing GreenLoop - Together for a greener future!\n\n" +
                    "Best regards,\nGreenLoop Packaging Team";

            String successMsg = "Dispatch notification sent to " + client.getName() + " (" + client.getEmail() + ")";
            sendEmailAsync(client.getEmail().trim(), client.getName(), subject, body, successMsg);
        }
    }

    /**
     * Sends delivery assignment notification email to the delivery agent.
     */
    private class SendAgentEmailListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (orderList == null || orderList.isEmpty()) {
                JOptionPane.showMessageDialog(view, "No orders available.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int selectedIndex = view.getCmbOrderForAgent().getSelectedIndex();
            if (selectedIndex < 0) {
                JOptionPane.showMessageDialog(view, "Please select an order.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Order order = orderList.get(selectedIndex);

            if (order.getDeliveryAgentId() == 0) {
                JOptionPane.showMessageDialog(view,
                        "No delivery agent is assigned to this order.\nPlease assign one in the Logistics tab first.",
                        "No Agent Assigned", JOptionPane.WARNING_MESSAGE);
                return;
            }

            DeliveryAgent agent = agentDAO.getDeliveryAgentById(order.getDeliveryAgentId());
            if (agent == null) {
                JOptionPane.showMessageDialog(view, "Delivery agent not found in database.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (agent.getEmail() == null || agent.getEmail().trim().isEmpty()) {
                JOptionPane.showMessageDialog(view,
                        "Agent '" + agent.getName() + "' does not have an email address.\nPlease add one in the Delivery Agents tab.",
                        "No Email", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String subject = "GreenLoop - New Delivery Assigned: Order #" + order.getId();
            String body = "Dear " + agent.getName() + ",\n\n" +
                    "A new delivery has been assigned to you.\n\n" +
                    "Delivery Details:\n" +
                    "------------------------------------\n" +
                    "  Order ID:    #" + order.getId() + "\n" +
                    "  Client:      " + order.getClientName() + "\n" +
                    "  Order Date:  " + order.getOrderDate() + "\n" +
                    "  Total Value: Rs. " + String.format("%.2f", order.getTotalAmount()) + "\n" +
                    "------------------------------------\n\n" +
                    "Please ensure timely delivery and update the status once completed.\n\n" +
                    "Thank you for your service!\n\n" +
                    "Best regards,\nGreenLoop Logistics Team";

            String successMsg = "Assignment notification sent to " + agent.getName() + " (" + agent.getEmail() + ")";
            sendEmailAsync(agent.getEmail().trim(), agent.getName(), subject, body, successMsg);
        }
    }
}
