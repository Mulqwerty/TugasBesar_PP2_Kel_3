
package report;

import dao.LaporanDAO;
import dao.LaporanDAOImpl;
import model.ItemLaporanPenjualan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class FormLaporan extends JFrame {

    private final LaporanDAO laporanDAO;

    private JTextField txtTanggalMulai;
    private JTextField txtTanggalSelesai;
    private JTable tabelLaporan;
    private DefaultTableModel modelTabel;

    private JLabel lblTotalTerjual;
    private JLabel lblTotalPendapatan;

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID")
            );

    public FormLaporan() {
        laporanDAO = new LaporanDAOImpl();
        initComponents();
    }

    private void initComponents() {

        setTitle("Laporan Penjualan - Kedai Kopi");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panelUtama = new JPanel(
                new BorderLayout(15, 15)
        );

        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // ================= HEADER =================

        JLabel lblJudul = new JLabel(
                "LAPORAN PENJUALAN KEDAI KOPI",
                JLabel.CENTER
        );

        lblJudul.setFont(
                new Font("SansSerif", Font.BOLD, 22)
        );

        JLabel lblSubjudul = new JLabel(
                "Rekapitulasi penjualan berdasarkan periode tanggal",
                JLabel.CENTER
        );

        lblSubjudul.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        JPanel panelHeader = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        panelHeader.add(lblJudul);
        panelHeader.add(lblSubjudul);

        panelUtama.add(
                panelHeader,
                BorderLayout.NORTH
        );

        // ================= FILTER TANGGAL =================

        JPanel panelFilter = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        panelFilter.setBorder(
                BorderFactory.createTitledBorder(
                        "Filter Periode Laporan"
                )
        );

        txtTanggalMulai = new JTextField(10);
        txtTanggalSelesai = new JTextField(10);

        txtTanggalMulai.setText(
                LocalDate.now()
                        .withDayOfMonth(1)
                        .toString()
        );

        txtTanggalSelesai.setText(
                LocalDate.now().toString()
        );

        JButton btnTampilkan = new JButton(
                "Tampilkan Laporan"
        );

        JButton btnReset = new JButton("Reset");

        JButton btnPratinjau = new JButton("Pratinjau");

        JButton btnCetak = new JButton("Cetak");

        panelFilter.add(new JLabel("Tanggal Mulai:"));
        panelFilter.add(txtTanggalMulai);

        panelFilter.add(new JLabel("Tanggal Selesai:"));
        panelFilter.add(txtTanggalSelesai);

        panelFilter.add(btnTampilkan);
        panelFilter.add(btnReset);
        panelFilter.add(btnPratinjau);
        panelFilter.add(btnCetak);

        // ================= TABEL LAPORAN =================

        modelTabel = new DefaultTableModel(
                new Object[]{
                    "No",
                    "ID Menu",
                    "Nama Menu",
                    "Total Terjual",
                    "Total Pendapatan"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return false;
            }
        };

        tabelLaporan = new JTable(modelTabel);

        tabelLaporan.setRowHeight(25);

        tabelLaporan.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(
                tabelLaporan
        );

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Data Laporan Penjualan"
                )
        );

        // ================= PANEL TENGAH =================

        JPanel panelTengah = new JPanel(
                new BorderLayout(10, 10)
        );

        panelTengah.add(
                panelFilter,
                BorderLayout.NORTH
        );

        panelTengah.add(
                scrollPane,
                BorderLayout.CENTER
        );

        panelUtama.add(
                panelTengah,
                BorderLayout.CENTER
        );

        // ================= RINGKASAN =================

        JPanel panelTotal = new JPanel(
                new GridLayout(1, 2, 15, 10)
        );

        panelTotal.setBorder(
                BorderFactory.createTitledBorder(
                        "Ringkasan Penjualan"
                )
        );

        lblTotalTerjual = new JLabel(
                "Total Terjual: 0"
        );

        lblTotalPendapatan = new JLabel(
                "Total Pendapatan: Rp0"
        );

        lblTotalTerjual.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        lblTotalPendapatan.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        panelTotal.add(lblTotalTerjual);
        panelTotal.add(lblTotalPendapatan);

        panelUtama.add(
                panelTotal,
                BorderLayout.SOUTH
        );

        // ================= ACTION LISTENER =================

        btnTampilkan.addActionListener(
                e -> tampilkanLaporan()
        );

        btnReset.addActionListener(e -> {
            txtTanggalMulai.setText("");
            txtTanggalSelesai.setText("");

            modelTabel.setRowCount(0);

            lblTotalTerjual.setText(
                    "Total Terjual: 0"
            );

            lblTotalPendapatan.setText(
                    "Total Pendapatan: Rp0"
            );
        });

        // Tombol Pratinjau
        btnPratinjau.addActionListener(e -> {

            if (modelTabel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ada data laporan untuk ditampilkan!",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            CetakLaporanUtil.pratinjau(
                    tabelLaporan,
                    "Laporan Penjualan Kedai Kopi"
            );
        });

        // Tombol Cetak
        btnCetak.addActionListener(e -> {

            if (modelTabel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ada data laporan untuk dicetak!",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            CetakLaporanUtil.cetak(
                    tabelLaporan,
                    "Laporan Penjualan Kedai Kopi"
            );
        });

        setContentPane(panelUtama);
    }

    // ================= METHOD TAMPILKAN LAPORAN =================

    private void tampilkanLaporan() {

        try {

            LocalDate tanggalMulai =
                    LocalDate.parse(
                            txtTanggalMulai.getText().trim()
                    );

            LocalDate tanggalSelesai =
                    LocalDate.parse(
                            txtTanggalSelesai.getText().trim()
                    );

            if (tanggalSelesai.isBefore(tanggalMulai)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tanggal selesai tidak boleh sebelum tanggal mulai!",
                        "Validasi Tanggal",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            List<ItemLaporanPenjualan> data =
                    laporanDAO.getLaporanPenjualan(
                            tanggalMulai,
                            tanggalSelesai
                    );

            modelTabel.setRowCount(0);

            int totalTerjual = 0;

            BigDecimal totalPendapatan =
                    BigDecimal.ZERO;

            int nomor = 1;

            for (ItemLaporanPenjualan item : data) {

                modelTabel.addRow(
                        new Object[]{
                            nomor++,
                            item.getIdMenu(),
                            item.getNamaMenu(),
                            item.getTotalTerjual(),
                            formatRupiah.format(
                                    item.getTotalPendapatan()
                            )
                        }
                );

                totalTerjual += item.getTotalTerjual();

                totalPendapatan =
                        totalPendapatan.add(
                                item.getTotalPendapatan()
                        );
            }

            lblTotalTerjual.setText(
                    "Total Terjual: " + totalTerjual
            );

            lblTotalPendapatan.setText(
                    "Total Pendapatan: "
                    + formatRupiah.format(totalPendapatan)
            );

            if (data.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ada data penjualan pada periode tersebut.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal harus YYYY-MM-DD!",
                    "Format Tanggal Salah",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil laporan: "
                    + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new FormLaporan().setVisible(true);
        });
    }
}
