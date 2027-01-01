package view;

import dao.PenjualanDAO;
import dao.PenjualanDAOImpl;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import model.DetailPenjualan;
import model.Penjualan;
import util.FormatUtil;

public class FormRiwayatPenjualan extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final PenjualanDAO penjualanDAO = new PenjualanDAOImpl();

    private JTable tabelRiwayat;
    private DefaultTableModel modelRiwayat;

    private JTable tabelDetail;
    private DefaultTableModel modelDetail;

    private JButton btnSegarkan;
    private JLabel lblRingkasan;
    private JLabel lblStatus;

    public FormRiwayatPenjualan() {
        initComponents();
        muatRiwayat();
    }

    private void initComponents() {
        setTitle("Riwayat Transaksi Kasir - Kedai Kopi");
        setSize(980, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header
        JPanel panelHeader = new JPanel(new BorderLayout(6, 6));
        JPanel panelJudul = new JPanel(new GridLayout(2, 1, 2, 2));

        JLabel lblJudul = new JLabel("RIWAYAT TRANSAKSI KASIR", JLabel.LEFT);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel lblSubjudul = new JLabel(
                "Klik salah satu transaksi pada tabel atas untuk melihat rincian makanan/minuman yang dibeli."
        );
        lblSubjudul.setFont(new Font("SansSerif", Font.PLAIN, 12));

        panelJudul.add(lblJudul);
        panelJudul.add(lblSubjudul);

        JPanel panelAksiAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        lblRingkasan = new JLabel("Total Transaksi: 0  |  Total Omzet: Rp 0");
        lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 12));

        btnSegarkan = new JButton("Segarkan Data");
        btnSegarkan.addActionListener(e -> muatRiwayat());

        panelAksiAtas.add(lblRingkasan);
        panelAksiAtas.add(btnSegarkan);

        panelHeader.add(panelJudul, BorderLayout.CENTER);
        panelHeader.add(panelAksiAtas, BorderLayout.EAST);

        // Tabel Atas: Daftar Transaksi
        modelRiwayat = new DefaultTableModel(
                new String[]{
                    "ID",
                    "Tanggal & Waktu",
                    "Kasir",
                    "Ringkasan Pesanan",
                    "Total Bayar",
                    "Uang Diterima",
                    "Kembalian"
                },
                0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelRiwayat = new JTable(modelRiwayat);
        tabelRiwayat.setRowHeight(24);
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelRiwayat.getSelectedRow();
                if (baris >= 0) {
                    int idPenjualan = (int) modelRiwayat.getValueAt(baris, 0);
                    muatDetailTransaksi(idPenjualan);
                }
            }
        });

        JScrollPane scrollRiwayat = new JScrollPane(tabelRiwayat);
        scrollRiwayat.setBorder(BorderFactory.createTitledBorder("Daftar Transaksi Kasir"));

        // Tabel Bawah: Rincian Pesanan per Transaksi
        modelDetail = new DefaultTableModel(
                new String[]{
                    "No",
                    "Nama Menu",
                    "Kategori",
                    "Jumlah",
                    "Harga Satuan",
                    "Subtotal"
                },
                0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelDetail = new JTable(modelDetail);
        tabelDetail.setRowHeight(24);

        JScrollPane scrollDetail = new JScrollPane(tabelDetail);
        scrollDetail.setBorder(BorderFactory.createTitledBorder("Rincian Menu yang Dibeli"));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                scrollRiwayat,
                scrollDetail
        );
        splitPane.setResizeWeight(0.62);
        splitPane.setDividerLocation(310);

        // Footer
        JPanel panelFooter = new JPanel(new BorderLayout());
        lblStatus = new JLabel("Siap.");
        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());

        panelFooter.add(lblStatus, BorderLayout.WEST);
        panelFooter.add(btnTutup, BorderLayout.EAST);

        panelUtama.add(panelHeader, BorderLayout.NORTH);
        panelUtama.add(splitPane, BorderLayout.CENTER);
        panelUtama.add(panelFooter, BorderLayout.SOUTH);

        setContentPane(panelUtama);
    }

    private void muatRiwayat() {
        btnSegarkan.setEnabled(false);
        lblStatus.setText("Memuat riwayat transaksi...");
        modelDetail.setRowCount(0);

        SwingWorker<List<Penjualan>, Void> worker = new SwingWorker<List<Penjualan>, Void>() {
            @Override
            protected List<Penjualan> doInBackground() throws Exception {
                return penjualanDAO.ambilRiwayatPenjualan();
            }

            @Override
            protected void done() {
                try {
                    List<Penjualan> daftar = get();
                    modelRiwayat.setRowCount(0);

                    BigDecimal totalOmzet = BigDecimal.ZERO;

                    for (Penjualan p : daftar) {
                        String tanggal = p.getTanggalJual() != null
                                ? p.getTanggalJual().format(FORMAT_TANGGAL)
                                : "-";
                        String kasir = p.getNamaKasir() != null
                                ? p.getNamaKasir()
                                : "ID " + p.getIdPengguna();
                        String ringkasan = p.getRingkasanPesanan() != null
                                ? p.getRingkasanPesanan()
                                : "-";

                        modelRiwayat.addRow(new Object[]{
                            p.getIdPenjualan(),
                            tanggal,
                            kasir,
                            ringkasan,
                            FormatUtil.formatRupiah(p.getTotalBayar()),
                            FormatUtil.formatRupiah(p.getUangDiterima()),
                            FormatUtil.formatRupiah(p.getKembalian())
                        });

                        if (p.getTotalBayar() != null) {
                            totalOmzet = totalOmzet.add(p.getTotalBayar());
                        }
                    }

                    lblRingkasan.setText(
                            "Total Transaksi: " + daftar.size()
                                    + "  |  Total Omzet: " + FormatUtil.formatRupiah(totalOmzet)
                    );

                    if (daftar.isEmpty()) {
                        lblStatus.setText("Belum ada transaksi yang tercatat.");
                    } else {
                        lblStatus.setText("Menampilkan " + daftar.size() + " transaksi.");
                        tabelRiwayat.setRowSelectionInterval(0, 0);
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    lblStatus.setText("Pemuatan riwayat terganggu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String pesan = cause != null ? cause.getMessage() : e.getMessage();
                    lblStatus.setText("Gagal memuat riwayat.");
                    JOptionPane.showMessageDialog(
                            FormRiwayatPenjualan.this,
                            "Gagal memuat riwayat transaksi: " + pesan,
                            "Kesalahan Database",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    btnSegarkan.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void muatDetailTransaksi(int idPenjualan) {
        lblStatus.setText("Memuat rincian transaksi #" + idPenjualan + "...");

        SwingWorker<List<DetailPenjualan>, Void> worker = new SwingWorker<List<DetailPenjualan>, Void>() {
            @Override
            protected List<DetailPenjualan> doInBackground() throws Exception {
                return penjualanDAO.ambilDetailPenjualan(idPenjualan);
            }

            @Override
            protected void done() {
                try {
                    List<DetailPenjualan> daftarDetail = get();
                    modelDetail.setRowCount(0);

                    int nomor = 1;
                    for (DetailPenjualan d : daftarDetail) {
                        modelDetail.addRow(new Object[]{
                            nomor++,
                            d.getNamaMenu(),
                            formatKategori(d.getTipeMenu()),
                            d.getJumlah(),
                            FormatUtil.formatRupiah(d.getHargaSatuan()),
                            FormatUtil.formatRupiah(d.getSubtotal())
                        });
                    }

                    lblStatus.setText(
                            "Menampilkan rincian transaksi #" + idPenjualan
                                    + " (" + daftarDetail.size() + " item menu)."
                    );

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    lblStatus.setText("Pemuatan rincian transaksi terganggu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String pesan = cause != null ? cause.getMessage() : e.getMessage();
                    lblStatus.setText("Gagal memuat rincian transaksi.");
                    JOptionPane.showMessageDialog(
                            FormRiwayatPenjualan.this,
                            "Gagal memuat rincian pesanan: " + pesan,
                            "Kesalahan Database",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private String formatKategori(String tipeMenu) {
        if ("MINUMAN".equalsIgnoreCase(tipeMenu)) {
            return "Minuman";
        }
        if ("MAKANAN".equalsIgnoreCase(tipeMenu)) {
            return "Makanan";
        }
        return tipeMenu != null ? tipeMenu : "-";
    }
}