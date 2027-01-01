package view;

import dao.BahanDAO;
import dao.BahanDAOImpl;
import dao.PembelianDAO;
import dao.PembelianDAOImpl;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import model.Bahan;
import model.PembelianBahan;
import model.Pengguna;
import util.FormatUtil;

public class FormPembelianBahan extends JFrame {

    private static final BigDecimal MAKS_JUMLAH = new BigDecimal("99999999.99");
    private static final BigDecimal MAKS_HARGA = new BigDecimal("9999999999.99");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final Pengguna pengguna;
    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final PembelianDAO pembelianDAO = new PembelianDAOImpl();

    private JComboBox<Bahan> cmbBahan;
    private JTextField txtStokSaatIni;
    private JTextField txtJumlah;
    private JTextField txtHargaBeli;
    private JTextField txtSupplier;
    private JTextField txtKeterangan;

    private JButton btnSimpan;
    private JButton btnBersihkan;
    private JButton btnSegarkan;

    private JTable tabelRiwayat;
    private DefaultTableModel modelTabel;
    private JLabel lblStatus;

    private boolean sedangMemuat;

    private static class DataAwal {
        final List<Bahan> daftarBahan;
        final List<PembelianBahan> riwayat;

        DataAwal(List<Bahan> daftarBahan, List<PembelianBahan> riwayat) {
            this.daftarBahan = daftarBahan;
            this.riwayat = riwayat;
        }
    }

    public FormPembelianBahan(Pengguna pengguna) {
        if (pengguna == null) {
            throw new IllegalArgumentException("Sesi pengguna tidak valid!");
        }
        this.pengguna = pengguna;
        initComponents();
        muatData();
    }

    private void initComponents() {
        setTitle("Pembelian Bahan Baku - Kedai Kopi");
        setSize(900, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelHeader = new JPanel(new GridLayout(2, 1, 2, 2));
        JLabel lblJudul = new JLabel("PENCATATAN PEMBELIAN BAHAN BAKU", JLabel.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel lblInfo = new JLabel(
                "Info: Setiap pembelian yang disimpan akan otomatis menambah Stok Sistem bahan baku.",
                JLabel.CENTER
        );
        lblInfo.setFont(new Font("SansSerif", Font.ITALIC, 12));

        panelHeader.add(lblJudul);
        panelHeader.add(lblInfo);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Input Pembelian"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbBahan = new JComboBox<>();
        cmbBahan.addActionListener(e -> {
            if (!sedangMemuat) {
                tampilkanStokTerpilih();
            }
        });

        txtStokSaatIni = new JTextField(20);
        txtStokSaatIni.setEditable(false);

        txtJumlah = new JTextField(20);
        txtHargaBeli = new JTextField(20);
        txtSupplier = new JTextField(20);
        txtKeterangan = new JTextField(20);

        tambahBarisForm(panelForm, gbc, 0, "Bahan Baku", cmbBahan);
        tambahBarisForm(panelForm, gbc, 1, "Stok Saat Ini", txtStokSaatIni);
        tambahBarisForm(panelForm, gbc, 2, "Jumlah Beli (koma untuk desimal)", txtJumlah);
        tambahBarisForm(panelForm, gbc, 3, "Harga Beli Total (Rp)", txtHargaBeli);
        tambahBarisForm(panelForm, gbc, 4, "Supplier (opsional)", txtSupplier);
        tambahBarisForm(panelForm, gbc, 5, "Keterangan (opsional)", txtKeterangan);

        btnSimpan = new JButton("Simpan Pembelian");
        btnBersihkan = new JButton("Bersihkan");
        btnSegarkan = new JButton("Segarkan");

        btnSimpan.addActionListener(e -> simpanPembelian());
        btnBersihkan.addActionListener(e -> bersihkanInput());
        btnSegarkan.addActionListener(e -> muatData());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelTombol.add(btnSimpan);
        panelTombol.add(btnBersihkan);
        panelTombol.add(btnSegarkan);

        JPanel panelAtas = new JPanel(new BorderLayout(8, 8));
        panelAtas.add(panelHeader, BorderLayout.NORTH);
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        modelTabel = new DefaultTableModel(
                new Object[]{
                    "ID", "Tanggal", "Bahan", "Jumlah",
                    "Harga Beli", "Supplier", "Keterangan", "Petugas"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelRiwayat = new JTable(modelTabel);
        tabelRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabel = new JScrollPane(tabelRiwayat);
        scrollTabel.setBorder(BorderFactory.createTitledBorder("Riwayat Pembelian Bahan"));

        lblStatus = new JLabel(" ");

        JPanel panelBawah = new JPanel(new BorderLayout(5, 5));
        panelBawah.add(scrollTabel, BorderLayout.CENTER);
        panelBawah.add(lblStatus, BorderLayout.SOUTH);

        panelUtama.add(panelAtas, BorderLayout.NORTH);
        panelUtama.add(panelBawah, BorderLayout.CENTER);

        setContentPane(panelUtama);
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int row,
                                 String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.25;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        panel.add(field, gbc);
    }

    private void setKontrolAktif(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnBersihkan.setEnabled(aktif);
        btnSegarkan.setEnabled(aktif);
        cmbBahan.setEnabled(aktif);
    }

    private void tampilkanStokTerpilih() {
        Object terpilih = cmbBahan.getSelectedItem();
        if (terpilih instanceof Bahan) {
            Bahan b = (Bahan) terpilih;
            txtStokSaatIni.setText(FormatUtil.formatAngka(b.getStok()) + " " + b.getSatuan());
        } else {
            txtStokSaatIni.setText("");
        }
    }

    private void bersihkanInput() {
        txtJumlah.setText("");
        txtHargaBeli.setText("");
        txtSupplier.setText("");
        txtKeterangan.setText("");
        txtJumlah.requestFocus();
    }

    private void muatData() {
        final Integer idTerpilih = (cmbBahan.getSelectedItem() instanceof Bahan)
                ? ((Bahan) cmbBahan.getSelectedItem()).getIdBahan()
                : null;

        setKontrolAktif(false);
        lblStatus.setText("Memuat data bahan dan riwayat pembelian...");

        SwingWorker<DataAwal, Void> worker = new SwingWorker<DataAwal, Void>() {
            @Override
            protected DataAwal doInBackground() throws Exception {
                List<Bahan> daftarBahan = bahanDAO.findAll();
                List<PembelianBahan> riwayat = pembelianDAO.findAll();
                return new DataAwal(daftarBahan, riwayat);
            }

            @Override
            protected void done() {
                try {
                    DataAwal data = get();

                    sedangMemuat = true;
                    cmbBahan.removeAllItems();
                    Bahan bahanPilihan = null;
                    for (Bahan b : data.daftarBahan) {
                        cmbBahan.addItem(b);
                        if (idTerpilih != null && b.getIdBahan() == idTerpilih) {
                            bahanPilihan = b;
                        }
                    }
                    if (bahanPilihan != null) {
                        cmbBahan.setSelectedItem(bahanPilihan);
                    }
                    sedangMemuat = false;
                    tampilkanStokTerpilih();

                    modelTabel.setRowCount(0);
                    for (PembelianBahan pb : data.riwayat) {
                        String tgl = pb.getTanggalBeli() != null
                                ? pb.getTanggalBeli().format(FORMAT_TANGGAL)
                                : "-";
                        String jumlahTeks = FormatUtil.formatAngka(pb.getJumlah())
                                + (pb.getSatuan() != null ? " " + pb.getSatuan() : "");
                        modelTabel.addRow(new Object[]{
                            pb.getIdPembelian(),
                            tgl,
                            pb.getNamaBahan(),
                            jumlahTeks,
                            FormatUtil.formatRupiah(pb.getHargaBeli()),
                            pb.getSupplier() != null ? pb.getSupplier() : "-",
                            pb.getKeterangan() != null ? pb.getKeterangan() : "-",
                            pb.getNamaPengguna()
                        });
                    }

                    lblStatus.setText("Total riwayat pembelian: " + data.riwayat.size());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    lblStatus.setText("Pemuatan data dibatalkan.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lblStatus.setText("Gagal memuat data.");
                    JOptionPane.showMessageDialog(
                            FormPembelianBahan.this,
                            "Gagal memuat data pembelian:\n" + cause.getMessage(),
                            "Kesalahan Database",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    sedangMemuat = false;
                    setKontrolAktif(true);
                }
            }
        };

        worker.execute();
    }

    private void simpanPembelian() {
        Object terpilih = cmbBahan.getSelectedItem();
        if (!(terpilih instanceof Bahan)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih bahan baku terlebih dahulu!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        Bahan bahan = (Bahan) terpilih;

        String jumlahStr = txtJumlah.getText().trim();
        if (jumlahStr.isEmpty()) {
            tampilkanPeringatan("Jumlah pembelian wajib diisi!", txtJumlah);
            return;
        }

        BigDecimal jumlah;
        try {
            jumlah = FormatUtil.parseAngka(jumlahStr);
        } catch (NumberFormatException ex) {
            tampilkanPeringatan(
                    "Format jumlah tidak valid! Gunakan angka (koma untuk desimal).",
                    txtJumlah
            );
            return;
        }

        if (jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            tampilkanPeringatan("Jumlah pembelian harus lebih dari 0!", txtJumlah);
            return;
        }
        if (jumlah.compareTo(MAKS_JUMLAH) > 0 || jumlah.stripTrailingZeros().scale() > 2) {
            tampilkanPeringatan(
                    "Jumlah maksimal 99.999.999,99 dengan paling banyak 2 angka desimal.",
                    txtJumlah
            );
            return;
        }

        String hargaStr = txtHargaBeli.getText().trim();
        if (hargaStr.isEmpty()) {
            tampilkanPeringatan("Harga beli wajib diisi!", txtHargaBeli);
            return;
        }

        BigDecimal hargaBeli;
        try {
            hargaBeli = FormatUtil.parseAngka(hargaStr);
        } catch (NumberFormatException ex) {
            tampilkanPeringatan(
                    "Format harga beli tidak valid! Gunakan angka rupiah.",
                    txtHargaBeli
            );
            return;
        }

        if (hargaBeli.compareTo(BigDecimal.ZERO) < 0) {
            tampilkanPeringatan("Harga beli tidak boleh negatif!", txtHargaBeli);
            return;
        }
        if (hargaBeli.compareTo(MAKS_HARGA) > 0 || hargaBeli.stripTrailingZeros().scale() > 2) {
            tampilkanPeringatan(
                    "Harga beli maksimal 9.999.999.999,99 dengan paling banyak 2 desimal.",
                    txtHargaBeli
            );
            return;
        }

        String supplier = txtSupplier.getText().trim();
        if (supplier.length() > 100) {
            tampilkanPeringatan("Nama supplier maksimal 100 karakter!", txtSupplier);
            return;
        }

        String keterangan = txtKeterangan.getText().trim();
        if (keterangan.length() > 255) {
            tampilkanPeringatan("Keterangan maksimal 255 karakter!", txtKeterangan);
            return;
        }

        final BigDecimal stokSebelum = bahan.getStok();
        final BigDecimal stokSesudah = stokSebelum.add(jumlah);

        PembelianBahan pembelian = new PembelianBahan(
                bahan.getIdBahan(),
                pengguna.getIdPengguna(),
                jumlah,
                hargaBeli,
                supplier,
                keterangan
        );

        setKontrolAktif(false);
        lblStatus.setText("Menyimpan transaksi pembelian...");

        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return pembelianDAO.simpanPembelian(pembelian);
            }

            @Override
            protected void done() {
                boolean berhasil = false;
                try {
                    int idBaru = get();
                    berhasil = true;
                    bersihkanInput();
                    JOptionPane.showMessageDialog(
                            FormPembelianBahan.this,
                            "Pembelian #" + idBaru + " berhasil disimpan.\n"
                                    + "Bahan: " + bahan.getNamaBahan() + "\n"
                                    + "Stok bertambah: +" + FormatUtil.formatAngka(jumlah)
                                    + " " + bahan.getSatuan() + "\n"
                                    + "Perubahan stok: " + FormatUtil.formatAngka(stokSebelum)
                                    + " " + bahan.getSatuan() + " -> "
                                    + FormatUtil.formatAngka(stokSesudah) + " " + bahan.getSatuan(),
                            "Simpan Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    lblStatus.setText("Penyimpanan dibatalkan.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lblStatus.setText("Gagal menyimpan pembelian.");
                    JOptionPane.showMessageDialog(
                            FormPembelianBahan.this,
                            "Gagal menyimpan pembelian:\n" + cause.getMessage(),
                            "Kesalahan Database",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

                if (berhasil) {
                    muatData();
                } else {
                    setKontrolAktif(true);
                }
            }
        };

        worker.execute();
    }

    private void tampilkanPeringatan(String pesan, JTextField fokus) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Input", JOptionPane.WARNING_MESSAGE);
        fokus.requestFocus();
    }
}