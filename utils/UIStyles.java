package utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.InputStream;

/**
 * UIStyles - Centralized styling utility for the GreenLoop ERP application.
 * Provides consistent colors, fonts, and component styling across all modules.
 * Uses Inter font for a modern appearance.
 */
public class UIStyles {

    // ==================== Color Palette ====================
    public static final Color PRIMARY_GREEN = new Color(34, 139, 34);
    public static final Color PRIMARY_DARK = new Color(27, 94, 32);
    public static final Color ACCENT_BLUE = new Color(41, 128, 185);
    public static final Color ACCENT_ORANGE = new Color(230, 126, 34);
    public static final Color DANGER_RED = new Color(192, 57, 43);
    public static final Color NEUTRAL_GRAY = new Color(108, 117, 125);

    public static final Color BG_LIGHT = new Color(248, 249, 250);
    public static final Color BG_WHITE = new Color(255, 255, 255);
    public static final Color BG_CARD = new Color(255, 255, 255);
    public static final Color BORDER_LIGHT = new Color(222, 226, 230);
    public static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    public static final Color TEXT_SECONDARY = new Color(108, 117, 125);
    public static final Color TABLE_HEADER_BG = new Color(34, 139, 34);
    public static final Color TABLE_HEADER_FG = Color.WHITE;
    public static final Color TABLE_ROW_ALT = new Color(241, 248, 233);
    public static final Color TABLE_SELECTION = new Color(200, 230, 201);

    // ==================== Inter Font ====================
    private static Font interRegular;
    private static Font interBold;
    private static boolean fontLoaded = false;

    static {
        loadInterFont();
    }

    /**
     * Attempts to load the Inter font from resources.
     * Falls back to system fonts if Inter is not available.
     */
    private static void loadInterFont() {
        try {
            InputStream regularStream = UIStyles.class.getResourceAsStream("/resources/fonts/Inter-Regular.ttf");
            InputStream boldStream = UIStyles.class.getResourceAsStream("/resources/fonts/Inter-Bold.ttf");

            if (regularStream != null && boldStream != null) {
                interRegular = Font.createFont(Font.TRUETYPE_FONT, regularStream);
                interBold = Font.createFont(Font.TRUETYPE_FONT, boldStream);
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                ge.registerFont(interRegular);
                ge.registerFont(interBold);
                fontLoaded = true;
                System.out.println("[UIStyles] Inter font loaded successfully.");
            } else {
                System.out.println("[UIStyles] Inter font files not found. Using fallback.");
                fontLoaded = false;
            }
        } catch (Exception e) {
            System.out.println("[UIStyles] Could not load Inter font. Using fallback.");
            fontLoaded = false;
        }
    }

    /**
     * Returns the base font name (Inter if loaded, otherwise Inter/Segoe UI/SansSerif).
     */
    private static String getFontName() {
        if (fontLoaded) {
            return interRegular.getFontName();
        }
        // Try to use Inter if installed on system, else fall back
        String[] preferred = {"Inter", "Segoe UI", "SansSerif"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String pref : preferred) {
            for (String avail : available) {
                if (avail.equalsIgnoreCase(pref)) {
                    return pref;
                }
            }
        }
        return "SansSerif";
    }

    // ==================== Fonts ====================
    public static final Font FONT_TITLE = new Font(getFontName(), Font.BOLD, 16);
    public static final Font FONT_SUBTITLE = new Font(getFontName(), Font.BOLD, 13);
    public static final Font FONT_BODY = new Font(getFontName(), Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font(getFontName(), Font.BOLD, 12);
    public static final Font FONT_TABLE_HEADER = new Font(getFontName(), Font.BOLD, 12);
    public static final Font FONT_TABLE_BODY = new Font(getFontName(), Font.PLAIN, 12);
    public static final Font FONT_LABEL = new Font(getFontName(), Font.PLAIN, 13);

    // ==================== Button Styling ====================

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, PRIMARY_GREEN, Color.WHITE);
        return btn;
    }

    public static JButton createAccentButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, ACCENT_BLUE, Color.WHITE);
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, DANGER_RED, Color.WHITE);
        return btn;
    }

    public static JButton createWarningButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, ACCENT_ORANGE, Color.WHITE);
        return btn;
    }

    public static JButton createNeutralButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, NEUTRAL_GRAY, Color.WHITE);
        return btn;
    }

    public static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 35));
    }

    // ==================== Text Field Styling ====================

    public static JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    public static JPasswordField createStyledPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    // ==================== ComboBox Styling ====================

    public static JComboBox<String> createStyledComboBox() {
        JComboBox<String> combo = new JComboBox<>();
        combo.setFont(FONT_BODY);
        combo.setBackground(BG_WHITE);
        return combo;
    }

    // ==================== Label Styling ====================

    public static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    // ==================== Table Styling ====================

    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE_BODY);
        table.setRowHeight(30);
        table.setSelectionBackground(TABLE_SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(240, 240, 240));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setBorder(BorderFactory.createEmptyBorder());

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HEADER);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TABLE_HEADER_FG);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createEmptyBorder());

        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
    }

    // ==================== Panel Styling ====================

    public static JPanel createFormPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(),
                        " " + title + " ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        FONT_SUBTITLE,
                        PRIMARY_DARK
                ),
                new EmptyBorder(12, 15, 12, 15)
        ));
        return panel;
    }

    public static JPanel createTablePanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(),
                        " " + title + " ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        FONT_SUBTITLE,
                        PRIMARY_DARK
                ),
                new EmptyBorder(10, 10, 10, 10)
        ));
        return panel;
    }

    // ==================== TextArea Styling ====================

    public static JTextArea createStyledTextArea(int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(new Color(45, 45, 45));
        area.setForeground(new Color(200, 230, 201));
        area.setCaretColor(Color.WHITE);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
        return area;
    }
}
