package view;

import dao.MenuDAO;
import dao.MenuDAOImpl;
import dao.PenjualanDAO;
import dao.PenjualanDAOImpl;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import model.DetailPenjualan;
import model.Menu;
import model.Penjualan;
import util.FormatUtil;

public class FormPenjualan extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final BigDecimal MAKS_UANG = new BigDecimal("9999999999.99");

    // Komponen pilihan menu
    private JComboBox<Menu> comboMenu;
    private JSpinner spinnerJumlah;
    private JButton btnTambah;

    // Komponen keranjang
    private JTable tabelKeranjang;
    private DefaultTableModel modelTabel;
    private JButton btnHapusItem;
    private JButton btnKosongkan;

    // Komponen pembayaran
    private JTextField txtTotal;
    private JTextField txtUangDiterima;
    private JTextField txtKembalian;
    private JButton btnBayar;

    // Indikator proses penyimpanan
    private JProgressBar progressBar;

    // Panel tampilan
    private JPanel panelUtama;
    private JPanel panelAtas;
    private JPanel panelMenu;
    private JPanel panelKeranjang;
    private JPanel panelPembayaran;

    // DAO
    private final MenuDAO menuDAO;
    private final PenjualanDAO penjualanDAO;

    // ID pengguna yang melakukan transaksi
    private final int idPengguna;

    // Data menu, keranjang, dan total numerik
    private List<Menu> daftarMenu;
    private final List<DetailPenjualan> keranjang;
    private BigDecimal totalPembayaran = BigDecimal.ZERO;

    private static class HasilSimpan {
        final int idTransaksi;
        final List<String> ringkasanBahan;

        HasilSimpan(int idTransaksi, List<String> ringkasanBahan) {
            this.idTransaksi = idTransaksi;
            this.ringkasanBahan = ringkasanBahan;
        }
    }

    // Constructor untuk pengujian sementara
    public FormPenjualan() {
        this(1);
    }

    // Constructor dengan ID pengguna
    public FormPenjualan(int idPengguna) {
        this.idPengguna = idPengguna;

        setTitle("Transaksi Kasir - Kedai Kopi");
        setSize(920, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        menuDAO = new MenuDAOImpl();
        penjualanDAO = new PenjualanDAOImpl();

        daftarMenu = new ArrayList<>();
        keranjang = new ArrayList<>();

        buatTampilan();
    }

    // Membuat tampilan
    private void buatTampilan() {
        panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        panelAtas = new JPanel(new BorderLayout(6, 6));
        JLabel lblInfoStok = new JLabel(
                "Info: Stok bahan baku akan otomatis berkurang sesuai resep setelah pembayaran berhasil."
        );
        lblInfoStok.setFont(new Font("SansSerif", Font.ITALIC, 12));

        panelMenu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelMenu.setBorder(BorderFactory.createTitledBorder("Pilih Pesanan"));
        panelKeranjang = new JPanel(new BorderLayout(6, 6));
        panelPembayaran = new JPanel(new GridLayout(5, 2, 10, 8));
        panelPembayaran.setBorder(BorderFactory.createTitledBorder("Pembayaran"));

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

        panelAtas.add(lblInfoStok, BorderLayout.NORTH);
        panelAtas.add(panelMenu, BorderLayout.CENTER);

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
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelKeranjang = new JTable(modelTabel);
        tabelKeranjang.setRowHeight(24);
        tabelKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabel = new JScrollPane(tabelKeranjang);

        JPanel panelHeaderKeranjang = new JPanel(new BorderLayout());
        JLabel lblKeranjang = new JLabel("Daftar Keranjang Pesanan");
        lblKeranjang.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel panelTombolKeranjang = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnHapusItem = new JButton("Hapus Item Terpilih");
        btnHapusItem.addActionListener(e -> hapusItemTerpilih());

        btnKosongkan = new JButton("Kosongkan Keranjang");
        btnKosongkan.addActionListener(e -> kosongkanKeranjang());

        panelTombolKeranjang.add(btnHapusItem);
        panelTombolKeranjang.add(btnKosongkan);

        panelHeaderKeranjang.add(lblKeranjang, BorderLayout.WEST);
        panelHeaderKeranjang.add(panelTombolKeranjang, BorderLayout.EAST);

        panelKeranjang.add(panelHeaderKeranjang, BorderLayout.NORTH);
        panelKeranjang.add(scrollTabel, BorderLayout.CENTER);

        // Komponen pembayaran
        txtTotal = new JTextField(FormatUtil.formatRupiah(BigDecimal.ZERO));
        txtUangDiterima = new JTextField();
        txtKembalian = new JTextField(FormatUtil.formatRupiah(BigDecimal.ZERO));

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

        panelPembayaran.add(new JLabel("Uang Diterima (Rp)"));
        panelPembayaran.add(txtUangDiterima);

        panelPembayaran.add(new JLabel("Kembalian"));
        panelPembayaran.add(txtKembalian);

        panelPembayaran.add(new JLabel("Status Proses"));
        panelPembayaran.add(progressBar);

        panelPembayaran.add(new JLabel(""));
        panelPembayaran.add(btnBayar);

        // Hitung kembalian otomatis saat input berubah atau Enter ditekan
        txtUangDiterima.addActionListener(e -> hitungKembalian());
        txtUangDiterima.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungKembalian();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungKembalian();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungKembalian();
            }
        });

        // Memasukkan panel ke tampilan utama
        panelUtama.add(panelAtas, BorderLayout.NORTH);
        panelUtama.add(panelKeranjang, BorderLayout.CENTER);
        panelUtama.add(panelPembayaran, BorderLayout.SOUTH);

        setContentPane(panelUtama);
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

    // Menambahkan menu ke keranjang (otomatis menggabungkan jika menu sudah ada)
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

        try {
            spinnerJumlah.commitEdit();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah pesanan harus berupa bilangan bulat antara 1 sampai 100.",
                    "Jumlah Tidak Valid",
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

        // Pemanggilan polimorfik harga jual menu
        BigDecimal hargaSatuan = menuDipilih.hitungHargaJual();

        // Cek apakah menu yang sama sudah ada di keranjang
        for (int i = 0; i < keranjang.size(); i++) {
            DetailPenjualan existing = keranjang.get(i);
            if (existing.getIdMenu() == menuDipilih.getIdMenu()) {
                int jumlahBaru = existing.getJumlah() + jumlah;
                BigDecimal subtotalBaru = existing.getHargaSatuan()
                        .multiply(BigDecimal.valueOf(jumlahBaru));
                existing.setJumlah(jumlahBaru);
                existing.setSubtotal(subtotalBaru);

                modelTabel.setValueAt(jumlahBaru, i, 3);
                modelTabel.setValueAt(FormatUtil.formatRupiah(subtotalBaru), i, 4);

                spinnerJumlah.setValue(1);
                hitungTotal();
                return;
            }
        }

        DetailPenjualan detail = new DetailPenjualan(
                menuDipilih.getIdMenu(),
                jumlah,
                hargaSatuan);
        detail.setNamaMenu(menuDipilih.getNamaMenu());

        keranjang.add(detail);

        modelTabel.addRow(new Object[]{
            detail.getIdMenu(),
            detail.getNamaMenu(),
            FormatUtil.formatRupiah(detail.getHargaSatuan()),
            detail.getJumlah(),
            FormatUtil.formatRupiah(detail.getSubtotal())
        });

        spinnerJumlah.setValue(1);
        hitungTotal();
    }

    // Menghapus satu item terpilih dari keranjang
    private void hapusItemTerpilih() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih item di tabel keranjang yang ingin dihapus terlebih dahulu.",
                    "Item Belum Dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        keranjang.remove(baris);
        modelTabel.removeRow(baris);
        hitungTotal();
    }

    // Mengosongkan seluruh isi keranjang
    private void kosongkanKeranjang() {
        if (keranjang.isEmpty()) {
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin mengosongkan seluruh pesanan di keranjang?",
                "Konfirmasi Kosongkan Keranjang",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            resetKeranjang();
        }
    }

    private void resetKeranjang() {
        keranjang.clear();
        modelTabel.setRowCount(0);
        totalPembayaran = BigDecimal.ZERO;

        txtTotal.setText(FormatUtil.formatRupiah(BigDecimal.ZERO));
        txtUangDiterima.setText("");
        txtKembalian.setText(FormatUtil.formatRupiah(BigDecimal.ZERO));
        spinnerJumlah.setValue(1);
    }

    // Menghitung total pembayaran
    private void hitungTotal() {
        totalPembayaran = BigDecimal.ZERO;

        for (DetailPenjualan detail : keranjang) {
            totalPembayaran = totalPembayaran.add(detail.getSubtotal());
        }

        txtTotal.setText(FormatUtil.formatRupiah(totalPembayaran));
        hitungKembalian();
    }

    // Menghitung kembalian
    private void hitungKembalian() {
        String uangText = txtUangDiterima.getText().trim();

        if (uangText.isEmpty()) {
            txtKembalian.setText(FormatUtil.formatRupiah(BigDecimal.ZERO));
            return;
        }

        try {
            BigDecimal uangDiterima = FormatUtil.parseAngka(uangText);
            BigDecimal kembalian = uangDiterima.subtract(totalPembayaran);

            if (kembalian.compareTo(BigDecimal.ZERO) < 0) {
                txtKembalian.setText("Kurang " + FormatUtil.formatRupiah(kembalian.abs()));
            } else {
                txtKembalian.setText(FormatUtil.formatRupiah(kembalian));
            }
        } catch (NumberFormatException e) {
            txtKembalian.setText(FormatUtil.formatRupiah(BigDecimal.ZERO));
        }
    }

    private void setKontrolAktif(boolean aktif) {
        btnBayar.setEnabled(aktif);
        btnTambah.setEnabled(aktif);
        btnHapusItem.setEnabled(aktif);
        btnKosongkan.setEnabled(aktif);
        comboMenu.setEnabled(aktif);
        spinnerJumlah.setEnabled(aktif);
        txtUangDiterima.setEnabled(aktif);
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

        BigDecimal uangDiterima;
        try {
            uangDiterima = FormatUtil.parseAngka(uangText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan jumlah uang berupa angka yang valid.",
                    "Kesalahan Pembayaran",
                    JOptionPane.ERROR_MESSAGE);
            txtUangDiterima.requestFocus();
            return;
        }

        // Validasi uang harus lebih dari nol
        if (uangDiterima.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah uang diterima harus lebih dari nol.",
                    "Pembayaran Tidak Valid",
                    JOptionPane.WARNING_MESSAGE);
            txtUangDiterima.requestFocus();
            return;
        }

        // Validasi batas kolom DECIMAL(12,2)
        if (uangDiterima.compareTo(MAKS_UANG) > 0
                || uangDiterima.stripTrailingZeros().scale() > 2) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah uang maksimal Rp 9.999.999.999,99 dengan paling banyak 2 desimal.",
                    "Pembayaran Tidak Valid",
                    JOptionPane.WARNING_MESSAGE);
            txtUangDiterima.requestFocus();
            return;
        }

        // Validasi uang tidak boleh kurang dari total
        if (uangDiterima.compareTo(totalPembayaran) < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Uang yang diterima kurang dari total pembayaran."
                            + "\nTotal: " + FormatUtil.formatRupiah(totalPembayaran)
                            + "\nUang diterima: " + FormatUtil.formatRupiah(uangDiterima),
                    "Uang Pembayaran Kurang",
                    JOptionPane.WARNING_MESSAGE);
            txtUangDiterima.requestFocus();
            return;
        }

        BigDecimal totalTransaksi = totalPembayaran;
        BigDecimal kembalianTransaksi = uangDiterima.subtract(totalTransaksi);

        // Membuat objek transaksi
        Penjualan penjualan = new Penjualan();
        penjualan.setIdPengguna(idPengguna);
        penjualan.setItems(new ArrayList<>(keranjang));
        penjualan.hitungTotal();
        penjualan.setUangDiterima(uangDiterima);

        // Menonaktifkan kontrol selama proses penyimpanan
        setKontrolAktif(false);
        progressBar.setVisible(true);
        progressBar.setString("Menyimpan transaksi...");

        // Menjalankan penyimpanan di background
        SwingWorker<HasilSimpan, Void> worker = new SwingWorker<HasilSimpan, Void>() {

            @Override
            protected HasilSimpan doInBackground() throws Exception {
                int idTransaksi = penjualanDAO.simpanTransaksi(penjualan);
                List<String> ringkasanBahan = penjualanDAO.ambilRingkasanPemakaianBahan(idTransaksi);
                return new HasilSimpan(idTransaksi, ringkasanBahan);
            }

            @Override
            protected void done() {
                try {
                    HasilSimpan hasil = get();

                    StringBuilder pesan = new StringBuilder();
                    pesan.append("Transaksi berhasil disimpan!")
                            .append("\nID Transaksi: ").append(hasil.idTransaksi)
                            .append("\nTotal: ").append(FormatUtil.formatRupiah(totalTransaksi))
                            .append("\nUang diterima: ").append(FormatUtil.formatRupiah(uangDiterima))
                            .append("\nKembalian: ").append(FormatUtil.formatRupiah(kembalianTransaksi));

                    if (hasil.ringkasanBahan != null && !hasil.ringkasanBahan.isEmpty()) {
                        pesan.append("\n\nBahan baku yang otomatis berkurang:");
                        for (String baris : hasil.ringkasanBahan) {
                            pesan.append("\n").append(baris);
                        }
                    }

                    JOptionPane.showMessageDialog(
                            FormPenjualan.this,
                            pesan.toString(),
                            "Pembayaran Berhasil",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Mengosongkan keranjang setelah berhasil
                    resetKeranjang();

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(
                            FormPenjualan.this,
                            "Proses penyimpanan terganggu.",
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE);

                } catch (ExecutionException e) {
                    Throwable penyebab = e.getCause();
                    String pesanError = penyebab != null
                            ? penyebab.getMessage()
                            : e.getMessage();

                    // Menangani kesalahan stok tidak mencukupi
                    if (pesanError != null
                            && (pesanError.toLowerCase().contains("stok")
                                    || pesanError.toLowerCase().contains("tidak dapat diproses"))) {
                        JOptionPane.showMessageDialog(
                                FormPenjualan.this,
                                "Stok bahan tidak mencukupi atau resep belum lengkap."
                                        + "\n" + pesanError,
                                "Stok Tidak Mencukupi",
                                JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(
                                FormPenjualan.this,
                                "Transaksi gagal disimpan: " + pesanError,
                                "Kesalahan Transaksi",
                                JOptionPane.ERROR_MESSAGE);
                    }

                } finally {
                    progressBar.setVisible(false);
                    setKontrolAktif(true);
                }
            }
        };

        worker.execute();
    }
}