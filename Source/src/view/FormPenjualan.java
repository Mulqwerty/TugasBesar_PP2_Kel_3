
package view;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

import dao.MenuDAO;
import dao.PenjualanDAO;
import dao.PenjualanDAOImpl;

import model.Menu;
import model.DetailPenjualan;

public class FormPenjualan extends JFrame {

    // Komponen pilihan menu
    private JComboBox<Menu> comboMenu;
    private JSpinner spinnerJumlah;
    private JButton btnTambah;

    // Komponen keranjang
    private JTable tabelKeranjang;
    private DefaultTableModel modelTabel;

    // Komponen pembayaran
    private JTextField txtTotal;
    private JTextField txtUangDiterima;
    private JTextField txtKembalian;
    private JButton btnBayar;

    // Panel tampilan
    private JPanel panelUtama;
    private JPanel panelMenu;
    private JPanel panelKeranjang;
    private JPanel panelPembayaran;

    // DAO
    private MenuDAO menuDAO;
    private PenjualanDAO penjualanDAO;

    // Data menu dan keranjang
    private List<Menu> daftarMenu;
    private List<DetailPenjualan> keranjang;

    // Constructor
    public FormPenjualan() {

        setTitle("Form Penjualan");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        menuDAO = new MenuDAO();
        penjualanDAO = new PenjualanDAOImpl();

        daftarMenu = new ArrayList<>();
        keranjang = new ArrayList<>();

        buatTampilan();
    }

    // Membuat tampilan
    private void buatTampilan() {

        panelUtama = new JPanel(new BorderLayout(10, 10));

        panelMenu = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelKeranjang = new JPanel(new BorderLayout());
        panelPembayaran = new JPanel(new GridLayout(4, 2, 10, 10));

        // Komponen pilihan menu
        comboMenu = new JComboBox<>();

        spinnerJumlah = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1));

        btnTambah = new JButton("Tambah ke Keranjang");
        btnTambah.addActionListener(e -> tambahKeKeranjang());

        panelMenu.add(new JLabel("Pilih Menu:"));
        panelMenu.add(comboMenu);
        panelMenu.add(new JLabel("Jumlah:"));
        panelMenu.add(spinnerJumlah);
        panelMenu.add(btnTambah);

        // Memuat menu dari database
        muatDaftarMenu();

        // Komponen tabel keranjang
        String[] kolom = {
                "ID Menu",
                "Nama Menu",
                "Harga",
                "Jumlah",
                "Subtotal"
        };

        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelKeranjang = new JTable(modelTabel);

        JScrollPane scrollTabel = new JScrollPane(tabelKeranjang);

        panelKeranjang.add(
                new JLabel("Daftar Keranjang"),
                BorderLayout.NORTH);

        panelKeranjang.add(scrollTabel, BorderLayout.CENTER);

        // Komponen pembayaran
        txtTotal = new JTextField("0");
        txtUangDiterima = new JTextField();
        txtKembalian = new JTextField("0");

        txtTotal.setEditable(false);
        txtKembalian.setEditable(false);

        btnBayar = new JButton("Proses Pembayaran");

        // Event tombol pembayaran
        btnBayar.addActionListener(e -> {
            hitungKembalian();
            prosesPembayaran();
        });

        // Susunan panel pembayaran
        panelPembayaran.add(new JLabel("Total Pembayaran"));
        panelPembayaran.add(txtTotal);

        panelPembayaran.add(new JLabel("Uang Diterima"));
        panelPembayaran.add(txtUangDiterima);

        panelPembayaran.add(new JLabel("Kembalian"));
        panelPembayaran.add(txtKembalian);

        panelPembayaran.add(new JLabel(""));
        panelPembayaran.add(btnBayar);

        // Hitung kembalian ketika Enter ditekan
        txtUangDiterima.addActionListener(
                e -> hitungKembalian());

        // Memasukkan panel ke tampilan utama
        panelUtama.add(panelMenu, BorderLayout.NORTH);
        panelUtama.add(panelKeranjang, BorderLayout.CENTER);
        panelUtama.add(panelPembayaran, BorderLayout.SOUTH);

        add(panelUtama);
    }

    // Memuat daftar menu dari database
    private void muatDaftarMenu() {

        try {
            daftarMenu = menuDAO.findAll();

            comboMenu.removeAllItems();

            for (Menu menu : daftarMenu) {
                comboMenu.addItem(menu);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat daftar menu: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Menambahkan menu ke keranjang
    private void tambahKeKeranjang() {

        Menu menuDipilih = (Menu) comboMenu.getSelectedItem();

        if (menuDipilih == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Silakan pilih menu terlebih dahulu.");
            return;
        }

        int jumlah = (int) spinnerJumlah.getValue();

        DetailPenjualan detail = new DetailPenjualan(
                menuDipilih.getIdMenu(),
                jumlah,
                menuDipilih.getHargaDasar());

        detail.setNamaMenu(menuDipilih.getNamaMenu());

        keranjang.add(detail);

        modelTabel.addRow(new Object[] {
                detail.getIdMenu(),
                detail.getNamaMenu(),
                detail.getHargaSatuan(),
                detail.getJumlah(),
                detail.getSubtotal()
        });

        spinnerJumlah.setValue(1);

        hitungTotal();
    }

    // Menghitung total pembayaran
    private void hitungTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (DetailPenjualan detail : keranjang) {
            total = total.add(detail.getSubtotal());
        }

        txtTotal.setText(total.toPlainString());

        hitungKembalian();
    }

    // Menghitung kembalian
    private void hitungKembalian() {

        try {
            BigDecimal total = new BigDecimal(txtTotal.getText());

            String uangText = txtUangDiterima.getText().trim();

            if (uangText.isEmpty()) {
                txtKembalian.setText("0");
                return;
            }

            BigDecimal uangDiterima = new BigDecimal(uangText);

            BigDecimal kembalian = uangDiterima.subtract(total);

            txtKembalian.setText(kembalian.toPlainString());

        } catch (NumberFormatException e) {
            txtKembalian.setText("0");
        }
    }

    // Menguji respons tombol pembayaran
    private void prosesPembayaran() {

        JOptionPane.showMessageDialog(
                this,
                "Tombol Proses Pembayaran berhasil ditekan.");
    }
}
