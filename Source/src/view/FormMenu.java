
package view;

import util.FormatUtil;
import dao.MenuDAOImpl;
import model.Menu;
import model.Makanan;
import model.Minuman;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class FormMenu extends JFrame {

    private static final long serialVersionUID = 1L;

    private final MenuDAOImpl menuDAO = new MenuDAOImpl();

    private JTextField txtId;
    private JTextField txtNama;
    private JTextField txtHarga;
    private JTextField txtCari;

    private JComboBox<String> cmbTipe;
    private JComboBox<String> cmbFilterTipe;
    private JCheckBox chkPromo;

    private JTable tabelMenu;
    private DefaultTableModel modelTabel;

    private JLabel lblStatus;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnBersihkan;
    private JButton btnSegarkan;

    public FormMenu() {
        setTitle("Pengelolaan Data Menu Kedai Kopi");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadData();
    }

    private void initComponents() {

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(5, 2, 8, 8));

        txtId = new JTextField();
        txtId.setEditable(false);

        txtNama = new JTextField();
        txtHarga = new JTextField();

        cmbTipe = new JComboBox<>(
            new String[]{"MINUMAN", "MAKANAN"}
        );

        chkPromo = new JCheckBox("Promo aktif");

        panelForm.add(new JLabel("ID Menu"));
        panelForm.add(txtId);

        panelForm.add(new JLabel("Nama Menu"));
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Tipe Menu"));
        panelForm.add(cmbTipe);

        panelForm.add(new JLabel("Harga Dasar"));
        panelForm.add(txtHarga);

        panelForm.add(new JLabel("Status Promo"));
        panelForm.add(chkPromo);

        // Tabel menu
        modelTabel = new DefaultTableModel(
            new Object[]{
                "ID", "Nama Menu", "Tipe",
                "Harga Dasar", "Promo"
            }, 0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelMenu = new JTable(modelTabel);
        tabelMenu.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollTabel = new JScrollPane(tabelMenu);

        // Panel pencarian dan filter
        JPanel panelPencarian = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8)
        );

        txtCari = new JTextField(20);

        cmbFilterTipe = new JComboBox<>(
            new String[]{"SEMUA", "MINUMAN", "MAKANAN"}
        );

        btnSegarkan = new JButton("Segarkan");

        panelPencarian.add(new JLabel("Cari Menu:"));
        panelPencarian.add(txtCari);
        panelPencarian.add(new JLabel("Filter Tipe:"));
        panelPencarian.add(cmbFilterTipe);
        panelPencarian.add(btnSegarkan);

        // Panel bagian atas
        JPanel panelAtas = new JPanel(new BorderLayout(10, 10));
        panelAtas.add(panelPencarian, BorderLayout.NORTH);
        panelAtas.add(panelForm, BorderLayout.CENTER);

        // Status pencarian
        lblStatus = new JLabel(" ");
        
        JPanel panelTabel = new JPanel(new BorderLayout(5, 5));
        panelTabel.add(scrollTabel, BorderLayout.CENTER);
        panelTabel.add(lblStatus, BorderLayout.SOUTH);

        // Tombol CRUD
        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnBersihkan = new JButton("Bersihkan");

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        panelUtama.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        panelUtama.add(panelAtas, BorderLayout.NORTH);
        panelUtama.add(panelTabel, BorderLayout.CENTER);
        panelUtama.add(panelTombol, BorderLayout.SOUTH);

        add(panelUtama);

        // Event tombol CRUD
        btnTambah.addActionListener(e -> tambahMenu());
        btnUbah.addActionListener(e -> ubahMenu());
        btnHapus.addActionListener(e -> hapusMenu());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        // Pencarian otomatis saat teks berubah
        txtCari.getDocument().addDocumentListener(
            new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    loadData();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    loadData();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    loadData();
                }
            }
        );

        // Filter berdasarkan tipe menu
        cmbFilterTipe.addActionListener(e -> loadData());

        // Tombol segarkan
        btnSegarkan.addActionListener(e -> loadData());

        // Shortcut F5 untuk menyegarkan data
        getRootPane().getInputMap(
    javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
            "refreshMenu"
        );

        getRootPane().getActionMap().put(
            "refreshMenu",
            new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    loadData();
                }
            }
        );

        // Memilih data dari tabel
        tabelMenu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDataTerpilih();
            }
        });
    }

    // Memuat data berdasarkan pencarian dan filter
    private void loadData() {

        modelTabel.setRowCount(0);

        try {
            String keyword = txtCari.getText().trim();
            String tipeMenu = cmbFilterTipe.getSelectedItem().toString();

            List<Menu> daftarMenu =
                menuDAO.searchAndFilter(keyword, tipeMenu);

            for (Menu menu : daftarMenu) {
                modelTabel.addRow(new Object[]{
                    menu.getIdMenu(),                                // Kolom 0: ID
                    menu.getNamaMenu(),                              // Kolom 1: Nama Menu
                    menu.getTipeMenu(),                              // Kolom 2: Tipe
                    FormatUtil.formatRupiah(menu.getHargaDasar()),   // Kolom 3: Harga Dasar
                    menu.isPromoAktif() ? "Aktif" : "Tidak Aktif"    // Kolom 4: Promo
                });
            }

            if (daftarMenu.isEmpty()) {
                lblStatus.setText(
                    "Menu tidak ditemukan. Coba kata kunci atau filter lain."
                );
            } else {
                lblStatus.setText(
                    "Jumlah menu ditemukan: " + daftarMenu.size()
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data menu:\n" + e.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Menu buatObjekMenu() {

        String nama = txtNama.getText().trim();
        String hargaInput = txtHarga.getText().trim();

        if (nama.isEmpty()) {
            throw new IllegalArgumentException(
                "Nama menu tidak boleh kosong!"
            );
        }

        if (hargaInput.isEmpty()) {
            throw new IllegalArgumentException(
                "Harga menu tidak boleh kosong!"
            );
        }

        BigDecimal harga;

        try {
            harga = FormatUtil.parseAngka(hargaInput);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Format harga tidak valid! Gunakan angka."
            );
        }

        if (harga.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Harga harus lebih dari 0!"
            );
        }

        String tipe = cmbTipe.getSelectedItem().toString();
        boolean promo = chkPromo.isSelected();

        if ("MAKANAN".equals(tipe)) {
            return new Makanan(nama, harga, promo);
        }

        return new Minuman(nama, harga, promo);
    }

    private void tambahMenu() {

        try {
            Menu menu = buatObjekMenu();

            menuDAO.insert(menu);

            JOptionPane.showMessageDialog(
                this,
                "Menu berhasil ditambahkan!"
            );

            loadData();
            bersihkanForm();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Validasi Input",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menambahkan menu:\n" + e.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void ubahMenu() {

        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih menu yang ingin diubah dari tabel!"
            );
            return;
        }

        try {
            Menu menu = buatObjekMenu();
            menu.setIdMenu(Integer.parseInt(txtId.getText()));

            boolean berhasil = menuDAO.update(menu);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                    this,
                    "Data menu berhasil diubah!"
                );
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Data menu tidak ditemukan."
                );
            }

            loadData();
            bersihkanForm();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Validasi Input",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mengubah menu:\n" + e.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void hapusMenu() {

        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih menu yang ingin dihapus dari tabel!"
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menghapus menu ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int idMenu = Integer.parseInt(txtId.getText());

            boolean berhasil = menuDAO.delete(idMenu);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                    this,
                    "Menu berhasil dihapus!"
                );
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Data menu tidak ditemukan."
                );
            }

            loadData();
            bersihkanForm();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Menu gagal dihapus. Mungkin masih digunakan "
                + "oleh transaksi atau resep.\n"
                + e.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tampilkanDataTerpilih() {

        int baris = tabelMenu.getSelectedRow();

        if (baris < 0) {
            return;
        }

        txtId.setText(
            modelTabel.getValueAt(baris, 0).toString()
        );

        txtNama.setText(
            modelTabel.getValueAt(baris, 1).toString()
        );

        cmbTipe.setSelectedItem(
            modelTabel.getValueAt(baris, 2).toString()
        );

        txtHarga.setText(
            modelTabel.getValueAt(baris, 3).toString()
        );

        chkPromo.setSelected(
            "Aktif".equals(
                modelTabel.getValueAt(baris, 4).toString()
            )
        );
    }

    private void bersihkanForm() {

        txtId.setText("");
        txtNama.setText("");
        txtHarga.setText("");

        cmbTipe.setSelectedIndex(0);
        chkPromo.setSelected(false);

        tabelMenu.clearSelection();
        txtNama.requestFocus();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new FormMenu().setVisible(true);
        });
    }
}
