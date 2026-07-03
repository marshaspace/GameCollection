package com.gamecollection.gui;

import com.gamecollection.dao.GameDAO;
import com.gamecollection.model.Game;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final GameDAO gameDAO = new GameDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Game", "Platform", "Genre", "Status", "Rating"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField txtSearch = new JTextField(15);
    private final JComboBox<String> cmbFilterStatus = new JComboBox<>(new String[]{"Semua", "Tamat", "Belum"});

    public MainFrame() {
        setTitle("Aplikasi Koleksi Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 560);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIStyle.BG_DARK);

        initComponents();
        loadGameData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.BG_PANEL);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("🎮  Koleksi Game");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.TEXT_LIGHT);

        JLabel subtitle = new JLabel("Kelola daftar game, platform, dan progres bermainmu");
        subtitle.setFont(UIStyle.FONT_SUBTITLE);
        subtitle.setForeground(UIStyle.TEXT_MUTED);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);

        header.add(titleBox, BorderLayout.WEST);
        header.add(buildSearchFilterPanel(), BorderLayout.EAST);

        return header;
    }

    private JPanel buildSearchFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panel.setOpaque(false);

        UIStyle.styleTextField(txtSearch);
        txtSearch.setPreferredSize(new Dimension(160, 32));
        panel.add(txtSearch);

        JButton btnSearch = UIStyle.createButton("Cari", UIStyle.ACCENT);
        btnSearch.addActionListener(e -> searchGame());
        panel.add(btnSearch);

        UIStyle.styleComboBox(cmbFilterStatus);
        cmbFilterStatus.setPreferredSize(new Dimension(110, 32));
        cmbFilterStatus.addActionListener(e -> filterByStatus());
        panel.add(cmbFilterStatus);

        JButton btnRefresh = UIStyle.createButton("Refresh", UIStyle.BG_CARD);
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilterStatus.setSelectedIndex(0);
            loadGameData();
        });
        panel.add(btnRefresh);

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIStyle.BG_DARK);
        wrapper.setBorder(new EmptyBorder(16, 24, 16, 24));

        table.setRowHeight(32);
        table.setFont(UIStyle.FONT_TABLE_CELL);
        table.setForeground(UIStyle.TEXT_LIGHT);
        table.setBackground(UIStyle.BG_PANEL);
        table.setSelectionBackground(UIStyle.ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(UIStyle.BORDER_SUBTLE);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(UIStyle.FONT_TABLE_HEADER);
        tableHeader.setForeground(UIStyle.TEXT_LIGHT);
        tableHeader.setBackground(UIStyle.BG_CARD);
        tableHeader.setPreferredSize(new Dimension(0, 38));
        tableHeader.setBorder(BorderFactory.createEmptyBorder());

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setCellRenderer(zebraRenderer(SwingConstants.LEFT));
        table.getColumnModel().getColumn(1).setCellRenderer(zebraRenderer(SwingConstants.LEFT));
        table.getColumnModel().getColumn(2).setCellRenderer(zebraRenderer(SwingConstants.LEFT));
        table.getColumnModel().getColumn(3).setCellRenderer(zebraRenderer(SwingConstants.LEFT));
        table.getColumnModel().getColumn(4).setCellRenderer(zebraRenderer(SwingConstants.LEFT));
        table.getColumnModel().getColumn(5).setCellRenderer(zebraRenderer(SwingConstants.LEFT));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(UIStyle.BG_PANEL);

        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    private DefaultTableCellRenderer zebraRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(alignment);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (isSelected) {
                    c.setBackground(UIStyle.ACCENT);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? UIStyle.BG_PANEL : UIStyle.BG_CARD);
                    c.setForeground(UIStyle.TEXT_LIGHT);
                }
                return c;
            }
        };
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 14));
        panel.setBackground(UIStyle.BG_PANEL);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_SUBTLE));

        JButton btnAdd = UIStyle.createButton("➕  Tambah Game", UIStyle.SUCCESS);
        btnAdd.addActionListener(e -> openGameDialog(null));
        panel.add(btnAdd);

        JButton btnEdit = UIStyle.createButton("✏️  Edit Game", UIStyle.INFO);
        btnEdit.addActionListener(e -> editSelectedGame());
        panel.add(btnEdit);

        JButton btnDelete = UIStyle.createButton("🗑️  Hapus Game", UIStyle.DANGER);
        btnDelete.addActionListener(e -> deleteSelectedGame());
        panel.add(btnDelete);

        JButton btnPlatform = UIStyle.createButton("🕹️  Kelola Platform", UIStyle.ACCENT);
        btnPlatform.addActionListener(e -> openPlatformDialog());
        panel.add(btnPlatform);

        return panel;
    }

    private void loadGameData() {
        List<Game> games = gameDAO.findAll();
        populateTable(games);
    }

    private void populateTable(List<Game> games) {
        tableModel.setRowCount(0);
        for (Game g : games) {
            tableModel.addRow(new Object[]{
                    g.getId(),
                    g.getGameName(),
                    g.getPlatform().getPlatformName(),
                    g.getGenre(),
                    g.getStatus(),
                    String.format("%.1f", g.getRating())
            });
        }
    }

    private void searchGame() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadGameData();
        } else {
            populateTable(gameDAO.searchByName(keyword));
        }
    }

    private void filterByStatus() {
        String status = (String) cmbFilterStatus.getSelectedItem();
        if (status == null || status.equals("Semua")) {
            loadGameData();
        } else {
            populateTable(gameDAO.filterByStatus(status));
        }
    }

    private void openGameDialog(Game game) {
        GameDialog dialog = new GameDialog((Frame) SwingUtilities.getWindowAncestor(this), game);
        dialog.setVisible(true);
        if (dialog.isDataSaved()) {
            loadGameData();
        }
    }

    private void editSelectedGame() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih game yang ingin diedit terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int gameId = (int) tableModel.getValueAt(selectedRow, 0);
        Game game = gameDAO.findById(gameId);
        if (game != null) {
            openGameDialog(game);
        }
    }

    private void deleteSelectedGame() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih game yang ingin dihapus terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int gameId = (int) tableModel.getValueAt(selectedRow, 0);
        String gameName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus \"" + gameName + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = gameDAO.delete(gameId);
            if (success) {
                loadGameData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openPlatformDialog() {
        PlatformDialog dialog = new PlatformDialog(this);
        dialog.setVisible(true);
        if (dialog.isDataChanged()) {
            loadGameData();
        }
    }
}