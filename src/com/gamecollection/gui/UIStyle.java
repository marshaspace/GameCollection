package com.gamecollection.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UIStyle {

    private UIStyle() {
    }

    // ---------- Palet Warna ----------
    public static final Color BG_DARK = new Color(248, 250, 252);
    public static final Color BG_PANEL = new Color(255, 255, 255);
    public static final Color BG_CARD = new Color(241, 245, 249);
    public static final Color BORDER_SUBTLE = new Color(226, 232, 240);

    public static final Color ACCENT = new Color(37, 99, 235);         // biru
    public static final Color ACCENT_HOVER = new Color(59, 130, 246);
    public static final Color SUCCESS = new Color(34, 197, 94);        // hijau
    public static final Color WARNING = new Color(245, 158, 11);       // oranye
    public static final Color DANGER = new Color(239, 68, 68);         // merah
    public static final Color INFO = new Color(14, 165, 233);          // biru muda

    public static final Color TEXT_LIGHT = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    // ---------- Font ----------
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TABLE_HEADER = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TABLE_CELL = new Font("SansSerif", Font.PLAIN, 13);

    public static JButton createButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover() ? brighten(baseColor) : baseColor;
                if (getModel().isPressed()) {
                    bg = darken(baseColor);
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorder(new EmptyBorder(9, 18, 9, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static Color brighten(Color c) {
        return new Color(
                Math.min(255, c.getRed() + 18),
                Math.min(255, c.getGreen() + 18),
                Math.min(255, c.getBlue() + 18));
    }

    private static Color darken(Color c) {
        return new Color(
                Math.max(0, c.getRed() - 25),
                Math.max(0, c.getGreen() - 25),
                Math.max(0, c.getBlue() - 25));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_LABEL);
        field.setBackground(BG_CARD);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(TEXT_LIGHT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_LABEL);
        combo.setBackground(BG_CARD);
        combo.setForeground(TEXT_LIGHT);
        combo.setBorder(new EmptyBorder(2, 6, 2, 6));
    }

    public static void styleLabel(JLabel label) {
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_MUTED);
    }

    public static JLabel createStatusBadge(String status) {
        JLabel badge = new JLabel(status, SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(Color.WHITE);
        badge.setBorder(new EmptyBorder(3, 10, 3, 10));
        badge.setBackground(status.equalsIgnoreCase("Tamat") ? SUCCESS : WARNING);
        return badge;
    }

    public static void addHoverEffect(JComponent component, Color normalBg, Color hoverBg) {
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                component.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                component.setBackground(normalBg);
            }
        });
    }
}