package com.gamecollection.gui;

import com.gamecollection.dao.GameDAO;
import com.gamecollection.dao.PlatformDAO;
import com.gamecollection.model.Game;
import com.gamecollection.model.Platform;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Vector;

public class GameDialog extends JDialog {

    private final GameDAO gameDAO = new GameDAO();
    private final PlatformDAO platformDAO = new PlatformDAO();

    private final JTextField txtGameName = new JTextField(20);
    private final JComboBox<Platform> cmbPlatform = new JComboBox<>();
    private final JComboBox<String> cmbGenre = new JComboBox<>(new String[]{
            "Action", "RPG", "Adventure", "Strategy", "Simulation",
            "Sports", "Racing", "Puzzle", "Horror", "Open World", "Fighting", "Lainnya"
    });
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Belum", "Tamat"});
    private final JSpinner spnRating = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 10.0, 0.5));

    private final Game existingGame;
    private boolean dataSaved = false;

    public GameDialog(Frame owner, Game existingGame) {
        super(owner, existingGame == null ? "Tambah Game" : "Edit Game", true);
        this.existingGame = existingGame;
        getContentPane().setBackground(UIStyle.BG_DARK);
        initComponents();
        loadPlatforms();
        if (existingGame != null) {
            populateForm(existingGame);
        }
        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JLabel header = new JLabel(existingGame == null ? "Tambah Game Baru" : "Edit Data Game");
        header.setFont(UIStyle.FONT_TITLE.deriveFont(18f));
        header.setForeground(UIStyle.TEXT_LIGHT);
        header.setBorder(new EmptyBorder(18, 20, 8, 20));
        header.setOpaque(true);
        header.setBackground(UIStyle.BG_PANEL);
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIStyle.BG_DARK);
        formPanel.setBorder(new EmptyBorder(18, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UIStyle.styleTextField(txtGameName);
        UIStyle.styleComboBox(cmbPlatform);
        UIStyle.styleComboBox(cmbGenre);
        UIStyle.styleComboBox(cmbStatus);
        spnRating.setFont(UIStyle.FONT_LABEL);

        int row = 0;
        row = addFormRow(formPanel, gbc, row, "Nama Game", txtGameName);
        row = addFormRow(formPanel, gbc, row, "Platform", cmbPlatform);
        row = addFormRow(formPanel, gbc, row, "Genre", cmbGenre);
        row = addFormRow(formPanel, gbc, row, "Status", cmbStatus);
        addFormRow(formPanel, gbc, row, "Rating (0-10)", spnRating);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 16));
        buttonPanel.setBackground(UIStyle.BG_DARK);
        JButton btnSave = UIStyle.createButton("Simpan", UIStyle.SUCCESS);
        btnSave.addActionListener(e -> saveGame());
        JButton btnCancel = UIStyle.createButton("Batal", UIStyle.DANGER);
        btnCancel.addActionListener(e -> dispose());
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private int addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        UIStyle.styleLabel(label);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        field.setPreferredSize(new Dimension(220, 32));
        panel.add(field, gbc);

        return row + 1;
    }

    private void loadPlatforms() {
        List<Platform> platforms = platformDAO.findAll();
        Vector<Platform> vector = new Vector<>(platforms);
        cmbPlatform.setModel(new DefaultComboBoxModel<>(vector));
        if (platforms.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada data Platform. Silakan tambahkan platform terlebih dahulu melalui menu \"Kelola Platform\".",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void populateForm(Game game) {
        txtGameName.setText(game.getGameName());
        cmbGenre.setSelectedItem(game.getGenre());
        cmbStatus.setSelectedItem(game.getStatus());
        spnRating.setValue(game.getRating());
        for (int i = 0; i < cmbPlatform.getItemCount(); i++) {
            Platform p = cmbPlatform.getItemAt(i);
            if (p.getId() == game.getPlatform().getId()) {
                cmbPlatform.setSelectedIndex(i);
                break;
            }
        }
    }

    private void saveGame() {
        String name = txtGameName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama game tidak boleh kosong.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Platform selectedPlatform = (Platform) cmbPlatform.getSelectedItem();
        if (selectedPlatform == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih platform terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String genre = (String) cmbGenre.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();
        double rating = (double) spnRating.getValue();

        boolean success;
        if (existingGame == null) {
            Game newGame = new Game(name, selectedPlatform, genre, status, rating);
            success = gameDAO.insert(newGame);
        } else {
            existingGame.setGameName(name);
            existingGame.setPlatform(selectedPlatform);
            existingGame.setGenre(genre);
            existingGame.setStatus(status);
            existingGame.setRating(rating);
            success = gameDAO.update(existingGame);
        }

        if (success) {
            dataSaved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data game.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isDataSaved() {
        return dataSaved;
    }
}