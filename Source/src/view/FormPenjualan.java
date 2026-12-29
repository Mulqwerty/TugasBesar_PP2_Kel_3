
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
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import dao.MenuDAO;
import dao.PenjualanDAO;
import dao.PenjualanDAOImpl;

import model.Menu;
import model.DetailPenjualan;
import model.Penjualan;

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

    // Indikator proses penyimpanan
    private JProgressBar progressBar;

    // Panel tampilan
    private JPanel panelUtama;
    private JPanel panelMenu;
    private JPanel panelKeranjang;
    private JPanel panelPembayaran;

    // DAO
    private MenuDAO menuDAO;
    private PenjualanDAO penjualanDAO;

    // ID pengguna yang melakukan transaksi
    private final int idPengguna;

    // Data menu dan keranjang
    private List<Menu> daftarMenu;
    private List<DetailPenjualan> keranjang;

    // Constructor untuk pengujian sementara
    public FormPenjualan() {
        this(1);
    }

    // Constructor dengan ID pengguna
    public FormPenjualan(int idPengguna) {

        this.idPengguna = idPengguna;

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
        panelPembayaran = new JPanel(new GridLayout(5, 2, 10, 10));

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
        btnBayar.addActionListener(e -> prosesPembayaran());

        // Indikator proses
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setStringPainted(true);
        progressBar.setString("Menyimpan transaksi...");
        progressBar.setVisible(false);

        // Susunan panel pembayaran
        panelPembayaran.add(new JLabel("Total Pembayaran"));
        panelPembayaran.add(txtTotal);

        panelPembayaran.add(new JLabel("Uang Diterima"));
        panelPembayaran.add(txtUangDiterima);

        panelPembayaran.add(new JLabel("Kembalian"));
        panelPembayaran.add(txtKembalian);

        panelPembayaran.add(new JLabel("Status Proses"));
        panelPembayaran.add(progressBar);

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
                    "Silakan pilih menu terlebih dahulu.",
                    "Menu Belum Dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jumlah = (int) spinnerJumlah.getValue();

        // Validasi jumlah pesanan
        if (jumlah < 1 || jumlah > 100) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah pesanan harus antara 1 sampai 100.",
                    "Jumlah Tidak Valid",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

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

    // Memproses pembayaran menggunakan SwingWorker
    private void prosesPembayaran() {

        // Validasi keranjang kosong
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Keranjang masih kosong. Silakan tambahkan menu terlebih dahulu.",
                    "Keranjang Kosong",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal total = new BigDecimal(txtTotal.getText());

        // Validasi uang diterima kosong
        String uangText = txtUangDiterima.getText().trim();

        if (uangText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan jumlah uang yang diterima.",
                    "Pembayaran Belum Diisi",
                    JOptionPane.WARNING_MESSAGE);
            txtUangDiterima.requestFocus();
            return;
        }

        try {
            BigDecimal uangDiterima = new BigDecimal(uangText);

            // Validasi uang harus lebih dari nol
            if (uangDiterima.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Jumlah uang diterima harus lebih dari nol.",
                        "Pembayaran Tidak Valid",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validasi uang tidak boleh kurang dari total
            if (uangDiterima.compareTo(total) < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Uang yang diterima kurang dari total pembayaran."
                                + "\nTotal: Rp " + total.toPlainString()
                                + "\nUang diterima: Rp " + uangDiterima.toPlainString(),
                        "Uang Pembayaran Kurang",
                        JOptionPane.WARNING_MESSAGE);
                txtUangDiterima.requestFocus();
                return;
            }

            // Membuat objek transaksi
            Penjualan penjualan = new Penjualan();

            penjualan.setIdPengguna(idPengguna);
            penjualan.setItems(new ArrayList<>(keranjang));
            penjualan.setUangDiterima(uangDiterima);

            // Menonaktifkan tombol selama proses penyimpanan
            btnBayar.setEnabled(false);
            btnTambah.setEnabled(false);

            progressBar.setVisible(true);
            progressBar.setString("Menyimpan transaksi...");

            // Menjalankan penyimpanan di background
            SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {

                @Override
                protected Integer doInBackground() throws Exception {

                    return penjualanDAO.simpanTransaksi(penjualan);
                }

                @Override
                protected void done() {

                    try {
                        int idTransaksi = get();

                        JOptionPane.showMessageDialog(
                                FormPenjualan.this,
                                "Transaksi berhasil disimpan!"
                                        + "\nID Transaksi: " + idTransaksi,
                                "Pembayaran Berhasil",
                                JOptionPane.INFORMATION_MESSAGE);

                        // Mengosongkan keranjang setelah berhasil
                        keranjang.clear();
                        modelTabel.setRowCount(0);

                        txtTotal.setText("0");
                        txtUangDiterima.setText("");
                        txtKembalian.setText("0");

                        spinnerJumlah.setValue(1);

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        JOptionPane.showMessageDialog(
                                FormPenjualan.this,
                                "Proses penyimpanan terganggu.",
                                "Kesalahan",
                                JOptionPane.ERROR_MESSAGE);

                    } catch (ExecutionException e) {

                        Throwable penyebab = e.getCause();
                        String pesanError = penyebab.getMessage();

                        // Menangani kesalahan stok tidak mencukupi
                        if (pesanError != null
                                && (pesanError.toLowerCase().contains("stok")
                                        || pesanError.toLowerCase().contains("tidak dapat diproses"))) {

                            JOptionPane.showMessageDialog(
                                    FormPenjualan.this,
                                    "Stok bahan tidak mencukupi."
                                            + "\nSilakan periksa ketersediaan stok atau kurangi jumlah pesanan.",
                                    "Stok Tidak Mencukupi",
                                    JOptionPane.WARNING_MESSAGE);

                        } else {

                            JOptionPane.showMessageDialog(
                                    FormPenjualan.this,
                                    "Transaksi gagal disimpan: "
                                            + pesanError,
                                    "Kesalahan Transaksi",
                                    JOptionPane.ERROR_MESSAGE);
                        }

                    } finally {

                        progressBar.setVisible(false);
                        btnBayar.setEnabled(true);
                        btnTambah.setEnabled(true);
                    }
                }
            };

            worker.execute();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan jumlah uang berupa angka yang valid.",
                    "Kesalahan Pembayaran",
                    JOptionPane.ERROR_MESSAGE);

            txtUangDiterima.requestFocus();
        }
    }
}
