
package view;

import dao.MenuDAO;
import dao.MenuDAOImpl;
import dao.ResepDAO;
import dao.ResepDAOImpl;
import model.Menu;
import model.Resep;
import util.KoneksiDB;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormResep extends JFrame {

    private JComboBox<Menu> cmbMenu;
    private JComboBox<BahanItem> cmbBahan;
    private JTextField txtTakaran;
    private JTable tabelResep;
    private DefaultTableModel modelTabel;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnBersihkan;

    private final MenuDAO menuDAO = new MenuDAOImpl();
    private final ResepDAO resepDAO = new ResepDAOImpl();

    public FormResep() {
        setTitle("Form Pengelolaan Resep");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadMenu();
        loadBahan();
    }

    private void initComponents() {

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel lblJudul = new JLabel(
            "PENGELOLAAN RESEP MENU",
            SwingConstants.CENTER
        );
        lblJudul.setFont(
            new java.awt.Font("Arial", java.awt.Font.BOLD, 20)
        );

        panelUtama.add(lblJudul, BorderLayout.NORTH);

        // Panel input
        JPanel panelInput = new JPanel(new GridLayout(3, 2, 10, 10));

        panelInput.add(new JLabel("Pilih Menu"));
        cmbMenu = new JComboBox<>();
        cmbMenu.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Menu) {
                    setText(((Menu) value).getNamaMenu());
                }

                return this;
            }
        });
        panelInput.add(cmbMenu);

        panelInput.add(new JLabel("Bahan Baku"));
        cmbBahan = new JComboBox<>();
        panelInput.add(cmbBahan);

        panelInput.add(new JLabel("Takaran (gram/ml)"));
        txtTakaran = new JTextField();
        panelInput.add(txtTakaran);

        // Tabel resep
        modelTabel = new DefaultTableModel(
            new Object[]{
                "ID Resep", "ID Bahan", "Nama Bahan",
                "Takaran", "Satuan"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelResep = new JTable(modelTabel);
        JScrollPane scrollPane = new JScrollPane(tabelResep);

        // Tombol
        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah Takaran");
        btnHapus = new JButton("Hapus");
        btnBersihkan = new JButton("Bersihkan");

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        JPanel panelTengah = new JPanel(new BorderLayout(10, 10));
        panelTengah.add(panelInput, BorderLayout.NORTH);
        panelTengah.add(scrollPane, BorderLayout.CENTER);
        panelTengah.add(panelTombol, BorderLayout.SOUTH);

        panelUtama.add(panelTengah, BorderLayout.CENTER);

        add(panelUtama);

        // Event tombol
        cmbMenu.addActionListener(e -> loadResep());

        tabelResep.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        btnTambah.addActionListener(e -> tambahResep());
        btnUbah.addActionListener(e -> ubahTakaran());
        btnHapus.addActionListener(e -> hapusResep());
        btnBersihkan.addActionListener(e -> bersihkanForm());
    }

    // Mengambil daftar menu dari database
    private void loadMenu() {
        try {
            List<Menu> daftarMenu = menuDAO.findAll();

            cmbMenu.removeAllItems();

            for (Menu menu : daftarMenu) {
                cmbMenu.addItem(menu);
            }

            if (cmbMenu.getItemCount() > 0) {
                cmbMenu.setSelectedIndex(0);
                loadResep();
            }

        } catch (SQLException e) {
            tampilkanError("Gagal mengambil data menu: " + e.getMessage());
        }
    }

    // Mengambil daftar bahan dari database
    private void loadBahan() {
        String sql = "SELECT id_bahan, nama_bahan, satuan "
                   + "FROM bahan ORDER BY nama_bahan ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            cmbBahan.removeAllItems();

            while (rs.next()) {
                BahanItem bahan = new BahanItem(
                    rs.getInt("id_bahan"),
                    rs.getString("nama_bahan"),
                    rs.getString("satuan")
                );

                cmbBahan.addItem(bahan);
            }

        } catch (SQLException e) {
            tampilkanError("Gagal mengambil data bahan: " + e.getMessage());
        }
    }

    // Mengambil komposisi resep berdasarkan menu
    private void loadResep() {
        Menu menu = (Menu) cmbMenu.getSelectedItem();

        modelTabel.setRowCount(0);

        if (menu == null) {
            return;
        }

        try {
            List<Resep> daftarResep =
                resepDAO.findByMenuId(menu.getIdMenu());

            for (Resep resep : daftarResep) {
                modelTabel.addRow(new Object[]{
                    resep.getIdResep(),
                    resep.getIdBahan(),
                    resep.getNamaBahan(),
                    resep.getTakaran(),
                    resep.getSatuan()
                });
            }

        } catch (SQLException e) {
            tampilkanError("Gagal mengambil komposisi resep: "
                    + e.getMessage());
        }
    }

    // Menambahkan bahan ke resep
    private void tambahResep() {

        Menu menu = (Menu) cmbMenu.getSelectedItem();
        BahanItem bahan = (BahanItem) cmbBahan.getSelectedItem();

        if (menu == null) {
            tampilkanError("Silakan pilih menu terlebih dahulu!");
            return;
        }

        if (bahan == null) {
            tampilkanError("Silakan pilih bahan baku!");
            return;
        }

        try {
            BigDecimal takaran = new BigDecimal(
                txtTakaran.getText().trim()
            );

            Resep resep = new Resep(
                menu.getIdMenu(),
                bahan.idBahan,
                bahan.namaBahan,
                takaran,
                bahan.satuan
            );

            int hasil = resepDAO.insert(resep);

            if (hasil > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Bahan berhasil ditambahkan ke resep!"
                );
                loadResep();
                bersihkanForm();
            }

        } catch (NumberFormatException e) {
            tampilkanError("Takaran harus berupa angka!");
        } catch (IllegalArgumentException e) {
            tampilkanError(e.getMessage());
        } catch (SQLException e) {
            tampilkanError(
                "Gagal menyimpan resep. Pastikan bahan belum "
                + "terdaftar pada menu tersebut.\n"
                + e.getMessage()
            );
        }
    }

    // Mengubah takaran bahan
    private void ubahTakaran() {

        int baris = tabelResep.getSelectedRow();

        if (baris == -1) {
            tampilkanError("Pilih bahan yang ingin diubah!");
            return;
        }

        try {
            int idResep = Integer.parseInt(
                modelTabel.getValueAt(baris, 0).toString()
            );

            BigDecimal takaran = new BigDecimal(
                txtTakaran.getText().trim()
            );

            boolean berhasil =
                resepDAO.updateTakaran(idResep, takaran);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                    this,
                    "Takaran berhasil diperbarui!"
                );
                loadResep();
                bersihkanForm();
            }

        } catch (NumberFormatException e) {
            tampilkanError("Takaran harus berupa angka!");
        } catch (IllegalArgumentException e) {
            tampilkanError(e.getMessage());
        } catch (SQLException e) {
            tampilkanError("Gagal mengubah takaran: " + e.getMessage());
        }
    }

    // Menghapus bahan dari resep
    private void hapusResep() {

        int baris = tabelResep.getSelectedRow();

        if (baris == -1) {
            tampilkanError("Pilih bahan yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menghapus bahan ini dari resep?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int idResep = Integer.parseInt(
                modelTabel.getValueAt(baris, 0).toString()
            );

            boolean berhasil = resepDAO.delete(idResep);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                    this,
                    "Bahan berhasil dihapus dari resep!"
                );
                loadResep();
                bersihkanForm();
            }

        } catch (SQLException e) {
            tampilkanError("Gagal menghapus resep: " + e.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int baris = tabelResep.getSelectedRow();

        if (baris != -1) {
            txtTakaran.setText(
                modelTabel.getValueAt(baris, 3).toString()
            );
        }
    }

    private void bersihkanForm() {
        txtTakaran.setText("");
        tabelResep.clearSelection();
        txtTakaran.requestFocus();
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
    }

    // Objek sederhana untuk pilihan bahan
    private static class BahanItem {

        private int idBahan;
        private String namaBahan;
        private String satuan;

        public BahanItem(int idBahan, String namaBahan, String satuan) {
            this.idBahan = idBahan;
            this.namaBahan = namaBahan;
            this.satuan = satuan;
        }

        @Override
        public String toString() {
            return namaBahan + " (" + satuan + ")";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FormResep().setVisible(true);
        });
    }
}
