package views;

import utils.UIStyles;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * EmailAlertView - Styled view panel for sending email notifications using Brevo API.
 * Sends to clients (dispatch) and delivery agents (new assignment).
 */
public class EmailAlertView extends JPanel {

    private JTextField txtSmtpHost;       // Used as "Sender Name"
    private JTextField txtSmtpPort;       // Not used (hidden)
    private JTextField txtSenderEmail;
    private JPasswordField txtSenderPassword; // Used as "API Key"

    private JComboBox<String> cmbOrderForClient;
    private JComboBox<String> cmbOrderForAgent;

    private JButton btnSendClientEmail;
    private JButton btnSendAgentEmail;
    private JButton btnSaveConfig;

    private JTextArea txtLog;

    public EmailAlertView() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(UIStyles.BG_LIGHT);

        JPanel configPanel = buildConfigPanel();
        add(configPanel, BorderLayout.NORTH);

        JPanel centerPanel = buildCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel buildConfigPanel() {
        JPanel panel = UIStyles.createFormPanel("Brevo Email API Configuration");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Sender Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Sender Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtSmtpHost = UIStyles.createStyledTextField(20);
        txtSmtpHost.setText("GreenLoop ERP");
        panel.add(txtSmtpHost, gbc);

        // Row 1: Sender Email
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Sender Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtSenderEmail = UIStyles.createStyledTextField(25);
        panel.add(txtSenderEmail, gbc);

        // Row 2: API Key
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(UIStyles.createStyledLabel("Brevo API Key:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtSenderPassword = UIStyles.createStyledPasswordField(30);
        panel.add(txtSenderPassword, gbc);

        // Hidden port field (keeps interface compatible)
        txtSmtpPort = new JTextField("465");
        txtSmtpPort.setVisible(false);

        // Row 3: Info label
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("Get your free API key from: https://www.brevo.com (300 emails/day free)");
        infoLabel.setFont(new Font("Inter", Font.ITALIC, 11));
        infoLabel.setForeground(UIStyles.TEXT_SECONDARY);
        panel.add(infoLabel, gbc);

        // Row 4: Save Config button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 10, 6, 10);
        btnSaveConfig = UIStyles.createAccentButton("Save Config");
        btnSaveConfig.setPreferredSize(new Dimension(160, 35));
        JPanel saveBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        saveBtnPanel.setOpaque(false);
        saveBtnPanel.add(btnSaveConfig);
        panel.add(saveBtnPanel, gbc);

        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        // Email actions panel
        JPanel actionsPanel = UIStyles.createFormPanel("Send Email Notifications");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Client email
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        actionsPanel.add(UIStyles.createStyledLabel("Notify Client (Dispatched):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbOrderForClient = UIStyles.createStyledComboBox();
        actionsPanel.add(cmbOrderForClient, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        btnSendClientEmail = UIStyles.createPrimaryButton("Send");
        btnSendClientEmail.setPreferredSize(new Dimension(100, 35));
        actionsPanel.add(btnSendClientEmail, gbc);

        // Agent email
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        actionsPanel.add(UIStyles.createStyledLabel("Notify Agent (New Delivery):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbOrderForAgent = UIStyles.createStyledComboBox();
        actionsPanel.add(cmbOrderForAgent, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        btnSendAgentEmail = UIStyles.createWarningButton("Send");
        btnSendAgentEmail.setPreferredSize(new Dimension(100, 35));
        actionsPanel.add(btnSendAgentEmail, gbc);

        panel.add(actionsPanel, BorderLayout.NORTH);

        // Log area (dark terminal style)
        txtLog = UIStyles.createStyledTextArea(10, 40);
        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(),
                        " Email Log ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        UIStyles.FONT_SUBTITLE,
                        UIStyles.PRIMARY_DARK
                ),
                new EmptyBorder(5, 5, 5, 5)
        ));
        panel.add(logScroll, BorderLayout.CENTER);

        return panel;
    }

    // ==================== Getters ====================

    public JTextField getTxtSmtpHost() { return txtSmtpHost; }
    public JTextField getTxtSmtpPort() { return txtSmtpPort; }
    public JTextField getTxtSenderEmail() { return txtSenderEmail; }
    public JPasswordField getTxtSenderPassword() { return txtSenderPassword; }

    public JComboBox<String> getCmbOrderForClient() { return cmbOrderForClient; }
    public JComboBox<String> getCmbOrderForAgent() { return cmbOrderForAgent; }

    public JButton getBtnSendClientEmail() { return btnSendClientEmail; }
    public JButton getBtnSendAgentEmail() { return btnSendAgentEmail; }
    public JButton getBtnSaveConfig() { return btnSaveConfig; }

    public JTextArea getTxtLog() { return txtLog; }
}
