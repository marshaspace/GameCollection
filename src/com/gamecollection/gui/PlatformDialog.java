package com.gamecollection.gui;

import com.gamecollection.dao.PlatformDAO;
import com.gamecollection.model.Platform;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PlatformDialog extends JDialog {

    private final PlatformDAO platformDAO = new PlatformDAO();
    private final DefaultListModel<Platform> listModel = new DefaultListModel<>();
    private final JList<Platform> platformList = new JList<>(listModel);
    private final JTextField txtPlatformName = new JTextField(15);
    private boolean dataChanged = false;

    public PlatformDialog(Frame owner) {
        super(owner, "Kelola Platform", true);
        getContentPane().setBackground(UIStyle.BG_DARK);
        initComponents();
        loadData();
        setSize(380, 440);
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Kelola Platform");
        header.setFont(UIStyle.FONT_TITLE.deriveFont(18f));
        header.setForeground(UIStyle.TEXT_LIGHT);
        header.setOpaque(true);
        header.setBackground(UIStyle.BG_PANEL);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setBackground(UIStyle.BG_DARK);
        centerPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        formPanel.setOpaque(false);
        UIStyle.styleTextField(txtPlatformName);
        txtPlatformName.setPreferredSize(new Dimension(170, 32));
        formPanel.add(txtPlatformName);

        JButton btnAdd = UIStyle.createButton("Tambah", UIStyle.SUCCESS);
        btnAdd.addActionListener(e -> addPlatform());
        formPanel.add(btnAdd);

        centerPanel.add(formPanel, BorderLayout.NORTH);

        platformList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        platformList.setFont(UIStyle.FONT_LABEL);
        platformList.setBackground(UIStyle.BG_PANEL);
        platformList.setForeground(UIStyle.TEXT_LIGHT);
        platformList.setSelectionBackground(UIStyle.ACCENT);
        platformList.setSelectionForeground(Color.WHITE);
        platformList.setFixedCellHeight(30);
        platformList.setBorder(new EmptyBorder(6, 10, 6, 10));

        JScrollPane scrollPane = new JScrollPane(platformList);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_SUBTLE, 1));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 14));
        bottomPanel.setBackground(UIStyle.BG_DARK);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_SUBTLE));

        JButton btnDelete = UIStyle.createButton("Hapus Terpilih", UIStyle.DANGER);
        btnDelete.addActionListener(e -> deleteSelected());
        JButton btnClose = UIStyle.createButton("Tutup", UIStyle.DANGER);
        btnClose.addActionListener(e -> dispose());
        bottomPanel.add(btnDelete);
        bottomPanel.add(btnClose);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadData() {
        listModel.clear();
        List<Platform> platforms = platformDAO.findAll();
        for (Platform p : platforms) {
            listModel.addElement(p);
        }
    }

    private void addPlatform() {
        String name = txtPlatformName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama platform tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean success = platformDAO.insert(new Platform(name));
        if (success) {
            txtPlatformName.setText("");
            loadData();
            dataChanged = true;
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambah platform.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        Platform selected = platformList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih platform yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus platform \"" + selected.getPlatformName() + "\"?\n" +
                        "Catatan: game yang memakai platform ini juga bisa gagal dihapus jika masih terpakai (foreign key).",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = platformDAO.delete(selected.getId());
            if (success) {
                loadData();
                dataChanged = true;
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus. Kemungkinan platform ini masih dipakai oleh data game.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isDataChanged() {
        return dataChanged;
    }
}