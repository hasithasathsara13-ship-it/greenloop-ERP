package main;

import controllers.*;
import dao.*;
import utils.DatabaseConnection;
import utils.UIStyles;
import views.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * GreenLoopApp - Main entry point for the GreenLoop ERP application.
 * Uses a custom green sidebar navigation instead of JTabbedPane for a modern look.
 */
public class GreenLoopApp extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JPanel sidebarPanel;
    private JButton[] navButtons;
    private int activeIndex = 0;

    // Sidebar colors
    private static final Color SIDEBAR_BG = new Color(27, 94, 32);           // Dark forest green
    private static final Color SIDEBAR_HOVER = new Color(46, 125, 50);       // Lighter green on hover
    private static final Color SIDEBAR_ACTIVE = new Color(56, 142, 60);      // Active tab green
    private static final Color SIDEBAR_TEXT = new Color(255, 255, 255);      // White text
    private static final Color SIDEBAR_TEXT_DIM = new Color(200, 230, 201);  // Faded green text

    // Controllers (stored for tab-switch refresh)
    private InventoryController inventoryController;
    private OrderController orderController;
    private LogisticsController logisticsController;
    private EmailAlertController emailAlertController;

    public GreenLoopApp() {
        setTitle("GreenLoop ERP - Eco-Friendly Packaging Management");
        setSize(1150, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyles.BG_LIGHT);

        // Close MongoDB connection gracefully on exit
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.getInstance().close();
            }
        });

        // ==================== Header Panel ====================
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // ==================== Sidebar ====================
        sidebarPanel = createSidebarPanel();
        add(sidebarPanel, BorderLayout.WEST);

        // ==================== Content Panel (CardLayout) ====================
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyles.BG_LIGHT);

        // ==================== Instantiate DAOs ====================
        ProductDAO productDAO = new ProductDAO();
        ClientDAO clientDAO = new ClientDAO();
        InventoryDAO inventoryDAO = new InventoryDAO();
        DeliveryAgentDAO deliveryAgentDAO = new DeliveryAgentDAO();
        OrderDAO orderDAO = new OrderDAO();

        // ==================== Module Panels ====================
        ProductView productView = new ProductView();
        new ProductController(productView, productDAO);
        contentPanel.add(productView, "Products");

        ClientView clientView = new ClientView();
        new ClientController(clientView, clientDAO);
        contentPanel.add(clientView, "Clients");

        InventoryView inventoryView = new InventoryView();
        inventoryController = new InventoryController(inventoryView, inventoryDAO, productDAO);
        contentPanel.add(inventoryView, "Inventory");

        DeliveryAgentView deliveryAgentView = new DeliveryAgentView();
        new DeliveryAgentController(deliveryAgentView, deliveryAgentDAO);
        contentPanel.add(deliveryAgentView, "Agents");

        OrderView orderView = new OrderView();
        orderController = new OrderController(orderView, orderDAO, productDAO, clientDAO, inventoryDAO);
        contentPanel.add(orderView, "Orders");

        LogisticsView logisticsView = new LogisticsView();
        logisticsController = new LogisticsController(logisticsView, orderDAO, deliveryAgentDAO);
        contentPanel.add(logisticsView, "Logistics");

        ReportView reportView = new ReportView();
        new ReportController(reportView, orderDAO, inventoryDAO);
        contentPanel.add(reportView, "Reports");

        EmailAlertView emailAlertView = new EmailAlertView();
        emailAlertController = new EmailAlertController(emailAlertView, orderDAO, clientDAO, deliveryAgentDAO);
        contentPanel.add(emailAlertView, "Emails");

        add(contentPanel, BorderLayout.CENTER);

        // ==================== Footer ====================
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);

        // Show first panel
        cardLayout.show(contentPanel, "Products");
        highlightButton(0);
    }

    /**
     * Creates the top header bar with logo and branding.
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(21, 71, 24));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 25));

        // Left side: Logo + Title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftPanel.setOpaque(false);

        // Load logo from multiple possible paths
        ImageIcon logoIcon = null;
        String[] logoPaths = {
                "resources/logo.png",
                "resources\\logo.png",
                System.getProperty("user.dir") + "/resources/logo.png",
                System.getProperty("user.dir") + "\\resources\\logo.png"
        };

        for (String path : logoPaths) {
            java.io.File logoFile = new java.io.File(path);
            if (logoFile.exists()) {
                logoIcon = new ImageIcon(logoFile.getAbsolutePath());
                break;
            }
        }

        if (logoIcon != null && logoIcon.getIconWidth() > 0) {
            Image scaledLogo = logoIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            JLabel lblLogo = new JLabel(new ImageIcon(scaledLogo));
            leftPanel.add(lblLogo);
        }

        JLabel lblTitle = new JLabel("GreenLoop ERP");
        lblTitle.setFont(new Font("Inter", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        leftPanel.add(lblTitle);

        headerPanel.add(leftPanel, BorderLayout.WEST);

        // Right side: Subtitle
        JLabel lblSubtitle = new JLabel("Eco-Friendly Packaging Management  ");
        lblSubtitle.setFont(new Font("Inter", Font.ITALIC, 12));
        lblSubtitle.setForeground(new Color(165, 214, 167));
        headerPanel.add(lblSubtitle, BorderLayout.EAST);

        return headerPanel;
    }

    /**
     * Creates the green sidebar with navigation buttons.
     */
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(180, getHeight()));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        String[] tabNames = {
                "Products", "Clients", "Inventory", "Agents",
                "Orders", "Logistics", "Reports", "Emails"
        };

        String[] cardNames = {
                "Products", "Clients", "Inventory", "Agents",
                "Orders", "Logistics", "Reports", "Emails"
        };

        navButtons = new JButton[tabNames.length];

        for (int i = 0; i < tabNames.length; i++) {
            final int index = i;
            JButton btn = new JButton("   " + tabNames[i]);
            btn.setFont(new Font("Inter", Font.PLAIN, 14));
            btn.setForeground(SIDEBAR_TEXT_DIM);
            btn.setBackground(SIDEBAR_BG);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(true);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setMaximumSize(new Dimension(180, 48));
            btn.setMinimumSize(new Dimension(180, 48));
            btn.setPreferredSize(new Dimension(180, 48));
            btn.setBorder(new EmptyBorder(12, 22, 12, 15));

            // Hover effect
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (index != activeIndex) {
                        btn.setBackground(SIDEBAR_HOVER);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (index != activeIndex) {
                        btn.setBackground(SIDEBAR_BG);
                    }
                }
            });

            // Click action
            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, cardNames[index]);
                highlightButton(index);
                onTabSwitch(index);
            });

            navButtons[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        // Push remaining space to bottom
        sidebar.add(Box.createVerticalGlue());

        // Version label at bottom of sidebar
        JLabel versionLabel = new JLabel("  v1.0.0");
        versionLabel.setFont(new Font("Inter", Font.PLAIN, 10));
        versionLabel.setForeground(new Color(130, 180, 130));
        versionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        versionLabel.setBorder(new EmptyBorder(0, 20, 10, 0));
        sidebar.add(versionLabel);

        return sidebar;
    }

    /**
     * Highlights the active navigation button and resets others.
     */
    private void highlightButton(int index) {
        for (int i = 0; i < navButtons.length; i++) {
            if (i == index) {
                navButtons[i].setBackground(SIDEBAR_ACTIVE);
                navButtons[i].setContentAreaFilled(true);
                navButtons[i].setOpaque(true);
                navButtons[i].setForeground(Color.WHITE);
                navButtons[i].setFont(new Font("Inter", Font.BOLD, 14));
            } else {
                navButtons[i].setBackground(SIDEBAR_BG);
                navButtons[i].setContentAreaFilled(false);
                navButtons[i].setOpaque(true);
                navButtons[i].setForeground(SIDEBAR_TEXT_DIM);
                navButtons[i].setFont(new Font("Inter", Font.PLAIN, 14));
            }
        }
        activeIndex = index;
    }

    /**
     * Refreshes data when switching to certain tabs.
     */
    private void onTabSwitch(int index) {
        switch (index) {
            case 2: // Inventory
                inventoryController.loadProductComboBox();
                inventoryController.loadInventory();
                break;
            case 4: // Orders
                orderController.loadComboBoxes();
                orderController.loadOrders();
                break;
            case 5: // Logistics
                logisticsController.refreshAll();
                break;
            case 7: // Emails
                emailAlertController.loadOrders();
                break;
        }
    }

    /**
     * Creates the bottom footer bar.
     */
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(245, 245, 245));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyles.BORDER_LIGHT));
        footerPanel.setPreferredSize(new Dimension(getWidth(), 30));
        JLabel footerLabel = new JLabel("\u00A9 2026 GreenLoop Eco-Packaging  |  Together for a Greener Future");
        footerLabel.setFont(new Font("Inter", Font.ITALIC, 11));
        footerLabel.setForeground(UIStyles.TEXT_SECONDARY);
        footerPanel.add(footerLabel);
        return footerPanel;
    }

    /**
     * Main method - Application entry point.
     */
    public static void main(String[] args) {
        // Use Nimbus Look and Feel for a modern appearance
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    UIManager.put("control", UIStyles.BG_LIGHT);
                    UIManager.put("nimbusBase", UIStyles.PRIMARY_DARK);
                    UIManager.put("nimbusBlueGrey", new Color(200, 200, 200));
                    UIManager.put("nimbusFocus", UIStyles.PRIMARY_GREEN);
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("[GreenLoopApp] Could not set Look and Feel.");
            }
        }

        // Launch application on the EDT
        SwingUtilities.invokeLater(() -> {
            GreenLoopApp app = new GreenLoopApp();
            app.setVisible(true);
        });
    }
}
